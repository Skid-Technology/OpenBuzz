package org.stellardev.anticheat.check.impl.wtap;

import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.EntityActionType;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.W_TAP, subType = "B", maxVl = 10)
public class WTapB extends PacketCheck {
    private final List<Integer> samples = new ArrayList<>();
    private int ticksSinceAttack;
    private boolean placedBlock;

    public WTapB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInEntityAction) {
            EntityActionType action = ((WrappedPacketInEntityAction)packet).getAction();
            if (action == EntityActionType.STOP_SPRINTING && this.actionTracker.getLastAttackTicks() < 20 && this.ticksSinceAttack < 10 && !this.placedBlock) {
                this.samples.add(this.ticksSinceAttack);
                if (this.samples.size() == 40) {
                    double stdDev = this.getStandardDeviation(this.samples);
                    if (stdDev < 0.325) {
                        if ((this.buffer += 1.2) >= 2.4) {
                            this.fail(String.format("%.3f", stdDev));
                        }
                    } else {
                        this.decreaseBuffer(2.0);
                    }
                }
            }
        } else if (packet instanceof WrappedPacketInUseEntity && ((WrappedPacketInUseEntity)packet).getAction() == EntityUseActionType.ATTACK) {
            this.ticksSinceAttack = 0;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceAttack++;
            this.placedBlock = false;
        } else if (packet instanceof WrappedPacketInBlockPlace) {
            this.placedBlock = true;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
