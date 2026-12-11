package me.rexsystems.rexSnow.command;

import me.rexsystems.rexSnow.RexSnow;
import me.rexsystems.rexSnow.region.Cuboid;
import me.rexsystems.rexSnow.region.SnowRegion;
import me.rexsystems.rexSnow.snowfall.Densities;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SnowCommand implements CommandExecutor, TabCompleter {

    private static final String PERM_TOGGLE = "rexsnow.toggle";
    private static final String PERM_DENSITY = "rexsnow.density";
    private static final String PERM_ADMIN = "rexsnow.admin";
    private static final String PERM_RELOAD = "rexsnow.reload";

    private record Point(String world, int x, int y, int z) {
    }

    private final RexSnow plugin;
    private final Map<UUID, Point[]> selections = new ConcurrentHashMap<>();

    public SnowCommand(RexSnow plugin) {
        this.plugin = plugin;
    }

    public void forget(UUID uuid) {
        selections.remove(uuid);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command,
                             @NotNull String label, @NotNull String[] args) {
        String sub = args.length == 0 ? "toggle" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "toggle" -> toggle(sender, args);
            case "on" -> setEnabled(sender, true);
            case "off" -> setEnabled(sender, false);
            case "density" -> density(sender, args);
            case "status" -> status(sender);
            case "region" -> region(sender, args);
            case "melt" -> melt(sender, args);
            case "reload" -> reload(sender);
            default -> help(sender);
        }
        return true;
    }

    private void help(CommandSender sender) {
        plugin.messages().send(sender, "help-header");
        plugin.messages().sendLines(sender, plugin.settings().help());
    }

    private void toggle(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null || !allowed(sender, PERM_TOGGLE)) {
            return;
        }
        setEnabled(player, !plugin.prefs().enabled(player));
    }

    private void setEnabled(CommandSender sender, boolean enabled) {
        Player player = player(sender);
        if (player == null || !allowed(sender, PERM_TOGGLE)) {
            return;
        }
        setEnabled(player, enabled);
    }

    private void setEnabled(Player player, boolean enabled) {
        plugin.prefs().setEnabled(player, enabled);
        if (!plugin.settings().snowfall().enabled()) {
            plugin.messages().send(player, "snowfall-disabled");
            return;
        }
        plugin.messages().send(player, enabled ? "toggled-on" : "toggled-off");
    }

    private void density(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null || !allowed(sender, PERM_DENSITY)) {
            return;
        }
        Densities densities = plugin.settings().snowfall().densities();
        String levels = String.join(", ", densities.names());
        if (args.length < 2) {
            plugin.messages().send(sender, "density-usage", Map.of("densities", levels));
            return;
        }
        String wanted = args[1].toLowerCase(Locale.ROOT);
        if (wanted.equals("off")) {
            setEnabled(player, false);
            return;
        }
        if (!densities.has(wanted)) {
            plugin.messages().send(sender, "density-unknown", Map.of("densities", levels));
            return;
        }
        plugin.prefs().setDensity(player, wanted);
        if (!plugin.prefs().enabled(player)) {
            plugin.prefs().setEnabled(player, true);
        }
        plugin.messages().send(sender, "density-set", Map.of("density", wanted));
    }

    private void status(CommandSender sender) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        boolean on = plugin.settings().snowfall().enabled() && plugin.prefs().enabled(player);
        plugin.messages().send(sender, "status", Map.of(
                "state", plugin.messages().raw(on ? "state-on" : "state-off"),
                "density", plugin.prefs().density(player)));
    }

    private void reload(CommandSender sender) {
        if (!allowed(sender, PERM_RELOAD)) {
            return;
        }
        plugin.reloadPlugin();
        plugin.messages().send(sender, "reload");
    }

    private void melt(CommandSender sender, String[] args) {
        if (!allowed(sender, PERM_ADMIN)) {
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "melt-usage");
            return;
        }
        String target = args[1];
        if (target.equalsIgnoreCase("all")) {
            int count = plugin.accumulation().meltAll(null);
            plugin.messages().send(sender, "melted", Map.of("count", String.valueOf(count)));
            return;
        }
        Optional<SnowRegion> region = plugin.regions().find(target);
        if (region.isEmpty()) {
            plugin.messages().send(sender, "region-not-found", Map.of("region", target));
            return;
        }
        int count = plugin.accumulation().meltAll(region.get().name());
        plugin.messages().send(sender, "melted", Map.of("count", String.valueOf(count)));
    }

    private void region(CommandSender sender, String[] args) {
        if (!allowed(sender, PERM_ADMIN)) {
            return;
        }
        if (args.length < 2) {
            plugin.messages().send(sender, "region-usage");
            return;
        }
        switch (args[1].toLowerCase(Locale.ROOT)) {
            case "pos1" -> position(sender, 0);
            case "pos2" -> position(sender, 1);
            case "create" -> create(sender, args);
            case "delete", "remove" -> delete(sender, args);
            case "list" -> list(sender);
            case "info" -> info(sender, args);
            case "flag" -> flag(sender, args);
            default -> plugin.messages().send(sender, "region-usage");
        }
    }

    private void position(CommandSender sender, int index) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        Location at = player.getLocation();
        Point point = new Point(player.getWorld().getName(), at.getBlockX(), at.getBlockY(), at.getBlockZ());
        selections.computeIfAbsent(player.getUniqueId(), ignored -> new Point[2])[index] = point;
        plugin.messages().send(sender, "pos-set", Map.of(
                "pos", String.valueOf(index + 1),
                "world", point.world(),
                "x", String.valueOf(point.x()),
                "y", String.valueOf(point.y()),
                "z", String.valueOf(point.z())));
    }

    private void create(CommandSender sender, String[] args) {
        Player player = player(sender);
        if (player == null) {
            return;
        }
        if (args.length < 3) {
            plugin.messages().send(sender, "region-usage");
            return;
        }
        String name = args[2];
        if (!SnowRegion.validName(name)) {
            plugin.messages().send(sender, "region-invalid-name");
            return;
        }
        if (plugin.regions().find(name).isPresent()) {
            plugin.messages().send(sender, "region-exists", Map.of("region", name));
            return;
        }
        Point[] points = selections.get(player.getUniqueId());
        if (points == null || points[0] == null || points[1] == null) {
            plugin.messages().send(sender, "region-need-positions");
            return;
        }
        if (!points[0].world().equals(points[1].world())) {
            plugin.messages().send(sender, "region-world-mismatch");
            return;
        }
        Cuboid area = Cuboid.of(points[0].world(),
                points[0].x(), points[0].y(), points[0].z(),
                points[1].x(), points[1].y(), points[1].z());
        plugin.regions().put(new SnowRegion(name, area, true, false));
        plugin.messages().send(sender, "region-created", Map.of("region", name));
    }

    private void delete(CommandSender sender, String[] args) {
        if (args.length < 3) {
            plugin.messages().send(sender, "region-usage");
            return;
        }
        Optional<SnowRegion> region = plugin.regions().find(args[2]);
        if (region.isEmpty()) {
            plugin.messages().send(sender, "region-not-found", Map.of("region", args[2]));
            return;
        }
        String name = region.get().name();
        int melted = plugin.accumulation().meltAll(name);
        plugin.regions().remove(name);
        plugin.messages().send(sender, "region-deleted", Map.of("region", name, "count", String.valueOf(melted)));
    }

    private void list(CommandSender sender) {
        List<SnowRegion> regions = plugin.regions().all();
        if (regions.isEmpty()) {
            plugin.messages().send(sender, "region-list-empty");
            return;
        }
        plugin.messages().send(sender, "region-list-header", Map.of("count", String.valueOf(regions.size())));
        for (SnowRegion region : regions) {
            plugin.messages().send(sender, "region-list-entry", describe(region));
        }
    }

    private void info(CommandSender sender, String[] args) {
        if (args.length < 3) {
            plugin.messages().send(sender, "region-usage");
            return;
        }
        Optional<SnowRegion> region = plugin.regions().find(args[2]);
        if (region.isEmpty()) {
            plugin.messages().send(sender, "region-not-found", Map.of("region", args[2]));
            return;
        }
        plugin.messages().send(sender, "region-info", describe(region.get()));
    }

    private void flag(CommandSender sender, String[] args) {
        if (args.length < 5) {
            plugin.messages().send(sender, "flag-usage");
            return;
        }
        Optional<SnowRegion> found = plugin.regions().find(args[2]);
        if (found.isEmpty()) {
            plugin.messages().send(sender, "region-not-found", Map.of("region", args[2]));
            return;
        }
        String value = args[4].toLowerCase(Locale.ROOT);
        if (!value.equals("true") && !value.equals("false")) {
            plugin.messages().send(sender, "flag-usage");
            return;
        }
        boolean on = value.equals("true");
        SnowRegion region = found.get();
        SnowRegion updated;
        switch (args[3].toLowerCase(Locale.ROOT)) {
            case "snowfall" -> updated = region.withSnowfall(on);
            case "accumulate" -> updated = region.withAccumulate(on);
            default -> {
                plugin.messages().send(sender, "flag-usage");
                return;
            }
        }
        plugin.regions().put(updated);
        plugin.messages().send(sender, "region-flag-set", Map.of(
                "region", region.name(),
                "flag", args[3].toLowerCase(Locale.ROOT),
                "value", value));
    }

    private Map<String, String> describe(SnowRegion region) {
        Cuboid area = region.area();
        return Map.of(
                "region", region.name(),
                "world", area.world(),
                "min", area.minX() + ", " + area.minY() + ", " + area.minZ(),
                "max", area.maxX() + ", " + area.maxY() + ", " + area.maxZ(),
                "snowfall", String.valueOf(region.snowfall()),
                "accumulate", String.valueOf(region.accumulate()),
                "blocks", String.valueOf(plugin.accumulation().trackedCount(region.name())));
    }

    private Player player(CommandSender sender) {
        if (sender instanceof Player player) {
            return player;
        }
        plugin.messages().send(sender, "players-only");
        return null;
    }

    private boolean allowed(CommandSender sender, String permission) {
        if (sender.hasPermission(permission)) {
            return true;
        }
        plugin.messages().send(sender, "no-permission");
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            options.add("help");
            if (sender.hasPermission(PERM_TOGGLE)) {
                options.addAll(List.of("toggle", "on", "off", "status"));
            }
            if (sender.hasPermission(PERM_DENSITY)) {
                options.add("density");
            }
            if (sender.hasPermission(PERM_ADMIN)) {
                options.addAll(List.of("region", "melt"));
            }
            if (sender.hasPermission(PERM_RELOAD)) {
                options.add("reload");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("density") && sender.hasPermission(PERM_DENSITY)) {
            options.addAll(plugin.settings().snowfall().densities().names());
            options.add("off");
        } else if (sender.hasPermission(PERM_ADMIN)) {
            if (args.length == 2 && args[0].equalsIgnoreCase("region")) {
                options.addAll(List.of("pos1", "pos2", "create", "delete", "list", "info", "flag"));
            } else if (args.length == 2 && args[0].equalsIgnoreCase("melt")) {
                options.add("all");
                options.addAll(regionNames());
            } else if (args.length == 3 && args[0].equalsIgnoreCase("region")
                    && List.of("delete", "remove", "info", "flag").contains(args[1].toLowerCase(Locale.ROOT))) {
                options.addAll(regionNames());
            } else if (args.length == 4 && args[0].equalsIgnoreCase("region") && args[1].equalsIgnoreCase("flag")) {
                options.addAll(List.of("snowfall", "accumulate"));
            } else if (args.length == 5 && args[0].equalsIgnoreCase("region") && args[1].equalsIgnoreCase("flag")) {
                options.addAll(List.of("true", "false"));
            }
        }
        String typed = args.length == 0 ? "" : args[args.length - 1].toLowerCase(Locale.ROOT);
        options.removeIf(option -> !option.toLowerCase(Locale.ROOT).startsWith(typed));
        return options;
    }

    private List<String> regionNames() {
        List<String> names = new ArrayList<>();
        for (SnowRegion region : plugin.regions().all()) {
            names.add(region.name());
        }
        return names;
    }
}
