package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutSpawnEntity extends PacketWrapper {
    private int entityId;
    private int x;
    private int y;
    private int z;
    private int velocityX;
    private int velocityY;
    private int velocityZ;
    private int pitch;
    private int yaw;
    private int type;
    private int objectData;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        this.entityId = integers.read(0);
        this.x = integers.read(1);
        this.y = integers.read(2);
        this.z = integers.read(3);
        this.velocityX = integers.read(4);
        this.velocityY = integers.read(5);
        this.velocityZ = integers.read(6);
        this.pitch = integers.read(7);
        this.yaw = integers.read(8);
        this.type = integers.read(9);
        this.objectData = integers.read(10);
    }

    public int getEntityId() {
        return this.entityId;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public int getZ() {
        return this.z;
    }

    public int getVelocityX() {
        return this.velocityX;
    }

    public int getVelocityY() {
        return this.velocityY;
    }

    public int getVelocityZ() {
        return this.velocityZ;
    }

    public int getPitch() {
        return this.pitch;
    }

    public int getYaw() {
        return this.yaw;
    }

    public int getType() {
        return this.type;
    }

    public int getObjectData() {
        return this.objectData;
    }
}
