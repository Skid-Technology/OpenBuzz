package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutLogin;

public class LoginTracker extends PacketTracker<WrappedPacketOutLogin> {
    public LoginTracker() {
        super(Server.LOGIN);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutLogin packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(7, packet);
    }
}
