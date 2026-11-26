package org.stellardev.anticheat.check.impl.speed;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.SPEED, subType = "C", punish = false)
public class SpeedC extends PositionCheck {
    private double lastDeltaXZ;
    private int webTicks;
    private int sneakTicks;

    public SpeedC(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_8);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        CustomLocation lastLastLocation = update.getLastLastLocation();
        CustomLocation from = update.getFrom();
        CustomLocation to = update.getTo();
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 10
            || this.movementTracker.isRecentlyFlying()
            || this.movementTracker.isTeleporting()
            || this.attributeTracker.getSprintAttributeSpeed() >= 0.25
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getExplosionVelocity().isActive()
            || this.movementTracker.getVelocityData().isPending()
            || this.movementTracker.getVelocityData().getTicks() <= 10;
        double maxSpeed = this.lastDeltaXZ * 0.91F;
        if (this.movementTracker.getLiquidTicks() <= 5) {
            maxSpeed += 0.05;
        }

        if (lastLastLocation.isOnGround()) {
            maxSpeed *= lastLastLocation.getSlipperiness();
        }

        boolean shouldCheck = false;
        double acceleration = 0.0;
        if (from.isOnGround()) {
            if (!to.isOnGround() && update.getDeltaY() >= 0.0 || update.getJumpAmplifier() < 0) {
                acceleration += 0.2F;
            }

            acceleration += this.attributeTracker.getSprintAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
        } else {
            acceleration += 0.025999999F;
        }

        if (this.webTicks == 0 && this.sneakTicks > 1 && this.actionTracker.isSneaking()) {
            acceleration *= 0.4F;
            shouldCheck = true;
        }

        maxSpeed += acceleration;
        double minBaseSpeed = 0.085;
        if (this.webTicks > 1) {
            maxSpeed *= 0.425;
            minBaseSpeed = 0.035;
            shouldCheck = true;
        }

        double deltaXZ = update.getDeltaXZ();
        double diff = deltaXZ - maxSpeed;
        if (!exempt && shouldCheck && deltaXZ > minBaseSpeed && diff > (Double)this.settings.getNoWebTolerance().getValue()) {
            this.buffer = Math.min((Double)this.settings.getNoWebCancelVl().getValue(), this.buffer + Math.max(1.0, diff * 10.0));
            if (this.buffer >= (Double)this.settings.getNoWebCancelVl().getValue()) {
                this.setback(
                    String.format(
                        "%.3f %.3f %.2f %.2f %d %.2f %d",
                        deltaXZ,
                        maxSpeed,
                        diff,
                        this.attributeTracker.getSprintAttributeSpeed(),
                        this.movementTracker.getVelocityData().getTicks(),
                        this.movementTracker.getVelocityData().getHorizontal(),
                        this.actionTracker.getLastAttackTicks()
                    )
                );
            }
        } else {
            this.decreaseBuffer(0.25);
        }

        this.debug(
            String.format(
                "%.3f %.3f %.2f %.2f %d %.2f %d",
                deltaXZ,
                maxSpeed,
                diff,
                this.attributeTracker.getSprintAttributeSpeed(),
                this.movementTracker.getVelocityData().getTicks(),
                this.movementTracker.getVelocityData().getHorizontal(),
                this.actionTracker.getLastAttackTicks()
            )
        );
        if (this.movementTracker.isTeleporting(2)) {
            minBaseSpeed *= 2.5;
        }

        this.sneakTicks = this.actionTracker.isSneaking() ? this.sneakTicks + 1 : 0;
        this.webTicks = this.movementTracker.getInWebTicks() <= 1 ? this.webTicks + 1 : 0;
        this.lastDeltaXZ = Math.max(minBaseSpeed, deltaXZ);
    }
}
