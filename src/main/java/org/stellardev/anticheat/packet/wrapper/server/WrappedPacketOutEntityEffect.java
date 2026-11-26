package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutEntityEffect extends PacketWrapper {
    private int entityId;
    private byte effectId;
    private byte amplifier;
    private int duration;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        StructureModifier<Byte> bytes = packet.getBytes();
        StructureModifier<Short> shorts = packet.getShorts();
        this.entityId = integers.read(0);
        this.effectId = bytes.read(0);
        this.amplifier = bytes.read(1);
        if (LEGACY_1_7) {
            this.duration = shorts.read(0);
        } else {
            this.duration = integers.read(1);
        }
    }

    public int getEntityId() {
        return this.entityId;
    }

    public byte getEffectId() {
        return this.effectId;
    }

    public byte getAmplifier() {
        return this.amplifier;
    }

    public int getDuration() {
        return this.duration;
    }
}
