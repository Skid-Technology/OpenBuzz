package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.TransactionOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "I3", maxVl = 1, punish = false)
public class BadPacketsI3 extends TransactionOrderCheck {
    public BadPacketsI3(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInWindowClick);
    }
}
