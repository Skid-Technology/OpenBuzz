package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "A", maxVl = 1)
public class BadPacketsA extends PacketCheck {
    private int streak;

    public BadPacketsA(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying) {
            if (!((WrappedPacketInFlying)packet).isHasPosition() && !this.movementTracker.isRecentlyInVehicle()) {
                if (++this.streak > 23) {
                    this.fail("S " + this.streak);
                    this.streak = 0;
                }
            } else {
                this.streak = 0;
            }
        }
    }
}
