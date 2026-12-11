package me.rexsystems.rexSnow.config;

import java.util.List;

public record JoinSettings(
        boolean enabled,
        List<String> worlds,
        int delayTicks,
        int particles,
        SoundSpec sound,
        boolean titleEnabled,
        String title,
        String subtitle,
        int fadeInTicks,
        int stayTicks,
        int fadeOutTicks,
        String message
) {
}
