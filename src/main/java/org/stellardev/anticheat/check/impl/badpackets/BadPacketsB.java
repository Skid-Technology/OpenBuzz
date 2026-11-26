package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "B", maxVl = 1)
public class BadPacketsB extends PacketCheck {
    public BadPacketsB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying && this.abs(((WrappedPacketInFlying)packet).getPitch()) > 90.0F) {
            if (this.movementTracker.isTeleporting(10)) {
                return;
            }

            this.fail();
        }
    }
}
