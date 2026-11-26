package org.stellardev.anticheat.gui.impl;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.check.PunishType;
import org.stellardev.anticheat.config.ConfigValue;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.gui.AbstractGui;
import org.stellardev.anticheat.gui.GuiItem;

public class CheckCategoryGui extends AbstractGui {
    private final AbstractGui parent;
    private final List<Check<?>> checks = new ArrayList<>();
    private final int[] slots = new int[]{17, 18, 26, 27};

    public CheckCategoryGui(AbstractGui parent) {
        super("&eChecks", 5);
        this.parent = parent;
    }

    @SuppressWarnings("unchecked")
    public void refresh() {
        this.setItem(0, new GuiItem(Material.ARROW).setName("&7&lBack"), event -> this.parent.open((Player)event.getWhoClicked()));
        AtomicInteger slotCounter = new AtomicInteger(10);
        Set<Integer> usedSlots = new HashSet<>();
        this.checks.sort(Comparator.comparing(Check::getFullName));
        this.checks
            .forEach(
                check -> {
                    int slot = slotCounter.getAndIncrement();

                    for (int pass = 0; pass < 2; pass++) {
                        while (usedSlots.contains(slot)) {
                            slot++;
                        }

                        for (int border : this.slots) {
                            if (slot == border) {
                                slot++;
                            }
                        }
                    }

                    usedSlots.add(slot);
                    int itemSlot = slot;
                    this.setItem(
                        slot,
                        new GuiItem(Material.PAPER)
                            .setName("&f" + check.getFullName())
                            .setLore(
                                Arrays.asList(
                                    "&7Enabled: " + (check.isEnabled() ? "&a&lON" : "&c&lOFF"),
                                    "&7Punishments: " + (check.isPunishable() ? "&a&lON" : "&c&lOFF"),
                                    "&7Punish VL: &a" + check.getMaxVl(),
                                    "&7Punish Type: &a" + check.getPunishType().name()
                                )
                            ),
                        event -> {
                            if (event.getWhoClicked().hasPermission("buzz.gui.edit")) {
                                if (event.getClick().isLeftClick()) {
                                    this.updateItem(
                                        itemSlot,
                                        new GuiItem(Material.PAPER)
                                            .setName("&f" + check.getFullName())
                                            .setLore(
                                                Arrays.asList(
                                                    "&7Enabled: " + (!check.isEnabled() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punishments: " + (check.isPunishable() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punish VL: &a" + check.getMaxVl(),
                                                    "&7Punish Type: &a" + check.getPunishType().name()
                                                )
                                            )
                                    );
                                    boolean newEnabled = !check.isEnabled();
                                    if (this.isSoundsEnabled()) {
                                        Player clicker = (Player)event.getWhoClicked();
                                        if (newEnabled) {
                                            clicker.playSound(clicker.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                                        } else {
                                            clicker.playSound(clicker.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                                        }
                                    }

                                    check.setEnabled(!check.isEnabled());
                                    Player clicker = (Player)event.getWhoClicked();
                                    clicker.sendMessage(
                                        this.plugin
                                            .getConfigManager()
                                            .getLanguage()
                                            .getToggleCheck()
                                            .replace("{check}", check.getFullName())
                                            .replace("{status}", ChatColor.translateAlternateColorCodes('&', check.isEnabled() ? "&a&lON" : "&c&lOFF"))
                                    );
                                    if (newEnabled) {
                                        clicker.sendMessage(
                                            ChatColor.translateAlternateColorCodes(
                                                '&', "&7&oWarning: Toggling checks on a live server could result in false flags."
                                            )
                                        );
                                    }

                                    AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()).setEnabled(check.isEnabled());

                                    for (PlayerData playerData : AntiCheat.getInstance().getPlayerDataManager().getAllPlayerData()) {
                                        for (Check<?> playerCheck : playerData.getCheckHolder().getAllChecks()) {
                                            if (playerCheck.getFullName().equalsIgnoreCase(check.getFullName())) {
                                                playerCheck.setEnabled(check.isEnabled());
                                            }
                                        }
                                    }

                                    for (ConfigValue<?> configValue : this.plugin.getConfigManager().getChecks().getValues()) {
                                        if (configValue.getPath().equalsIgnoreCase(check.getIdentifier() + ".enabled")) {
                                            ((ConfigValue<Object>)configValue).setValue(check.isEnabled());
                                            break;
                                        }
                                    }

                                    this.plugin.getConfigManager().getChecks().save();
                                } else if (event.getClick().isRightClick()) {
                                    this.updateItem(
                                        itemSlot,
                                        new GuiItem(Material.PAPER)
                                            .setName("&f" + check.getFullName())
                                            .setLore(
                                                Arrays.asList(
                                                    "&7Enabled: " + (check.isEnabled() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punishments: " + (!check.isPunishable() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punish VL: &a" + check.getMaxVl(),
                                                    "&7Punish Type: &a" + check.getPunishType().name()
                                                )
                                            )
                                    );
                                    boolean newPunish = !check.isPunishable();
                                    if (this.isSoundsEnabled()) {
                                        Player clicker = (Player)event.getWhoClicked();
                                        if (newPunish) {
                                            clicker.playSound(clicker.getLocation(), Sound.ORB_PICKUP, 1.0F, 1.0F);
                                        } else {
                                            clicker.playSound(clicker.getLocation(), Sound.NOTE_BASS, 1.0F, 1.0F);
                                        }
                                    }

                                    check.setPunishable(!check.isPunishable());
                                    Player clicker = (Player)event.getWhoClicked();
                                    clicker.sendMessage(
                                        this.plugin
                                            .getConfigManager()
                                            .getLanguage()
                                            .getToggleCheckPunishments()
                                            .replace("{check}", check.getFullName())
                                            .replace("{status}", ChatColor.translateAlternateColorCodes('&', check.isPunishable() ? "&a&lON" : "&c&lOFF"))
                                    );
                                    if (newPunish) {
                                        clicker.sendMessage(
                                            ChatColor.translateAlternateColorCodes(
                                                '&', "&7&oWarning: Toggling checks on a live server could result in false flags."
                                            )
                                        );
                                    }

                                    AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()).setPunishable(check.isPunishable());

                                    for (PlayerData playerData : AntiCheat.getInstance().getPlayerDataManager().getAllPlayerData()) {
                                        for (Check<?> playerCheck : playerData.getCheckHolder().getAllChecks()) {
                                            if (playerCheck.getFullName().equalsIgnoreCase(check.getFullName())) {
                                                playerCheck.setPunishable(check.isPunishable());
                                            }
                                        }
                                    }

                                    for (ConfigValue<?> configValue : this.plugin.getConfigManager().getChecks().getValues()) {
                                        if (configValue.getPath().equalsIgnoreCase(check.getIdentifier() + ".punish")) {
                                            ((ConfigValue<Object>)configValue).setValue(check.isPunishable());
                                            break;
                                        }
                                    }

                                    this.plugin.getConfigManager().getChecks().save();
                                } else if (event.getClick().isCreativeAction()) {
                                    this.updateItem(
                                        itemSlot,
                                        new GuiItem(Material.PAPER)
                                            .setName("&f" + check.getFullName())
                                            .setLore(
                                                Arrays.asList(
                                                    "&7Enabled: " + (check.isEnabled() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punishments: " + (check.isPunishable() ? "&a&lON" : "&c&lOFF"),
                                                    "&7Punish VL: &a" + check.getMaxVl(),
                                                    "&7Punish Type: &a" + check.getPunishType().toggle().name()
                                                )
                                            )
                                    );
                                    if (this.isSoundsEnabled()) {
                                        Player clicker = (Player)event.getWhoClicked();
                                        clicker.playSound(clicker.getLocation(), Sound.ITEM_PICKUP, 1.0F, 1.0F);
                                    }

                                    check.setPunishType(check.getPunishType().toggle());
                                    Player clicker = (Player)event.getWhoClicked();
                                    clicker.sendMessage(
                                        this.plugin
                                            .getConfigManager()
                                            .getLanguage()
                                            .getToggleCheckPunishmentType()
                                            .replace("{check}", check.getFullName())
                                            .replace(
                                                "{status}",
                                                ChatColor.translateAlternateColorCodes('&', check.getPunishType() == PunishType.BAN ? "&c&lBAN" : "&a&lKICK")
                                            )
                                    );
                                    AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()).setPunishType(check.getPunishType());

                                    for (PlayerData playerData : AntiCheat.getInstance().getPlayerDataManager().getAllPlayerData()) {
                                        for (Check<?> playerCheck : playerData.getCheckHolder().getAllChecks()) {
                                            if (playerCheck.getFullName().equalsIgnoreCase(check.getFullName())) {
                                                playerCheck.setPunishType(check.getPunishType());
                                            }
                                        }
                                    }

                                    for (ConfigValue<?> configValue : this.plugin.getConfigManager().getChecks().getValues()) {
                                        if (configValue.getPath().equalsIgnoreCase(check.getIdentifier() + ".punish-type")) {
                                            ((ConfigValue<Object>)configValue).setValue(check.getPunishType().name());
                                            break;
                                        }
                                    }

                                    this.plugin.getConfigManager().getChecks().save();
                                }
                            }
                        }
                    );
                }
            );
    }

    public AbstractGui getParent() {
        return this.parent;
    }

    public List<Check<?>> getChecks() {
        return this.checks;
    }

    public int[] getSlots() {
        return this.slots;
    }
}
