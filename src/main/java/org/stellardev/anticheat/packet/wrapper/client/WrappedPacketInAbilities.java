package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInAbilities extends PacketWrapper {
    private float flySpeed;
    private float walkSpeed;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Float> floats = packet.getFloat();
        this.flySpeed = floats.read(0);
        this.walkSpeed = floats.read(1);
    }

    public float getFlySpeed() {
        return this.flySpeed;
    }

    public float getWalkSpeed() {
        return this.walkSpeed;
    }
}
