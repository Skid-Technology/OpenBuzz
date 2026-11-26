package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "B", buffer = -3.0, maxVl = 10)
public class AimAssistB extends RotationCheck {
    public AimAssistB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 50 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        if (!exempt && deltaYaw > 1.5F && deltaYaw == deltaPitch) {
            this.fail(String.format("%.3f", deltaYaw));
        } else {
            this.decreaseVl(0.02);
        }
    }
}
