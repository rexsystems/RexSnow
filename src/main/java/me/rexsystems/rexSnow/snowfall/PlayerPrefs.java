package me.rexsystems.rexSnow.snowfall;

import me.rexsystems.rexSnow.RexSnow;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Each player's snowfall choice. It is kept on the player, so it survives restarts with no extra file.
 */
public final class PlayerPrefs {

    public record Pref(Boolean enabled, String density) {
    }

    private final RexSnow plugin;
    private final NamespacedKey enabledKey;
    private final NamespacedKey densityKey;
    private final Map<UUID, Pref> cache = new ConcurrentHashMap<>();

    public PlayerPrefs(RexSnow plugin) {
        this.plugin = plugin;
        this.enabledKey = new NamespacedKey(plugin, "snowfall_enabled");
        this.densityKey = new NamespacedKey(plugin, "snowfall_density");
    }

    /** Reads the saved choice. Call on the player's own thread. */
    public void load(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        Byte enabled = data.get(enabledKey, PersistentDataType.BYTE);
        String density = data.get(densityKey, PersistentDataType.STRING);
        cache.put(player.getUniqueId(), new Pref(enabled == null ? null : enabled != 0, density));
    }

    public void forget(UUID uuid) {
        cache.remove(uuid);
    }

    public boolean enabled(Player player) {
        Pref pref = cache.get(player.getUniqueId());
        if (pref == null || pref.enabled() == null) {
            return plugin.settings().snowfall().defaultEnabled();
        }
        return pref.enabled();
    }

    public String density(Player player) {
        Pref pref = cache.get(player.getUniqueId());
        return plugin.settings().snowfall().densities().resolve(pref == null ? null : pref.density());
    }

    public void setEnabled(Player player, boolean enabled) {
        Pref old = cache.get(player.getUniqueId());
        cache.put(player.getUniqueId(), new Pref(enabled, old == null ? null : old.density()));
        player.getPersistentDataContainer().set(enabledKey, PersistentDataType.BYTE, (byte) (enabled ? 1 : 0));
    }

    public void setDensity(Player player, String density) {
        Pref old = cache.get(player.getUniqueId());
        cache.put(player.getUniqueId(), new Pref(old == null ? null : old.enabled(), density));
        player.getPersistentDataContainer().set(densityKey, PersistentDataType.STRING, density);
    }
}
