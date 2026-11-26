package org.stellardev.anticheat.data.tracker;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.stellardev.anticheat.data.PlayerData;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityDestroy;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutEntityTeleport;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutNamedEntitySpawn;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMove;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutRelEntityMoveLook;
import org.stellardev.anticheat.packet.wrapper.server.WrappedPacketOutSpawnEntity;
import org.stellardev.anticheat.util.mc.CustomLocation;
import org.stellardev.anticheat.util.type.EntityHistory;
import org.stellardev.anticheat.util.type.TrackedEntity;

public class EntityTracker extends DataTracker {
    private final Map<Integer, EntityHistory> entityHistories = new HashMap<>();
    private final Map<Integer, CustomLocation> entityLocations = new HashMap<>();
    private final Map<Integer, Object> entityDataMap = new HashMap<>();
    private final List<Integer> boatEntityIds = new ArrayList<>();
    private long lastEntityUpdateTime;
    private final Map<Integer, TrackedEntity> trackedEntities = new HashMap<>();

    public void addTrackedEntity(WrappedPacketOutNamedEntitySpawn packet) {
        TrackedEntity entity = new TrackedEntity(packet);
        this.trackedEntities.put(packet.getEntityId(), entity);
    }

    public void handleRelativeMove(int entityId, int deltaX, int deltaY, int deltaZ) {
        TrackedEntity entity = (TrackedEntity)this.trackedEntities.get(entityId);
        if (entity != null) {
            entity.interpolationTicks = 3;
            entity.serverX += deltaX;
            entity.serverY += deltaY;
            entity.serverZ += deltaZ;
            entity.interpolating = false;
            double x = entity.serverX / 32.0;
            double y = entity.serverY / 32.0;
            double z = entity.serverZ / 32.0;
            if (x > entity.maxX) {
                entity.maxX = x;
            }

            if (x < entity.minX) {
                entity.minX = x;
            }

            if (y > entity.maxY) {
                entity.maxY = y;
            }

            if (y < entity.minY) {
                entity.minY = y;
            }

            if (z > entity.maxZ) {
                entity.maxZ = z;
            }

            if (z < entity.minZ) {
                entity.minZ = z;
            }
        }
    }

    public void handleTeleport(int entityId, int rawX, int rawY, int rawZ) {
        TrackedEntity entity = (TrackedEntity)this.trackedEntities.get(entityId);
        if (entity != null) {
            entity.interpolationTicks = 3;
            entity.serverX = rawX;
            entity.serverY = rawY;
            entity.serverZ = rawZ;
            entity.interpolating = false;
            double x = rawX / 32.0;
            double y = rawY / 32.0;
            double z = rawZ / 32.0;
            if (x > entity.maxX) {
                entity.maxX = x;
            }

            if (x < entity.minX) {
                entity.minX = x;
            }

            if (y > entity.maxY) {
                entity.maxY = y;
            }

            if (y < entity.minY) {
                entity.minY = y;
            }

            if (z > entity.maxZ) {
                entity.maxZ = z;
            }

            if (z < entity.minZ) {
                entity.minZ = z;
            }
        }
    }

    public void handleEntityLook(int entityId) {
        TrackedEntity entity = (TrackedEntity)this.trackedEntities.get(entityId);
        if (entity != null) {
            entity.interpolationTicks = 3;
            entity.interpolating = false;
        }
    }

    public void tickEntities() {
        for (TrackedEntity entity : this.trackedEntities.values()) {
            if (entity.interpolating) {
                entity.ticksSinceUpdate = 0;
                if (entity.interpolationTicks > 0) {
                    entity.minX = entity.minX + (entity.serverX / 32.0 - entity.minX) / entity.interpolationTicks;
                    entity.maxX = entity.maxX + (entity.serverX / 32.0 - entity.maxX) / entity.interpolationTicks;
                    entity.minY = entity.minY + (entity.serverY / 32.0 - entity.minY) / entity.interpolationTicks;
                    entity.maxY = entity.maxY + (entity.serverY / 32.0 - entity.maxY) / entity.interpolationTicks;
                    entity.minZ = entity.minZ + (entity.serverZ / 32.0 - entity.minZ) / entity.interpolationTicks;
                    entity.maxZ = entity.maxZ + (entity.serverZ / 32.0 - entity.maxZ) / entity.interpolationTicks;
                }

                entity.interpolationTicks--;
            }

            entity.ticksSinceUpdate++;
        }
    }

    public void removeEntities(int[] entityIds) {
        for (int entityId : entityIds) {
            this.trackedEntities.remove(entityId);
        }
    }

    public EntityTracker(PlayerData data) {
        super(data);
        this.registerCallback(packet -> {}, WrappedPacketOutEntityLook.class);
        this.registerCallback(packet -> {}, WrappedPacketOutRelEntityMoveLook.class);
        this.registerCallback(packet -> {}, WrappedPacketOutRelEntityMove.class);
        this.registerCallback(packet -> {}, WrappedPacketOutEntityTeleport.class);
        this.registerCallback(packet -> {}, WrappedPacketOutNamedEntitySpawn.class);
        this.registerCallback(packet -> {}, WrappedPacketOutEntityDestroy.class);
        this.registerCallback(packet -> {
            if (packet.getType() == 1) {
                this.boatEntityIds.add(packet.getEntityId());
            }
        }, WrappedPacketOutSpawnEntity.class);
    }

    public Map<Integer, EntityHistory> getEntityHistories() {
        return this.entityHistories;
    }

    public Map<Integer, CustomLocation> getEntityLocations() {
        return this.entityLocations;
    }

    public Map<Integer, Object> getEntityDataMap() {
        return this.entityDataMap;
    }

    public List<Integer> getBoatEntityIds() {
        return this.boatEntityIds;
    }

    public long getLastEntityUpdateTime() {
        return this.lastEntityUpdateTime;
    }

    public Map<Integer, TrackedEntity> getTrackedEntities() {
        return this.trackedEntities;
    }

    public void setLastEntityUpdateTime(long lastEntityUpdateTime) {
        this.lastEntityUpdateTime = lastEntityUpdateTime;
    }
}
