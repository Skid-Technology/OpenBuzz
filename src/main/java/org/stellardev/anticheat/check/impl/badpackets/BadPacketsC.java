package org.stellardev.anticheat.check.impl.badpackets;

import java.util.HashSet;
import java.util.Set;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.BAD_PACKETS, subType = "C", maxVl = 1)
public class BadPacketsC extends PacketCheck {
    private final Set<String> actions = new HashSet<>(2);

    public BadPacketsC(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInEntityAction && !this.movementTracker.isTeleporting(2)) {
            switch (((WrappedPacketInEntityAction)packet).getAction()) {
                case START_SPRINTING:
                case STOP_SPRINTING:
                    if (!this.actions.add("sprint")) {
                        this.fail("Sprint");
                    }
                    break;
                case START_SNEAKING:
                case STOP_SNEAKING:
                    if (!this.actions.add("sneak")) {
                        this.fail("Sneak");
                    }
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.actions.clear();
        }
    }

    @Override
    public boolean canRegister() {
        if (this.data == null) {
            return true;
        }

        int protocol = this.data.getProtocolVersion();
        return protocol == 5 || protocol == 47;
    }
}
