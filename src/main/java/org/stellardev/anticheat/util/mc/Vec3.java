package org.stellardev.anticheat.util.mc;

import org.stellardev.anticheat.util.math.FastMath;
import org.stellardev.anticheat.util.math.MathUtil;

public class Vec3 implements MathUtil {
    public double x;
    public double y;
    public double z;

    public Vec3(double x, double y, double z) {
        if (x == -0.0) {
            x = 0.0;
        }

        if (y == -0.0) {
            y = 0.0;
        }

        if (z == -0.0) {
            z = 0.0;
        }

        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3 subtractReverse(Vec3 vec) {
        return new Vec3(vec.x - this.x, vec.y - this.y, vec.z - this.z);
    }

    public double dotProduct(Vec3 vec) {
        return this.x * vec.x + this.y * vec.y + this.z * vec.z;
    }

    public Vec3 crossProduct(Vec3 vec) {
        return new Vec3(this.y * vec.z - this.z * vec.y, this.z * vec.x - this.x * vec.z, this.x * vec.y - this.y * vec.x);
    }

    public Vec3 subtract(Vec3 vec) {
        return this.subtract(vec.x, vec.y, vec.z);
    }

    public Vec3 subtract(double x, double y, double z) {
        return this.add(-x, -y, -z);
    }

    public Vec3 add(Vec3 vec) {
        return this.add(vec.x, vec.y, vec.z);
    }

    public Vec3 add(double x, double y, double z) {
        return new Vec3(this.x + x, this.y + y, this.z + z);
    }

    public double distanceTo(Vec3 vec) {
        double dx = vec.x - this.x;
        double dy = vec.y - this.y;
        double dz = vec.z - this.z;
        return FastMath.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public double squareDistanceTo(Vec3 vec) {
        double dx = vec.x - this.x;
        double dy = vec.y - this.y;
        double dz = vec.z - this.z;
        return dx * dx + dy * dy + dz * dz;
    }

    public Vec3 getIntermediateWithXValue(Vec3 vec, double x) {
        double dx = vec.x - this.x;
        double dy = vec.y - this.y;
        double dz = vec.z - this.z;
        if (dx * dx < 1.0E-7F) {
            return null;
        }

        double factor = (x - this.x) / dx;
        return factor >= 0.0 && factor <= 1.0 ? new Vec3(this.x + dx * factor, this.y + dy * factor, this.z + dz * factor) : null;
    }

    public Vec3 getIntermediateWithYValue(Vec3 vec, double y) {
        double dx = vec.x - this.x;
        double dy = vec.y - this.y;
        double dz = vec.z - this.z;
        if (dy * dy < 1.0E-7F) {
            return null;
        }

        double factor = (y - this.y) / dy;
        return factor >= 0.0 && factor <= 1.0 ? new Vec3(this.x + dx * factor, this.y + dy * factor, this.z + dz * factor) : null;
    }

    public Vec3 getIntermediateWithZValue(Vec3 vec, double z) {
        double dx = vec.x - this.x;
        double dy = vec.y - this.y;
        double dz = vec.z - this.z;
        if (dz * dz < 1.0E-7F) {
            return null;
        }

        double factor = (z - this.z) / dz;
        return factor >= 0.0 && factor <= 1.0 ? new Vec3(this.x + dx * factor, this.y + dy * factor, this.z + dz * factor) : null;
    }

    @Override
    public String toString() {
        return "(" + this.x + ", " + this.y + ", " + this.z + ")";
    }
}
