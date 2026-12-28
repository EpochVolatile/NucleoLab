package com.nucleolab.physics.particle;

import java.util.Arrays;
import java.util.List;
import java.util.Random;

/** A fixed number of incident alphas, including those that miss the resolved angle bins. */
public final class RutherfordScatteringModel {
    public enum Foil {
        NONE(0), ALUMINUM(13), IRON(26), COPPER(29), GOLD(79);
        public final int z;
        Foil(int z) { this.z = z; }
    }

    public static final int BINS = 18;
    public static final int PULSE_SIZE = 8192;
    public static final double ALPHA_MEV = 5;
    private RutherfordScatteringModel() {}

    public record Pulse(List<Integer> counts) {
        public Pulse { counts = List.copyOf(counts); }
        public int forward() { return counts.get(0); }
        public int backscatter() { return counts.subList(10, BINS).stream().mapToInt(Integer::intValue).sum(); }
        public int total() { return counts.stream().mapToInt(Integer::intValue).sum(); }
    }

    public static double weight(Foil foil, double energyMeV, double degrees) {
        if (!(energyMeV > 0) || !Double.isFinite(energyMeV) || !(degrees > 0 && degrees <= 180)) {
            throw new IllegalArgumentException("Invalid scattering parameters");
        }
        double s = StrictMath.sin(StrictMath.toRadians(degrees * 0.5));
        double ratio = foil.z / (energyMeV * s * s);
        return ratio * ratio;
    }

    /** Bin 0 holds the unresolved forward beam. Other bins integrate equal polar steps with the sin θ Jacobian. */
    public static double[] probabilities(Foil foil, double energyMeV) {
        double[] bins = new double[BINS];
        double sum = 0;
        for (int i = 1; i < BINS; i++) {
            double angle = i * 10;
            bins[i] = weight(foil, energyMeV, angle) * StrictMath.sin(StrictMath.toRadians(angle));
            sum += bins[i];
        }
        // Common exposure for every foil. Normalizing scattered angles alone would cancel the Z² contrast.
        double gold = Math.min(.8, .18 * StrictMath.pow(ALPHA_MEV / energyMeV, 2));
        double scattered = gold * StrictMath.pow(foil.z / 79.0, 2);
        bins[0] = 1 - scattered;
        if (sum > 0) for (int i = 1; i < BINS; i++) bins[i] *= scattered / sum;
        return bins;
    }

    public static Pulse sample(Foil foil, double energyMeV, int particles, long seed) {
        if (particles < 0) throw new IllegalArgumentException("Negative incident count");
        var cdf = probabilities(foil, energyMeV);
        for (int i = 1; i < BINS; i++) cdf[i] += cdf[i - 1];
        var rng = new Random(seed);
        var counts = new int[BINS];
        for (int i = 0; i < particles; i++) {
            double value = rng.nextDouble();
            int bin = 0;
            while (bin < BINS - 1 && value >= cdf[bin]) bin++;
            counts[bin]++;
        }
        return new Pulse(Arrays.stream(counts).boxed().toList());
    }
}
