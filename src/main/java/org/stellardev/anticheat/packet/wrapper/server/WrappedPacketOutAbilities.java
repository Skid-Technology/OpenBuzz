package org.stellardev.anticheat.packet.wrapper.server;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketOutAbilities extends PacketWrapper {
    private boolean invulnerable;
    private boolean flying;
    private boolean allowFlight;
    private boolean creativeMode;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        StructureModifier<Boolean> booleans = packet.getBooleans();
        this.invulnerable = booleans.read(0);
        this.flying = booleans.read(1);
        this.allowFlight = booleans.read(2);
        this.creativeMode = booleans.read(3);
    }

    public boolean isInvulnerable() {
        return this.invulnerable;
    }

    public boolean isFlying() {
        return this.flying;
    }

    public boolean isAllowFlight() {
        return this.allowFlight;
    }

    public boolean isCreativeMode() {
        return this.creativeMode;
    }
}
