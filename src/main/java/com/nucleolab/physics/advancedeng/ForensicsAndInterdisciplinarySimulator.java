package com.nucleolab.physics.advancedeng;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Nuclear Forensics, Radiometric Dating, Nuclear Astrophysics, Aerospace SEE & Dual-Beam NDT Kernel (WP-71/72):
 *  1. IAEA Nuclear Forensics: Enrichment + Th-230/U-234 Radiochronometry Purification Age + Pu-240 Multiplicity Assay!
 *  2. Radiometric Dating: C-14 AMS Archaeology, K-40/Ar-40 Volcanic Basalt, U-238/Pb-206 Ancient Zircon.
 *  3. Nuclear Astrophysics: Stellar nucleosynthesis pathways (pp-chain, 3-alpha, Ni-56 supernova, s-process, r-process).
 *  4. Aerospace Single-Event Effects (SEE): Heavy-ion LET causing SEU/SEL vs TMR Rad-Hardened voting survival.
 *  5. Dual-Beam Industrial NDT: X/Gamma Radiography (sees steel voids) vs Neutron Radiography (sees water/plastic inside steel!).
 */
public final class ForensicsAndInterdisciplinarySimulator {
    private ForensicsAndInterdisciplinarySimulator() {}

    // --- 1. IAEA Nuclear Forensics & Safeguards ---
    public enum ForensicCase {
        COMMERCIAL_PWR_LEU("Commercial 4.2% PWR LEU", 4.2, 6.5, 0.0, false),
        RESEARCH_HALEU("Research Reactor 19.7% HALEU", 19.7, 14.2, 0.0, false),
        REACTOR_GRADE_PU("Reactor-Grade Pu (24% Pu-240)", 0.0, 9.0, 24.0, true);

        public final String label;
        public final double u235Pct;
        public final double purificationAgeYears;
        public final double pu240Pct;
        public final boolean isPlutonium;

        ForensicCase(String label, double u235Pct, double purificationAgeYears, double pu240Pct, boolean isPlutonium) {
            this.label = label;
            this.u235Pct = u235Pct;
            this.purificationAgeYears = purificationAgeYears;
            this.pu240Pct = pu240Pct;
            this.isPlutonium = isPlutonium;
        }
    }

    public record ForensicResult(
            double measuredU235Pct,
            double measuredPu240Pct,
            double radiochronometryAgeYears,
            double neutronMultiplicityCps,
            boolean caseSolved,
            String statusCode
    ) {}

    public static ForensicResult evaluateForensics(ForensicCase mystery, ForensicCase playerGuess,
                                                   boolean hpgeEnrichmentDone, boolean th230AgeDone, boolean neutronMultDone) {
        if (!hpgeEnrichmentDone) {
            return new ForensicResult(0, 0, 0, 0, false, "for9_run_hpge_enrichment_first");
        }
        double multCps = mystery.isPlutonium ? (mystery.pu240Pct * 42.0) : 0.4;
        if (mystery.isPlutonium && !neutronMultDone) {
            return new ForensicResult(mystery.u235Pct, mystery.pu240Pct, th230AgeDone ? mystery.purificationAgeYears : 0,
                    0, false, "for9_run_pu240_neutron_multiplicity");
        }
        if (!th230AgeDone) {
            return new ForensicResult(mystery.u235Pct, mystery.pu240Pct, 0, multCps, false, "for9_measure_th230_u234_age");
        }
        boolean solved = mystery == playerGuess;
        return new ForensicResult(mystery.u235Pct, mystery.pu240Pct, mystery.purificationAgeYears, multCps, solved,
                solved ? "for9_iaea_safeguards_case_solved" : "for9_forensic_origin_mismatch");
    }

    // --- 2. Radiometric Dating ---
    public enum DatingClock {
        C14_ARCHAEOLOGY("¹⁴C AMS Wood (t½ = 5,700 a)", 5700.0, 0.630),      // ~3,800 a
        K40_AR40_VOLCANIC("⁴⁰K–⁴⁰Ar Basalt (t½ = 1.248 Ga)", 1.248e9, 0.9226), // ~145 Ma
        U238_PB206_ZIRCON("²³⁸U–²⁰⁶Pb Zircon (t½ = 4.468 Ga)", 4.468e9, 0.5005); // ~4.46 Ga

        public final String label;
        public final double halfLifeYears;
        public final double parentRemainingFrac;

        DatingClock(String label, double halfLifeYears, double parentRemainingFrac) {
            this.label = label;
            this.halfLifeYears = halfLifeYears;
            this.parentRemainingFrac = parentRemainingFrac;
        }
    }

    public record DatingResult(double calculatedAgeYears, boolean validClock, String statusCode) {}

    public static DatingResult evaluateDating(DatingClock clock, boolean specimenLoaded) {
        if (!specimenLoaded) return new DatingResult(0, false, "astro9_load_ancient_specimen");
        double lambda = Math.log(2.0) / clock.halfLifeYears;
        double age = -Math.log(clock.parentRemainingFrac) / lambda;
        return new DatingResult(age, true, "astro9_radiometric_age_locked");
    }

    // --- 3. Nuclear Astrophysics ---
    public enum StellarProcess {
        PP_CHAIN_SOLAR("Solar pp-Chain (H → ⁴He)", "he4"),
        TRIPLE_ALPHA("Red Giant 3α (³He → ¹²C, ¹⁶O)", "c12"),
        SUPERNOVA_NI56("Type Ia Supernova (⁵⁶Ni → ⁵⁶Co → ⁵⁶Fe)", "ni56"),
        R_PROCESS_KILONOVA("Neutron-Star Merger r-Process (Au, U, Th)", "u238");

        public final String label;
        public final String signatureNuclide;

        StellarProcess(String label, String signatureNuclide) {
            this.label = label;
            this.signatureNuclide = signatureNuclide;
        }
    }

    public record AstroResult(double coreTempMK, String signatureNuclide, boolean pathwayVerified, String statusCode) {}

    public static AstroResult evaluateAstrophysics(StellarProcess process) {
        double tMk = switch (process) {
            case PP_CHAIN_SOLAR -> 15.0;
            case TRIPLE_ALPHA -> 150.0;
            case SUPERNOVA_NI56 -> 5000.0;
            case R_PROCESS_KILONOVA -> 10000.0;
        };
        return new AstroResult(tMk, process.signatureNuclide, true, "astro9_stellar_origin_verified");
    }

    // --- 4. Aerospace Single-Event Effects (SEE) ---
    public record SeeInput(double heavyIonLetMeVCm2Mg, boolean tmrRadHardChipInstalled) {}

    public record SeeResult(double seuUpsetProbPct, boolean latchupSelFault, boolean missionSurvived, String statusCode) {}

    public static SeeResult evaluateAerospaceSee(SeeInput in) {
        requireFinite(in.heavyIonLetMeVCm2Mg());
        double let = Math.max(1.0, Math.min(100.0, in.heavyIonLetMeVCm2Mg()));
        if (!in.tmrRadHardChipInstalled()) {
            double seu = Math.min(99.0, let * 1.45);
            boolean sel = let >= 35.0;
            return new SeeResult(seu, sel, false,
                    sel ? "ndt9_commercial_chip_sel_latchup_burnout" : "ndt9_commercial_chip_seu_bitflip");
        }
        // TMR Triple Modular Redundancy votes out single bit-flips and blocks SEL latchup!
        double tmrResidual = Math.min(0.8, 0.004 * let);
        return new SeeResult(tmrResidual, false, true, "ndt9_tmr_radhard_mission_survived");
    }

    // --- 5. Industrial Dual-Beam NDT (X/Gamma vs Neutron Radiography) ---
    public enum NdtBeamType { X_GAMMA_RAY, THERMAL_NEUTRON }
    public enum NdtTargetDefect { STEEL_WELD_CRACK, WATER_CHANNEL_INSIDE_STEEL }

    public record NdtResult(double contrastPct, boolean defectResolved, String statusCode) {}

    public static NdtResult evaluateNdt(NdtBeamType beam, NdtTargetDefect defect) {
        if (defect == NdtTargetDefect.STEEL_WELD_CRACK) {
            boolean ok = beam == NdtBeamType.X_GAMMA_RAY;
            return new NdtResult(ok ? 86.0 : 24.0, ok,
                    ok ? "ndt9_xray_steel_weld_crack_resolved" : "ndt9_neutron_low_steel_contrast_use_xray");
        } else {
            boolean ok = beam == NdtBeamType.THERMAL_NEUTRON;
            return new NdtResult(ok ? 92.0 : 4.5, ok,
                    ok ? "ndt9_neutron_sees_water_inside_steel" : "ndt9_xray_blind_to_water_inside_steel");
        }
    }
}
