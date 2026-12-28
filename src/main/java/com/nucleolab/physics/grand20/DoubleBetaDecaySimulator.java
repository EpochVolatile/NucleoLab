package com.nucleolab.physics.grand20;

/**
 * Pure-Java Neutrinoless Double-Beta Decay (0vbb) Ultra-Low-Background Ge-76 Cryostat Simulator (20.0.0):
 *  - Modeled on LEGEND-1000 (LNGS), CDEX-1T (CJPL 2400 m Jinping), and GERDA/Majorana Demonstrator:
 *    * Enriched 88% Ge-76 detectors search for the forbidden 0vbb monoenergetic peak at Q_bb = 2,039 keV,
 *      which would prove neutrinos are Majorana fermions (their own antiparticles) & violate Lepton Number!
 *    * Standard Model 2vbb decay produces a broad continuous sum-energy spectrum below 2,039 keV (t1/2 ~ 1.9e21 yr).
 *    * Achieving world-leading sensitivity (t1/2_0v > 10^28 yr, background < 1e-4 cts/(keV*kg*yr)) requires ALL FOUR:
 *        1. Enriched 88% Ge-76 crystal (vs 7.8% natural Ge — 11x signal boost!)
 *        2. Deep 2400 m underground overburden (suppresses cosmic muon spallation Ge-77m background >10^6x!)
 *        3. Liquid Argon (LAr) active scintillation veto shroud (tags external gamma Compton scatters!)
 *        4. Pulse-Shape Discrimination (PSD A/E cut) separating single-site bb deposits from multi-site gamma events!
 */
public final class DoubleBetaDecaySimulator {
    private DoubleBetaDecaySimulator() {}

    public record DoubleBetaInput(
            boolean enrichedGe76,
            boolean deepUnderground2400m,
            boolean larActiveVetoOn,
            boolean psdSingleSiteCutOn,
            boolean monumentalScale
    ) {}

    public record DoubleBetaResult(
            double backgroundIndexCtsKeVKgYr,
            double halfLifeLimitLog10Yr,
            double effectiveMajoranaMassMeV,
            double roiSignalToBg,
            boolean sensitivityWorldClass,
            String statusCode,
            double[] spectrum20
    ) {}

    public static DoubleBetaResult evaluate(DoubleBetaInput in) {
        double bg = 2.5e-4; // baseline cryostat material activity
        if (!in.deepUnderground2400m()) bg += 12.0; // Surface cosmic muons completely swamp ROI!
        if (!in.larActiveVetoOn()) bg += 0.045;     // External 208Tl/214Bi gammas leak into 2039 keV ROI
        if (!in.psdSingleSiteCutOn()) bg += 0.018;  // Multi-site Compton scatters mimic 0vbb!
        if (in.monumentalScale()) bg *= 0.35;       // Tonne-scale self-shielding + LAr immersion -> ~8.8e-5!

        double enrichmentFactor = in.enrichedGe76() ? 1.0 : 0.088; // 88% vs 7.8% natural Ge-76
        double exposureKgYr = in.monumentalScale() ? 10_000.0 : 1_000.0;
        // Sensitivity scales ~ enrichment * sqrt(exposure / bg) in background-limited regime, capped at ~10^28.3 yr
        double halfLifeYr = Math.min(2.2e28, 3.8e25 * enrichmentFactor * Math.sqrt(exposureKgYr / Math.max(1e-5, bg)));
        double log10T = Math.log10(Math.max(1e18, halfLifeYr));
        // Effective Majorana mass m_bb ~ 15 meV * sqrt(10^28 / T_1/2)
        double mBbMeV = 15.0 * Math.sqrt(1e28 / Math.max(1e18, halfLifeYr));
        double roiSbr = (in.enrichedGe76() ? 12.0 : 1.0) / Math.max(1e-4, bg * 1000.0);

        // 20-bin sum-energy spectrum from 400 keV to 2400 keV (bin 16 = 2039 keV Q_bb ROI!)
        double[] spec = new double[20];
        double bgFloor = Math.clamp(Math.log10(1.0 + bg * 5000.0) / 5.0, 0.03, 0.85);
        for (int i = 0; i < 20; i++) {
            double eFrac = i / 16.0; // 0..1 up to Q_bb
            double twoNu = (i < 16)
                    ? (in.enrichedGe76() ? 0.78 : 0.16) * Math.pow(eFrac, 1.3) * Math.pow(1.0 - eFrac, 2.2) * 5.2
                    : 0.0;
            double peak0v = (i == 16 && in.enrichedGe76() && bg < 5e-4) ? 0.96 : 0.0;
            spec[i] = Math.clamp(bgFloor + twoNu + peak0v, 0.03, 1.0);
        }

        boolean ok = in.enrichedGe76() && in.deepUnderground2400m() && in.larActiveVetoOn()
                && in.psdSingleSiteCutOn() && log10T >= 27.5;
        String status;
        if (!in.deepUnderground2400m()) status = "cosmic_muon_flood";
        else if (!in.enrichedGe76()) status = "natural_ge_low_signal";
        else if (!in.larActiveVetoOn()) status = "external_gamma_leak";
        else if (!in.psdSingleSiteCutOn()) status = "multisite_compton_bg";
        else status = "legend_1e28_locked";

        return new DoubleBetaResult(bg, log10T, mBbMeV, roiSbr, ok, status, spec);
    }
}
