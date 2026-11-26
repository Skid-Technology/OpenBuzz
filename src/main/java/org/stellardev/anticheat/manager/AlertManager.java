package org.stellardev.anticheat.manager;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.HoverEvent.Action;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.ClientVersion;
import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.check.PunishType;
import org.stellardev.anticheat.config.ConfigValue;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.util.TaskUtil;

public class AlertManager {
    private final AntiCheat plugin = AntiCheat.getInstance();
    private final ExecutorService executor = Executors.newSingleThreadExecutor(
        new ThreadFactoryBuilder().setPriority(3).setNameFormat("buzz-alert-executor-thread-%d").build()
    );
    private final Set<UUID> alertReceivers = new HashSet<>();
    private final Set<UUID> setbackMonitors = new HashSet<>();
    private final Map<UUID, String> debugTargets = new HashMap<>();

    public boolean hasAlertsEnabled(UUID uuid) {
        return this.alertReceivers.contains(uuid);
    }

    public void toggleAlerts(UUID uuid) {
        if (!this.alertReceivers.remove(uuid)) {
            this.alertReceivers.add(uuid);
        }
    }

    public boolean isMonitoringSetbacks(UUID uuid) {
        return this.setbackMonitors.contains(uuid);
    }

    public void toggleSetbackMonitor(UUID uuid) {
        if (!this.setbackMonitors.remove(uuid)) {
            this.setbackMonitors.add(uuid);
        }
    }

    public boolean isDebugging(UUID uuid, String checkIdentifier) {
        if (this.debugTargets.containsKey(uuid)) {
            String current = this.debugTargets.get(uuid);
            if (checkIdentifier.equals(current)) {
                return true;
            }
        }

        return false;
    }

    public void toggleDebug(UUID uuid, String checkIdentifier) {
        if (this.debugTargets.containsKey(uuid)) {
            String current = this.debugTargets.get(uuid);
            this.debugTargets.put(uuid, current != null && current.equals(checkIdentifier) ? null : checkIdentifier);
        } else {
            this.debugTargets.put(uuid, checkIdentifier);
        }
    }

    public void enableAlerts(UUID uuid) {
        this.alertReceivers.add(uuid);
    }

    public void setAlertsEnabled(UUID uuid, boolean enabled) {
        if (enabled) {
            this.alertReceivers.add(uuid);
        } else if (this.hasAlertsEnabled(uuid)) {
            this.alertReceivers.remove(uuid);
        }
    }

    public void sendAlert(Check<?> check, String debugInfo) {
        this.executor
            .execute(
                () -> {
                    PlayerData data = check.getData();
                    if (!this.plugin.isServerLagging() && !data.isExempt()) {
                        Player player = check.getData().getPlayer();
                        boolean hasDebug = !debugInfo.equals("");
                        String stateSuffix = "";
                        switch (check.getState()) {
                            case EXPERIMENTAL:
                                stateSuffix = "*";
                                break;
                            case DEV:
                                stateSuffix = "@";
                                break;
                            default:
                                break;
                        }

                        boolean hasSuffix = !stateSuffix.equals("");
                        String formatted = ChatColor.translateAlternateColorCodes(
                            '&',
                            this.plugin.getConfigManager().getCheckSettings().getAlertMessage().getValue()
                                .replaceAll("%player%", player.getName())
                                .replaceAll("%check%", hasSuffix ? check.getFullName() + " " + stateSuffix : check.getFullName())
                                .replaceAll("%ping%", check.getConnectionTracker().getPing() + "ms")
                                .replaceAll("%vl%", "VL " + round(check.getVl(), 1))
                        );
                        TextComponent component = new TextComponent(formatted);
                        StringBuilder hoverText = new StringBuilder();
                        hoverText.append("Version: ").append(data.getProtocolVersion()).append(" ").append(data.getFallbackProtocolVersion());
                        if (hasDebug) {
                            hoverText.append("\n").append("Debug: ").append(debugInfo);
                        }

                        component.setHoverEvent(new HoverEvent(Action.SHOW_TEXT, new ComponentBuilder(hoverText.toString()).create()));
                        this.alertReceivers.stream().map(Bukkit::getPlayer).filter(Objects::nonNull).forEach(staff -> staff.spigot().sendMessage(component));
                        boolean canPunishVersion = AntiCheat.getInstance().getConfigManager().getCheckSettings().getBans117().getValue()
                            || !data.getClientVersion().isBelow(ClientVersion.v1_17);
                        if (check.shouldPunish() && canPunishVersion) {
                            if (check.getPunishType() == PunishType.BAN) {
                                this.ban(check);
                            } else {
                                this.kick(check);
                            }
                        }
                    }
                }
            );
    }

    public void kick(Check<?> check, String reason, boolean force) {
        if (check != null && reason != null) {
            PlayerData data = check.getData();
            if (!data.isExempt()) {
                ConfigValue<Boolean> autoKick = this.plugin.getConfigManager().getCheckSettings().getAutoKick();
                if (autoKick.getValue() || force) {
                    reason = reason.replaceAll("%check%", check.getFullName());
                    String command = this.plugin.getConfigManager().getCheckSettings().getKickCommand().getValue();
                    command = command.replaceAll("%player%", data.getPlayer().getName());
                    command = command.replaceAll("%reason%", reason);
                    String finalCommand = command;
                    TaskUtil.runSync(() -> {
                        ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
                        Bukkit.dispatchCommand(console, finalCommand);
                    });
                    data.setExempt(true);
                }
            }
        }
    }

    public void kick(Check<?> check) {
        String reason = this.plugin.getConfigManager().getCheckSettings().getKickReason().getValue();
        this.kick(check, reason, false);
    }

    public void ban(Check<?> check) {
        String reason = this.plugin.getConfigManager().getCheckSettings().getBanReason().getValue();
        this.ban(check, reason);
    }

    public void ban(Check<?> check, String reason) {
        if (check != null && reason != null) {
            PlayerData data = check.getData();
            if (!data.isExempt()) {
                ConfigValue<Boolean> autoBan = this.plugin.getConfigManager().getCheckSettings().getAutoBan();
                if (autoBan.getValue()) {
                    reason = reason.replaceAll("%check%", check.getFullName());
                    String command = this.plugin.getConfigManager().getCheckSettings().getBanCommand().getValue();
                    String playerName = data.getPlayer().getName();
                    command = command.replaceAll("%player%", playerName);
                    command = command.replaceAll("%reason%", reason);
                    String finalCommand = command;
                    TaskUtil.runSync(() -> {
                        ConsoleCommandSender console = Bukkit.getServer().getConsoleSender();
                        Bukkit.dispatchCommand(console, finalCommand);
                        if (this.plugin.getConfigManager().getCheckSettings().getBanBroadcastEnabled().getValue()) {
                            Bukkit.broadcastMessage(
                                ChatColor.translateAlternateColorCodes(
                                    '&',
                                    String.join("\n", this.plugin.getConfigManager().getCheckSettings().getBanBroadcastMessage().getValue())
                                        .replaceAll("%player%", playerName)
                                )
                            );
                        }
                    });
                    data.setExempt(true);
                }
            }
        }
    }

    public static double round(double value, int places) {
        if (places < 0) {
            throw new IllegalArgumentException();
        }

        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }

    public AntiCheat getPlugin() {
        return this.plugin;
    }

    public ExecutorService getExecutor() {
        return this.executor;
    }

    public Set<UUID> getAlertReceivers() {
        return this.alertReceivers;
    }

    public Set<UUID> getSetbackMonitors() {
        return this.setbackMonitors;
    }

    public Map<UUID, String> getDebugTargets() {
        return this.debugTargets;
    }
}
