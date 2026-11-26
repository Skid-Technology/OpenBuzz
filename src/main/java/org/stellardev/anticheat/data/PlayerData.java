package org.stellardev.anticheat.data;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.utility.MinecraftReflection;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.viaversion.viaversion.api.Via;
import java.lang.reflect.InvocationTargetException;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.check.CheckHolder;
import org.stellardev.anticheat.client.ClientBrand;
import org.stellardev.anticheat.config.impl.CheckSettingsConfig;
import org.stellardev.anticheat.data.tracker.ActionTracker;
import org.stellardev.anticheat.data.tracker.AttributeTracker;
import org.stellardev.anticheat.data.tracker.ConnectionTracker;
import org.stellardev.anticheat.data.tracker.EntityTracker;
import org.stellardev.anticheat.data.tracker.MovementTracker;
import org.stellardev.anticheat.util.TaskUtil;
import org.stellardev.anticheat.util.math.MathUtil;
import org.stellardev.anticheat.util.mc.BlockUtil;
import org.stellardev.anticheat.util.mc.BoundingBox;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.DamageReduction;
import org.stellardev.anticheat.util.type.VelocityData;

public final class PlayerData implements MathUtil {
    private final CheckHolder checkHolder;
    private final Player player;
    private int protocolVersion = -1;
    private int fallbackProtocolVersion = -1;
    private ClientVersion clientVersion;
    private final ConnectionTracker connectionTracker;
    private final MovementTracker movementTracker;
    private final ActionTracker actionTracker;
    private final AttributeTracker attributeTracker;
    private final EntityTracker entityTracker;
    private ClientBrand clientBrand = ClientBrand.UNKNOWN;
    private boolean exempt;
    private Location lastGroundLocation;
    private Location lastSafeLocation;
    private int safeLocationTicks;
    private long lastSetbackTime = System.currentTimeMillis();
    private int ticksExisted;
    private int lastTransactionTick;
    private double autoClickerScore;
    private Location velocityCorrectionLocation;
    private boolean correctingVelocity;
    private int velocityCorrectionTicks = 100;
    private boolean cancelNextPacket;
    private boolean cancelNextHit;
    private DamageReduction damageReduction = new DamageReduction(1.0, -2147483647);
    private boolean developerMode = false;
    private final Class teleportFlagsEnumClass = AntiCheat.getInstance().isLegacy17()
        ? null
        : MinecraftReflection.getMinecraftClass("EnumPlayerTeleportFlags", "PacketPlayOutPosition$EnumPlayerTeleportFlags");

    public PlayerData(Player player) {
        this.player = player;
        this.protocolVersion = this.resolveProtocolVersion(player);
        if (this.protocolVersion == -1) {
            try {
                this.protocolVersion = (Integer)Player.class.getMethod("getProtocolVersion").invoke(player);
            } catch (Exception e) {
                this.protocolVersion = -1;
            }

            if (this.protocolVersion == -1) {
            }
        }

        this.clientVersion = this.resolveClientVersion(this.protocolVersion);
        this.connectionTracker = new ConnectionTracker(this);
        this.movementTracker = new MovementTracker(this);
        this.actionTracker = new ActionTracker(this);
        this.attributeTracker = new AttributeTracker(this);
        this.entityTracker = new EntityTracker(this);
        this.checkHolder = new CheckHolder(this);
    }

    private int resolveProtocolVersion(Player player) {
        return AntiCheat.getInstance().isViaVersionEnabled()
            ? Via.getAPI().getPlayerVersion(player.getUniqueId())
            : ProtocolLibrary.getProtocolManager().getProtocolVersion(player);
    }

    public int getProtocolVersion() {
        return this.protocolVersion != -1 ? this.protocolVersion : this.fallbackProtocolVersion;
    }

    public void tick() {
        long now = System.currentTimeMillis();
        if (this.protocolVersion == -1 && this.ticksExisted == 20) {
            this.protocolVersion = this.resolveProtocolVersion(this.player);
            if (this.protocolVersion == -1) {
                this.kick("Couldn't register your connection, sorry.");
            }

            this.fallbackProtocolVersion = this.resolveProtocolVersion(this.player);
            this.clientVersion = this.resolveClientVersion(this.fallbackProtocolVersion);
        }

        if (++this.ticksExisted % 20 == 0) {
            this.connectionTracker.getPendingTransactions().forEach((id, sentTime) -> {
                if (now - sentTime > 20000L) {
                    this.kick("Timed out (2)");
                }
            });
        }

        if (this.correctingVelocity) {
            this.tickVelocityCorrection();
        }

        this.sendTransaction(id -> this.lastTransactionTick = this.ticksExisted);
    }

    public void applyDamageReduction(double multiplier, int duration) {
        this.damageReduction.apply(multiplier, this.ticksExisted + duration);
    }

    private void sendRelativePositionPacket(Location location) {
        PacketContainer packet = new PacketContainer(Server.POSITION);
        packet.getDoubles().write(0, location.getX());
        packet.getDoubles().write(1, location.getY());
        packet.getDoubles().write(2, location.getZ());
        packet.getFloat().write(0, 0.0F);
        packet.getFloat().write(1, 0.0F);
        HashSet<TeleportFlag> flags = new HashSet<>();
        flags.add(TeleportFlag.X_ROT);
        flags.add(TeleportFlag.Y_ROT);
        packet.getSets(EnumWrappers.getGenericConverter(this.teleportFlagsEnumClass, TeleportFlag.class)).write(0, flags);

        try {
            ProtocolLibrary.getProtocolManager().sendServerPacket(this.getPlayer(), packet);
        } catch (InvocationTargetException e) {
            e.printStackTrace();
        }
    }

    public void updateSafeLocation(Location location, boolean onGround) {
        if (++this.safeLocationTicks > 10 && System.currentTimeMillis() - this.lastSetbackTime > 500L) {
            if (onGround) {
                this.lastGroundLocation = location;
            }

            this.lastSafeLocation = location;
        }
    }

    public void kick(String reason) {
        if (!this.exempt) {
            this.exempt = true;
            TaskUtil.runSync(() -> this.getPlayer().kickPlayer(reason));
        }
    }

    public void addAutoClickerScore(double amount) {
        this.autoClickerScore += amount;
    }

    public void decreaseAutoClickerScore(double amount) {
        this.autoClickerScore = Math.max(0.0, this.autoClickerScore - amount);
    }

    public void multiplyAutoClickerScore(double multiplier) {
        this.autoClickerScore *= multiplier;
    }

    public void updateLastSetbackTime() {
        this.lastSetbackTime = System.currentTimeMillis();
    }

    public void teleportToLastGround() {
        if (this.lastGroundLocation != null) {
            this.updateLastSetbackTime();
            if (this.lastGroundLocation.distance(this.movementTracker.getLocation().toBukkitLocation(this.player.getWorld())) > 0.1) {
                TaskUtil.runSync(() -> this.player.teleport(this.lastGroundLocation));
                this.safeLocationTicks = 0;
            }
        }
    }

    public void setback(Check<?> check) {
        this.setback(check, "");
    }

    public void setback(Check<?> check, String debugInfo) {
        if ((Boolean)AntiCheat.getInstance().getConfigManager().getCheckSettings().getMoveSetback().getValue() && !this.exempt) {
            if ((Boolean)AntiCheat.getInstance().getConfigManager().getCheckSettings().getSetbacks117().getValue() || this.getProtocolVersion() < 755) {
                if (this.lastGroundLocation != null && this.lastSafeLocation != null) {
                    SetbackType setbackType = SetbackType.NONE;
                    this.updateLastSetbackTime();
                    if (this.lastGroundLocation.distance(this.movementTracker.getLocation().toBukkitLocation(this.player.getWorld())) > 0.001) {
                        if (this.lastGroundLocation.getY() + 0.5 > this.movementTracker.getLocation().getY()) {
                            setbackType = SetbackType.DOWN;
                            int startY = Math.min(255, (int)Math.ceil(this.lastSafeLocation.getY()));

                            for (double y = startY; y >= -3.0; y -= 0.0625) {
                                Location targetLocation = this.lastSafeLocation.clone();
                                targetLocation.setY(y);
                                BoundingBox box = new BoundingBox(targetLocation, 0.3, -0.05, 0.0);
                                List blocks = BlockUtil.getBlocksInBox(this, this.player, box);
                                boolean onGround = BlockUtil.isOnGround(this.player, box, targetLocation.getY(), blocks);
                                if (onGround || y <= -2.0) {
                                    targetLocation.setPitch(this.movementTracker.getLocation().getPitch());
                                    targetLocation.setYaw(this.movementTracker.getLocation().getYaw());
                                    double finalY = y;
                                    TaskUtil.runSync(() -> {
                                        this.player.teleport(targetLocation);
                                        this.player.setFallDistance(this.player.getFallDistance() + (float)(startY - finalY));
                                    });
                                    break;
                                }
                            }
                        } else {
                            setbackType = SetbackType.NORMAL;
                            this.lastGroundLocation.setPitch(this.movementTracker.getLocation().getPitch());
                            this.lastGroundLocation.setYaw(this.movementTracker.getLocation().getYaw());
                            TaskUtil.runSync(() -> this.player.teleport(this.lastGroundLocation));
                        }

                        this.broadcastSetback(check, debugInfo, setbackType);
                    }

                    if ((Boolean)AntiCheat.getInstance().getConfigManager().getCheckSettings().getVelocityCorrectionEnabled().getValue()) {
                        this.startVelocityCorrection();
                    }

                    this.safeLocationTicks = 0;
                }
            }
        }
    }

    public void tickVelocityCorrection() {
        if (++this.velocityCorrectionTicks <= 15) {
            CustomLocation currentLocation = this.movementTracker.getLocation();
            VelocityData velocity = this.movementTracker.getVelocityData();
            float friction = this.velocityCorrectionTicks == 1 ? 0.54600006F : 0.91F;
            double gravity = 0.0784000015258789;
            CheckSettingsConfig settings = AntiCheat.getInstance().getConfigManager().getCheckSettings();
            double velX = velocity.getX() * (Double)settings.getVelocityCorrectionHorizontalMultiplier().getValue();
            double velY = velocity.getY() * (Double)settings.getVelocityCorrectionVerticalMultiplier().getValue();
            double velZ = velocity.getZ() * (Double)settings.getVelocityCorrectionHorizontalMultiplier().getValue();
            double nextX = this.velocityCorrectionLocation.getX() + velX * Math.pow(friction, this.velocityCorrectionTicks);
            double nextY = this.velocityCorrectionLocation.getY() + velY + (this.velocityCorrectionTicks - 1) * -gravity;
            double nextZ = this.velocityCorrectionLocation.getZ() + velZ * Math.pow(friction, this.velocityCorrectionTicks);
            CustomLocation nextLocation = new CustomLocation(nextX, nextY, nextZ, currentLocation.getYaw(), currentLocation.getPitch(), false, 0.0F);
            BoundingBox queryBox = new BoundingBox(nextLocation, 0.5, -1.0, 2.0);
            List blocks = BlockUtil.getBlocksInBox(this, this.player, queryBox);
            BoundingBox collisionBox = new BoundingBox(nextLocation, 0.35, -0.01, 1.85);
            if (!BlockUtil.collidesWithAnyBlock(this.player, collisionBox, blocks)) {
                if (!AntiCheat.getInstance().isLegacy17()) {
                    TaskUtil.runSync(() -> this.sendRelativePositionPacket(nextLocation.toBukkitLocation(this.player.getWorld())));
                } else {
                    TaskUtil.runSync(() -> this.player.teleport(nextLocation.toBukkitLocation(this.player.getWorld())));
                }

                this.velocityCorrectionLocation.setX(nextX);
                this.velocityCorrectionLocation.setY(nextY);
                this.velocityCorrectionLocation.setZ(nextZ);
            } else {
                this.correctingVelocity = false;
            }
        } else {
            this.correctingVelocity = false;
        }
    }

    public void startVelocityCorrection() {
        VelocityData velocity = this.movementTracker.getVelocityData();
        if (velocity.getTicks() <= 8 && velocity.getHorizontal() >= 0.05 && velocity.getY() > 0.0) {
            this.broadcastVelocityCorrection();
            this.correctingVelocity = true;
            this.velocityCorrectionTicks = 0;
            this.velocityCorrectionLocation = this.lastSafeLocation.clone();
        }
    }

    public void broadcastVelocityCorrection() {
        String message = ChatColor.translateAlternateColorCodes(
            '&',
            ((String)AntiCheat.getInstance().getConfigManager().getCheckSettings().getSetbackMessage().getValue())
                .replaceAll("%player%", this.player.getName())
                .replaceAll("%check%", "Velocity Correction")
                .replaceAll("%ping%", this.connectionTracker.getPing() + "ms")
                .replaceAll("%setback%", "type: Velocity")
        );
        TextComponent component = new TextComponent(message);
        component.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ComponentBuilder("Version: " + this.protocolVersion).create()));
        AntiCheat.getInstance()
            .getAlertManager()
            .getSetbackMonitors()
            .stream()
            .map(Bukkit::getPlayer)
            .filter(Objects::nonNull)
            .forEach(monitor -> monitor.spigot().sendMessage(component));
    }

    public void broadcastSetback(Check<?> check, String debugInfo, SetbackType setbackType) {
        String message = ChatColor.translateAlternateColorCodes(
            '&',
            ((String)AntiCheat.getInstance().getConfigManager().getCheckSettings().getSetbackMessage().getValue())
                .replaceAll("%player%", this.player.getName())
                .replaceAll("%check%", check.getFullName())
                .replaceAll("%ping%", this.connectionTracker.getPing() + "ms")
                .replaceAll("%setback%", "type: " + setbackType.getDisplayName())
        );
        boolean hasDebug = !debugInfo.equals("");
        TextComponent component = new TextComponent(message);
        StringBuilder hoverText = new StringBuilder();
        hoverText.append("Version: ").append(this.getProtocolVersion());
        if (hasDebug) {
            hoverText.append("\n").append("Debug: ").append(debugInfo);
        }

        component.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ComponentBuilder(hoverText.toString()).create()));
        check.getPlugin()
            .getAlertManager()
            .getSetbackMonitors()
            .stream()
            .map(Bukkit::getPlayer)
            .filter(Objects::nonNull)
            .forEach(monitor -> monitor.spigot().sendMessage(component));
    }

    public void sendTransaction(PacketCallback<Short> callback) {
        this.connectionTracker.sendTransaction(callback);
    }

    public void sendPacketWithTransactions(PacketCallback<Short> beforeCallback, PacketContainer packet, PacketCallback<Short> afterCallback) {
        this.connectionTracker.sendPacketWithTransactions(beforeCallback, packet, afterCallback);
    }

    private ClientVersion resolveClientVersion(int protocolVersion) {
        if (protocolVersion == 4) {
            return ClientVersion.v1_7_5;
        } else if (protocolVersion == 5) {
            return ClientVersion.v1_7_10;
        } else if (protocolVersion == 47) {
            return ClientVersion.v1_8;
        } else if (protocolVersion >= 107 && protocolVersion <= 110) {
            return ClientVersion.v1_9;
        } else if (protocolVersion == 210) {
            return ClientVersion.v1_10;
        } else if (protocolVersion >= 315 && protocolVersion <= 316) {
            return ClientVersion.v1_11;
        } else if (protocolVersion >= 335 && protocolVersion <= 340) {
            return ClientVersion.v1_12;
        } else if (protocolVersion >= 393 && protocolVersion <= 404) {
            return ClientVersion.v1_13;
        } else if (protocolVersion >= 477 && protocolVersion <= 498) {
            return ClientVersion.v1_14;
        } else if (protocolVersion >= 573 && protocolVersion <= 578) {
            return ClientVersion.v1_15;
        } else if (protocolVersion >= 735 && protocolVersion <= 754) {
            return ClientVersion.v1_16;
        } else {
            return protocolVersion == 755 ? ClientVersion.v1_17 : ClientVersion.UNKNOWN;
        }
    }

    public CheckHolder getCheckHolder() {
        return this.checkHolder;
    }

    public Player getPlayer() {
        return this.player;
    }

    public int getFallbackProtocolVersion() {
        return this.fallbackProtocolVersion;
    }

    public ClientVersion getClientVersion() {
        return this.clientVersion;
    }

    public ConnectionTracker getConnectionTracker() {
        return this.connectionTracker;
    }

    public MovementTracker getMovementTracker() {
        return this.movementTracker;
    }

    public ActionTracker getActionTracker() {
        return this.actionTracker;
    }

    public AttributeTracker getAttributeTracker() {
        return this.attributeTracker;
    }

    public EntityTracker getEntityTracker() {
        return this.entityTracker;
    }

    public ClientBrand getClientBrand() {
        return this.clientBrand;
    }

    public boolean isExempt() {
        return this.exempt;
    }

    public Location getLastGroundLocation() {
        return this.lastGroundLocation;
    }

    public Location getLastSafeLocation() {
        return this.lastSafeLocation;
    }

    public int getSafeLocationTicks() {
        return this.safeLocationTicks;
    }

    public long getLastSetbackTime() {
        return this.lastSetbackTime;
    }

    public int getTicksExisted() {
        return this.ticksExisted;
    }

    public int getLastTransactionTick() {
        return this.lastTransactionTick;
    }

    public double getAutoClickerScore() {
        return this.autoClickerScore;
    }

    public Location getVelocityCorrectionLocation() {
        return this.velocityCorrectionLocation;
    }

    public boolean isCorrectingVelocity() {
        return this.correctingVelocity;
    }

    public int getVelocityCorrectionTicks() {
        return this.velocityCorrectionTicks;
    }

    public boolean isCancelNextPacket() {
        return this.cancelNextPacket;
    }

    public boolean isCancelNextHit() {
        return this.cancelNextHit;
    }

    public DamageReduction getDamageReduction() {
        return this.damageReduction;
    }

    public boolean isDeveloperMode() {
        return this.developerMode;
    }

    public Class getTeleportFlagsEnumClass() {
        return this.teleportFlagsEnumClass;
    }

    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }

    public void setFallbackProtocolVersion(int fallbackProtocolVersion) {
        this.fallbackProtocolVersion = fallbackProtocolVersion;
    }

    public void setClientVersion(ClientVersion clientVersion) {
        this.clientVersion = clientVersion;
    }

    public void setClientBrand(ClientBrand clientBrand) {
        this.clientBrand = clientBrand;
    }

    public void setExempt(boolean exempt) {
        this.exempt = exempt;
    }

    public void setLastGroundLocation(Location lastGroundLocation) {
        this.lastGroundLocation = lastGroundLocation;
    }

    public void setLastSafeLocation(Location lastSafeLocation) {
        this.lastSafeLocation = lastSafeLocation;
    }

    public void setSafeLocationTicks(int safeLocationTicks) {
        this.safeLocationTicks = safeLocationTicks;
    }

    public void setLastSetbackTime(long lastSetbackTime) {
        this.lastSetbackTime = lastSetbackTime;
    }

    public void setTicksExisted(int ticksExisted) {
        this.ticksExisted = ticksExisted;
    }

    public void setLastTransactionTick(int lastTransactionTick) {
        this.lastTransactionTick = lastTransactionTick;
    }

    public void setAutoClickerScore(double autoClickerScore) {
        this.autoClickerScore = autoClickerScore;
    }

    public void setVelocityCorrectionLocation(Location velocityCorrectionLocation) {
        this.velocityCorrectionLocation = velocityCorrectionLocation;
    }

    public void setCorrectingVelocity(boolean correctingVelocity) {
        this.correctingVelocity = correctingVelocity;
    }

    public void setVelocityCorrectionTicks(int velocityCorrectionTicks) {
        this.velocityCorrectionTicks = velocityCorrectionTicks;
    }

    public void setCancelNextPacket(boolean cancelNextPacket) {
        this.cancelNextPacket = cancelNextPacket;
    }

    public void setCancelNextHit(boolean cancelNextHit) {
        this.cancelNextHit = cancelNextHit;
    }

    public void setDamageReduction(DamageReduction damageReduction) {
        this.damageReduction = damageReduction;
    }

    public void setDeveloperMode(boolean developerMode) {
        this.developerMode = developerMode;
    }
}
