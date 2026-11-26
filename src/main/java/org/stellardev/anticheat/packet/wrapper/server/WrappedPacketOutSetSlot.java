package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutSetSlot extends PacketWrapper {
    private int slot;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.slot = packet.getIntegers().read(1);
    }

    public int getSlot() {
        return this.slot;
    }
}
