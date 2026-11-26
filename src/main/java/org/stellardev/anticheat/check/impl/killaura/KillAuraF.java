package org.stellardev.anticheat.check.impl.killaura;

import java.util.ArrayList;
import java.util.List;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;
import org.stellardev.anticheat.util.type.TrackedEntity;

@CheckInfo(type = CheckType.KILL_AURA, subType = "F", buffer = -1.0, state = CheckState.EXPERIMENTAL)
public class KillAuraF extends PositionCheck {
    private final List<Float> targetYawDiffSamples = new ArrayList<>();
    private final List<Float> deltaYawSamples = new ArrayList<>();
    private double correlationBuffer;
    private double pendingVl;
    private final int sampleSize = 100;
    private final double correlationThreshold = 0.375;

    public KillAuraF(PlayerData data) {
        super(data);
    }

    private float findClosestAngle(float target, float... candidates) {
        float closest = candidates[0];

        for (int i = 1; i < candidates.length; i++) {
            if (Math.abs(target - closest) > Math.abs(target - candidates[i])) {
                closest = candidates[i];
            }
        }

        return closest;
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 3 || this.movementTracker.isTeleporting(3);
        if (this.pendingVl > 0.0 && this.movementTracker.getTotalMoveTicks() % 600 == 0) {
            this.fail(this.pendingVl);
            this.pendingVl = 0.0;
        }

        if (!exempt) {
            int targetId = this.actionTracker.getLastTargetId();
            TrackedEntity trackedEntity = (TrackedEntity)this.entityTracker.getTrackedEntities().get(targetId);
            PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(targetId);
            if (trackedEntity == null || targetData == null) {
                return;
            }

            float yaw = update.getTo().getYaw();
            float deltaYaw = this.getAngleDistance(yaw, update.getFrom().getYaw());
            if (deltaYaw > 0.0F && deltaYaw < 45.0F) {
                CustomLocation currentLocation = this.movementTracker.getLocation();
                CustomLocation lastPosCurrentRot = this.movementTracker.getLastLocation().withRotation(currentLocation);
                CustomLocation currentPosLastRot = currentLocation.withRotation(this.movementTracker.getLastLocation());
                float closestYawDiff = this.findClosestAngle(
                    deltaYaw,
                    this.getYawDifference(currentPosLastRot, trackedEntity.getCenterLocation()),
                    this.getYawDifference(lastPosCurrentRot, trackedEntity.getCenterLocation()),
                    this.getYawDifference(currentLocation, trackedEntity.getCenterLocation())
                );
                this.deltaYawSamples.add(deltaYaw);
                this.targetYawDiffSamples.add(closestYawDiff);
                if (this.deltaYawSamples.size() >= 100 && this.targetYawDiffSamples.size() >= 100) {
                    float correlation = this.getCorrelationSquared(this.targetYawDiffSamples, this.deltaYawSamples, 100);
                    if (correlation >= 0.375) {
                        if (++this.correlationBuffer >= 3.0) {
                            this.pendingVl++;
                            this.correlationBuffer = 3.0;
                        }
                    } else {
                        if (this.pendingVl > 0.0) {
                            this.pendingVl = Math.max(0.0, this.pendingVl - 0.1);
                        } else {
                            this.decreaseVl(0.1);
                        }

                        this.correlationBuffer = Math.max(0.0, this.correlationBuffer - 0.25);
                    }

                    this.deltaYawSamples.clear();
                    this.targetYawDiffSamples.clear();
                }
            }
        }
    }
}
