package org.stellardev.anticheat.command.impl;

import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.manager.AlertManager;

@CommandInfo(name = "monitorsetbacks", permission = "buzz.alerts", description = "Disables/enables setback monitoring")
public class MonitorSetbacksCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        AlertManager alertManager = this.plugin.getAlertManager();
        UUID uuid = player.getUniqueId();
        alertManager.toggleSetbackMonitor(uuid);
        String message = alertManager.isMonitoringSetbacks(uuid) ? this.language.getMonitorSetbackEnabled() : this.language.getMonitorSetbackDisabled();
        player.sendMessage(message);
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
