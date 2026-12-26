package ru.sloomy.quest.model;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import ru.sloomy.quest.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;

public class ShopItem {

    private final int slot;
    private final Material material;
    private final int amount;
    private final int price;
    private final String name;
    private final List<String> lore;

    public ShopItem(int slot, Material material, int amount, int price, String name, List<String> lore) {
        this.slot = slot;
        this.material = material;
        this.amount = amount;
        this.price = price;
        this.name = name;
        this.lore = lore != null ? lore : new ArrayList<>();
    }

    public int getSlot() {
        return slot;
    }

    public Material getMaterial() {
        return material;
    }

    public int getAmount() {
        return amount;
    }

    public int getPrice() {
        return price;
    }

    public String getName() {
        return name;
    }

    public List<String> getLore() {
        return lore;
    }

    public ItemStack toItemStack() {
        ItemStack item = new ItemStack(material, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            if (!lore.isEmpty()) {
                List<net.kyori.adventure.text.Component> components = new ArrayList<>();
                for (String line : lore) {
                    components.add(MessageUtil.color(line));
                }
                meta.lore(components);
            }
            item.setItemMeta(meta);
        }
        return item;
    }

    public ItemStack toDisplayItem() {
        ItemStack item = new ItemStack(material, Math.min(amount, 64));
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MessageUtil.color(name));
            List<net.kyori.adventure.text.Component> components = new ArrayList<>();
            for (String line : lore) {
                components.add(MessageUtil.color(line));
            }
            components.add(MessageUtil.color("&8"));
            components.add(MessageUtil.color("&eНажмите, чтобы купить"));
            meta.lore(components);
            item.setItemMeta(meta);
        }
        return item;
    }
}
