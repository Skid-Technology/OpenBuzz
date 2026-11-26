package org.stellardev.anticheat;

import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.utility.MinecraftVersion;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.stellardev.anticheat.check.Check;
import org.stellardev.anticheat.check.CheckManager;
import org.stellardev.anticheat.check.PunishType;
import org.stellardev.anticheat.command.CommandManager;
import org.stellardev.anticheat.config.ConfigFile;
import org.stellardev.anticheat.config.ConfigManager;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.gui.GuiListener;
import org.stellardev.anticheat.listener.BukkitEventListener;
import org.stellardev.anticheat.listener.ClientPacketListener;
import org.stellardev.anticheat.listener.ServerPacketListener;
import org.stellardev.anticheat.manager.AlertManager;
import org.stellardev.anticheat.manager.ClientBrandManager;
import org.stellardev.anticheat.manager.GuiManager;
import org.stellardev.anticheat.manager.LibraryManager;
import org.stellardev.anticheat.manager.PlayerDataManager;
import org.stellardev.anticheat.nms.NmsHandler;
import org.stellardev.anticheat.nms.impl.NmsHandler_v1_8_R3;
import org.stellardev.anticheat.packet.PacketWrapperManager;
import org.stellardev.anticheat.packet.tracker.PacketTrackerManager;
import org.stellardev.anticheat.util.TransactionDebugger;
import org.stellardev.anticheat.util.math.FastMath;
import org.stellardev.anticheat.util.math.MathUtil;

public class AntiCheat extends JavaPlugin implements MathUtil {
    private static AntiCheat instance;
    private final String version = "1.0.8";
    private PacketTrackerManager packetTrackerManager;
    private PlayerDataManager playerDataManager;
    private AlertManager alertManager;
    private CommandManager commandManager;
    private PacketWrapperManager packetWrapperManager;
    private ClientBrandManager clientBrandManager;
    private ConfigManager configManager;
    private CheckManager checkManager;
    private LibraryManager libraryManager;
    private GuiManager guiManager;
    private ServerPacketListener serverPacketListener;
    private ClientPacketListener clientPacketListener;
    private ServerVersion serverVersion;
    private MinecraftVersion minecraftVersion;
    private boolean legacy17;
    private final long lagWarnTicks = 200L;
    private final long tpsTickInterval = 40L;
    private long lastTickNanos = System.currentTimeMillis();
    private long totalTicks;
    private long lastLagAlertNanos;
    private long lastLagSpikeNanos;
    private double tps = 20.0;
    private final List<Double> tpsSamples = new ArrayList<>(20);
    private boolean initialized = false;
    private boolean viaVersionEnabled;
    private boolean protocolSupportEnabled;
    private NmsHandler nmsHandler;

    @Override
    public void onEnable() {
        instance = this;
        ConsoleCommandSender console = instance.getServer().getConsoleSender();
        long startTime = System.currentTimeMillis();
        this.initNmsHandler();
        this.minecraftVersion = ProtocolLibrary.getProtocolManager().getMinecraftVersion();
        this.serverVersion = this.detectServerVersion();
        if (this.serverVersion == ServerVersion.v1_7_R4) {
            console.sendMessage(" ");
            console.sendMessage(" Buzz Anticheat:");
            console.sendMessage(" ");
            console.sendMessage(" 1.7 based servers are currently in beta. Issues");
            console.sendMessage(" may occur. Open a ticket for support or if you");
            console.sendMessage(" encounter any errors.");
            console.sendMessage(" ");
        }

        this.legacy17 = ProtocolLibrary.getProtocolManager().getMinecraftVersion().getVersion().equals("1.7.10") || this.serverVersion == ServerVersion.v1_7_R4;

        try {
            String protocolLibVersion = Bukkit.getPluginManager().getPlugin("ProtocolLib").getDescription().getVersion();
            if (this.legacy17) {
                if (!protocolLibVersion.equalsIgnoreCase("3.7.0-BETA")) {
                    console.sendMessage(" ");
                    console.sendMessage(" ProtocolLib Version Alert:");
                    console.sendMessage(" ");
                    console.sendMessage(" Buzz recommends to use ProtocolLib 3.7.0-BETA on 1.7 servers.");
                    console.sendMessage(" You are currently using " + protocolLibVersion);
                    console.sendMessage(" Different versions may cause issues.");
                    console.sendMessage(" ");
                }
            } else {
                int versionNumber = Integer.parseInt(protocolLibVersion.split("-")[0].replace(".", ""));
                if (versionNumber < 460) {
                    console.sendMessage(" ");
                    console.sendMessage(" ProtocolLib Version Alert:");
                    console.sendMessage(" ");
                    console.sendMessage(" Buzz recommends to use at least ProtocolLib 4.6.0 on 1.8 or above servers.");
                    console.sendMessage(" You are currently using " + protocolLibVersion);
                    console.sendMessage(" Older versions may cause issues.");
                    console.sendMessage(" ");
                }
            }
        } catch (Exception ignored) {
        }

        if (!instance.getDataFolder().exists()) {
            instance.getDataFolder().mkdir();
        }

        this.initManagers();
        this.registerPacketListeners();
        this.registerBukkitListeners();
        this.startTickTask();
        FastMath.init();
        if ((Boolean)this.configManager.getCheckSettings().getPrinterMode().getValue()) {
            System.out.println("Printer mode enabled, some blatant cheats might not get picked up as easily.");
        }

        if (!(Boolean)this.configManager.getCheckSettings().getMoveSetback().getValue()) {
            System.out.println("Setbacks disabled, this will make the anticheat vulnerable to ghost blocks and fly exploits.");
        }

        this.initialized = true;
        if (Bukkit.getPluginManager().isPluginEnabled("ViaVersion")) {
            try {
                Class.forName("us.myles.ViaVersion.api.Via");
                this.viaVersionEnabled = true;
            } catch (ClassNotFoundException ignored) {
            }
        } else if (Bukkit.getPluginManager().isPluginEnabled("ProtocolSupport")) {
            this.protocolSupportEnabled = true;
        }
    }

    public String getNmsPackageVersion() {
        String packageName = Bukkit.getServer().getClass().getPackage().getName();
        return packageName.substring(packageName.lastIndexOf(46) + 1);
    }

    public ServerVersion detectServerVersion() {
        String version = this.getNmsPackageVersion();
        if (version.startsWith("v1.7")) {
            return ServerVersion.v1_7_R4;
        } else if (version.startsWith("v1.8")) {
            return ServerVersion.v1_8_R3;
        } else if (version.startsWith("v1.11")) {
            return ServerVersion.v1_11_R1;
        } else if (version.startsWith("v1.12")) {
            return ServerVersion.v1_12_R1;
        } else if (version.startsWith("v1.13")) {
            return ServerVersion.v1_13_R1;
        } else if (version.startsWith("v1.14")) {
            return ServerVersion.v1_14_R1;
        } else if (version.startsWith("v1.15")) {
            return ServerVersion.v1_15_R2;
        } else {
            return version.startsWith("v1.16") ? ServerVersion.v1_16_R1 : ServerVersion.valueOf(Bukkit.getServer().getClass().getName().split("\\.")[3]);
        }
    }

    private void initManagers() {
        this.libraryManager = new LibraryManager();
        this.configManager = new ConfigManager();
        this.packetTrackerManager = new PacketTrackerManager();
        this.playerDataManager = new PlayerDataManager();
        this.alertManager = new AlertManager();
        this.commandManager = new CommandManager();
        this.packetWrapperManager = new PacketWrapperManager();
        this.clientBrandManager = new ClientBrandManager();
        this.checkManager = new CheckManager();
        this.configManager.getChecks().load();
        this.configManager.getChecks().save();
        this.guiManager = new GuiManager();
    }

    public void reloadConfigs() {
        this.configManager = new ConfigManager();
        this.configManager.getChecks().load();
        this.configManager.getChecks().save();
        this.getPlayerDataManager()
            .getAllPlayerData()
            .forEach(data -> data.getCheckHolder().getAllChecks().forEach(check -> check.setSettings(this.configManager.getCheckSettings())));

        for (Check check : this.getCheckManager().getGlobalCheckHolder().getAllChecks()) {
            ((Check)this.getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()))
                .setEnabled(this.configManager.getChecks().getBoolean(check.getIdentifier() + ".enabled", check.isEnabled()));
            ((Check)this.getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()))
                .setMaxVl(this.configManager.getChecks().getInt(check.getIdentifier() + ".punish-vl", check.getMaxVl()));
            ((Check)this.getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()))
                .setPunishable(this.configManager.getChecks().getBoolean(check.getIdentifier() + ".punish", check.isPunishable()));
            ((Check)this.getCheckManager().getGlobalCheckHolder().getCheck(check.getClass()))
                .setPunishType(PunishType.valueOf(this.configManager.getChecks().getString(check.getIdentifier() + ".punish-type", check.getPunishType().name())));
        }

        for (PlayerData data : getInstance().getPlayerDataManager().getAllPlayerData()) {
            for (Check check : data.getCheckHolder().getAllChecks()) {
                check.setEnabled(this.configManager.getChecks().getBoolean(check.getIdentifier() + ".enabled", check.isEnabled()));
                check.setMaxVl(this.configManager.getChecks().getInt(check.getIdentifier() + ".punish-vl", check.getMaxVl()));
                check.setPunishable(this.configManager.getChecks().getBoolean(check.getIdentifier() + ".punish", check.isPunishable()));
                check.setPunishType(
                    PunishType.valueOf(this.configManager.getChecks().getString(check.getIdentifier() + ".punish-type", check.getPunishType().name()))
                );
            }
        }

        this.guiManager = new GuiManager();
        this.commandManager = new CommandManager();
    }

    public void reloadGui() {
        this.guiManager = new GuiManager();
    }

    private void registerPacketListeners() {
        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
        this.serverPacketListener = new ServerPacketListener();
        this.clientPacketListener = new ClientPacketListener();
        Stream.of(this.serverPacketListener, this.clientPacketListener).forEach(protocolManager::addPacketListener);
    }

    private void startTickTask() {
        Bukkit.getScheduler()
            .scheduleSyncRepeatingTask(
                instance,
                () -> {
                    this.totalTicks++;
                    long now = System.nanoTime();
                    double deltaMillis = (now - this.lastTickNanos) / 1000000.0;
                    if (deltaMillis < 10.0 || deltaMillis > 250.0) {
                        this.lastLagSpikeNanos = now;
                        if (now - this.lastLagAlertNanos > 10000000000L && this.totalTicks > 200L) {
                            ConsoleCommandSender console = instance.getServer().getConsoleSender();
                            String prefix = ChatColor.RED + "[Buzz]";
                            console.sendMessage(prefix + ChatColor.AQUA + "");
                            console.sendMessage(
                                prefix + ChatColor.DARK_AQUA + " Developer debug: " + String.format("TPS: %.2f D: %.2f T: %d", this.tps, deltaMillis, this.totalTicks)
                            );
                            this.lastLagAlertNanos = now;
                        }
                    }

                    if (this.totalTicks > 100L) {
                        double instantTps = 1000.0 / deltaMillis;
                        this.tpsSamples.add(instantTps);
                        if (this.tpsSamples.size() >= 20) {
                            double average = this.getAverage(this.tpsSamples);
                            double stdDev = this.getStandardDeviation(this.tpsSamples);
                            this.tps = average;
                            this.tpsSamples.clear();
                        }
                    }

                    this.playerDataManager.getAllPlayerData().forEach(PlayerData::tick);
                    this.lastTickNanos = now;
                },
                1L,
                1L
            );
    }

    private void registerBukkitListeners() {
        Arrays.asList(new BukkitEventListener(), new GuiListener()).forEach(listener -> instance.getServer().getPluginManager().registerEvents(listener, instance));
    }

    public void shutdown() {
        if (this.initialized) {
            ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
            Stream.of(this.serverPacketListener, this.clientPacketListener).forEach(protocolManager::removePacketListener);
            this.configManager.getConfigs().forEach(ConfigFile::save);
        }
    }

    public boolean isServerLagging() {
        long now = System.nanoTime();
        return now - this.lastLagSpikeNanos < 250000000L || now - this.lastTickNanos > 250000000L;
    }

    public static AntiCheat getInstance() {
        return instance;
    }

    public AntiCheat getPlugin() {
        return instance;
    }

    public NmsHandler getNmsHandler() {
        return this.nmsHandler;
    }

    private void initNmsHandler() {
        TransactionDebugger.init(instance);
        String nmsVersion = "";

        try {
            nmsVersion = Bukkit.getServer().getClass().getPackage().getName().split("\\.")[3];
            switch (nmsVersion) {
                case "v1_8_R3":
                    this.nmsHandler = new NmsHandler_v1_8_R3();
                case "v1_7_R4":
                    return;
                default:
                    throw new ClassNotFoundException();
            }
        } catch (ClassNotFoundException | ClassCastException e) {
            throw new RuntimeException("Your server version " + nmsVersion + " isn't supported! Please report this!");
        }
    }

    public String getVersion() {
        return "1.0.8";
    }

    public PacketTrackerManager getPacketTrackerManager() {
        return this.packetTrackerManager;
    }

    public PlayerDataManager getPlayerDataManager() {
        return this.playerDataManager;
    }

    public AlertManager getAlertManager() {
        return this.alertManager;
    }

    public CommandManager getCommandManager() {
        return this.commandManager;
    }

    public PacketWrapperManager getPacketWrapperManager() {
        return this.packetWrapperManager;
    }

    public ClientBrandManager getClientBrandManager() {
        return this.clientBrandManager;
    }

    public ConfigManager getConfigManager() {
        return this.configManager;
    }

    public CheckManager getCheckManager() {
        return this.checkManager;
    }

    public LibraryManager getLibraryManager() {
        return this.libraryManager;
    }

    public GuiManager getGuiManager() {
        return this.guiManager;
    }

    public ServerPacketListener getServerPacketListener() {
        return this.serverPacketListener;
    }

    public ClientPacketListener getClientPacketListener() {
        return this.clientPacketListener;
    }

    public ServerVersion getServerVersion() {
        return this.serverVersion;
    }

    public MinecraftVersion getMinecraftVersion() {
        return this.minecraftVersion;
    }

    public boolean isLegacy17() {
        return this.legacy17;
    }

    public long getLagWarnTicks() {
        return 200L;
    }

    public long getTpsTickInterval() {
        return 40L;
    }

    public long getLastTickNanos() {
        return this.lastTickNanos;
    }

    public long getTotalTicks() {
        return this.totalTicks;
    }

    public long getLastLagAlertNanos() {
        return this.lastLagAlertNanos;
    }

    public long getLastLagSpikeNanos() {
        return this.lastLagSpikeNanos;
    }

    public double getTps() {
        return this.tps;
    }

    public List<Double> getTpsSamples() {
        return this.tpsSamples;
    }

    public boolean isInitialized() {
        return this.initialized;
    }

    public boolean isViaVersionEnabled() {
        return this.viaVersionEnabled;
    }

    public boolean isProtocolSupportEnabled() {
        return this.protocolSupportEnabled;
    }

    public void setConfigManager(ConfigManager configManager) {
        this.configManager = configManager;
    }

    public void setCheckManager(CheckManager checkManager) {
        this.checkManager = checkManager;
    }
}
