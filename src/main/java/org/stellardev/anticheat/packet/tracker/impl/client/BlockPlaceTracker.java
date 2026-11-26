package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

public class BlockPlaceTracker extends PacketTracker<WrappedPacketInBlockPlace> {
    public BlockPlaceTracker() {
        super(Client.BLOCK_PLACE);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInBlockPlace packet, long timestamp) {
        data.getActionTracker().dispatchCallback(5, packet);
    }
}
