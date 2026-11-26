package org.stellardev.anticheat.check.impl.killaura;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.MissingPacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.KILL_AURA, subType = "A", maxVl = 2)
public class KillAuraA extends MissingPacketCheck {
    public KillAuraA(PlayerData data) {
        super(
            data,
            packet -> packet instanceof WrappedPacketInUseEntity && ((WrappedPacketInUseEntity)packet).getAction() == EntityUseActionType.ATTACK,
            packet -> packet instanceof WrappedPacketInArmAnimation
        );
    }
}
