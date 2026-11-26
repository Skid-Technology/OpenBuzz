package org.stellardev.anticheat.gui.impl;

import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.config.ConfigValue;
import org.stellardev.anticheat.gui.AbstractGui;
import org.stellardev.anticheat.gui.GuiItem;

public class SettingsGui extends AbstractGui {
    private final AbstractGui parent;

    public SettingsGui(AbstractGui parent) {
        super("&eSettings", 3);
        this.parent = parent;
        ConfigValue<Boolean> moveSetback = this.plugin.getConfigManager().getCheckSettings().getMoveSetback();
        ConfigValue<Boolean> autoBan = this.plugin.getConfigManager().getCheckSettings().getAutoBan();
        ConfigValue<Boolean> autoKick = this.plugin.getConfigManager().getCheckSettings().getAutoKick();
        this.setItem(0, new GuiItem(Material.ARROW).setName("&7&lBack"), event -> parent.open((Player)event.getWhoClicked()));
        this.setItem(
            10,
            new GuiItem(moveSetback.getValue() ? Material.EMERALD : Material.REDSTONE)
                .setName(moveSetback.getValue() ? "&7Setbacks: &aEnabled" : "&7Setbacks: &cDisabled"),
            event -> {
                moveSetback.setValue(!moveSetback.getValue());
                this.updateItem(
                    10,
                    new GuiItem(moveSetback.getValue() ? Material.EMERALD : Material.REDSTONE)
                        .setName(moveSetback.getValue() ? "&7Setbacks: &aEnabled" : "&7Setbacks: &cDisabled")
                );
                this.plugin.getConfigManager().getCheckSettings().save();
                if (this.isSoundsEnabled()) {
                    boolean enabled = moveSetback.getValue();
                    Player clicker = (Player)event.getWhoClicked();
                    if (enabled) {
                        clicker.playSound(clicker.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                    } else {
                        clicker.playSound(clicker.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                    }
                }
            }
        );
        this.setItem(
            12,
            new GuiItem(autoBan.getValue() ? Material.REDSTONE_TORCH_ON : Material.PAPER)
                .setName(autoBan.getValue() ? "&7Autobans: &aEnabled" : "&7Autobans: &cDisabled"),
            event -> {
                autoBan.setValue(!autoBan.getValue());
                this.updateItem(
                    12,
                    new GuiItem(autoBan.getValue() ? Material.REDSTONE_TORCH_ON : Material.PAPER)
                        .setName(autoBan.getValue() ? "&7Autobans: &aEnabled" : "&7Autobans: &cDisabled")
                );
                this.plugin.getConfigManager().getCheckSettings().save();
                if (this.isSoundsEnabled()) {
                    boolean enabled = autoBan.getValue();
                    Player clicker = (Player)event.getWhoClicked();
                    if (enabled) {
                        clicker.playSound(clicker.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                    } else {
                        clicker.playSound(clicker.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                    }
                }
            }
        );
        this.setItem(
            14,
            new GuiItem(autoKick.getValue() ? Material.FIREBALL : Material.CLAY_BALL)
                .setName(autoKick.getValue() ? "&7Autokicks: &aEnabled" : "&7Autokicks: &cDisabled"),
            event -> {
                autoKick.setValue(!autoKick.getValue());
                this.updateItem(
                    14,
                    new GuiItem(autoKick.getValue() ? Material.FIREBALL : Material.CLAY_BALL)
                        .setName(autoKick.getValue() ? "&7Autokicks: &aEnabled" : "&7Autokicks: &cDisabled")
                );
                this.plugin.getConfigManager().getCheckSettings().save();
                if (this.isSoundsEnabled()) {
                    boolean enabled = autoKick.getValue();
                    Player clicker = (Player)event.getWhoClicked();
                    if (enabled) {
                        clicker.playSound(clicker.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                    } else {
                        clicker.playSound(clicker.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                    }
                }
            }
        );
    }
}
