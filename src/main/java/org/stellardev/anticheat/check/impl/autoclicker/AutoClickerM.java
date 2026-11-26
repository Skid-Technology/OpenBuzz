package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.DualAutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "M", buffer = -1.0, maxVl = 5)
public class AutoClickerM extends DualAutoClickerCheck {
    public AutoClickerM(PlayerData data) {
        super(data, 30);
    }

    @Override
    public void handleSamples(List<Integer> deltaSamples, List<Integer> rawSamples) {
        this.contributesToScore = true;
        int minDelta = deltaSamples.stream().mapToInt(delta -> delta).min().orElse(0);
        if (minDelta > 0) {
            double cps = this.getCps(rawSamples);
            if (cps >= 8.0) {
                int maxDelta = deltaSamples.stream().mapToInt(delta -> delta).max().orElse(0);
                this.fail(String.format("%d %d %.1f", minDelta, maxDelta, cps));
            }
        } else {
            this.decreaseVl(0.05);
        }
    }
}
