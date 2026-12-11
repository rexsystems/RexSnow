package me.rexsystems.rexSnow.config;

import me.rexsystems.rexSnow.snowfall.BiomeMode;
import me.rexsystems.rexSnow.snowfall.Densities;
import org.bukkit.Particle;

import java.util.List;
import java.util.Set;

public record SnowfallSettings(
        boolean enabled,
        boolean defaultEnabled,
        Densities densities,
        Particle particle,
        int periodTicks,
        double radius,
        double minHeight,
        double maxHeight,
        double fallSpeed,
        double windX,
        double windZ,
        double windJitter,
        boolean onlyOutdoors,
        boolean requireStorm,
        List<String> worlds,
        boolean regionsOnly,
        BiomeMode biomeMode,
        double coldThreshold,
        Set<String> biomes
) {
}
