package com.nucleolab.physics.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Ideal non-relativistic cyclotron. The linewidth and minimum game energies are teaching controls. */
public final class CyclotronModel {
    public static final double RADIUS_METRES = 0.45;
    public static final double WIDTH_MHZ = 0.36;
    private static final double C = 299.792458; // metres per microsecond

    public enum Ion {
        PROTON(1, ParticleSpecies.PROTON.massMeV),
        DEUTERON(1, 1875.612945),
        ALPHA(2, ParticleSpecies.ALPHA.massMeV);

        public final int q;
        public final double massMeV;
        Ion(int charge, double mass) { this.q = charge; this.massMeV = mass; }
    }

    public enum Target {
        O18("O-18(p,n)F-18", Ion.PROTON, "f18", 2.574, 2.574),
        NE22("Ne-22(p,n)Na-22", Ion.PROTON, "na22", 3.790, 3.790),
        MO98("Mo-98(d,p)Mo-99", Ion.DEUTERON, "mo99", 0, 3.0),
        CO59("Co-59(d,p)Co-60", Ion.DEUTERON, "co60", 0, 3.5);

        public final String reaction;
        public final Ion ion;
        public final String output;
        public final double thresholdMeV;
        public final double gameMinimumMeV;

        Target(String reaction, Ion ion, String output, double threshold, double gameMinimum) {
            this.reaction = reaction;
            this.ion = ion;
            this.output = output;
            this.thresholdMeV = threshold;
            this.gameMinimumMeV = gameMinimum;
        }
    }

    public record Beam(Ion ion, double frequencyMHz, double efficiency, double energyMeV) {
        public Optional<String> product(Target target) {
            return target != null && ion == target.ion && energyMeV >= target.gameMinimumMeV
                    ? Optional.of(target.output) : Optional.empty();
        }
    }

    private CyclotronModel() {}

    public static double frequencyMHz(Ion ion, double tesla) {
        if (!Double.isFinite(tesla) || tesla < 0) throw new IllegalArgumentException("Field magnitude");
        return Math.abs(ion.q) * tesla * C * C / (2 * Math.PI * ion.massMeV);
    }

    public static double maximumEnergyMeV(Ion ion, double tesla, double radiusMetres) {
        if (!Double.isFinite(tesla + radiusMetres) || tesla < 0 || radiusMetres <= 0) {
            throw new IllegalArgumentException("Invalid magnet or radius");
        }
        double momentum = C * Math.abs(ion.q) * tesla * radiusMetres;
        return momentum * momentum / (2 * ion.massMeV);
    }

    public static Beam beam(Ion ion, double tesla, double radioMHz) {
        if (!Double.isFinite(radioMHz) || radioMHz < 0) throw new IllegalArgumentException("RF frequency");
        double fc = frequencyMHz(ion, tesla);
        double detuning = (radioMHz - fc) / WIDTH_MHZ;
        double eta = 1 / (1 + detuning * detuning);
        return new Beam(ion, fc, eta, maximumEnergyMeV(ion, tesla, RADIUS_METRES) * eta);
    }

    /** Alternate two D-shaped electrodes. Each crossing adds an equal illustrative energy increment. */
    public static List<TrackPoint> orbit(Beam beam) {
        if (beam.energyMeV() <= 0) return List.of();
        var points = new ArrayList<TrackPoint>();
        double z = 0;
        for (int half = 1; half <= 16; half++) {
            double side = half % 2 == 1 ? 1 : -1;
            double r = .82 * StrictMath.sqrt(half * beam.efficiency() / 16);
            for (int i = 0; i <= 28; i++) {
                double angle = Math.PI * i / 28;
                points.add(new TrackPoint(side * (.036 + r * StrictMath.sin(angle)),
                        z + side * r * (1 - StrictMath.cos(angle))));
            }
            z += side * 2 * r;
        }
        return List.copyOf(points);
    }
}
