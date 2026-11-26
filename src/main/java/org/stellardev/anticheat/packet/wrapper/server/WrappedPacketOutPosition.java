package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutPosition extends PacketWrapper {
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Double> doubles = packet.getDoubles();
        StructureModifier<Float> floats = packet.getFloat();
        this.x = doubles.read(0);
        this.y = doubles.read(1);
        if (LEGACY_1_7) {
            this.y -= 1.62F;
        }

        this.z = doubles.read(2);
        this.yaw = floats.read(0);
        this.pitch = floats.read(1);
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
}
