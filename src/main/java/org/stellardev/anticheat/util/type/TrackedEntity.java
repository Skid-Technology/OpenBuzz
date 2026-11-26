package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutNamedEntitySpawn;
import org.stellardev.anticheat.util.mc.AxisAlignedBB;
import org.stellardev.anticheat.util.mc.CustomLocation;

public class TrackedEntity {
    public double minX;
    public double maxX;
    public double minY;
    public double maxY;
    public double minZ;
    public double maxZ;
    public int interpolationTicks;
    public double serverX;
    public double serverY;
    public double serverZ;
    public boolean interpolating;
    public int ticksSinceUpdate;
    public int entityId;

    public TrackedEntity(WrappedPacketOutNamedEntitySpawn packet) {
        this.serverX = packet.getRawX();
        this.serverY = packet.getRawY();
        this.serverZ = packet.getRawZ();
        this.minX = this.serverX / 32.0;
        this.minY = this.serverY / 32.0;
        this.minZ = this.serverZ / 32.0;
        this.maxX = this.minX;
        this.maxY = this.minY;
        this.maxZ = this.minZ;
        this.interpolationTicks = 0;
        this.entityId = packet.getEntityId();
        this.interpolating = true;
    }

    public CustomLocation getCenterLocation() {
        return new CustomLocation((this.minX + this.maxX) / 2.0, (this.minY + this.maxY) / 2.0, (this.minZ + this.maxZ) / 2.0);
    }

    public AxisAlignedBB getBoundingBox() {
        float halfWidth = 0.3F;
        float height = 1.8F;
        return new AxisAlignedBB(this.minX - halfWidth, this.minY, this.minZ - halfWidth, this.maxX + halfWidth, this.maxY + height, this.maxZ + halfWidth);
    }
}
