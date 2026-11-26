package org.stellardev.anticheat;

public enum ClientVersion {
    v1_7_5("1.7.5"),
    v1_7_10("1.7.10"),
    v1_8("1.8.X"),
    v1_9("1.9.X"),
    v1_10("1.10.X"),
    v1_11("1.11.X"),
    v1_12("1.12.X"),
    v1_13("1.13.X"),
    v1_14("1.14.X"),
    v1_15("1.15.X"),
    v1_16("1.16.X"),
    v1_17("1.17.X"),
    UNKNOWN("Unknown");

    private final String displayName;

    public boolean isBelow(ClientVersion other) {
        return this.ordinal() < other.ordinal();
    }

    public boolean isBelowOrEqual(ClientVersion other) {
        return this.ordinal() <= other.ordinal();
    }

    public boolean isAbove(ClientVersion other) {
        return this.ordinal() > other.ordinal();
    }

    public boolean isAboveOrEqual(ClientVersion other) {
        return this.ordinal() >= other.ordinal();
    }

    ClientVersion(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}
