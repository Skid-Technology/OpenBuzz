package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.WrappedGameProfile;
import java.util.UUID;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutNamedEntitySpawn extends PacketWrapper {
    private int entityId;
    private UUID uuid;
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
        StructureModifier<Byte> bytes = packet.getBytes();
        if (LEGACY_1_7) {
            StructureModifier<WrappedGameProfile> gameProfiles = packet.getGameProfiles();
            this.uuid = gameProfiles.read(0).getUUID();
        } else {
            StructureModifier<UUID> uuids = packet.getUUIDs();
            this.uuid = uuids.read(0);
        }

        this.entityId = integers.read(0);
        this.rawX = integers.read(1);
        this.rawY = integers.read(2);
        this.rawZ = integers.read(3);
        this.x = integers.read(1) / 32.0;
        this.y = integers.read(2) / 32.0;
        this.z = integers.read(3) / 32.0;
        this.yaw = bytes.read(0) / 256.0F * 360.0F;
        this.pitch = bytes.read(1) / 256.0F * 360.0F;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public UUID getUuid() {
        return this.uuid;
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
