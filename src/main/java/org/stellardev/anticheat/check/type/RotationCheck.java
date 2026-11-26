package org.stellardev.anticheat.check.type;

import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

public abstract class RotationCheck extends Check<MovementUpdate> {
    public RotationCheck(PlayerData data) {
        super(data, 3);
    }

    @Override
    public abstract void handle(MovementUpdate update, long timestamp);
}
