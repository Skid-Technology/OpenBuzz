package org.stellardev.anticheat.gui;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.meta.SkullMeta;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.gui.impl.CheckCategoryGui;
import org.stellardev.anticheat.util.mc.XMaterial;

public abstract class AbstractGui implements InventoryHolder {
    protected final AntiCheat plugin = AntiCheat.getInstance();
    private final Material primaryFiller = XMaterial.BLUE_STAINED_GLASS_PANE.parseMaterial();
    private final Material secondaryFiller = XMaterial.YELLOW_STAINED_GLASS_PANE.parseMaterial();
    private final String title;
    private final int rows;
    private final Inventory inventory;
    private final Map<Integer, GuiItem> items = new HashMap<>();
    private final Map<Integer, Consumer<InventoryClickEvent>> clickHandlers = new HashMap<>();
    private final boolean soundsEnabled = AntiCheat.getInstance().getConfigManager().getCheckSettings().getGuiSounds().getValue();

    public AbstractGui(String title, int rows) {
        title = ChatColor.translateAlternateColorCodes('&', title);
        this.inventory = Bukkit.createInventory(this, rows * 9, title);
        this.title = title;
        this.rows = rows;
        IntStream.range(0, rows * 9).forEach(slot -> {
            Material filler = slot % 2 == 0 ? this.primaryFiller : this.secondaryFiller;
            this.setItem(slot, new GuiItem(filler).setName(" "), event -> {});
        });
        this.items.forEach((slot, item) -> this.inventory.setItem(slot, item.copy().setName(item.getItemMeta().getDisplayName())));
    }

    protected void setItem(int slot, GuiItem item, Consumer<InventoryClickEvent> handler) {
        this.items.put(slot, item);
        this.clickHandlers.put(slot, handler);
        if (this.inventory != null) {
            this.inventory.setItem(slot, item);
        }
    }

    protected void setSkullItem(int slot, GuiItem item, String owner, Consumer<InventoryClickEvent> handler) {
        SkullMeta meta = (SkullMeta)item.getItemMeta();
        meta.setOwner(owner);
        item.setItemMeta(meta);
        this.items.put(slot, item);
        this.clickHandlers.put(slot, handler);
        if (this.inventory != null) {
            this.inventory.setItem(slot, item);
        }
    }

    public void open(Player player) {
        if (this.isSoundsEnabled()) {
            if (this instanceof CheckCategoryGui) {
                player.playSound(player.getLocation(), Sound.WOOD_CLICK, 2.0F, 1.0F);
            } else {
                player.playSound(player.getLocation(), Sound.BAT_TAKEOFF, 2.0F, 2.0F);
            }
        }

        if (this.inventory != null) {
            player.openInventory(this.inventory);
        }
    }

    public void updateItem(int slot, GuiItem item) {
        this.items.put(slot, item);
        this.inventory.setItem(slot, item);
    }

    public void handleClick(InventoryClickEvent event) {
        int slot = event.getSlot();
        if (this.clickHandlers.containsKey(slot)) {
            this.clickHandlers.get(slot).accept(event);
        }
    }

    public AntiCheat getPlugin() {
        return this.plugin;
    }

    public Material getPrimaryFiller() {
        return this.primaryFiller;
    }

    public Material getSecondaryFiller() {
        return this.secondaryFiller;
    }

    public String getTitle() {
        return this.title;
    }

    public int getRows() {
        return this.rows;
    }

    @Override
    public Inventory getInventory() {
        return this.inventory;
    }

    public Map<Integer, GuiItem> getItems() {
        return this.items;
    }

    public Map<Integer, Consumer<InventoryClickEvent>> getClickHandlers() {
        return this.clickHandlers;
    }

    public boolean isSoundsEnabled() {
        return this.soundsEnabled;
    }
}
