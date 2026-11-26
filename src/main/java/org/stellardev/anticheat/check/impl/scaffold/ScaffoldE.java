package org.stellardev.anticheat.check.impl.scaffold;

import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.util.mc.BlockDirection;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "E")
public class ScaffoldE extends PacketCheck {
    private final double maxAngle = Math.toRadians(90.0);
    private WrappedPacketInBlockPlace pendingPlace = null;

    public ScaffoldE(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (!blockPlace.isUseItem()) {
                this.pendingPlace = blockPlace;
            }
        } else if (packet instanceof WrappedPacketInFlying && this.pendingPlace != null) {
            BlockDirection direction = this.fromFaceId(this.pendingPlace.getFace());
            if (direction != null) {
                direction = direction.getOppositeFace();
                double blockX = this.pendingPlace.getPosition().getBlockX() + 0.5;
                double blockY = this.pendingPlace.getPosition().getBlockY();
                double blockZ = this.pendingPlace.getPosition().getBlockZ() + 0.5;
                double deltaXZ = this.hypot(blockX - this.movementTracker.getLastLocation().getX(), blockZ - this.movementTracker.getLastLocation().getZ());
                double deltaY = blockY - this.movementTracker.getLastLocation().getY();
                Vector faceVector = new Vector(direction.getModX(), direction.getModY(), direction.getModZ());
                float lastAngle = this.movementTracker.getLastLocation().getDirectionWithPitchOffset(-0.001F).angle(faceVector);
                float currentAngle = this.movementTracker.getLocation().getDirectionWithPitchOffset(-0.001F).angle(faceVector);
                boolean outsideBlock = deltaXZ > 0.625 || this.abs(deltaY) >= 2.0 && deltaY != 1.0 || deltaY <= -0.75;
                if (outsideBlock && lastAngle > this.maxAngle && currentAngle > this.maxAngle) {
                    this.fail(String.format("A: %.2f dXZ: %.2f dY: %.2f", currentAngle, deltaXZ, deltaY));
                } else {
                    this.decreaseVl(0.005);
                }
            }

            this.pendingPlace = null;
        }
    }

    private BlockDirection fromFaceId(int faceId) {
        switch (faceId) {
            case 0:
                return BlockDirection.DOWN;
            case 1:
                return BlockDirection.UP;
            case 2:
                return BlockDirection.NORTH;
            case 3:
                return BlockDirection.SOUTH;
            case 4:
                return BlockDirection.WEST;
            case 5:
                return BlockDirection.EAST;
            default:
                return BlockDirection.UNKNOWN;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : !(Boolean)this.settings.getPrinterMode().getValue();
    }
}
