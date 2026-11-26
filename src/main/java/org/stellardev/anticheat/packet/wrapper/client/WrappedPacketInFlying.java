package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInFlying extends PacketWrapper {
    protected double x;
    protected double y;
    protected double z;
    protected float yaw;
    protected float pitch;
    protected boolean onGround;
    protected boolean hasPosition;
    protected boolean hasLook;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Boolean> booleans = packet.getBooleans();
        this.onGround = booleans.read(0);
        this.hasPosition = booleans.read(1);
        this.hasLook = booleans.read(2);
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

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public boolean isHasPosition() {
        return this.hasPosition;
    }

    public boolean isHasLook() {
        return this.hasLook;
    }
}
