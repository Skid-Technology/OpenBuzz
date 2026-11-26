package org.stellardev.anticheat.check.type;

import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public abstract class PacketCheck extends Check<PacketWrapper> {
    public PacketCheck(PlayerData data) {
        super(data, 0);
    }

    @Override
    public abstract void handle(PacketWrapper packet, long timestamp);
}
