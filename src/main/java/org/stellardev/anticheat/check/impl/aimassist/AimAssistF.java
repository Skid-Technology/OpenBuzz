package org.stellardev.anticheat.check.impl.aimassist;

import java.util.concurrent.atomic.AtomicBoolean;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.EntityHistory;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "F", buffer = -1.0, maxVl = 5)
public class AimAssistF extends RotationCheck {
    public AimAssistF(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 20 || this.movementTracker.isTeleporting(3);
        int targetId = this.actionTracker.getLastTargetId();
        EntityHistory history = (EntityHistory)this.entityTracker.getEntityHistories().get(targetId);
        if (!exempt && history != null) {
            CustomLocation location = this.movementTracker.getLocation();
            AtomicBoolean flagged = new AtomicBoolean(false);
            float yaw = update.getTo().getYaw();
            float deltaYaw = Math.abs(yaw - update.getFrom().getYaw());
            if (deltaYaw > 0.25) {
                history.getInterpolatedLocations().forEach(pastLocation -> {
                    double deltaX = pastLocation.getX() - location.getX();
                    double deltaZ = pastLocation.getZ() - location.getZ();
                    float targetYaw = (float)(Math.toDegrees(Math.atan2(deltaZ, deltaX)) - 90.0);
                    if (this.getAngleDistance(targetYaw, yaw) == 0.0F) {
                        flagged.set(true);
                        this.fail();
                    }
                });
            }

            if (!flagged.get()) {
                this.decreaseVl(0.001);
            }
        }
    }
}
