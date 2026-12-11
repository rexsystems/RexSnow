package me.rexsystems.rexSnow.region;

import java.util.regex.Pattern;

/**
 * A named area. {@code snowfall} lets players see snow there when the config limits snowfall to
 * regions. {@code accumulate} lets snow layers build up on the ground there.
 */
public record SnowRegion(String name, Cuboid area, boolean snowfall, boolean accumulate) {

    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9_-]{1,32}");

    public static boolean validName(String name) {
        return name != null && NAME.matcher(name).matches();
    }

    public SnowRegion withSnowfall(boolean value) {
        return new SnowRegion(name, area, value, accumulate);
    }

    public SnowRegion withAccumulate(boolean value) {
        return new SnowRegion(name, area, snowfall, value);
    }
}
