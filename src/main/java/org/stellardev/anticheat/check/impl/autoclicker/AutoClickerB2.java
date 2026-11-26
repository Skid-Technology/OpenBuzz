package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.DualAutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "B2", buffer = -2.0, maxVl = 10)
public class AutoClickerB2 extends DualAutoClickerCheck {
    public AutoClickerB2(PlayerData data) {
        super(data, 100);
    }

    @Override
    public void handleSamples(List<Integer> deltaSamples, List<Integer> rawSamples) {
        this.contributesToScore = true;
        double stdDev = this.getStandardDeviation(deltaSamples);
        if (stdDev < 0.4) {
            this.fail(String.format("%.3f", stdDev));
        } else {
            this.decreaseVl(0.25);
        }
    }
}
