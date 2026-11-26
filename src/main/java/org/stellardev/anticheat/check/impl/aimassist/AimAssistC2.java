package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "C2", maxVl = 20)
public class AimAssistC2 extends RotationCheck {
    private float lastDeltaPitch;

    public AimAssistC2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 20 || this.movementTracker.isTeleporting();
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        if (!exempt && deltaPitch > 2.5F && deltaPitch == this.lastDeltaPitch) {
            this.buffer = Math.min(10.0, this.buffer + 1.0);
            if (this.buffer >= 10.0) {
                this.fail(String.format("%.2f", deltaPitch));
            }
        } else {
            this.decreaseBuffer(0.5);
            this.decreaseVl(0.001);
        }

        this.lastDeltaPitch = deltaPitch;
    }
}
