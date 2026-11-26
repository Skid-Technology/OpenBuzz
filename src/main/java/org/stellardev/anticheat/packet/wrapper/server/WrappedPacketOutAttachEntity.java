package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutAttachEntity extends PacketWrapper {
    private int leash;
    private int entityId;
    private int vehicleId;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Integer> integers = packet.getIntegers();
        this.leash = integers.read(0);
        this.entityId = integers.read(1);
        this.vehicleId = integers.read(2);
    }

    public int getLeash() {
        return this.leash;
    }

    public int getEntityId() {
        return this.entityId;
    }

    public int getVehicleId() {
        return this.vehicleId;
    }
}
