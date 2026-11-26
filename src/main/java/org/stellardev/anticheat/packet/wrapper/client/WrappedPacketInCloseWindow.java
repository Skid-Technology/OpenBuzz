package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInCloseWindow extends PacketWrapper {
    private int windowId;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.windowId = packet.getIntegers().read(0);
    }

    public int getWindowId() {
        return this.windowId;
    }
}
