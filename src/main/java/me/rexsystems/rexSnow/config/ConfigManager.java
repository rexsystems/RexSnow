package me.rexsystems.rexSnow.config;

import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.accumulation.SnowLayers;
import me.rexsystems.rexSnow.snowfall.BiomeMode;
import me.rexsystems.rexSnow.snowfall.Densities;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class ConfigManager {

    private final RexSnow plugin;
    private volatile Settings settings;

    public ConfigManager(RexSnow plugin) {
        this.plugin = plugin;
    }

    public void load() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        new ConfigAutoUpdater(plugin).update();
        plugin.reloadConfig();
        this.settings = read(plugin.getConfig());
    }

    public Settings settings() {
        return settings;
    }

    private Settings read(FileConfiguration config) {
        Map<String, String> messages = new HashMap<>();
        ConfigurationSection messageSection = config.getConfigurationSection("messages");
        if (messageSection != null) {
            for (String key : messageSection.getKeys(false)) {
                if (messageSection.isString(key)) {
                    messages.put(key, messageSection.getString(key, ""));
                }
            }
        }
        messages.putIfAbsent("prefix", "<gray>[<aqua>Snow</aqua>]</gray> ");
        List<String> help = config.getStringList("messages.help");
        return new Settings(
                readSnowfall(config),
                readAccumulation(config),
                readSnowballs(config),
                readJoin(config),
                Map.copyOf(messages),
                List.copyOf(help)
        );
    }

    private SnowfallSettings readSnowfall(FileConfiguration config) {
        Map<String, Integer> levels = new LinkedHashMap<>();
        ConfigurationSection section = config.getConfigurationSection("snowfall.densities");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                levels.put(key, section.getInt(key, 0));
            }
        }
        Densities densities = new Densities(levels, config.getString("snowfall.default-density", "normal"));

        String particleName = config.getString("snowfall.particle", "SNOWFLAKE");
        Particle particle = particle(particleName);

        double minHeight = config.getDouble("snowfall.min-height", 2D);
        double maxHeight = config.getDouble("snowfall.max-height", 10D);
        if (maxHeight < minHeight) {
            double swap = minHeight;
            minHeight = maxHeight;
            maxHeight = swap;
        }

        Set<String> biomes = new HashSet<>();
        for (String biome : config.getStringList("snowfall.biomes.list")) {
            if (biome == null || biome.isBlank()) {
                continue;
            }
            String key = biome.trim().toLowerCase(Locale.ROOT);
            biomes.add(key.contains(":") ? key : "minecraft:" + key);
        }

        return new SnowfallSettings(
                config.getBoolean("snowfall.enabled", true),
                config.getBoolean("snowfall.default-enabled", true),
                densities,
                particle,
                clamp(config.getInt("snowfall.period-ticks", 4), 1, 100),
                clamp(config.getDouble("snowfall.radius", 12D), 1D, 48D),
                clamp(minHeight, -16D, 64D),
                clamp(maxHeight, -16D, 64D),
                clamp(config.getDouble("snowfall.fall-speed", 0.12D), 0D, 2D),
                clamp(config.getDouble("snowfall.wind-x", 0.02D), -2D, 2D),
                clamp(config.getDouble("snowfall.wind-z", 0D), -2D, 2D),
                clamp(config.getDouble("snowfall.wind-jitter", 0.03D), 0D, 1D),
                config.getBoolean("snowfall.only-outdoors", true),
                config.getBoolean("snowfall.require-storm", false),
                List.copyOf(config.getStringList("snowfall.worlds")),
                config.getBoolean("snowfall.regions-only", false),
                BiomeMode.parse(config.getString("snowfall.biomes.mode", "any")),
                config.getDouble("snowfall.biomes.cold-threshold", 0.15D),
                Set.copyOf(biomes)
        );
    }

    private AccumulationSettings readAccumulation(FileConfiguration config) {
        String mode = config.getString("accumulation.mode", "always");
        return new AccumulationSettings(
                config.getBoolean("accumulation.enabled", true),
                mode != null && mode.trim().equalsIgnoreCase("storm"),
                clamp(config.getInt("accumulation.interval-ticks", 20), 1, 1200),
                clamp(config.getInt("accumulation.columns-per-cycle", 6), 0, 256),
                SnowLayers.clampMax(config.getInt("accumulation.max-layers", 3)),
                clamp(config.getInt("accumulation.max-snow-blocks", 5000), 0, 200000),
                config.getBoolean("accumulation.melt.enabled", true),
                clamp(config.getInt("accumulation.melt.blocks-per-cycle", 10), 0, 1024),
                config.getBoolean("accumulation.clear-on-disable", false)
        );
    }

    private SnowballSettings readSnowballs(FileConfiguration config) {
        return new SnowballSettings(
                config.getBoolean("snowballs.enabled", true),
                List.copyOf(config.getStringList("snowballs.worlds")),
                clamp(config.getDouble("snowballs.damage", 1D), 0D, 100D),
                config.getBoolean("snowballs.affect-players", true),
                config.getBoolean("snowballs.affect-mobs", false),
                clamp(config.getDouble("snowballs.knockback", 0.35D), 0D, 5D),
                clamp(config.getDouble("snowballs.knockback-y", 0.18D), 0D, 5D),
                // 140 frozen ticks would start freeze damage, so the frost stays visual.
                clamp(config.getInt("snowballs.freeze-ticks", 60), 0, 139),
                clamp(config.getInt("snowballs.cooldown-ticks", 0), 0, 1200),
                config.getBoolean("snowballs.hit-particles", true),
                sound(config, "snowballs.hit-sound")
        );
    }

    private JoinSettings readJoin(FileConfiguration config) {
        return new JoinSettings(
                config.getBoolean("join-effects.enabled", true),
                List.copyOf(config.getStringList("join-effects.worlds")),
                clamp(config.getInt("join-effects.delay-ticks", 20), 1, 1200),
                clamp(config.getInt("join-effects.particles", 40), 0, 500),
                sound(config, "join-effects.sound"),
                config.getBoolean("join-effects.title.enabled", false),
                config.getString("join-effects.title.title", ""),
                config.getString("join-effects.title.subtitle", ""),
                clamp(config.getInt("join-effects.title.fade-in-ticks", 10), 0, 200),
                clamp(config.getInt("join-effects.title.stay-ticks", 50), 0, 600),
                clamp(config.getInt("join-effects.title.fade-out-ticks", 20), 0, 200),
                config.getString("join-effects.message", "")
        );
    }

    private SoundSpec sound(FileConfiguration config, String path) {
        String key = config.getString(path + ".sound", "");
        SoundSpec spec = SoundSpec.of(
                config.getBoolean(path + ".enabled", true),
                key,
                (float) clamp(config.getDouble(path + ".volume", 1D), 0D, 10D),
                (float) clamp(config.getDouble(path + ".pitch", 1D), 0.5D, 2D));
        if (config.getBoolean(path + ".enabled", true) && key != null && !key.isBlank() && !spec.enabled()) {
            plugin.getLogger().warning("Sound '" + key + "' at " + path + " is not a valid sound key. It is turned off.");
        }
        return spec;
    }

    private Particle particle(String name) {
        if (name != null) {
            try {
                Particle particle = Particle.valueOf(name.trim().toUpperCase(Locale.ROOT));
                if (particle.getDataType() == Void.class) {
                    return particle;
                }
                plugin.getLogger().warning("Particle " + name + " needs extra data. Using SNOWFLAKE.");
            } catch (IllegalArgumentException unknown) {
                plugin.getLogger().warning("Unknown particle " + name + ". Using SNOWFLAKE.");
            }
        }
        return Particle.SNOWFLAKE;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clamp(double value, double min, double max) {
        if (Double.isNaN(value)) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
