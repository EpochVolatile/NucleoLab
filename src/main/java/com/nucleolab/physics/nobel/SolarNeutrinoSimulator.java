package com.nucleolab.physics.nobel;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Super-Kamiokande & SNO Heavy-Water Neutrino Cherenkov Observatory Kernel (12.0.0, WP-93 — 2002 & 2015 Nobel):
 *  - Mode 0 (Super-K 50-kt H2O): Cherenkov cone angle cos(θ_C) = 1/(n*β) -> 41.4° in n=1.333 water,
 *    fuzzy electromagnetic e-like vs crisp penetrating μ-like Cherenkov ring reconstruction,
 *    and atmospheric ν_μ upward-going disappearance across Earth's 12,742 km diameter!
 *  - Mode 1 (SNO 1-kt D2O Heavy Water): Solves the 30-year Solar Neutrino Problem by comparing
 *    Charged-Current (CC: ν_e + d -> p + p + e-, sees ONLY ~34%!) vs flavor-blind Neutral-Current
 *    (NC: ν_x + d -> p + n + ν_x, recovers 100% of the Standard Solar Model flux -> proving ν_e oscillation!).
 */
public final class SolarNeutrinoSimulator {
    private SolarNeutrinoSimulator() {}

    public enum ObservatoryMode {
        SUPER_KAMIOKANDE_H2O("super_k_h2o"),
        SNO_HEAVY_WATER_D2O("sno_d2o");

        public final String id;
        ObservatoryMode(String id) { this.id = id; }
    }

    public enum RingChannel {
        MUON_SHARP_RING("muon_ring"),        // Crisp ring edge -> penetrating muon neutrino
        ELECTRON_FUZZY_RING("electron_ring"),// Fuzzy EM shower ring -> electron neutrino
        SNO_CC_VE_ONLY("sno_cc"),            // Charged Current sees only ~1/3 solar flux!
        SNO_NC_ALL_FLAVORS("sno_nc");        // Neutral Current sees 100% solar flux (ν_e + ν_μ + ν_τ)!

        public final String id;
        RingChannel(String id) { this.id = id; }
    }

    public record NeutrinoObsInput(
            ObservatoryMode mode,
            RingChannel channel,
            boolean ultraPureWaterFilled,
            boolean hasHeavyWaterD2O,
            boolean deepUndergroundShielded,
            double zenithAngleDeg, // 0° downward (15 km atm) vs 180° upward through Earth (12,742 km!)
            boolean monumental1to1Tank
    ) {}

    public record NeutrinoObsResult(
            double cherenkovAngleDeg,
            double survivalProbability,
            double measuredSolarFluxFraction, // ~0.34 for SNO CC vs ~1.00 for SNO NC!
            double[] pmtRing12x12,            // 144 PMT intensity pixels [0..1] for live GUI Cherenkov ring display!
            boolean nobelDiscoveryLocked,
            String statusKey
    ) {}

    public static NeutrinoObsResult evaluate(NeutrinoObsInput in) {
        requireFinite(in.zenithAngleDeg());
        double[] ring = new double[144];
        if (!in.deepUndergroundShielded()) {
            fillUniform(ring, 0.85);
            return new NeutrinoObsResult(41.4, 1.0, 0.0, ring, false, "nobel12_neutrino_surface_muon_flood_go_deep");
        }
        if (!in.ultraPureWaterFilled()) {
            fillUniform(ring, 0.05);
            return new NeutrinoObsResult(0.0, 1.0, 0.0, ring, false, "nobel12_neutrino_fill_ultrapure_water");
        }
        double nIndex = in.mode() == ObservatoryMode.SNO_HEAVY_WATER_D2O ? 1.328 : 1.333;
        double thetaDeg = Math.toDegrees(Math.acos(1.0 / nIndex)); // ~41.4 deg for β ≈ 1

        if (in.mode() == ObservatoryMode.SUPER_KAMIOKANDE_H2O) {
            boolean isMuon = in.channel() == RingChannel.MUON_SHARP_RING;
            double zenithRad = Math.toRadians(Math.clamp(in.zenithAngleDeg(), 0.0, 180.0));
            // Upward-going (180 deg) travels 12,742 km through Earth -> maximal ν_μ -> ν_τ oscillation (~50% deficit!)
            double pathFactor = 0.5 * (1.0 - Math.cos(zenithRad)); // 0 downward, 1 upward through Earth
            double pSurv = isMuon ? (1.0 - 0.49 * pathFactor) : (0.98 - 0.03 * pathFactor);
            drawCherenkovRing(ring, isMuon, pSurv, in.monumental1to1Tank());
            if (isMuon && in.zenithAngleDeg() < 120.0) {
                return new NeutrinoObsResult(thetaDeg, pSurv, 1.0, ring, false, "nobel12_superk_point_upward_180deg_through_earth");
            }
            return new NeutrinoObsResult(thetaDeg, pSurv, 1.0, ring, true,
                    isMuon ? "nobel12_superk_atmospheric_numu_oscillation_locked" : "nobel12_superk_fuzzy_electron_ring_classified");
        } else {
            if (!in.hasHeavyWaterD2O()) {
                fillUniform(ring, 0.08);
                return new NeutrinoObsResult(thetaDeg, 1.0, 0.0, ring, false, "nobel12_sno_load_heavy_water_d2o");
            }
            boolean isNc = in.channel() == RingChannel.SNO_NC_ALL_FLAVORS;
            double solarFrac = isNc ? 1.01 : 0.34;
            drawCherenkovRing(ring, false, solarFrac, in.monumental1to1Tank());
            return new NeutrinoObsResult(thetaDeg, 0.34, solarFrac, ring, true,
                    isNc ? "nobel12_sno_neutral_current_100pct_solar_solved" : "nobel12_sno_charged_current_34pct_ve_deficit");
        }
    }

    private static void fillUniform(double[] grid, double val) {
        for (int i = 0; i < grid.length; i++) grid[i] = val;
    }

    private static void drawCherenkovRing(double[] grid, boolean sharpMuon, double intensity, boolean mono) {
        double radius = 4.1;
        double sigma = sharpMuon ? 0.42 : 1.18; // Sharp crisp muon edge vs fuzzy showering electron ring!
        double gain = (0.65 + 0.35 * intensity) * (mono ? 1.15 : 1.0);
        for (int y = 0; y < 12; y++) {
            for (int x = 0; x < 12; x++) {
                double r = Math.hypot(x - 5.5, y - 5.5);
                double dr = r - radius;
                double val = Math.exp(-(dr * dr) / (2.0 * sigma * sigma)) * gain;
                if (!sharpMuon && r < radius) val = Math.max(val, 0.25 * gain * Math.exp(-Math.abs(dr) / 2.2));
                grid[y * 12 + x] = Math.clamp(val, 0.0, 1.0);
            }
        }
    }
}
