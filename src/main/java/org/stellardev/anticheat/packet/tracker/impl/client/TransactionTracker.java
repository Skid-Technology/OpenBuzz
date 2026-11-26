package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInTransaction;

public class TransactionTracker extends PacketTracker<WrappedPacketInTransaction> {
    public TransactionTracker() {
        super(Client.TRANSACTION);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInTransaction packet, long timestamp) {
        data.getConnectionTracker().dispatchCallback(0, packet);
        data.getAttributeTracker().dispatchCallback(0, packet);
    }
}
