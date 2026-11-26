package org.stellardev.anticheat.config.impl;

import org.stellardev.anticheat.config.ConfigFile;

public class MongoConfig extends ConfigFile {
    private boolean enabled;
    private String host;
    private int port;
    private String database;
    private boolean authEnabled;
    private String authDatabase;
    private String authUsername;
    private String authPassword;

    public MongoConfig() {
        super("mongodb");
    }

    @Override
    public void load() {
        super.load();
        this.addDefault("enabled", false);
        this.addDefault("host", "127.0.0.1");
        this.addDefault("port", 27017);
        this.addDefault("database", "buzz_db");
        this.addDefault("auth.enabled", false);
        this.addDefault("auth.database", "admin");
        this.addDefault("auth.username", "buzz");
        this.addDefault("auth.password", "buzz");
        this.enabled = this.getBoolean("enabled", false);
        this.host = this.getString("host", "127.0.0.1");
        this.port = this.getInt("port", 27017);
        this.database = this.getString("database", "buzz_db");
        this.authEnabled = this.getBoolean("auth.enabled", false);
        this.authDatabase = this.getString("auth.database", "admin");
        this.authUsername = this.getString("auth.username", "buzz");
        this.authPassword = this.getString("auth.password", "buzz");
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public String getHost() {
        return this.host;
    }

    public int getPort() {
        return this.port;
    }

    public String getDatabase() {
        return this.database;
    }

    public boolean isAuthEnabled() {
        return this.authEnabled;
    }

    public String getAuthDatabase() {
        return this.authDatabase;
    }

    public String getAuthUsername() {
        return this.authUsername;
    }

    public String getAuthPassword() {
        return this.authPassword;
    }
}
