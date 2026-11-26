package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInHeldItemSlot;

public class HeldItemSlotTracker extends PacketTracker<WrappedPacketInHeldItemSlot> {
    public HeldItemSlotTracker() {
        super(Client.HELD_ITEM_SLOT);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInHeldItemSlot packet, long timestamp) {
        data.getActionTracker().dispatchCallback(6, packet);
    }
}
