package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAbilities;

public class AbilitiesTracker extends PacketTracker<WrappedPacketOutAbilities> {
    public AbilitiesTracker() {
        super(Server.ABILITIES);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutAbilities packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(1, packet);
    }
}
