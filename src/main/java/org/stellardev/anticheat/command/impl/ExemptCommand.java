package org.stellardev.anticheat.command.impl;

import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.data.PlayerData;

@CommandInfo(name = "exempt", usage = "<player>", permission = "buzz.bypass", description = "Exempts <player> from the anticheat", allowConsole = true)
public class ExemptCommand extends SubCommand {
    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
        if (target == null && args.length > 1) {
            sender.sendMessage(this.language.getPlayerNotFound().replace("{player}", args[1]));
        } else if (target != null || !(sender instanceof ConsoleCommandSender)) {
            PlayerData data = this.plugin.getPlayerDataManager().getPlayerData(target != null ? target : (Player)sender);
            if (data != null) {
                data.setExempt(!data.isExempt());
                boolean exempt = data.isExempt();
                String message;
                if (target != null) {
                    message = exempt
                        ? this.language.getExemptPlayer().replace("{player}", target.getName())
                        : this.language.getUnexemptPlayer().replace("{player}", target.getName());
                } else {
                    message = exempt ? this.language.getExemptSelf() : this.language.getUnexemptSelf();
                }

                data.getCheckHolder().getAllChecks().forEach(check -> check.setBuffer(0.0));
                sender.sendMessage(message);
            }
        }
    }

    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        this.executeConsole(player, target, args);
    }
}
