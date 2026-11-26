package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "B", buffer = -2.0, maxVl = 15)
public class AutoClickerB extends AutoClickerCheck {
    public AutoClickerB(PlayerData data) {
        super(data, 100);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double stdDev = this.getStandardDeviation(samples);
        if (stdDev < 0.475) {
            this.fail(String.format("%.3f", stdDev));
        } else {
            this.decreaseVl(0.5);
        }
    }
}
