package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "D3", maxVl = 1)
public class BadPacketsD3 extends PacketOrderCheck {
    public BadPacketsD3(PlayerData data) {
        super(
            data,
            packet -> packet instanceof WrappedPacketInUseEntity && ((WrappedPacketInUseEntity)packet).getAction() == EntityUseActionType.ATTACK,
            packet -> packet instanceof WrappedPacketInBlockDig && ((WrappedPacketInBlockDig)packet).getAction() == PlayerDigAction.RELEASE_USE_ITEM
        );
    }
}
