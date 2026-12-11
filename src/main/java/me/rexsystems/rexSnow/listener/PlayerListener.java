package me.rexsystems.rexSnow.listener;

import me.rexsystems.rexSnow.RexSnow;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class PlayerListener implements Listener {

    private final RexSnow plugin;

    public PlayerListener(RexSnow plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.prefs().load(player);
        plugin.snowfall().start(player);
        plugin.joinEffects().play(player);
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        plugin.snowfall().stop(player.getUniqueId());
        plugin.prefs().forget(player.getUniqueId());
        plugin.command().forget(player.getUniqueId());
    }
}
