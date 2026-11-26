package org.stellardev.anticheat.check.impl.timer;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutPosition;

@CheckInfo(type = CheckType.TIMER, subType = "A", buffer = -2.0, maxVl = 10)
public class TimerA extends PacketCheck {
    private long lastFlyingTime = System.currentTimeMillis() - 250L;
    private double balance = -100.0;
    private boolean hitBalanceCap = false;

    public TimerA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying) {
            boolean ready = this.connectionTracker.getPing() != 0L && this.movementTracker.getTotalMoveTicks() >= 75
                || this.data.getTicksExisted() >= 150
                || this.movementTracker.getTotalMoveTicks() >= 500;
            long delay = timestamp - this.lastFlyingTime;
            this.balance = Math.max(-(Integer)this.settings.getTimerCap().getValue(), this.balance + 50.0 - delay);
            if (this.balance >= ((Integer)this.settings.getTimerLimit().getValue()).intValue()) {
                if (ready) {
                    if (!this.hitBalanceCap) {
                        this.fail(String.format("D %d T %d", delay, this.movementTracker.getTotalMoveTicks()));
                    } else {
                        this.kick(
                            this, String.format("Timed out (1) (P:%d, E:%d)", this.connectionTracker.getPing(), this.movementTracker.getTotalMoveTicks()), true
                        );
                    }
                }

                this.balance = 0.0;
            } else {
                if (this.balance <= -(Integer)this.settings.getTimerCap().getValue()) {
                    this.hitBalanceCap = true;
                }

                this.decreaseVl(0.01);
            }

            this.lastFlyingTime = timestamp;
        }

        if (packet instanceof WrappedPacketOutPosition) {
            this.balance -= 50.0;
        }
    }
}
