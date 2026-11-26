package org.stellardev.anticheat.command.impl;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;

@CommandInfo(name = "logs", description = "Displays logs for a player", permission = "buzz.logs", allowConsole = true)
public class LogsCommand extends SubCommand {
    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
        if (args.length != 2 && args.length != 3) {
            sender.sendMessage("§c/buzz logs <player> [page]");
        } else {
            sender.sendMessage("§cNot connected to a database.");
        }
    }

    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        this.executeConsole(player, target, args);
    }
}
