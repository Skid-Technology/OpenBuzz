package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutPosition;

public class PositionTracker extends PacketTracker<WrappedPacketOutPosition> {
    public PositionTracker() {
        super(Server.POSITION);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutPosition packet, long timestamp) {
        data.getMovementTracker().dispatchCallback(1, packet);
    }
}
