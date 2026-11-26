package org.stellardev.anticheat.util.type;

import java.util.LinkedList;
import java.util.Queue;
import org.stellardev.anticheat.util.mc.CustomLocation;

public class PastLocation {
    private final int maxTicks = 2;
    private final long timestamp = System.currentTimeMillis();
    private long transactionId;
    private double x;
    private double y;
    private double z;
    private double prevX;
    private double prevY;
    private double prevZ;
    private int confirmedTicks;
    private int totalTicks;
    private boolean confirmed;

    public PastLocation(int transactionId, double x, double y, double z, double prevX, double prevY, double prevZ) {
        this.transactionId = transactionId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.prevX = prevX;
        this.prevY = prevY;
        this.prevZ = prevZ;
        this.confirmedTicks = 0;
        this.totalTicks = 0;
    }

    public PastLocation(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.confirmedTicks = 0;
        this.totalTicks = 0;
    }

    public void tick() {
        this.totalTicks++;
        if (this.confirmed) {
            this.confirmedTicks++;
        }
    }

    public Queue<PastLocation> getInterpolatedPositions() {
        Queue<PastLocation> positions = new LinkedList<>();
        int minSteps = Math.min(this.confirmedTicks + 1, 3);
        int maxSteps = Math.min(this.totalTicks + 1, 3);

        for (double step = minSteps; step <= maxSteps; step++) {
            double x = this.prevX + (this.prevX - this.x) / step;
            double y = this.prevY + (this.prevY - this.y) / step;
            double z = this.prevZ + (this.prevZ - this.z) / step;
            positions.add(new PastLocation(x, y, z));
        }

        return positions;
    }

    public boolean isExpired() {
        return this.confirmedTicks > 2;
    }

    public CustomLocation toLocation() {
        return new CustomLocation(this.x, this.y, this.z);
    }

    public int getMaxTicks() {
        return 2;
    }

    public long getTimestamp() {
        return this.timestamp;
    }

    public long getTransactionId() {
        return this.transactionId;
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

    public double getPrevX() {
        return this.prevX;
    }

    public double getPrevY() {
        return this.prevY;
    }

    public double getPrevZ() {
        return this.prevZ;
    }

    public int getConfirmedTicks() {
        return this.confirmedTicks;
    }

    public int getTotalTicks() {
        return this.totalTicks;
    }

    public boolean isConfirmed() {
        return this.confirmed;
    }

    public void setTransactionId(long transactionId) {
        this.transactionId = transactionId;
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

    public void setPrevX(double prevX) {
        this.prevX = prevX;
    }

    public void setPrevY(double prevY) {
        this.prevY = prevY;
    }

    public void setPrevZ(double prevZ) {
        this.prevZ = prevZ;
    }

    public void setConfirmedTicks(int confirmedTicks) {
        this.confirmedTicks = confirmedTicks;
    }

    public void setTotalTicks(int totalTicks) {
        this.totalTicks = totalTicks;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public PastLocation(
        long transactionId,
        double x,
        double y,
        double z,
        double prevX,
        double prevY,
        double prevZ,
        int confirmedTicks,
        int totalTicks,
        boolean confirmed
    ) {
        this.transactionId = transactionId;
        this.x = x;
        this.y = y;
        this.z = z;
        this.prevX = prevX;
        this.prevY = prevY;
        this.prevZ = prevZ;
        this.confirmedTicks = confirmedTicks;
        this.totalTicks = totalTicks;
        this.confirmed = confirmed;
    }
}
