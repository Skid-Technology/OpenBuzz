package org.stellardev.anticheat.data.tracker;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.EntityUseActionType;
import org.stellardev.anticheat.packet.wrapper.client.PlayerDigAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInArmAnimation;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockDig;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInBlockPlace;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInEntityAction;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInHeldItemSlot;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInUseEntity;
import org.stellardev.anticheat.util.math.MathUtil;
import org.stellardev.anticheat.util.mc.CustomLocation;

public class ActionTracker extends DataTracker implements MathUtil {
    private int lastTargetId;
    private boolean lastAttackInvalid;
    private double highestCps;
    private double recentCps;
    private int lastAttackTicks;
    private int lastSwingTicks;
    private int swingsInTick;
    private int usingItemTicks;
    private boolean digging;
    private boolean usingItem;
    private boolean sprinting;
    private int releaseUseItemTicks;
    private int useItemPlaceTicks;
    private int lastDigTicks;
    private CustomLocation pendingBucketPlace;
    private int bucketPlaceTicks;
    private int slimePlaceTicks;
    private int icePlaceTicks;
    private boolean sneaking;
    private int sneakToggleTicks;

    public ActionTracker(PlayerData data) {
        super(data);
        this.registerCallback(packet -> {
            if (packet.getAction() == EntityUseActionType.ATTACK) {
                Entity target = packet.getTarget();
                if (target != null) {
                    this.lastTargetId = target instanceof Player ? target.getEntityId() : -1;
                    this.lastAttackInvalid = false;
                    if (target instanceof Player) {
                        this.lastAttackTicks = 0;
                    }
                } else {
                    this.lastTargetId = -1;
                    this.lastAttackInvalid = true;
                }

                this.digging = false;
            }
        }, WrappedPacketInUseEntity.class);
        this.registerCallback(packet -> {
            this.lastSwingTicks = 0;
            this.swingsInTick++;
        }, WrappedPacketInArmAnimation.class);
        this.registerCallback(
            packet -> {
                this.swingsInTick = 0;
                if (this.usingItem) {
                    this.usingItemTicks = 0;
                }

                if (this.digging) {
                    this.lastDigTicks = 0;
                }

                if (this.pendingBucketPlace != null) {
                    if (this.pendingBucketPlace.distanceXZ(data.getMovementTracker().getLocation()) <= 1.5
                        && this.abs(this.pendingBucketPlace.getY() - data.getMovementTracker().getLocation().getY()) <= 1.5) {
                        this.bucketPlaceTicks = 0;
                    }

                    this.pendingBucketPlace = null;
                }

                this.lastSwingTicks++;
                this.sneakToggleTicks++;
                this.releaseUseItemTicks++;
                this.useItemPlaceTicks++;
                this.usingItemTicks++;
                this.lastDigTicks++;
                this.bucketPlaceTicks++;
                this.slimePlaceTicks++;
                this.icePlaceTicks++;
            },
            WrappedPacketInFlying.class
        );
        this.registerCallback(packet -> {
            switch (packet.getAction()) {
                case START_SPRINTING:
                    this.sprinting = true;
                    break;
                case STOP_SPRINTING:
                    this.sprinting = false;
                    break;
                case START_SNEAKING:
                    this.sneaking = true;
                    this.sneakToggleTicks = 0;
                    break;
                case STOP_SNEAKING:
                    this.sneakToggleTicks = 0;
                    this.sneaking = false;
            }
        }, WrappedPacketInEntityAction.class);
        this.registerCallback(packet -> {
            PlayerDigAction action = packet.getAction();
            switch (action) {
                case START_DESTROY_BLOCK:
                    this.digging = true;
                    break;
                case STOP_DESTROY_BLOCK:
                case ABORT_DESTROY_BLOCK:
                    this.digging = false;
                    break;
                case RELEASE_USE_ITEM:
                    this.usingItem = false;
                    this.releaseUseItemTicks = 0;
            }
        }, WrappedPacketInBlockDig.class);
        this.registerCallback(
            packet -> {
                if (packet.getItemStack() != null) {
                    if (packet.isUseItem()) {
                        this.useItemPlaceTicks = 0;
                    } else {
                        switch (packet.getItemStack().getType()) {
                            case WATER_BUCKET:
                            case LAVA_BUCKET:
                                this.pendingBucketPlace = new CustomLocation(
                                    packet.getPosition().getX() + 0.5, packet.getPosition().getY(), packet.getPosition().getZ() + 0.5
                                );
                                break;
                            case SLIME_BLOCK:
                                this.slimePlaceTicks = 0;
                                break;
                            case ICE:
                            case PACKED_ICE:
                                this.icePlaceTicks = 0;
                        }
                    }
                }

                boolean usable = false;
                if (packet.getItemStack() != null) {
                    if (packet.getItemStack().getType().isEdible()) {
                        usable = true;
                    } else {
                        switch (packet.getItemStack().getType()) {
                            case WOOD_SWORD:
                            case STONE_SWORD:
                            case GOLD_SWORD:
                            case IRON_SWORD:
                            case DIAMOND_SWORD:
                            case BOW:
                                usable = true;
                        }
                    }

                    if (usable) {
                        boolean validPosition = packet.getPosition().getX() == -1.0
                            && (packet.getPosition().getY() == -1.0 || packet.getPosition().getY() == 255.0)
                            && packet.getPosition().getY() == -1.0;
                        boolean zeroFacing = packet.getFacingX() == 0.0F && packet.getFacingY() == 0.0F && packet.getFacingZ() == 0.0F;
                        if (validPosition && packet.isUseItem() && zeroFacing) {
                            this.usingItem = true;
                        }
                    }
                }
            },
            WrappedPacketInBlockPlace.class
        );
        this.registerCallback(packet -> this.usingItem = false, WrappedPacketInHeldItemSlot.class);
    }

    public void setLastTargetId(int lastTargetId) {
        this.lastTargetId = lastTargetId;
    }

    public void setLastAttackInvalid(boolean lastAttackInvalid) {
        this.lastAttackInvalid = lastAttackInvalid;
    }

    public void setHighestCps(double highestCps) {
        this.highestCps = highestCps;
    }

    public void setRecentCps(double recentCps) {
        this.recentCps = recentCps;
    }

    public void setLastAttackTicks(int lastAttackTicks) {
        this.lastAttackTicks = lastAttackTicks;
    }

    public void setLastSwingTicks(int lastSwingTicks) {
        this.lastSwingTicks = lastSwingTicks;
    }

    public void setSwingsInTick(int swingsInTick) {
        this.swingsInTick = swingsInTick;
    }

    public void setUsingItemTicks(int usingItemTicks) {
        this.usingItemTicks = usingItemTicks;
    }

    public void setDigging(boolean digging) {
        this.digging = digging;
    }

    public void setUsingItem(boolean usingItem) {
        this.usingItem = usingItem;
    }

    public void setSprinting(boolean sprinting) {
        this.sprinting = sprinting;
    }

    public void setReleaseUseItemTicks(int releaseUseItemTicks) {
        this.releaseUseItemTicks = releaseUseItemTicks;
    }

    public void setUseItemPlaceTicks(int useItemPlaceTicks) {
        this.useItemPlaceTicks = useItemPlaceTicks;
    }

    public void setLastDigTicks(int lastDigTicks) {
        this.lastDigTicks = lastDigTicks;
    }

    public void setPendingBucketPlace(CustomLocation pendingBucketPlace) {
        this.pendingBucketPlace = pendingBucketPlace;
    }

    public void setBucketPlaceTicks(int bucketPlaceTicks) {
        this.bucketPlaceTicks = bucketPlaceTicks;
    }

    public void setSlimePlaceTicks(int slimePlaceTicks) {
        this.slimePlaceTicks = slimePlaceTicks;
    }

    public void setIcePlaceTicks(int icePlaceTicks) {
        this.icePlaceTicks = icePlaceTicks;
    }

    public void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public void setSneakToggleTicks(int sneakToggleTicks) {
        this.sneakToggleTicks = sneakToggleTicks;
    }

    public int getLastTargetId() {
        return this.lastTargetId;
    }

    public boolean isLastAttackInvalid() {
        return this.lastAttackInvalid;
    }

    public double getHighestCps() {
        return this.highestCps;
    }

    public double getRecentCps() {
        return this.recentCps;
    }

    public int getLastAttackTicks() {
        return this.lastAttackTicks;
    }

    public int getLastSwingTicks() {
        return this.lastSwingTicks;
    }

    public int getSwingsInTick() {
        return this.swingsInTick;
    }

    public int getUsingItemTicks() {
        return this.usingItemTicks;
    }

    public boolean isDigging() {
        return this.digging;
    }

    public boolean isUsingItem() {
        return this.usingItem;
    }

    public boolean isSprinting() {
        return this.sprinting;
    }

    public int getReleaseUseItemTicks() {
        return this.releaseUseItemTicks;
    }

    public int getUseItemPlaceTicks() {
        return this.useItemPlaceTicks;
    }

    public int getLastDigTicks() {
        return this.lastDigTicks;
    }

    public CustomLocation getPendingBucketPlace() {
        return this.pendingBucketPlace;
    }

    public int getBucketPlaceTicks() {
        return this.bucketPlaceTicks;
    }

    public int getSlimePlaceTicks() {
        return this.slimePlaceTicks;
    }

    public int getIcePlaceTicks() {
        return this.icePlaceTicks;
    }

    public boolean isSneaking() {
        return this.sneaking;
    }

    public int getSneakToggleTicks() {
        return this.sneakToggleTicks;
    }
}
