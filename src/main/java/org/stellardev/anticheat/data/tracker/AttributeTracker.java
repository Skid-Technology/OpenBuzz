package org.stellardev.anticheat.data.tracker;

import com.comphenix.protocol.wrappers.WrappedAttribute;
import com.comphenix.protocol.wrappers.WrappedAttributeModifier;
import com.comphenix.protocol.wrappers.EnumWrappers.NativeGameMode;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.Player;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.client.WrappedPacketInTransaction;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAbilities;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutAttachEntity;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityEffect;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutGameStateChange;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutLogin;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRemoveEntityEffect;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutUpdateAttributes;
import org.stellardev.anticheat.util.type.PotionData;
import org.stellardev.anticheat.util.type.TrackedPotionType;

public class AttributeTracker extends DataTracker {
    private boolean allowFlight;
    private boolean inVehicle;
    private int vehicleId;
    private double sprintAttributeSpeed;
    private double walkAttributeSpeed;
    private boolean slotChanging;
    private NativeGameMode gameMode = NativeGameMode.NOT_SET;
    private List<PotionData> potionEffects = new ArrayList<>();

    public AttributeTracker(PlayerData data) {
        super(data);
        this.registerCallback(packet -> {
            Player player = data.getPlayer();
        }, WrappedPacketInTransaction.class);
        this.registerCallback(packet -> data.sendTransaction(id -> this.handleAllowFlight(packet.isAllowFlight())), WrappedPacketOutAbilities.class);
        this.registerCallback(packet -> {
            if (packet.getEntityId() == data.getPlayer().getEntityId()) {
                data.sendTransaction(id -> this.handleAttachEntity(packet.getVehicleId()));
            }
        }, WrappedPacketOutAttachEntity.class);
        this.registerCallback(packet -> {
            if (packet.getEntityId() == data.getPlayer().getEntityId()) {
                data.sendTransaction(id -> this.handlePotionEffect(packet.getEffectId(), packet.getAmplifier(), true));
            }
        }, WrappedPacketOutEntityEffect.class);
        this.registerCallback(packet -> {
            if (packet.getEntityId() == data.getPlayer().getEntityId()) {
                data.sendTransaction(id -> this.handlePotionEffect(packet.getEffectId(), 0, false));
            }
        }, WrappedPacketOutRemoveEntityEffect.class);
        this.registerCallback(packet -> {
            if (packet.getEntityId() == data.getPlayer().getEntityId()) {
                data.sendTransaction(id -> this.updateAttributes(packet.getAttributes(), true));
            }
        }, WrappedPacketOutUpdateAttributes.class);
        this.registerCallback(packet -> {
            if (packet.getReason() == 3) {
                if (packet.getValue() == 1.0F || packet.getValue() == 3.0F) {
                    data.sendTransaction(id -> this.markFlightAllowed());
                }

                data.sendTransaction(id -> this.updateGameModeFromState(packet.getValue()));
            }
        }, WrappedPacketOutGameStateChange.class);
        this.registerCallback(packet -> {
            this.gameMode = packet.getGameMode();
            switch (packet.getGameMode()) {
                case CREATIVE:
                case SPECTATOR:
                    this.markFlightAllowed();
            }
        }, WrappedPacketOutLogin.class);
    }

    public void updateAttributes(List<WrappedAttribute> attributes, boolean sprinting) {
        double sprintSpeed = 0.0;
        double modifierAmount = 0.0;
        double walkSpeed = 0.0;
        double maxFinalValue = 0.0;

        for (WrappedAttribute attribute : attributes) {
            if (attribute.getAttributeKey().contains("generic.movement")) {
                maxFinalValue = Math.max(maxFinalValue, attribute.getFinalValue());
                sprintSpeed += attribute.getBaseValue();
                walkSpeed += attribute.getBaseValue();

                for (WrappedAttributeModifier modifier : attribute.getModifiers()) {
                    if (modifier.getName().contains("generic.movement")) {
                        modifierAmount = modifier.getAmount();
                    }
                }

                sprintSpeed += modifierAmount;
                walkSpeed += modifierAmount;
            }
        }

        if (sprintSpeed != 0.0) {
            if (sprinting) {
                sprintSpeed *= 1.300000011920929;
            }

            int speedAmplifier = this.getPotionAmplifier(TrackedPotionType.MOVE_SPEED);
            int slownessAmplifier = this.getPotionAmplifier(TrackedPotionType.MOVE_SLOWDOWN);
            walkSpeed += speedAmplifier * 0.020000000298023225;
            walkSpeed += slownessAmplifier * -0.015000001F;
            sprintSpeed += sprintSpeed * (speedAmplifier * 0.2F);
            sprintSpeed += sprintSpeed * (slownessAmplifier * -0.15F);
            if (maxFinalValue > 1.0) {
                sprintSpeed = 5.0;
                walkSpeed = 5.0;
            }

            this.sprintAttributeSpeed = sprintSpeed;
            this.walkAttributeSpeed = walkSpeed;
        }
    }

    private void handlePotionEffect(int effectId, int amplifier, boolean add) {
        TrackedPotionType potionType = null;
        switch (effectId) {
            case 1:
                potionType = TrackedPotionType.MOVE_SPEED;
                break;
            case 2:
                potionType = TrackedPotionType.MOVE_SLOWDOWN;
                break;
            case 8:
                potionType = TrackedPotionType.JUMP;
        }

        if (potionType != null) {
            if (add) {
                PotionData potionData = new PotionData(potionType, amplifier);
                if (this.potionEffects.stream().noneMatch(effect -> effect.getType().equals(potionData.getType()) && effect.getAmplifier() == potionData.getAmplifier())) {
                    this.potionEffects.removeIf(effect -> effect.getType().equals(potionData.getType()) && effect.getAmplifier() != potionData.getAmplifier());
                    this.potionEffects.add(potionData);
                }
            } else {
                this.potionEffects.removeIf(effect -> effect.getType().getEffectId() == effectId);
            }
        }
    }

    public int getPotionAmplifier(TrackedPotionType potionType) {
        return 1 + this.potionEffects.stream().filter(effect -> effect.getType() == potionType).map(PotionData::getAmplifier).findFirst().orElse(-1);
    }

    private void handleAttachEntity(int vehicleId) {
        this.data.getMovementTracker().setVehicleTicks(0);
        this.inVehicle = vehicleId != -1;
        this.vehicleId = vehicleId;
    }

    private void handleAllowFlight(boolean allowFlight) {
        if (allowFlight) {
            this.data.getMovementTracker().setFlyingTicks(0);
        }

        this.allowFlight = allowFlight;
    }

    public boolean isSurvivalOrAdventure() {
        switch (this.gameMode) {
            case SURVIVAL:
            case ADVENTURE:
            case NOT_SET:
                return true;
            default:
                return false;
        }
    }

    private void updateGameModeFromState(float value) {
        if (value == 0.0F) {
            this.gameMode = NativeGameMode.SURVIVAL;
        } else if (value == 1.0F) {
            this.gameMode = NativeGameMode.CREATIVE;
        } else if (value == 2.0F) {
            this.gameMode = NativeGameMode.ADVENTURE;
        } else if (value == 3.0F) {
            this.gameMode = NativeGameMode.SPECTATOR;
        }
    }

    private void markFlightAllowed() {
        this.allowFlight = true;
        this.data.getMovementTracker().setFlyingTicks(0);
    }

    public boolean isAllowFlight() {
        return this.allowFlight;
    }

    public boolean isInVehicle() {
        return this.inVehicle;
    }

    public int getVehicleId() {
        return this.vehicleId;
    }

    public double getSprintAttributeSpeed() {
        return this.sprintAttributeSpeed;
    }

    public double getWalkAttributeSpeed() {
        return this.walkAttributeSpeed;
    }

    public boolean isSlotChanging() {
        return this.slotChanging;
    }

    public NativeGameMode getGameMode() {
        return this.gameMode;
    }

    public List<PotionData> getPotionEffects() {
        return this.potionEffects;
    }

    public void setAllowFlight(boolean allowFlight) {
        this.allowFlight = allowFlight;
    }

    public void setInVehicle(boolean inVehicle) {
        this.inVehicle = inVehicle;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public void setSprintAttributeSpeed(double sprintAttributeSpeed) {
        this.sprintAttributeSpeed = sprintAttributeSpeed;
    }

    public void setWalkAttributeSpeed(double walkAttributeSpeed) {
        this.walkAttributeSpeed = walkAttributeSpeed;
    }

    public void setSlotChanging(boolean slotChanging) {
        this.slotChanging = slotChanging;
    }

    public void setGameMode(NativeGameMode gameMode) {
        this.gameMode = gameMode;
    }

    public void setPotionEffects(List<PotionData> potionEffects) {
        this.potionEffects = potionEffects;
    }
}
