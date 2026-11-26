package org.stellardev.anticheat.command.impl;

import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.client.ClientBrand;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.data.PlayerData;

@CommandInfo(name = "info", description = "View players information", permission = "buzz.info")
public class InfoCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        if (args.length != 2) {
            player.sendMessage("§cYou need to specify a player!");
        } else {
            try {
                Player targetPlayer = Bukkit.getPlayer(args[1]);
                PlayerData data = this.plugin.getPlayerDataManager().getPlayerData(targetPlayer);
                StringBuilder message = new StringBuilder();
                message.append("\n§6").append(targetPlayer.getName()).append("'s Information:\n");
                message.append("\n§f- §6Username: §e").append(targetPlayer.getName());
                message.append("\n§f- §6Version: §e").append(data.getClientVersion().getDisplayName());
                String brand = data.getClientBrand() == ClientBrand.CUSTOM ? data.getClientBrand().getCustomBrand() : data.getClientBrand().getDisplayName();
                message.append("\n§f- §6Client: §e").append(brand);
                message.append("\n§f- §6Ping: §e").append(data.getConnectionTracker().getPing());
                message.append("\n§f- §6AutoClicker score §7(§cEXPERIMENTAL§7) §6: §e").append(String.format("%.2f", data.getAutoClickerScore()));
                message.append("\n");
                player.sendMessage(message.toString());
            } catch (Exception ex) {
                player.sendMessage("§cInvalid player");
            }
        }
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
