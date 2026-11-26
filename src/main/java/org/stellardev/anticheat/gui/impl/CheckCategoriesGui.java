package org.stellardev.anticheat.gui.impl;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.gui.AbstractGui;
import org.stellardev.anticheat.gui.GuiItem;

public class CheckCategoriesGui extends AbstractGui {
    private final AbstractGui parent;
    private final Map<Integer, CheckCategoryGui> categoryGuis = new HashMap<>();

    public CheckCategoriesGui(AbstractGui parent) {
        super("&eChecks", 4);
        this.parent = parent;
        AtomicInteger slot = new AtomicInteger(10);
        this.setItem(0, new GuiItem(Material.ARROW).setName("&7&lBack"), event -> parent.open((Player)event.getWhoClicked()));
        Arrays.stream(CheckType.values())
            .sorted(Comparator.comparingInt(type -> {
                char[] chars = type.getMaterial().name().toCharArray();
                return chars[0] + chars[1] + chars[2];
            }))
            .forEach(
                type -> {
                    int count = (int)AntiCheat.getInstance()
                        .getCheckManager()
                        .getGlobalCheckHolder()
                        .getAllChecks()
                        .stream()
                        .filter(check -> check.getType() == type)
                        .count();
                    GuiItem item = new GuiItem(type.getMaterial()).setName("&e&l" + type.getName());
                    item.setAmount(count);

                    for (int border = 17; border < 19; border++) {
                        if (slot.get() == border) {
                            slot.getAndIncrement();
                        }
                    }

                    this.categoryGuis.put(type.ordinal(), new CheckCategoryGui(this));
                    this.setItem(
                        slot.getAndIncrement(), item, event -> this.categoryGuis.get(type.ordinal()).open((Player)event.getWhoClicked())
                    );
                }
            );
        AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder().getAllChecks().forEach(check -> {
            int ordinal = check.getType().ordinal();
            if (this.categoryGuis.containsKey(ordinal)) {
                this.categoryGuis.get(ordinal).getChecks().add(check);
            }
        });
        this.categoryGuis.values().forEach(CheckCategoryGui::refresh);
    }
}
