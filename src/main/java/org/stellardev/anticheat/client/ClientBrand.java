package org.stellardev.anticheat.client;

public enum ClientBrand {
    COSMIC_CLIENT(false, "Cosmic Client"),
    CHEAT_BREAKER(false, "CheatBreaker"),
    FORGE(false, "Forge"),
    LUNAR(false, "Lunar"),
    PVPLOUNGE(false, "PVPLounge"),
    HYPERIUM(false, "Hyperium"),
    LABYMOD(false, "LabyMod"),
    OCMC(false, "OCMC"),
    VANILLA(false, "Vanilla"),
    CUSTOM(false, "Custom"),
    UNKNOWN(false, "Unknown"),
    WORLD_DOWNLOADER(false, "World Downloader"),
    HACKED_CLIENT_A(true, "Hacked Client (Type A)"),
    HACKED_CLIENT_A2(true, "Hacked Client (Type A2)"),
    HACKED_CLIENT_A3(true, "Hacked Client (Type A3)"),
    HACKED_CLIENT_A4(true, "Hacked Client (Type A4)"),
    HACKED_CLIENT_A5(true, "Hacked Client (Type A5)"),
    HACKED_CLIENT_B(true, "Hacked Client (Type B)"),
    HACKED_CLIENT_B2(true, "Hacked Client (Type B2)"),
    HACKED_CLIENT_B3(true, "Hacked Client (Type B3)"),
    HACKED_CLIENT_B4(true, "Hacked Client (Type B4)"),
    HACKED_CLIENT_C(true, "Hacked Client (Type C)"),
    HACKED_CLIENT_C2(true, "Hacked Client (Type C2)"),
    HACKED_CLIENT_D(true, "Hacked Client (Type D)"),
    HACKED_CLIENT_D2(true, "Hacked Client (Type D2)"),
    HACKED_CLIENT_D3(true, "Hacked Client (Type D3)"),
    HACKED_CLIENT_E(true, "Hacked Client (Type E)"),
    HACKED_CLIENT_F(true, "Hacked Client (Type F)");

    private final boolean hacked;
    private final String displayName;
    private String customBrand;

    public boolean isHacked() {
        return this.hacked;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public String getCustomBrand() {
        return this.customBrand;
    }

    ClientBrand(boolean hacked, String displayName) {
        this.hacked = hacked;
        this.displayName = displayName;
    }

    public void setCustomBrand(String customBrand) {
        this.customBrand = customBrand;
    }
}
