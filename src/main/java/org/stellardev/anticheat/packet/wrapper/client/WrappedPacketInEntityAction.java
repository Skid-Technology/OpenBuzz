package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInEntityAction extends PacketWrapper {
    private EntityActionType action;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        if (LEGACY_1_7) {
            this.action = EntityActionType.values()[packet.getIntegers().read(1) - 1];
        } else {
            this.action = EntityActionType.values()[packet.getPlayerActions().read(0).ordinal()];
        }
    }

    public EntityActionType getAction() {
        return this.action;
    }
}
