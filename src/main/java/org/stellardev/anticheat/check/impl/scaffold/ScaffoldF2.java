package org.stellardev.anticheat.check.impl.scaffold;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "F2")
public class ScaffoldF2 extends PacketCheck {
    private final double maxAngle = Math.toRadians(90.0);
    private int ticksSincePlace;

    public ScaffoldF2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (!blockPlace.isUseItem()) {
                if (this.ticksSincePlace <= 3) {
                    this.buffer = 0.0;
                }

                this.ticksSincePlace = 0;
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSincePlace++;
            double deltaYaw = this.getAngleDistance(this.movementTracker.getLastLocation().getYaw(), this.movementTracker.getLastLastLocation().getYaw());
            double deltaPitch = Math.abs(this.movementTracker.getLastLocation().getPitch() - this.movementTracker.getLastLastLocation().getPitch());
            boolean rotated = deltaYaw > 0.0 || deltaPitch > 0.0;
            if (this.ticksSincePlace <= 1) {
                if (rotated) {
                    if (++this.buffer >= 10.0) {
                        this.fail();
                    }
                } else {
                    this.decreaseVl(0.05);
                    this.buffer = 0.0;
                }
            } else if (rotated) {
                this.decreaseVl(0.05);
                this.buffer = 0.0;
            }
        }
    }

    @Override
    public boolean canRegister() {
        if (this.data == null) {
            return true;
        }

        int protocolVersion = this.data.getProtocolVersion();
        return !(Boolean)this.settings.getPrinterMode().getValue() && protocolVersion <= 47;
    }
}
