package org.stellardev.anticheat.check.type;

import java.util.function.Predicate;
import org.stellardev.anticheat.ServerVersion;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

public abstract class MissingPacketCheck extends PacketCheck {
    private boolean triggered;
    private final Predicate<PacketWrapper> flagPredicate;
    private final Predicate<PacketWrapper> triggerPredicate;

    public MissingPacketCheck(PlayerData data, Predicate<PacketWrapper> flagPredicate, Predicate<PacketWrapper> triggerPredicate) {
        super(data);
        this.flagPredicate = flagPredicate;
        this.triggerPredicate = triggerPredicate;
        this.maxVl = 3;
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (this.flagPredicate.test(packet)) {
            if (this.triggered) {
                return;
            }

            this.fail();
        } else if (this.triggerPredicate.test(packet)) {
            this.triggered = true;
        } else if (packet instanceof WrappedPacketInFlying) {
            this.triggered = false;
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
