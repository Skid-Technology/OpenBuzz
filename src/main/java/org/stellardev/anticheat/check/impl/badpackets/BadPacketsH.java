package org.stellardev.anticheat.check.impl.badpackets;

import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "H", maxVl = 5)
public class BadPacketsH extends PacketCheck {
    public BadPacketsH(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (!blockPlace.isUseItem()) {
                return;
            }

            Vector position = blockPlace.getPosition();
            if (position.getX() != -1.0 && position.getY() != -1.0 && position.getZ() != -1.0) {
                this.fail(String.format("%f %f %f", position.getX(), position.getY(), position.getZ()));
            }
        }
    }
}
