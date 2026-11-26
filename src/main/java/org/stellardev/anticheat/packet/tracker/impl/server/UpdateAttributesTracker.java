package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutUpdateAttributes;

public class UpdateAttributesTracker extends PacketTracker<WrappedPacketOutUpdateAttributes> {
    public UpdateAttributesTracker() {
        super(Server.UPDATE_ATTRIBUTES);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutUpdateAttributes packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(5, packet);
    }
}
