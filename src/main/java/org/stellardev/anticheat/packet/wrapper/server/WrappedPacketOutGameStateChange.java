package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutGameStateChange extends PacketWrapper {
    private int reason;
    private float value;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Float> floats = packet.getFloat();
        StructureModifier<Integer> integers = packet.getIntegers();
        this.reason = integers.read(0);
        this.value = floats.read(0);
    }

    public int getReason() {
        return this.reason;
    }

    public float getValue() {
        return this.value;
    }
}
