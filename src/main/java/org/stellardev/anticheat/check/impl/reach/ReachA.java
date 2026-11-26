package org.stellardev.anticheat.check.impl.reach;

import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PacketCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;
import org.stellardev.anticheat.util.math.FastMath;
import org.stellardev.anticheat.util.mc.AxisAlignedBB;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.mc.Vec3;
import org.stellardev.anticheat.util.type.TrackedEntity;

@CheckInfo(type = CheckType.REACH, subType = "A", maxVl = 8, buffer = -1.0)
public class ReachA extends PacketCheck {
    private AxisAlignedBB targetBox;
    private TrackedEntity targetEntity;

    public ReachA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_16);
    }

    @Override
    public void handle(PacketWrapper packet, long timestamp) {
        if (!(packet instanceof WrappedPacketInUseEntity)) {
            if (packet instanceof WrappedPacketInFlying && this.targetBox != null) {
                CustomLocation location = this.movementTracker.getLocation();
                CustomLocation lastLocation = this.movementTracker.getLastLocation();
                Double minDistance = null;
                float[] eyeHeights = new float[]{1.62F, 1.54F};
                if (this.data.getClientVersion().isAboveOrEqual(ClientVersion.v1_9)) {
                    eyeHeights = new float[]{1.62F, 1.54F, 0.4F, 1.27F};
                }

                for (int i = 0; i <= 1; i++) {
                    boolean useCurrentRotation = i == 1;
                    float yaw = useCurrentRotation ? location.getYaw() : lastLocation.getYaw();
                    float pitch = useCurrentRotation ? location.getPitch() : lastLocation.getPitch();

                    for (float eyeHeight : eyeHeights) {
                        Vec3 eyePosition = new Vec3(lastLocation.getX(), lastLocation.getY() + eyeHeight, lastLocation.getZ());
                        Vec3 lookVector = getLookVector(yaw, pitch);
                        Vec3 reachEnd = eyePosition.add(lookVector.x * 6.0, lookVector.y * 6.0, lookVector.z * 6.0);
                        Vec3 intercept = this.targetBox.calculateIntercept(eyePosition, reachEnd);
                        if (this.targetBox.isVecInside(eyePosition)) {
                            if (minDistance == null) {
                                minDistance = 0.0;
                            }
                        } else if (intercept != null) {
                            double distance = eyePosition.distanceTo(intercept);
                            if (minDistance != null) {
                                minDistance = Math.min(minDistance, distance);
                            } else {
                                minDistance = distance;
                            }
                        }
                    }
                }

                if (minDistance != null && !(minDistance > (Double)this.settings.getReachMaxRange().getValue())) {
                    this.decreaseVl(0.001);
                    this.decreaseBuffer((Double)this.settings.getReachThresholdDecay().getValue());
                    this.buffer = Math.max(0.0, this.buffer - (Double)this.settings.getReachThresholdDecay().getValue());
                } else {
                    boolean onlyCancelHitbox = (Boolean)this.settings.getReachOnlyCancelHitboxes().getValue() && minDistance == null;
                    this.buffer = Math.min((Double)this.settings.getReachThreshold().getValue(), this.buffer + 1.0);
                    if (this.buffer >= (Double)this.settings.getReachThreshold().getValue()) {
                        if (!onlyCancelHitbox) {
                            String rangeStr = minDistance != null ? minDistance.toString() : "Hit was out of the HitBox";
                            String playerPosStr = String.format("x: %.2f y: %.2f z: %.2f", location.getX(), location.getY(), location.getZ());
                            String targetPosStr = String.format(
                                "tX: %.2f tY: %.2f tZ: %.2f",
                                (this.targetBox.minX + this.targetBox.maxX) / 2.0,
                                (this.targetBox.minY + this.targetBox.maxY) / 2.0,
                                (this.targetBox.minZ + this.targetBox.maxZ) / 2.0
                            );
                            this.fail(
                                String.format(
                                    "R: %s T: %d\n%s %s\nlS: %d", rangeStr, this.movementTracker.getTeleportTicks(), playerPosStr, targetPosStr, this.targetEntity.ticksSinceUpdate
                                )
                            );
                        }

                        if ((Boolean)this.settings.getReachCancelHit().getValue() || onlyCancelHitbox) {
                            this.data.setCancelNextHit(true);
                        }
                    }
                }

                this.targetEntity = null;
                this.targetBox = null;
            }
        } else {
            WrappedPacketInUseEntity useEntity = (WrappedPacketInUseEntity)packet;
            boolean exempt = this.movementTracker.isTeleporting(2) || !this.attributeTracker.isSurvivalOrAdventure();
            if (useEntity.getAction() == EntityUseActionType.ATTACK && !exempt) {
                this.targetEntity = (TrackedEntity)this.entityTracker.getTrackedEntities().get(this.actionTracker.getLastTargetId());
                PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(this.actionTracker.getLastTargetId());
                if (this.targetEntity == null || targetData == null) {
                    if (targetData != null && !this.actionTracker.isLastAttackInvalid() && this.actionTracker.getLastTargetId() >= 0) {
                        this.data.setCancelNextHit(true);
                    }

                    return;
                }

                if (!targetData.getMovementTracker().isRecentlyInVehicle() && !this.movementTracker.isRecentlyInVehicle()) {
                    AxisAlignedBB box = this.targetEntity.getBoundingBox().expand(0.1, 0.1, 0.1);
                    box = box.expand(0.005, 0.005, 0.005);
                    if (this.movementTracker.getPositionTicks() <= 3) {
                        box = box.expand(0.03, 0.03, 0.03);
                    }

                    this.targetBox = box;
                }
            }
        }
    }

    public static Vec3 getLookVector(float yaw, float pitch) {
        return getVectorForRotation(pitch, yaw);
    }

    public static Vec3 getVectorForRotation(float pitch, float yaw) {
        float cosYaw = FastMath.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
        float sinYaw = FastMath.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
        float cosPitch = -FastMath.cos(-pitch * (float) (Math.PI / 180.0));
        float sinPitch = FastMath.sin(-pitch * (float) (Math.PI / 180.0));
        return new Vec3(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
    }
}
