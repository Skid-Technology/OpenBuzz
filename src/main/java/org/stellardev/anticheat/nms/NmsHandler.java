package org.stellardev.anticheat.nms;

import org.bukkit.entity.Player;

public interface NmsHandler {
    void sendTransaction(Player player, short actionNumber);
}
