package org.stellardev.anticheat.util.mc;

import org.bukkit.Bukkit;

final class XMaterialVersionData {
    private static final int VERSION = Integer.parseInt(XMaterial.getMajorVersion(Bukkit.getVersion()).substring(2));
    private static final boolean ISFLAT = XMaterial.supports(13);

    private XMaterialVersionData() {
    }

    static boolean isFlat() {
        return ISFLAT;
    }

    static int getVersion() {
        return VERSION;
    }
}
