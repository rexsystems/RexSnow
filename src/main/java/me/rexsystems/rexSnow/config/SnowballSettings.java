package me.rexsystems.rexSnow.config;

import java.util.List;

public record SnowballSettings(
        boolean enabled,
        List<String> worlds,
        double damage,
        boolean affectPlayers,
        boolean affectMobs,
        double knockback,
        double knockbackY,
        int freezeTicks,
        int cooldownTicks,
        boolean hitParticles,
        SoundSpec hitSound
) {
}
