package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityTeleport;

public class EntityTeleportTracker extends PacketTracker<WrappedPacketOutEntityTeleport> {
    public EntityTeleportTracker() {
        super(Server.ENTITY_TELEPORT);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutEntityTeleport packet, long timestamp) {
        data.getEntityTracker().dispatchCallback(3, packet);
    }
}
