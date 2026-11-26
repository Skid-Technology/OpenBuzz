package org.stellardev.anticheat.check.type;

import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

public abstract class PositionCheck extends Check<MovementUpdate> {
    public PositionCheck(PlayerData data) {
        super(data, 1);
    }

    @Override
    public abstract void handle(MovementUpdate update, long timestamp);
}
