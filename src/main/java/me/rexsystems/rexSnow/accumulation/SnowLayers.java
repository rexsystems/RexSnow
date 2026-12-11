package me.rexsystems.rexSnow.accumulation;

/**
 * Layer math for snow. Minecraft snow has 1 to 8 layers.
 */
public final class SnowLayers {

    public static final int MIN = 1;
    public static final int MAX = 8;

    private SnowLayers() {
    }

    public static int clampMax(int configured) {
        return Math.max(MIN, Math.min(MAX, configured));
    }

    /** The next layer count when snow builds up, or -1 when it is already at the cap. */
    public static int grow(int current, int cap) {
        int limit = clampMax(cap);
        if (current >= limit) {
            return -1;
        }
        return Math.max(MIN, current + 1);
    }

    /** The layer count after one melt step. 0 means the snow is gone. */
    public static int melt(int current) {
        return Math.max(0, current - 1);
    }
}
