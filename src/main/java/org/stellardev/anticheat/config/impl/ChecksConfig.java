package org.stellardev.anticheat.config.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.InvalidConfigurationException;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.check.CheckHolder;
import org.stellardev.anticheat.check.PunishType;
import org.stellardev.anticheat.config.ConfigFile;
import org.stellardev.anticheat.config.ConfigValue;

public class ChecksConfig extends ConfigFile {
    public final List<ConfigValue<Boolean>> booleanValues = new ArrayList<>();
    public final List<ConfigValue<Integer>> integerValues = new ArrayList<>();
    public final List<ConfigValue<String>> stringValues = new ArrayList<>();

    public ChecksConfig() {
        super("checks");
    }

    @SuppressWarnings("unchecked")
    @Override
    public void load() {
        super.load();
        CheckHolder globalHolder = AntiCheat.getInstance().getCheckManager().getGlobalCheckHolder();
        globalHolder.getAllChecks().forEach(check -> {
            String id = check.getIdentifier();
            boolean enabled = this.yaml.contains(id + ".enabled") ? this.yaml.getBoolean(id + ".enabled") : check.isEnabled();
            this.booleanValues.add(new ConfigValue<>(id + ".enabled", enabled));
            boolean punish = this.yaml.contains(id + ".punish") ? this.yaml.getBoolean(id + ".punish") : check.isPunishable();
            this.booleanValues.add(new ConfigValue<>(id + ".punish", punish));
            int maxVl = this.yaml.contains(id + ".punish-vl") ? this.yaml.getInt(id + ".punish-vl") : check.getMaxVl();
            this.integerValues.add(new ConfigValue<>(id + ".punish-vl", maxVl));
            String punishType = this.yaml.contains(id + ".punish-type") ? this.yaml.getString(id + ".punish-type") : check.getPunishType().name();
            this.stringValues.add(new ConfigValue<>(id + ".punish-type", punishType));
            check.setEnabled(enabled);
            check.setPunishable(punish);
            check.setMaxVl(maxVl);
            check.setPunishType(PunishType.valueOf(punishType));
        });
        this.values.addAll(this.booleanValues);
        this.values.addAll(this.integerValues);
        this.values.addAll(this.stringValues);
        this.values.forEach(configValue -> this.addDefault(configValue.getPath(), configValue.getValue()));
        this.values.forEach(configValue -> {
            ConfigValue<Object> raw = (ConfigValue<Object>)configValue;
            raw.setValue(this.yaml.get(raw.getPath(), raw.getValue()));
        });
        this.save();

        try {
            this.yaml.load(this.file);
        } catch (IOException | InvalidConfigurationException ex) {
            ex.printStackTrace();
        }

        this.yaml.options().copyDefaults(true).copyHeader(true);
    }
}
