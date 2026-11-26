package org.stellardev.anticheat.util.type;

public enum TrackedPotionType {
    MOVE_SPEED(1),
    MOVE_SLOWDOWN(2),
    JUMP(8);

    private final int effectId;

    public int getEffectId() {
        return this.effectId;
    }

    TrackedPotionType(int effectId) {
        this.effectId = effectId;
    }
}
