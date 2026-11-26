package org.stellardev.anticheat.check.impl.autoclicker;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.AUTO_CLICKER, subType = "L", maxVl = 8)
public class AutoClickerL extends PacketCheck {
    private final List<Integer> samples = new ArrayList<>(20);
    private Vector lastAbortedPosition;
    private int ticksSinceLastDig;

    public AutoClickerL(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockDig) {
            switch (((WrappedPacketInBlockDig)packet).getAction()) {
                case START_DESTROY_BLOCK:
                    if (this.lastAbortedPosition != null && this.lastAbortedPosition.equals(((WrappedPacketInBlockDig)packet).getPosition())) {
                        this.samples.add(this.ticksSinceLastDig);
                        if (this.samples.size() == 20) {
                            double stdDev = this.getStandardDeviation(this.samples);
                            if (stdDev < 0.45 && ++this.vl > 3.0) {
                                this.fail(String.format("%.3f", stdDev));
                            } else {
                                this.decreaseVl(0.5);
                            }

                            this.samples.clear();
                        }
                    }

                    this.ticksSinceLastDig = 0;
                    break;
                case ABORT_DESTROY_BLOCK:
                    this.lastAbortedPosition = ((WrappedPacketInBlockDig)packet).getPosition();
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceLastDig++;
        }
    }
}
