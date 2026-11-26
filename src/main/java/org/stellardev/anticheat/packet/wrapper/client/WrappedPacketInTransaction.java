package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInTransaction extends PacketWrapper {
    private short actionNumber;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.actionNumber = packet.getShorts().read(0);
    }

    public short getActionNumber() {
        return this.actionNumber;
    }
}
