package org.stellardev.anticheat.util.type;

import org.stellardev.anticheat.util.mc.CustomLocation;

public class MovementUpdate {
    private final CustomLocation lastLastLocation;
    private final CustomLocation from;
    private final CustomLocation to;
    private final double deltaX;
    private final double deltaY;
    private final double deltaZ;
    private final double lastDeltaX;
    private final double lastDeltaY;
    private final double lastDeltaZ;
    private final double deltaXZ;
    private final boolean hasLook;
    private final boolean hasPosition;
    private final int jumpAmplifier;
    private final int speedAmplifier;
    private final int slownessAmplifier;

    public CustomLocation getLastLastLocation() {
        return this.lastLastLocation;
    }

    public CustomLocation getFrom() {
        return this.from;
    }

    public CustomLocation getTo() {
        return this.to;
    }

    public double getDeltaX() {
        return this.deltaX;
    }

    public double getDeltaY() {
        return this.deltaY;
    }

    public double getDeltaZ() {
        return this.deltaZ;
    }

    public double getLastDeltaX() {
        return this.lastDeltaX;
    }

    public double getLastDeltaY() {
        return this.lastDeltaY;
    }

    public double getLastDeltaZ() {
        return this.lastDeltaZ;
    }

    public double getDeltaXZ() {
        return this.deltaXZ;
    }

    public boolean isHasLook() {
        return this.hasLook;
    }

    public boolean isHasPosition() {
        return this.hasPosition;
    }

    public int getJumpAmplifier() {
        return this.jumpAmplifier;
    }

    public int getSpeedAmplifier() {
        return this.speedAmplifier;
    }

    public int getSlownessAmplifier() {
        return this.slownessAmplifier;
    }

    public MovementUpdate(
        CustomLocation lastLastLocation,
        CustomLocation from,
        CustomLocation to,
        double deltaX,
        double deltaY,
        double deltaZ,
        double lastDeltaX,
        double lastDeltaY,
        double lastDeltaZ,
        double deltaXZ,
        boolean hasLook,
        boolean hasPosition,
        int jumpAmplifier,
        int speedAmplifier,
        int slownessAmplifier
    ) {
        this.lastLastLocation = lastLastLocation;
        this.from = from;
        this.to = to;
        this.deltaX = deltaX;
        this.deltaY = deltaY;
        this.deltaZ = deltaZ;
        this.lastDeltaX = lastDeltaX;
        this.lastDeltaY = lastDeltaY;
        this.lastDeltaZ = lastDeltaZ;
        this.deltaXZ = deltaXZ;
        this.hasLook = hasLook;
        this.hasPosition = hasPosition;
        this.jumpAmplifier = jumpAmplifier;
        this.speedAmplifier = speedAmplifier;
        this.slownessAmplifier = slownessAmplifier;
    }
}
