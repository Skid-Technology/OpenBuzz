package org.stellardev.anticheat.packet.tracker.impl.server;

import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.tracker.PacketTracker;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAttachEntity;

public class AttachEntityTracker extends PacketTracker<WrappedPacketOutAttachEntity> {
    public AttachEntityTracker() {
        super(Server.ATTACH_ENTITY);
        this.setServerBound(true);
    }

    @Override
    public void handle(PlayerData data, WrappedPacketOutAttachEntity packet, long timestamp) {
        data.getAttributeTracker().dispatchCallback(2, packet);
    }
}
