package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;

public class EntityActionTracker extends PacketTracker<WrappedPacketInEntityAction> {
    public EntityActionTracker() {
        super(Client.ENTITY_ACTION);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInEntityAction packet, long timestamp) {
        data.getActionTracker().dispatchCallback(3, packet);
    }
}
