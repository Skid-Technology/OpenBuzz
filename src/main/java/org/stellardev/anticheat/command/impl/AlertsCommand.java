package org.stellardev.anticheat.command.impl;

import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.manager.AlertManager;

@CommandInfo(name = "alerts", permission = "buzz.alerts", description = "Disables/enables alerts")
public class AlertsCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        AlertManager alertManager = this.plugin.getAlertManager();
        UUID uuid = player.getUniqueId();
        alertManager.toggleAlerts(uuid);
        String message = alertManager.hasAlertsEnabled(uuid) ? this.language.getAlertsEnabled() : this.language.getAlertsDisabled();
        player.sendMessage(message);
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
