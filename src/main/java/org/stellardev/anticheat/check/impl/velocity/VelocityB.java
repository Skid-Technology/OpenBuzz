package org.stellardev.anticheat.check.impl.velocity;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;
import org.stellardev.anticheat.util.type.TrackedPotionType;

@CheckInfo(type = CheckType.VELOCITY, subType = "B", buffer = -1.0, maxVl = 5)
public class VelocityB extends PositionCheck {
    private int ticksSinceFlag;

    public VelocityB(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        this.ticksSinceFlag++;
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.isTeleporting(3)
            || this.movementTracker.isRecentlyFlying()
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getClimbableTicks() <= 10
            || this.movementTracker.getLiquidTicks() <= 10
            || this.movementTracker.getWebTicks() <= 10
            || this.movementTracker.getSlimeTicks() <= 10
            || this.movementTracker.getHeadCollisionTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 10
            || this.movementTracker.getExplosionVelocity().isActive()
            || this.movementTracker.getVelocityData().getHorizontal() <= 0.05
            || this.movementTracker.getSolidBlockTicks() <= 20
            || this.actionTracker.getSwingsInTick() > 1
            || this.attributeTracker.getPotionAmplifier(TrackedPotionType.MOVE_SLOWDOWN) > 0;
        boolean followUpTick = this.movementTracker.getVelocityData().getTicks() >= 2
            && this.movementTracker.getVelocityData().getTicks() <= 4
            && !this.movementTracker.getVelocityData().isPending();
        if (this.movementTracker.getVelocityData().isPending() || followUpTick) {
            CustomLocation to = update.getTo();
            CustomLocation from = update.getFrom();
            CustomLocation lastLastLocation = update.getLastLastLocation();
            double jumpMotion = 0.42F + update.getJumpAmplifier() * 0.1F;
            double tolerance = (Double)this.settings.getVelocityTolerance().getValue();
            if (this.movementTracker.getPositionTicks() <= 3) {
                tolerance += 0.03;
            }

            double deltaY = update.getDeltaY();
            double carriedMotion = this.hypot(update.getLastDeltaX(), update.getLastDeltaZ()) * (lastLastLocation.isOnGround() ? 0.54600006F : 0.91F);
            double expectedHorizontal = this.movementTracker.getVelocityData().getTicks() <= 1
                ? this.movementTracker.getVelocityData().getHorizontal()
                : carriedMotion;
            if (this.actionTracker.getLastAttackTicks() <= 1) {
                expectedHorizontal *= 0.6;
            }

            if (!from.isOnGround()) {
                expectedHorizontal -= 0.025999999F;
            } else {
                if (!to.isOnGround() && Math.abs(deltaY - jumpMotion) <= tolerance || update.getJumpAmplifier() < 0) {
                    expectedHorizontal -= 0.2F;
                }

                expectedHorizontal -= this.attributeTracker.getSprintAttributeSpeed() * 0.16277136F / (float)Math.pow(0.91F * from.getSlipperiness(), 3.0);
            }

            double deltaXZ = update.getDeltaXZ();
            double diff = expectedHorizontal - deltaXZ;
            if (!exempt && diff > tolerance) {
                if (this.movementTracker.getVelocityData().getTicks() <= 1 || followUpTick) {
                    this.ticksSinceFlag = 0;
                    double percentage = deltaXZ / expectedHorizontal * 100.0;
                    double bufferIncrement = Math.min(2.0, Math.max(1.0, diff * 20.0));
                    this.buffer = Math.min((Double)this.settings.getVelocityThreshold().getValue(), this.buffer + bufferIncrement);
                    if (this.buffer >= (Double)this.settings.getVelocityThreshold().getValue()) {
                        this.fail(
                            String.format(
                                "P: %.1f H: %.2f E: %.2f %b %d %.2f A: %d S: %d MF: %.2f ST: %d m: %.3f",
                                percentage,
                                deltaXZ,
                                expectedHorizontal,
                                followUpTick,
                                this.movementTracker.getVelocityData().getTicks(),
                                this.movementTracker.getVelocityData().getHorizontal(),
                                this.actionTracker.getLastAttackTicks(),
                                this.movementTracker.getPositionTicks(),
                                carriedMotion,
                                this.actionTracker.getSwingsInTick(),
                                this.attributeTracker.getSprintAttributeSpeed()
                            )
                        );
                    }
                }
            } else {
                this.decreaseVl(0.025);
                double decay = !exempt && this.movementTracker.getVelocityData().getTicks() > 1 && !followUpTick ? 0.75 : 0.1;
                if (this.ticksSinceFlag > 5) {
                    this.decreaseBuffer(decay);
                }
            }

            this.debug(
                String.format(
                    "P: %.1f H: %.2f E: %.2f %b %d %.2f A: %d S: %d MF: %.2f ST: %d m: %.3f",
                    deltaXZ / expectedHorizontal * 100.0,
                    deltaXZ,
                    expectedHorizontal,
                    followUpTick,
                    this.movementTracker.getVelocityData().getTicks(),
                    this.movementTracker.getVelocityData().getHorizontal(),
                    this.actionTracker.getLastAttackTicks(),
                    this.movementTracker.getPositionTicks(),
                    carriedMotion,
                    this.actionTracker.getSwingsInTick(),
                    this.attributeTracker.getSprintAttributeSpeed()
                )
            );
        }
    }
}
