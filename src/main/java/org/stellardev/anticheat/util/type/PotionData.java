package org.stellardev.anticheat.util.type;

public class PotionData {
    private final TrackedPotionType type;
    private final int amplifier;

    public TrackedPotionType getType() {
        return this.type;
    }

    public int getAmplifier() {
        return this.amplifier;
    }

    public PotionData(TrackedPotionType type, int amplifier) {
        this.type = type;
        this.amplifier = amplifier;
    }
}
