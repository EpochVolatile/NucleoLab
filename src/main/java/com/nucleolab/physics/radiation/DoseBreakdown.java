package com.nucleolab.physics.radiation;

/** Simulated external dose rates in µSv per game hour. Both beta signs share a channel. */
public record DoseBreakdown(double alpha, double beta, double gamma, double neutron) {
    public static final DoseBreakdown ZERO = new DoseBreakdown(0, 0, 0, 0);
    public static final DoseBreakdown BACKGROUND = new DoseBreakdown(0, 0, 0.08, 0.01);

    public DoseBreakdown {
        if (alpha < 0 || beta < 0 || gamma < 0 || neutron < 0 ||
                !Double.isFinite(alpha + beta + gamma + neutron)) throw new IllegalArgumentException("Invalid rate");
    }

    public double total() { return alpha + beta + gamma + neutron; }

    public DoseBreakdown plus(DoseBreakdown other) {
        return new DoseBreakdown(alpha + other.alpha, beta + other.beta, gamma + other.gamma, neutron + other.neutron);
    }

    public DoseBreakdown withProtectiveClothing(int pieces) {
        if (pieces < 0 || pieces > 4) throw new IllegalArgumentException("Invalid armor count");
        return new DoseBreakdown(alpha * (1 - 0.2475 * pieces), beta * (1 - 0.12 * pieces), gamma, neutron);
    }

    /** Combines standard Lab Suit (α/β) with Lead-Borated Radiation Exosuit (α/β/γ/n composite shielding). */
    public DoseBreakdown withAdvancedArmor(int labPieces, int exosuitPieces) {
        if (labPieces < 0 || exosuitPieces < 0 || labPieces + exosuitPieces > 4) {
            throw new IllegalArgumentException("Invalid combined armor count");
        }
        double aFactor = Math.max(0.0, 1.0 - 0.2475 * labPieces - 0.25 * exosuitPieces);
        double bFactor = Math.max(0.0, 1.0 - 0.12 * labPieces - 0.25 * exosuitPieces);
        double gFactor = Math.max(0.15, 1.0 - 0.2125 * exosuitPieces); // Full 4-piece lead-tungsten exosuit cuts γ by 85%
        double nFactor = Math.max(0.25, 1.0 - 0.1875 * exosuitPieces); // Borated-PE liner cuts neutrons by 75%
        return new DoseBreakdown(alpha * aFactor, beta * bFactor, gamma * gFactor, neutron * nFactor);
    }

    public double doseForSeconds(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("Elapsed time");
        return com.nucleolab.physics.Quantities.nonnegative(total() * (seconds / 3600));
    }

    /** Constant-rate projection for the in-game badge, ignoring future position and day changes. */
    public double hoursToTarget(double accumulated, double target) {
        if (!Double.isFinite(accumulated) || !Double.isFinite(target) || accumulated < 0 || target < 0)
            throw new IllegalArgumentException("Dose budget");
        if (accumulated >= target) return 0;
        return total() == 0 ? Double.POSITIVE_INFINITY : (target - accumulated) / total();
    }

    public DoseBand band() { return DoseBand.at(total()); }
}
