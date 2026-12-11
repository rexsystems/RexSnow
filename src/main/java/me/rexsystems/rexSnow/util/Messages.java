package me.rexsystems.rexSnow.util;

import me.rexsystems.rexSnow.RexSnow;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;

import java.util.List;
import java.util.Map;

public final class Messages {

    private final RexSnow plugin;

    public Messages(RexSnow plugin) {
        this.plugin = plugin;
    }

    public String raw(String key) {
        Map<String, String> messages = plugin.settings().messages();
        String value = messages.getOrDefault(key, "");
        String prefix = messages.getOrDefault("prefix", "");
        return value.replace("<prefix>", prefix);
    }

    public Component component(String key, Map<String, String> placeholders) {
        return TextParser.parse(TextParser.apply(raw(key), placeholders));
    }

    public Component format(String template, Map<String, String> placeholders) {
        String prefix = plugin.settings().messages().getOrDefault("prefix", "");
        String value = template == null ? "" : template.replace("<prefix>", prefix);
        return TextParser.parse(TextParser.apply(value, placeholders));
    }

    public void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public void send(CommandSender sender, String key, Map<String, String> placeholders) {
        if (sender == null) {
            return;
        }
        String value = raw(key);
        if (value.isBlank()) {
            return;
        }
        sender.sendMessage(TextParser.parse(TextParser.apply(value, placeholders)));
    }

    public void sendLines(CommandSender sender, List<String> lines) {
        if (sender == null || lines == null) {
            return;
        }
        for (String line : lines) {
            if (line != null && !line.isBlank()) {
                sender.sendMessage(format(line, Map.of()));
            }
        }
    }
}
