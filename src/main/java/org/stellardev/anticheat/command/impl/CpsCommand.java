package org.stellardev.anticheat.command.impl;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.data.tracker.ActionTracker;

@CommandInfo(name = "cps", description = "View cps information", permission = "buzz.gui.cps")
public class CpsCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        if (args.length != 2) {
            this.plugin.getGuiManager().getMainGui().cpsGui.refresh();
            this.plugin.getGuiManager().getMainGui().cpsGui.open(player);
        } else {
            try {
                Player targetPlayer = Bukkit.getPlayer(args[1]);
                ActionTracker actionTracker = this.plugin.getPlayerDataManager().getPlayerData(targetPlayer).getActionTracker();
                player.sendMessage("§f§lCPS Information");
                player.sendMessage("§b" + targetPlayer.getName());
                player.sendMessage("§7Highest:§f " + actionTracker.getHighestCps());
                player.sendMessage("§7Recent:§f " + actionTracker.getRecentCps());
            } catch (Exception ex) {
                player.sendMessage("§cInvalid player");
            }
        }
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
