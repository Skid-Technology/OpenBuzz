package org.stellardev.anticheat.util.math;

public final class MathHelper {
    public static int floor(double value) {
        int floored = (int)value;
        return floored == value ? floored : floored - (int)(Double.doubleToRawLongBits(value) >>> 63);
    }

    private MathHelper() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
}
