package org.stellardev.anticheat.check.impl.fly;

import java.util.List;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.check.CheckInfo;
import org.stellardev.anticheat.check.CheckType;
import org.stellardev.anticheat.check.type.PositionCheck;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.TaskUtil;
import org.stellardev.anticheat.util.mc.BlockUtil;
import org.stellardev.anticheat.util.mc.BoundingBox;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.MovementUpdate;

@CheckInfo(type = CheckType.FLY, subType = "B", buffer = -2.0, maxVl = 8)
public class FlyB extends PositionCheck {
    private double lastLastDeltaY;

    public FlyB(PlayerData data) {
        super(data);
    }

    @Override
    public void handle(MovementUpdate update, long timestamp) {
        if (this.movementTracker.getTotalMoveTicks() > 5 && this.movementTracker.getPistonTicks() > 20 && !this.movementTracker.isRecentlyFlying()) {
            CustomLocation from = update.getFrom();
            double deltaY = update.getDeltaY();
            double lastDeltaY = update.getLastDeltaY();
            double previousLastDeltaY = this.lastLastDeltaY;
            boolean fallingFast = deltaY < -0.125 && !this.movementTracker.isTeleporting();
            boolean spoofedGround = from.isOnGround()
                && (!this.movementTracker.isLastOnGround() && (!this.movementTracker.isLastLastOnGround() || lastDeltaY > 0.25) || fallingFast);
            double jumpMotion = 0.42F + update.getJumpAmplifier() * 0.1F;
            boolean bufferable = !fallingFast
                && (
                    from.getY() % 0.015625 == 0.0
                        || this.movementTracker.getPositionTicks() <= 3
                        || this.abs(lastDeltaY) <= 0.00525 && lastDeltaY < 0.0
                        || this.abs(deltaY - jumpMotion) <= 0.03
                );
            if (spoofedGround) {
                this.data.updateLastSetbackTime();
                Player player = this.data.getPlayer();
                double yExpansion = deltaY > 0.0 ? 0.25 : 0.03;
                if (this.movementTracker.getPositionTicks() <= 3) {
                    yExpansion += 0.05;
                }

                BoundingBox box = new BoundingBox(from, 0.3, -yExpansion, 0.0)
                    .addCoord(new Vector(this.clamp(-update.getDeltaX(), -9.0, 9.0), 0.0, this.clamp(-update.getDeltaZ(), -9.0, 9.0)));
                TaskUtil.runSync(
                    () -> {
                        List<Block> blocks = BlockUtil.getBlocksInBox(this.data, player, box);
                        boolean onGround = BlockUtil.isOnGround(player, box, from.getY(), blocks);
                        if (onGround || this.movementTracker.isNearBoat()) {
                            this.decreaseBuffer(5.0);
                        } else if (!bufferable) {
                            this.fail(fallingFast ? 1.5 : 1.0);
                        } else {
                            boolean jumpedOrFell = deltaY >= jumpMotion - 0.03
                                || lastDeltaY >= jumpMotion - 0.03
                                || deltaY <= -0.08
                                || previousLastDeltaY <= -0.08;
                            this.buffer = Math.min(
                                (Double)this.settings.getFlyBCancelVl().getValue(),
                                this.buffer + (jumpedOrFell ? (Double)this.settings.getFlyBJumpMultiplier().getValue() : 1.0)
                            );
                            if (this.buffer >= (Double)this.settings.getFlyBCancelVl().getValue()) {
                                this.setback();
                            }
                        }
                    }
                );
            } else {
                if (this.movementTracker.isOnGround() || (Boolean)this.settings.getFlyBDecayInAir().getValue()) {
                    this.decreaseBuffer(0.25);
                }

                this.decreaseVl(0.005);
            }

            this.lastLastDeltaY = lastDeltaY;
        }
    }
}
