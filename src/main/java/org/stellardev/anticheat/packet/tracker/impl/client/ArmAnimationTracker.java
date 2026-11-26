package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;

public class ArmAnimationTracker extends PacketTracker<WrappedPacketInArmAnimation> {
    public ArmAnimationTracker() {
        super(Client.ARM_ANIMATION);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInArmAnimation packet, long timestamp) {
        data.getActionTracker().dispatchCallback(1, packet);
    }
}
