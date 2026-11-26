package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "CPS Limit", punish = false)
public class AutoClickerCPSLimit extends PacketCheck {
    private final List<Integer> samples = new ArrayList<>(20);
    private Vector lastLook;
    private int ticksSinceLastClick;

    public AutoClickerCPSLimit(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInArmAnimation) {
            if (this.actionTracker.isDigging() || this.actionTracker.getLastDigTicks() <= 6) {
                return;
            }

            if (this.ticksSinceLastClick < 10) {
                this.samples.add(this.ticksSinceLastClick);
                if (this.samples.size() >= 20) {
                    double cps = this.getCps(this.samples);
                    if (cps > this.actionTracker.getHighestCps()) {
                        this.actionTracker.setHighestCps(cps);
                    }

                    this.actionTracker.setRecentCps(cps);
                    if (cps >= (Double)this.settings.getCpsLimitMax().getValue()) {
                        this.reduceDamage(
                            (Double)this.settings.getCpsLimitDamageMultiplier().getValue(), (Integer)this.settings.getCpsLimitDamageTicks().getValue()
                        );
                    }

                    this.samples.remove(0);
                }
            }

            this.ticksSinceLastClick = 0;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceLastClick++;
        }
    }
}
