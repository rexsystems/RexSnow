package me.rexsystems.rexSnow.snowfall;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.config.SnowfallSettings;
import me.rexsystems.rexSnow.util.SchedulerUtils;
import me.rexsystems.rexSnow.util.WorldFilter;
import org.bukkit.HeightMap;
import org.bukkit.Keyed;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Runs one small task per player on that player's own scheduler. Particles are sent only to that
 * player, so nobody else's client draws them and the server never ticks them.
 */
public final class SnowfallManager {

    private final RexSnow plugin;
    private final Map<UUID, ScheduledTask> tasks = new ConcurrentHashMap<>();

    public SnowfallManager(RexSnow plugin) {
        this.plugin = plugin;
    }

    public void start(Player player) {
        UUID uuid = player.getUniqueId();
        stop(uuid);
        long period = plugin.settings().snowfall().periodTicks();
        ScheduledTask[] holder = new ScheduledTask[1];
        ScheduledTask task = SchedulerUtils.runForEntityTimer(plugin, player,
                scheduled -> tick(player),
                () -> {
                    if (holder[0] != null) {
                        tasks.remove(uuid, holder[0]);
                    }
                },
                period, period);
        if (task != null) {
            holder[0] = task;
            tasks.put(uuid, task);
        }
    }

    public void stop(UUID uuid) {
        SchedulerUtils.cancel(tasks.remove(uuid));
    }

    public void stopAll() {
        for (ScheduledTask task : tasks.values()) {
            SchedulerUtils.cancel(task);
        }
        tasks.clear();
    }

    /** Restarts every player's task, for a reload that may change the period. */
    public void restartAll() {
        stopAll();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            SchedulerUtils.runForEntity(plugin, player, () -> start(player));
        }
    }

    private void tick(Player player) {
        if (!player.isOnline()) {
            return;
        }
        SnowfallSettings settings = plugin.settings().snowfall();
        if (!settings.enabled() || !plugin.prefs().enabled(player)) {
            return;
        }
        int count = settings.densities().particles(plugin.prefs().density(player));
        if (count <= 0) {
            return;
        }
        Location location = player.getLocation();
        World world = location.getWorld();
        if (world == null || !WorldFilter.matches(settings.worlds(), world.getName())) {
            return;
        }
        if (settings.requireStorm() && !world.hasStorm()) {
            return;
        }
        int bx = location.getBlockX();
        int by = location.getBlockY();
        int bz = location.getBlockZ();
        if (settings.onlyOutdoors() && world.getHighestBlockYAt(bx, bz, HeightMap.MOTION_BLOCKING) > by + 1) {
            return;
        }
        if (settings.regionsOnly() && !plugin.regions().snowfallAt(world.getName(), bx, by, bz)) {
            return;
        }
        if (!biomeAllows(settings, world.getBlockAt(bx, by, bz))) {
            return;
        }
        spawn(player, settings, location, count);
    }

    private boolean biomeAllows(SnowfallSettings settings, Block block) {
        return switch (settings.biomeMode()) {
            case ANY -> true;
            case COLD -> block.getTemperature() <= settings.coldThreshold();
            case LIST -> {
                // Read the key through Keyed so this works whether Biome is an enum or a registry type.
                Keyed biome = block.getBiome();
                yield settings.biomes().contains(biome.getKey().toString());
            }
        };
    }

    private void spawn(Player player, SnowfallSettings settings, Location center, int count) {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        double radius = settings.radius();
        double heightSpan = settings.maxHeight() - settings.minHeight();
        double jitter = settings.windJitter();
        for (int i = 0; i < count; i++) {
            double distance = radius * Math.sqrt(random.nextDouble());
            double angle = random.nextDouble() * Math.PI * 2D;
            double x = center.getX() + Math.cos(angle) * distance;
            double z = center.getZ() + Math.sin(angle) * distance;
            double y = center.getY() + settings.minHeight() + random.nextDouble() * heightSpan;
            double vx = settings.windX() + (jitter > 0D ? random.nextDouble(-jitter, jitter) : 0D);
            double vz = settings.windZ() + (jitter > 0D ? random.nextDouble(-jitter, jitter) : 0D);
            // A count of 0 makes the offsets the particle's motion, so the flakes drift down.
            player.spawnParticle(settings.particle(), x, y, z, 0, vx, -settings.fallSpeed(), vz, 1D);
        }
    }
}
