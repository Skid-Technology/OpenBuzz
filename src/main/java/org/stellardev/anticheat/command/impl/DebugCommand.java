package org.stellardev.anticheat.command.impl;

import java.util.UUID;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.manager.AlertManager;

@CommandInfo(name = "debug", permission = "buzz.alerts", description = "Disables/enables debug monitoring")
public class DebugCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        if (args.length != 2) {
            player.sendMessage("§c/buzz debug <check_identifier>");
        } else {
            AlertManager alertManager = this.plugin.getAlertManager();
            UUID uuid = player.getUniqueId();
            alertManager.toggleDebug(uuid, args[1]);
            String message = alertManager.isDebugging(uuid, args[1]) ? "§aDebug has been enabled" : "§cDebug has been disabled";
            player.sendMessage(message);
        }
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
