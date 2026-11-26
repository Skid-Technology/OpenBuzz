package org.stellardev.anticheat.check.impl.fastbreak;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.FAST_BREAK, subType = "A", maxVl = 25, buffer = -1.0, state = CheckState.EXPERIMENTAL)
public class FastBreakA extends PacketCheck {
    private int ticksSinceStopDig;

    public FastBreakA(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockDig) {
            WrappedPacketInBlockDig dig = (WrappedPacketInBlockDig)packet;
            switch (dig.getAction()) {
                case START_DESTROY_BLOCK:
                    if (this.ticksSinceStopDig <= 1) {
                        if (++this.buffer >= 3.0) {
                            this.fail();
                        }
                    } else {
                        this.buffer = 0.0;
                        this.decreaseVl(0.025);
                    }
                    break;
                case STOP_DESTROY_BLOCK:
                    this.ticksSinceStopDig = 0;
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceStopDig++;
        }
    }
}
