package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityEffect;

public class EntityEffectTracker extends PacketTracker<WrappedPacketOutEntityEffect> {
    public EntityEffectTracker() {
        super(Server.ENTITY_EFFECT);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutEntityEffect packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(3, packet);
    }
}
