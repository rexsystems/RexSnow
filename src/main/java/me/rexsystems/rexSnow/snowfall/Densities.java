package me.rexsystems.rexSnow.snowfall;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Named snowfall levels and how many particles each one spawns per cycle.
 */
public final class Densities {

    public static final int MAX_PARTICLES = 200;

    private final Map<String, Integer> levels;
    private final String fallback;

    public Densities(Map<String, Integer> raw, String defaultLevel) {
        Map<String, Integer> cleaned = new LinkedHashMap<>();
        if (raw != null) {
            for (Map.Entry<String, Integer> entry : raw.entrySet()) {
                if (entry.getKey() == null || entry.getKey().isBlank() || entry.getValue() == null) {
                    continue;
                }
                int count = Math.max(0, Math.min(MAX_PARTICLES, entry.getValue()));
                cleaned.put(entry.getKey().trim().toLowerCase(Locale.ROOT), count);
            }
        }
        if (cleaned.isEmpty()) {
            cleaned.put("light", 6);
            cleaned.put("normal", 14);
            cleaned.put("heavy", 28);
        }
        this.levels = Collections.unmodifiableMap(cleaned);
        String wanted = defaultLevel == null ? "" : defaultLevel.trim().toLowerCase(Locale.ROOT);
        this.fallback = cleaned.containsKey(wanted) ? wanted : cleaned.keySet().iterator().next();
    }

    public String defaultLevel() {
        return fallback;
    }

    public boolean has(String level) {
        return level != null && levels.containsKey(level.trim().toLowerCase(Locale.ROOT));
    }

    /** The level to use: the given one when it exists, the default otherwise. */
    public String resolve(String level) {
        return has(level) ? level.trim().toLowerCase(Locale.ROOT) : fallback;
    }

    public int particles(String level) {
        return levels.get(resolve(level));
    }

    public List<String> names() {
        return List.copyOf(levels.keySet());
    }
}
