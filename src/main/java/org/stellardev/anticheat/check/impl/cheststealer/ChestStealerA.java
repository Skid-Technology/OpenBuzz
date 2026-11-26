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

@CheckInfo(type = CheckType.CHEST_STEALER, subType = "A", state = CheckState.EXPERIMENTAL)
public class ChestStealerA extends PacketCheck {
    private int ticksSinceOpen;
    private int openWindowId = -1;
    private boolean clicked;

    public ChestStealerA(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInFlying) {
            this.ticksSinceOpen++;
        } else if (packet instanceof WrappedPacketOutOpenWindow) {
            WrappedPacketOutOpenWindow openWindow = (WrappedPacketOutOpenWindow)packet;
            this.data.sendTransaction(transaction -> {
                this.ticksSinceOpen = 0;
                this.openWindowId = openWindow.getWindowId();
            });
        } else if (packet instanceof WrappedPacketInCloseWindow) {
            WrappedPacketInCloseWindow closeWindow = (WrappedPacketInCloseWindow)packet;
            if (closeWindow.getWindowId() == this.openWindowId) {
                if (this.ticksSinceOpen <= 1 && this.connectionTracker.getPing() >= 25L) {
                    if (++this.buffer >= 4.0) {
                        this.fail();
                    }
                } else if (!this.clicked) {
                    this.buffer = 0.0;
                }
            } else if (this.clicked) {
                this.buffer = 0.0;
            }

            this.openWindowId = -1;
            this.clicked = false;
        } else if (packet instanceof WrappedPacketInWindowClick) {
            this.clicked = true;
        }
    }
}
