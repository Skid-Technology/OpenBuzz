package org.stellardev.anticheat.data;

public enum SetbackType {
    NORMAL("Normal"),
    DOWN("Down"),
    NONE("None (Report this?)");

    private final String displayName;

    public String getDisplayName() {
        return this.displayName;
    }

    SetbackType(String displayName) {
        this.displayName = displayName;
    }
}
