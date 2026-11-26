package org.stellardev.anticheat.util.mc;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.util.Vector;

public class CustomLocation {
    private final long timestamp = System.currentTimeMillis();
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private boolean onGround;
    private float slipperiness = 0.6F;

    public CustomLocation(Location location) {
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }

    public CustomLocation(double x, double y, double z, float yaw, float pitch, boolean onGround) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
    }

    public CustomLocation(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = 0.0F;
        this.pitch = 0.0F;
        this.onGround = true;
    }

    public CustomLocation copy() {
        return new CustomLocation(this.x, this.y, this.z, this.yaw, this.pitch, this.onGround, this.slipperiness);
    }

    public double distanceXZ(CustomLocation other) {
        return Math.sqrt(Math.pow(this.x - other.x, 2.0) + Math.pow(this.z - other.z, 2.0));
    }

    public Location toBukkitLocation(World world) {
        return new Location(world, this.x, this.y, this.z, this.yaw, this.pitch);
    }

    public Vector toVector() {
        return new Vector(this.x, this.y, this.z);
    }

    public Vector getDirection() {
        Vector vector = new Vector();
        double rotX = this.getYaw();
        double rotY = this.getPitch();
        vector.setY(-Math.sin(Math.toRadians(rotY)));
        double xz = Math.cos(Math.toRadians(rotY));
        vector.setX(-xz * Math.sin(Math.toRadians(rotX)));
        vector.setZ(xz * Math.cos(Math.toRadians(rotX)));
        return vector;
    }

    public Vector getDirectionWithPitchOffset(float pitchOffset) {
        Vector vector = new Vector();
        double rotX = this.getYaw();
        double rotY = (double)this.getPitch() + pitchOffset;
        vector.setY(-Math.sin(Math.toRadians(rotY)));
        double xz = Math.cos(Math.toRadians(rotY));
        vector.setX(-xz * Math.sin(Math.toRadians(rotX)));
        vector.setZ(xz * Math.cos(Math.toRadians(rotX)));
        return vector;
    }

    public CustomLocation withRotation(CustomLocation other) {
        return new CustomLocation(this.x, this.y, this.z, other.yaw, other.pitch, this.onGround, (float)this.timestamp);
    }

    public Vector getNormalizedDirection() {
        double y = -Math.sin(Math.toRadians(this.pitch));
        double xz = Math.cos(Math.toRadians(this.pitch));
        return new Vector(-xz * Math.sin(Math.toRadians(this.yaw)), y, xz * Math.cos(Math.toRadians(this.yaw))).normalize();
    }

    public long getTimestamp() {
        return this.timestamp;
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

    public float getYaw() {
        return this.yaw;
    }

    public float getPitch() {
        return this.pitch;
    }

    public boolean isOnGround() {
        return this.onGround;
    }

    public float getSlipperiness() {
        return this.slipperiness;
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

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public void setOnGround(boolean onGround) {
        this.onGround = onGround;
    }

    public void setSlipperiness(float slipperiness) {
        this.slipperiness = slipperiness;
    }

    public CustomLocation(double x, double y, double z, float yaw, float pitch, boolean onGround, float slipperiness) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = yaw;
        this.pitch = pitch;
        this.onGround = onGround;
        this.slipperiness = slipperiness;
    }
}
