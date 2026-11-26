package org.stellardev.anticheat.check.impl.scaffold;

import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInHeldItemSlot;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "C", buffer = -1.0, maxVl = 3)
public class ScaffoldC extends PacketCheck {
    private int lastSlot = -1;

    public ScaffoldC(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInHeldItemSlot) {
            int slot = ((WrappedPacketInHeldItemSlot)packet).getSlot();
            if (slot == this.lastSlot && !this.attributeTracker.isSlotChanging()) {
                this.fail("" + slot);
            } else {
                this.decreaseVl(0.05);
            }

            this.lastSlot = slot;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_8);
    }
}
