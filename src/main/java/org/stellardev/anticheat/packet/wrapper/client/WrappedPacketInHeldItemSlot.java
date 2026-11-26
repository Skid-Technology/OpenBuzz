package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInHeldItemSlot extends PacketWrapper {
    private int slot;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.slot = packet.getIntegers().read(0);
    }

    public int getSlot() {
        return this.slot;
    }
}
