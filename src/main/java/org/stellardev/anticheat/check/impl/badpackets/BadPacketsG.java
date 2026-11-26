package org.stellardev.anticheat.check.impl.badpackets;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "G", maxVl = 3)
public class BadPacketsG extends PacketCheck {
    private boolean startedDigging;

    public BadPacketsG(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockDig) {
            switch (((WrappedPacketInBlockDig)packet).getAction()) {
                case START_DESTROY_BLOCK:
                    this.startedDigging = true;
                    break;
                case STOP_DESTROY_BLOCK:
                    if (this.startedDigging) {
                        this.fail();
                    }
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.startedDigging = false;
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
