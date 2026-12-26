package ru.sloomy.quest.manager;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.model.ActiveQuest;
import ru.sloomy.quest.model.PlayerData;
import ru.sloomy.quest.model.ShopItem;
import ru.sloomy.quest.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;

public class MenuManager {

    public static final String QUEST_MENU_ID = "sloomy_quests";
    public static final String SHOP_MENU_ID = "sloomy_shop";

    private final SloomyQuest plugin;

    public MenuManager(SloomyQuest plugin) {
        this.plugin = plugin;
    }

    public void openQuestMenu(Player player) {
        plugin.getQuestManager().ensurePlayerQuests(player.getUniqueId());

        String title = plugin.getConfig().getString("quest-menu.title", "&8Ваши квесты");
        int size = plugin.getConfig().getInt("quest-menu.size", 27);
        Inventory inv = Bukkit.createInventory(new MenuHolder(QUEST_MENU_ID), size, MessageUtil.color(title));

        if (plugin.getConfig().getBoolean("quest-menu.filler-enabled", true)) {
            Material fillerMat = Material.valueOf(
                    plugin.getConfig().getString("quest-menu.filler-material", "GRAY_STAINED_GLASS_PANE"));
            String fillerName = plugin.getConfig().getString("quest-menu.filler-name", " ");
            ItemStack filler = simpleItem(fillerMat, fillerName);
            for (int i = 0; i < size; i++) {
                inv.setItem(i, filler);
            }
        }

        int timerSlot = plugin.getConfig().getInt("quest-menu.timer-slot", 4);
        Material timerMat = Material.valueOf(
                plugin.getConfig().getString("quest-menu.timer-material", "CLOCK"));
        ItemStack clock = new ItemStack(timerMat);
        ItemMeta clockMeta = clock.getItemMeta();
        if (clockMeta != null) {
            clockMeta.displayName(MessageUtil.getTimerText(
                    plugin.getQuestManager().getRemainingMillis(player.getUniqueId())));
            List<Component> lore = new ArrayList<>();
            lore.add(MessageUtil.color("&7Квесты обновляются автоматически"));
            clockMeta.lore(lore);
            clock.setItemMeta(clockMeta);
        }
        inv.setItem(timerSlot, clock);

        List<Integer> slots = plugin.getConfig().getIntegerList("quest-menu.quest-slots");
        List<ActiveQuest> quests = plugin.getQuestManager().getPlayerQuests(player.getUniqueId());

        for (int i = 0; i < quests.size() && i < slots.size(); i++) {
            inv.setItem(slots.get(i), buildQuestIcon(quests.get(i)));
        }

        player.openInventory(inv);
    }

    public void openShopMenu(Player player) {
        String title = plugin.getConfig().getString("shop-menu.title", "&8Магазин SloomyFarm");
        int size = plugin.getConfig().getInt("shop-menu.size", 27);
        Inventory inv = Bukkit.createInventory(new MenuHolder(SHOP_MENU_ID), size, MessageUtil.color(title));

        if (plugin.getConfig().getBoolean("shop-menu.filler-enabled", true)) {
            Material fillerMat = Material.valueOf(
                    plugin.getConfig().getString("shop-menu.filler-material", "GRAY_STAINED_GLASS_PANE"));
            String fillerName = plugin.getConfig().getString("shop-menu.filler-name", " ");
            ItemStack filler = simpleItem(fillerMat, fillerName);
            for (int i = 0; i < size; i++) {
                inv.setItem(i, filler);
            }
        }

        int balSlot = plugin.getConfig().getInt("shop-menu.balance-slot", 4);
        Material balMat = Material.valueOf(
                plugin.getConfig().getString("shop-menu.balance-material", "GOLD_INGOT"));
        PlayerData pd = plugin.getDataManager().getPlayer(player.getUniqueId());
        String balName = plugin.getConfig().getString("shop-menu.balance-name", "&eВаш баланс: &f{balance} SloomyFarm")
                .replace("{balance}", String.valueOf(pd.getCurrency()));
        inv.setItem(balSlot, simpleItem(balMat, balName));

        for (ShopItem shopItem : plugin.getQuestManager().getShopItems()) {
            if (shopItem.getSlot() >= 0 && shopItem.getSlot() < size) {
                inv.setItem(shopItem.getSlot(), shopItem.toDisplayItem());
            }
        }

        player.openInventory(inv);
    }

    private ItemStack buildQuestIcon(ActiveQuest aq) {
        Material mat;
        String name;
        List<Component> lore = new ArrayList<>();

        if (aq.isCompleted()) {
            mat = Material.valueOf(
                    plugin.getConfig().getString("quest-menu.completed-material", "LIME_DYE"));
            name = plugin.getConfig().getString("quest-menu.completed-name", "&aВыполнено");
            lore.add(MessageUtil.color(aq.getDefinition().getName()));
            lore.add(MessageUtil.color("&aКвест выполнен!"));
            lore.add(MessageUtil.color("&7Награда: &e" + aq.getDefinition().getReward() + " SloomyFarm"));
        } else {
            mat = aq.getDefinition().getIcon();
            if (mat == null) mat = Material.PAPER;
            name = aq.getDefinition().getName();
            lore.add(MessageUtil.color(aq.getDefinition().getDescription()));
            lore.add(MessageUtil.color("&8"));
            lore.add(MessageUtil.color("&7Прогресс: &e" + aq.getProgress() + "/" + aq.getDefinition().getAmount()));
            lore.add(MessageUtil.color("&7Награда: &e" + aq.getDefinition().getReward() + " SloomyFarm"));
        }

        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            meta.lore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private ItemStack simpleItem(Material mat, String name) {
        ItemStack item = new ItemStack(mat);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            item.setItemMeta(meta);
        }
        return item;
    }

    public static class MenuHolder implements org.bukkit.inventory.InventoryHolder {
        private final String id;

        public MenuHolder(String id) {
            this.id = id;
        }

        public String getId() {
            return id;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
