package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutNamedEntitySpawn;

public class NamedEntitySpawnTracker extends PacketTracker<WrappedPacketOutNamedEntitySpawn> {
    public NamedEntitySpawnTracker() {
        super(Server.NAMED_ENTITY_SPAWN);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutNamedEntitySpawn packet, long timestamp) {
        data.getEntityTracker().dispatchCallback(4, packet);
    }
}
