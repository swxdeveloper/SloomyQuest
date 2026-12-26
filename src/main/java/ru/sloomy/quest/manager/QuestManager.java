package ru.sloomy.quest.manager;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.model.ActiveQuest;
import ru.sloomy.quest.model.PlayerData;
import ru.sloomy.quest.model.QuestDefinition;
import ru.sloomy.quest.model.QuestType;
import ru.sloomy.quest.model.ShopItem;
import ru.sloomy.quest.util.MessageUtil;

import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class QuestManager {

    private final SloomyQuest plugin;
    private final List<QuestDefinition> allQuests = new ArrayList<>();
    private final List<ShopItem> shopItems = new ArrayList<>();
    private BukkitTask refreshTask;
    private BukkitTask saveTask;

    public QuestManager(SloomyQuest plugin) {
        this.plugin = plugin;
        loadDefinitions();
        loadShop();
    }

    public void start() {
        refreshTask = Bukkit.getScheduler().runTaskTimer(plugin, this::checkAllRefreshes, 20L, 20L * 30);
        saveTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, () -> {
            plugin.getDataManager().save();
        }, 20L * 60 * 5, 20L * 60 * 5);
    }

    public void shutdown() {
        if (refreshTask != null) refreshTask.cancel();
        if (saveTask != null) saveTask.cancel();
        plugin.getDataManager().save();
    }

    public void reload() {
        loadDefinitions();
        loadShop();
    }

    private void loadDefinitions() {
        allQuests.clear();
        List<?> list = plugin.getConfig().getList("quests");
        if (list == null) return;

        int idx = 0;
        for (Object obj : list) {
            if (!(obj instanceof Map<?, ?> map)) continue;
            try {
                String typeStr = String.valueOf(map.get("type"));
                QuestType type = QuestType.valueOf(typeStr.toUpperCase());
                String target = map.get("target") != null ? String.valueOf(map.get("target")) : null;
                int amount = ((Number) map.get("amount")).intValue();
                int reward = ((Number) map.get("reward")).intValue();
                Material icon = Material.valueOf(String.valueOf(map.get("icon")).toUpperCase());
                String name = String.valueOf(map.get("name"));
                String description = String.valueOf(map.get("description"));
                String id = type.name() + "_" + (target != null ? target : "PLAYER") + "_" + amount + "_" + idx;
                allQuests.add(new QuestDefinition(id, type, target, amount, reward, icon, name, description));
                idx++;
            } catch (Exception e) {
                plugin.getLogger().warning("Skipping invalid quest entry: " + e.getMessage());
            }
        }
    }

    private void loadShop() {
        shopItems.clear();
        List<?> list = plugin.getConfig().getList("shop");
        if (list == null) return;

        for (Object obj : list) {
            if (!(obj instanceof Map<?, ?> map)) continue;
            try {
                int slot = ((Number) map.get("slot")).intValue();
                Material mat = Material.valueOf(String.valueOf(map.get("material")).toUpperCase());
                int amount = ((Number) map.get("amount")).intValue();
                int price = ((Number) map.get("price")).intValue();
                String name = String.valueOf(map.get("name"));
                List<String> lore = new ArrayList<>();
                Object loreObj = map.get("lore");
                if (loreObj instanceof List<?> loreList) {
                    for (Object line : loreList) {
                        lore.add(String.valueOf(line));
                    }
                }
                shopItems.add(new ShopItem(slot, mat, amount, price, name, lore));
            } catch (Exception e) {
                plugin.getLogger().warning("Skipping invalid shop entry: " + e.getMessage());
            }
        }
    }

    private void checkAllRefreshes() {
        long now = System.currentTimeMillis();
        for (Player player : Bukkit.getOnlinePlayers()) {
            PlayerData pd = plugin.getDataManager().getPlayer(player.getUniqueId());
            if (pd.getQuestIds().isEmpty() || pd.getPersonalRefresh() == 0 || now >= pd.getPersonalRefresh()) {
                generateForPlayer(player.getUniqueId(), true);
            }
        }
    }

    public void ensurePlayerQuests(UUID uuid) {
        PlayerData pd = plugin.getDataManager().getPlayer(uuid);
        long now = System.currentTimeMillis();

        if (pd.getQuestIds().isEmpty() || pd.getPersonalRefresh() == 0 || now >= pd.getPersonalRefresh()) {
            generateForPlayer(uuid, false);
            return;
        }

        // проверяем что id ещё валидны
        boolean valid = true;
        for (String id : pd.getQuestIds()) {
            if (findById(id) == null) {
                valid = false;
                break;
            }
        }
        if (!valid) {
            generateForPlayer(uuid, false);
        }
    }

    public void generateForPlayer(UUID uuid, boolean notify) {
        int count = plugin.getConfig().getInt("quest-count", 4);
        int hours = plugin.getConfig().getInt("refresh-hours", 12);

        PlayerData pd = plugin.getDataManager().getPlayer(uuid);
        pd.clearQuestProgress();

        List<QuestDefinition> pool = new ArrayList<>(allQuests);
        Collections.shuffle(pool, ThreadLocalRandom.current());

        List<String> chosen = new ArrayList<>();
        Set<String> usedKeys = new HashSet<>();

        for (QuestDefinition def : pool) {
            if (chosen.size() >= count) break;
            String key = def.getType() + ":" + def.getTarget();
            if (usedKeys.contains(key)) continue;
            usedKeys.add(key);
            chosen.add(def.getId());
            pd.setProgress(def.getId(), 0);
            pd.setCompleted(def.getId(), false);
        }

        if (chosen.size() < count) {
            for (QuestDefinition def : pool) {
                if (chosen.size() >= count) break;
                if (!chosen.contains(def.getId())) {
                    chosen.add(def.getId());
                    pd.setProgress(def.getId(), 0);
                    pd.setCompleted(def.getId(), false);
                }
            }
        }

        pd.setQuestIds(chosen);
        pd.setPersonalRefresh(System.currentTimeMillis() + hours * 3600L * 1000L);

        if (notify) {
            Player online = Bukkit.getPlayer(uuid);
            if (online != null && online.isOnline()) {
                MessageUtil.send(online, "quests-refreshed");
            }
        }
    }

    public void resetAllPlayers() {
        for (UUID uuid : new ArrayList<>(plugin.getDataManager().getAllPlayers().keySet())) {
            generateForPlayer(uuid, true);
        }
        for (Player online : Bukkit.getOnlinePlayers()) {
            ensurePlayerQuests(online.getUniqueId());
        }
    }

    public List<ActiveQuest> getPlayerQuests(UUID uuid) {
        ensurePlayerQuests(uuid);
        PlayerData pd = plugin.getDataManager().getPlayer(uuid);
        List<ActiveQuest> result = new ArrayList<>();
        for (String id : pd.getQuestIds()) {
            QuestDefinition def = findById(id);
            if (def == null) continue;
            result.add(new ActiveQuest(def, pd.getProgress(id), pd.isCompleted(id)));
        }
        return result;
    }

    public void addProgress(Player player, QuestType type, String target, int amount) {
        UUID uuid = player.getUniqueId();
        ensurePlayerQuests(uuid);

        boolean alliances = plugin.getConfig().getBoolean("alliances-enabled", false);
        PlayerData mainData = plugin.getDataManager().getPlayer(uuid);
        String alliance = mainData.getAlliance();

        List<UUID> targets = new ArrayList<>();
        targets.add(uuid);

        if (alliances && alliance != null && !alliance.isEmpty()) {
            for (Map.Entry<UUID, PlayerData> e : plugin.getDataManager().getAllPlayers().entrySet()) {
                if (alliance.equals(e.getValue().getAlliance()) && !e.getKey().equals(uuid)) {
                    targets.add(e.getKey());
                }
            }
        }

        for (UUID targetUuid : targets) {
            PlayerData pd = plugin.getDataManager().getPlayer(targetUuid);
            for (String questId : new ArrayList<>(pd.getQuestIds())) {
                QuestDefinition def = findById(questId);
                if (def == null) continue;
                if (def.getType() != type) continue;
                if (type != QuestType.KILL_PLAYER) {
                    if (def.getTarget() == null || !def.getTarget().equalsIgnoreCase(target)) continue;
                }
                if (pd.isCompleted(questId)) continue;

                int current = pd.getProgress(questId);
                int next = Math.min(current + amount, def.getAmount());
                pd.setProgress(questId, next);

                if (next >= def.getAmount()) {
                    pd.setCompleted(questId, true);
                    pd.addCurrency(def.getReward());

                    Player online = Bukkit.getPlayer(targetUuid);
                    if (online != null && online.isOnline()) {
                        MessageUtil.send(online, "quest-completed", Map.of(
                                "reward", String.valueOf(def.getReward())
                        ));
                    }
                }
            }
        }
    }

    public QuestDefinition findById(String id) {
        for (QuestDefinition def : allQuests) {
            if (def.getId().equals(id)) return def;
        }
        return null;
    }

    public List<ShopItem> getShopItems() {
        return Collections.unmodifiableList(shopItems);
    }

    public long getRemainingMillis(UUID uuid) {
        PlayerData pd = plugin.getDataManager().getPlayer(uuid);
        return Math.max(0, pd.getPersonalRefresh() - System.currentTimeMillis());
    }
}
