package ru.sloomy.quest.listener;

import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import ru.sloomy.quest.SloomyQuest;
import ru.sloomy.quest.manager.MenuManager;
import ru.sloomy.quest.model.PlayerData;
import ru.sloomy.quest.model.QuestType;
import ru.sloomy.quest.model.ShopItem;
import ru.sloomy.quest.util.MessageUtil;

import java.util.Map;

public class QuestListener implements Listener {

    private final SloomyQuest plugin;

    public QuestListener(SloomyQuest plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        EntityType type = event.getEntityType();
        if (type == EntityType.PLAYER) return;

        plugin.getQuestManager().addProgress(killer, QuestType.KILL_MOB, type.name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;

        plugin.getQuestManager().addProgress(killer, QuestType.KILL_PLAYER, null, 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Material mat = event.getBlock().getType();
        plugin.getQuestManager().addProgress(player, QuestType.BREAK_BLOCK, mat.name(), 1);
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        ItemStack stack = event.getItem().getItemStack();
        plugin.getQuestManager().addProgress(player, QuestType.COLLECT_ITEM, stack.getType().name(), stack.getAmount());
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!(event.getInventory().getHolder() instanceof MenuManager.MenuHolder holder)) return;

        event.setCancelled(true);

        if (holder.getId().equals(MenuManager.QUEST_MENU_ID)) {
            return;
        }

        if (holder.getId().equals(MenuManager.SHOP_MENU_ID)) {
            handleShopClick(player, event.getRawSlot());
        }
    }

    private void handleShopClick(Player player, int slot) {
        ShopItem found = null;
        for (ShopItem item : plugin.getQuestManager().getShopItems()) {
            if (item.getSlot() == slot) {
                found = item;
                break;
            }
        }
        if (found == null) return;

        PlayerData pd = plugin.getDataManager().getPlayer(player.getUniqueId());
        if (!pd.takeCurrency(found.getPrice())) {
            MessageUtil.send(player, "not-enough-currency", Map.of(
                    "price", String.valueOf(found.getPrice()),
                    "balance", String.valueOf(pd.getCurrency())
            ));
            return;
        }

        ItemStack give = found.toItemStack();
        Map<Integer, ItemStack> leftover = player.getInventory().addItem(give);
        if (!leftover.isEmpty()) {
            for (ItemStack left : leftover.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), left);
            }
        }

        MessageUtil.send(player, "shop-bought", Map.of(
                "item", found.getName().replaceAll("&[0-9a-fk-or]", ""),
                "amount", String.valueOf(found.getAmount()),
                "price", String.valueOf(found.getPrice())
        ));

        plugin.getMenuManager().openShopMenu(player);
    }
}
