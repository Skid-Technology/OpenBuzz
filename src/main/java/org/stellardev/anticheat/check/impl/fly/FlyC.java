package org.stellardev.anticheat.check.impl.fly;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.TaskUtil;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.FLY, subType = "C", buffer = -2.0, maxVl = 8)
public class FlyC extends PositionCheck {
    public FlyC(PlayerData data) {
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
        double deltaY = update.getDeltaY();
        double jumpMotion = 0.42F + update.getJumpAmplifier() * 0.1F;
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 20
            || this.movementTracker.getVelocityData().isPending() && this.movementTracker.getVelocityData().matchesVertical(deltaY)
            || this.movementTracker.isTeleporting(2)
            || deltaY <= jumpMotion && this.movementTracker.getUnderBlockTicks() <= 10
            || this.movementTracker.getLiquidTicks() <= 10
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getWebTicks() <= 10
            || this.movementTracker.getClimbableTicks() <= 10
            || this.movementTracker.getSlimeTicks() <= 10
            || this.movementTracker.isRecentlyFlying()
            || from.getY() % 0.015625 == 0.0 && to.getY() % 0.015625 == 0.0 && this.movementTracker.getHalfBlockTicks() <= 10 && deltaY <= 0.6
            || this.movementTracker.getExplosionVelocity().isActive();
        if (this.movementTracker.getUnderBlockTicks() <= 10) {
            this.buffer = 0.0;
        }

        double maxDiff = from.getY() % 0.015625 != 0.0 && this.movementTracker.getPositionTicks() <= 3 ? 0.03 : 1.0E-15;
        double diff = this.abs(deltaY - jumpMotion);
        if (!exempt && !to.isOnGround() && from.isOnGround() && deltaY >= 0.0 && diff > maxDiff) {
            TaskUtil.runSync(
                () -> {
                    if (!this.movementTracker.isNearBoat()) {
                        if (deltaY > jumpMotion - maxDiff) {
                            double bufferIncrement = 1.0;
                            if (deltaY % 0.015625 == 0.0) {
                                bufferIncrement = 0.5;
                            }

                            this.buffer = Math.min((Double)this.settings.getFlyCCancelVl().getValue(), this.buffer + bufferIncrement);
                            if (this.buffer >= (Double)this.settings.getFlyCCancelVl().getValue()) {
                                if (this.actionTracker.getSlimePlaceTicks() >= 5) {
                                    this.fail(
                                        String.format(
                                            "%.3f %.3f %d",
                                            deltaY,
                                            this.movementTracker.getVelocityData().getY(),
                                            this.movementTracker.getVelocityData().getTicks()
                                        )
                                    );
                                }

                                this.setback();
                            } else if (deltaY > jumpMotion) {
                                this.setback();
                            }
                        } else {
                            double scaledIncrement = Math.max(1.0, diff * 50.0);
                            this.buffer = Math.min((Double)this.settings.getFlyCCancelVl().getValue(), this.buffer + Math.min(1.9, scaledIncrement));
                            if (this.buffer >= (Double)this.settings.getFlyCCancelVl().getValue()) {
                                this.setback(
                                    String.format(
                                        "%.3f %.3f %d",
                                        deltaY,
                                        this.movementTracker.getVelocityData().getY(),
                                        this.movementTracker.getVelocityData().getTicks()
                                    )
                                );
                            }
                        }
                    }

                    this.debug(
                        String.format(
                            "deltaY: %.4f diff: %.4f maxDiff: %.2f posY: %.2f std: %d tp: %d kbTicks: %d above: %d maybeAbove: %d kbY: %.2f pending: %b",
                            deltaY,
                            diff,
                            maxDiff,
                            to.getY(),
                            this.movementTracker.getPositionTicks(),
                            this.movementTracker.getTeleportTicks(),
                            this.movementTracker.getVelocityData().getTicks(),
                            this.movementTracker.getHeadCollisionTicks(),
                            this.movementTracker.getUnderBlockTicks(),
                            this.movementTracker.getVelocityData().getY(),
                            this.movementTracker.getVelocityData().isPending()
                        )
                    );
                }
            );
        } else if (this.movementTracker.isOnGround() || (Boolean)this.settings.getFlyCDecayInAir().getValue()) {
            this.decreaseBoth(0.025);
        }
    }
}
