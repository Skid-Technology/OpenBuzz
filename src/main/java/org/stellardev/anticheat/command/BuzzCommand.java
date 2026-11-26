package org.stellardev.anticheat.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.data.PlayerData;

public class BuzzCommand extends Command {
    private final AntiCheat plugin = AntiCheat.getInstance();
    private final List<String> subCommands = new ArrayList<>();
    private final List<String> configSubArgs = Arrays.asList("reload", "values", "modify");

    public BuzzCommand(List<SubCommand> subCommandList) {
        super("buzz");
        this.setUsage("Usage: /buzz <subcommand> [player]");
        this.setAliases(Arrays.asList("stellarac", "stellaranticheat", "anticheat"));
        this.subCommands.clear();

        for (SubCommand subCommand : subCommandList) {
            this.subCommands.add(subCommand.getName());
        }
    }

    @Override
    public boolean execute(CommandSender sender, String label, String[] args) {
        if (!(sender instanceof Player)) {
            String name = args.length == 0 ? "help" : args[0].toLowerCase();
            SubCommand subCommand = this.plugin.getCommandManager().getSubCommands().stream().filter(cmd -> cmd.getName().equals(name)).findFirst().orElse(null);
            if (subCommand != null && !subCommand.isAllowConsole()) {
                sender.sendMessage("Only players can use this command.");
                return true;
            }

            if (subCommand == null) {
                subCommand = this.plugin.getCommandManager().getSubCommands().stream().filter(cmd -> cmd.getName().equals("help")).findFirst().orElse(null);
            }

            Player target = args.length > 1 ? this.plugin.getServer().getPlayer(args[1]) : null;
            subCommand.executeConsole(sender, target, args);
        } else {
            Player player = (Player)sender;
            PlayerData data = this.plugin.getPlayerDataManager().getPlayerData(player);
            if (data == null) {
                return true;
            }

            if (!player.hasPermission("buzz.command") && !data.isDeveloperMode()) {
                sender.sendMessage(this.plugin.getConfigManager().getLanguage().getNoPermission());
                return true;
            }

            String name = args.length == 0 ? "help" : args[0].toLowerCase();
            SubCommand subCommand = this.plugin.getCommandManager().getSubCommands().stream().filter(cmd -> cmd.getName().equals(name)).findFirst().orElse(null);
            if (subCommand == null) {
                subCommand = this.plugin.getCommandManager().getSubCommands().stream().filter(cmd -> cmd.getName().equals("help")).findFirst().orElse(null);
            }

            if (!player.hasPermission(subCommand.getPermission()) && !data.isDeveloperMode()) {
                sender.sendMessage(this.plugin.getConfigManager().getLanguage().getNoPermission());
                return true;
            }

            Player target = args.length > 1 ? this.plugin.getServer().getPlayer(args[1]) : null;
            subCommand.executePlayer(player, target, args);
        }

        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String alias, String[] args) {
        if (sender instanceof Player) {
            if (args.length == 1) {
                List<String> matches = new ArrayList<>();

                for (String name : this.subCommands) {
                    if (name.startsWith(args[0]) || args[0].isEmpty()) {
                        matches.add(name);
                    }
                }

                return matches;
            }

            if (args.length == 2) {
                String sub = args[0];
                if (sub.equalsIgnoreCase("config")) {
                    List<String> matches = new ArrayList<>();

                    for (String opt : this.configSubArgs) {
                        if (opt.startsWith(args[1]) || args[1].isEmpty()) {
                            matches.add(opt);
                        }
                    }

                    return matches;
                }

                if (sub.equalsIgnoreCase("info") || sub.equalsIgnoreCase("cps") || sub.equalsIgnoreCase("exempt") || sub.equalsIgnoreCase("logs")) {
                    List<String> matches = new ArrayList<>();

                    for (Player online : Bukkit.getOnlinePlayers()) {
                        if (online.getName().startsWith(args[1]) || args[1].isEmpty()) {
                            matches.add(online.getName());
                        }
                    }

                    return matches;
                }
            }
        }

        return null;
    }

    public List<String> tabComplete(CommandSender sender, String[] args) {
        if (sender instanceof Player) {
            if (args.length == 1) {
                List<String> matches = new ArrayList<>();

                for (String name : this.subCommands) {
                    if (name.startsWith(args[0]) || args[0].isEmpty()) {
                        matches.add(name);
                    }
                }

                return matches;
            }

            if (args.length == 2) {
                String sub = args[0];
                if (sub.equalsIgnoreCase("config")) {
                    List<String> matches = new ArrayList<>();

                    for (String opt : this.configSubArgs) {
                        if (opt.startsWith(args[1]) || args[1].isEmpty()) {
                            matches.add(opt);
                        }
                    }

                    return matches;
                }

                if (sub.equalsIgnoreCase("cps") || sub.equalsIgnoreCase("exempt") || sub.equalsIgnoreCase("logs")) {
                    List<String> matches = new ArrayList<>();

                    for (Player online : Bukkit.getOnlinePlayers()) {
                        if (online.getName().startsWith(args[1]) || args[1].isEmpty()) {
                            matches.add(online.getName());
                        }
                    }

                    return matches;
                }
            }
        }

        return null;
    }
}
