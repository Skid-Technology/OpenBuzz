package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutEntityLook extends PacketWrapper {
    private int entityId;
    private float yaw;
    private float pitch;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        StructureModifier<Byte> bytes = packet.getBytes();
        this.entityId = integers.read(0);
        this.yaw = bytes.read(0) / 256.0F * 360.0F;
        this.pitch = bytes.read(1) / 256.0F * 360.0F;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }
}
