package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;

public class BlockDigTracker extends PacketTracker<WrappedPacketInBlockDig> {
    public BlockDigTracker() {
        super(Client.BLOCK_DIG);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInBlockDig packet, long timestamp) {
        data.getActionTracker().dispatchCallback(4, packet);
    }
}
