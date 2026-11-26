package org.stellardev.anticheat;

public enum ServerVersion {
    v1_7_R4,
    v1_8_R3,
    v1_11_R1,
    v1_12_R1,
    v1_13_R1,
    v1_14_R1,
    v1_15_R2,
    v1_16_R1;

    public boolean isBelow(ServerVersion other) {
        return this.ordinal() < other.ordinal();
    }

    public boolean isBelowOrEqual(ServerVersion other) {
        return this.ordinal() <= other.ordinal();
    }

    public boolean isAbove(ServerVersion other) {
        return this.ordinal() > other.ordinal();
    }

    public boolean isAboveOrEqual(ServerVersion other) {
        return this.ordinal() >= other.ordinal();
    }
}
