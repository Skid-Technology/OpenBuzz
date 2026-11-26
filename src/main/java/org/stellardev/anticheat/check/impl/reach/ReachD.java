package org.stellardev.anticheat.check.impl.reach;

import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckState;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.util.mc.BoundingBox;
import org.stellardev.anticheat.util.mc.CustomLocation;

@CheckInfo(type = CheckType.REACH, subType = "D", state = CheckState.EXPERIMENTAL)
public class ReachD extends PacketCheck {
    public ReachD(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            boolean exempt = this.movementTracker.isTeleporting(2)
                || !this.attributeTracker.isSurvivalOrAdventure()
                || this.movementTracker.isRecentlyInVehicle();
            if (!exempt && !blockPlace.isUseItem()) {
                double blockX = blockPlace.getPosition().getBlockX() + 0.5;
                double blockY = blockPlace.getPosition().getBlockY();
                double blockZ = blockPlace.getPosition().getBlockZ() + 0.5;
                CustomLocation blockLocation = new CustomLocation(blockX, blockY, blockZ);
                BoundingBox blockBox = new BoundingBox(blockLocation, 1.0, 0.0, 1.0);
                blockBox = blockBox.expand(0.0025, 0.0025, 0.0025);
                if (this.movementTracker.getPositionTicks() <= 3) {
                    blockBox = blockBox.expand(0.03, 0.03, 0.03);
                }

                CustomLocation location = this.movementTracker.getLocation();
                double deltaX = 0.0;
                double deltaY = 0.0;
                double deltaZ = 0.0;
                double eyeY = location.getY() + 1.8;
                if (location.getX() < blockBox.getMinX()) {
                    deltaX = this.abs(location.getX() - blockBox.getMinX());
                }

                if (location.getX() > blockBox.getMaxX()) {
                    deltaX = this.abs(location.getX() - blockBox.getMaxX());
                }

                if (eyeY < blockBox.getMinY()) {
                    deltaY = this.abs(eyeY - blockBox.getMinY());
                }

                if (eyeY > blockBox.getMaxY()) {
                    deltaY = this.abs(eyeY - blockBox.getMaxY());
                }

                if (location.getZ() < blockBox.getMinZ()) {
                    deltaZ = this.abs(location.getZ() - blockBox.getMinZ());
                }

                if (location.getZ() > blockBox.getMaxZ()) {
                    deltaZ = this.abs(location.getZ() - blockBox.getMaxZ());
                }

                double horizontalDistance = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
                double verticalDistance = deltaY;
                if (!(horizontalDistance > 4.0) && !(verticalDistance > 4.7)) {
                    this.decreaseVl(0.0125);
                } else {
                    this.fail(String.format("h: %.4f v: %.4f", horizontalDistance, verticalDistance));
                }
            }
        }
    }
}
