package org.stellardev.anticheat.util.math;

public interface BaseMathUtil {
    double LN_2 = Math.log(2.0);

    default double log2(double value) {
        return Math.log(value) / LN_2;
    }

    default double abs(double value) {
        return Math.abs(value);
    }

    default float abs(float value) {
        return Math.abs(value);
    }
}
