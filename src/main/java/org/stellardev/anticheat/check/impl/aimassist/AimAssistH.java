package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "H", maxVl = 20)
public class AimAssistH extends RotationCheck {
    private float lastDeltaPitch;

    public AimAssistH(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 10 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        double gcd = this.getGcd(deltaPitch, this.lastDeltaPitch);
        if (!exempt && deltaYaw > 1.0F && deltaPitch > 0.5 && deltaPitch < 15.0F) {
            if (gcd > 0.615) {
                this.buffer = Math.min(20.0, this.buffer + 1.0);
                if (this.buffer >= 25.0) {
                    this.fail(String.format("%.4f", gcd));
                }
            } else {
                this.decreaseBuffer(1.25);
            }
        }

        this.lastDeltaPitch = deltaPitch;
    }
}
