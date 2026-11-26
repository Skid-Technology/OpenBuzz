package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "A2", buffer = -1.0, maxVl = 20)
public class AimAssistA2 extends RotationCheck {
    private float lastRoundedDeltaYaw;

    public AimAssistA2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 200 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        if (!exempt && deltaYaw > 1.0F && Math.round(deltaYaw * 10.0F) * 0.1F == deltaYaw && Math.round(deltaYaw) != deltaYaw && deltaYaw % 1.5F != 0.0F) {
            if (deltaYaw == this.lastRoundedDeltaYaw) {
                this.fail("" + deltaYaw);
            }

            this.lastRoundedDeltaYaw = Math.round(deltaYaw * 10.0F) * 0.1F;
        } else {
            this.lastRoundedDeltaYaw = 0.0F;
            this.decreaseVl(8.0E-4);
        }
    }
}
