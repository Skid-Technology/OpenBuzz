package org.stellardev.anticheat.check;

public enum PunishType {
    KICK,
    BAN;

    public PunishType toggle() {
        return this == BAN ? KICK : BAN;
    }
}
