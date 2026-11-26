package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.util.math.MathUtil;

public class ExplosionVelocity implements MathUtil {
    private double vertical = 0.0;
    private int ticks = 0;
    private boolean active;

    public ExplosionVelocity(double vertical, boolean active) {
        this.active = active;
    }

    public void addVertical(double vertical) {
        this.vertical += vertical;
        this.active = true;
        this.ticks = 0;
    }

    public void clear() {
        this.active = false;
    }

    public void tick() {
        if (++this.ticks > 1) {
            this.vertical = Math.max(0.0, this.vertical - 0.0784000015258789);
        }
    }

    public double getVertical() {
        return this.vertical;
    }

    public int getTicks() {
        return this.ticks;
    }

    public boolean isActive() {
        return this.active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
