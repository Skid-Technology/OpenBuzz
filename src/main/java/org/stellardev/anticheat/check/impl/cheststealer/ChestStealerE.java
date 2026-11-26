package org.stellardev.anticheat.check.impl.cheststealer;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "E", state = CheckState.EXPERIMENTAL, buffer = -2.0)
public class ChestStealerE extends PacketCheck {
    private boolean clickedWindow;
    private boolean usedEntity;

    public ChestStealerE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying) {
            WrappedPacketInFlying flying = (WrappedPacketInFlying)packet;
            boolean rotated = !this.movementTracker.isRecentlyInVehicle() && !this.movementTracker.isTeleporting() && flying.isHasLook();
            if (!this.clickedWindow || !rotated && !this.usedEntity) {
                this.decreaseVl(0.005);
            } else {
                this.fail("T: " + this.movementTracker.getTeleportTicks());
            }

            this.clickedWindow = false;
            this.usedEntity = false;
        } else if (packet instanceof WrappedPacketInWindowClick) {
            this.clickedWindow = true;
        } else if (packet instanceof WrappedPacketInUseEntity) {
            this.usedEntity = true;
        }
    }
}
