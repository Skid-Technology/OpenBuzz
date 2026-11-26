package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "A", buffer = -1.0, maxVl = 5)
public class AutoClickerA extends AutoClickerCheck {
    public AutoClickerA(PlayerData data) {
        super(data, 50, false);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double cps = this.getCps(samples);
        if (cps > (Double)this.settings.getAutoClickerAMax().getValue()) {
            this.fail(String.format("CPS %.1f", cps));
        } else {
            this.decreaseVl(0.25);
        }
    }
}
