package org.stellardev.anticheat.listener;

import com.comphenix.net.sf.cglib.proxy.Factory;
import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.PacketType.Play.Server;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.events.PacketEvent;
import java.util.Arrays;
import org.stellardev.anticheat.AntiCheat;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.data.tracker.ActionTracker;
import org.stellardev.anticheat.data.tracker.AttributeTracker;
import org.stellardev.anticheat.data.tracker.EntityTracker;
import org.stellardev.anticheat.data.tracker.MovementTracker;
import org.stellardev.anticheat.packet.wrapper.PacketWrapper;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityDestroy;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityTeleport;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityVelocity;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutExplosion;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutNamedEntitySpawn;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutPosition;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMove;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMoveLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutSetSlot;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.TeleportData;
import org.stellardev.anticheat.util.type.TrackedEntity;
import org.stellardev.anticheat.util.type.VelocityData;

public class ServerPacketListener extends PacketAdapter {
    private final AntiCheat plugin = AntiCheat.getInstance();

    public ServerPacketListener() {
        super(
            AntiCheat.getInstance().getPlugin(),
            ListenerPriority.HIGH,
            Server.getInstance().values().stream().filter(PacketType::isSupported).toArray(PacketType[]::new)
        );
    }

    @Override
    public void onPacketSending(PacketEvent event) {
        long timestamp = System.currentTimeMillis();
        if (this.plugin.isLegacy17()) {
            if (event.getPlayer() instanceof Factory) {
                return;
            }
        } else if (event.isPlayerTemporary()) {
            return;
        }

        PacketWrapper wrapper = this.plugin.getPacketWrapperManager().wrap(false, event);
        if (wrapper != null) {
            PlayerData data = this.plugin.getPlayerDataManager().getPlayerData(event.getPlayer());
            if (data != null) {
                MovementTracker movementTracker = data.getMovementTracker();
                AttributeTracker attributeTracker = data.getAttributeTracker();
                ActionTracker actionTracker = data.getActionTracker();
                EntityTracker entityTracker = data.getEntityTracker();
                if (wrapper instanceof WrappedPacketOutExplosion) {
                    PacketContainer container = event.getPacket();
                    WrappedPacketOutExplosion packet = (WrappedPacketOutExplosion)wrapper;
                    if (Math.abs(packet.getMotionX()) > 0.0 || Math.abs(packet.getMotionY()) > 0.0 || Math.abs(packet.getMotionZ()) > 0.0) {
                        event.setCancelled(true);
                        data.sendPacketWithTransactions(
                            id -> movementTracker.getExplosionVelocity().addVertical(Math.abs(packet.getMotionY())),
                            container,
                            id -> movementTracker.scheduleTickCallback(1, tick -> movementTracker.getExplosionVelocity().clear())
                        );
                    }
                } else if (wrapper instanceof WrappedPacketOutEntityVelocity) {
                    PacketContainer container = event.getPacket();
                    WrappedPacketOutEntityVelocity packet = (WrappedPacketOutEntityVelocity)wrapper;
                    if (packet.getEntityId() == data.getPlayer().getEntityId()) {
                        event.setCancelled(true);
                        VelocityData velocityData = new VelocityData(packet.getVelocityX(), packet.getVelocityY(), packet.getVelocityZ());
                        data.sendPacketWithTransactions(id -> movementTracker.setVelocityData(velocityData), container, id -> {
                            movementTracker.getVelocityData().setConfirmed(true);
                            movementTracker.scheduleTickCallback(1, tick -> movementTracker.getVelocityData().setPending(false));
                        });
                    }
                } else if (wrapper instanceof WrappedPacketOutPosition) {
                    PacketContainer container = event.getPacket();
                    WrappedPacketOutPosition packet = (WrappedPacketOutPosition)wrapper;
                    CustomLocation teleportLocation = new CustomLocation(packet.getX(), packet.getY(), packet.getZ(), packet.getYaw(), packet.getPitch(), false);
                    TeleportData teleportData = new TeleportData(teleportLocation);
                    event.setCancelled(true);
                    data.sendPacketWithTransactions(id -> movementTracker.getPendingTeleports().add(teleportData), container, id -> {
                        int index = movementTracker.getPendingTeleports().indexOf(teleportData);
                        TeleportData pending = (TeleportData)movementTracker.getPendingTeleports().get(index);
                        if (pending == null) {
                            data.kick("That is weird... Contact support");
                        } else if (!pending.isConfirmed()) {
                            data.kick("Timed out (3)");
                        }

                        movementTracker.getPendingTeleports().remove(teleportData);
                    });
                } else if (wrapper instanceof WrappedPacketOutNamedEntitySpawn) {
                    WrappedPacketOutNamedEntitySpawn packet = (WrappedPacketOutNamedEntitySpawn)wrapper;
                    PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(packet.getEntityId());
                    if (targetData != null) {
                        data.getConnectionTracker().sendTransaction(id -> entityTracker.addTrackedEntity(packet));
                    }
                } else if (wrapper instanceof WrappedPacketOutEntityDestroy) {
                    WrappedPacketOutEntityDestroy packet = (WrappedPacketOutEntityDestroy)wrapper;
                    event.setCancelled(true);
                    data.getConnectionTracker().sendPacketThenTransaction(id -> {
                        entityTracker.removeEntities(packet.getEntityIds());
                        Arrays.stream(packet.getEntityIds()).forEach(entityId -> {
                            if (entityTracker.getBoatEntityIds().contains(entityId)) {
                                entityTracker.getBoatEntityIds().remove(Integer.valueOf(entityId));
                            }

                            if (entityId == data.getAttributeTracker().getVehicleId()) {
                                data.getAttributeTracker().setInVehicle(false);
                            }
                        });
                    }, event.getPacket());
                } else if (wrapper instanceof WrappedPacketOutEntityTeleport) {
                    WrappedPacketOutEntityTeleport packet = (WrappedPacketOutEntityTeleport)wrapper;
                    PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(packet.getEntityId());
                    if (targetData != null) {
                        event.setCancelled(true);
                        data.sendPacketWithTransactions(id -> {
                            if (entityTracker.getTrackedEntities().get(packet.getEntityId()) != null) {
                                entityTracker.handleTeleport(packet.getEntityId(), packet.getRawX(), packet.getRawY(), packet.getRawZ());
                            }
                        }, event.getPacket(), id -> {
                            TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                            if (entity != null) {
                                entity.interpolating = true;
                            }
                        });
                    }
                } else if (wrapper instanceof WrappedPacketOutEntityLook) {
                    WrappedPacketOutEntityLook packet = (WrappedPacketOutEntityLook)wrapper;
                    PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(packet.getEntityId());
                    if (targetData != null) {
                        if (packet.getEntityId() != actionTracker.getLastTargetId() && timestamp - entityTracker.getLastEntityUpdateTime() <= 50L) {
                            data.getConnectionTracker().onCurrentTransaction(id -> entityTracker.handleEntityLook(packet.getEntityId()));
                            data.getConnectionTracker().onNextTransaction(id -> {
                                TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                if (entity != null) {
                                    entity.interpolating = true;
                                }
                            });
                        } else {
                            entityTracker.setLastEntityUpdateTime(timestamp);
                            event.setCancelled(true);
                            data.sendPacketWithTransactions(id -> entityTracker.handleEntityLook(packet.getEntityId()), event.getPacket(), id -> {
                                TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                if (entity != null) {
                                    entity.interpolating = true;
                                }
                            });
                        }
                    }
                } else if (wrapper instanceof WrappedPacketOutRelEntityMove) {
                    WrappedPacketOutRelEntityMove packet = (WrappedPacketOutRelEntityMove)wrapper;
                    PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(packet.getEntityId());
                    if (targetData != null) {
                        if (packet.getEntityId() != actionTracker.getLastTargetId() && timestamp - entityTracker.getLastEntityUpdateTime() <= 50L) {
                            data.getConnectionTracker()
                                .onCurrentTransaction(
                                    id -> entityTracker.handleRelativeMove(packet.getEntityId(), packet.getRawDeltaX(), packet.getRawDeltaY(), packet.getRawDeltaZ())
                                );
                            data.getConnectionTracker().onNextTransaction(id -> {
                                TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                if (entity != null) {
                                    entity.interpolating = true;
                                }
                            });
                        } else {
                            entityTracker.setLastEntityUpdateTime(timestamp);
                            event.setCancelled(true);
                            data.sendPacketWithTransactions(
                                id -> entityTracker.handleRelativeMove(packet.getEntityId(), packet.getRawDeltaX(), packet.getRawDeltaY(), packet.getRawDeltaZ()),
                                event.getPacket(),
                                id -> {
                                    TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                    if (entity != null) {
                                        entity.interpolating = true;
                                    }
                                }
                            );
                        }
                    }
                } else if (wrapper instanceof WrappedPacketOutRelEntityMoveLook) {
                    WrappedPacketOutRelEntityMoveLook packet = (WrappedPacketOutRelEntityMoveLook)wrapper;
                    PlayerData targetData = AntiCheat.getInstance().getPlayerDataManager().getPlayerData(packet.getEntityId());
                    if (targetData != null) {
                        if (packet.getEntityId() != actionTracker.getLastTargetId() && timestamp - entityTracker.getLastEntityUpdateTime() <= 50L) {
                            data.getConnectionTracker()
                                .onCurrentTransaction(
                                    id -> entityTracker.handleRelativeMove(packet.getEntityId(), packet.getRawDeltaX(), packet.getRawDeltaY(), packet.getRawDeltaZ())
                                );
                            data.getConnectionTracker().onNextTransaction(id -> {
                                TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                if (entity != null) {
                                    entity.interpolating = true;
                                }
                            });
                        } else {
                            entityTracker.setLastEntityUpdateTime(timestamp);
                            event.setCancelled(true);
                            data.sendPacketWithTransactions(
                                id -> entityTracker.handleRelativeMove(packet.getEntityId(), packet.getRawDeltaX(), packet.getRawDeltaY(), packet.getRawDeltaZ()),
                                event.getPacket(),
                                id -> {
                                    TrackedEntity entity = (TrackedEntity)entityTracker.getTrackedEntities().get(packet.getEntityId());
                                    if (entity != null) {
                                        entity.interpolating = true;
                                    }
                                }
                            );
                        }
                    }
                } else if (wrapper instanceof WrappedPacketOutSetSlot) {
                    attributeTracker.setSlotChanging(true);
                    data.getConnectionTracker().onNextTransaction(id -> movementTracker.scheduleTickCallback(1, tick -> attributeTracker.setSlotChanging(false)));
                }

                this.plugin.getPacketTrackerManager().handle(data, event.getPacketType().getCurrentId(), wrapper, false, timestamp);
                if (event.getPacketType() == Server.POSITION || event.getPacketType() == Server.OPEN_WINDOW) {
                    data.getCheckHolder().getPacketChecks().forEach(check -> {
                        if (check.isEnabled()) {
                            check.handle(wrapper, timestamp);
                        }
                    });
                }
            }
        }
    }
}
