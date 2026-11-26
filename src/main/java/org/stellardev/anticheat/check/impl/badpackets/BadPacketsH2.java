package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "H2", maxVl = 5)
public class BadPacketsH2 extends PacketCheck {
    public BadPacketsH2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (!blockPlace.isUseItem()) {
                return;
            }

            float facingX = blockPlace.getFacingX();
            float facingY = blockPlace.getFacingY();
            float facingZ = blockPlace.getFacingZ();
            if (facingX != 0.0F || facingY != 0.0F || facingZ != 0.0F) {
                this.fail(String.format("%f %f %f", facingX, facingY, facingZ));
            }
        }
    }
}
