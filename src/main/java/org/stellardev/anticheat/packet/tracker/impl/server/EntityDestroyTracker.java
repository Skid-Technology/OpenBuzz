package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityDestroy;

public class EntityDestroyTracker extends PacketTracker<WrappedPacketOutEntityDestroy> {
    public EntityDestroyTracker() {
        super(Server.ENTITY_DESTROY);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutEntityDestroy packet, long timestamp) {
        data.getEntityTracker().dispatchCallback(5, packet);
    }
}
