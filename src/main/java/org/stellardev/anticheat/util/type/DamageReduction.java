package org.stellardev.anticheat.util.type;

public class DamageReduction {
    private double multiplier;
    private int expireTick;

    public DamageReduction(double multiplier, int expireTick) {
        this.multiplier = multiplier;
        this.expireTick = expireTick;
    }

    public boolean isActive(int currentTick) {
        return this.expireTick > currentTick;
    }

    public void apply(double multiplier, int expireTick) {
        this.multiplier = Math.min(this.multiplier, Math.min(1.0, multiplier));
        this.expireTick = Math.max(this.expireTick, expireTick);
    }

    public double getMultiplier() {
        return this.multiplier;
    }

    public int getExpireTick() {
        return this.expireTick;
    }

    public void setMultiplier(double multiplier) {
        this.multiplier = multiplier;
    }

    public void setExpireTick(int expireTick) {
        this.expireTick = expireTick;
    }
}
