package me.rexsystems.rexSnow;

import me.rexsystems.rexSnow.accumulation.AccumulationListener;
import me.rexsystems.rexSnow.accumulation.AccumulationManager;
import me.rexsystems.rexSnow.command.SnowCommand;
import me.rexsystems.rexSnow.config.ConfigManager;
import me.rexsystems.rexSnow.config.Settings;
import me.rexsystems.rexSnow.join.JoinEffects;
import me.rexsystems.rexSnow.listener.PlayerListener;
import me.rexsystems.rexSnow.region.RegionStore;
import me.rexsystems.rexSnow.snowball.SnowballListener;
import me.rexsystems.rexSnow.snowfall.PlayerPrefs;
import me.rexsystems.rexSnow.snowfall.SnowfallManager;
import me.rexsystems.rexSnow.util.Messages;
import me.rexsystems.rexSnow.util.SchedulerUtils;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class RexSnow extends JavaPlugin {

    private static final int BSTATS_PLUGIN_ID = 36006;

    private ConfigManager configManager;
    private Messages messages;
    private RegionStore regions;
    private PlayerPrefs prefs;
    private SnowfallManager snowfall;
    private AccumulationManager accumulation;
    private JoinEffects joinEffects;
    private SnowCommand command;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(this);
        this.configManager.load();
        this.messages = new Messages(this);
        this.regions = new RegionStore(this);
        this.regions.load();
        this.prefs = new PlayerPrefs(this);
        this.snowfall = new SnowfallManager(this);
        this.accumulation = new AccumulationManager(this);
        this.accumulation.load();
        this.accumulation.start();
        this.joinEffects = new JoinEffects(this);
        this.command = new SnowCommand(this);

        PluginManager plugins = getServer().getPluginManager();
        plugins.registerEvents(new PlayerListener(this), this);
        plugins.registerEvents(new SnowballListener(this), this);
        plugins.registerEvents(new AccumulationListener(accumulation), this);

        PluginCommand pluginCommand = getCommand("rexsnow");
        if (pluginCommand != null) {
            pluginCommand.setExecutor(command);
            pluginCommand.setTabCompleter(command);
        }

        // Players who are already online, for example after a plugin reload.
        for (Player player : getServer().getOnlinePlayers()) {
            SchedulerUtils.runForEntity(this, player, () -> {
                prefs.load(player);
                snowfall.start(player);
            });
        }

        new Metrics(this, BSTATS_PLUGIN_ID);
        getLogger().info("RexSnow enabled. " + regions.all().size() + " region(s), "
                + accumulation.trackedCount() + " tracked snow block(s).");
    }

    @Override
    public void onDisable() {
        if (snowfall != null) {
            snowfall.stopAll();
        }
        if (accumulation != null) {
            accumulation.shutdown();
        }
        getLogger().info("RexSnow disabled.");
    }

    public void reloadPlugin() {
        configManager.load();
        regions.load();
        snowfall.restartAll();
        accumulation.start();
    }

    public Settings settings() {
        return configManager.settings();
    }

    public Messages messages() {
        return messages;
    }

    public RegionStore regions() {
        return regions;
    }

    public PlayerPrefs prefs() {
        return prefs;
    }

    public SnowfallManager snowfall() {
        return snowfall;
    }

    public AccumulationManager accumulation() {
        return accumulation;
    }

    public JoinEffects joinEffects() {
        return joinEffects;
    }

    public SnowCommand command() {
        return command;
    }
}
