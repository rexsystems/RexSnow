package me.rexsystems.rexSnow.accumulation;

/**
 * One block position, saved as {@code world;x;y;z}.
 */
public record BlockKey(String world, int x, int y, int z) {

    public int chunkX() {
        return x >> 4;
    }

    public int chunkZ() {
        return z >> 4;
    }

    public String serialize() {
        return world + ";" + x + ";" + y + ";" + z;
    }

    /** Parses a saved key, or returns null. The world name may itself contain {@code ;}. */
    public static BlockKey parse(String raw) {
        if (raw == null) {
            return null;
        }
        int third = raw.lastIndexOf(';');
        int second = third <= 0 ? -1 : raw.lastIndexOf(';', third - 1);
        int first = second <= 0 ? -1 : raw.lastIndexOf(';', second - 1);
        if (first <= 0) {
            return null;
        }
        try {
            String world = raw.substring(0, first);
            int x = Integer.parseInt(raw.substring(first + 1, second).trim());
            int y = Integer.parseInt(raw.substring(second + 1, third).trim());
            int z = Integer.parseInt(raw.substring(third + 1).trim());
            return new BlockKey(world, x, y, z);
        } catch (NumberFormatException invalid) {
            return null;
        }
    }
}
