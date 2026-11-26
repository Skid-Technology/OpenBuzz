package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "E2", punish = false)
public class AimAssistE2 extends RotationCheck {
    private float lastDeltaPitch;

    public AimAssistE2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 10 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        double gcd = this.getGcd(deltaPitch, this.lastDeltaPitch);
        if (!exempt && deltaYaw > 0.25 && deltaPitch > 0.05) {
            if (gcd < 0.0094F) {
                this.buffer = Math.min((Double)this.settings.getAimAssistE2Threshold().getValue(), this.buffer + 1.0);
                if (++this.buffer >= (Double)this.settings.getAimAssistE2Threshold().getValue()) {
                    this.reduceDamage(
                        (Double)this.settings.getAimAssistE2DamageMultiplier().getValue(), (Integer)this.settings.getAimAssistE2DamageTicks().getValue()
                    );
                }
            } else {
                this.decreaseBuffer(0.375);
            }
        }

        this.lastDeltaPitch = deltaPitch;
    }
}
