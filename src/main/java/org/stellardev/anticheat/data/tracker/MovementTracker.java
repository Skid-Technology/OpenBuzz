package org.stellardev.anticheat.data.tracker;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Boat;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.CheckHolder;
import org.stellardev.anticheat.data.PacketCallback;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInFlying;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutPosition;
import org.stellardev.anticheat.util.math.MathUtil;
import org.stellardev.anticheat.util.mc.BlockUtil;
import org.stellardev.anticheat.util.mc.BoundingBox;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.ExplosionVelocity;
import org.stellardev.anticheat.util.type.MovementUpdate;
import org.stellardev.anticheat.util.type.PastLocation;
import org.stellardev.anticheat.util.type.TeleportData;
import org.stellardev.anticheat.util.type.TickCallback;
import org.stellardev.anticheat.util.type.TrackedPotionType;
import org.stellardev.anticheat.util.type.VelocityData;

public class MovementTracker extends DataTracker implements MathUtil {
    private final Queue<TickCallback> tickCallbacks = new LinkedList<>();
    private CustomLocation lastLastLocation;
    private CustomLocation lastLocation;
    private CustomLocation location;
    private CustomLocation previousLocation;
    private int totalMoveTicks;
    private int positionTicks;
    private int waterTicks;
    private int lavaTicks;
    private int liquidTicks;
    private int climbableTicks;
    private int slimeTicks;
    private int iceTicks;
    private int webTicks;
    private int inWebTicks;
    private int underBlockTicks;
    private int headCollisionTicks;
    private int pistonTicks;
    private int halfBlockTicks;
    private int solidBlockTicks;
    private int borderCollisionTicks;
    private boolean onGround;
    private boolean lastOnGround;
    private boolean lastLastOnGround;
    private int teleportTicks;
    private int airTicks;
    private Location lastTeleportLocation;
    private final List<TeleportData> pendingTeleports = new ArrayList<>();
    private VelocityData velocityData = new VelocityData(0.0, 0.0, 0.0, false);
    private ExplosionVelocity explosionVelocity = new ExplosionVelocity(0.0, false);
    private int flyingTicks;
    private int vehicleTicks;
    double teleportTolerance = 1.0E-13;
    double legacyTeleportTolerance = 1.0E-6;

    public MovementTracker(PlayerData data) {
        super(data);
        Player player = data.getPlayer();
        Location initialLocation = player.getLocation();
        this.location = new CustomLocation(initialLocation);
        this.lastLocation = this.location.copy();
        this.registerCallback(
            packet -> {
                long timestamp = System.currentTimeMillis();
                double x = packet.getX();
                double y = packet.getY();
                double z = packet.getZ();
                float yaw = packet.getYaw();
                float pitch = packet.getPitch();
                boolean onGround = packet.isOnGround();
                boolean hasPosition = packet.isHasPosition();
                boolean hasLook = packet.isHasLook();
                CustomLocation currentLocation = new CustomLocation(x, y, z, yaw, pitch, onGround);
                if (!hasPosition) {
                    currentLocation.setX(this.location.getX());
                    currentLocation.setY(this.location.getY());
                    currentLocation.setZ(this.location.getZ());
                    this.positionTicks = 0;
                }

                if (!hasLook) {
                    currentLocation.setYaw(this.location.getYaw());
                    currentLocation.setPitch(this.location.getPitch());
                }

                if (this.lastLocation != null) {
                    this.lastLastLocation = this.lastLocation;
                }

                if (this.location != null) {
                    this.lastLocation = this.location;
                }

                this.location = currentLocation;
                this.checkTeleports(player, hasPosition, hasLook);
                if (this.lastLocation != null && this.lastLastLocation != null) {
                    double deltaX = this.location.getX() - this.lastLocation.getX();
                    double deltaY = this.location.getY() - this.lastLocation.getY();
                    double deltaZ = this.location.getZ() - this.lastLocation.getZ();
                    double lastDeltaX = this.lastLocation.getX() - this.lastLastLocation.getX();
                    double lastDeltaY = this.lastLocation.getY() - this.lastLastLocation.getY();
                    double lastDeltaZ = this.lastLocation.getZ() - this.lastLastLocation.getZ();
                    double deltaXZ = this.hypot(deltaX, deltaZ);
                    if (data.getAttributeTracker().isAllowFlight()) {
                        this.flyingTicks = 0;
                    }

                    if (data.getAttributeTracker().isInVehicle()) {
                        this.vehicleTicks = 0;
                    }

                    if (this.abs(this.location.getX()) % 0.0125 <= 1.0E-5 || this.abs(this.location.getZ()) % 0.0125 <= 1.0E-5) {
                        this.borderCollisionTicks = 0;
                    }

                    this.updateBlockCollisions(player);
                    this.incrementTickCounters();
                    if (!this.isTeleporting()) {
                        data.getEntityTracker().tickEntities();
                    }

                    if (this.slimeTicks <= 1) {
                        this.location.setSlipperiness(0.8F);
                    }

                    if (this.iceTicks <= 1) {
                        this.location.setSlipperiness(0.98F);
                    }

                    int jumpAmplifier = data.getAttributeTracker().getPotionAmplifier(TrackedPotionType.JUMP);
                    int speedAmplifier = data.getAttributeTracker().getPotionAmplifier(TrackedPotionType.MOVE_SPEED);
                    int slownessAmplifier = data.getAttributeTracker().getPotionAmplifier(TrackedPotionType.MOVE_SLOWDOWN);
                    CheckHolder checkHolder = data.getCheckHolder();
                    MovementUpdate update = new MovementUpdate(
                        this.lastLastLocation,
                        this.lastLocation,
                        this.location,
                        deltaX,
                        deltaY,
                        deltaZ,
                        lastDeltaX,
                        lastDeltaY,
                        lastDeltaZ,
                        deltaXZ,
                        hasLook,
                        hasPosition,
                        jumpAmplifier,
                        speedAmplifier,
                        slownessAmplifier
                    );
                    checkHolder.getPositionChecks().forEach(check -> {
                        if (check.isEnabled()) {
                            check.handle(update, timestamp);
                        }
                    });
                    if (hasPosition) {
                        checkHolder.getMotionChecks().forEach(check -> {
                            if (check.isEnabled()) {
                                check.handle(update, timestamp);
                            }
                        });
                    }

                    if (hasLook) {
                        checkHolder.getRotationChecks().forEach(check -> {
                            if (check.isEnabled()) {
                                check.handle(update, timestamp);
                            }
                        });
                    }

                    if (deltaXZ <= 5.0 && this.abs(deltaY) <= 5.0 && (this.abs(deltaY) <= 0.75 || deltaY < 0.0)) {
                        boolean grounded = this.location.isOnGround() && this.onGround;
                        data.updateSafeLocation(this.location.toBukkitLocation(player.getWorld()), grounded);
                    }

                    if (this.teleportTicks > 1) {
                        data.getEntityTracker().getEntityHistories().values().forEach(history -> {
                            history.tick();
                            history.getPastLocations().values().forEach(PastLocation::tick);
                            history.pruneExpired();
                        });
                    }

                    this.tickCallbacks.removeIf(callback -> callback.tryRun(this.totalMoveTicks));
                }
            },
            WrappedPacketInFlying.class
        );
        this.registerCallback(packet -> {
            double x = packet.getX();
            double y = packet.getY();
            double z = packet.getZ();
            float yaw = packet.getYaw();
            float pitch = packet.getPitch();
            Location teleportLocation = new Location(player.getWorld(), x, y, z, yaw, pitch);
            data.setLastGroundLocation(teleportLocation);
            data.setLastSafeLocation(teleportLocation);
            this.lastTeleportLocation = teleportLocation;
            data.setSafeLocationTicks(0);
        }, WrappedPacketOutPosition.class);
    }

    public void scheduleTickCallback(int delayTicks, PacketCallback<Integer> callback) {
        this.tickCallbacks.add(new TickCallback(this.totalMoveTicks + delayTicks, callback));
    }

    private void updateBlockCollisions(Player player) {
        double groundMargin = this.positionTicks <= 3 ? 0.05 : 1.0E-15;
        double deltaX = this.clamp(this.location.getX() - this.lastLocation.getX(), -9.0, 9.0);
        double deltaY = this.clamp(this.location.getY() - this.lastLocation.getY(), -9.0, 9.0);
        double deltaZ = this.clamp(this.location.getZ() - this.lastLocation.getZ(), -9.0, 9.0);
        double deltaXZ = Math.min(9.0, this.hypot(deltaX, deltaZ));
        BoundingBox searchBox = new BoundingBox(this.location, 0.303 + deltaXZ, -1.0, 2.0).addCoord(new Vector(deltaX, deltaY, deltaZ));
        List blocks = BlockUtil.getBlocksInBox(this.data, player, searchBox);
        BoundingBox groundBox = new BoundingBox(this.location, 0.3, -groundMargin, 0.0).addCoord(new Vector(-deltaX, 0.0, -deltaZ));
        this.lastLastOnGround = this.lastOnGround;
        this.lastOnGround = this.onGround;
        this.onGround = BlockUtil.isOnGround(player, groundBox, this.location.getY(), blocks);
        BoundingBox halfBlockBox = new BoundingBox(this.location, 0.3, 0.01, 0.6);
        if (BlockUtil.hasPartialBlock(player, halfBlockBox, blocks)) {
            this.halfBlockTicks = 0;
        }

        BoundingBox headBox = new BoundingBox(this.location, 0.3 + deltaXZ, 1.8, 2.0);
        if (BlockUtil.collidesWithSolid(player, headBox, blocks)) {
            double headOffset = (this.location.getY() + 1.8) % 0.015625;
            if (headOffset <= 1.0E-6) {
                this.headCollisionTicks = 0;
            }

            this.underBlockTicks = 0;
        }

        BoundingBox liquidBox = new BoundingBox(this.location, 0.3, 0.4, 1.8);
        if (BlockUtil.collidesWithMaterials(blocks, liquidBox, BlockUtil.LIQUIDS)) {
            this.liquidTicks = 0;
        }

        if (BlockUtil.collidesWithMaterials(blocks, liquidBox, BlockUtil.WATER)) {
            this.waterTicks = 0;
        }

        if (BlockUtil.collidesWithMaterials(blocks, liquidBox, BlockUtil.LAVA)) {
            this.lavaTicks = 0;
        }

        BoundingBox climbableBox = new BoundingBox(this.location, 0.3, -groundMargin, 1.8);
        if (BlockUtil.collidesWithMaterials(blocks, climbableBox, BlockUtil.CLIMBABLES)) {
            this.climbableTicks = 0;
        }

        if (BlockUtil.collidesWithMaterials(blocks, climbableBox, BlockUtil.WEBS)) {
            this.webTicks = 0;
        }

        BoundingBox webBox = new BoundingBox(this.location, 0.3, 0.001, 1.8);
        if (BlockUtil.collidesWithMaterials(blocks, webBox, BlockUtil.WEBS)) {
            this.inWebTicks = 0;
        }

        BoundingBox surfaceBox = new BoundingBox(this.location, 0.0, -0.99, 0.1);
        if (this.data.getProtocolVersion() >= 44 && BlockUtil.collidesWithMaterials(blocks, surfaceBox, BlockUtil.SLIMES)) {
            this.slimeTicks = 0;
        }

        if (BlockUtil.collidesWithMaterials(blocks, surfaceBox, BlockUtil.ICES)) {
            this.iceTicks = 0;
        }

        BoundingBox solidBox = new BoundingBox(this.location, 0.303, 0.125, 2.0);
        if (BlockUtil.collidesWithAnyBlock(player, solidBox, blocks)) {
            this.solidBlockTicks = 0;
        }
    }

    private void checkTeleports(Player player, boolean hasPosition, boolean hasLook) {
        boolean legacy = this.data.getProtocolVersion() < 47 || AntiCheat.getInstance().isLegacy17();
        this.pendingTeleports
            .forEach(
                teleport -> {
                    teleport.incrementTicks();
                    if (teleport.matches(this.location, legacy ? this.legacyTeleportTolerance : this.teleportTolerance)
                        && (!this.location.isOnGround() || legacy)
                        && hasPosition
                        && hasLook) {
                        this.teleportTicks = 0;
                        if (!teleport.isConfirmed()) {
                            this.vehicleTicks += 21;
                            teleport.setConfirmed(true);
                        }
                    } else {
                        ConsoleCommandSender console = AntiCheat.getInstance().getPlugin().getServer().getConsoleSender();
                        String prefix = ChatColor.RED + "[Buzz]";
                        String expected = "x: " + teleport.getLocation().getX() + " y: " + teleport.getLocation().getY() + " z: " + teleport.getLocation().getZ();
                        String received = "x: " + this.location.getX() + " y: " + this.location.getY() + " z: " + this.location.getZ();
                        console.sendMessage(
                            prefix
                                + ChatColor.AQUA
                                + " Player missed a teleport? expected: "
                                + expected
                                + " received: "
                                + received
                                + " ground: "
                                + this.location.isOnGround()
                                + " "
                                + hasPosition
                                + " "
                                + hasLook
                                + " version: "
                                + this.data.getProtocolVersion()
                                + " name: "
                                + player.getDisplayName()
                        );
                    }
                }
            );
    }

    private void incrementTickCounters() {
        this.data.getActionTracker().setLastAttackTicks(this.data.getActionTracker().getLastAttackTicks() + 1);
        this.explosionVelocity.tick();
        this.velocityData.incrementTicks();
        this.teleportTicks++;
        this.totalMoveTicks++;
        this.positionTicks++;
        this.waterTicks++;
        this.lavaTicks++;
        this.liquidTicks++;
        this.flyingTicks++;
        this.vehicleTicks++;
        this.climbableTicks++;
        this.slimeTicks++;
        this.iceTicks++;
        this.webTicks++;
        this.inWebTicks++;
        this.headCollisionTicks++;
        this.underBlockTicks++;
        this.pistonTicks++;
        this.halfBlockTicks++;
        this.solidBlockTicks++;
        this.borderCollisionTicks++;
    }

    public boolean isTeleporting() {
        return this.teleportTicks <= 1;
    }

    public boolean isTeleporting(int ticks) {
        return this.teleportTicks <= ticks;
    }

    public boolean isRecentlyFlying() {
        return this.flyingTicks <= 20;
    }

    public boolean isRecentlyInVehicle() {
        return this.vehicleTicks <= 20;
    }

    public boolean isNearBoat() {
        for (Entity entity : this.data.getPlayer().getNearbyEntities(2.5, 10.0, 2.5)) {
            if (entity instanceof Boat) {
                return true;
            }
        }

        return false;
    }

    public Queue<TickCallback> getTickCallbacks() {
        return this.tickCallbacks;
    }

    public CustomLocation getLastLastLocation() {
        return this.lastLastLocation;
    }

    public CustomLocation getLastLocation() {
        return this.lastLocation;
    }

    public CustomLocation getLocation() {
        return this.location;
    }

    public CustomLocation getPreviousLocation() {
        return this.previousLocation;
    }

    public int getTotalMoveTicks() {
        return this.totalMoveTicks;
    }

    public int getPositionTicks() {
        return this.positionTicks;
    }

    public int getWaterTicks() {
        return this.waterTicks;
    }

    public int getLavaTicks() {
        return this.lavaTicks;
    }

    public int getLiquidTicks() {
        return this.liquidTicks;
    }

    public int getClimbableTicks() {
        return this.climbableTicks;
    }

    public int getSlimeTicks() {
        return this.slimeTicks;
    }

    public int getIceTicks() {
        return this.iceTicks;
    }

    public int getWebTicks() {
        return this.webTicks;
    }

    public int getInWebTicks() {
        return this.inWebTicks;
    }

    public int getUnderBlockTicks() {
        return this.underBlockTicks;
    }

    public int getHeadCollisionTicks() {
        return this.headCollisionTicks;
    }

    public int getPistonTicks() {
        return this.pistonTicks;
    }

    public int getHalfBlockTicks() {
        return this.halfBlockTicks;
    }

    public int getSolidBlockTicks() {
        return this.solidBlockTicks;
    }

    public int getBorderCollisionTicks() {
        return this.borderCollisionTicks;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public boolean isLastOnGround() {
        return this.lastOnGround;
    }

    public boolean isLastLastOnGround() {
        return this.lastLastOnGround;
    }

    public int getTeleportTicks() {
        return this.teleportTicks;
    }

    public int getAirTicks() {
        return this.airTicks;
    }

    public Location getLastTeleportLocation() {
        return this.lastTeleportLocation;
    }

    public List<TeleportData> getPendingTeleports() {
        return this.pendingTeleports;
    }

    public VelocityData getVelocityData() {
        return this.velocityData;
    }

    public ExplosionVelocity getExplosionVelocity() {
        return this.explosionVelocity;
    }

    public int getFlyingTicks() {
        return this.flyingTicks;
    }

    public int getVehicleTicks() {
        return this.vehicleTicks;
    }

    public double getTeleportTolerance() {
        return this.teleportTolerance;
    }

    public double getLegacyTeleportTolerance() {
        return this.legacyTeleportTolerance;
    }

    public void setLastLastLocation(CustomLocation lastLastLocation) {
        this.lastLastLocation = lastLastLocation;
    }

    public void setLastLocation(CustomLocation lastLocation) {
        this.lastLocation = lastLocation;
    }

    public void setLocation(CustomLocation location) {
        this.location = location;
    }

    public void setPreviousLocation(CustomLocation previousLocation) {
        this.previousLocation = previousLocation;
    }

    public void setTotalMoveTicks(int totalMoveTicks) {
        this.totalMoveTicks = totalMoveTicks;
    }

    public void setPositionTicks(int positionTicks) {
        this.positionTicks = positionTicks;
    }

    public void setWaterTicks(int waterTicks) {
        this.waterTicks = waterTicks;
    }

    public void setLavaTicks(int lavaTicks) {
        this.lavaTicks = lavaTicks;
    }

    public void setLiquidTicks(int liquidTicks) {
        this.liquidTicks = liquidTicks;
    }

    public void setClimbableTicks(int climbableTicks) {
        this.climbableTicks = climbableTicks;
    }

    public void setSlimeTicks(int slimeTicks) {
        this.slimeTicks = slimeTicks;
    }

    public void setIceTicks(int iceTicks) {
        this.iceTicks = iceTicks;
    }

    public void setWebTicks(int webTicks) {
        this.webTicks = webTicks;
    }

    public void setInWebTicks(int inWebTicks) {
        this.inWebTicks = inWebTicks;
    }

    public void setUnderBlockTicks(int underBlockTicks) {
        this.underBlockTicks = underBlockTicks;
    }

    public void setHeadCollisionTicks(int headCollisionTicks) {
        this.headCollisionTicks = headCollisionTicks;
    }

    public void setPistonTicks(int pistonTicks) {
        this.pistonTicks = pistonTicks;
    }

    public void setHalfBlockTicks(int halfBlockTicks) {
        this.halfBlockTicks = halfBlockTicks;
    }

    public void setSolidBlockTicks(int solidBlockTicks) {
        this.solidBlockTicks = solidBlockTicks;
    }

    public void setBorderCollisionTicks(int borderCollisionTicks) {
        this.borderCollisionTicks = borderCollisionTicks;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void setLastOnGround(boolean lastOnGround) {
        this.lastOnGround = lastOnGround;
    }

    public void setLastLastOnGround(boolean lastLastOnGround) {
        this.lastLastOnGround = lastLastOnGround;
    }

    public void setTeleportTicks(int teleportTicks) {
        this.teleportTicks = teleportTicks;
    }

    public void setAirTicks(int airTicks) {
        this.airTicks = airTicks;
    }

    public void setLastTeleportLocation(Location lastTeleportLocation) {
        this.lastTeleportLocation = lastTeleportLocation;
    }

    public void setVelocityData(VelocityData velocityData) {
        this.velocityData = velocityData;
    }

    public void setExplosionVelocity(ExplosionVelocity explosionVelocity) {
        this.explosionVelocity = explosionVelocity;
    }

    public void setFlyingTicks(int flyingTicks) {
        this.flyingTicks = flyingTicks;
    }

    public void setVehicleTicks(int vehicleTicks) {
        this.vehicleTicks = vehicleTicks;
    }

    public void setTeleportTolerance(double teleportTolerance) {
        this.teleportTolerance = teleportTolerance;
    }

    public void setLegacyTeleportTolerance(double legacyTeleportTolerance) {
        this.legacyTeleportTolerance = legacyTeleportTolerance;
    }
}
