package me.rexsystems.rexSnow.util;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldFilterTest {

    @Test
    void starAllowsEveryWorldExceptBlocked() {
        List<String> list = List.of("*", "!world_nether");
        assertTrue(WorldFilter.matches(list, "world"));
        assertTrue(WorldFilter.matches(list, "spawn"));
        assertFalse(WorldFilter.matches(list, "world_nether"));
        assertFalse(WorldFilter.matches(list, "World_Nether"));
    }

    @Test
    void namedWorldsOnly() {
        List<String> list = List.of("lobby", "winter");
        assertTrue(WorldFilter.matches(list, "Lobby"));
        assertFalse(WorldFilter.matches(list, "world"));
    }

    @Test
    void emptyListAllowsAll() {
        assertTrue(WorldFilter.matches(List.of(), "world"));
        assertTrue(WorldFilter.matches(null, "world"));
        assertFalse(WorldFilter.matches(List.of("*"), null));
    }
}
