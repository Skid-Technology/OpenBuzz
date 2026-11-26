package org.stellardev.anticheat.util.mc;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.util.Vector;

public class BoundingBox {
    private double minX;
    private double minY;
    private double minZ;
    private double maxX;
    private double maxY;
    private double maxZ;

    public BoundingBox(CustomLocation location, double width, double minYOffset, double maxYOffset) {
        this.minX = location.getX() - width;
        this.maxX = location.getX() + width;
        this.minY = location.getY() + minYOffset;
        this.maxY = location.getY() + maxYOffset;
        this.minZ = location.getZ() - width;
        this.maxZ = location.getZ() + width;
    }

    public BoundingBox(Location location, double width, double minYOffset, double maxYOffset) {
        this.minX = location.getX() - width;
        this.maxX = location.getX() + width;
        this.minY = location.getY() + minYOffset;
        this.maxY = location.getY() + maxYOffset;
        this.minZ = location.getZ() - width;
        this.maxZ = location.getZ() + width;
    }

    public BoundingBox offset(Block block) {
        int x = block.getX();
        int y = block.getY();
        int z = block.getZ();
        return new BoundingBox(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }

    public BoundingBox expand(double x, double y, double z) {
        double minX = this.minX - x;
        double minY = this.minY - y;
        double minZ = this.minZ - z;
        double maxX = this.maxX + x;
        double maxY = this.maxY + y;
        double maxZ = this.maxZ + z;
        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public BoundingBox addCoord(Vector vector) {
        double minX = this.minX;
        double minY = this.minY;
        double minZ = this.minZ;
        double maxX = this.maxX;
        double maxY = this.maxY;
        double maxZ = this.maxZ;
        double x = vector.getX();
        double y = vector.getY();
        double z = vector.getZ();
        if (x < 0.0) {
            minX += x;
        } else {
            maxX += x;
        }

        if (y < 0.0) {
            minY += y;
        } else {
            maxY += y;
        }

        if (z < 0.0) {
            minZ += z;
        } else {
            maxZ += z;
        }

        return new BoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public boolean intersects(BoundingBox other) {
        return this.maxX >= other.minX
            && this.minX <= other.maxX
            && this.maxY >= other.minY
            && this.minY <= other.maxY
            && this.maxZ >= other.minZ
            && this.minZ <= other.maxZ;
    }

    public boolean[] intersectsAxes(BoundingBox other) {
        return new boolean[]{
            this.maxX >= other.minX && this.minX <= other.maxX,
            this.maxY >= other.minY && this.minY <= other.maxY,
            this.maxZ >= other.minZ && this.minZ <= other.maxZ
        };
    }

    public Vector rayTrace(Vector origin, Vector direction, double minDistance, double maxDistance) {
        Vector invDir = new Vector(1.0 / direction.getX(), 1.0 / direction.getY(), 1.0 / direction.getZ());
        if (direction.getX() != 0.0 || !(origin.getX() < Math.min(this.minX, this.maxX)) && !(origin.getX() > Math.max(this.minX, this.maxX))) {
            if (direction.getY() != 0.0 || !(origin.getY() < Math.min(this.minY, this.maxY)) && !(origin.getY() > Math.max(this.minY, this.maxY))) {
                if (direction.getZ() != 0.0 || !(origin.getZ() < Math.min(this.minZ, this.maxZ)) && !(origin.getZ() > Math.max(this.minZ, this.maxZ))) {
                    double t1 = (this.minX - origin.getX()) * invDir.getX();
                    double t2 = (this.maxX - origin.getX()) * invDir.getX();
                    double t3 = (this.minY - origin.getY()) * invDir.getY();
                    double t4 = (this.maxY - origin.getY()) * invDir.getY();
                    double t5 = (this.minZ - origin.getZ()) * invDir.getZ();
                    double t6 = (this.maxZ - origin.getZ()) * invDir.getZ();
                    double tMin = Math.max(Math.max(Math.min(t1, t2), Math.min(t3, t4)), Math.min(t5, t6));
                    double tMax = Math.min(Math.min(Math.max(t1, t2), Math.max(t3, t4)), Math.max(t5, t6));
                    if (!(tMax < minDistance) && !(tMin > maxDistance) && !(tMin > tMax)) {
                        Vector hitPoint = origin.clone();
                        Vector scaledDir = direction.clone();
                        scaledDir.multiply(tMin);
                        hitPoint.add(scaledDir);
                        return hitPoint;
                    } else {
                        return null;
                    }
                } else {
                    return null;
                }
            } else {
                return null;
            }
        } else {
            return null;
        }
    }

    public double getMinX() {
        return this.minX;
    }

    public double getMinY() {
        return this.minY;
    }

    public double getMinZ() {
        return this.minZ;
    }

    public double getMaxX() {
        return this.maxX;
    }

    public double getMaxY() {
        return this.maxY;
    }

    public double getMaxZ() {
        return this.maxZ;
    }

    public void setMinX(double minX) {
        this.minX = minX;
    }

    public void setMinY(double minY) {
        this.minY = minY;
    }

    public void setMinZ(double minZ) {
        this.minZ = minZ;
    }

    public void setMaxX(double maxX) {
        this.maxX = maxX;
    }

    public void setMaxY(double maxY) {
        this.maxY = maxY;
    }

    public void setMaxZ(double maxZ) {
        this.maxZ = maxZ;
    }

    public BoundingBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.minX = minX;
        this.minY = minY;
        this.minZ = minZ;
        this.maxX = maxX;
        this.maxY = maxY;
        this.maxZ = maxZ;
    }
}
