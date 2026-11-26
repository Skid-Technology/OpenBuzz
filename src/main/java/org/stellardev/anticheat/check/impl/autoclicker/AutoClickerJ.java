package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.DualAutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "J", buffer = -1.0, maxVl = 10)
public class AutoClickerJ extends DualAutoClickerCheck {
    public AutoClickerJ(PlayerData data) {
        super(data, 500, true, false);
    }

    @Override
    public void handleSamples(List<Integer> deltaSamples, List<Integer> rawSamples) {
        this.contributesToScore = true;
        double skewness = this.getSkewness(deltaSamples);
        if (skewness < 0.005) {
            this.fail(String.format("%.3f", skewness));
        } else {
            this.decreaseVl(1.25);
        }
    }
}
