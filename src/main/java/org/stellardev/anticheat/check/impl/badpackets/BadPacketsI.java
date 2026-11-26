package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.TransactionOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "I", maxVl = 1, punish = false)
public class BadPacketsI extends TransactionOrderCheck {
    public BadPacketsI(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInBlockPlace);
    }
}
