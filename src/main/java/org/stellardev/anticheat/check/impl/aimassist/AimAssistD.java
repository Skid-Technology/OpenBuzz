package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "D", maxVl = 20)
public class AimAssistD extends RotationCheck {
    private float lastDeltaYaw;

    public AimAssistD(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 50 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        if (!exempt && deltaYaw > 1.5F && deltaYaw != this.lastDeltaYaw && deltaPitch == 0.0F && this.abs(update.getTo().getPitch()) != 90.0F) {
            this.buffer = Math.min(30.0, this.buffer + 1.0);
            if (this.buffer >= 30.0) {
                this.fail(String.format("%.2f", deltaYaw));
            }
        } else {
            this.buffer = 0.0;
            this.decreaseVl(5.0E-4);
        }

        this.lastDeltaYaw = deltaYaw;
    }
}
