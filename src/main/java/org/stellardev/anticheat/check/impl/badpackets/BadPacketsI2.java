package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.TransactionOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "I2", maxVl = 1, punish = false)
public class BadPacketsI2 extends TransactionOrderCheck {
    public BadPacketsI2(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInBlockDig);
    }
}
