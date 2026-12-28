package com.nucleolab.physics.radiation;

/** Integrates optical depth over the exact length of the segment inside each voxel. */
public final class DoseCalculator {
    private DoseCalculator() {}

    public static DoseBreakdown from(PointRadiationSource source, Vec3d detector, ShieldingLookup material) {
        Vec3d origin = source.position();
        double distanceSquared = origin.distanceSquared(detector);
        if (!Double.isFinite(distanceSquared)) throw new IllegalArgumentException("Path length");
        if (distanceSquared == 0) return source.strength();
        double length = Math.sqrt(distanceSquared);
        double geometric = 1 / (1 + distanceSquared);

        Axis x = new Axis(origin.x(), detector.x() - origin.x());
        Axis y = new Axis(origin.y(), detector.y() - origin.y());
        Axis z = new Axis(origin.z(), detector.z() - origin.z());
        double a = 0, b = 0, g = 0, n = 0;
        double t = 0;
        while (t < 1) {
            double next = Math.min(1, Math.min(x.next, Math.min(y.next, z.next)));
            if (next > t) {
                var profile = material.at(x.cell, y.cell, z.cell);
                double dl = (next - t) * length;
                a += profile.muAlpha() * dl;
                b += profile.muBeta() * dl;
                g += profile.muGamma() * dl;
                n += profile.muNeutron() * dl;
            }
            // Cross every tied face at a corner. Zero-length cells never contribute.
            x.advanceAt(next);
            y.advanceAt(next);
            z.advanceAt(next);
            t = next;
        }
        var s = source.strength();
        return new DoseBreakdown(s.alpha() * geometric * StrictMath.exp(-a),
                s.beta() * geometric * StrictMath.exp(-b), s.gamma() * geometric * StrictMath.exp(-g),
                s.neutron() * geometric * StrictMath.exp(-n));
    }

    public static DoseBreakdown total(Iterable<PointRadiationSource> sources, Vec3d detector, ShieldingLookup material) {
        DoseBreakdown total = DoseBreakdown.BACKGROUND;
        for (var source : sources) total = total.plus(from(source, detector, material));
        return total;
    }

    private static final class Axis {
        private final int direction;
        private final double interval;
        private int cell;
        private double next;

        Axis(double start, double delta) {
            cell = (int) Math.floor(start);
            direction = (int) Math.signum(delta);
            interval = delta == 0 ? Double.POSITIVE_INFINITY : Math.abs(1 / delta);
            next = delta == 0 ? Double.POSITIVE_INFINITY :
                    ((direction > 0 ? cell + 1.0 : cell) - start) / delta;
        }

        void advanceAt(double t) {
            if (next == t) {
                cell += direction;
                next += interval;
            }
        }
    }
}
