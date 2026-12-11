package me.rexsystems.rexSnow.config;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.World;
import org.bukkit.entity.Player;

/**
 * A sound from the config. The name is a sound key such as {@code block.snow.break}.
 */
public record SoundSpec(boolean enabled, Sound sound) {

    public static final SoundSpec NONE = new SoundSpec(false, null);

    public static SoundSpec of(boolean enabled, String key, float volume, float pitch) {
        if (!enabled || key == null || key.isBlank()) {
            return NONE;
        }
        try {
            Key parsed = Key.key(key.trim().toLowerCase(java.util.Locale.ROOT));
            return new SoundSpec(true, Sound.sound(parsed, Sound.Source.PLAYER, volume, pitch));
        } catch (RuntimeException invalid) {
            return NONE;
        }
    }

    public void play(Player player) {
        if (enabled && sound != null && player != null) {
            player.playSound(sound, Sound.Emitter.self());
        }
    }

    public void playAt(World world, double x, double y, double z) {
        if (enabled && sound != null && world != null) {
            world.playSound(sound, x, y, z);
        }
    }
}
