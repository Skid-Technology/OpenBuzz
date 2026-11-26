package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.wrappers.BlockPosition;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInBlockDig extends PacketWrapper {
    private Vector position;
    private BlockFaceDirection direction;
    private PlayerDigAction action;

    @Override
    public void read(PacketEvent event, PacketContainer container) {
        if (LEGACY_1_7) {
            StructureModifier<Integer> integers = container.getIntegers();
            this.position = new Vector(integers.read(0), integers.read(1), integers.read(2));
            this.direction = BlockFaceDirection.values()[integers.read(3) % BlockFaceDirection.values().length];
            this.action = PlayerDigAction.values()[integers.read(4)];
        } else {
            BlockPosition blockPosition = container.getBlockPositionModifier().read(0);
            this.position = new Vector(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
            this.direction = BlockFaceDirection.values()[((Enum<?>)container.getModifier().readSafely(1)).ordinal()];
            this.action = PlayerDigAction.values()[container.getPlayerDigTypes().read(0).ordinal()];
        }
    }

    public Vector getPosition() {
        return this.position;
    }

    public BlockFaceDirection getDirection() {
        return this.direction;
    }

    public PlayerDigAction getAction() {
        return this.action;
    }
}
