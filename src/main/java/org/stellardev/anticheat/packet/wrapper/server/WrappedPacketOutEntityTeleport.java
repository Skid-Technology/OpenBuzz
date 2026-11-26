package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.utility.MinecraftVersion;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutEntityTeleport extends PacketWrapper {
    private int entityId;
    private double x;
    private double y;
    private double z;
    private int rawX;
    private int rawY;
    private int rawZ;
    private float yaw;
    private float pitch;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        StructureModifier<Double> doubles = packet.getDoubles();
        StructureModifier<Byte> bytes = packet.getBytes();
        this.entityId = integers.read(0);
        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
            this.x = doubles.read(0);
            this.y = doubles.read(1);
            this.z = doubles.read(2);
        } else {
            this.rawX = integers.read(1);
            this.rawY = integers.read(2);
            this.rawZ = integers.read(3);
            this.x = integers.read(1) / 32.0;
            this.y = integers.read(2) / 32.0;
            this.z = integers.read(3) / 32.0;
        }

        this.yaw = bytes.read(0) / 256.0F * 360.0F;
        this.pitch = bytes.read(1) / 256.0F * 360.0F;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public int getRawX() {
        return this.rawX;
    }

    public int getRawY() {
        return this.rawY;
    }

    public int getRawZ() {
        return this.rawZ;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }
}
