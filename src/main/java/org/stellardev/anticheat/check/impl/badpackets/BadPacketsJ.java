package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketOrderCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.ClientCommandAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInClientCommand;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "J", maxVl = 3)
public class BadPacketsJ extends PacketOrderCheck {
    public BadPacketsJ(PlayerData data) {
        super(
            data,
            packet -> packet instanceof WrappedPacketInClientCommand
                && ((WrappedPacketInClientCommand)packet).getAction() == ClientCommandAction.OPEN_INVENTORY_ACHIEVEMENT,
            packet -> packet instanceof WrappedPacketInWindowClick
        );
    }
}
