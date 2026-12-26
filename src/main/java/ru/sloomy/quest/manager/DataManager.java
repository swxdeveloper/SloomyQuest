package ru.sloomy.quest.manager;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.model.PlayerData;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class DataManager {

    private final SloomyQuest plugin;
    private final File dataFile;
    private FileConfiguration dataConfig;
    private final Map<UUID, PlayerData> players = new ConcurrentHashMap<>();

    public DataManager(SloomyQuest plugin) {
        this.plugin = plugin;
        this.dataFile = new File(plugin.getDataFolder(), "data.yml");
    }

    public void load() {
        if (!dataFile.exists()) {
            try {
                dataFile.getParentFile().mkdirs();
                dataFile.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Cannot create data.yml: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);

        ConfigurationSection section = dataConfig.getConfigurationSection("players");
        if (section != null) {
            for (String key : section.getKeys(false)) {
                try {
                    UUID uuid = UUID.fromString(key);
                    PlayerData pd = new PlayerData(uuid);
                    pd.setCurrency(section.getInt(key + ".currency", 0));
                    pd.setAlliance(section.getString(key + ".alliance"));
                    pd.setPersonalRefresh(section.getLong(key + ".refresh", 0));
                    pd.setQuestIds(section.getStringList(key + ".quests"));

                    ConfigurationSection prog = section.getConfigurationSection(key + ".progress");
                    if (prog != null) {
                        for (String qid : prog.getKeys(false)) {
                            pd.setProgress(qid, prog.getInt(qid));
                        }
                    }
                    ConfigurationSection comp = section.getConfigurationSection(key + ".completed");
                    if (comp != null) {
                        for (String qid : comp.getKeys(false)) {
                            pd.setCompleted(qid, comp.getBoolean(qid));
                        }
                    }
                    players.put(uuid, pd);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
    }

    public void save() {
        dataConfig.set("players", null);
        for (Map.Entry<UUID, PlayerData> entry : players.entrySet()) {
            String path = "players." + entry.getKey();
            PlayerData pd = entry.getValue();
            dataConfig.set(path + ".currency", pd.getCurrency());
            if (pd.getAlliance() != null) {
                dataConfig.set(path + ".alliance", pd.getAlliance());
            }
            dataConfig.set(path + ".refresh", pd.getPersonalRefresh());
            dataConfig.set(path + ".quests", pd.getQuestIds());
            for (Map.Entry<String, Integer> p : pd.getProgressMap().entrySet()) {
                dataConfig.set(path + ".progress." + p.getKey(), p.getValue());
            }
            for (Map.Entry<String, Boolean> c : pd.getCompletedMap().entrySet()) {
                dataConfig.set(path + ".completed." + c.getKey(), c.getValue());
            }
        }

        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Cannot save data.yml: " + e.getMessage());
        }
    }

    public PlayerData getPlayer(UUID uuid) {
        return players.computeIfAbsent(uuid, PlayerData::new);
    }

    public Map<UUID, PlayerData> getAllPlayers() {
        return players;
    }
}
