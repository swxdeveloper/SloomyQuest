package ru.sloomy.quest.util;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import ru.sloomy.quest.SloomyQuest;

import java.util.Map;

public final class MessageUtil {

    private static final LegacyComponentSerializer SERIALIZER =
            LegacyComponentSerializer.legacyAmpersand();

    private static String prefix = "";
    private static FileConfiguration config;

    private MessageUtil() {
    }

    public static void init(SloomyQuest plugin) {
        config = plugin.getConfig();
        prefix = config.getString("prefix", "&8[&6SloomyQuest&8] &r");
    }

    public static Component color(String text) {
        if (text == null) return Component.empty();
        return SERIALIZER.deserialize(text);
    }

    public static void send(CommandSender sender, String key) {
        send(sender, key, Map.of());
    }

    public static void send(CommandSender sender, String key, Map<String, String> placeholders) {
        String msg = config.getString("messages." + key);
        if (msg == null) return;
        for (Map.Entry<String, String> e : placeholders.entrySet()) {
            msg = msg.replace("{" + e.getKey() + "}", e.getValue());
        }
        sender.sendMessage(color(prefix + msg));
    }

    public static void sendRaw(Player player, String text) {
        player.sendMessage(color(prefix + text));
    }

    public static Component getTimerText(long remainingMillis) {
        long totalSec = Math.max(0, remainingMillis / 1000);
        long hours = totalSec / 3600;
        long minutes = (totalSec % 3600) / 60;
        long seconds = totalSec % 60;
        String time = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        return color("&eДо обновления: &f" + time);
    }
}
