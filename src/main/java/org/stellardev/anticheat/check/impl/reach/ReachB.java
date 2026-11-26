package org.stellardev.anticheat.check.impl.reach;

import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;

@CheckInfo(type = CheckType.REACH, subType = "B", maxVl = 1)
public class ReachB extends PacketCheck {
    public ReachB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInUseEntity) {
            WrappedPacketInUseEntity useEntity = (WrappedPacketInUseEntity)packet;
            if (useEntity.getAction() != EntityUseActionType.INTERACT_AT) {
                return;
            }

            if (!(useEntity.getTarget() instanceof Player)) {
                return;
            }

            Vector hitVec = useEntity.getHitVec();
            double hitX = this.abs(hitVec.getX());
            double hitY = hitVec.getY();
            double hitZ = this.abs(hitVec.getZ());
            if (hitX > 0.4005 || hitZ > 0.4005 || hitY > 1.905 || hitY < -0.105) {
                this.fail(String.format("%.3f %.3f %.3f", hitX, hitY, hitZ));
            }
        }
    }
}
