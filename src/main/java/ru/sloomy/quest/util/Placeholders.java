package ru.sloomy.quest.util;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.model.PlayerData;

public class Placeholders extends PlaceholderExpansion {

    private final SloomyQuest plugin;

    public Placeholders(SloomyQuest plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "sloomyquest";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Sloomy";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getPluginMeta().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (player == null) return "";

        PlayerData pd = plugin.getDataManager().getPlayer(player.getUniqueId());

        return switch (params.toLowerCase()) {
            case "currency", "balance", "farm" -> String.valueOf(pd.getCurrency());
            case "quests_left" -> {
                long remaining = plugin.getQuestManager().getRemainingMillis(player.getUniqueId());
                long totalSec = remaining / 1000;
                long h = totalSec / 3600;
                long m = (totalSec % 3600) / 60;
                long s = totalSec % 60;
                yield String.format("%02d:%02d:%02d", h, m, s);
            }
            case "completed_count" -> {
                int count = 0;
                for (var aq : plugin.getQuestManager().getPlayerQuests(player.getUniqueId())) {
                    if (aq.isCompleted()) count++;
                }
                yield String.valueOf(count);
            }
            default -> null;
        };
    }
}
