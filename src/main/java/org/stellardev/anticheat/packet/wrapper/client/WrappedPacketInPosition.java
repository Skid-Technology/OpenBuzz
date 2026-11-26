package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;

public class WrappedPacketInPosition extends WrappedPacketInFlying {
    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Boolean> booleans = packet.getBooleans();
        this.onGround = booleans.read(0);
        this.hasPosition = booleans.read(1);
        this.hasLook = booleans.read(2);
        StructureModifier<Double> doubles = packet.getDoubles();
        this.x = doubles.read(0);
        this.y = doubles.read(1);
        this.z = doubles.read(2);
    }
}
