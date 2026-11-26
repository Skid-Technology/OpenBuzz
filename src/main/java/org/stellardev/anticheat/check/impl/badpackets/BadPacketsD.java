package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInHeldItemSlot;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "D", maxVl = 1)
public class BadPacketsD extends PacketOrderCheck {
    public BadPacketsD(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInHeldItemSlot, packet -> packet instanceof WrappedPacketInBlockPlace);
    }
}
