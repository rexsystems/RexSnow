package me.rexsystems.rexSnow.config;

public record AccumulationSettings(
        boolean enabled,
        boolean stormOnly,
        int intervalTicks,
        int columnsPerCycle,
        int maxLayers,
        int maxSnowBlocks,
        boolean meltEnabled,
        int meltPerCycle,
        boolean clearOnDisable
) {
}
