package me.rexsystems.rexSnow.accumulation;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.config.AccumulationSettings;
import me.rexsystems.rexSnow.region.Cuboid;
import me.rexsystems.rexSnow.region.SnowRegion;
import me.rexsystems.rexSnow.util.SchedulerUtils;
import org.bukkit.Bukkit;
import org.bukkit.HeightMap;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.type.Snow;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds snow layers in regions that allow it and melts them again. Only snow that RexSnow placed is
 * tracked, grown, or removed, so builds and natural snow are never touched. Block work runs on the
 * region that owns the chunk, and only in chunks that are already loaded.
 */
public final class AccumulationManager {

    private final RexSnow plugin;
    private final File file;
    private final Map<BlockKey, String> tracked = new ConcurrentHashMap<>();
    private volatile boolean dirty;
    private ScheduledTask cycleTask;
    private ScheduledTask saveTask;

    public AccumulationManager(RexSnow plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "snow-data.yml");
    }

    public void start() {
        stopTasks();
        int interval = plugin.settings().accumulation().intervalTicks();
        cycleTask = SchedulerUtils.runGlobalTimer(plugin, this::cycle, interval, interval);
        saveTask = SchedulerUtils.runAsyncTimer(plugin, () -> {
            if (dirty) {
                save();
            }
        }, 300L, 300L);
    }

    public void shutdown() {
        stopTasks();
        if (plugin.settings().accumulation().clearOnDisable() && !SchedulerUtils.isFolia()) {
            clearLoadedNow();
        }
        save();
    }

    public int trackedCount() {
        return tracked.size();
    }

    public int trackedCount(String region) {
        int count = 0;
        for (String owner : tracked.values()) {
            if (owner.equalsIgnoreCase(region)) {
                count++;
            }
        }
        return count;
    }

    /** Stops tracking a block that a player broke or that melted by itself. */
    public void untrack(String world, int x, int y, int z) {
        if (tracked.remove(new BlockKey(world, x, y, z)) != null) {
            dirty = true;
        }
    }

    private void cycle() {
        AccumulationSettings settings = plugin.settings().accumulation();
        for (SnowRegion region : plugin.regions().all()) {
            World world = Bukkit.getWorld(region.area().world());
            if (world == null) {
                continue;
            }
            boolean snowing = settings.enabled()
                    && region.accumulate()
                    && (!settings.stormOnly() || world.hasStorm());
            if (snowing) {
                if (tracked.size() < settings.maxSnowBlocks()) {
                    for (int i = 0; i < settings.columnsPerCycle(); i++) {
                        placeRandom(world, region, settings);
                    }
                }
            } else if (settings.meltEnabled()) {
                meltSome(region.name(), settings.meltPerCycle());
            }
        }
        meltOrphans(settings);
    }

    private void placeRandom(World world, SnowRegion region, AccumulationSettings settings) {
        Cuboid area = region.area();
        ThreadLocalRandom random = ThreadLocalRandom.current();
        int x = area.minX() + random.nextInt(area.sizeX());
        int z = area.minZ() + random.nextInt(area.sizeZ());
        if (!loaded(world, x >> 4, z >> 4)) {
            return;
        }
        SchedulerUtils.runAtChunk(plugin, world, x >> 4, z >> 4, () -> place(world, region, x, z, settings));
    }

    private void place(World world, SnowRegion region, int x, int z, AccumulationSettings settings) {
        if (!world.isChunkLoaded(x >> 4, z >> 4) || tracked.size() >= settings.maxSnowBlocks()) {
            return;
        }
        Cuboid area = region.area();
        int top = world.getHighestBlockYAt(x, z, HeightMap.MOTION_BLOCKING);
        Block ground = world.getBlockAt(x, top, z);
        Block above = ground.getRelative(BlockFace.UP);

        // A thin snow layer does not block motion, so the snow can sit just above the height map.
        if (above.getType() == Material.SNOW) {
            grow(above, settings);
            return;
        }
        if (ground.getType() == Material.SNOW) {
            grow(ground, settings);
            return;
        }
        if (!area.containsY(above.getY()) || !above.getType().isAir() || ground.isLiquid()) {
            return;
        }
        BlockData snow = Material.SNOW.createBlockData();
        if (!snow.isSupported(above)) {
            return;
        }
        above.setBlockData(snow, false);
        tracked.put(key(above), region.name());
        dirty = true;
    }

    private void grow(Block block, AccumulationSettings settings) {
        if (!tracked.containsKey(key(block)) || !(block.getBlockData() instanceof Snow snow)) {
            return;
        }
        int next = SnowLayers.grow(snow.getLayers(), Math.min(settings.maxLayers(), snow.getMaximumLayers()));
        if (next < 0) {
            return;
        }
        snow.setLayers(next);
        block.setBlockData(snow, false);
    }

    private void meltSome(String region, int limit) {
        if (limit <= 0) {
            return;
        }
        int picked = 0;
        for (Map.Entry<BlockKey, String> entry : tracked.entrySet()) {
            if (!entry.getValue().equalsIgnoreCase(region)) {
                continue;
            }
            BlockKey key = entry.getKey();
            World world = Bukkit.getWorld(key.world());
            // Skip snow in unloaded chunks, so it does not block the melt of snow that can melt now.
            if (world == null || !loaded(world, key.chunkX(), key.chunkZ())) {
                continue;
            }
            SchedulerUtils.runAtChunk(plugin, world, key.chunkX(), key.chunkZ(), () -> meltOne(world, key));
            if (++picked >= limit) {
                break;
            }
        }
    }

    /** Snow whose region was removed by hand from regions.yml melts on its own. */
    private void meltOrphans(AccumulationSettings settings) {
        List<String> orphans = new ArrayList<>();
        for (String owner : tracked.values()) {
            if (!orphans.contains(owner) && plugin.regions().find(owner).isEmpty()) {
                orphans.add(owner);
            }
        }
        for (String owner : orphans) {
            meltSome(owner, Math.max(1, settings.meltPerCycle()));
        }
    }

    private void meltOne(World world, BlockKey key) {
        if (!world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }
        Block block = world.getBlockAt(key.x(), key.y(), key.z());
        if (!(block.getBlockData() instanceof Snow snow)) {
            untrack(key);
            return;
        }
        int next = SnowLayers.melt(snow.getLayers());
        if (next <= 0) {
            block.setType(Material.AIR, false);
            untrack(key);
            return;
        }
        snow.setLayers(next);
        block.setBlockData(snow, false);
    }

    /**
     * Removes all snow that RexSnow placed, in one region or everywhere when the name is null.
     * Snow in chunks that are not loaded stays tracked and is removed when the chunk is next loaded
     * and melted.
     *
     * @return how many blocks were queued for removal
     */
    public int meltAll(String region) {
        Map<String, Map<Long, List<BlockKey>>> byWorld = new HashMap<>();
        int queued = 0;
        for (Map.Entry<BlockKey, String> entry : tracked.entrySet()) {
            if (region != null && !entry.getValue().equalsIgnoreCase(region)) {
                continue;
            }
            BlockKey key = entry.getKey();
            long chunk = ((long) key.chunkX() << 32) ^ (key.chunkZ() & 0xffffffffL);
            byWorld.computeIfAbsent(key.world(), ignored -> new HashMap<>())
                    .computeIfAbsent(chunk, ignored -> new ArrayList<>())
                    .add(key);
            queued++;
        }
        for (Map.Entry<String, Map<Long, List<BlockKey>>> worldEntry : byWorld.entrySet()) {
            World world = Bukkit.getWorld(worldEntry.getKey());
            if (world == null) {
                continue;
            }
            for (List<BlockKey> keys : worldEntry.getValue().values()) {
                BlockKey first = keys.get(0);
                SchedulerUtils.runAtChunk(plugin, world, first.chunkX(), first.chunkZ(), () -> {
                    for (BlockKey key : keys) {
                        removeNow(world, key);
                    }
                });
            }
        }
        return queued;
    }

    private void removeNow(World world, BlockKey key) {
        if (!world.isChunkLoaded(key.chunkX(), key.chunkZ())) {
            return;
        }
        Block block = world.getBlockAt(key.x(), key.y(), key.z());
        if (block.getType() == Material.SNOW) {
            block.setType(Material.AIR, false);
        }
        untrack(key);
    }

    /** On Paper and Purpur the main thread may still change blocks while the plugin shuts down. */
    private void clearLoadedNow() {
        for (BlockKey key : List.copyOf(tracked.keySet())) {
            World world = Bukkit.getWorld(key.world());
            if (world != null) {
                removeNow(world, key);
            }
        }
    }

    public synchronized void load() {
        tracked.clear();
        if (!file.exists()) {
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection blocks = yaml.getConfigurationSection("blocks");
        if (blocks == null) {
            return;
        }
        for (String region : blocks.getKeys(false)) {
            for (String raw : blocks.getStringList(region)) {
                BlockKey key = BlockKey.parse(raw);
                if (key != null) {
                    tracked.put(key, region);
                }
            }
        }
    }

    public synchronized void save() {
        dirty = false;
        Map<String, List<String>> byRegion = new HashMap<>();
        for (Map.Entry<BlockKey, String> entry : tracked.entrySet()) {
            byRegion.computeIfAbsent(entry.getValue(), ignored -> new ArrayList<>()).add(entry.getKey().serialize());
        }
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().setHeader(List.of(
                "Snow layers that RexSnow placed. RexSnow uses this list to melt only its own snow.",
                "Do not edit while the server is running."));
        for (Map.Entry<String, List<String>> entry : byRegion.entrySet()) {
            yaml.set("blocks." + entry.getKey(), entry.getValue());
        }
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                throw new IOException("could not create " + plugin.getDataFolder());
            }
            yaml.save(file);
        } catch (IOException failure) {
            dirty = true;
            plugin.getLogger().warning("Could not save snow-data.yml: " + failure.getMessage());
        }
    }

    private void untrack(BlockKey key) {
        if (tracked.remove(key) != null) {
            dirty = true;
        }
    }

    private static BlockKey key(Block block) {
        return new BlockKey(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
    }

    private static boolean loaded(World world, int chunkX, int chunkZ) {
        try {
            return world.isChunkLoaded(chunkX, chunkZ);
        } catch (RuntimeException wrongThread) {
            // If a server refuses the check off-region, let the region task check it instead.
            return true;
        }
    }

    private void stopTasks() {
        SchedulerUtils.cancel(cycleTask);
        SchedulerUtils.cancel(saveTask);
        cycleTask = null;
        saveTask = null;
    }
}
