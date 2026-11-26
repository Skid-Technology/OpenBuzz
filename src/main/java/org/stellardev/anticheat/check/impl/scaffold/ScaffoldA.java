package org.stellardev.anticheat.check.impl.scaffold;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PostPacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "A", maxVl = 20)
public class ScaffoldA extends PostPacketCheck {
    public ScaffoldA(PlayerData data) {
        super(data, packet -> packet instanceof WrappedPacketInBlockPlace);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : !(Boolean)this.settings.getPrinterMode().getValue();
    }
}
