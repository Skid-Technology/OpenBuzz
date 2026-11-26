package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "A2", buffer = -1.0, maxVl = 5)
public class AutoClickerA2 extends AutoClickerCheck {
    public AutoClickerA2(PlayerData data) {
        super(data, 50, false);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double cps = this.getCps(samples);
        long zeroDelays = samples.stream().filter(delay -> delay == 0).count();
        if (cps > this.settings.getAutoClickerA2Max().getValue() && zeroDelays == 0L) {
            this.fail(String.format("CPS %.1f %d", cps, zeroDelays));
        } else {
            this.decreaseVl(0.2);
        }
    }
}
