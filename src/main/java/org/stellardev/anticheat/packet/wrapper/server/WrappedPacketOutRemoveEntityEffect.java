package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.utility.MinecraftVersion;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutRemoveEntityEffect extends PacketWrapper {
    private int entityId;
    private int effectId;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        this.entityId = integers.read(0);
        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
            this.effectId = packet.getEffectTypes().read(0).getId();
        } else {
            this.effectId = integers.read(1);
        }
    }

    public int getEntityId() {
        return this.entityId;
    }

    public int getEffectId() {
        return this.effectId;
    }
}
