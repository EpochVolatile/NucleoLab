package com.nucleolab.physics.centennial;

/**
 * Pure-Java 1:1 Cosmic-Ray Muography Tomography Kernel (15.0.0, WP-114 — Alvarez 1970 / ScanPyramids / Sakurajima Volcano / Fukushima Core):
 * Atmospheric cosmic-ray muons (~10,000 m^-2 min^-1, ~4 GeV mean) penetrate hundreds of meters of solid rock with
 * exponential density-length attenuation I = I0 * exp(-μ * ∫ρ ds). A 3-plane coincidence scintillator hodoscope
 * reconstructs a 10x10 2D transmission tomogram revealing hidden pyramid chambers, volcano magma vents, or melted core debris
 * without breaking a single stone!
 */
public final class MuographyTomographySimulator {
    private MuographyTomographySimulator() {}

    public enum ScanTarget {
        KHUFU_PYRAMID_VOID("khufu_pyramid", 2.35, 95.0, 28.0),    // Limestone 2.35 g/cm^3, 95 m thick, 28 m Big Void!
        VOLCANO_MAGMA_VENT("volcano_magma", 2.75, 220.0, 55.0),   // Basalt 2.75 g/cm^3, hollow magma conduit!
        REACTOR_CORIUM_INSPECT("fukushima_corium", 7.80, 12.0, 4.5); // Heavy steel/concrete vessel + dense UO2 corium!

        public final String id;
        public final double rockDensityGcm3;
        public final double nominalThicknessM;
        public final double anomalySpanM;

        ScanTarget(String id, double rockDensityGcm3, double nominalThicknessM, double anomalySpanM) {
            this.id = id;
            this.rockDensityGcm3 = rockDensityGcm3;
            this.nominalThicknessM = nominalThicknessM;
            this.anomalySpanM = anomalySpanM;
        }
    }

    public record MuographyInput(
            ScanTarget target,
            boolean tripleCoincidenceOn, // 3-plane hodoscope removes accidental dark-count noise!
            int exposureDays,            // 1 .. 60 days integration for >5-sigma discovery!
            boolean monumental1to1       // 1:1 9x9x9 Large-Area Hodoscope multiplies acceptance x3.5!
    ) {}

    public record MuographyResult(
            double opacityMetersWaterEq, // ∫ρ ds in meters-water-equivalent (m.w.e.)
            double voidFluxExcessPct,    // Positive % muon excess through hidden cavity (or deficit through dense corium!)
            double discoverySigma,       // Statistical significance (requires >= 5.0 sigma!)
            double[] tomogram10x10,      // 100 pixels normalized [0..1] showing the hidden chamber/magma/corium!
            boolean anomalyImaged,
            String statusKey
    ) {}

    public static MuographyResult evaluate(MuographyInput in) {
        double[] map = new double[100];
        double mwe = in.target().rockDensityGcm3 * in.target().nominalThicknessM;
        if (!in.tripleCoincidenceOn()) {
            for (int i = 0; i < 100; i++) map[i] = 0.15 + ((i * 37) % 10) * 0.04;
            return new MuographyResult(mwe, 0.0, 0.4, map, false, "c15_muon_enable_3plane_coincidence");
        }
        int days = Math.clamp(in.exposureDays(), 1, 90);
        double geomFactor = in.monumental1to1() ? 2.4 : 1.0;
        // Signal significance grows as sqrt(exposureDays) * geomFactor
        double sigma = 1.45 * Math.sqrt(days) * geomFactor;
        double excessPct = in.target() == ScanTarget.REACTOR_CORIUM_INSPECT ? -38.5 : (in.target() == ScanTarget.KHUFU_PYRAMID_VOID ? +34.2 : +42.8);
        for (int y = 0; y < 10; y++) {
            for (int x = 0; x < 10; x++) {
                double base = 0.22;
                if (in.target() == ScanTarget.KHUFU_PYRAMID_VOID) {
                    // Iconic 2017 ScanPyramids horizontal Big Void above the Grand Gallery!
                    if (y >= 3 && y <= 4 && x >= 3 && x <= 7) base = Math.min(1.0, 0.35 + sigma * 0.08);
                } else if (in.target() == ScanTarget.VOLCANO_MAGMA_VENT) {
                    // Vertical volcanic conduit rising up the center!
                    if (x >= 4 && x <= 5 && y >= 2 && y <= 8) base = Math.min(1.0, 0.35 + sigma * 0.08);
                } else {
                    // High-Z UO2 corium mass pooled at bottom of reactor vessel (strong muon shadow!)
                    if (y >= 6 && y <= 8 && x >= 3 && x <= 6) base = 0.95;
                }
                map[y * 10 + x] = base;
            }
        }
        if (sigma < 5.0) {
            return new MuographyResult(mwe, excessPct, sigma, map, false, "c15_muon_extend_exposure_to_5sigma");
        }
        String ok = switch (in.target()) {
            case KHUFU_PYRAMID_VOID -> "c15_muon_khufu_big_void_imaged_5sigma";
            case VOLCANO_MAGMA_VENT -> "c15_muon_volcano_magma_conduit_imaged";
            case REACTOR_CORIUM_INSPECT -> "c15_muon_corium_debris_shadow_mapped";
        };
        return new MuographyResult(mwe, excessPct, sigma, map, true, ok);
    }
}
