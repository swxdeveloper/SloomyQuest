package ru.sloomy.quest;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import ru.sloomy.quest.command.QuestAdminCommand;
import ru.sloomy.quest.command.QuestCommand;
import ru.sloomy.quest.listener.PlayerListener;
import ru.sloomy.quest.listener.QuestListener;
import ru.sloomy.quest.manager.DataManager;
import ru.sloomy.quest.manager.MenuManager;
import ru.sloomy.quest.manager.QuestManager;
import ru.sloomy.quest.util.MessageUtil;

public final class SloomyQuest extends JavaPlugin {

    private static SloomyQuest instance;

    private DataManager dataManager;
    private QuestManager questManager;
    private MenuManager menuManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        MessageUtil.init(this);

        dataManager = new DataManager(this);
        dataManager.load();

        questManager = new QuestManager(this);
        questManager.start();

        menuManager = new MenuManager(this);

        getCommand("quest").setExecutor(new QuestCommand(this));
        getCommand("questadmin").setExecutor(new QuestAdminCommand(this));

        Bukkit.getPluginManager().registerEvents(new QuestListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);

        if (getConfig().getBoolean("placeholderapi", true)
                && Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ru.sloomy.quest.util.Placeholders(this).register();
            getLogger().info("PlaceholderAPI hooked.");
        }

        getLogger().info("SloomyQuest enabled.");
    }

    @Override
    public void onDisable() {
        if (questManager != null) {
            questManager.shutdown();
        }
        if (dataManager != null) {
            dataManager.save();
        }
        getLogger().info("SloomyQuest disabled.");
    }

    public void reloadPlugin() {
        reloadConfig();
        MessageUtil.init(this);
        questManager.reload();
        dataManager.save();
    }

    public static SloomyQuest get() {
        return instance;
    }

    public DataManager getDataManager() {
        return dataManager;
    }

    public QuestManager getQuestManager() {
        return questManager;
    }

    public MenuManager getMenuManager() {
        return menuManager;
    }
}
