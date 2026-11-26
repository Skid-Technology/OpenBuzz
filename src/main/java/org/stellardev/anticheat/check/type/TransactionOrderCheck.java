package org.stellardev.anticheat.check.type;

import java.util.function.Predicate;
import org.stellardev.anticheat.ServerVersion;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInTransaction;

public abstract class TransactionOrderCheck extends PacketCheck {
    private final Predicate<PacketWrapper> packetPredicate;
    private boolean sent;

    public TransactionOrderCheck(PlayerData data, Predicate<PacketWrapper> packetPredicate) {
        super(data);
        this.packetPredicate = packetPredicate;
        this.baseBuffer = -2.0;
        this.maxVl = 8;
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInTransaction) {
            if (!this.sent || !this.attributeTracker.isSurvivalOrAdventure()) {
                return;
            }

            this.fail("T: " + this.movementTracker.getTotalMoveTicks());
        } else if (this.packetPredicate.test(packet)) {
            this.sent = true;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.sent = false;
            this.decreaseVl(this.movementTracker.isTeleporting() ? 2.0 : 0.15);
        }
    }

    @Override
    public boolean canRegister() {
        if (this.data == null) {
            return true;
        }

        int protocol = this.data.getProtocolVersion();
        return this.serverVersion.isBelowOrEqual(ServerVersion.v1_8_R3) && (protocol == 5 || protocol == 47);
    }
}
