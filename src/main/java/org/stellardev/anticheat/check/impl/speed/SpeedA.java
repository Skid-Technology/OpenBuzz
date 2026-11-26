package org.stellardev.anticheat.check.impl.speed;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.MotionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.SPEED, subType = "A", buffer = -2.0, maxVl = 8)
public class SpeedA extends MotionCheck {
    private double lastDeltaXZ;

    public SpeedA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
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
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getExplosionVelocity().isActive();
        double maxSpeed = this.lastDeltaXZ * 0.91F;
        if (this.movementTracker.getLiquidTicks() <= 10) {
            maxSpeed += 0.05;
        }

        if (lastLastLocation.isOnGround()) {
            maxSpeed *= lastLastLocation.getSlipperiness();
        }

        if (this.movementTracker.getVelocityData().isPending()) {
            maxSpeed += this.movementTracker.getVelocityData().getHorizontal();
        }

        double walkSpeed = maxSpeed;
        if (this.actionTracker.getLastAttackTicks() <= 1) {
            maxSpeed *= 0.6;
        }

        if (from.isOnGround()) {
            if (!to.isOnGround() && update.getDeltaY() >= 0.0 || update.getJumpAmplifier() < 0) {
                maxSpeed += 0.2F;
            }

            walkSpeed += this.attributeTracker.getWalkAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
            maxSpeed += this.attributeTracker.getSprintAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
        } else {
            maxSpeed += 0.025999999F;
            walkSpeed += 0.02F;
        }

        maxSpeed = Math.max(maxSpeed, walkSpeed);
        double deltaXZ = update.getDeltaXZ();
        double diff = deltaXZ - maxSpeed;
        double tolerance = Math.max(
            (Double)this.settings.getSpeedATolerance().getValue(), Math.min(1.0E-10 * (this.abs(to.getX()) + this.abs(to.getZ())), 0.025)
        );
        double minBaseSpeed = Math.max(0.2625, this.attributeTracker.getSprintAttributeSpeed() * (to.isOnGround() && from.isOnGround() ? 2.0 : 1.125));
        if (!exempt && deltaXZ > minBaseSpeed && diff > tolerance && this.attributeTracker.getSprintAttributeSpeed() < 1.0) {
            double excess = Math.max(0.75, diff * 10.0);
            if (excess > (Double)this.settings.getSpeedASetbackThreshold().getValue()) {
                this.setback();
            }

            if (this.attributeTracker.getSprintAttributeSpeed() > 0.0 && this.attributeTracker.getWalkAttributeSpeed() > 0.0) {
                this.buffer = Math.min((Double)this.settings.getSpeedAThreshold().getValue(), this.buffer + Math.min(4.0, excess));
                if (this.buffer >= (Double)this.settings.getSpeedAThreshold().getValue()) {
                    if (this.actionTracker.getSlimePlaceTicks() >= 5 && this.actionTracker.getIcePlaceTicks() >= 5) {
                        this.fail(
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
                    } else {
                        this.setback(String.format("S: %d I: %d", this.actionTracker.getSlimePlaceTicks(), this.actionTracker.getIcePlaceTicks()));
                    }
                }
            } else {
                this.setback();
            }
        } else {
            this.decreaseBuffer(0.025);
            this.decreaseVl(0.005);
        }

        this.debug(
            String.format(
                "%b %.3f %.3f %.2f %.2f %d %.2f %d",
                exempt,
                deltaXZ,
                maxSpeed,
                diff,
                this.attributeTracker.getSprintAttributeSpeed(),
                this.movementTracker.getVelocityData().getTicks(),
                this.movementTracker.getVelocityData().getHorizontal(),
                this.actionTracker.getLastAttackTicks()
            )
        );
        if (this.movementTracker.isTeleporting()) {
            minBaseSpeed *= 2.5;
        }

        this.lastDeltaXZ = Math.max(minBaseSpeed, deltaXZ);
    }
}
