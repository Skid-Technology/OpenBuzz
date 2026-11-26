package org.stellardev.anticheat.util.mc;

import com.comphenix.protocol.wrappers.BlockPosition;

public class AxisAlignedBB {
    public double minX;
    public double minY;
    public double minZ;
    public double maxX;
    public double maxY;
    public double maxZ;

    public AxisAlignedBB(double x1, double y1, double z1, double x2, double y2, double z2) {
        this.minX = Math.min(x1, x2);
        this.minY = Math.min(y1, y2);
        this.minZ = Math.min(z1, z2);
        this.maxX = Math.max(x1, x2);
        this.maxY = Math.max(y1, y2);
        this.maxZ = Math.max(z1, z2);
    }

    public AxisAlignedBB(double x, double y, double z) {
        this.minX = this.maxX = x;
        this.minY = this.maxY = y;
        this.minZ = this.maxZ = z;
    }

    public AxisAlignedBB(BlockPosition pos1, BlockPosition pos2) {
        this.minX = pos1.getX();
        this.minY = pos1.getY();
        this.minZ = pos1.getZ();
        this.maxX = pos2.getX();
        this.maxY = pos2.getY();
        this.maxZ = pos2.getZ();
    }

    public AxisAlignedBB addCoord(double x, double y, double z) {
        double minX = this.minX;
        double minY = this.minY;
        double minZ = this.minZ;
        double maxX = this.maxX;
        double maxY = this.maxY;
        double maxZ = this.maxZ;
        if (x < 0.0) {
            minX += x;
        } else if (x > 0.0) {
            maxX += x;
        }

        if (y < 0.0) {
            minY += y;
        } else if (y > 0.0) {
            maxY += y;
        }

        if (z < 0.0) {
            minZ += z;
        } else if (z > 0.0) {
            maxZ += z;
        }

        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public AxisAlignedBB offsetInPlace(double x, double y, double z) {
        this.minX += x;
        this.minY += y;
        this.minZ += z;
        this.maxX += x;
        this.maxY += y;
        this.maxZ += z;
        return this;
    }

    public AxisAlignedBB expand(double x, double y, double z) {
        double minX = this.minX - x;
        double minY = this.minY - y;
        double minZ = this.minZ - z;
        double maxX = this.maxX + x;
        double maxY = this.maxY + y;
        double maxZ = this.maxZ + z;
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public AxisAlignedBB union(AxisAlignedBB other) {
        double minX = Math.min(this.minX, other.minX);
        double minY = Math.min(this.minY, other.minY);
        double minZ = Math.min(this.minZ, other.minZ);
        double maxX = Math.max(this.maxX, other.maxX);
        double maxY = Math.max(this.maxY, other.maxY);
        double maxZ = Math.max(this.maxZ, other.maxZ);
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public Vec3 calculateIntercept(Vec3 vecA, Vec3 vecB) {
        Vec3 minXVec = vecA.getIntermediateWithXValue(vecB, this.minX);
        Vec3 maxXVec = vecA.getIntermediateWithXValue(vecB, this.maxX);
        Vec3 minYVec = vecA.getIntermediateWithYValue(vecB, this.minY);
        Vec3 maxYVec = vecA.getIntermediateWithYValue(vecB, this.maxY);
        Vec3 minZVec = vecA.getIntermediateWithZValue(vecB, this.minZ);
        Vec3 maxZVec = vecA.getIntermediateWithZValue(vecB, this.maxZ);
        if (!this.isVecInYZ(minXVec)) {
            minXVec = null;
        }

        if (!this.isVecInYZ(maxXVec)) {
            maxXVec = null;
        }

        if (!this.isVecInXZ(minYVec)) {
            minYVec = null;
        }

        if (!this.isVecInXZ(maxYVec)) {
            maxYVec = null;
        }

        if (!this.isVecInXY(minZVec)) {
            minZVec = null;
        }

        if (!this.isVecInXY(maxZVec)) {
            maxZVec = null;
        }

        Vec3 closest = null;
        if (minXVec != null) {
            closest = minXVec;
        }

        if (maxXVec != null && (closest == null || vecA.squareDistanceTo(maxXVec) < vecA.squareDistanceTo(closest))) {
            closest = maxXVec;
        }

        if (minYVec != null && (closest == null || vecA.squareDistanceTo(minYVec) < vecA.squareDistanceTo(closest))) {
            closest = minYVec;
        }

        if (maxYVec != null && (closest == null || vecA.squareDistanceTo(maxYVec) < vecA.squareDistanceTo(closest))) {
            closest = maxYVec;
        }

        if (minZVec != null && (closest == null || vecA.squareDistanceTo(minZVec) < vecA.squareDistanceTo(closest))) {
            closest = minZVec;
        }

        if (maxZVec != null && (closest == null || vecA.squareDistanceTo(maxZVec) < vecA.squareDistanceTo(closest))) {
            closest = maxZVec;
        }

        return closest == null ? null : closest;
    }

    public static AxisAlignedBB fromBounds(double x1, double y1, double z1, double x2, double y2, double z2) {
        double minX = Math.min(x1, x2);
        double minY = Math.min(y1, y2);
        double minZ = Math.min(z1, z2);
        double maxX = Math.max(x1, x2);
        double maxY = Math.max(y1, y2);
        double maxZ = Math.max(z1, z2);
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public AxisAlignedBB offset(double x, double y, double z) {
        return new AxisAlignedBB(this.minX + x, this.minY + y, this.minZ + z, this.maxX + x, this.maxY + y, this.maxZ + z);
    }

    public double calculateXOffset(AxisAlignedBB other, double offsetX) {
        if (other.maxY > this.minY && other.minY < this.maxY && other.maxZ > this.minZ && other.minZ < this.maxZ) {
            if (offsetX > 0.0 && other.maxX <= this.minX) {
                double maxDelta = this.minX - other.maxX;
                if (maxDelta < offsetX) {
                    offsetX = maxDelta;
                }
            } else if (offsetX < 0.0 && other.minX >= this.maxX) {
                double maxDelta = this.maxX - other.minX;
                if (maxDelta > offsetX) {
                    offsetX = maxDelta;
                }
            }

            return offsetX;
        } else {
            return offsetX;
        }
    }

    public double calculateYOffset(AxisAlignedBB other, double offsetY) {
        if (other.maxX > this.minX && other.minX < this.maxX && other.maxZ > this.minZ && other.minZ < this.maxZ) {
            if (offsetY > 0.0 && other.maxY <= this.minY) {
                double maxDelta = this.minY - other.maxY;
                if (maxDelta < offsetY) {
                    offsetY = maxDelta;
                }
            } else if (offsetY < 0.0 && other.minY >= this.maxY) {
                double maxDelta = this.maxY - other.minY;
                if (maxDelta > offsetY) {
                    offsetY = maxDelta;
                }
            }

            return offsetY;
        } else {
            return offsetY;
        }
    }

    public double calculateZOffset(AxisAlignedBB other, double offsetZ) {
        if (other.maxX > this.minX && other.minX < this.maxX && other.maxY > this.minY && other.minY < this.maxY) {
            if (offsetZ > 0.0 && other.maxZ <= this.minZ) {
                double maxDelta = this.minZ - other.maxZ;
                if (maxDelta < offsetZ) {
                    offsetZ = maxDelta;
                }
            } else if (offsetZ < 0.0 && other.minZ >= this.maxZ) {
                double maxDelta = this.maxZ - other.minZ;
                if (maxDelta > offsetZ) {
                    offsetZ = maxDelta;
                }
            }

            return offsetZ;
        } else {
            return offsetZ;
        }
    }

    public boolean intersectsWith(AxisAlignedBB other) {
        return !(other.maxX > this.minX) || !(other.minX < this.maxX)
            ? false
            : (other.maxY > this.minY && other.minY < this.maxY ? other.maxZ > this.minZ && other.minZ < this.maxZ : false);
    }

    public boolean isVecInside(Vec3 vec) {
        return !(vec.x > this.minX) || !(vec.x < this.maxX)
            ? false
            : (vec.y > this.minY && vec.y < this.maxY ? vec.z > this.minZ && vec.z < this.maxZ : false);
    }

    public double getAverageEdgeLength() {
        double sizeX = this.maxX - this.minX;
        double sizeY = this.maxY - this.minY;
        double sizeZ = this.maxZ - this.minZ;
        return (sizeX + sizeY + sizeZ) / 3.0;
    }

    public AxisAlignedBB contract(double x, double y, double z) {
        double minX = this.minX + x;
        double minY = this.minY + y;
        double minZ = this.minZ + z;
        double maxX = this.maxX - x;
        double maxY = this.maxY - y;
        double maxZ = this.maxZ - z;
        return new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
    }

    private boolean isVecInYZ(Vec3 vec) {
        return vec == null ? false : vec.y >= this.minY && vec.y <= this.maxY && vec.z >= this.minZ && vec.z <= this.maxZ;
    }

    private boolean isVecInXZ(Vec3 vec) {
        return vec == null ? false : vec.x >= this.minX && vec.x <= this.maxX && vec.z >= this.minZ && vec.z <= this.maxZ;
    }

    private boolean isVecInXY(Vec3 vec) {
        return vec == null ? false : vec.x >= this.minX && vec.x <= this.maxX && vec.y >= this.minY && vec.y <= this.maxY;
    }

    @Override
    public String toString() {
        return "box[" + this.minX + ", " + this.minY + ", " + this.minZ + " -> " + this.maxX + ", " + this.maxY + ", " + this.maxZ + "]";
    }

    public boolean hasNaN() {
        return Double.isNaN(this.minX)
            || Double.isNaN(this.minY)
            || Double.isNaN(this.minZ)
            || Double.isNaN(this.maxX)
            || Double.isNaN(this.maxY)
            || Double.isNaN(this.maxZ);
    }

    public AxisAlignedBB copy() {
        return new AxisAlignedBB(this.minX, this.minY, this.minZ, this.maxX, this.maxY, this.maxZ);
    }
}
