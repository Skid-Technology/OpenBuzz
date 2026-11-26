package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutOpenWindow extends PacketWrapper {
    private String windowType;
    private int slotCount;
    private int entityId;
    private int windowId;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.windowType = packet.getStrings().read(0);
        StructureModifier<Integer> integers = packet.getIntegers();
        this.slotCount = integers.read(1);
        this.entityId = integers.read(2);
        this.windowId = integers.read(0);
    }

    public String getWindowType() {
        return this.windowType;
    }

    public int getSlotCount() {
        return this.slotCount;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public int getWindowId() {
        return this.windowId;
    }
}
