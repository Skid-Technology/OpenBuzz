package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutGameStateChange;

public class GameStateChangeTracker extends PacketTracker<WrappedPacketOutGameStateChange> {
    public GameStateChangeTracker() {
        super(Server.GAME_STATE_CHANGE);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutGameStateChange packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(6, packet);
    }
}
