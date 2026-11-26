package org.stellardev.anticheat.check.impl.cheststealer;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInCloseWindow;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInWindowClick;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutOpenWindow;

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "A2", state = CheckState.EXPERIMENTAL)
public class ChestStealerA2 extends PacketCheck {
    private int ticksSinceClick;
    private int openWindowId = -1;
    private boolean clicked;

    public ChestStealerA2(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceClick++;
        } else if (packet instanceof WrappedPacketOutOpenWindow) {
            WrappedPacketOutOpenWindow openWindow = (WrappedPacketOutOpenWindow)packet;
            this.data.sendTransaction(transaction -> this.openWindowId = openWindow.getWindowId());
        } else if (packet instanceof WrappedPacketInCloseWindow) {
            WrappedPacketInCloseWindow closeWindow = (WrappedPacketInCloseWindow)packet;
            if (closeWindow.getWindowId() == this.openWindowId && this.clicked && this.ticksSinceClick <= 1) {
                if (++this.buffer >= 5.0) {
                    this.fail(String.format("D: %d", this.ticksSinceClick));
                }
            } else {
                this.buffer = 0.0;
            }

            this.openWindowId = -1;
            this.clicked = false;
        } else if (packet instanceof WrappedPacketInWindowClick) {
            this.clicked = true;
            this.ticksSinceClick = 0;
        }
    }
}
