package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.reflect.StructureModifier;
import com.comphenix.protocol.utility.MinecraftVersion;
import com.comphenix.protocol.wrappers.BlockPosition;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInBlockPlace extends PacketWrapper {
    private Vector position;
    private int face;
    private ItemStack itemStack;
    private float facingX;
    private float facingY;
    private float facingZ;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        if (LEGACY_1_7) {
            StructureModifier<Integer> integers = packet.getIntegers();
            this.position = new Vector(integers.read(0), integers.read(1), integers.read(2));
            this.face = packet.getIntegers().read(3);
        } else {
            if (this.minecraftVersion.isAtLeast(MinecraftVersion.COMBAT_UPDATE)) {
                return;
            }

            this.face = packet.getIntegers().read(0);
            BlockPosition blockPosition = packet.getBlockPositionModifier().read(0);
            this.position = new Vector(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ());
        }

        this.itemStack = packet.getItemModifier().read(0);
        StructureModifier<Float> floats = packet.getFloat();
        this.facingX = floats.read(0);
        this.facingY = floats.read(1);
        this.facingZ = floats.read(2);
    }

    public boolean isUseItem() {
        return this.face == 255;
    }

    public Vector getPosition() {
        return this.position;
    }

    public int getFace() {
        return this.face;
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    public float getFacingX() {
        return this.facingX;
    }

    public float getFacingY() {
        return this.facingY;
    }

    public float getFacingZ() {
        return this.facingZ;
    }
}
