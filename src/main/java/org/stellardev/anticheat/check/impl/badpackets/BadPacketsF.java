package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PostPacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "F", maxVl = 20)
public class BadPacketsF extends PostPacketCheck {
    public BadPacketsF(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInBlockPlace);
    }
}
