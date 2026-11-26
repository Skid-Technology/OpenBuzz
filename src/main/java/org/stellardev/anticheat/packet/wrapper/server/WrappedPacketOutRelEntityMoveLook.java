package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.utility.MinecraftVersion;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutRelEntityMoveLook extends PacketWrapper {
    private int entityId;
    private double deltaX;
    private double deltaY;
    private double deltaZ;
    private int rawDeltaX;
    private int rawDeltaY;
    private int rawDeltaZ;
    private float yaw;
    private float pitch;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        StructureModifier<Short> shorts = packet.getShorts();
        StructureModifier<Byte> bytes = packet.getBytes();
        this.entityId = integers.read(0);
        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
            if (this.minecraftVersion.isAtLeast(MinecraftVersion.VILLAGE_UPDATE)) {
                this.rawDeltaX = shorts.read(0);
                this.rawDeltaY = shorts.read(1);
                this.rawDeltaZ = shorts.read(2);
                this.deltaX = shorts.read(0) / 4096.0;
                this.deltaY = shorts.read(1) / 4096.0;
                this.deltaZ = shorts.read(2) / 4096.0;
            } else {
                this.rawDeltaX = integers.read(0);
                this.rawDeltaY = integers.read(1);
                this.rawDeltaZ = integers.read(2);
                this.deltaX = integers.read(0) / 4096.0;
                this.deltaY = integers.read(1) / 4096.0;
                this.deltaZ = integers.read(2) / 4096.0;
            }

            this.yaw = bytes.read(0) / 256.0F * 360.0F;
            this.pitch = bytes.read(1) / 256.0F * 360.0F;
        } else {
            this.rawDeltaX = bytes.read(0);
            this.rawDeltaY = bytes.read(1);
            this.rawDeltaZ = bytes.read(2);
            this.deltaX = bytes.read(0) / 32.0;
            this.deltaY = bytes.read(1) / 32.0;
            this.deltaZ = bytes.read(2) / 32.0;
            this.yaw = bytes.read(3) / 256.0F * 360.0F;
            this.pitch = bytes.read(4) / 256.0F * 360.0F;
        }
    }

    public int getEntityId() {
        return this.entityId;
    }

    public double getDeltaX() {
        return this.deltaX;
    }

    public double getDeltaY() {
        return this.deltaY;
    }

    public double getDeltaZ() {
        return this.deltaZ;
    }

    public int getRawDeltaX() {
        return this.rawDeltaX;
    }

    public int getRawDeltaY() {
        return this.rawDeltaY;
    }

    public int getRawDeltaZ() {
        return this.rawDeltaZ;
    }

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }
}
