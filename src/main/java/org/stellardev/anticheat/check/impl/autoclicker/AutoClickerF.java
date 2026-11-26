package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "F", maxVl = 10)
public class AutoClickerF extends AutoClickerCheck {
    private Double lastStdDev;

    public AutoClickerF(PlayerData data) {
        super(data, 100);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double stdDev = this.getStandardDeviation(samples);
        if (this.lastStdDev != null) {
            double deltaStdDev = this.abs(this.lastStdDev - stdDev);
            if (stdDev < 0.75 && deltaStdDev < 0.05) {
                if (++this.buffer > 4.0) {
                    this.fail(String.format("%.3f %.3f", stdDev, deltaStdDev));
                }
            } else {
                this.decreaseVl(0.5);
                this.decreaseBuffer(2.5);
            }
        }

        this.lastStdDev = stdDev;
    }
}
