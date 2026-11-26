package org.stellardev.anticheat.check.impl.killaura;

import org.bukkit.entity.Entity;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.KILL_AURA, subType = "D", maxVl = 2)
public class KillAuraD extends PacketCheck {
    private int lastTargetId = -1;
    private boolean attacked;

    public KillAuraD(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInUseEntity) {
            WrappedPacketInUseEntity useEntity = (WrappedPacketInUseEntity)packet;
            Entity target = useEntity.getTarget();
            if (target == null) {
                return;
            }

            int entityId = target.getEntityId();
            if (this.attacked && entityId != this.lastTargetId) {
                this.fail();
            } else {
                this.decreaseVl(0.01);
            }

            this.lastTargetId = entityId;
            this.attacked = true;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.attacked = false;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
