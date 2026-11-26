package org.stellardev.anticheat.gui.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.gui.AbstractGui;
import org.stellardev.anticheat.gui.GuiItem;
import org.stellardev.anticheat.util.mc.XMaterial;

public class CpsGui extends AbstractGui {
    private final AbstractGui parent;
    private final Material skullMaterial = XMaterial.WHITE_STAINED_GLASS_PANE.parseMaterial();

    public CpsGui(AbstractGui parent) {
        super("&eCPS", 4);
        this.parent = parent;
        this.setItem(0, new GuiItem(Material.ARROW).setName("&7&lBack"), event -> parent.open((Player)event.getWhoClicked()));
        this.setItem(
            4,
            new GuiItem(Material.YELLOW_FLOWER)
                .setName("&eInfo")
                .setLore(
                    Arrays.asList(
                        "&7Displays the highest and latest CPS recorded",
                        "&7from players. Sorted by top highest CPS.",
                        "&4&lWarning:",
                        "&cThis should not be used as definitive",
                        "&cevidence to ban players. CPS values",
                        "&ccan be inaccurate at times."
                    )
                ),
            event -> {}
        );
        Map<PlayerData, Double> cpsMap = new HashMap<>();
        this.plugin.getPlayerDataManager().getAllPlayerData().forEach(data -> cpsMap.put(data, data.getActionTracker().getHighestCps()));
        AtomicInteger slotCounter = new AtomicInteger(9);
        cpsMap.entrySet()
            .stream()
            .sorted(Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(36L)
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue, (a, b) -> a, LinkedHashMap::new))
            .forEach(
                (data, highestCps) -> {
                    int slot = slotCounter.getAndIncrement();
                    int amount = highestCps.intValue();
                    this.setSkullItem(
                        slot,
                        new GuiItem(Material.SKULL_ITEM, amount > 0 ? amount : 1, (short)3)
                            .setName("&b" + data.getPlayer().getName())
                            .setLore(Arrays.asList("&7Highest: &f" + round(highestCps, 2), "&7Recent: &f" + round(data.getActionTracker().getRecentCps(), 2))),
                        data.getPlayer().getName(),
                        event -> {
                            if (event.getWhoClicked().hasPermission("buzz.gui.cps")) {
                                event.getWhoClicked().teleport(data.getPlayer());
                            }
                        }
                    );
                }
            );
    }

    public void refresh() {
        int rows = 4;
        IntStream.range(0, rows * 9).forEach(slot -> this.setItem(slot, new GuiItem(this.skullMaterial).setName(" "), event -> {}));
        this.getItems().forEach((slot, item) -> this.getInventory().setItem(slot, item.copy().setName(item.getItemMeta().getDisplayName())));
        this.setItem(0, new GuiItem(Material.ARROW).setName("&7&lBack"), event -> this.parent.open((Player)event.getWhoClicked()));
        this.setItem(
            4,
            new GuiItem(Material.YELLOW_FLOWER)
                .setName("&eInfo")
                .setLore(
                    Arrays.asList(
                        "&7Displays the highest and latest CPS recorded",
                        "&7from players. Sorted by top highest CPS.",
                        "&4&lWarning:",
                        "&cThis should not be used as definitive",
                        "&cevidence to ban players. CPS values",
                        "&ccan be inaccurate at times."
                    )
                ),
            event -> {}
        );
        Map<PlayerData, Double> cpsMap = new HashMap<>();
        this.plugin.getPlayerDataManager().getAllPlayerData().forEach(data -> cpsMap.put(data, data.getActionTracker().getHighestCps()));
        AtomicInteger slotCounter = new AtomicInteger(9);
        cpsMap.entrySet()
            .stream()
            .sorted(Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(36L)
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue, (a, b) -> a, LinkedHashMap::new))
            .forEach(
                (data, highestCps) -> {
                    int slot = slotCounter.getAndIncrement();
                    int amount = highestCps.intValue();
                    this.setSkullItem(
                        slot,
                        new GuiItem(Material.SKULL_ITEM, amount > 0 ? amount : 1, (short)3)
                            .setName("&b" + data.getPlayer().getName())
                            .setLore(Arrays.asList("&7Highest: &f" + round(highestCps, 2), "&7Recent: &f" + round(data.getActionTracker().getRecentCps(), 2))),
                        data.getPlayer().getName(),
                        event -> {
                            if (event.getWhoClicked().hasPermission("buzz.gui.cps")) {
                                event.getWhoClicked().teleport(data.getPlayer());
                            }
                        }
                    );
                }
            );
    }

    public static double round(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }

        BigDecimal bd;
        try {
            bd = BigDecimal.valueOf(value);
            bd = bd.setScale(places, RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            return value;
        }

        return bd.doubleValue();
    }
}
