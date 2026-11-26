package org.stellardev.anticheat.gui;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class GuiItem extends ItemStack implements Cloneable {
    public ClickAction clickAction;

    public GuiItem() {
    }

    public GuiItem(Material material) {
        super(material);
    }

    public GuiItem(Material material, int amount) {
        super(material, amount);
    }

    public GuiItem(Material material, int amount, short damage) {
        super(material, amount, damage);
    }

    public GuiItem(ItemStack stack) {
        super(stack);
    }

    public GuiItem setName(String name) {
        ItemMeta meta = this.getItemMeta();
        meta.setDisplayName(ChatColor.translateAlternateColorCodes('&', name));
        this.setItemMeta(meta);
        return this;
    }

    public GuiItem setLore(List<String> lines) {
        ItemMeta meta = this.getItemMeta();
        List<String> colored = new ArrayList<>();
        lines.forEach(line -> colored.add(ChatColor.translateAlternateColorCodes('&', line)));
        meta.setLore(colored);
        this.setItemMeta(meta);
        return this;
    }

    public GuiItem setLore(String... lines) {
        ItemMeta meta = this.getItemMeta();
        List<String> colored = new ArrayList<>();

        for (String line : lines) {
            colored.add(ChatColor.translateAlternateColorCodes('&', line));
        }

        meta.setLore(colored);
        this.setItemMeta(meta);
        return this;
    }

    public GuiItem setClickAction(ClickAction action) {
        this.clickAction = action;
        return this;
    }

    public GuiItem setClickAction(EventClickAction action) {
        this.clickAction = action;
        return this;
    }

    public GuiItem copy() {
        return new GuiItem(this);
    }
}
