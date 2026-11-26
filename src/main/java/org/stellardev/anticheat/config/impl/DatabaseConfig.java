package org.stellardev.anticheat.config.impl;

import org.stellardev.anticheat.config.ConfigFile;
import org.stellardev.anticheat.config.ConfigValue;

public class DatabaseConfig extends ConfigFile {
    public ConfigValue<String> databaseType = new ConfigValue<>("type", "NONE");

    public DatabaseConfig() {
        super("database");
    }

    public ConfigValue<String> getDatabaseType() {
        return this.databaseType;
    }
}
