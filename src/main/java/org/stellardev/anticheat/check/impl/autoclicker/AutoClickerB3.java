package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.data.PlayerData;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "B3", buffer = -1.0, maxVl = 10)
public class AutoClickerB3 extends AutoClickerCheck {
    private final Deque<Integer> midpointSamples = new LinkedList<>();

    public AutoClickerB3(PlayerData data) {
        super(data, 80);
    }

    @Override
    public void handleSamples(List<Integer> samples) {
        this.contributesToScore = true;
        double stdDev = this.getStandardDeviation(samples);
        int min = samples.stream().mapToInt(delay -> delay).min().orElse(0);
        int max = samples.stream().mapToInt(delay -> delay).max().orElse(0);
        int midpoint = (max + min) / 2;
        this.midpointSamples.add(midpoint);
        if (this.midpointSamples.size() == 4) {
            double midpointStdDev = this.getStandardDeviation(this.midpointSamples);
            if (stdDev <= 0.485 && midpointStdDev <= 0.45) {
                this.fail(String.format("%.3f %.3f", stdDev, midpointStdDev));
            } else {
                this.decreaseVl(0.25);
            }

            this.midpointSamples.removeFirst();
        }
    }
}
