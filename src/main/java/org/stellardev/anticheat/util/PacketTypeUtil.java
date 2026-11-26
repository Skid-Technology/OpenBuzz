package org.stellardev.anticheat.util;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Server;
import org.stellardev.anticheat.AntiCheat;

public final class PacketTypeUtil {
    private static PacketType legacyRelEntityMoveLook;

    public static PacketType getRelEntityMoveLook() {
        return AntiCheat.getInstance().isLegacy17() ? legacyRelEntityMoveLook : Server.REL_ENTITY_MOVE_LOOK;
    }

    private PacketTypeUtil() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    static {
        if (AntiCheat.getInstance().isLegacy17()) {
            try {
                legacyRelEntityMoveLook = (PacketType)ReflectionUtil.getField(Server.class, "ENTITY_MOVE_LOOK").get(null);
            } catch (IllegalAccessException e) {
                e.printStackTrace();
            }
        }
    }
}
