package org.stellardev.anticheat.check.impl.scaffold;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "B", maxVl = 1)
public class ScaffoldB extends PacketCheck {
    public ScaffoldB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (!blockPlace.isUseItem()) {
                float facingX = blockPlace.getFacingX();
                float facingY = blockPlace.getFacingY();
                float facingZ = blockPlace.getFacingZ();
                if (!this.isValidFaceOffset(facingX) || !this.isValidFaceOffset(facingY) || !this.isValidFaceOffset(facingZ)) {
                    this.fail(facingX + " " + facingY + " " + facingZ);
                }
            }
        }
    }

    private boolean isValidFaceOffset(float offset) {
        return offset >= 0.0F && offset <= 1.0F;
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : !(Boolean)this.settings.getPrinterMode().getValue();
    }
}
