package org.stellardev.anticheat.check;

import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.ServerVersion;
import org.stellardev.anticheat.check.type.AutoClickerCheck;
import org.stellardev.anticheat.check.type.DualAutoClickerCheck;
import org.stellardev.anticheat.config.impl.CheckSettingsConfig;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.data.tracker.ActionTracker;
import org.stellardev.anticheat.data.tracker.AttributeTracker;
import org.stellardev.anticheat.data.tracker.ConnectionTracker;
import org.stellardev.anticheat.data.tracker.EntityTracker;
import org.stellardev.anticheat.data.tracker.MovementTracker;
import org.stellardev.anticheat.manager.AlertManager;
import org.stellardev.anticheat.util.math.MathUtil;

public abstract class Check<T> implements MathUtil {
    protected final AntiCheat plugin = AntiCheat.getInstance();
    protected final ServerVersion serverVersion = this.plugin.getServerVersion();
    protected PlayerData data;
    protected ConnectionTracker connectionTracker;
    protected MovementTracker movementTracker;
    protected ActionTracker actionTracker;
    protected AttributeTracker attributeTracker;
    protected EntityTracker entityTracker;
    protected CheckSettingsConfig settings = this.plugin.getConfigManager().getCheckSettings();
    protected final int categoryId;
    private String fullName;
    private CheckType type;
    private String subType;
    protected boolean enabled;
    protected boolean punishable;
    protected int maxVl;
    protected PunishType punishType;
    protected CheckState state;
    protected double baseBuffer;
    protected double vl;
    protected double buffer;
    private int debugCount;
    private String identifier;

    public Check(PlayerData data, int categoryId) {
        if (data != null) {
            this.data = data;
            this.connectionTracker = data.getConnectionTracker();
            this.movementTracker = data.getMovementTracker();
            this.actionTracker = data.getActionTracker();
            this.attributeTracker = data.getAttributeTracker();
            this.entityTracker = data.getEntityTracker();
        }

        this.categoryId = categoryId;
        Class<?> clazz = this.getClass();
        if (!clazz.isAnnotationPresent(CheckInfo.class)) {
            this.plugin.getPlugin().getLogger().warning(String.format("Malformed check class %s", clazz.getSimpleName()));
        } else {
            CheckInfo info = clazz.getAnnotation(CheckInfo.class);
            this.type = info.type();
            this.subType = info.subType();
            this.baseBuffer = info.buffer();
            this.state = info.state();
            this.punishType = info.punishType();
            this.maxVl = info.maxVl();
            this.punishable = info.punish();
            this.enabled = info.enabled();
            this.fullName = this.type.getName() + " " + this.subType;
            this.identifier = this.type.getName() + this.subType;
            this.vl = this.baseBuffer;
            this.buffer = 0.0;
        }
    }

    public abstract void handle(T data, long timestamp);

    public void kick(Check<?> check, String reason) {
        this.plugin.getAlertManager().kick(check, reason, false);
    }

    public void kick(Check<?> check, String reason, boolean force) {
        this.plugin.getAlertManager().kick(check, reason, force);
    }

    public void ban(Check<?> check, String reason) {
        this.plugin.getAlertManager().ban(check, reason);
    }

    public void ban(Check<?> check) {
        String reason = this.plugin.getConfigManager().getCheckSettings().getBanReason().getValue();
        this.plugin.getAlertManager().ban(check, reason);
    }

    protected void debug(String message) {
        AlertManager alertManager = this.plugin.getAlertManager();
        if (alertManager.isDebugging(this.data.getPlayer().getUniqueId(), this.identifier)) {
            String prefix = "§b[Debug §9" + ++this.debugCount + "§b]§r";
            this.data.getPlayer().sendMessage(prefix + " " + message);
        }
    }

    protected void decreaseBuffer(double amount) {
        this.buffer = Math.max(0.0, this.buffer - amount);
    }

    protected void decreaseVl(double amount) {
        this.vl = Math.max(this.baseBuffer, this.vl - amount);
        this.decayAutoClickerScore(amount);
    }

    protected void decreaseBoth(double amount) {
        this.vl = Math.max(this.baseBuffer, this.vl - amount);
        this.buffer = Math.max(0.0, this.buffer - amount);
        this.decayAutoClickerScore(amount);
    }

    public boolean shouldPunish() {
        return this.isPunishable() && this.getVl() >= this.getMaxVl() && this.getMaxVl() > 0 && this.getState() == CheckState.RELEASE;
    }

    public void fail(String info, double vl) {
        if (!this.data.isExempt()) {
            if (!this.enabled) {
                return;
            }

            this.vl += vl;
            if (this.getVl() <= 0.0) {
                return;
            }

            this.addAutoClickerScore();
            this.plugin.getAlertManager().sendAlert(this, info);
        }
    }

    public void fail(String info) {
        this.fail(info, 1.0);
    }

    public void fail(double vl) {
        if (!this.data.isExempt()) {
            if (!this.enabled) {
                return;
            }

            this.vl += vl;
            if (this.getVl() <= 0.0) {
                return;
            }

            this.plugin.getAlertManager().sendAlert(this, "");
        }
    }

    public void fail() {
        this.fail(1.0);
    }

    private void addAutoClickerScore() {
        if (this instanceof AutoClickerCheck || this instanceof DualAutoClickerCheck) {
            double currentVl = Math.max(this.getVl(), 1.0);
            if (this instanceof AutoClickerCheck) {
                AutoClickerCheck autoClickerCheck = (AutoClickerCheck)this;
                if (autoClickerCheck.contributesToScore) {
                    this.data.addAutoClickerScore(currentVl / this.getMaxVl());
                }
            } else {
                DualAutoClickerCheck dualAutoClickerCheck = (DualAutoClickerCheck)this;
                if (dualAutoClickerCheck.contributesToScore) {
                    this.data.addAutoClickerScore(currentVl / this.getMaxVl());
                }
            }
        }
    }

    private void decayAutoClickerScore(double amount) {
        if (this instanceof AutoClickerCheck || this instanceof DualAutoClickerCheck) {
            double currentVl = this.getVl();
            if (currentVl <= 0.0 || currentVl >= this.getMaxVl()) {
                currentVl = this.getMaxVl() - 1;
            }

            if (this instanceof AutoClickerCheck) {
                AutoClickerCheck autoClickerCheck = (AutoClickerCheck)this;
                if (autoClickerCheck.contributesToScore) {
                    this.data.decreaseAutoClickerScore((this.getMaxVl() - currentVl) / this.getMaxVl() * amount);
                }
            } else {
                DualAutoClickerCheck dualAutoClickerCheck = (DualAutoClickerCheck)this;
                if (dualAutoClickerCheck.contributesToScore) {
                    this.data.decreaseAutoClickerScore((this.getMaxVl() - currentVl) / this.getMaxVl() * amount);
                }
            }
        }
    }

    public void reduceDamage(double multiplier, int duration) {
        if ((Boolean)this.settings.getHitModificationEnabled().getValue()) {
            if (!this.data.isExempt()) {
                this.data.applyDamageReduction(multiplier, duration);
            }
        }
    }

    public void setback() {
        if (!this.data.isExempt()) {
            this.data.setback(this);
        }
    }

    public void setback(String reason) {
        if (!this.data.isExempt()) {
            this.data.setback(this, reason);
        }
    }

    public boolean canRegister() {
        return this.data == null ? true : true;
    }

    public void setData(PlayerData data) {
        this.data = data;
    }

    public void setConnectionTracker(ConnectionTracker connectionTracker) {
        this.connectionTracker = connectionTracker;
    }

    public void setMovementTracker(MovementTracker movementTracker) {
        this.movementTracker = movementTracker;
    }

    public void setActionTracker(ActionTracker actionTracker) {
        this.actionTracker = actionTracker;
    }

    public void setAttributeTracker(AttributeTracker attributeTracker) {
        this.attributeTracker = attributeTracker;
    }

    public void setEntityTracker(EntityTracker entityTracker) {
        this.entityTracker = entityTracker;
    }

    public void setSettings(CheckSettingsConfig settings) {
        this.settings = settings;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setType(CheckType type) {
        this.type = type;
    }

    public void setSubType(String subType) {
        this.subType = subType;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setPunishable(boolean punishable) {
        this.punishable = punishable;
    }

    public void setMaxVl(int maxVl) {
        this.maxVl = maxVl;
    }

    public void setPunishType(PunishType punishType) {
        this.punishType = punishType;
    }

    public void setState(CheckState state) {
        this.state = state;
    }

    public void setBaseBuffer(double baseBuffer) {
        this.baseBuffer = baseBuffer;
    }

    public void setVl(double vl) {
        this.vl = vl;
    }

    public void setBuffer(double buffer) {
        this.buffer = buffer;
    }

    public void setDebugCount(int debugCount) {
        this.debugCount = debugCount;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public AntiCheat getPlugin() {
        return this.plugin;
    }

    public ServerVersion getServerVersion() {
        return this.serverVersion;
    }

    public PlayerData getData() {
        return this.data;
    }

    public ConnectionTracker getConnectionTracker() {
        return this.connectionTracker;
    }

    public MovementTracker getMovementTracker() {
        return this.movementTracker;
    }

    public ActionTracker getActionTracker() {
        return this.actionTracker;
    }

    public AttributeTracker getAttributeTracker() {
        return this.attributeTracker;
    }

    public EntityTracker getEntityTracker() {
        return this.entityTracker;
    }

    public CheckSettingsConfig getSettings() {
        return this.settings;
    }

    public int getCategoryId() {
        return this.categoryId;
    }

    public String getFullName() {
        return this.fullName;
    }

    public CheckType getType() {
        return this.type;
    }

    public String getSubType() {
        return this.subType;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public boolean isPunishable() {
        return this.punishable;
    }

    public int getMaxVl() {
        return this.maxVl;
    }

    public PunishType getPunishType() {
        return this.punishType;
    }

    public CheckState getState() {
        return this.state;
    }

    public double getBaseBuffer() {
        return this.baseBuffer;
    }

    public double getVl() {
        return this.vl;
    }

    public double getBuffer() {
        return this.buffer;
    }

    public int getDebugCount() {
        return this.debugCount;
    }

    public String getIdentifier() {
        return this.identifier;
    }
}
