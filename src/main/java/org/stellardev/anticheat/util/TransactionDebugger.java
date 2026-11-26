package org.stellardev.anticheat.util;

import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;

public class TransactionDebugger {
    public static HashSet DEBUGGERS = new HashSet();
    private UUID playerUuid;
    private short lastReadId = 32767;
    private short lastWriteId = 32767;
    private static Logger logger;
    private static DateTimeFormatter dateFormatter;

    public TransactionDebugger(Player player) {
        this.playerUuid = player.getUniqueId();
        DEBUGGERS.add(this);
    }

    public static void remove(Player player) {
        DEBUGGERS.remove(player.getUniqueId());
    }

    public static void init(AntiCheat plugin) {
        dateFormatter = DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm:ss");
    }

    public void log(TransactionDirection direction, String message, short readId, short writeId) {
    }

    public UUID getPlayerUuid() {
        return this.playerUuid;
    }

    public void setPlayerUuid(UUID playerUuid) {
        this.playerUuid = playerUuid;
    }

    public short getLastReadId() {
        return this.lastReadId;
    }

    public void setLastReadId(short lastReadId) {
        this.lastReadId = lastReadId;
    }

    public short getLastWriteId() {
        return this.lastWriteId;
    }

    public void setLastWriteId(short lastWriteId) {
        this.lastWriteId = lastWriteId;
    }
}
