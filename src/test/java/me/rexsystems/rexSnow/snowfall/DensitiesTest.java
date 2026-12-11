package me.rexsystems.rexSnow.snowfall;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DensitiesTest {

    @Test
    void resolvesKnownAndFallsBackForUnknown() {
        Map<String, Integer> raw = new LinkedHashMap<>();
        raw.put("Light", 4);
        raw.put("blizzard", 999);
        Densities densities = new Densities(raw, "light");
        assertEquals(List.of("light", "blizzard"), densities.names());
        assertTrue(densities.has("LIGHT"));
        assertEquals(4, densities.particles("light"));
        assertEquals(Densities.MAX_PARTICLES, densities.particles("blizzard"));
        assertEquals("light", densities.resolve("gone"));
        assertEquals(4, densities.particles(null));
    }

    @Test
    void missingDefaultUsesFirstLevel() {
        Map<String, Integer> raw = new LinkedHashMap<>();
        raw.put("soft", 3);
        raw.put("hard", 9);
        assertEquals("soft", new Densities(raw, "normal").defaultLevel());
    }

    @Test
    void emptyConfigGetsBuiltInLevels() {
        Densities densities = new Densities(Map.of(), "normal");
        assertEquals("normal", densities.defaultLevel());
        assertFalse(densities.names().isEmpty());
    }

    @Test
    void biomeModes() {
        assertEquals(BiomeMode.COLD, BiomeMode.parse(" Cold "));
        assertEquals(BiomeMode.LIST, BiomeMode.parse("list"));
        assertEquals(BiomeMode.ANY, BiomeMode.parse("whatever"));
        assertEquals(BiomeMode.ANY, BiomeMode.parse(null));
    }
}
