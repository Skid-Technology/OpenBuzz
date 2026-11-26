package org.stellardev.anticheat.check.type;

import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

public abstract class MotionCheck extends Check<MovementUpdate> {
    public MotionCheck(PlayerData data) {
        super(data, 2);
    }

    @Override
    public abstract void handle(MovementUpdate update, long timestamp);
}
