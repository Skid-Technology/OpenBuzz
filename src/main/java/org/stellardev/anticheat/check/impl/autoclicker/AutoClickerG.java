package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "G", buffer = -2.0, maxVl = 6)
public class AutoClickerG extends AutoClickerCheck {
    public AutoClickerG(PlayerData data) {
        super(data, 500, true, true);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double kurtosis = this.getKurtosis(samples);
        if (kurtosis < 0.0) {
            this.fail(String.format("%.3f", kurtosis));
        } else {
            this.decreaseVl(0.65);
        }
    }
}
