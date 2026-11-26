package org.stellardev.anticheat.check;

import org.bukkit.Material;

public enum CheckType {
    AUTO_CLICKER("Auto Clicker", Material.DIAMOND_SWORD),
    AIM_ASSIST("Aim Assist", Material.DIAMOND_SWORD),
    BAD_PACKETS("Bad Packets", Material.DIODE),
    FAST_BREAK("Fast Break", Material.DIAMOND_PICKAXE),
    FLY("Fly", Material.FEATHER),
    JESUS("Jesus", Material.WATER_BUCKET),
    KILL_AURA("Kill Aura", Material.DIAMOND_SWORD),
    REACH("Range", Material.DIAMOND_SWORD),
    SCAFFOLD("Scaffold", Material.STONE),
    SPEED("Speed", Material.SUGAR),
    TIMER("Timer", Material.DIODE),
    VELOCITY("Velocity", Material.ANVIL),
    W_TAP("W Tap", Material.DIAMOND_SWORD),
    CHEST_STEALER("Chest Stealer", Material.CHEST);

    private final String name;
    private final Material material;

    public String getName() {
        return this.name;
    }

    public Material getMaterial() {
        return this.material;
    }

    CheckType(String name, Material material) {
        this.name = name;
        this.material = material;
    }
}
