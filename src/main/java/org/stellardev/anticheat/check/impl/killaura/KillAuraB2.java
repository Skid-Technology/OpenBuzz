package org.stellardev.anticheat.check.impl.killaura;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.TransactionOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.KILL_AURA, subType = "B2", maxVl = 1)
public class KillAuraB2 extends TransactionOrderCheck {
    public KillAuraB2(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInUseEntity && ((WrappedPacketInUseEntity)packet).getAction() == EntityUseActionType.ATTACK);
    }
}
