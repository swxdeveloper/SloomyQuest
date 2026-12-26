package ru.sloomy.quest.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.sloomy.quest.SloomyQuest;

public class PlayerListener implements Listener {

    private final SloomyQuest plugin;

    public PlayerListener(SloomyQuest plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        plugin.getQuestManager().ensurePlayerQuests(event.getPlayer().getUniqueId());
    }
}
