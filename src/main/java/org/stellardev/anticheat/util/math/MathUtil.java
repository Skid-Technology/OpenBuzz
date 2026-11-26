package org.stellardev.anticheat.util.math;

import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.commons.math3.stat.descriptive.moment.Kurtosis;
import org.apache.commons.math3.stat.descriptive.moment.Skewness;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.PastLocation;

public interface MathUtil extends BaseMathUtil {
    double TICKS_PER_SECOND = 20.0;
    double GROUND_STEP = 0.015625;
    double JUMP_MOTION = 0.42F;
    double GRAVITY = 0.08;
    double WATER_ACCEL = 0.02;
    double AIR_DRAG = 0.98F;
    double WATER_DRAG = 0.8F;
    double LAVA_DRAG = 0.5;
    double LIQUID_JUMP = 0.04F;
    double MIN_JUMP_DELTA = 0.014;
    float GCD_CONSTANT = 0.0094F;

    default double hypot(double... values) {
        AtomicDouble sum = new AtomicDouble(0.0);
        Arrays.stream(values).forEach(value -> sum.getAndAdd(Math.pow(value, 2.0)));
        return Math.sqrt(sum.get());
    }

    default double getAverage(Collection<? extends Number> values) {
        return values.stream().mapToDouble(Number::doubleValue).average().orElse(0.0);
    }

    default double getCps(Collection<? extends Number> values) {
        return 20.0 / this.getAverage(values);
    }

    default double getStandardDeviation(Collection<? extends Number> values) {
        double mean = this.getAverage(values);
        AtomicDouble variance = new AtomicDouble(0.0);
        values.forEach(value -> variance.getAndAdd(Math.pow(value.doubleValue() - mean, 2.0)));
        return Math.sqrt(variance.get() / values.size());
    }

    default double getKurtosis(Collection<? extends Number> values) {
        double count = values.size();
        return count < 3.0 ? Double.NaN : new Kurtosis().evaluate(values.stream().mapToDouble(Number::doubleValue).toArray());
    }

    default double getSkewness(Collection<? extends Number> values) {
        double count = values.size();
        return count < 3.0 ? Double.NaN : Math.abs(new Skewness().evaluate(values.stream().mapToDouble(Number::doubleValue).toArray()));
    }

    default double getZScore(Collection<? extends Number> values, double target) {
        double count = values.size();
        if (count < 3.0) {
            return Double.NaN;
        }

        double mean = this.getAverage(values);
        double stdDev = this.getStandardDeviation(values);
        return (target - mean) / stdDev;
    }

    default double getEntropy(Collection<? extends Number> values) {
        double count = values.size();
        if (count < 2.0) {
            return Double.NaN;
        }

        Map<Integer, Integer> frequencies = Maps.newHashMap();
        values.stream().mapToInt(Number::intValue).forEach(val -> frequencies.put(val, frequencies.computeIfAbsent(val, k -> 0) + 1));
        double sum = frequencies.values().stream().mapToDouble(freq -> freq / count).map(p -> p * this.log2(p)).sum();
        return -sum;
    }

    default double getGcd(double a, double b) {
        if (a < b) {
            return this.getGcd(b, a);
        } else {
            return this.abs(b) < 0.001 ? a : this.getGcd(b, a - Math.floor(a / b) * b);
        }
    }

    default float getAngleDistance(float alpha, float beta) {
        float diff = Math.abs(alpha % 360.0F - beta % 360.0F);
        return Math.abs(Math.min(360.0F - diff, diff));
    }

    default float getYawDifference(CustomLocation from, CustomLocation to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        return this.getAngleDistance(from.getYaw(), yaw);
    }

    default float getYawDifference(CustomLocation from, PastLocation to) {
        double dx = to.getX() - from.getX();
        double dz = to.getZ() - from.getZ();
        float yaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) - 90.0F;
        return this.getAngleDistance(from.getYaw(), yaw);
    }

    default float getCorrelationSquared(List<Float> xValues, List<Float> yValues, int size) {
        float sumX = 0.0F;
        float sumY = 0.0F;
        float sumXY = 0.0F;
        float sumX2 = 0.0F;
        float sumY2 = 0.0F;

        for (int i = 0; i < size; i++) {
            float x = xValues.get(i);
            float y = yValues.get(i);
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumX2 += x * x;
            sumY2 += y * y;
        }

        float r = (size * sumXY - sumX * sumY) / (float)Math.sqrt((size * sumX2 - sumX * sumX) * (size * sumY2 - sumY * sumY));
        return r * r;
    }

    default double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }
}
