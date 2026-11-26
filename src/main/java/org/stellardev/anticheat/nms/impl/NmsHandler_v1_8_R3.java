package org.stellardev.anticheat.nms.impl;

import net.minecraft.server.v1_8_R3.PacketPlayOutTransaction;
import org.bukkit.craftbukkit.v1_8_R3.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.nms.NmsHandler;

public class NmsHandler_v1_8_R3 implements NmsHandler {
    @Override
    public void sendTransaction(Player player, short actionNumber) {
        ((CraftPlayer)player).getHandle().playerConnection.sendPacket(new PacketPlayOutTransaction(0, actionNumber, false));
    }
}
