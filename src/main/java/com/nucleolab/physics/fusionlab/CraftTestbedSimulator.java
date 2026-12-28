package com.nucleolab.physics.fusionlab;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java engineering qualification model for non-burning Fusion Engineering Test Facilities
 * such as CRAFT (夸父聚变堆主机关键系统综合研究设施), testing three critical technology pillars:
 * 1. Superconducting TF/CS magnet quench margin under high current & cryo load.
 * 2. Tungsten divertor high-heat-flux survival (10–20 MW/m^2).
 * 3. Lithium tritium-breeding blanket module qualification (TBR > 1.05 for fuel self-sufficiency).
 */
public final class CraftTestbedSimulator {
    private CraftTestbedSimulator() {}

    public record CraftTestResult(
            double magnetQuenchMarginPercent,
            boolean magnetQualified,
            double divertorHeatFluxMWm2,
            double divertorPeakTempK,
            boolean divertorQualified,
            double tritiumBreedingRatio,
            boolean blanketQualified
    ) {
        public boolean allQualified() {
            return magnetQualified && divertorQualified && blanketQualified;
        }
    }

    public static CraftTestResult evaluate(double testCurrentKA, boolean cryoActive,
                                           double heatFluxMWm2, double coolantFlowRate,
                                           int lithiumBlanketModules) {
        requireFinite(testCurrentKA, heatFluxMWm2, coolantFlowRate);
        double current = Math.max(0.0, Math.min(100.0, testCurrentKA));
        double criticalCurrentKA = cryoActive ? 68.0 : 4.0;
        double margin = cryoActive ? Math.max(0.0, (criticalCurrentKA - current) / criticalCurrentKA * 100.0) : 0.0;
        boolean magnetOk = cryoActive && current >= 45.0 && margin >= 15.0;

        double flux = Math.max(0.0, Math.min(30.0, heatFluxMWm2));
        double flow = Math.max(0.1, Math.min(2.0, coolantFlowRate));
        double peakTempK = 350.0 + (flux / flow) * 72.0; // Tungsten recrystallization concern > 2200 K
        boolean divertorOk = flux >= 10.0 && peakTempK <= 2150.0;

        double tbr = Math.min(1.38, 0.42 + 0.062 * Math.max(0, lithiumBlanketModules));
        boolean blanketOk = tbr >= 1.05;

        return new CraftTestResult(margin, magnetOk, flux, peakTempK, divertorOk, tbr, blanketOk);
    }
}
