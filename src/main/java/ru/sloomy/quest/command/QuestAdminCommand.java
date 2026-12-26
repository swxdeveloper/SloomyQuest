package ru.sloomy.quest.command;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.model.PlayerData;
import ru.sloomy.quest.util.MessageUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class QuestAdminCommand implements CommandExecutor, TabCompleter {

    private final SloomyQuest plugin;

    public QuestAdminCommand(SloomyQuest plugin) {
        this.plugin = plugin;
        plugin.getCommand("questadmin").setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("sloomyquest.admin")) {
            MessageUtil.send(sender, "no-permission");
            return true;
        }

        if (args.length == 0) {
            MessageUtil.send(sender, "usage-admin");
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "give" -> handleGive(sender, args);
            case "reset" -> {
                plugin.getQuestManager().resetAllPlayers();
                MessageUtil.send(sender, "quests-refreshed");
            }
            case "reload" -> {
                plugin.reloadPlugin();
                MessageUtil.send(sender, "config-reloaded");
            }
            default -> MessageUtil.send(sender, "usage-admin");
        }
        return true;
    }

    private void handleGive(CommandSender sender, String[] args) {
        if (args.length < 3) {
            MessageUtil.send(sender, "usage-give");
            return;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            MessageUtil.send(sender, "player-not-found");
            return;
        }

        int amount;
        try {
            amount = Integer.parseInt(args[2]);
        } catch (NumberFormatException e) {
            MessageUtil.send(sender, "invalid-amount");
            return;
        }

        if (amount == 0) {
            MessageUtil.send(sender, "invalid-amount");
            return;
        }

        PlayerData pd = plugin.getDataManager().getPlayer(target.getUniqueId());
        pd.addCurrency(amount);

        MessageUtil.send(sender, "currency-given", Map.of(
                "amount", String.valueOf(amount),
                "player", target.getName()
        ));
        MessageUtil.send(target, "currency-received-admin", Map.of(
                "amount", String.valueOf(amount)
        ));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("sloomyquest.admin")) return List.of();

        if (args.length == 1) {
            return filter(Arrays.asList("give", "reset", "reload"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    private List<String> filter(List<String> options, String input) {
        List<String> result = new ArrayList<>();
        String lower = input.toLowerCase();
        for (String opt : options) {
            if (opt.startsWith(lower)) result.add(opt);
        }
        return result;
    }
}
