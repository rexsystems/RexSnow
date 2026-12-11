package me.rexsystems.rexSnow.accumulation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BlockKeyTest {

    @Test
    void roundTrip() {
        BlockKey key = new BlockKey("world", -17, 64, 33);
        assertEquals(key, BlockKey.parse(key.serialize()));
        assertEquals(-2, key.chunkX());
        assertEquals(2, key.chunkZ());
    }

    @Test
    void worldNameMayContainSeparator() {
        BlockKey key = new BlockKey("odd;name", 1, 2, 3);
        assertEquals(key, BlockKey.parse(key.serialize()));
    }

    @Test
    void rejectsBrokenInput() {
        assertNull(BlockKey.parse(null));
        assertNull(BlockKey.parse("world;1;2"));
        assertNull(BlockKey.parse("world;a;2;3"));
        assertNull(BlockKey.parse(";1;2;3"));
    }

    @Test
    void layerMath() {
        assertEquals(2, SnowLayers.grow(1, 3));
        assertEquals(3, SnowLayers.grow(2, 3));
        assertEquals(-1, SnowLayers.grow(3, 3));
        assertEquals(-1, SnowLayers.grow(8, 20));
        assertEquals(1, SnowLayers.clampMax(0));
        assertEquals(8, SnowLayers.clampMax(12));
        assertEquals(0, SnowLayers.melt(1));
        assertEquals(2, SnowLayers.melt(3));
    }
}
