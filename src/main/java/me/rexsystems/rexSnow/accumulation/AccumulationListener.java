package me.rexsystems.rexSnow.accumulation;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockFadeEvent;

public final class AccumulationListener implements Listener {

    private final AccumulationManager manager;

    public AccumulationListener(AccumulationManager manager) {
        this.manager = manager;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        forget(event.getBlock());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFade(BlockFadeEvent event) {
        forget(event.getBlock());
    }

    private void forget(Block block) {
        if (block.getType() == Material.SNOW && manager.trackedCount() > 0) {
            manager.untrack(block.getWorld().getName(), block.getX(), block.getY(), block.getZ());
        }
    }
}
