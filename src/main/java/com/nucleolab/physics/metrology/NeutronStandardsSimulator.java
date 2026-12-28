package com.nucleolab.physics.metrology;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Neutron Metrology Primary & ISO 8529 Standards Kernel:
 *  1. Manganese Sulphate Bath (MnSO4): Primary neutron source emission rate (s^-1) via Mn-55(n,g)Mn-56 activation!
 *  2. ISO 8529 Low-Scatter Hall + Iron/Borated-PE Shadow Cone: Subtracting room scatter for pure direct H*(10)!
 *  3. Standard Thermal Neutron Graphite Pile + Bare vs Cadmium-Covered Au-197 Foil (Cadmium Ratio R_Cd)!
 */
public final class NeutronStandardsSimulator {
    private NeutronStandardsSimulator() {}

    public enum NeutronStandardSource {
        CF252("cf252", 2.13, 1.0e6, 385.0),
        AM_BE("am_be", 4.16, 2.2e6, 391.0),
        D2O_CF252("d2o_cf252", 0.54, 8.8e5, 105.0);

        public final String id;
        public final double meanEnergyMeV;
        public final double nominalEmissionPerSec;
        public final double hStar10PerUnitFluencePSvCm2;

        NeutronStandardSource(String id, double meanEnergyMeV, double nominalEmissionPerSec,
                              double hStar10PerUnitFluencePSvCm2) {
            this.id = id;
            this.meanEnergyMeV = meanEnergyMeV;
            this.nominalEmissionPerSec = nominalEmissionPerSec;
            this.hStar10PerUnitFluencePSvCm2 = hStar10PerUnitFluencePSvCm2;
        }
    }

    public record ManganeseBathInput(
            NeutronStandardSource source,
            double mnConcentrationRatio, // N_H / N_Mn typically 30..60
            double bathRadiusCm,         // 50 cm standard 1 m diameter sphere
            boolean circulationPumpOn,
            boolean applyEscapeAndOxygenCorr
    ) {}

    public record ManganeseBathResult(
            double trueEmissionRateS,
            double mnCaptureFraction,
            double hydrogenCaptureFraction,
            double fastLossAndLeakageFraction,
            double saturatedMn56ActivityBq,
            double reconstructedEmissionRateS,
            double relativeErrorPercent,
            double expandedUncertaintyPctK2,
            boolean primaryQualified,
            String statusCode
    ) {}

    public record ShadowConeInput(
            NeutronStandardSource source,
            double distanceMeters,
            boolean elevatedLowScatterGrid,
            boolean shadowConeInserted,
            boolean performSubtractionRun
    ) {}

    public record ShadowConeResult(
            double directFluenceCm2S,
            double roomScatterFluenceCm2S,
            double rawUnshadowedCps,
            double coneShadowedCps,
            double netDirectCps,
            double hStar10RateUsvH,
            double scatterContaminationPercent,
            double relativeErrorPercent,
            double expandedUncertaintyPctK2,
            boolean iso8529Qualified,
            String statusCode
    ) {}

    public record ThermalPileInput(
            boolean graphiteStackValid,
            boolean cadmiumCoverMounted,
            boolean compareBareAndCadmium,
            double nominalThermalFluenceCm2S
    ) {}

    public record ThermalPileResult(
            double bareAu198ActivityBq,
            double cadmiumAu198ActivityBq,
            double cadmiumRatioRCd,
            double pureThermalFluenceCm2S,
            double epithermalFractionPercent,
            double expandedUncertaintyPctK2,
            boolean thermalQualified,
            String statusCode
    ) {}

    public static ManganeseBathResult evaluateManganeseBath(ManganeseBathInput in) {
        requireFinite(in.mnConcentrationRatio(), in.bathRadiusCm());
        double qTrue = in.source().nominalEmissionPerSec;
        double nhOverNmn = Math.max(15.0, Math.min(120.0, in.mnConcentrationRatio()));
        double radiusCm = Math.max(25.0, Math.min(70.0, in.bathRadiusCm()));
        // Thermal cross sections: sigma_Mn55 = 13.36 b, sigma_H = 0.3326 b
        double sigmaMn = 13.36;
        double sigmaH = 0.3326;
        double fastLoss = (in.source() == NeutronStandardSource.AM_BE ? 0.032 : 0.011); // O-16(n,alpha) / S-32(n,p)
        double leakage = 0.004 * Math.exp((50.0 - radiusCm) / 9.0);
        double totalLoss = Math.min(0.45, fastLoss + leakage);
        double thermalAvailable = 1.0 - totalLoss;
        double fMn = thermalAvailable * (sigmaMn / (sigmaMn + nhOverNmn * sigmaH));
        double fH = thermalAvailable - fMn;
        double mn56SatBq = qTrue * fMn;

        double reconstructed;
        if (!in.circulationPumpOn()) {
            reconstructed = qTrue * 0.42; // Unmixed bath -> localized Mn-56 misses external NaI/HPGe counter!
        } else if (in.applyEscapeAndOxygenCorr()) {
            reconstructed = mn56SatBq / Math.max(1e-6, fMn);
        } else {
            // Forgetting O/S fast absorption + bath leakage underestimates Q by totalLoss!
            double naiveFMn = sigmaMn / (sigmaMn + nhOverNmn * sigmaH);
            reconstructed = mn56SatBq / naiveFMn;
        }
        double relErrPct = Math.abs(reconstructed - qTrue) / qTrue * 100.0;
        boolean ok = in.circulationPumpOn() && in.applyEscapeAndOxygenCorr() && radiusCm >= 45.0 && relErrPct < 0.8;
        double uncK2 = ok ? 0.72 : (0.8 + relErrPct);
        String status = !in.circulationPumpOn() ? "mnbath_circulation_stopped"
                : radiusCm < 45.0 ? "mnbath_excessive_neutron_leakage"
                : !in.applyEscapeAndOxygenCorr() ? "mnbath_missing_fast_escape_correction"
                : "primary_mnbath_qualified";
        return new ManganeseBathResult(qTrue, fMn, fH, totalLoss, mn56SatBq, reconstructed,
                relErrPct, uncK2, ok, status);
    }

    public static ShadowConeResult evaluateShadowConeHall(ShadowConeInput in) {
        requireFinite(in.distanceMeters());
        double r = Math.max(0.75, Math.min(3.0, in.distanceMeters()));
        double q = in.source().nominalEmissionPerSec;
        double directPhi = q / (4.0 * Math.PI * (r * 100.0) * (r * 100.0)); // n / (cm^2 s)
        // Concrete floor multiplies room scatter ~3.5x compared to elevated light steel mesh!
        double scatterCoeff = in.elevatedLowScatterGrid() ? 0.14 : 0.48;
        double scatterPhi = directPhi * scatterCoeff * (r * r);
        double sensitivity = 1.85; // cps per (n cm^-2 s^-1)
        double rawCps = (directPhi + scatterPhi) * sensitivity;
        double coneCps = scatterPhi * sensitivity;
        double scatterPct = scatterPhi / Math.max(1e-9, directPhi + scatterPhi) * 100.0;

        double netCps;
        if (in.performSubtractionRun()) {
            netCps = Math.max(0.0, rawCps - coneCps); // Exact direct fluence!
        } else if (in.shadowConeInserted()) {
            netCps = coneCps; // Only measuring scattered background
        } else {
            netCps = rawCps; // Contaminated by room scatter!
        }
        double trueDirectCps = directPhi * sensitivity;
        double relErrPct = Math.abs(netCps - trueDirectCps) / Math.max(1e-9, trueDirectCps) * 100.0;
        // H*(10) in uSv/h = phi * (pSv cm^2) * 3600 * 1e-6
        double hStar10UsvH = (netCps / sensitivity) * in.source().hStar10PerUnitFluencePSvCm2 * 3600.0 * 1e-6;
        boolean ok = in.elevatedLowScatterGrid() && in.performSubtractionRun() && relErrPct < 1.0;
        double uncK2 = ok ? 2.6 : (2.6 + relErrPct * 0.8);
        String status = !in.elevatedLowScatterGrid() ? "neutron_hall_heavy_floor_scatter"
                : !in.performSubtractionRun()
                ? (in.shadowConeInserted() ? "shadow_cone_measuring_scatter_only" : "unshadowed_room_scatter_bias")
                : "iso8529_shadow_cone_qualified";
        return new ShadowConeResult(directPhi, scatterPhi, rawCps, coneCps, netCps, hStar10UsvH,
                scatterPct, relErrPct, uncK2, ok, status);
    }

    public static ThermalPileResult evaluateThermalPile(ThermalPileInput in) {
        requireFinite(in.nominalThermalFluenceCm2S());
        double phiTh = Math.max(100.0, Math.min(1.0e8, in.nominalThermalFluenceCm2S()));
        // Well-moderated graphite thermal column has Cadmium Ratio R_Cd ~ 14.5 (~7% epithermal resonance contribution)
        double bareActivity = phiTh * 0.042;
        double epiActivity = bareActivity / 14.5;
        double rCd = bareActivity / epiActivity;
        double epiPct = 100.0 / rCd;
        if (!in.graphiteStackValid()) {
            return new ThermalPileResult(0, 0, 1.0, 0, 100.0, 25.0, false, "thermal_pile_unmoderated");
        }
        boolean ok = in.compareBareAndCadmium();
        double purePhi = ok ? phiTh : (in.cadmiumCoverMounted() ? phiTh / rCd : phiTh * (1.0 + 1.0 / (rCd - 1.0)));
        double uncK2 = ok ? 1.9 : 8.5;
        String status = ok ? "thermal_pile_cadmium_ratio_qualified"
                : in.cadmiumCoverMounted() ? "cadmium_covered_epithermal_only"
                : "bare_foil_epithermal_contamination";
        return new ThermalPileResult(bareActivity, epiActivity, rCd, purePhi, epiPct, uncK2, ok, status);
    }
}
