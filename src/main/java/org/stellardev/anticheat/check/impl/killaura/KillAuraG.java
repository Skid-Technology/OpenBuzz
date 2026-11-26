package org.stellardev.anticheat.check.impl.killaura;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;
import org.stellardev.anticheat.util.mc.CustomLocation;

@CheckInfo(type = CheckType.KILL_AURA, subType = "G", state = CheckState.EXPERIMENTAL)
public class KillAuraG extends PacketCheck {
    private boolean swung;
    private int ticksSinceAttack;
    private int lastAttackDelay;

    public KillAuraG(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInUseEntity) {
            this.lastAttackDelay = this.ticksSinceAttack;
            this.ticksSinceAttack = 0;
            this.swung = false;
        } else if (packet instanceof WrappedPacketInBlockPlace) {
            this.swung = false;
        } else if (packet instanceof WrappedPacketInArmAnimation) {
            if (this.swung) {
                this.buffer = 0.0;
                this.decreaseVl(0.01);
            }

            this.swung = true;
        } else if (packet instanceof WrappedPacketInFlying) {
            if (!this.swung && !this.actionTracker.isDigging()) {
                if (this.actionTracker.getLastAttackTicks() <= 1) {
                    CustomLocation location = this.movementTracker.getLocation();
                    CustomLocation lastLocation = this.movementTracker.getLastLocation();
                    float deltaPitch = this.abs(location.getPitch() - lastLocation.getPitch());
                    float deltaYaw = this.getAngleDistance(location.getYaw(), lastLocation.getYaw());
                    double deltaXZ = this.hypot(location.getX() - lastLocation.getX(), location.getZ() - lastLocation.getZ());
                    boolean takingVelocity = this.movementTracker.getVelocityData().getTicks() <= 50 && this.movementTracker.getVelocityData().getHorizontal() >= 0.2;
                    boolean validCombat = this.lastAttackDelay <= 5 && takingVelocity && deltaXZ >= 0.1 && (deltaYaw >= 2.75 || deltaPitch >= 4.5);
                    if (validCombat && ++this.buffer >= 50.0) {
                        this.fail();
                        this.buffer = 0.0;
                    }
                }
            } else {
                this.swung = false;
                this.buffer = 0.0;
                this.decreaseVl(0.01);
            }

            this.ticksSinceAttack++;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getProtocolVersion() <= 47;
    }
}
