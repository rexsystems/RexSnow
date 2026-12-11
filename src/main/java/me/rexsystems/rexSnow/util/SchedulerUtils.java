package me.rexsystems.rexSnow.util;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;

import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

/**
 * Scheduling through the Paper region API, so the same code runs on Paper, Purpur, and Folia.
 */
public final class SchedulerUtils {

    private static final boolean FOLIA = detectFolia();

    private SchedulerUtils() {
    }

    public static boolean isFolia() {
        return FOLIA;
    }

    public static ScheduledTask runGlobalTimer(Plugin plugin, Runnable task, long delayTicks, long periodTicks) {
        if (plugin == null || task == null) {
            return null;
        }
        return Bukkit.getGlobalRegionScheduler().runAtFixedRate(plugin, scheduled -> task.run(),
                Math.max(1L, delayTicks), Math.max(1L, periodTicks));
    }

    public static ScheduledTask runAsyncTimer(Plugin plugin, Runnable task, long delaySeconds, long periodSeconds) {
        if (plugin == null || task == null) {
            return null;
        }
        return Bukkit.getAsyncScheduler().runAtFixedRate(plugin, scheduled -> task.run(),
                Math.max(1L, delaySeconds), Math.max(1L, periodSeconds), TimeUnit.SECONDS);
    }

    public static void runAsync(Plugin plugin, Runnable task) {
        if (plugin == null || task == null) {
            return;
        }
        Bukkit.getAsyncScheduler().runNow(plugin, scheduled -> task.run());
    }

    public static void runAtChunk(Plugin plugin, World world, int chunkX, int chunkZ, Runnable task) {
        if (plugin == null || world == null || task == null) {
            return;
        }
        Bukkit.getRegionScheduler().run(plugin, world, chunkX, chunkZ, scheduled -> task.run());
    }

    public static ScheduledTask runForEntityTimer(Plugin plugin, Entity entity, Consumer<ScheduledTask> task,
                                                  Runnable retired, long delayTicks, long periodTicks) {
        if (plugin == null || entity == null || task == null) {
            return null;
        }
        return entity.getScheduler().runAtFixedRate(plugin, task, retired,
                Math.max(1L, delayTicks), Math.max(1L, periodTicks));
    }

    public static void runForEntity(Plugin plugin, Entity entity, Runnable task) {
        if (plugin == null || entity == null || task == null) {
            return;
        }
        entity.getScheduler().run(plugin, scheduled -> task.run(), null);
    }

    public static void runForEntityLater(Plugin plugin, Entity entity, Runnable task, long delayTicks) {
        if (plugin == null || entity == null || task == null) {
            return;
        }
        entity.getScheduler().runDelayed(plugin, scheduled -> task.run(), null, Math.max(1L, delayTicks));
    }

    public static void cancel(ScheduledTask task) {
        if (task != null) {
            task.cancel();
        }
    }

    private static boolean detectFolia() {
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            return true;
        } catch (ClassNotFoundException ignored) {
            return false;
        }
    }
}
