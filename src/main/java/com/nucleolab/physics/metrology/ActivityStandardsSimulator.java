package com.nucleolab.physics.metrology;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Radionuclide Activity Metrology Kernel (BIPM SIR / NIM / NIST):
 *  1. 4pi-beta-gamma Coincidence Absolute Counting: N0 = (N_beta * N_gamma) / N_c (efficiency-independent!).
 *  2. 3-PMT TDCR Liquid Scintillation (Triple-to-Double Coincidence Ratio) for standard-free H-3 / C-14 / Fe-55 Bq.
 *  3. 4pi-gamma High-Pressure Well Ionization Chamber (Hospital Dose Calibrator) exposing wrong dial & vial self-absorption.
 *  4. HPGe Full-Energy Peak Efficiency Curve eps(E) using Eu-152 + Co-60 True Coincidence Summing (TCS) 2505 keV correction!
 */
public final class ActivityStandardsSimulator {
    private ActivityStandardsSimulator() {}

    public record Coincidence4PiInput(
            double trueActivityBq,
            double betaEfficiency,
            double gammaEfficiency,
            double resolvingTimeNs,
            boolean applyDeadTimeAndAccidentalCorr
    ) {}

    public record Coincidence4PiResult(
            double nBetaCps,
            double nGammaCps,
            double nCoincCps,
            double accidentalCoincCps,
            double measuredActivityBq,
            double relativeErrorPercent,
            double expandedUncertaintyPctK2,
            boolean primaryQualified,
            String statusCode
    ) {}

    public enum TdcrNuclide {
        H3("h3", 5.68, 0.48),
        C14("c14", 49.5, 0.94),
        FE55("fe55", 5.90, 0.54);

        public final String id;
        public final double meanEnergyKeV;
        public final double nominalSinglePmtProb;

        TdcrNuclide(String id, double meanEnergyKeV, double nominalSinglePmtProb) {
            this.id = id;
            this.meanEnergyKeV = meanEnergyKeV;
            this.nominalSinglePmtProb = nominalSinglePmtProb;
        }
    }

    public record TdcrInput(
            TdcrNuclide nuclide,
            double trueActivityBq,
            double quenchLevel01,
            boolean threePmtBalanced
    ) {}

    public record TdcrResult(
            double doublesRateCps,
            double triplesRateCps,
            double tdcrRatio,
            double inferredDoublesEfficiency,
            double measuredActivityBq,
            double relativeErrorPercent,
            double expandedUncertaintyPctK2,
            boolean qualified,
            String statusCode
    ) {}

    public enum ClinicalNuclide {
        TC99M("tc99m", 140.5, 1.00, 0.96),
        F18("f18", 511.0, 4.15, 0.995),
        I131("i131", 364.5, 1.92, 0.985),
        MO99("mo99", 739.5, 1.28, 0.99),
        CO60("co60", 1250.0, 9.40, 0.999),
        // Classroom calibration factors, not manufacturer settings.
        LU177("lu177", 208.4, 0.65, 0.97),
        AC225("ac225", 218.0, 0.48, 0.97);

        public final String id;
        public final double keyEnergyKeV;
        public final double dialFactor;
        public final double glassVialTransmission;

        ClinicalNuclide(String id, double keyEnergyKeV, double dialFactor, double glassVialTransmission) {
            this.id = id;
            this.keyEnergyKeV = keyEnergyKeV;
            this.dialFactor = dialFactor;
            this.glassVialTransmission = glassVialTransmission;
        }
    }

    public record WellCalibratorInput(
            ClinicalNuclide trueNuclide,
            ClinicalNuclide selectedDial,
            double trueActivityMBq,
            boolean plasticSyringeGeometry,
            boolean geometryFactorCorrected
    ) {}

    public record WellCalibratorResult(
            double ionizationCurrentPa,
            double displayedActivityMBq,
            double relativeErrorPercent,
            boolean clinicalPass,
            String statusCode
    ) {}

    public record HpgeEfficiencyInput(
            double sourceDistanceCm,
            boolean eu152CurveCalibrated,
            boolean applyTcsCorrection,
            double trueCo60ActivityBq
    ) {}

    public record HpgeEfficiencyResult(
            double[] eu152EnergiesKeV,
            double[] efficiencyCurve,
            double co60TcsLossFraction,
            double sumPeak2505Counts,
            double apparentActivityBq,
            double relativeErrorPercent,
            double expandedUncertaintyPctK2,
            boolean activityQualified,
            String statusCode
    ) {}

    public static Coincidence4PiResult evaluate4PiCoincidence(Coincidence4PiInput in) {
        requireFinite(in.trueActivityBq(), in.betaEfficiency(), in.gammaEfficiency(), in.resolvingTimeNs());
        if (in.trueActivityBq() <= 0) {
            return new Coincidence4PiResult(0, 0, 0, 0, 0, 0, 0, false, "no_source_activity");
        }
        double n0 = Math.min(200_000.0, in.trueActivityBq());
        double eb = Math.max(0.25, Math.min(0.99, in.betaEfficiency()));
        double eg = Math.max(0.02, Math.min(0.45, in.gammaEfficiency()));
        double tauR = Math.max(50.0, Math.min(2000.0, in.resolvingTimeNs())) * 1e-9;
        double tauD = 2.0e-6; // 2 us non-extending dead time

        double nBetaTrue = n0 * eb;
        double nGammaTrue = n0 * eg;
        double nCoincTrue = n0 * eb * eg;

        double nBetaObs = nBetaTrue / (1.0 + nBetaTrue * tauD);
        double nGammaObs = nGammaTrue / (1.0 + nGammaTrue * tauD);
        double accidental = 2.0 * tauR * nBetaObs * nGammaObs;
        double nCoincObs = nCoincTrue / (1.0 + nBetaTrue * tauD) + accidental;

        double measured;
        if (in.applyDeadTimeAndAccidentalCorr()) {
            double cNet = Math.max(1e-6, (nCoincObs - accidental) * (1.0 + nBetaTrue * tauD));
            double bCorr = nBetaObs * (1.0 + nBetaTrue * tauD);
            double gCorr = nGammaObs * (1.0 + nGammaTrue * tauD);
            measured = (bCorr * gCorr) / cNet;
        } else {
            measured = (nBetaObs * nGammaObs) / Math.max(1e-6, nCoincObs);
        }

        double relErrPct = Math.abs(measured - n0) / n0 * 100.0;
        boolean ok = in.applyDeadTimeAndAccidentalCorr() && relErrPct < 0.35;
        double uncK2 = ok ? 0.32 : (0.32 + relErrPct * 0.9);
        String status = !in.applyDeadTimeAndAccidentalCorr() ? "coinc_uncorrected_deadtime_accidental_bias"
                : "primary_4pi_beta_gamma_qualified";
        return new Coincidence4PiResult(nBetaObs, nGammaObs, nCoincObs, accidental, measured,
                relErrPct, uncK2, ok, status);
    }

    public static TdcrResult evaluateTdcr(TdcrInput in) {
        requireFinite(in.trueActivityBq(), in.quenchLevel01());
        if (in.trueActivityBq() <= 0) {
            return new TdcrResult(0, 0, 0, 0, 0, 0, 0, false, "no_source_activity");
        }
        double n0 = Math.min(200_000.0, in.trueActivityBq());
        double q = Math.max(0.0, Math.min(0.85, in.quenchLevel01()));
        double p = Math.max(0.12, Math.min(0.98, in.nuclide().nominalSinglePmtProb * (1.0 - 0.65 * q)));
        // Exact symmetric 3-PMT probabilities:
        // P(T) = p^3, P(D) = 3*p^2 - 2*p^3 = p^2*(3 - 2p), TDCR = T/D = p / (3 - 2p) => p = 3*TDCR / (1 + 2*TDCR)
        double p1 = p;
        double p2 = in.threePmtBalanced() ? p : p * 0.72;
        double p3 = in.threePmtBalanced() ? p : p * 1.05;
        p3 = Math.min(0.99, p3);

        double effT = p1 * p2 * p3;
        double effD = p1 * p2 + p2 * p3 + p1 * p3 - 2.0 * effT;
        double nD = n0 * effD;
        double nT = n0 * effT;
        double tdcr = nD > 1e-9 ? nT / nD : 0.0;

        // Symmetric TDCR inversion recovers exact p -> exact effD when balanced!
        double pHat = (3.0 * tdcr) / Math.max(1e-6, 1.0 + 2.0 * tdcr);
        double effDHat = pHat * pHat * (3.0 - 2.0 * pHat);
        double measured = effDHat > 1e-6 ? nD / effDHat : 0.0;
        double relErrPct = Math.abs(measured - n0) / n0 * 100.0;
        boolean ok = in.threePmtBalanced() && q < 0.70 && relErrPct < 0.5;
        double uncK2 = ok ? (0.45 + 0.6 * q) : (0.5 + relErrPct);
        String status = !in.threePmtBalanced() ? "tdcr_pmt_gain_imbalance"
                : q >= 0.70 ? "tdcr_severe_chemical_quench"
                : "primary_tdcr_absolute_qualified";
        return new TdcrResult(nD, nT, tdcr, effDHat, measured, relErrPct, uncK2, ok, status);
    }

    public static WellCalibratorResult evaluateWellCalibrator(WellCalibratorInput in) {
        requireFinite(in.trueActivityMBq());
        if (in.trueActivityMBq() <= 0) {
            return new WellCalibratorResult(0, 0, 0, false, "no_source_activity");
        }
        double act = Math.min(5000.0, in.trueActivityMBq());
        // True chamber ionization current scales with nuclide dial response and container attenuation
        double geomAtten = in.plasticSyringeGeometry()
                ? 1.0
                : in.trueNuclide().glassVialTransmission;
        // For low-energy Tc-99m, a thick glass vial vs calibrated plastic syringe attenuates ~4-12% if uncorrected
        double lowEAtten = (!in.plasticSyringeGeometry() && in.trueNuclide() == ClinicalNuclide.TC99M) ? 0.91 : geomAtten;
        double currentPa = act * in.trueNuclide().dialFactor * lowEAtten * 2.5;
        double geomCorrection = (in.geometryFactorCorrected() || in.plasticSyringeGeometry()) ? (1.0 / lowEAtten) : 1.0;
        double displayed = (currentPa / (in.selectedDial().dialFactor * 2.5)) * geomCorrection;
        double relErrPct = Math.abs(displayed - act) / act * 100.0;
        boolean pass = in.selectedDial() == in.trueNuclide() && relErrPct < 3.0;
        String status = in.selectedDial() != in.trueNuclide() ? "well_calibrator_wrong_nuclide_dial"
                : !pass ? "well_calibrator_vial_self_absorption"
                : "clinical_well_calibrator_pass";
        return new WellCalibratorResult(currentPa, displayed, relErrPct, pass, status);
    }

    public static HpgeEfficiencyResult evaluateHpgeEfficiencyAndTcs(HpgeEfficiencyInput in) {
        requireFinite(in.sourceDistanceCm(), in.trueCo60ActivityBq());
        double[] energies = {121.8, 344.3, 778.9, 964.1, 1408.0};
        double distCm = Math.max(0.0, Math.min(25.0, in.sourceDistanceCm()));
        // Solid angle factor Omega(d) scales roughly as 1 / (1 + d/3.5)^2
        double solidAngleFactor = 1.0 / Math.pow(1.0 + distCm / 3.5, 2.0);
        double[] curve = new double[energies.length];
        for (int i = 0; i < energies.length; i++) {
            double eMeV = energies[i] / 1000.0;
            // Realistic coaxial HPGe log-log efficiency curve peaking near ~120 keV and falling ~ E^-0.88
            curve[i] = 0.085 * solidAngleFactor * Math.pow(eMeV / 0.122, -0.86);
        }
        // Co-60 emits 1173 & 1332 keV in prompt cascade! Close geometry causes ~15% True Coincidence Summing (TCS) loss!
        double tcsLoss = Math.min(0.24, 0.155 * solidAngleFactor);
        if (in.trueCo60ActivityBq() <= 0) {
            return new HpgeEfficiencyResult(energies, curve, tcsLoss, 0, 0, 0, 0, false, "no_source_activity");
        }
        double trueBq = Math.min(100_000.0, in.trueCo60ActivityBq());
        double sumPeak2505 = trueBq * tcsLoss * 0.35;

        double apparent;
        if (!in.eu152CurveCalibrated()) {
            apparent = trueBq * 0.58; // Uncalibrated efficiency -> huge bias
        } else if (in.applyTcsCorrection()) {
            apparent = trueBq; // Exact TCS correction restores true Bq even at close shelf!
        } else {
            apparent = trueBq * (1.0 - tcsLoss);
        }

        double relErrPct = Math.abs(apparent - trueBq) / trueBq * 100.0;
        boolean ok = in.eu152CurveCalibrated() && relErrPct < 2.0;
        double uncK2 = ok ? 1.8 : (1.8 + relErrPct);
        String status = !in.eu152CurveCalibrated() ? "hpge_missing_eu152_efficiency_curve"
                : (!in.applyTcsCorrection() && tcsLoss >= 0.04) ? "hpge_co60_tcs_2505kev_summing_loss"
                : "hpge_efficiency_tcs_qualified";
        return new HpgeEfficiencyResult(energies, curve, tcsLoss, sumPeak2505, apparent, relErrPct, uncK2, ok, status);
    }
}
