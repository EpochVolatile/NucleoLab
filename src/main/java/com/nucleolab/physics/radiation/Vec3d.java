package com.nucleolab.physics.radiation;

public record Vec3d(double x, double y, double z) {
    public Vec3d {
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z))
            throw new IllegalArgumentException("Non-finite position");
    }

    public double distanceSquared(Vec3d other) {
        double dx = other.x - x, dy = other.y - y, dz = other.z - z;
        return dx * dx + dy * dy + dz * dz;
    }
}
