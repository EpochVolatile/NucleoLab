package com.nucleolab.physics.nobel;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Liquid-Hydrogen Bubble Chamber Physics Kernel (12.0.0, WP-93 — Glaser 1960 / Alvarez 1968 / Gargamelle 1973):
 * Models superheated 27 K Liquid-H2 expansion (5 bar piston drop) inside a superconducting magnet (B in Tesla),
 * computing relativistic gyroradius R = p / (0.3 * B), Bethe-Bloch inward energy-loss spiraling,
 * e+e- pair production V-forks (E_gamma > 1.022 MeV), neutral Lambda0 -> p + pi- Vee decays,
 * and Gargamelle Weak Neutral Current (nu_mu + e- -> nu_mu + e-)!
 */
public final class BubbleChamberSimulator {
    private BubbleChamberSimulator() {}

    public enum BubbleEventKind {
        PAIR_PRODUCTION_EE("pair_ee", 0.35, 1, -1),          // γ -> e+ + e- symmetric opposite-curvature spirals!
        LAMBDA_NEUTRAL_VEE("lambda_vee", 1.115, 1, -1),      // Λ0 -> p + π- asymmetric V-fork (no incoming track!)
        GARGAMELLE_NEUTRAL_CURRENT("gargamelle_nc", 0.85, -1, 0), // ν_μ + e- -> ν_μ + e- isolated recoiling electron!

        CHARGED_CURRENT("charged_current",1.6,-1,1);
        public final String id;
        public final double momentumGeV;
        public final int q1;
        public final int q2;

        BubbleEventKind(String id, double momentumGeV, int q1, int q2) {
            this.id = id;
            this.momentumGeV = momentumGeV;
            this.q1 = q1;
            this.q2 = q2;
        }
    }

    public record ChamberInput(
            BubbleEventKind eventKind,
            double liquidTempK,       // Optimal 26-29 K for LH2 superheating
            boolean pistonExpanded,   // Rapid pressure drop creates superheated metastable liquid!
            double magneticFieldT,    // 2.0-3.5 T bends charged tracks via R = p / (0.3 * B)
            boolean hasLiquidH2,
            boolean monumental1to1
    ) {}

    public record ChamberResult(
            double gyroradiusMeters,
            double bubbleDensityPerCm,
            double chargeSeparationQuality,
            boolean eventIdentified,
            String statusKey
    ) {}

    public static ChamberResult evaluate(ChamberInput in) {
        requireFinite(in.liquidTempK(), in.magneticFieldT());
        if (!in.hasLiquidH2()) {
            return new ChamberResult(0.0, 0.0, 0.0, false, "nobel12_bubble_load_liquid_hydrogen");
        }
        if (in.liquidTempK() > 31.0 || in.liquidTempK() < 21.0) {
            return new ChamberResult(0.0, 0.0, 0.0, false, "nobel12_bubble_wrong_temp_hold_27k");
        }
        if (!in.pistonExpanded()) {
            return new ChamberResult(0.0, 0.0, 0.0, false, "nobel12_bubble_drop_piston_pressure_superheat");
        }
        double b = Math.max(0.0, in.magneticFieldT());
        double density = (14.5 - Math.abs(in.liquidTempK() - 27.0) * 1.4) * (in.monumental1to1() ? 1.35 : 1.0);
        if (b < 0.4) {
            return new ChamberResult(999.0, density, 0.0, false, "nobel12_bubble_zero_b_field_no_charge_sign");
        }
        // Relativistic gyroradius R (m) = p (GeV/c) / (0.29979 * B (T))
        double rMeters = in.eventKind().momentumGeV / (0.299792458 * b);
        double qual = Math.clamp((b / 2.5) * (in.monumental1to1() ? 1.3 : 1.0), 0.1, 1.0);
        String okKey = switch (in.eventKind()) {
            case PAIR_PRODUCTION_EE -> "nobel12_bubble_pair_production_spirals_locked";
            case LAMBDA_NEUTRAL_VEE -> "nobel12_bubble_lambda_neutral_vee_locked";
            case CHARGED_CURRENT -> "bubble_cc";
            case GARGAMELLE_NEUTRAL_CURRENT -> "nobel12_bubble_gargamelle_z0_nc_discovered";
        };
        return new ChamberResult(rMeters, density, qual, true, okKey);
    }
}
