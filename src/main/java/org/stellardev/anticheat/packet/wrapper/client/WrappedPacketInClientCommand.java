package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInClientCommand extends PacketWrapper {
    private ClientCommandAction action;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.action = ClientCommandAction.values()[packet.getClientCommands().read(0).ordinal()];
    }

    public ClientCommandAction getAction() {
        return this.action;
    }
}
