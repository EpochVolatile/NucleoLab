package com.nucleolab.physics.particle;

import java.util.ArrayList;
import java.util.Random;

/** A track in the x,z plane. With +B along +y, positive charge moving east bends south. */
public final class CloudChamberTrackSolver {
    public static final double TESLA_PER_COIL = 0.5;
    public static final double MAX_TESLA = 2.0;
    private static final double MM_PER_UNIT = 12.0;
    private static final double STEP = 0.025;

    private CloudChamberTrackSolver() {}

    public static double field(int signedCoils) {
        return Math.clamp(signedCoils * TESLA_PER_COIL, -MAX_TESLA, MAX_TESLA);
    }

    public static double momentumMeV(double energy, double mass) {
        if (!(energy >= 0 && mass > 0) || !Double.isFinite(energy + mass)) {
            throw new IllegalArgumentException("Invalid particle energy");
        }
        return StrictMath.sqrt(energy * energy + 2 * energy * mass);
    }

    /** Approximate inverse millimetres, transverse momentum in MeV/c. */
    public static double curvature(ParticleSpecies species, double energy, double tesla) {
        return curvature(species, energy, tesla, species.q);
    }

    private static double curvature(ParticleSpecies species, double energy, double tesla, int q) {
        if (energy <= 0 || !Double.isFinite(tesla)) throw new IllegalArgumentException("Invalid track");
        double p = momentumMeV(energy, species.massMeV);
        return tesla == 0 ? 0 : 0.3 * q * tesla / p;
    }

    public static ParticleTrack trace(ParticleSpecies species, double tesla, long seed) {
        return trace(species, species.kineticEnergyMeV, tesla, seed);
    }

    public static ParticleTrack trace(ParticleSpecies species, double energy, double tesla, long seed) {
        var random = new Random(seed);
        int charge = species.charge(seed);
        double kappa = curvature(species, energy, tesla, charge);
        boolean cosmic = species == ParticleSpecies.COSMIC_MUON;
        double x = cosmic ? -1 : -0.64;
        double z = cosmic ? random.nextDouble(-0.52, 0.52) : 0;
        double heading = cosmic ? StrictMath.atan2(random.nextDouble(-0.52, 0.52) - z, 2)
                : random.nextDouble(-1.03, 1.03);
        var points = new ArrayList<TrackPoint>();
        points.add(new TrackPoint(x, z));
        // Limit tiny radii to about one turn. Tighter coils remain legible without drawing over themselves.
        double length = Math.min(species.range, 5.45 / Math.max(1e-12, Math.abs(kappa) * MM_PER_UNIT));
        if (species == ParticleSpecies.ALPHA) length *= random.nextDouble(0.78, 1.05);
        while (length > 1e-9) {
            double step = Math.min(STEP, length);
            double turn = kappa * MM_PER_UNIT * step + species.jitter * random.nextGaussian();
            double dx = step * StrictMath.cos(heading + turn * 0.5);
            double dz = step * StrictMath.sin(heading + turn * 0.5);
            double fraction = Math.min(clip(x, dx), clip(z, dz));
            x = Math.clamp(x + fraction * dx, -1, 1);
            z = Math.clamp(z + fraction * dz, -1, 1);
            points.add(new TrackPoint(x, z));
            if (fraction < 1) break;
            heading += turn;
            length -= step;
        }
        return new ParticleTrack(species, points, kappa, energy, tesla);
    }

    private static double clip(double coordinate, double delta) {
        if (coordinate + delta > 1) return (1 - coordinate) / delta;
        if (coordinate + delta < -1) return (-1 - coordinate) / delta;
        return 1;
    }
}
