package org.stellardev.anticheat.check.impl.killaura;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.KILL_AURA, subType = "E", punish = false)
public class KillAuraE extends PacketCheck {
    public KillAuraE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInUseEntity && this.actionTracker.isUsingItem() && (Boolean)this.settings.getPreventVanillaAutoBlock().getValue()) {
            this.data.setCancelNextPacket(true);
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
