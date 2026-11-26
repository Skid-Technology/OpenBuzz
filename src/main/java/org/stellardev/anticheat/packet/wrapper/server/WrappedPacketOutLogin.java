package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers.NativeGameMode;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutLogin extends PacketWrapper {
    private NativeGameMode gameMode;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.gameMode = packet.getGameModes().read(0);
    }

    public NativeGameMode getGameMode() {
        return this.gameMode;
    }
}
