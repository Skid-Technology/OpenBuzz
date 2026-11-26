package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "H", buffer = -2.0, maxVl = 8)
public class AutoClickerH extends AutoClickerCheck {
    public AutoClickerH(PlayerData data) {
        super(data, 500, true);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double kurtosis = this.getKurtosis(samples);
        double skewness = this.getSkewness(samples);
        if (kurtosis < 0.0 && skewness < 0.7) {
            this.fail(String.format("%.3f %.3f", kurtosis, skewness));
        } else {
            this.decreaseVl(0.55);
        }
    }
}
