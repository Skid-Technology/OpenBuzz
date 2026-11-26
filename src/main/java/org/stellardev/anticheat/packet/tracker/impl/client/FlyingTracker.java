package org.stellardev.anticheat.packet.tracker.impl.client;

import com.comphenix.protocol.PacketType.Play.Client;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

public class FlyingTracker extends PacketTracker<WrappedPacketInFlying> {
    public FlyingTracker() {
        super(Client.FLYING, Client.POSITION, Client.POSITION_LOOK, Client.LOOK);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketInFlying packet, long timestamp) {
        if (packet.getX() == Double.POSITIVE_INFINITY || packet.getY() == Double.POSITIVE_INFINITY || packet.getZ() == Double.POSITIVE_INFINITY) {
            data.kick("Illegal position");
        } else if (packet.getX() != Double.NEGATIVE_INFINITY && packet.getY() != Double.NEGATIVE_INFINITY && packet.getZ() != Double.NEGATIVE_INFINITY) {
            double maxCoord = 2.9999999E7;
            double absX = Math.abs(packet.getX());
            double absY = Math.abs(packet.getY());
            double absZ = Math.abs(packet.getZ());
            if (!(absX > maxCoord) && !(absY > maxCoord) && !(absZ > maxCoord)) {
                data.getMovementTracker().dispatchCallback(0, packet);
                data.getActionTracker().dispatchCallback(2, packet);
            } else {
                data.kick("Illegal position");
            }
        } else {
            data.kick("Illegal position");
        }
    }
}
