package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutEntityVelocity extends PacketWrapper {
    private int entityId;
    private double velocityX;
    private double velocityY;
    private double velocityZ;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        this.entityId = integers.read(0);
        this.velocityX = integers.read(1) / 8000.0;
        this.velocityY = integers.read(2) / 8000.0;
        this.velocityZ = integers.read(3) / 8000.0;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public double getVelocityX() {
        return this.velocityX;
    }

    public double getVelocityY() {
        return this.velocityY;
    }

    public double getVelocityZ() {
        return this.velocityZ;
    }
}
