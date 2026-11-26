package org.stellardev.anticheat.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.ConsoleCommandSender;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.config.impl.CheckSettingsConfig;
import org.stellardev.anticheat.config.impl.ChecksConfig;
import org.stellardev.anticheat.config.impl.DatabaseConfig;
import org.stellardev.anticheat.config.impl.LanguageConfig;
import org.stellardev.anticheat.config.impl.MongoConfig;
import org.stellardev.anticheat.config.impl.MySQLConfig;

public class ConfigManager {
    private final List<ConfigFile> configs = new ArrayList<>();
    private CheckSettingsConfig checkSettingsConfig;
    private LanguageConfig languageConfig;
    private final MongoConfig mongoConfig;
    private final MySQLConfig mysqlConfig;
    private final DatabaseConfig databaseConfig;
    private final ChecksConfig checksConfig = new ChecksConfig();

    public ConfigManager() {
        this.configs
            .addAll(
                Arrays.asList(
                    this.databaseConfig = new DatabaseConfig(),
                    this.mysqlConfig = new MySQLConfig(),
                    this.mongoConfig = new MongoConfig(),
                    this.languageConfig = new LanguageConfig(),
                    this.checkSettingsConfig = new CheckSettingsConfig()
                )
            );
        this.loadAll();
        this.configs.add(this.checksConfig);
        this.validateMessages();
    }

    public void loadAll() {
        this.configs.forEach(ConfigFile::load);
    }

    public void validateMessages() {
        String alertMessage = this.checkSettingsConfig.getAlertMessage().getValue();
        if (!alertMessage.contains("%player%") || !alertMessage.contains("%check%") || !alertMessage.contains("%ping%") || !alertMessage.contains("%vl%")) {
            this.checkSettingsConfig.getAlertMessage().setValue("&b[AC] &e%player% &7failed &e%check% &b%ping% &7%vl%");
            ConsoleCommandSender console = AntiCheat.getInstance().getServer().getConsoleSender();
            console.sendMessage("[Buzz] alert-message has been reset to default. Missing necessary placeholders for proper debugging.");
            console.sendMessage("[Buzz] Please ensure alert-message contains %player%, %check%, %ping%, and %vl%");
        }

        String setbackMessage = this.checkSettingsConfig.getSetbackMessage().getValue();
        if (!setbackMessage.contains("%player%")
            || !setbackMessage.contains("%check%")
            || !setbackMessage.contains("%ping%")
            || !setbackMessage.contains("%setback%")) {
            this.checkSettingsConfig.getSetbackMessage().setValue("&b[AC] &e%player%'s &7position was corrected &e%check% &b%ping% %setback%");
            ConsoleCommandSender console = AntiCheat.getInstance().getServer().getConsoleSender();
            console.sendMessage("[Buzz] setback-message has been reset to default. Missing necessary placeholders for proper debugging.");
            console.sendMessage("[Buzz] Please ensure setback-message contains %player%, %check%, %ping%, and %setback%");
        }
    }

    public List<ConfigFile> getConfigs() {
        return this.configs;
    }

    public CheckSettingsConfig getCheckSettings() {
        return this.checkSettingsConfig;
    }

    public LanguageConfig getLanguage() {
        return this.languageConfig;
    }

    public MongoConfig getMongo() {
        return this.mongoConfig;
    }

    public MySQLConfig getMysql() {
        return this.mysqlConfig;
    }

    public DatabaseConfig getDatabase() {
        return this.databaseConfig;
    }

    public ChecksConfig getChecks() {
        return this.checksConfig;
    }
}
