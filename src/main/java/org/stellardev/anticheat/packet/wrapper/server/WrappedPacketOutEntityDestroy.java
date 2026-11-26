package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutEntityDestroy extends PacketWrapper {
    private int[] entityIds;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<int[]> integerArrays = packet.getIntegerArrays();
        this.entityIds = integerArrays.read(0);
    }

    public int[] getEntityIds() {
        return this.entityIds;
    }
}
