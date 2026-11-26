package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.util.mc.CustomLocation;

public class TeleportData {
    private final CustomLocation location;
    private int ticks = 0;
    private boolean confirmed = false;

    public void incrementTicks() {
        this.ticks++;
    }

    public boolean matches(CustomLocation location, double tolerance) {
        return Math.abs(this.location.getX() - location.getX()) <= tolerance
            && Math.abs(this.location.getY() - location.getY()) <= tolerance
            && Math.abs(this.location.getZ() - location.getZ()) <= tolerance;
    }

    @Override
    public String toString() {
        return String.format("x: %.2f y: %.2f z: %.2f", this.location.getX(), this.location.getY(), this.location.getZ());
    }

    public CustomLocation getLocation() {
        return this.location;
    }

    public int getTicks() {
        return this.ticks;
    }

    public boolean isConfirmed() {
        return this.confirmed;
    }

    public void setTicks(int ticks) {
        this.ticks = ticks;
    }

    public void setConfirmed(boolean confirmed) {
        this.confirmed = confirmed;
    }

    public TeleportData(CustomLocation location) {
        this.location = location;
    }
}
