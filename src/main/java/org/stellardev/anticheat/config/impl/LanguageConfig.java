package org.stellardev.anticheat.config.impl;

import org.stellardev.anticheat.config.ConfigFile;

public class LanguageConfig extends ConfigFile {
    private String noPermission;
    private String alert;
    private String ban;
    private String playerNotFound;
    private String alertsEnabled;
    private String alertsDisabled;
    private String monitorSetbackEnabled;
    private String monitorSetbackDisabled;
    private String exemptPlayer;
    private String unexemptPlayer;
    private String exemptSelf;
    private String unexemptSelf;
    private String toggleCheck;
    private String toggleCheckPunishments;
    private String toggleCheckPunishmentType;

    public LanguageConfig() {
        super("language");
    }

    @Override
    public void load() {
        super.load();
        this.addDefault("no-permission", "&cNo permission.");
        this.addDefault("player-not-found", "&cUnable to find &4{player}&c.");
        this.addDefault("alerts-enabled", "&aEnabled Buzz alerts.");
        this.addDefault("alerts-disabled", "&cDisabled Buzz alerts.");
        this.addDefault("monitorSetback-enabled", "&aEnabled Buzz setbacks monitor.");
        this.addDefault("monitorSetback-disabled", "&cDisabled Buzz setbacks monitor.");
        this.addDefault("exempt-player", "&a{player} is now exempted.");
        this.addDefault("unexempt-player", "&c{player} is no longer exempted.");
        this.addDefault("exempt-self", "&aYou are now exempted.");
        this.addDefault("unexempt-self", "&cYou are no longer exempted.");
        this.addDefault("alert", "&b[SAC] &e{player} &7failed &e{check} {type} &7VL {vl}");
        this.addDefault("ban", "&b[SAC] &e{player} &7was banned for &e'Unfair Advantage'&7.");
        this.addDefault("toggle-check", "&b{check}&e has been toggled {status}");
        this.addDefault("toggle-check-punishments", "&ePunishments for &b{check}&e have been toggled {status}");
        this.addDefault("toggle-check-punishment-type", "&ePunishment type for &b{check}&e has been set to {status}");
        this.noPermission = this.getString("no-permission", "&cNo permission.");
        this.playerNotFound = this.getString("player-not-found", "&cUnable to find &4{player}&c.");
        this.alertsEnabled = this.getString("alerts-enabled", "&aEnabled Buzz alerts.");
        this.alertsDisabled = this.getString("alerts-disabled", "&cDisabled Buzz alerts.");
        this.monitorSetbackEnabled = this.getString(
            "monitorSetback-enabled", "&aEnabled Buzz setbacks monitor. (This command should only be used for debugging purpose)"
        );
        this.monitorSetbackDisabled = this.getString("monitorSetback-disabled", "&aDisabled Buzz setbacks monitor.");
        this.exemptPlayer = this.getString("exempt-player", "&a{player} is now exempted.");
        this.unexemptPlayer = this.getString("unexempt-player", "&c{player} is no longer exempted.");
        this.exemptSelf = this.getString("exempt-self", "&aYou are now exempted.");
        this.unexemptSelf = this.getString("unexempt-self", "&cYou are no longer exempted.");
        this.alert = this.getString("alert", "&b[Buzz] &e{player} &7failed &e{check} {type} &7VL {vl}");
        this.ban = this.getString("ban", "&b[Buzz] &e{player} &7was banned for &e'Unfair Advantage'&7.");
        this.toggleCheck = this.getString("toggle-check", "&b{check}&e has been toggled {status}");
        this.toggleCheckPunishments = this.getString("toggle-check-punishments", "&ePunishments for &b{check}&e have been toggled {status}");
        this.toggleCheckPunishmentType = this.getString("toggle-check-punishment-type", "&ePunishment type for &b{check}&e has been set to {status}");
    }

    public String getNoPermission() {
        return this.noPermission;
    }

    public String getAlert() {
        return this.alert;
    }

    public String getBan() {
        return this.ban;
    }

    public String getPlayerNotFound() {
        return this.playerNotFound;
    }

    public String getAlertsEnabled() {
        return this.alertsEnabled;
    }

    public String getAlertsDisabled() {
        return this.alertsDisabled;
    }

    public String getMonitorSetbackEnabled() {
        return this.monitorSetbackEnabled;
    }

    public String getMonitorSetbackDisabled() {
        return this.monitorSetbackDisabled;
    }

    public String getExemptPlayer() {
        return this.exemptPlayer;
    }

    public String getUnexemptPlayer() {
        return this.unexemptPlayer;
    }

    public String getExemptSelf() {
        return this.exemptSelf;
    }

    public String getUnexemptSelf() {
        return this.unexemptSelf;
    }

    public String getToggleCheck() {
        return this.toggleCheck;
    }

    public String getToggleCheckPunishments() {
        return this.toggleCheckPunishments;
    }

    public String getToggleCheckPunishmentType() {
        return this.toggleCheckPunishmentType;
    }
}
