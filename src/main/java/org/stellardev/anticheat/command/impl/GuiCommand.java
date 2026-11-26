package org.stellardev.anticheat.command.impl;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;

@CommandInfo(name = "gui", description = "Opens the gui", permission = "buzz.gui")
public class GuiCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        this.plugin.getGuiManager().getMainGui().open(player);
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
