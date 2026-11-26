package org.stellardev.anticheat.check.impl.badpackets;

import java.util.Optional;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.client.ClientBrand;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInCustomPayload;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "K", maxVl = 1)
public class BadPacketsK extends PacketCheck {
    public BadPacketsK(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInCustomPayload) {
            Optional.ofNullable(this.data.getClientBrand())
                .filter(ClientBrand::isHacked)
                .ifPresent(brand -> this.fail(this.data.getClientBrand().getDisplayName()));
        }
    }
}
