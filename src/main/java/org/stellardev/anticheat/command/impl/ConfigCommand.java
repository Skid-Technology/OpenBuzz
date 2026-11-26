package org.stellardev.anticheat.command.impl;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.command.CommandInfo;
import org.stellardev.anticheat.command.SubCommand;
import org.stellardev.anticheat.config.ConfigManager;
import org.stellardev.anticheat.config.ConfigValue;
import org.stellardev.anticheat.util.ChatColorUtil;

@CommandInfo(name = "config", permission = "buzz.config", description = "Change config")
public class ConfigCommand extends SubCommand {
    @SuppressWarnings("unchecked")
    @Override
    public void executePlayer(Player player, Player target, String[] args) {
        int length = args.length;
        if (length <= 1) {
            StringBuilder usage = new StringBuilder(ChatColorUtil.RED);
            usage.append("Invalid usage.").append("\n");
            usage.append("/buzz config reload").append("\n");
            usage.append("/buzz config values").append("\n");
            usage.append("/buzz config modify [path] [value]").append("\n");
            player.sendMessage(usage.toString());
        } else {
            switch (length) {
                case 2:
                    switch (args[1].toLowerCase()) {
                        case "reload":
                            long start = System.currentTimeMillis();
                            player.sendMessage(
                                ChatColor.translateAlternateColorCodes('&', "&7&oWarning: Reloading configs on a live server could result in false flags.")
                            );
                            player.sendMessage(ChatColorUtil.YELLOW + "Starting config reload...");
                            this.plugin.reloadConfigs();
                            player.sendMessage(ChatColorUtil.GREEN + "Finished! Reloaded config in " + (System.currentTimeMillis() - start) + "ms.");
                            return;
                        case "values":
                            StringBuilder valuesText = new StringBuilder();
                            this.plugin
                                .getConfigManager()
                                .getCheckSettings()
                                .getValues()
                                .forEach(configValue -> valuesText.append(configValue.getPath()).append(": ").append(configValue.getValue()).append("\n"));
                            player.sendMessage(valuesText.toString());
                            return;
                        case "checks":
                            StringBuilder checksText = new StringBuilder();
                            this.plugin
                                .getConfigManager()
                                .getChecks()
                                .getValues()
                                .forEach(configValue -> checksText.append(configValue.getPath()).append(": ").append(configValue.getValue()).append("\n"));
                            player.sendMessage(checksText.toString());
                            return;
                        default:
                            return;
                    }
                case 4:
                    switch (args[1].toLowerCase()) {
                        case "modify":
                            String path = args[2];
                            String rawValue = args[3];
                            ConfigManager configManager = this.plugin.getConfigManager();
                            configManager.getCheckSettings()
                                .getValues()
                                .stream()
                                .filter(configValue -> configValue.getPath().equalsIgnoreCase(path))
                                .findFirst()
                                .ifPresent(
                                    configValue -> {
                                        ConfigValue<Object> mutableValue = (ConfigValue<Object>)configValue;
                                        Class<?> type = mutableValue.getType();

                                        try {
                                            if (type == Double.class) {
                                                mutableValue.setValue(Double.parseDouble(rawValue));
                                            } else if (type == Boolean.class) {
                                                mutableValue.setValue(Boolean.parseBoolean(rawValue));
                                            } else if (type == Integer.class) {
                                                mutableValue.setValue(Integer.parseInt(rawValue));
                                            }
                                        } catch (Exception ex) {
                                            player.sendMessage(
                                                ChatColorUtil.RED
                                                    + "Unable to set "
                                                    + ChatColorUtil.WHITE
                                                    + path
                                                    + ChatColorUtil.RED
                                                    + " to "
                                                    + ChatColorUtil.WHITE
                                                    + rawValue
                                            );
                                            return;
                                        }

                                        player.sendMessage(
                                            ChatColorUtil.GREEN
                                                + "Set "
                                                + ChatColorUtil.WHITE
                                                + path
                                                + ChatColorUtil.GREEN
                                                + " to "
                                                + ChatColorUtil.WHITE
                                                + rawValue
                                        );
                                        configManager.getCheckSettings().save();
                                        configManager.getCheckSettings().load();
                                    }
                                );
                            return;
                        default:
                            return;
                    }
                default:
                    StringBuilder usage = new StringBuilder(ChatColorUtil.RED);
                    usage.append("Invalid usage.").append("\n");
                    usage.append("/buzz config reload").append("\n");
                    usage.append("/buzz config values").append("\n");
                    usage.append("/buzz config modify <path> <value>").append("\n");
                    player.sendMessage(usage.toString());
            }
        }
    }

    @Override
    public void executeConsole(CommandSender sender, Player target, String[] args) {
    }
}
