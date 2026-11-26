package org.stellardev.anticheat.check.impl.fly;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.MotionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.TaskUtil;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.FLY, subType = "D", buffer = -2.0, maxVl = 10)
public class FlyD extends MotionCheck {
    private double jumpBoostAllowance;

    public FlyD(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        CustomLocation to = update.getTo();
        double deltaY = update.getDeltaY();
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 20
            || this.movementTracker.isTeleporting()
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.isRecentlyFlying();
        double velocityAllowance = Math.max(
            0.0,
            Math.abs(this.movementTracker.getVelocityData().getY() + 0.2F)
                - Math.max(0.0, this.abs(this.movementTracker.getVelocityData().getTicks() - 1) * 0.0784)
        );
        velocityAllowance += this.movementTracker.getExplosionVelocity().getVertical();
        this.jumpBoostAllowance -= 0.08;
        this.jumpBoostAllowance = Math.max(this.jumpBoostAllowance, Math.abs(update.getJumpAmplifier()) * 0.1F);
        double slimeAllowance = this.movementTracker.getSlimeTicks() <= 75 ? 4.0 : 0.0;
        double maxDeltaY = 0.601 + this.jumpBoostAllowance + velocityAllowance + slimeAllowance;
        if (!exempt && deltaY > maxDeltaY) {
            TaskUtil.runSync(() -> {
                if (!this.movementTracker.isNearBoat() || deltaY > maxDeltaY + 0.6) {
                    double vlIncrement = deltaY % 0.015625 != 0.0 && !to.isOnGround() ? 1.0 : 2.0;
                    if (this.actionTracker.getSlimePlaceTicks() >= 75) {
                        this.fail(String.format("%.2f", deltaY), vlIncrement);
                    }

                    this.setback(String.format("%.2f", deltaY));
                }
            });
        } else {
            this.decreaseVl(0.0025);
        }
    }
}
