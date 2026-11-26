package org.stellardev.anticheat.check.impl.autoclicker;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "E", buffer = -1.0, maxVl = 5)
public class AutoClickerE extends PacketCheck {
    private boolean startedDigging;

    public AutoClickerE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockDig) {
            PlayerDigAction action = ((WrappedPacketInBlockDig)packet).getAction();
            switch (action) {
                case START_DESTROY_BLOCK:
                    this.startedDigging = true;
                    break;
                case ABORT_DESTROY_BLOCK:
                    if (this.startedDigging) {
                        if (++this.buffer > 20.0) {
                            this.fail("" + this.buffer);
                        }
                    } else {
                        this.buffer = 0.0;
                        this.decreaseVl(0.01);
                    }
            }
        } else if (packet instanceof WrappedPacketInArmAnimation) {
            this.startedDigging = false;
        }
    }
}
