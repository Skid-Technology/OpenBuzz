package org.stellardev.anticheat.util.type;

import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;
import org.stellardev.anticheat.data.PlayerData;

public class EntityHistory {
    private final long createdAt = System.currentTimeMillis();
    private short transactionCounter;
    private double x;
    private double y;
    private double z;
    private final Map<Short, PastLocation> pastLocations = new LinkedHashMap<>();
    private int ageTicks;
    private int largeMoveTicks;

    public EntityHistory(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public void addRelativeMove(PlayerData data, short transactionId, double deltaX, double deltaY, double deltaZ) {
        double prevX = this.x;
        double prevY = this.y;
        double prevZ = this.z;
        this.x += deltaX;
        this.y += deltaY;
        this.z += deltaZ;
        if (deltaX > 1.25 || deltaZ > 1.25) {
            this.largeMoveTicks = 0;
        }

        this.pastLocations.put(transactionId, new PastLocation(transactionId, this.x, this.y, this.z, prevX, prevY, prevZ));
    }

    public void addTeleport(PlayerData data, short transactionId, double x, double y, double z) {
        double prevX = this.x;
        double prevY = this.y;
        double prevZ = this.z;
        this.x = x;
        this.y = y;
        this.z = z;
        if (Math.abs(this.x - prevX) > 1.25 || Math.abs(this.z - prevZ) > 1.25) {
            this.largeMoveTicks = 0;
        }

        this.pastLocations.put(transactionId, new PastLocation(transactionId, this.x, this.y, this.z, prevX, prevY, prevZ));
    }

    public short nextTransactionId() {
        this.transactionCounter++;
        if (this.transactionCounter >= 32767) {
            this.transactionCounter = -32768;
        }

        return this.transactionCounter;
    }

    public Queue<PastLocation> getInterpolatedLocations() {
        Queue<PastLocation> locations = new LinkedList<>();
        locations.add(new PastLocation(this.x, this.y, this.z));
        this.pastLocations.values().forEach(pastLocation -> locations.addAll(pastLocation.getInterpolatedPositions()));
        return locations;
    }

    public void tick() {
        this.ageTicks++;
        this.largeMoveTicks++;
    }

    public void pruneExpired() {
        this.pastLocations.values().removeIf(PastLocation::isExpired);
    }

    public long getCreatedAt() {
        return this.createdAt;
    }

    public short getTransactionCounter() {
        return this.transactionCounter;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    public Map<Short, PastLocation> getPastLocations() {
        return this.pastLocations;
    }

    public int getAgeTicks() {
        return this.ageTicks;
    }

    public int getLargeMoveTicks() {
        return this.largeMoveTicks;
    }

    public void setTransactionCounter(short transactionCounter) {
        this.transactionCounter = transactionCounter;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public void setAgeTicks(int ageTicks) {
        this.ageTicks = ageTicks;
    }

    public void setLargeMoveTicks(int largeMoveTicks) {
        this.largeMoveTicks = largeMoveTicks;
    }

    public EntityHistory(short transactionCounter, double x, double y, double z, int ageTicks, int largeMoveTicks) {
        this.transactionCounter = transactionCounter;
        this.x = x;
        this.y = y;
        this.z = z;
        this.ageTicks = ageTicks;
        this.largeMoveTicks = largeMoveTicks;
    }
}
