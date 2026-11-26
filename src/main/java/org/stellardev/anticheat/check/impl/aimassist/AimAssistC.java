package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "C", maxVl = 20)
public class AimAssistC extends RotationCheck {
    private float lastDeltaYaw;

    public AimAssistC(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 50 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        if (!exempt && deltaYaw > 2.5F && deltaYaw == this.lastDeltaYaw) {
            this.buffer = Math.min(10.0, this.buffer + 1.0);
            if (this.buffer >= 10.0) {
                this.fail(String.format("%.2f", deltaYaw));
            }
        } else {
            this.decreaseBuffer(2.0);
            this.decreaseVl(0.001);
        }

        this.lastDeltaYaw = deltaYaw;
    }
}
