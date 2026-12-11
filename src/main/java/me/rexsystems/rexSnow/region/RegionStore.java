package me.rexsystems.rexSnow.region;

import me.rexsystems.rexSnow.RexSnow;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Regions live in {@code regions.yml}. Readers get an immutable list, so any thread can check them.
 */
public final class RegionStore {

    private final RexSnow plugin;
    private final File file;
    private volatile List<SnowRegion> regions = List.of();

    public RegionStore(RexSnow plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "regions.yml");
    }

    public synchronized void load() {
        if (!file.exists()) {
            regions = List.of();
            return;
        }
        YamlConfiguration yaml = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection root = yaml.getConfigurationSection("regions");
        List<SnowRegion> loaded = new ArrayList<>();
        if (root != null) {
            for (String name : root.getKeys(false)) {
                ConfigurationSection section = root.getConfigurationSection(name);
                if (section == null || !SnowRegion.validName(name)) {
                    plugin.getLogger().warning("Skipping region '" + name + "' in regions.yml.");
                    continue;
                }
                String world = section.getString("world");
                List<Integer> min = section.getIntegerList("min");
                List<Integer> max = section.getIntegerList("max");
                if (world == null || world.isBlank() || min.size() != 3 || max.size() != 3) {
                    plugin.getLogger().warning("Region '" + name + "' needs world, min: [x, y, z] and max: [x, y, z].");
                    continue;
                }
                Cuboid area = Cuboid.of(world, min.get(0), min.get(1), min.get(2), max.get(0), max.get(1), max.get(2));
                loaded.add(new SnowRegion(name, area,
                        section.getBoolean("snowfall", true),
                        section.getBoolean("accumulate", false)));
            }
        }
        loaded.sort(Comparator.comparing(SnowRegion::name, String.CASE_INSENSITIVE_ORDER));
        regions = List.copyOf(loaded);
    }

    public List<SnowRegion> all() {
        return regions;
    }

    public Optional<SnowRegion> find(String name) {
        if (name == null) {
            return Optional.empty();
        }
        for (SnowRegion region : regions) {
            if (region.name().equalsIgnoreCase(name)) {
                return Optional.of(region);
            }
        }
        return Optional.empty();
    }

    /** Adds the region, or replaces the one with the same name. */
    public synchronized void put(SnowRegion region) {
        List<SnowRegion> next = new ArrayList<>();
        for (SnowRegion existing : regions) {
            if (!existing.name().equalsIgnoreCase(region.name())) {
                next.add(existing);
            }
        }
        next.add(region);
        next.sort(Comparator.comparing(SnowRegion::name, String.CASE_INSENSITIVE_ORDER));
        regions = List.copyOf(next);
        save();
    }

    public synchronized boolean remove(String name) {
        List<SnowRegion> next = new ArrayList<>(regions);
        boolean removed = next.removeIf(region -> region.name().equalsIgnoreCase(name));
        if (removed) {
            regions = List.copyOf(next);
            save();
        }
        return removed;
    }

    public boolean snowfallAt(String world, int x, int y, int z) {
        for (SnowRegion region : regions) {
            if (region.snowfall() && region.area().contains(world, x, y, z)) {
                return true;
            }
        }
        return false;
    }

    private void save() {
        YamlConfiguration yaml = new YamlConfiguration();
        for (SnowRegion region : regions) {
            String path = "regions." + region.name();
            Cuboid area = region.area();
            yaml.set(path + ".world", area.world());
            yaml.set(path + ".min", List.of(area.minX(), area.minY(), area.minZ()));
            yaml.set(path + ".max", List.of(area.maxX(), area.maxY(), area.maxZ()));
            yaml.set(path + ".snowfall", region.snowfall());
            yaml.set(path + ".accumulate", region.accumulate());
        }
        try {
            if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
                throw new IOException("could not create " + plugin.getDataFolder());
            }
            yaml.save(file);
        } catch (IOException failure) {
            plugin.getLogger().warning("Could not save regions.yml: " + failure.getMessage());
        }
    }
}
