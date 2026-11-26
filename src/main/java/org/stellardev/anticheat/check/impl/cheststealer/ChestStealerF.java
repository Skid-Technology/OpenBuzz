package org.stellardev.anticheat.check.impl.cheststealer;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.ChestStealerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "F", buffer = -1.0, state = CheckState.EXPERIMENTAL)
public class ChestStealerF extends ChestStealerCheck {
    public ChestStealerF(PlayerData data) {
        super(data, 40);
    }

    @Override
    public void handleSamples(List<Integer> delaySamples, Integer missClicks) {
        double cps = this.getCps(delaySamples);
        int maxDelay = delaySamples.stream().mapToInt(delay -> delay).max().orElse(0);
        int nearMaxCount = (int)delaySamples.stream().filter(delay -> delay >= maxDelay - 1).count();
        boolean suspicious = cps >= 2.0 && maxDelay >= 4 && maxDelay <= 20 && nearMaxCount >= this.getSampleSize() * 0.1;
        if (suspicious) {
            double stdDev = this.getStandardDeviation(delaySamples);
            double vlIncrement = 1.0;
            if (cps >= 3.75 && stdDev <= 2.0) {
                vlIncrement += 0.5;
            }

            if (missClicks == 0) {
                vlIncrement++;
            }

            this.fail(String.format("C: %.2f D: %.2f M: %d MA: %d MAA %d", cps, stdDev, missClicks, maxDelay, nearMaxCount), vlIncrement);
        } else {
            this.decreaseVl(0.125);
        }
    }
}
