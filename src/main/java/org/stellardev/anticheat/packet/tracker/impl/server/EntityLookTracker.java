package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityLook;

public class EntityLookTracker extends PacketTracker<WrappedPacketOutEntityLook> {
    public EntityLookTracker() {
        super(Server.ENTITY_LOOK);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutEntityLook packet, long timestamp) {
        data.getEntityTracker().dispatchCallback(0, packet);
    }
}
