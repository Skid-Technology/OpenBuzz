package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "I", buffer = -3.0, maxVl = 15)
public class AutoClickerI extends AutoClickerCheck {
    public AutoClickerI(PlayerData data) {
        super(data, 500, true);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double skewness = this.getSkewness(samples);
        if (skewness < 0.7) {
            this.fail(String.format("%.3f", skewness));
        } else {
            this.decreaseVl(1.0);
        }
    }
}
