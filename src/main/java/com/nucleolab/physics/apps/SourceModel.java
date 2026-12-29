package com.nucleolab.physics.apps;

import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.radiation.DoseBreakdown;
import java.util.Optional;

/**
 * Sealed teaching cartridges. Stored activity is a fraction of a fresh lesson lot.
 * A lot keeps its own game clock through storage and assembly. FE and response
 * coefficients below are game values, never watts or engineering specifications.
 */
public final class SourceModel {
    private SourceModel() {}

    public enum Family { DIRECT, THERMAL, TRANSMISSION }

    public enum Isotope {
        NICKEL("ni63", Family.DIRECT, .125),
        CARBON("c14", Family.DIRECT, .25),
        TRITIUM("h3", Family.DIRECT, .0625),
        PLUTONIUM("pu238", Family.THERMAL, 12),
        STRONTIUM("sr90", Family.THERMAL, 8),
        AMERICIUM("am241", Family.THERMAL, 3),
        COBALT("co60", Family.TRANSMISSION, 0),
        CAESIUM("cs137", Family.TRANSMISSION, 0);

        public final String id;
        public final Family family;
        private final double nominal;

        Isotope(String id, Family family, double nominal) {
            this.id = id;
            this.family = family;
            this.nominal = nominal;
        }

        public String label() {
            return this == NICKEL ? "Ni-63" : NuclideRegistry.require(id).label();
        }

        public String physicalHalfLife() {
            return this == NICKEL ? "≈100 a" : NuclideRegistry.require(id).realHalfLifeDisplay();
        }

        public double gameSeconds() {
            // The historical nickel target is an independent item outside the core chart.
            return this == NICKEL ? 10800 : NuclideRegistry.require(id).gameHalfLifeSeconds();
        }

        public double remaining(double initial, long start, long now) {
            if (start < 0 || now < 0) throw new IllegalArgumentException("negative game time");
            return fraction(initial) * StrictMath.pow(.5, Math.max(0, now - start) / (20 * gameSeconds()));
        }

        public double fe(double remaining) { return nominal * fraction(remaining); }

        public DoseBreakdown external(double remaining) {
            double f = fraction(remaining);
            return switch (this) {
                case PLUTONIUM, STRONTIUM -> RtgModel.output(id, f).external();
                case AMERICIUM -> new DoseBreakdown(0, 0, .025 * f, 0);
                case COBALT, CAESIUM -> new DoseBreakdown(0, 0, .12 * f, 0);
                default -> new DoseBreakdown(0, 0, 0, 0);
            };
        }

        public static Optional<Isotope> find(String id) {
            for (var isotope : values()) if (isotope.id.equals(id)) return Optional.of(isotope);
            return Optional.empty();
        }
    }

    /** The handheld load is a few hundredths of a game FE per tick. */
    public static boolean fieldSupply(Isotope isotope, double remaining) {
        return isotope.family == Family.DIRECT && isotope.fe(remaining) >= .02;
    }

    /** One loaded tick only. Surplus at a full bus is lost, including fractions. */
    public record Delivery(int whole, double carry) {}
    public static Delivery deliver(double carry, double output, int space) {
        if (!(carry >= 0 && carry < 1) || !(output >= 0 && output <= 12) || space < 0)
            throw new IllegalArgumentException("invalid power balance");
        double total = output + carry;
        if (total >= space) return new Delivery(space, 0);
        int whole = (int) total;
        return new Delivery(whole, total - whole);
    }

    public static final double MINIMUM = 1.0 / 64;
    public enum Medium {
        AIR(0), GLASS(.12), WOOD(.21), WATER(.4), ROCK(.72), METAL(1.25), SHIELD(2.1);
        private final double loss;
        Medium(double loss) { this.loss = loss; }
    }

    /** Relative counts over a synthetic observation window. The empty-path
     * reference is corrected for ageing of this specific source between scans. */
    public record Reading(int reference, int counts, int transmissionPermille, int signal) {}
    public static Reading measure(Isotope isotope, double zero, double now, Medium first, Medium second) {
        if (isotope.family != Family.TRANSMISSION || fraction(zero) < MINIMUM
                || fraction(now) < MINIMUM || now > zero)
            throw new IllegalArgumentException("invalid reference");
        double scale = isotope == Isotope.COBALT ? .8 : 1;
        int stored = (int) Math.round(zero * 16000);
        int expected = Math.max(1, (int) Math.round(stored * (now / zero)));
        int observed = (int) Math.round(expected * StrictMath.exp(-scale * (first.loss + second.loss)));
        double ratio = (double) observed / expected;
        // Reserve 0 for offline / lost reference. 1 means a clear path.
        return new Reading(expected, observed, (int) Math.round(1000 * ratio),
                1 + (int) Math.round(14 * (1 - ratio)));
    }

    private static double fraction(double value) {
        if (!(value >= 0 && value <= 1)) throw new IllegalArgumentException("invalid relative activity");
        return value;
    }
}
