package me.rexsystems.rexSnow.region;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CuboidTest {

    @Test
    void cornersAreSortedAndInside() {
        Cuboid area = Cuboid.of("world", 10, 80, -5, -2, 60, 3);
        assertEquals(-2, area.minX());
        assertEquals(10, area.maxX());
        assertEquals(60, area.minY());
        assertEquals(80, area.maxY());
        assertTrue(area.contains("world", 10, 80, 3));
        assertTrue(area.contains("WORLD", -2, 60, -5));
        assertFalse(area.contains("world", 11, 70, 0));
        assertFalse(area.contains("world_nether", 0, 70, 0));
    }

    @Test
    void sizesCountBothCorners() {
        Cuboid area = Cuboid.of("world", 0, 0, 0, 9, 4, 19);
        assertEquals(10, area.sizeX());
        assertEquals(5, area.sizeY());
        assertEquals(20, area.sizeZ());
        assertEquals(200, area.columns());
        assertEquals(1000, area.volume());
    }

    @Test
    void regionNames() {
        assertTrue(SnowRegion.validName("spawn_square-1"));
        assertFalse(SnowRegion.validName("has space"));
        assertFalse(SnowRegion.validName(""));
        assertFalse(SnowRegion.validName("a".repeat(33)));
        assertFalse(SnowRegion.validName("dots.not.allowed"));
    }
}
