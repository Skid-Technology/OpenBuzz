package org.stellardev.anticheat.check.impl.speed;

import org.bukkit.util.Vector;
import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.MotionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;
import org.stellardev.anticheat.util.type.TrackedPotionType;

@CheckInfo(type = CheckType.SPEED, subType = "B", buffer = -5.0, maxVl = 50)
public class SpeedB extends MotionCheck {
    private Vector lastMotion = new Vector();

    public SpeedB(PlayerData data) {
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
        double deltaX = to.getX() - from.getX();
        double deltaZ = to.getZ() - from.getZ();
        Vector currentMotion = new Vector(deltaX, 0.0, deltaZ);
        Vector sprintPredicted = this.lastMotion.clone().multiply(0.91F);
        if (lastLastLocation.isOnGround()) {
            sprintPredicted.multiply(lastLastLocation.getSlipperiness());
        }

        Vector walkPredicted = sprintPredicted.clone();
        if (this.actionTracker.getLastAttackTicks() <= 1) {
            sprintPredicted.multiply(0.6);
        }

        if (from.isOnGround() && !to.isOnGround() && update.getDeltaY() >= 0.0) {
            float yawRadians = to.getYaw() * (float) Math.PI / 180.0F;
            sprintPredicted.add(new Vector(-Math.sin(yawRadians) * 0.2, 0.0, Math.cos(yawRadians) * 0.2));
        }

        double walkMoveFactor;
        double sprintMoveFactor;
        if (from.isOnGround()) {
            sprintMoveFactor = this.attributeTracker.getSprintAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
            walkMoveFactor = this.attributeTracker.getWalkAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
        } else {
            walkMoveFactor = 0.02F;
            sprintMoveFactor = 0.025999999F;
        }

        boolean exempt = this.movementTracker.getSolidBlockTicks() <= 5
            || this.movementTracker.isTeleporting(3)
            || this.movementTracker.getWaterTicks() <= 5
            || this.movementTracker.getVelocityData().isPending()
            || update.getJumpAmplifier() < 0
            || this.actionTracker.getSneakToggleTicks() <= 5
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.isRecentlyFlying()
            || this.attributeTracker.getSprintAttributeSpeed() > 0.2038400090289117
            || this.actionTracker.isSneaking()
            || this.movementTracker.getUnderBlockTicks() <= 5
            || this.attributeTracker.getPotionAmplifier(TrackedPotionType.MOVE_SLOWDOWN) > 0
            || this.movementTracker.getBorderCollisionTicks() <= 10;
        if (update.getDeltaXZ() > 0.2 && !exempt) {
            Vector sprintResidual = currentMotion.clone().subtract(sprintPredicted);
            boolean exceededSprint = currentMotion.lengthSquared() > sprintPredicted.lengthSquared() + sprintMoveFactor;
            double tolerance = (Double)this.settings.getSpeedBTolerance().getValue();
            double sprintNormalDiff = Math.min(
                this.findClosestInputDiff(to, sprintResidual, false, sprintMoveFactor, tolerance),
                this.findClosestInputDiff(to, sprintResidual, false, walkMoveFactor, tolerance)
            );
            double sprintSlowDiff = Math.min(
                this.findClosestInputDiff(to, sprintResidual, true, sprintMoveFactor, tolerance),
                this.findClosestInputDiff(to, sprintResidual, true, walkMoveFactor, tolerance)
            );
            if (sprintNormalDiff > tolerance && sprintSlowDiff > tolerance && !exceededSprint) {
                Vector walkResidual = currentMotion.clone().subtract(walkPredicted);
                double walkNormalDiff = Math.min(
                    this.findClosestInputDiff(to, walkResidual, false, sprintMoveFactor, tolerance),
                    this.findClosestInputDiff(to, walkResidual, false, walkMoveFactor, tolerance)
                );
                double walkSlowDiff = Math.min(
                    this.findClosestInputDiff(to, walkResidual, true, sprintMoveFactor, tolerance),
                    this.findClosestInputDiff(to, walkResidual, true, walkMoveFactor, tolerance)
                );
                if (walkNormalDiff > tolerance && walkSlowDiff > tolerance) {
                    double minDiff = Math.min(Math.min(sprintNormalDiff, walkNormalDiff), Math.min(sprintSlowDiff, walkSlowDiff));
                    double excess = Math.max(1.0, minDiff * 50.0);
                    if (excess > (Double)this.settings.getSpeedBSetbackThreshold().getValue()) {
                        this.setback(String.format("%.2f %.2f %.2f %.2f", sprintNormalDiff, walkNormalDiff, excess, this.hypot(deltaX, deltaZ)));
                    }

                    this.buffer = Math.min((Double)this.settings.getSpeedBThreshold().getValue(), this.buffer + Math.min(2.0, excess));
                    if (!(this.attributeTracker.getSprintAttributeSpeed() > 0.0) || !(this.attributeTracker.getWalkAttributeSpeed() > 0.0)) {
                        this.setback(String.format("%.2f %.2f %.2f %.2f", sprintNormalDiff, walkNormalDiff, excess, this.hypot(deltaX, deltaZ)));
                    } else if (this.buffer >= (Double)this.settings.getSpeedBThreshold().getValue()) {
                        this.fail(String.format("%.2f %.2f", sprintNormalDiff, walkNormalDiff));
                    }
                } else {
                    this.decreaseBuffer(0.2);
                    this.decreaseVl(0.005);
                }
            } else {
                this.decreaseBuffer(0.2);
                this.decreaseVl(0.005);
            }
        } else if (exempt) {
            this.decreaseBuffer(0.325);
            this.decreaseVl(0.01);
        }

        this.lastMotion = new Vector(deltaX, 0.0, deltaZ);
    }

    private double findClosestInputDiff(CustomLocation location, Vector residual, boolean slowed, double moveFactor, double tolerance) {
        double closestDiff = Double.MAX_VALUE;

        for (int forward = 1; forward >= -1; forward--) {
            for (int strafe = 1; strafe >= -1; strafe--) {
                Vector moveVector = this.computeMoveVector(forward, strafe, location.getYaw(), slowed, moveFactor);
                double diffX = this.abs(residual.getX() - moveVector.getX());
                double diffZ = this.abs(residual.getZ() - moveVector.getZ());
                closestDiff = Math.min(closestDiff, this.hypot(diffX, diffZ));
                if (closestDiff < tolerance) {
                    return closestDiff;
                }
            }
        }

        return closestDiff;
    }

    private Vector computeMoveVector(float forward, float strafe, float yaw, boolean slowed, double moveFactor) {
        float moveForward = forward * 0.98F;
        float moveStrafe = strafe * 0.98F;
        if (slowed) {
            moveForward *= 0.2F;
            moveStrafe *= 0.2F;
        }

        double distanceSq = moveStrafe * moveStrafe + moveForward * moveForward;
        Vector motion = new Vector();
        if (distanceSq >= 1.0E-4F) {
            double scale = moveFactor / Math.max(1.0, Math.sqrt(distanceSq));
            moveStrafe = (float)(moveStrafe * scale);
            moveForward = (float)(moveForward * scale);
            float sinYaw = (float)Math.sin(Math.toRadians(yaw));
            float cosYaw = (float)Math.cos(Math.toRadians(yaw));
            motion.setX(moveStrafe * cosYaw - moveForward * sinYaw);
            motion.setZ(moveForward * cosYaw + moveStrafe * sinYaw);
        }

        return motion;
    }
}
