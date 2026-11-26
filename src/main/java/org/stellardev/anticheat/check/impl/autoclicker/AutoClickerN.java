package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "N", maxVl = 25, buffer = -1.0, state = CheckState.EXPERIMENTAL)
public class AutoClickerN extends PacketCheck {
    private final List<Integer> samples = new ArrayList<>(50);
    private int ticksSinceLastPlace;

    public AutoClickerN(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            this.samples.add(this.ticksSinceLastPlace);
            if (this.samples.size() == 50) {
                double stdDev = this.getStandardDeviation(this.samples);
                double average = this.getAverage(this.samples);
                if (average <= 1.25 && stdDev <= 0.05) {
                    this.fail(String.format("A: %.2f STD: %.2f", average, stdDev), stdDev == 0.0 ? 2.0 : 1.0);
                } else {
                    this.decreaseVl(0.2);
                }

                this.samples.clear();
            }

            this.ticksSinceLastPlace = 0;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceLastPlace++;
        }
    }
}
