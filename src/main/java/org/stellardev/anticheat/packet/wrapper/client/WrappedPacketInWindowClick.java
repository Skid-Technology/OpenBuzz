package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.bukkit.inventory.ItemStack;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInWindowClick extends PacketWrapper {
    private int windowId;
    private int slot;
    private int button;
    private int mode;
    private short actionNumber;
    private ItemStack clickedItem;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.windowId = packet.getIntegers().read(0);
        this.slot = packet.getIntegers().read(1);
        this.button = packet.getIntegers().read(2);
        this.actionNumber = packet.getShorts().read(0);
        this.mode = packet.getIntegers().read(3);
        this.clickedItem = packet.getItemModifier().read(0);
    }

    public int getWindowId() {
        return this.windowId;
    }

    public int getSlot() {
        return this.slot;
    }

    public int getButton() {
        return this.button;
    }

    public int getMode() {
        return this.mode;
    }

    public short getActionNumber() {
        return this.actionNumber;
    }

    public ItemStack getClickedItem() {
        return this.clickedItem;
    }
}
