package org.stellardev.anticheat.gui;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public class GuiListener implements Listener {
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        Inventory inventory = event.getClickedInventory() != null ? event.getClickedInventory() : event.getInventory();
        if (inventory != null && inventory.getHolder() instanceof AbstractGui) {
            ((AbstractGui)inventory.getHolder()).handleClick(event);
            event.setCancelled(true);
        } else if (event.getView().getTopInventory().getHolder() instanceof AbstractGui) {
            event.setCancelled(true);
        }
    }
}
