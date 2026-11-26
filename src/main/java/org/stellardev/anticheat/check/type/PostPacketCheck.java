package org.stellardev.anticheat.check.type;

import java.util.function.Predicate;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

public abstract class PostPacketCheck extends PacketCheck {
    private final Predicate<PacketWrapper> packetPredicate;
    private boolean sent;

    public PostPacketCheck(PlayerData data, Predicate<PacketWrapper> packetPredicate) {
        super(data);
        this.packetPredicate = packetPredicate;
        this.baseBuffer = -2.0;
        this.maxVl = 10;
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (this.packetPredicate.test(packet)) {
            if (timestamp - this.movementTracker.getLocation().getTimestamp() < 2L) {
                this.sent = true;
            } else {
                this.decreaseVl(1.0);
            }
        } else if (packet instanceof WrappedPacketInFlying && this.sent) {
            long delta = timestamp - this.movementTracker.getLastLocation().getTimestamp();
            if (delta > 40L && delta < 60L && !this.movementTracker.isTeleporting(2)) {
                this.fail("T " + delta);
            } else {
                this.decreaseVl(2.0);
            }

            this.sent = false;
        }
    }
}
