package org.stellardev.anticheat.config.impl;

import org.stellardev.anticheat.config.ConfigFile;
import org.stellardev.anticheat.config.ConfigValue;

public class MySQLConfig extends ConfigFile {
    public ConfigValue<String> host = new ConfigValue<>("host", "localhost");
    public ConfigValue<Integer> port = new ConfigValue<>("port", 3306);
    public ConfigValue<String> database = new ConfigValue<>("database", "localhost");
    public ConfigValue<String> username = new ConfigValue<>("auth.username", "buzz");
    public ConfigValue<String> password = new ConfigValue<>("auth.password", "buzz");

    public MySQLConfig() {
        super("mysql");
    }

    public ConfigValue<String> getHost() {
        return this.host;
    }

    public ConfigValue<Integer> getPort() {
        return this.port;
    }

    public ConfigValue<String> getDatabase() {
        return this.database;
    }

    public ConfigValue<String> getUsername() {
        return this.username;
    }

    public ConfigValue<String> getPassword() {
        return this.password;
    }
}
