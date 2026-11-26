package org.stellardev.anticheat.check.impl.wtap;

import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.EntityActionType;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.W_TAP, subType = "A", maxVl = 8)
public class WTapA extends PacketCheck {
    private final List<Integer> samples = new ArrayList<>();
    private int ticksSinceStopSprint;
    private boolean releasedUseItem;

    public WTapA(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInEntityAction) {
            EntityActionType action = ((WrappedPacketInEntityAction)packet).getAction();
            if (action == EntityActionType.START_SPRINTING) {
                if (this.actionTracker.getLastAttackTicks() < 20 && this.ticksSinceStopSprint < 10 && !this.releasedUseItem) {
                    this.samples.add(this.ticksSinceStopSprint);
                    if (this.samples.size() == 50) {
                        double stdDev = this.getStandardDeviation(this.samples);
                        if (stdDev == 0.0) {
                            if ((this.buffer += 1.2) >= 2.4) {
                                this.fail();
                            }
                        } else {
                            this.decreaseBuffer(1.75);
                        }
                    }
                }
            } else if (action == EntityActionType.STOP_SPRINTING) {
                this.ticksSinceStopSprint = 0;
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceStopSprint++;
            this.releasedUseItem = false;
        } else if (packet instanceof WrappedPacketInBlockDig && ((WrappedPacketInBlockDig)packet).getAction() == PlayerDigAction.RELEASE_USE_ITEM) {
            this.releasedUseItem = true;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
