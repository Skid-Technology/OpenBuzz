package org.stellardev.anticheat.check.impl.cheststealer;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.ChestStealerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "C", buffer = -1.0)
public class ChestStealerC extends ChestStealerCheck {
    public ChestStealerC(PlayerData data) {
        super(data, 8);
    }

    @Override
    public void handleSamples(List<Integer> delaySamples, Integer missClicks) {
        double cps = this.getCps(delaySamples);
        double stdDev = this.getStandardDeviation(delaySamples);
        if (cps >= 9.0 && missClicks == 0) {
            this.fail(String.format("C: %.2f D: %.2f M: %d", cps, stdDev, missClicks));
        } else {
            this.decreaseVl(0.125);
        }
    }
}
