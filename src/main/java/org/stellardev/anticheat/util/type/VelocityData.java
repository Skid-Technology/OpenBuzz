package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.util.math.MathUtil;

public class VelocityData implements MathUtil {
    private final double x;
    private final double y;
    private final double z;
    private final double horizontal;
    private int ticks;
    private boolean pending;
    private boolean confirmed;

    public VelocityData(double x, double y, double z, boolean pending) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.horizontal = this.hypot(x, z);
        this.ticks = 0;
        this.pending = pending;
        this.confirmed = true;
    }

    public VelocityData(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.horizontal = this.hypot(x, z);
        this.ticks = 0;
        this.pending = true;
        this.confirmed = false;
    }

    public boolean matchesVertical(double deltaY) {
        return Math.abs(this.y - deltaY) <= 0.03;
    }

    public boolean matchesVertical(double deltaY, double tolerance) {
        return Math.abs(this.y - deltaY) <= tolerance;
    }

    public void incrementTicks() {
        this.ticks++;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public double getHorizontal() {
        return this.horizontal;
    }

    public int getTicks() {
        return this.ticks;
    }

    public boolean isPending() {
        return this.pending;
    }

    public boolean isConfirmed() {
        return this.confirmed;
    }

    public void setPending(boolean pending) {
        this.pending = pending;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }
}
