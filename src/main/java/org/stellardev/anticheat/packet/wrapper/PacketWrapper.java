package org.stellardev.anticheat.packet.wrapper;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftVersion;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.ServerVersion;

public abstract class PacketWrapper {
    protected final MinecraftVersion minecraftVersion = AntiCheat.getInstance().getMinecraftVersion();
    protected static final boolean LEGACY_1_7 = ProtocolLibrary.getProtocolManager().getMinecraftVersion().getVersion().equals("1.7.10")
        || AntiCheat.getInstance().detectServerVersion() == ServerVersion.v1_7_R4;

    public abstract void read(PacketEvent event, PacketContainer packet);
}
