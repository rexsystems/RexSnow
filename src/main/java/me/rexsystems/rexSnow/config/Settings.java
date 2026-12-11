package me.rexsystems.rexSnow.config;

import java.util.List;
import java.util.Map;

public record Settings(
        SnowfallSettings snowfall,
        AccumulationSettings accumulation,
        SnowballSettings snowballs,
        JoinSettings join,
        Map<String, String> messages,
        List<String> help
) {
}
