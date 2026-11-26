package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRemoveEntityEffect;

public class RemoveEntityEffectTracker extends PacketTracker<WrappedPacketOutRemoveEntityEffect> {
    public RemoveEntityEffectTracker() {
        super(Server.REMOVE_ENTITY_EFFECT);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutRemoveEntityEffect packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(4, packet);
    }
}
