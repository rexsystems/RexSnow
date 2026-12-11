package me.rexsystems.rexSnow.util;

import java.util.List;
import java.util.Locale;

/**
 * A world list from the config. {@code "*"} allows every world, a plain name allows that world,
 * and a name that starts with {@code "!"} blocks it, even when {@code "*"} is present.
 * An empty list allows every world.
 */
public final class WorldFilter {

    private WorldFilter() {
    }

    public static boolean matches(List<String> entries, String world) {
        if (world == null) {
            return false;
        }
        if (entries == null || entries.isEmpty()) {
            return true;
        }
        String name = world.toLowerCase(Locale.ROOT);
        boolean allowed = false;
        for (String raw : entries) {
            if (raw == null) {
                continue;
            }
            String entry = raw.trim().toLowerCase(Locale.ROOT);
            if (entry.isEmpty()) {
                continue;
            }
            if (entry.startsWith("!")) {
                if (entry.substring(1).equals(name)) {
                    return false;
                }
            } else if (entry.equals("*") || entry.equals(name)) {
                allowed = true;
            }
        }
        return allowed;
    }
}
