package ru.sloomy.quest.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;

public class QuestCommand implements CommandExecutor, TabCompleter {

    private final SloomyQuest plugin;

    public QuestCommand(SloomyQuest plugin) {
        this.plugin = plugin;
        plugin.getCommand("quest").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            MessageUtil.send(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("sloomyquest.use")) {
            MessageUtil.send(player, "no-permission");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("shop")) {
            plugin.getMenuManager().openShopMenu(player);
            return true;
        }

        plugin.getMenuManager().openQuestMenu(player);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> result = new ArrayList<>();
        if (args.length == 1) {
            if ("shop".startsWith(args[0].toLowerCase())) {
                result.add("shop");
            }
        }
        return result;
    }
}
