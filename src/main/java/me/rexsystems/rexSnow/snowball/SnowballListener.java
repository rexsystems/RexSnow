package me.rexsystems.rexSnow.snowball;

import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.config.SnowballSettings;
import me.rexsystems.rexSnow.util.SchedulerUtils;
import me.rexsystems.rexSnow.util.WorldFilter;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.util.Vector;

/**
 * Snowball fights. Damage goes through the normal damage event, so protection plugins that block
 * PvP in an area also block snowball damage there.
 */
public final class SnowballListener implements Listener {

    private final RexSnow plugin;

    public SnowballListener(RexSnow plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onHitDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Snowball ball) || !(ball.getShooter() instanceof Player shooter)) {
            return;
        }
        SnowballSettings settings = plugin.settings().snowballs();
        Entity victim = event.getEntity();
        if (!active(settings, victim.getWorld()) || victim.equals(shooter)) {
            return;
        }
        if (victim instanceof Player) {
            if (!settings.affectPlayers()) {
                return;
            }
        } else if (!(victim instanceof LivingEntity) || !settings.affectMobs()) {
            return;
        }
        LivingEntity living = (LivingEntity) victim;
        if (settings.damage() > event.getDamage()) {
            event.setDamage(settings.damage());
        }
        if (settings.freezeTicks() > 0) {
            living.setFreezeTicks(Math.max(living.getFreezeTicks(), settings.freezeTicks()));
        }
        if (settings.knockback() > 0D || settings.knockbackY() > 0D) {
            Vector push = ball.getVelocity().clone().setY(0D);
            if (push.lengthSquared() > 1.0E-4D) {
                push.normalize().multiply(settings.knockback());
            } else {
                push.zero();
            }
            push.setY(settings.knockbackY());
            // Apply after vanilla knockback, which would otherwise replace this push.
            SchedulerUtils.runForEntityLater(plugin, living, () -> {
                if (living.isValid() && !living.isDead()) {
                    living.setVelocity(living.getVelocity().add(push));
                }
            }, 1L);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Snowball ball) || !(ball.getShooter() instanceof Player)) {
            return;
        }
        SnowballSettings settings = plugin.settings().snowballs();
        World world = ball.getWorld();
        if (!active(settings, world)) {
            return;
        }
        Location at = ball.getLocation();
        if (settings.hitParticles()) {
            world.spawnParticle(Particle.SNOWFLAKE, at, 12, 0.25D, 0.25D, 0.25D, 0.04D);
        }
        settings.hitSound().playAt(world, at.getX(), at.getY(), at.getZ());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onThrow(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Snowball ball) || !(ball.getShooter() instanceof Player player)) {
            return;
        }
        SnowballSettings settings = plugin.settings().snowballs();
        if (settings.cooldownTicks() <= 0 || !active(settings, player.getWorld())) {
            return;
        }
        player.setCooldown(Material.SNOWBALL, settings.cooldownTicks());
    }

    private static boolean active(SnowballSettings settings, World world) {
        return settings.enabled() && world != null && WorldFilter.matches(settings.worlds(), world.getName());
    }
}
