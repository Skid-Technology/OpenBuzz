package org.stellardev.anticheat.command;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.command.SimpleCommandMap;
import org.stellardev.anticheat.command.impl.AlertsCommand;
import org.stellardev.anticheat.command.impl.ConfigCommand;
import org.stellardev.anticheat.command.impl.CpsCommand;
import org.stellardev.anticheat.command.impl.DebugCommand;
import org.stellardev.anticheat.command.impl.ExemptCommand;
import org.stellardev.anticheat.command.impl.GuiCommand;
import org.stellardev.anticheat.command.impl.HelpCommand;
import org.stellardev.anticheat.command.impl.InfoCommand;
import org.stellardev.anticheat.command.impl.LogsCommand;
import org.stellardev.anticheat.command.impl.MonitorSetbacksCommand;
import org.stellardev.anticheat.command.impl.TopCommand;
import org.stellardev.anticheat.util.ReflectionUtil;

public class CommandManager {
    private final List<SubCommand> subCommands = new ArrayList<>();

    public CommandManager() {
        try {
            this.subCommands.add(AlertsCommand.class.newInstance());
            this.subCommands.add(ConfigCommand.class.newInstance());
            this.subCommands.add(CpsCommand.class.newInstance());
            this.subCommands.add(DebugCommand.class.newInstance());
            this.subCommands.add(ExemptCommand.class.newInstance());
            this.subCommands.add(GuiCommand.class.newInstance());
            this.subCommands.add(HelpCommand.class.newInstance());
            this.subCommands.add(InfoCommand.class.newInstance());
            this.subCommands.add(LogsCommand.class.newInstance());
            this.subCommands.add(MonitorSetbacksCommand.class.newInstance());
            this.subCommands.add(TopCommand.class.newInstance());
        } catch (IllegalAccessException | InstantiationException ex) {
            ex.printStackTrace();
        }

        Server server = Bukkit.getServer();
        Field commandMapField = ReflectionUtil.getField(server.getClass(), "commandMap");
        SimpleCommandMap commandMap = (SimpleCommandMap)ReflectionUtil.getFieldValue(commandMapField, server);
        commandMap.register("sac", new BuzzCommand(this.subCommands));
    }

    public List<SubCommand> getSubCommands() {
        return this.subCommands;
    }
}
