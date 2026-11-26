package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.DualAutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "O2", buffer = -1.0, maxVl = 8)
public class AutoClickerO2 extends DualAutoClickerCheck {
    public AutoClickerO2(PlayerData data) {
        super(data, 800);
    }

    @Override
    public void handleSamples(List<Integer> deltaSamples, List<Integer> rawSamples) {
        this.contributesToScore = true;
        int outliers = (int)rawSamples.stream().filter(delay -> delay > 3).count();
        int maxDelay = rawSamples.stream().mapToInt(delay -> delay).max().orElse(0);
        if (maxDelay <= 8) {
            this.fail(String.format("max: %d outliers: %d", maxDelay, outliers), maxDelay <= 4 ? 2.0 : 1.0);
        } else {
            this.decreaseVl(0.125);
        }
    }
}
