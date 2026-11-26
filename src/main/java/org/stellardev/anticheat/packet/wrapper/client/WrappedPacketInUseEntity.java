package org.stellardev.anticheat.packet.wrapper.client;

import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.EnumWrappers.EntityUseAction;
import org.bukkit.entity.Entity;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;

public class WrappedPacketInUseEntity extends PacketWrapper {
    private EntityUseActionType action;
    private Entity target;
    private PacketEvent event;
    private Vector hitVec;

    @Override
    public void read(PacketEvent event, PacketContainer packet) {
        this.event = event;

        EntityUseAction useAction;
        try {
            useAction = packet.getEntityUseActions().read(0);
        } catch (Exception e) {
            return;
        }

        this.action = EntityUseActionType.values()[useAction.ordinal()];
        if (this.action == EntityUseActionType.INTERACT_AT) {
            this.hitVec = packet.getVectors().read(0);
        }
    }

    public Entity getTarget() {
        if (this.target == null) {
            if (this.event.getPacket().getIntegers().read(0) < 0) {
                return null;
            }

            this.target = this.event.getPacket().getEntityModifier(this.event).read(0);
        }

        return this.target;
    }

    public EntityUseActionType getAction() {
        return this.action;
    }

    public Vector getHitVec() {
        return this.hitVec;
    }
}
