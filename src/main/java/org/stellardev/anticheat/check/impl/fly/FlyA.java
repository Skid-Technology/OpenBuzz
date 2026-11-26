package org.stellardev.anticheat.check.impl.fly;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.FLY, subType = "A", buffer = -1.0, punish = false)
public class FlyA extends PositionCheck {
    private double lastDeltaY;
    private int standTicks;

    public FlyA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        CustomLocation to = update.getTo();
        CustomLocation from = update.getFrom();
        boolean resetStand = to.isOnGround()
            || this.movementTracker.getVelocityData().isPending()
            || this.movementTracker.getExplosionVelocity().isActive()
            || this.movementTracker.getLiquidTicks() <= 1
            || this.movementTracker.getClimbableTicks() <= 1;
        if (resetStand) {
            this.standTicks = 0;
        }

        double deltaY = update.getDeltaY();
        double maxDiff = Math.max((Double)this.settings.getFlyATolerance().getValue(), Math.min(1.0E-10 * this.abs(to.getY()), 0.025));
        boolean usedStandTolerance = false;
        if (this.data.getProtocolVersion() > 47) {
            if (this.standTicks <= (Integer)this.settings.getFlyAMaxStandUsage().getValue() && this.abs(deltaY) <= 0.42F) {
                maxDiff += 0.1;
                usedStandTolerance = true;
            }
        } else if (this.movementTracker.getPositionTicks() <= 4 && ++this.standTicks <= (Integer)this.settings.getFlyAMaxStandUsage().getValue()) {
            maxDiff += 0.1;
        }

        double gravityPrediction = (this.lastDeltaY - 0.08) * 0.98F;
        double predicted = gravityPrediction;
        double initialDiff = this.abs(deltaY - predicted);
        boolean exemptMotion = false;
        if (this.movementTracker.getLiquidTicks() <= 5 && initialDiff > maxDiff) {
            double liquidMotion = this.lastDeltaY * (this.movementTracker.getWaterTicks() <= 1 ? 0.8F : 0.5) - 0.02;
            predicted = liquidMotion + 0.04F;
            exemptMotion = this.abs(deltaY - 0.3F) <= maxDiff + 0.04F
                || this.abs(deltaY - gravityPrediction - 0.04F) <= maxDiff
                || deltaY < predicted && deltaY != 0.0;
            if (deltaY != 0.0) {
                maxDiff += 0.06799999910593033;
            } else if (deltaY < predicted) {
                maxDiff += 0.04F;
            }

            if (deltaY < predicted - 0.04F && deltaY <= 0.0) {
                maxDiff += 0.2;
            }
        }

        if (this.movementTracker.getClimbableTicks() <= 5 && initialDiff > maxDiff) {
            double climbSpeed = 0.11760000228881837;
            if (!exemptMotion) {
                exemptMotion = Math.abs(deltaY - 0.11760000228881837) <= maxDiff
                    || this.abs(deltaY) <= 0.11760000228881837 && deltaY > 0.0
                    || deltaY < 0.11760000228881837
                    || deltaY < 0.0;
            }

            if (deltaY < -0.11760000228881837) {
                maxDiff += 0.25;
            }

            predicted = Math.max(predicted, -0.15);
        }

        if (this.abs(predicted) < (this.data.getProtocolVersion() > 47 ? 0.003 : 0.005)) {
            predicted = 0.0;
        }

        if (this.movementTracker.getUnderBlockTicks() <= 1 && this.movementTracker.getPositionTicks() <= 1 && deltaY < predicted) {
            exemptMotion = true;
        }

        if (this.actionTracker.getBucketPlaceTicks() <= 5 && this.standTicks <= (Integer)this.settings.getFlyAMaxStandUsage().getValue()) {
            maxDiff += 0.5;
            if (this.data.getProtocolVersion() <= 47) {
                this.standTicks++;
            }
        }

        double velocityTolerance = this.movementTracker.getLiquidTicks() <= 5 ? 0.08F : 0.04F;
        boolean exempt = exemptMotion
            || this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.isTeleporting(2)
            || this.movementTracker.isRecentlyFlying()
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getWebTicks() <= 10
            || this.movementTracker.getSlimeTicks() <= 10
            || this.movementTracker.getHeadCollisionTicks() <= 1 && deltaY >= 0.0 && deltaY <= predicted
            || to.isOnGround() && (deltaY > predicted || deltaY >= 0.0)
            || deltaY == 0.0 && to.getY() <= 0.0 && update.getDeltaXZ() < 0.5
            || this.movementTracker.getPistonTicks() <= 10
            || this.movementTracker.getVelocityData().isPending()
                && (this.movementTracker.getVelocityData().matchesVertical(deltaY, velocityTolerance) || this.movementTracker.getUnderBlockTicks() <= 10)
            || this.movementTracker.getExplosionVelocity().isActive();
        double diff = this.abs(deltaY - predicted);
        boolean shouldCheck = !exempt && (!from.isOnGround() || deltaY < -0.08);
        if (shouldCheck && usedStandTolerance && diff > maxDiff - 0.1) {
            this.standTicks++;
        }

        String debugInfo = String.format(
            "deltaY: %.4f predicted: %.4f lastDeltaY: %.4f diff: %.4f maxDiff: %.2f std: %d tp: %d \nkbTicks: %d ladder: %d above: %d maybeAbove: %d water: %d kbY: %.2f pending: %b collW: %.5f",
            deltaY,
            predicted,
            this.lastDeltaY,
            diff,
            maxDiff,
            this.movementTracker.getPositionTicks(),
            this.movementTracker.getTeleportTicks(),
            this.movementTracker.getVelocityData().getTicks(),
            this.movementTracker.getClimbableTicks(),
            this.movementTracker.getHeadCollisionTicks(),
            this.movementTracker.getUnderBlockTicks(),
            this.movementTracker.getWaterTicks(),
            this.movementTracker.getVelocityData().getY(),
            this.movementTracker.getVelocityData().isPending(),
            this.abs(deltaY - 0.3F)
        );
        if (shouldCheck && diff > maxDiff) {
            this.buffer = Math.min((Double)this.settings.getFlyACancelVl().getValue(), this.buffer + Math.max(1.0, diff * 10.0));
            if (this.buffer >= (Double)this.settings.getFlyACancelVl().getValue()) {
                if (this.abs(deltaY + 0.09800000190735147) > 1.0E-7) {
                    this.setback(debugInfo);
                    if (++this.vl >= (Double)this.settings.getFlyAKickVl().getValue()) {
                        this.kick(this, "Flying or related");
                    }
                } else if (!(Boolean)this.settings.getFlyAAllowChunkLoading().getValue()) {
                    this.data.teleportToLastGround();
                }
            }
        } else if (this.movementTracker.isOnGround() || (Boolean)this.settings.getFlyADecayInAir().getValue()) {
            this.decreaseBoth(0.025);
        }

        this.debug(debugInfo);
        this.lastDeltaY = this.movementTracker.getHeadCollisionTicks() <= 1 ? 0.0 : deltaY;
    }
}
