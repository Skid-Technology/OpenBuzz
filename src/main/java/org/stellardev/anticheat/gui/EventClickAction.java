package org.stellardev.anticheat.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;

public interface EventClickAction extends ClickAction {
    @Override
    default void onClick(Player player) {
    }

    void onClick(Player player, InventoryClickEvent event);
}
