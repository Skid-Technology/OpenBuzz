package org.stellardev.anticheat.command.impl;

import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.data.PlayerData;

@CommandInfo(name = "top", permission = "buzz.top", description = "List players with highest violation counts")
public class TopCommand extends SubCommand {
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        Map<PlayerData, Integer> violationTotals = new HashMap<>();
        player.sendMessage(this.colorize("&f&lTop Players"));
        player.sendMessage(this.colorize("&7&oDisplaying the top 10 players with the highest total violations"));
        this.plugin
            .getPlayerDataManager()
            .getAllPlayerData()
            .forEach(
                data -> violationTotals.put(data, data.getCheckHolder().getAllChecks().stream().mapToInt(check -> check.getVl() > 0.0 ? (int)check.getVl() : 0).sum())
            );
        violationTotals.entrySet()
            .stream()
            .sorted(Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(10L)
            .collect(Collectors.toMap(Entry::getKey, Entry::getValue, (a, b) -> a, LinkedHashMap::new))
            .forEach((data, totalVl) -> player.sendMessage(this.colorize(" &f&l-&e " + data.getPlayer().getName() + " &b" + totalVl + " VL")));
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }

    private String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
