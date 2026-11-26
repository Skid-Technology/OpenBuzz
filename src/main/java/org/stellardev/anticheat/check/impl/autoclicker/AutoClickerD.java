package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "D", buffer = -2.0, maxVl = 5)
public class AutoClickerD extends AutoClickerCheck {
    public AutoClickerD(PlayerData data) {
        super(data, 1000, true, true);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        int outliers = (int)samples.stream().filter(delay -> delay > 3).count();
        if (outliers < 8) {
            this.fail(String.format("%d", outliers));
        } else {
            this.decreaseVl(0.8);
        }
    }
}
