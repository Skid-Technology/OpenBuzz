package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

public class UseEntityTracker extends PacketTracker<WrappedPacketInUseEntity> {
    public UseEntityTracker() {
        super(Client.USE_ENTITY);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInUseEntity packet, long timestamp) {
        data.getActionTracker().dispatchCallback(0, packet);
    }
}
