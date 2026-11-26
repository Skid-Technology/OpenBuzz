package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutSpawnEntity;

public class SpawnEntityTracker extends PacketTracker<WrappedPacketOutSpawnEntity> {
    public SpawnEntityTracker() {
        super(Server.SPAWN_ENTITY);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutSpawnEntity packet, long timestamp) {
        data.getEntityTracker().dispatchCallback(6, packet);
    }
}
