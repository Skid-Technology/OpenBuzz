package org.stellardev.anticheat.check.impl.aimassist;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.AIM_ASSIST, subType = "E", maxVl = 50)
public class AimAssistE extends RotationCheck {
    private float lastDeltaYaw;
    private float lastDeltaPitch;

    public AimAssistE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 3 || this.movementTracker.isTeleporting();
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        float deltaPitch = Math.abs(update.getTo().getPitch() - update.getFrom().getPitch());
        float yawAccel = Math.abs(this.lastDeltaYaw - deltaYaw);
        float pitchAccel = Math.abs(this.lastDeltaPitch - deltaPitch);
        float yawJerk = Math.abs(yawAccel - deltaYaw);
        float pitchJerk = Math.abs(pitchAccel - deltaPitch);
        boolean highAccel = pitchAccel > 2.0F && yawAccel > 1.5F;
        boolean highJerk = pitchJerk > 1.5F || yawJerk > 1.5F;
        if (!exempt && deltaPitch > 0.001F && this.lastDeltaPitch > 0.001F && deltaPitch < 5.0F && this.lastDeltaPitch < 5.0F && highAccel && deltaYaw > 3.0F && this.lastDeltaYaw > 1.5F && highJerk) {
            double gcd = this.getGcd(deltaPitch, this.lastDeltaPitch);
            int sensitivity = (int)Math.ceil((Math.cbrt(gcd / 0.15 / 8.0) - 0.2) / 0.6);
            if (gcd < 0.0094F) {
                this.buffer = Math.min((Double)this.settings.getAimAssistEThreshold().getValue(), this.buffer + 1.0);
                if (this.buffer >= (Double)this.settings.getAimAssistEThreshold().getValue()) {
                    this.reduceDamage(
                        (Double)this.settings.getAimAssistEDamageMultiplier().getValue(), (Integer)this.settings.getAimAssistEDamageTicks().getValue()
                    );
                    this.fail(String.format("%.4f %s %s", gcd, pitchJerk, yawJerk));
                }
            } else {
                this.decreaseVl(0.005);
                this.decreaseBuffer(1.0);
            }
        } else {
            this.decreaseBuffer(0.01);
        }

        this.lastDeltaYaw = deltaYaw;
        this.lastDeltaPitch = deltaPitch;
    }
}
