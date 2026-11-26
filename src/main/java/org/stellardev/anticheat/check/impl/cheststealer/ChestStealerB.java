package org.stellardev.anticheat.check.impl.cheststealer;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.ChestStealerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "B", buffer = -1.0)
public class ChestStealerB extends ChestStealerCheck {
    public ChestStealerB(PlayerData data) {
        super(data, 10);
    }

    @Override
    public void handleSamples(List<Integer> delaySamples, Integer missClicks) {
        double cps = this.getCps(delaySamples);
        double stdDev = this.getStandardDeviation(delaySamples);
        double maxStdDev = cps >= 7.5 ? 0.575 : 0.45;
        if (stdDev <= maxStdDev) {
            double vlIncrement = stdDev <= maxStdDev / 2.0 ? 1.5 : 0.75;
            this.fail(String.format("C: %.2f D: %.2f M: %d", cps, stdDev, missClicks), vlIncrement);
        } else {
            this.decreaseVl(0.175);
        }
    }
}
