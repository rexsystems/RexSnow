package me.rexsystems.rexSnow.snowfall;

import java.util.Locale;

/**
 * Where snowfall shows by biome: everywhere, only in cold biomes, or only in listed biomes.
 */
public enum BiomeMode {
    ANY,
    COLD,
    LIST;

    public static BiomeMode parse(String value) {
        if (value == null) {
            return ANY;
        }
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "cold" -> COLD;
            case "list" -> LIST;
            default -> ANY;
        };
    }
}
