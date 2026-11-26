package org.stellardev.anticheat.check.impl.jesus;

import org.bukkit.enchantments.Enchantment;
import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.MotionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.JESUS, subType = "A", punish = false)
public class JesusA extends MotionCheck {
    private double lastDeltaXZ;
    private int liquidTicks;

    public JesusA(PlayerData data) {
        super(data);
    }

    @Override
    public boolean canRegister() {
        return this.data == null ? true : this.data.getClientVersion().isBelowOrEqual(ClientVersion.v1_12);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        boolean exempt = this.movementTracker.getTotalMoveTicks() <= 5
            || this.movementTracker.getPistonTicks() <= 10
            || this.movementTracker.isRecentlyFlying()
            || this.movementTracker.isTeleporting()
            || this.movementTracker.isRecentlyInVehicle()
            || this.movementTracker.getVelocityData().isPending()
            || this.movementTracker.getExplosionVelocity().isActive();
        double deltaXZ = update.getDeltaXZ();
        float friction = 0.8F;
        float moveFactor = 0.02F;
        float depthStrider = 0.0F;
        if (this.data.getPlayer().getInventory().getBoots() != null) {
            depthStrider = this.data.getPlayer().getInventory().getBoots().getEnchantmentLevel(Enchantment.DEPTH_STRIDER);
        }

        if (this.data.getPlayer().getInventory().getHelmet() != null) {
            depthStrider = Math.max(depthStrider, this.data.getPlayer().getInventory().getHelmet().getEnchantmentLevel(Enchantment.DEPTH_STRIDER));
        }

        if (depthStrider > 3.0F) {
            depthStrider = 3.0F;
        }

        if (!update.getFrom().isOnGround()) {
            depthStrider *= 0.5F;
        }

        if (depthStrider > 0.0F) {
            friction += (0.54600006F - friction) * depthStrider / 3.0F;
            moveFactor = (float)(moveFactor + (this.attributeTracker.getSprintAttributeSpeed() * 1.0 - moveFactor) * depthStrider / 3.0);
        }

        double maxSpeed = this.lastDeltaXZ * friction + moveFactor + 0.014;
        double diff = deltaXZ - maxSpeed;
        double tolerance = (Double)this.settings.getJesusTolerance().getValue();
        if (this.actionTracker.getBucketPlaceTicks() <= 5) {
            tolerance += 0.125;
        }

        if (!exempt && this.liquidTicks >= 1 && diff > tolerance) {
            this.buffer = Math.min((Double)this.settings.getJesusCancelVl().getValue(), this.buffer + Math.max(1.0, diff * 10.0));
            if (this.buffer >= (Double)this.settings.getJesusCancelVl().getValue()) {
                this.setback();
            }
        } else {
            this.decreaseBuffer(0.05);
        }

        this.liquidTicks = this.movementTracker.getLiquidTicks() <= 1 ? this.liquidTicks + 1 : 0;
        this.lastDeltaXZ = Math.max(0.085, deltaXZ);
    }
}
