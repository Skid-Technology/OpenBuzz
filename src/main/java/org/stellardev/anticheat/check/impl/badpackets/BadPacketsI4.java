package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.TransactionOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "I4", maxVl = 1)
public class BadPacketsI4 extends TransactionOrderCheck {
    public BadPacketsI4(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInEntityAction);
    }
}
