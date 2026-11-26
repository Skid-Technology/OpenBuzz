package org.stellardev.anticheat.command;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.config.impl.LanguageConfig;

public abstract class SubCommand {
    protected final AntiCheat plugin = AntiCheat.getInstance();
    protected final LanguageConfig language = this.plugin.getConfigManager().getLanguage();
    private String name;
    private String permission;
    private String description;
    private boolean allowConsole;

    public SubCommand() {
        Class<?> clazz = this.getClass();
        if (!clazz.isAnnotationPresent(CommandInfo.class)) {
            this.plugin.getPlugin().getLogger().warning(String.format("Malformed check class %s", clazz.getSimpleName()));
        } else {
            CommandInfo info = clazz.getAnnotation(CommandInfo.class);
            this.name = info.name();
            this.permission = info.permission();
            this.description = info.description();
            this.allowConsole = info.allowConsole();
        }
    }

    public abstract void executePlayer(Player sender, Player target, String[] args);

    public abstract void executeConsole(CommandSender sender, Player target, String[] args);

    public AntiCheat getPlugin() {
        return this.plugin;
    }

    public LanguageConfig getLanguage() {
        return this.language;
    }

    public String getName() {
        return this.name;
    }

    public String getPermission() {
        return this.permission;
    }

    public String getDescription() {
        return this.description;
    }

    public boolean isAllowConsole() {
        return this.allowConsole;
    }
}
