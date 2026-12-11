package me.rexsystems.rexSnow.join;

import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.config.JoinSettings;
import me.rexsystems.rexSnow.util.SchedulerUtils;
import me.rexsystems.rexSnow.util.WorldFilter;
import net.kyori.adventure.title.Title;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.Map;

/**
 * A short burst of snow, a sound, and an optional title when a player joins.
 */
public final class JoinEffects {

    private final RexSnow plugin;

    public JoinEffects(RexSnow plugin) {
        this.plugin = plugin;
    }

    public void play(Player player) {
        JoinSettings settings = plugin.settings().join();
        if (!settings.enabled()) {
            return;
        }
        SchedulerUtils.runForEntityLater(plugin, player, () -> show(player), settings.delayTicks());
    }

    private void show(Player player) {
        JoinSettings settings = plugin.settings().join();
        if (!player.isOnline() || !settings.enabled()
                || !WorldFilter.matches(settings.worlds(), player.getWorld().getName())) {
            return;
        }
        Location at = player.getLocation().add(0D, 1D, 0D);
        if (settings.particles() > 0) {
            player.getWorld().spawnParticle(Particle.SNOWFLAKE, at, settings.particles(), 0.6D, 0.9D, 0.6D, 0.05D);
        }
        settings.sound().play(player);
        Map<String, String> placeholders = Map.of("player", player.getName());
        if (settings.titleEnabled()) {
            Title.Times times = Title.Times.times(
                    Duration.ofMillis(settings.fadeInTicks() * 50L),
                    Duration.ofMillis(settings.stayTicks() * 50L),
                    Duration.ofMillis(settings.fadeOutTicks() * 50L));
            player.showTitle(Title.title(
                    plugin.messages().format(settings.title(), placeholders),
                    plugin.messages().format(settings.subtitle(), placeholders),
                    times));
        }
        if (settings.message() != null && !settings.message().isBlank()) {
            player.sendMessage(plugin.messages().format(settings.message(), placeholders));
        }
    }
}
