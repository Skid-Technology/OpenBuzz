package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "E", maxVl = 3)
public class BadPacketsE extends PacketCheck {
    private boolean usingItem;

    public BadPacketsE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockDig) {
            if (((WrappedPacketInBlockDig)packet).getAction() == PlayerDigAction.RELEASE_USE_ITEM) {
                if (!this.usingItem) {
                    this.fail();
                } else {
                    this.decreaseVl(0.05);
                }

                this.usingItem = false;
            }
        } else if (packet instanceof WrappedPacketInBlockPlace) {
            this.usingItem = true;
        }
    }

    @Override
    public boolean canRegister() {
        if (this.data == null) {
            return true;
        }

        int protocol = this.data.getProtocolVersion();
        return protocol <= 47;
    }
}
