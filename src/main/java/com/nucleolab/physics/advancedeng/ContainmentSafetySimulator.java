package com.nucleolab.physics.advancedeng;

/**
 * Pure-Java Defense-in-Depth Containment Safety & 3x3 Core Loading Optimizer Kernel (WP-69):
 *  1. Double Containment Safety: Models post-LOCA containment pressure, Zr-H2O hydrogen buildup,
 *     Passive Residual Heat Removal (PRHR), Passive Autocatalytic Recombiner (PAR, zero AC power!),
 *     Core Catcher, and Potassium Iodide (KI) stable-iodine thyroid blocking (>95% reduction if timely!).
 *  2. 3x3 Core Loading Optimizer: Evaluates radial power peaking factor F_q comparing naive hot-center
 *     loading (F_q > 1.65) vs low-leakage checkerboard + Gd2O3 burnable poison (F_q < 1.32!).
 */
public final class ContainmentSafetySimulator {
    private ContainmentSafetySimulator() {}

    public record ContainmentInput(
            boolean prhrPassiveCoolingOn,
            boolean parHydrogenRecombinerOn,
            boolean coreCatcherArmed,
            boolean kiThyroidTabletTakenTimely,
            boolean stationBlackoutTest
    ) {}

    public record ContainmentResult(
            double containmentPressureMPa,
            double hydrogenVolumePct,
            double thyroidI131BlockingPct,
            boolean passiveSafeContained,
            String statusCode
    ) {}

    public enum CoreLoadingPattern {
        ALL_HIGH_CENTER("All-High Center (Hot Spot!)"),
        OUT_IN_CHECKERBOARD("Out-In Checkerboard"),
        LOW_LEAKAGE_GD_POISON("Low-Leakage + Gd₂O₃ Burnable Poison");

        public final String label;
        CoreLoadingPattern(String label) { this.label = label; }
    }

    public record CoreLoadingResult(
            double radialPeakingFq,
            double cycleLengthMonths,
            boolean flattenedSafe,
            String statusCode
    ) {}

    public static ContainmentResult evaluateContainment(ContainmentInput in) {
        // Station Blackout (no AC power) tests genuine passive safety!
        double pressureMPa = in.prhrPassiveCoolingOn() ? 0.24 : 0.68; // Design limit 0.50 MPa
        double h2Pct = in.parHydrogenRecombinerOn() ? 1.8 : 11.4; // <4% non-flammable vs >10% deflagration risk!
        double kiBlock = in.kiThyroidTabletTakenTimely() ? 96.5 : 8.0;
        boolean safe = in.prhrPassiveCoolingOn() && in.parHydrogenRecombinerOn()
                && in.coreCatcherArmed() && in.kiThyroidTabletTakenTimely()
                && pressureMPa < 0.45 && h2Pct < 4.0;
        String status = !in.parHydrogenRecombinerOn() ? "safe9_h2_deflagration_risk_enable_par"
                : !in.prhrPassiveCoolingOn() ? "safe9_overpressure_enable_passive_prhr"
                : !in.coreCatcherArmed() ? "safe9_arm_molten_core_catcher"
                : !in.kiThyroidTabletTakenTimely() ? "safe9_issue_ki_thyroid_blocking"
                : "safe9_defense_in_depth_passive_safe";
        return new ContainmentResult(pressureMPa, h2Pct, kiBlock, safe, status);
    }

    public static CoreLoadingResult evaluateCoreLoading(CoreLoadingPattern pattern, boolean gd157PoisonLoaded) {
        return switch (pattern) {
            case ALL_HIGH_CENTER -> new CoreLoadingResult(1.74, 14.0, false, "safe9_fq_hot_spot_too_high");
            case OUT_IN_CHECKERBOARD -> new CoreLoadingResult(1.38, 16.5, false, "safe9_add_gd157_burnable_poison");
            case LOW_LEAKAGE_GD_POISON -> gd157PoisonLoaded
                    ? new CoreLoadingResult(1.24, 18.5, true, "safe9_core_loading_fq_flattened")
                    : new CoreLoadingResult(1.46, 17.0, false, "safe9_insert_gd157_sample_for_poison");
        };
    }
}
