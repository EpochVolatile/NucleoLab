package com.nucleolab.physics.advancedeng;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Complete Closed Nuclear Fuel Cycle Kernel (WP-68):
 *  1. UF6 Gas Centrifuge Cascade: Exact SWU separative work units & feed/product/tails mass conservation
 *     (F*xf = P*xp + W*xw) + Girdler Sulfide D2O heavy-water enrichment comparison.
 *  2. PUREX Solvent Extraction (30% TBP in kerosene): Recovers >99.5% U & Pu into recycled MOX fuel while
 *     routing fission products to borosilicate vitrified HLW (cutting HLW radiotoxicity lifetime >90%).
 *  3. Deep Geological Repository (100,000-year multi-barrier granite + bentonite + Cu canister safety check).
 */
public final class FuelCascadePurexSimulator {
    public static final double NATURAL_U235_ASSAY = 0.00711;

    private FuelCascadePurexSimulator() {}

    public enum FuelCycleMode { UF6_CENTRIFUGE_CASCADE, PUREX_MOX_REPROCESSING, GEOLOGICAL_REPOSITORY }

    public record CascadeInput(
            double productMassKg,
            double productAssayFrac, // e.g. 0.045 for 4.5% PWR LEU
            double tailsAssayFrac,   // e.g. 0.0025 for 0.25% depleted tails
            boolean uf6FeedLoaded
    ) {}

    public record CascadeResult(
            double feedMassKg,
            double tailsMassKg,
            double swuRequired,
            int cascadeStages,
            boolean cascadeBalanced,
            String statusCode
    ) {}

    public record PurexInput(
            boolean spentFuelLoaded,
            boolean tbpSolventLoaded,
            double nitricAcidMolarity, // Optimal 3.0 - 4.0 M HNO3
            boolean pulseColumnActive
    ) {}

    public record PurexResult(
            double uraniumRecoveryPct,
            double plutoniumRecoveryPct,
            double hlWasteVolumeReductionPct,
            boolean moxFuelRecovered,
            String statusCode
    ) {}

    public record RepositoryInput(
            double burialDepthMeters, // Need >= 450 m stable granite
            boolean copperCanisterSealed,
            boolean bentoniteClayBuffer,
            boolean vitrifiedBorosilicateGlass
    ) {}

    public record RepositoryResult(
            double peakDose100kyrMSvPerYear,
            boolean longTermSafe,
            String statusCode
    ) {}

    public static double valueFunction(double x) {
        requireFinite(x);
        double c = Math.max(1e-6, Math.min(0.999999, x));
        return (2.0 * c - 1.0) * Math.log(c / (1.0 - c));
    }

    public static CascadeResult evaluateCascade(CascadeInput in) {
        requireFinite(in.productMassKg(), in.productAssayFrac(), in.tailsAssayFrac());
        if (!in.uf6FeedLoaded()) {
            return new CascadeResult(0, 0, 0, 0, false, "fuel9_load_uf6_feed_cylinder");
        }
        double P = Math.max(0.1, Math.min(1000.0, in.productMassKg()));
        double xf = NATURAL_U235_ASSAY;
        double xp = Math.max(0.015, Math.min(0.1975, in.productAssayFrac()));
        double xw = Math.max(0.001, Math.min(0.006, in.tailsAssayFrac()));
        if (xw >= xf || xp <= xf) {
            return new CascadeResult(0, 0, 0, 0, false, "fuel9_invalid_cascade_assays");
        }
        // Exact mass & isotope conservation: F*xf = P*xp + W*xw, F = P + W
        double F = P * (xp - xw) / (xf - xw);
        double W = F - P;
        double swu = P * valueFunction(xp) + W * valueFunction(xw) - F * valueFunction(xf);
        int stages = (int) Math.ceil(Math.log((xp / (1.0 - xp)) / (xf / (1.0 - xf))) / Math.log(1.35)) + 4;
        boolean ok = swu > 0.0 && xp >= 0.03 && xp <= 0.1975;
        return new CascadeResult(F, W, swu, stages, ok, "fuel9_uf6_cascade_swu_balanced");
    }

    public static PurexResult evaluatePurex(PurexInput in) {
        if (!in.spentFuelLoaded()) {
            return new PurexResult(0, 0, 0, false, "fuel9_load_spent_fuel_for_purex");
        }
        if (!in.tbpSolventLoaded()) {
            return new PurexResult(0, 0, 0, false, "fuel9_load_tbp_extractant");
        }
        if (!in.pulseColumnActive()) {
            return new PurexResult(15.0, 12.0, 0, false, "fuel9_start_pulse_extraction_column");
        }
        if (in.nitricAcidMolarity() < 2.5 || in.nitricAcidMolarity() > 5.0) {
            return new PurexResult(42.0, 38.0, 10.0, false, "fuel9_tune_hno3_acidity_3_5m");
        }
        return new PurexResult(99.6, 99.5, 95.5, true, "fuel9_purex_mox_closed_cycle_complete");
    }

    public static RepositoryResult evaluateRepository(RepositoryInput in) {
        double dose = 18.0; // Uncontained shallow surface release mSv/yr
        if (in.vitrifiedBorosilicateGlass()) dose *= 0.08;
        if (in.copperCanisterSealed()) dose *= 0.05;
        if (in.bentoniteClayBuffer()) dose *= 0.06;
        if (in.burialDepthMeters() >= 450.0) dose *= 0.04;
        boolean safe = in.burialDepthMeters() >= 450.0 && in.copperCanisterSealed()
                && in.bentoniteClayBuffer() && in.vitrifiedBorosilicateGlass() && dose < 0.01;
        String status = !in.vitrifiedBorosilicateGlass() ? "fuel9_vitrify_hlw_first"
                : !in.copperCanisterSealed() || !in.bentoniteClayBuffer() ? "fuel9_seal_cu_canister_and_bentonite"
                : in.burialDepthMeters() < 450.0 ? "fuel9_dig_500m_deep_granite"
                : "fuel9_100kyr_geological_repository_safe";
        return new RepositoryResult(dose, safe, status);
    }
}
