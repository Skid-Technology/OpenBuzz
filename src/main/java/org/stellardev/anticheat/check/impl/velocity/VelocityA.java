package org.stellardev.anticheat.check.impl.velocity;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.VELOCITY, subType = "A", buffer = -2.0, maxVl = 5)
public class VelocityA extends PositionCheck {
    public VelocityA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        double deltaY = update.getDeltaY();
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.isTeleporting()
            || this.movementTracker.isTeleporting(2) && deltaY == 0.0
            || this.movementTracker.isRecentlyFlying()
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getClimbableTicks() <= 10
            || this.movementTracker.getLiquidTicks() <= 10
            || this.movementTracker.getWebTicks() <= 10
            || this.movementTracker.getSlimeTicks() <= 10
            || this.movementTracker.getHeadCollisionTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 10
            || this.movementTracker.getExplosionVelocity().isActive()
            || this.movementTracker.getVelocityData().getY() <= 0.0
            || this.movementTracker.getSolidBlockTicks() <= 5;
        if (this.movementTracker.getVelocityData().isPending()) {
            double expectedY = this.movementTracker.getVelocityData().getY();
            double diff = Math.abs(deltaY - expectedY);
            double tolerance = (Double)this.settings.getVelocityTolerance().getValue();
            if (this.movementTracker.getPositionTicks() <= 3) {
                tolerance += 0.05;
            }

            double jumpMotion = 0.42F + update.getJumpAmplifier() * 0.1F;
            if (exempt || !(diff > tolerance) || !(this.abs(deltaY - jumpMotion) > tolerance)) {
                this.decreaseVl(0.025);
                this.decreaseBuffer(this.movementTracker.getVelocityData().getTicks() <= 1 ? 0.125 : 0.75);
            } else if (this.movementTracker.getVelocityData().getTicks() <= 1) {
                double bufferIncrement = Math.min(2.0, Math.max(1.0, diff * 20.0));
                this.buffer = Math.min((Double)this.settings.getVelocityThreshold().getValue(), this.buffer + bufferIncrement);
                if (this.buffer >= (Double)this.settings.getVelocityThreshold().getValue()) {
                    double percentage = deltaY / expectedY * 100.0;
                    this.fail(String.format("%.1f", percentage));
                }
            }
        }
    }
}
