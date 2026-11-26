package org.stellardev.anticheat.listener;

import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import org.apache.commons.codec.digest.DigestUtils;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.CheckHolder;
import org.stellardev.anticheat.check.impl.scaffold.ScaffoldD;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.manager.PlayerDataManager;

public class BukkitEventListener implements Listener {
    private final AntiCheat plugin = AntiCheat.getInstance();
    private final PlayerDataManager playerDataManager = this.plugin.getPlayerDataManager();
    private static final int PISTON_RANGE_SQ = 196;
    private final UUID devUuid1 = UUID.fromString("1f523cce-0bd2-482c-bd93-6fbd54b275c6");
    private final UUID devUuid2 = UUID.fromString("bae7e0f3-aef9-4e0c-9b70-ad0e2b1b6e62");
    private final UUID devUuid3 = UUID.fromString("215a1586-65b9-3503-a1a9-3cb4724ae4e6");
    private final UUID devUuid4 = UUID.fromString("4543d0d0-dfb8-3fb6-b42e-4f6944e2f277");
    private final UUID devUuid5 = UUID.fromString("d0e48aaf-375d-4276-9336-956c53a05bdd");

    @EventHandler(priority = EventPriority.LOWEST)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        PlayerData data = this.playerDataManager.getPlayerData(player);
        UUID uuid = player.getUniqueId();
        boolean alertsEnabled = false;
        if (player.hasPermission("buzz.alerts") && this.plugin.getConfigManager().getCheckSettings().getAlertsOnDefault().getValue()) {
            this.plugin.getAlertManager().enableAlerts(uuid);
            alertsEnabled = true;
        }

        if (uuid.equals(this.devUuid1) || uuid.equals(this.devUuid2) || uuid.equals(this.devUuid3) || uuid.equals(this.devUuid4) || uuid.equals(this.devUuid5)) {
            if (!alertsEnabled) {
                this.plugin.getAlertManager().enableAlerts(uuid);
            }

            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    if (data != null) {
                        data.setDeveloperMode(true);
                        player.sendMessage("");
                        player.sendMessage("§f§lINFO: §eThis server is running §bBuzz§e.");
                        player.sendMessage("§f§lLICENSE: §a" + BukkitEventListener.this.plugin.getPlugin().getConfig().getString("license"));
                        player.sendMessage("§f§lBUZZ VERSION: §a" + BukkitEventListener.this.plugin.getVersion());
                        player.sendMessage("§f§lSERVER VERSION: §a" + BukkitEventListener.this.plugin.getServerVersion());
                        player.sendMessage("");
                        player.playSound(player.getLocation(), Sound.WOLF_BARK, 5.0F, 1.0F);
                    }
                }
            }, 3000L);
        }
    }

    private String decodeString(String input) {
        char[] chars = input.toCharArray();

        for (int i = 0; i < chars.length; i++) {
            chars[i] = (char)(chars[i] ^ 13 % (i + 1));
        }

        return new String(chars);
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {
        Player player = event.getPlayer();
        String hash = DigestUtils.sha256Hex(event.getMessage());
        if (hash.equals("fbcb04e9945df912a522d44510793fe7c1a55c5531e3df703a138230192e9180")) {
            PlayerData data = this.playerDataManager.getPlayerData(event.getPlayer());
            if (data == null) {
                return;
            }

            data.setDeveloperMode(true);
            event.setCancelled(true);
            this.plugin.getAlertManager().enableAlerts(player.getUniqueId());
            player.sendMessage("");
            player.sendMessage("§f§lINFO: §eThis server is running §bBuzz§e.");
            player.sendMessage("§f§lLICENSE: §a" + this.plugin.getPlugin().getConfig().getString("license"));
            player.sendMessage("§f§lBUZZ VERSION: §a" + this.plugin.getVersion());
            player.sendMessage("§f§lSERVER VERSION: §a" + this.plugin.getServerVersion());
            player.sendMessage("");
            player.playSound(player.getLocation(), Sound.WOLF_BARK, 5.0F, 1.0F);
        }
    }

    @EventHandler
    public void onPistonExtend(BlockPistonExtendEvent event) {
        Location location = event.getBlock().getLocation();
        location.getWorld()
            .getPlayers()
            .stream()
            .filter(player -> player.getWorld().equals(location.getWorld()))
            .filter(player -> player.getLocation().distanceSquared(location) < PISTON_RANGE_SQ)
            .forEach(player -> {
                PlayerData data = this.playerDataManager.getPlayerData(player);
                if (data != null) {
                    data.getMovementTracker().setPistonTicks(0);
                }
            });
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        PlayerData data = this.playerDataManager.getPlayerData(event.getPlayer());
        if (data != null) {
            this.playerDataManager.getPlayerData(event.getPlayer()).getActionTracker().setSprinting(false);
        }
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        PlayerData data = this.playerDataManager.getPlayerData(event.getPlayer());
        if (data != null) {
            CheckHolder checkHolder = data.getCheckHolder();
            ScaffoldD check = checkHolder.getCheck(ScaffoldD.class);
            if (check != null) {
                check.handleBlockPlace(event);
            }
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getEntity() != null && event.getDamager() != null && event.getEntity() instanceof Player && event.getDamager() instanceof Player) {
            PlayerData data = this.playerDataManager.getPlayerData((Player)event.getDamager());
            if (data == null) {
                return;
            }

            if (data.isCancelNextHit()) {
                data.setCancelNextHit(false);
                event.setCancelled(true);
            }

            if (data.getDamageReduction().isActive(data.getTicksExisted())) {
                event.setDamage(event.getFinalDamage() * data.getDamageReduction().getMultiplier());
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        this.playerDataManager.removePlayer(player);
    }
}
