package org.stellardev.anticheat.check.type;

import org.bukkit.event.block.BlockPlaceEvent;
import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.data.PlayerData;

public abstract class BlockPlaceCheck extends Check<BlockPlaceEvent> {
    public BlockPlaceCheck(PlayerData data) {
        super(data, 4);
    }

    @Override
    public abstract void handle(BlockPlaceEvent event, long timestamp);
}
