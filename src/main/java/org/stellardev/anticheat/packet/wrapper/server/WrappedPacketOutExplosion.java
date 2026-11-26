package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutExplosion extends PacketWrapper {
    private double motionX;
    private double motionY;
    private double motionZ;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Float> floats = packet.getFloat();
        this.motionX = floats.read(1);
        this.motionY = floats.read(2);
        this.motionZ = floats.read(3);
    }

    public double getMotionX() {
        return this.motionX;
    }

    public double getMotionY() {
        return this.motionY;
    }

    public double getMotionZ() {
        return this.motionZ;
    }
}
