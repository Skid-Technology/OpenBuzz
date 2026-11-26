package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "K", buffer = -1.0, maxVl = 8)
public class AutoClickerK extends AutoClickerCheck {
    public AutoClickerK(PlayerData data) {
        super(data, 500);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double stdDev = this.getStandardDeviation(samples);
        double skewness = this.getSkewness(samples);
        double kurtosis = this.getKurtosis(samples);
        if (stdDev < 0.55 && skewness < 0.55 && kurtosis < 2.0) {
            this.fail(String.format("%.3f %.3f %.3f", stdDev, skewness, kurtosis));
        } else {
            this.decreaseVl(1.5);
        }
    }
}
