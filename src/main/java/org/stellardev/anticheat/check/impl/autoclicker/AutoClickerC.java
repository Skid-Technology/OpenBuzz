package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "C", buffer = -2.0, maxVl = 15)
public class AutoClickerC extends AutoClickerCheck {
    public AutoClickerC(PlayerData data) {
        super(data, 100);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double entropy = this.getEntropy(samples);
        if (entropy < 0.85) {
            this.fail(String.format("%.3f", entropy), entropy < 0.725 ? 1.0 : 0.5);
        } else {
            this.decreaseVl(0.3);
        }
    }
}
