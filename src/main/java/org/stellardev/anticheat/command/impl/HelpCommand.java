package org.stellardev.anticheat.command.impl;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.util.ChatColorUtil;

@CommandInfo(name = "help", permission = "buzz.help", description = "Displays a help menu")
public class HelpCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        StringBuilder message = new StringBuilder();
        message.append("\n");
        message.append(ChatColorUtil.B_GOLD).append("[Buzz] Commands").append(ChatColorUtil.YELLOW).append("\n");
        this.plugin
            .getCommandManager()
            .getSubCommands()
            .forEach(
                subCommand -> message.append(ChatColorUtil.GOLD)
                    .append("/buzz ")
                    .append(subCommand.getName())
                    .append(ChatColorUtil.GRAY)
                    .append(" - ")
                    .append(ChatColorUtil.YELLOW)
                    .append(subCommand.getDescription())
                    .append("\n")
            );
        message.append(" \n");
        player.sendMessage(message.toString());
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
