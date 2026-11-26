package org.stellardev.anticheat.check.impl.scaffold;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.event.block.BlockPlaceEvent;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;

@CheckInfo(type = CheckType.SCAFFOLD, subType = "D", buffer = -1.0, maxVl = 20)
public class ScaffoldD extends PacketCheck {
    private double placeScore;
    private int useItemPackets;
    private int lastFace;
    private Block lastBlock;
    private Block lastLastBlock;
    private boolean faceChanged;

    public ScaffoldD(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (packet instanceof WrappedPacketInBlockPlace) {
            WrappedPacketInBlockPlace blockPlace = (WrappedPacketInBlockPlace)packet;
            if (blockPlace.getFace() == 255) {
                this.useItemPackets++;
            } else {
                if (blockPlace.getFace() != this.lastFace) {
                    this.faceChanged = true;
                }

                this.lastFace = blockPlace.getFace();
            }
        } else if (packet instanceof WrappedPacketInFlying) {
            this.placeScore = Math.max(this.placeScore - (Double)this.settings.getScaffoldDDecay().getValue(), 0.0);
        }
    }

    public void handleBlockPlace(BlockPlaceEvent event) {
        if (!event.isCancelled()) {
            Block placedBlock = event.getBlock();
            Block againstBlock = event.getBlockAgainst();
            if (this.lastBlock != null && this.lastLastBlock != null) {
                Location againstLocation = againstBlock.getLocation();
                Location lastLocation = this.lastBlock.getLocation();
                Location lastLastLocation = this.lastLastBlock.getLocation();
                boolean placedAgainstRecent = againstLocation.getX() == lastLocation.getX()
                        && againstLocation.getY() == lastLocation.getY()
                        && againstLocation.getZ() == lastLocation.getZ()
                    || againstLocation.getX() == lastLastLocation.getX()
                        && againstLocation.getY() == lastLastLocation.getY()
                        && againstLocation.getZ() == lastLastLocation.getZ();
                if (placedAgainstRecent
                    && placedBlock.getY() == againstBlock.getY()
                    && placedBlock.getY() + 0.925 <= this.movementTracker.getLocation().getY()
                    && (placedBlock.getX() != againstBlock.getX() || placedBlock.getZ() != againstBlock.getZ())) {
                    boolean sneaking = this.actionTracker.isSneaking() || this.actionTracker.getSneakToggleTicks() <= 3;
                    boolean onGround = this.movementTracker.getLocation().isOnGround() && this.movementTracker.getLastLocation().isOnGround();
                    boolean fastBridge = !sneaking && this.useItemPackets == 0 && onGround;
                    double rotationDelta = this.getAngleDistance(this.movementTracker.getLocation().getYaw(), this.movementTracker.getLastLocation().getYaw())
                        + Math.abs(this.movementTracker.getLocation().getPitch() - this.movementTracker.getLastLocation().getPitch());
                    double increment = 0.0;
                    if (fastBridge) {
                        increment = 1.375;
                    } else if (this.useItemPackets <= 0 || !sneaking && onGround) {
                        if (sneaking) {
                            increment = 1.0;
                        } else {
                            increment = this.useItemPackets > 0 ? 1.05 : 1.25;
                        }
                    } else {
                        increment = 0.75;
                    }

                    if (rotationDelta > 25.0) {
                        increment *= 1.5;
                    }

                    if (this.faceChanged) {
                        increment *= 0.7;
                        this.faceChanged = false;
                    }

                    double maxScore = 12.0;
                    this.placeScore = Math.min(this.placeScore + increment, maxScore);
                    if (this.placeScore >= maxScore) {
                        this.fail();
                        if ((Boolean)this.settings.getScaffoldDCancelPlacement().getValue()) {
                            event.setCancelled(true);
                        }
                    } else {
                        this.decreaseVl(0.05);
                    }

                    this.useItemPackets = 0;
                }
            }

            this.lastLastBlock = this.lastBlock;
            this.lastBlock = placedBlock;
        }
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : !(Boolean)this.settings.getPrinterMode().getValue();
    }
}
