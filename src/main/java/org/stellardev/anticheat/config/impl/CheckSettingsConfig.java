package org.stellardev.anticheat.config.impl;

import java.util.Arrays;
import java.util.List;
import org.stellardev.anticheat.config.ConfigFile;
import org.stellardev.anticheat.config.ConfigValue;

public class CheckSettingsConfig extends ConfigFile {
    public ConfigValue<Boolean> autoBan = new ConfigValue<>("autoban", true);
    public ConfigValue<Boolean> autoKick = new ConfigValue<>("autokick", true);
    public ConfigValue<String> banCommand = new ConfigValue<>("ban-command", "ban %player% %reason%");
    public ConfigValue<String> banReason = new ConfigValue<>("ban-reason", "Unfair Advantage");
    public ConfigValue<Boolean> banBroadcastEnabled = new ConfigValue<>("ban-broadcast.enabled", false);
    public ConfigValue<List<String>> banBroadcastMessage = new ConfigValue<>(
        "ban-broadcast.message",
        Arrays.asList(
            "&f[&e▉▉▉▉▉▉▉&f]",
            "&r &e▉&0▉&e▉▉▉&0▉&e▉&8&l&m--------------------",
            "&r &6▉&e▉▉▉▉▉&6▉ &6Buzz &8»",
            "&r &0▉&b▉&e▉▉▉&b▉&0▉ &eBanned&8: &7%player%",
            "&r &0▉▉&e▉▉▉&0▉▉ &eReason&8: &7Unfair Advantage",
            "&r &0▉▉&e▉▉▉&0▉▉&8&l&m--------------------",
            "&r &6▉▉▉&e▉&6▉▉▉"
        )
    );
    public ConfigValue<String> kickCommand = new ConfigValue<>("kick-command", "kick %player% %reason%");
    public ConfigValue<String> kickReason = new ConfigValue<>("kick-reason", "Unfair Advantage");
    public ConfigValue<Boolean> guiSounds = new ConfigValue<>("gui-sounds", true);
    public ConfigValue<Boolean> printerMode = new ConfigValue<>("printer-mode", false);
    public ConfigValue<Boolean> moveSetback = new ConfigValue<>("move.setback", true);
    public ConfigValue<Boolean> setbacks117 = new ConfigValue<>("setbacks.1_17", true);
    public ConfigValue<Boolean> bans117 = new ConfigValue<>("bans.1_17", true);
    public ConfigValue<Boolean> preventVanillaAutoBlock = new ConfigValue<>("prevent-vanilla-autoblock", false);
    public ConfigValue<Boolean> alertsOnDefault = new ConfigValue<>("alerts-on-default", true);
    public ConfigValue<Double> autoClickerAMax = new ConfigValue<>("combat.autoclicker.a.max", 20.0);
    public ConfigValue<Double> autoClickerA2Max = new ConfigValue<>("combat.autoclicker.a2.max", 15.0);
    public ConfigValue<Double> autoClickerA3Max = new ConfigValue<>("combat.autoclicker.a3.max", 13.5);
    public ConfigValue<Double> cpsLimitMax = new ConfigValue<>("combat.cps-limit.max", 40.0);
    public ConfigValue<Double> cpsLimitDamageMultiplier = new ConfigValue<>("combat.cps-limit.damage.multiplier", 0.0);
    public ConfigValue<Integer> cpsLimitDamageTicks = new ConfigValue<>("combat.cps-limit.damage.ticks", 5);
    public ConfigValue<Double> aimAssistEThreshold = new ConfigValue<>("combat.aimassist.e.threshold", 10.0);
    public ConfigValue<Double> aimAssistEDamageMultiplier = new ConfigValue<>("combat.aimassist.e.damage.multiplier", 0.5);
    public ConfigValue<Integer> aimAssistEDamageTicks = new ConfigValue<>("combat.aimassist.e.damage.ticks", 60);
    public ConfigValue<Double> aimAssistE2Threshold = new ConfigValue<>("combat.aimassist.e2.threshold", 50.0);
    public ConfigValue<Double> aimAssistE2DamageMultiplier = new ConfigValue<>("combat.aimassist.e2.damage.multiplier", 0.5);
    public ConfigValue<Integer> aimAssistE2DamageTicks = new ConfigValue<>("combat.aimassist.e2.damage.ticks", 5);
    public ConfigValue<Double> flyATolerance = new ConfigValue<>("move.fly.a.tolerance", 1.0E-10);
    public ConfigValue<Boolean> flyAAllowChunkLoading = new ConfigValue<>("move.fly.a.allow-chunk-loading", false);
    public ConfigValue<Boolean> flyADecayInAir = new ConfigValue<>("move.fly.a.decay-in-air", true);
    public ConfigValue<Integer> flyAMaxStandUsage = new ConfigValue<>("move.fly.a.max-stand-usage", 12);
    public ConfigValue<Double> flyACancelVl = new ConfigValue<>("move.fly.a.cancel-vl", 3.0);
    public ConfigValue<Double> flyAKickVl = new ConfigValue<>("move.fly.a.kick-vl", 50.0);
    public ConfigValue<Boolean> flyBDecayInAir = new ConfigValue<>("move.fly.b.decay-in-air", false);
    public ConfigValue<Double> flyBCancelVl = new ConfigValue<>("move.fly.b.cancel-vl", 10.0);
    public ConfigValue<Double> flyBJumpMultiplier = new ConfigValue<>("move.fly.b.jump-multiplier", 10.0);
    public ConfigValue<Boolean> flyCDecayInAir = new ConfigValue<>("move.fly.c.decay-in-air", true);
    public ConfigValue<Double> flyCCancelVl = new ConfigValue<>("move.fly.c.cancel-vl", 2.0);
    public ConfigValue<Double> jesusTolerance = new ConfigValue<>("move.jesus.tolerance", 0.005);
    public ConfigValue<Double> jesusCancelVl = new ConfigValue<>("move.jesus.cancel-vl", 3.0);
    public ConfigValue<Double> noWebTolerance = new ConfigValue<>("move.noweb.tolerance", 0.005);
    public ConfigValue<Double> noWebCancelVl = new ConfigValue<>("move.noweb.cancel-vl", 10.0);
    public ConfigValue<Double> speedATolerance = new ConfigValue<>("move.speed.a.tolerance", 0.001);
    public ConfigValue<Double> speedAThreshold = new ConfigValue<>("move.speed.a.threshold", 5.0);
    public ConfigValue<Double> speedASetbackThreshold = new ConfigValue<>("move.speed.a.setback-threshold", 10.0);
    public ConfigValue<Double> speedBTolerance = new ConfigValue<>("move.speed.b.tolerance", 0.005);
    public ConfigValue<Double> speedBThreshold = new ConfigValue<>("move.speed.b.threshold", 12.0);
    public ConfigValue<Double> speedBSetbackThreshold = new ConfigValue<>("move.speed.b.setback-threshold", 5.0);
    public ConfigValue<Double> reachMaxRange = new ConfigValue<>("combat.reach.max-range", 3.0);
    public ConfigValue<Double> reachThreshold = new ConfigValue<>("combat.reach.threshold", 1.0);
    public ConfigValue<Double> reachThresholdDecay = new ConfigValue<>("combat.reach.threshold-decay", 0.0025);
    public ConfigValue<Boolean> reachCancelHit = new ConfigValue<>("combat.reach.cancel-hit", false);
    public ConfigValue<Boolean> reachOnlyCancelHitboxes = new ConfigValue<>("combat.reach.only-cancel-hitboxes", true);
    public ConfigValue<Double> velocityTolerance = new ConfigValue<>("move.velocity.tolerance", 0.001);
    public ConfigValue<Double> velocityThreshold = new ConfigValue<>("move.velocity.threshold", 5.0);
    public ConfigValue<Integer> timerLimit = new ConfigValue<>("timer.limit", 50);
    public ConfigValue<Integer> timerCap = new ConfigValue<>("timer.cap", 7500);
    public ConfigValue<Boolean> scaffoldDCancelPlacement = new ConfigValue<>("scaffold.d.cancel-placement", false);
    public ConfigValue<Double> scaffoldDDecay = new ConfigValue<>("scaffold.d.decay", 0.1625);
    public ConfigValue<Boolean> velocityCorrectionEnabled = new ConfigValue<>("general.velocity.correction.enabled", true);
    public ConfigValue<Double> velocityCorrectionHorizontalMultiplier = new ConfigValue<>("general.velocity.correction.horizontal-multiplier", 1.0);
    public ConfigValue<Double> velocityCorrectionVerticalMultiplier = new ConfigValue<>("general.velocity.correction.vertical-multiplier", 1.0);
    public ConfigValue<Boolean> hitModificationEnabled = new ConfigValue<>("general.check-abilities.hit-modification", true);
    public ConfigValue<String> alertMessage = new ConfigValue<>("alert-message", "&b[AC] &e%player% &7failed &e%check% &b%ping% &7%vl%");
    public ConfigValue<String> setbackMessage = new ConfigValue<>(
        "setback-message", "&b[AC] &e%player%'s &7position was corrected &e%check% &b%ping% %setback%"
    );

    public CheckSettingsConfig() {
        super("check_settings");
    }

    public ConfigValue<Boolean> getAutoBan() {
        return this.autoBan;
    }

    public ConfigValue<Boolean> getAutoKick() {
        return this.autoKick;
    }

    public ConfigValue<String> getBanCommand() {
        return this.banCommand;
    }

    public ConfigValue<String> getBanReason() {
        return this.banReason;
    }

    public ConfigValue<Boolean> getBanBroadcastEnabled() {
        return this.banBroadcastEnabled;
    }

    public ConfigValue<List<String>> getBanBroadcastMessage() {
        return this.banBroadcastMessage;
    }

    public ConfigValue<String> getKickCommand() {
        return this.kickCommand;
    }

    public ConfigValue<String> getKickReason() {
        return this.kickReason;
    }

    public ConfigValue<Boolean> getGuiSounds() {
        return this.guiSounds;
    }

    public ConfigValue<Boolean> getPrinterMode() {
        return this.printerMode;
    }

    public ConfigValue<Boolean> getMoveSetback() {
        return this.moveSetback;
    }

    public ConfigValue<Boolean> getSetbacks117() {
        return this.setbacks117;
    }

    public ConfigValue<Boolean> getBans117() {
        return this.bans117;
    }

    public ConfigValue<Boolean> getPreventVanillaAutoBlock() {
        return this.preventVanillaAutoBlock;
    }

    public ConfigValue<Boolean> getAlertsOnDefault() {
        return this.alertsOnDefault;
    }

    public ConfigValue<Double> getAutoClickerAMax() {
        return this.autoClickerAMax;
    }

    public ConfigValue<Double> getAutoClickerA2Max() {
        return this.autoClickerA2Max;
    }

    public ConfigValue<Double> getAutoClickerA3Max() {
        return this.autoClickerA3Max;
    }

    public ConfigValue<Double> getCpsLimitMax() {
        return this.cpsLimitMax;
    }

    public ConfigValue<Double> getCpsLimitDamageMultiplier() {
        return this.cpsLimitDamageMultiplier;
    }

    public ConfigValue<Integer> getCpsLimitDamageTicks() {
        return this.cpsLimitDamageTicks;
    }

    public ConfigValue<Double> getAimAssistEThreshold() {
        return this.aimAssistEThreshold;
    }

    public ConfigValue<Double> getAimAssistEDamageMultiplier() {
        return this.aimAssistEDamageMultiplier;
    }

    public ConfigValue<Integer> getAimAssistEDamageTicks() {
        return this.aimAssistEDamageTicks;
    }

    public ConfigValue<Double> getAimAssistE2Threshold() {
        return this.aimAssistE2Threshold;
    }

    public ConfigValue<Double> getAimAssistE2DamageMultiplier() {
        return this.aimAssistE2DamageMultiplier;
    }

    public ConfigValue<Integer> getAimAssistE2DamageTicks() {
        return this.aimAssistE2DamageTicks;
    }

    public ConfigValue<Double> getFlyATolerance() {
        return this.flyATolerance;
    }

    public ConfigValue<Boolean> getFlyAAllowChunkLoading() {
        return this.flyAAllowChunkLoading;
    }

    public ConfigValue<Boolean> getFlyADecayInAir() {
        return this.flyADecayInAir;
    }

    public ConfigValue<Integer> getFlyAMaxStandUsage() {
        return this.flyAMaxStandUsage;
    }

    public ConfigValue<Double> getFlyACancelVl() {
        return this.flyACancelVl;
    }

    public ConfigValue<Double> getFlyAKickVl() {
        return this.flyAKickVl;
    }

    public ConfigValue<Boolean> getFlyBDecayInAir() {
        return this.flyBDecayInAir;
    }

    public ConfigValue<Double> getFlyBCancelVl() {
        return this.flyBCancelVl;
    }

    public ConfigValue<Double> getFlyBJumpMultiplier() {
        return this.flyBJumpMultiplier;
    }

    public ConfigValue<Boolean> getFlyCDecayInAir() {
        return this.flyCDecayInAir;
    }

    public ConfigValue<Double> getFlyCCancelVl() {
        return this.flyCCancelVl;
    }

    public ConfigValue<Double> getJesusTolerance() {
        return this.jesusTolerance;
    }

    public ConfigValue<Double> getJesusCancelVl() {
        return this.jesusCancelVl;
    }

    public ConfigValue<Double> getNoWebTolerance() {
        return this.noWebTolerance;
    }

    public ConfigValue<Double> getNoWebCancelVl() {
        return this.noWebCancelVl;
    }

    public ConfigValue<Double> getSpeedATolerance() {
        return this.speedATolerance;
    }

    public ConfigValue<Double> getSpeedAThreshold() {
        return this.speedAThreshold;
    }

    public ConfigValue<Double> getSpeedASetbackThreshold() {
        return this.speedASetbackThreshold;
    }

    public ConfigValue<Double> getSpeedBTolerance() {
        return this.speedBTolerance;
    }

    public ConfigValue<Double> getSpeedBThreshold() {
        return this.speedBThreshold;
    }

    public ConfigValue<Double> getSpeedBSetbackThreshold() {
        return this.speedBSetbackThreshold;
    }

    public ConfigValue<Double> getReachMaxRange() {
        return this.reachMaxRange;
    }

    public ConfigValue<Double> getReachThreshold() {
        return this.reachThreshold;
    }

    public ConfigValue<Double> getReachThresholdDecay() {
        return this.reachThresholdDecay;
    }

    public ConfigValue<Boolean> getReachCancelHit() {
        return this.reachCancelHit;
    }

    public ConfigValue<Boolean> getReachOnlyCancelHitboxes() {
        return this.reachOnlyCancelHitboxes;
    }

    public ConfigValue<Double> getVelocityTolerance() {
        return this.velocityTolerance;
    }

    public ConfigValue<Double> getVelocityThreshold() {
        return this.velocityThreshold;
    }

    public ConfigValue<Integer> getTimerLimit() {
        return this.timerLimit;
    }

    public ConfigValue<Integer> getTimerCap() {
        return this.timerCap;
    }

    public ConfigValue<Boolean> getScaffoldDCancelPlacement() {
        return this.scaffoldDCancelPlacement;
    }

    public ConfigValue<Double> getScaffoldDDecay() {
        return this.scaffoldDDecay;
    }

    public ConfigValue<Boolean> getVelocityCorrectionEnabled() {
        return this.velocityCorrectionEnabled;
    }

    public ConfigValue<Double> getVelocityCorrectionHorizontalMultiplier() {
        return this.velocityCorrectionHorizontalMultiplier;
    }

    public ConfigValue<Double> getVelocityCorrectionVerticalMultiplier() {
        return this.velocityCorrectionVerticalMultiplier;
    }

    public ConfigValue<Boolean> getHitModificationEnabled() {
        return this.hitModificationEnabled;
    }

    public ConfigValue<String> getAlertMessage() {
        return this.alertMessage;
    }

    public ConfigValue<String> getSetbackMessage() {
        return this.setbackMessage;
    }
}
