package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "G", maxVl = 5)
public class AimAssistG extends RotationCheck {
    private float lastDeltaYaw;
    private float lastDeltaPitch;

    public AimAssistG(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 200 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        float yawAccel = Math.abs(this.lastDeltaYaw - deltaYaw);
        float pitchAccel = Math.abs(this.lastDeltaPitch - deltaPitch);
        float yawJerk = Math.abs(yawAccel - deltaYaw);
        float pitchJerk = Math.abs(pitchAccel - deltaPitch);
        boolean highAccel = pitchAccel > 1.0F && yawAccel > 1.0F;
        boolean highJerk = pitchJerk > 1.0F || yawJerk > 1.0F;
        if (!exempt && deltaPitch > 0.001F && deltaPitch < 0.0094F && this.lastDeltaPitch > 0.001F && this.lastDeltaPitch < 10.0F && highAccel && deltaYaw > 3.0F && this.lastDeltaYaw > 1.5F && highJerk) {
            this.fail(String.format("%.4f", deltaPitch));
        } else {
            this.decreaseVl(1.0E-4);
        }

        this.lastDeltaYaw = deltaYaw;
        this.lastDeltaPitch = deltaPitch;
    }
}
