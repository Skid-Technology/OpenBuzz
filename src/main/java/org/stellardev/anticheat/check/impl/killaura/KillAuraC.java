package org.stellardev.anticheat.check.impl.killaura;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.RotationCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.KILL_AURA, subType = "C", maxVl = 10, buffer = -1.0)
public class KillAuraC extends RotationCheck {
    public KillAuraC(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.actionTracker.getLastAttackTicks() > 20 || this.movementTracker.isTeleporting(10);
        float pitch = update.getTo().getPitch();
        float deltaPitch = Math.abs(pitch - update.getFrom().getPitch());
        float deltaYaw = Math.abs(update.getTo().getYaw() - update.getFrom().getYaw());
        if (exempt || !(deltaPitch > 1.5F) && !(deltaYaw > 3.0F) || pitch != 0.0F && pitch % 0.01F != 0.0F) {
            this.decreaseVl(5.0E-4);
        } else {
            this.fail(String.format("T: %d pC: %.2f p: %.4f yC: %.2f", this.movementTracker.getTeleportTicks(), deltaPitch, pitch, deltaYaw));
        }
    }
}
