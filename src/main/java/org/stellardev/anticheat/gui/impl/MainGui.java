package org.stellardev.anticheat.gui.impl;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.gui.AbstractGui;
import org.stellardev.anticheat.gui.GuiItem;

public class MainGui extends AbstractGui {
    private final CheckCategoriesGui checkCategoriesGui = new CheckCategoriesGui(this);
    private final SettingsGui settingsGui = new SettingsGui(this);
    public final CpsGui cpsGui = new CpsGui(this);

    public MainGui() {
        super("&eBuzz", 3);
        this.setItem(10, new GuiItem(Material.PAPER).setName("&eCPS").setLore("&7View players with highest CPS"), event -> {
            this.cpsGui.refresh();
            this.cpsGui.open((Player)event.getWhoClicked());
        });
        this.setItem(
            13,
            new GuiItem(Material.BOOK).setName("&eChecks").setLore("&7Manage and edit checks"),
            event -> this.checkCategoriesGui.open((Player)event.getWhoClicked())
        );
        this.setItem(
            16,
            new GuiItem(Material.ANVIL).setName("&eSettings").setLore("&7Manage setbacks and global punishments"),
            event -> this.settingsGui.open((Player)event.getWhoClicked())
        );
    }
}
