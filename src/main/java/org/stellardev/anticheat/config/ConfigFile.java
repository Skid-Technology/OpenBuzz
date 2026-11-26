package org.stellardev.anticheat.config;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.ChatColor;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.stellardev.anticheat.AntiCheat;

public abstract class ConfigFile {
    protected final File dataFolder = AntiCheat.getInstance().getPlugin().getDataFolder();
    protected final YamlConfiguration yaml = new YamlConfiguration();
    protected final File file;
    protected final List<ConfigValue<?>> values = new ArrayList<>();

    public ConfigFile(String name) {
        this.file = new File(this.dataFolder, name + ".yml");
    }

    @SuppressWarnings("unchecked")
    public void load() {
        this.values.clear();
        Arrays.stream(this.getClass().getDeclaredFields())
            .filter(field -> ConfigValue.class.isAssignableFrom(field.getType()))
            .forEach(field -> {
                try {
                    this.values.add((ConfigValue<?>)field.get(this));
                } catch (IllegalAccessException ex) {
                    ex.printStackTrace();
                }
            });
        this.values.forEach(configValue -> this.addDefault(configValue.getPath(), configValue.getValue()));
        if (this.file.exists()) {
            try {
                this.yaml.load(this.file);
            } catch (IOException | InvalidConfigurationException ex) {
                ex.printStackTrace();
            }

            this.yaml.options().copyDefaults(true).copyHeader(true);
            this.values.forEach(configValue -> {
                ConfigValue<Object> raw = (ConfigValue<Object>)configValue;
                Object loaded = this.yaml.get(raw.getPath(), raw.getValue());
                if (raw.getType() == Double.class && loaded.getClass() == Integer.class) {
                    raw.setValue(Double.parseDouble(String.valueOf(loaded)));
                } else {
                    raw.setValue(this.yaml.get(raw.getPath(), raw.getValue()));
                }
            });
        }

        this.save();
    }

    public void save() {
        this.values.forEach(configValue -> this.setValue(configValue.getPath(), configValue.getValue()));

        try {
            this.yaml.save(this.file);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    protected void addDefault(String path, Object value) {
        this.yaml.addDefault(path, value);
    }

    protected void setValue(String path, Object value) {
        this.yaml.set(path, value);
    }

    public String getString(String path, String def) {
        return this.colorize(this.yaml.getString(path, def));
    }

    public boolean getBoolean(String path, boolean def) {
        return this.yaml.getBoolean(path, def);
    }

    public int getInt(String path, int def) {
        return this.yaml.getInt(path, def);
    }

    public double getDouble(String path, double def) {
        return this.yaml.getDouble(path, def);
    }

    protected String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public List<ConfigValue<?>> getValues() {
        return this.values;
    }
}
