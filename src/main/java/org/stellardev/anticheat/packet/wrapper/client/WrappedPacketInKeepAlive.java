package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.utility.MinecraftVersion;
import java.math.BigInteger;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInKeepAlive extends PacketWrapper {
    private BigInteger id;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        if (!LEGACY_1_7 && this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
            this.id = BigInteger.valueOf(packet.getLongs().read(0));
        } else {
            this.id = BigInteger.valueOf(packet.getIntegers().read(0).intValue());
        }
    }

    public BigInteger getId() {
        return this.id;
    }
}
