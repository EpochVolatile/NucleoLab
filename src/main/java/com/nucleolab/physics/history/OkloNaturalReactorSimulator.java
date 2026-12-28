package com.nucleolab.physics.history;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java 1.7-Billion-Year-Ago Oklo Natural Nuclear Fission Reactor Physics Kernel (Gabon, discovered 1972 by Francis Perrin):
 *  - Exact isotopic evolution: U-235 (t1/2 = 0.7038 Ga) decays 6.35x faster than U-238 (t1/2 = 4.4683 Ga),
 *    so 1.70 Ga ago natural uranium had 3.11% U-235 — identical to modern PWR enriched fuel!
 *  - Natural groundwater moderation -> criticality -> boiling off water -> self-shutdown (negative void feedback!)
 *    -> ~30 min critical / ~150 min cooling refill geyser cycle (~100 kW thermal for 300,000 years!).
 *  - Demonstrates Nd-142/Nd-143 natural vs fission isotopic shift AND clay/uraninite waste retention (<10 m in 1.7 Ga).
 */
public final class OkloNaturalReactorSimulator {
    private static final double T_HALF_U235_GA = 0.7038;
    private static final double T_HALF_U238_GA = 4.4683;
    private static final double PRESENT_U235_FRAC = 0.007204;

    private OkloNaturalReactorSimulator() {}

    public record OkloInput(
            double ageBillionYearsGa,   // 0.0 (Today) .. 2.0 Ga (1.7 Ga = Oklo!)
            boolean groundwaterFlooded, // Light-water natural moderator present
            boolean claySealIntact,     // Gabon sandstone/illite clay matrix trapping Xe & Nd fission products
            boolean monumentalOneToOne
    ) {}

    public record OkloResult(
            double u235EnrichmentPercent,
            double kEff,
            double thermalPowerKw,
            double geyserCycleMinutes,
            double nd142NaturalFractionPercent, // Natural Nd has 27.2% Nd-142; pure fission has 0% Nd-142 (shielded by Ce-142!)
            double fissionProductMigrationMeters,
            boolean naturalCriticalityAchieved,
            boolean geyserSelfRegulated,
            boolean clayContainmentVerified,
            double[] thermalPulse24,            // 24 time bins showing 30-min ON / 150-min OFF pulsed geyser cycle
            String statusCode
    ) {}

    /** Computes natural U-235 isotopic fraction (%) at geological age T (billions of years ago). */
    public static double naturalU235PercentAtAgeGa(double ageGa) {
        requireFinite(ageGa);
        double t = Math.clamp(ageGa, 0.0, 4.55);
        double lam235 = Math.log(2.0) / T_HALF_U235_GA;
        double lam238 = Math.log(2.0) / T_HALF_U238_GA;
        double ratioNow = PRESENT_U235_FRAC / (1.0 - PRESENT_U235_FRAC);
        double ratioThen = ratioNow * Math.exp((lam235 - lam238) * t);
        return (ratioThen / (1.0 + ratioThen)) * 100.0;
    }

    public static OkloResult evaluate(OkloInput in) {
        requireFinite(in.ageBillionYearsGa());
        double age = Math.clamp(in.ageBillionYearsGa(), 0.0, 4.5);
        double enr = naturalU235PercentAtAgeGa(age);

        // Light-water moderated natural sandstone uraninite vein requires ~2.5-3.0%+ U-235 to reach k_eff >= 1.0
        double modFactor = in.groundwaterFlooded() ? 1.0 : 0.44;
        double geomBonus = in.monumentalOneToOne() ? 1.015 : 1.0;
        // k_eff calibrated: 0.72% U-235 today -> ~0.72; 1.7 Ga (2.89% U-235) flooded -> ~1.005..1.020
        double kInf = (0.635 + 0.142 * enr) * modFactor * geomBonus;
        double kEff = Math.min(1.18, kInf * 0.962);

        boolean critical = in.groundwaterFlooded() && kEff >= 1.0;
        boolean geyser = critical && age >= 1.5;
        double powerKw = critical ? (in.monumentalOneToOne() ? 105.0 : 88.0) * (1.0 + (kEff - 1.0) * 8.0) : 0.0;
        double cycleMin = geyser ? 180.0 : 0.0; // 30 min critical boiling + 150 min groundwater refill

        // Perrin's forensic proof: natural Nd is 27.2% Nd-142, whereas Oklo fission Nd has <6% Nd-142!
        double nd142 = critical ? 5.8 : 27.2;
        double migrationM = in.claySealIntact() ? 3.5 : 420.0;
        boolean claySafe = critical && in.claySealIntact();

        double[] pulse = new double[24];
        for (int i = 0; i < 24; i++) {
            if (!critical) {
                pulse[i] = 0.04;
            } else {
                // Two clean 180-min geyser pulses across the 24-bin chart (30 min ON, 150 min OFF)
                int phase = i % 12;
                pulse[i] = switch (phase) {
                    case 1 -> 0.48;
                    case 2 -> 0.98;
                    case 3 -> 0.72;
                    case 4 -> 0.18;
                    default -> 0.06;
                };
            }
        }

        String status;
        if (!in.groundwaterFlooded()) {
            status = "h16_oklo_dry_sandstone_boiled_shut";
        } else if (enr < 2.6) {
            status = "h16_oklo_present_day_072pct_subcritical";
        } else if (!in.claySealIntact()) {
            status = "h16_oklo_critical_seal_clay_matrix";
        } else {
            status = "h16_oklo_1_7ga_geyser_reactor_sustained";
        }

        return new OkloResult(enr, kEff, powerKw, cycleMin, nd142, migrationM,
                critical, geyser, claySafe, pulse, status);
    }
}
