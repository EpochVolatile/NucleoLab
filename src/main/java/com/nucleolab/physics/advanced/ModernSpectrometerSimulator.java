package com.nucleolab.physics.advanced;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.detector.DetectorArchetype;

/**
 * Pure-Java physics kernel for Modern High-Resolution Room-Temp & XRF Spectrometers:
 *  1. CdZnTe (CZT): THM compound semiconductor (bandgap ~1.57 eV -> room-temp 1.4% FWHM, NO LN2!).
 *     Models severe low-energy hole-tailing on Planar electrodes (mu_h*tau_h << mu_e*tau_e) vs
 *     electron-only single-polarity sensing with a Frisch Grid / Pixelated small-pixel electrode!
 *  2. LaBr3(Ce): Fastest & sharpest commercial scintillator (~2.8% FWHM @ 662 keV, 16 ns decay),
 *     carrying intrinsic natural La-138 radioactive self-background (788.7 keV & 1435.8 keV)
 *     and hyper-hygroscopic moisture sensitivity (3x faster deliquescence than NaI).
 *  3. Silicon Drift Detector (SDD): Concentric drift rings + Peltier thermoelectric cooler (-30 C)
 *     yielding ~125 eV XRF resolution capable of separating Fe (6.40), Cu (8.05), Au (9.71) & Pb (10.55 keV).
 */
public final class ModernSpectrometerSimulator {
    private ModernSpectrometerSimulator() {}

    public enum CztElectrode {
        PLANAR("planar"),
        FRISCH_GRID_PIXEL("frisch_grid_pixel");
        public final String id;
        CztElectrode(String id) { this.id = id; }
    }

    public enum XrfTarget {
        NONE("none", 0.0, "Empty"),
        FE55_MN("fe55_mn", 5.899, "Mn Kα 5.90 keV"),
        IRON_FE("iron_fe", 6.404, "Fe Kα 6.40 keV"),
        COPPER_CU("copper_cu", 8.048, "Cu Kα 8.05 keV"),
        GOLD_AU("gold_au", 9.713, "Au Lα 9.71 keV"),
        LEAD_PB("lead_pb", 10.552, "Pb Lα 10.55 keV");

        public final String id;
        public final double lineKeV;
        public final String label;
        XrfTarget(String id, double lineKeV, String label) {
            this.id = id; this.lineKeV = lineKeV; this.label = label;
        }
    }

    public record CztInput(
            CztElectrode electrode,
            boolean thmAnnealedTeFree,
            double biasVolts,
            String sourceNuclideId
    ) {}

    public record CztResult(
            double fwhmPercent662,
            double holeTailingRatio, // 0..1 fraction of counts dragged into low-energy tail
            double electronCce,
            double[] spectrum64,
            boolean spectroscopyPass,
            String identifiedId,
            String statusCode
    ) {}

    public record LaBr3Input(
            boolean hermeticallySealed,
            double moistureDamage, // 0..1
            boolean emptyChamberSelfBgTest,
            String sourceNuclideId
    ) {}

    public record LaBr3Result(
            double fwhmPercent662,
            double decayTimeNs,
            boolean intrinsicLa138Visible,
            boolean deliquescedRuined,
            double[] spectrum64,
            String identifiedId,
            String statusCode
    ) {}

    public record SddInput(
            boolean peltierCoolerOn, // -30 C (243 K) vs 295 K room temp
            boolean driftRingLadderIntact,
            XrfTarget target
    ) {}

    public record SddResult(
            double temperatureC,
            double fwhmEvAt59KeV,
            double[] xrfSpectrum64, // 0 .. 12.8 keV (0.2 keV/bin)
            boolean resolvedCleanly,
            String identifiedElement,
            String statusCode
    ) {}

    public static CztResult evaluateCzt(CztInput in) {
        double[] spec = new double[64]; // 0 .. 1600 keV (25 keV/bin)
        if (in.biasVolts() < 300.0) {
            return new CztResult(18.0, 0.85, 0.35, spec, false, "", "czt_bias_too_low");
        }
        double eCce = in.thmAnnealedTeFree() ? 0.96 : 0.62;
        boolean singlePolarity = in.electrode() == CztElectrode.FRISCH_GRID_PIXEL;
        double tail = singlePolarity ? (in.thmAnnealedTeFree() ? 0.04 : 0.28) : 0.52;
        double fwhm = (singlePolarity ? 1.45 : 5.40) * (in.thmAnnealedTeFree() ? 1.0 : 2.35);

        double peakKeV = switch (in.sourceNuclideId() == null ? "" : in.sourceNuclideId()) {
            case "cs137" -> 661.7;
            case "co60" -> 1332.5;
            case "am241" -> 59.5;
            case "au198" -> 411.8;
            default -> 0.0;
        };
        if (peakKeV > 0.0) {
            double sigmaBins = Math.max(0.55, (peakKeV * (fwhm / 100.0) / 2.355) / 25.0);
            double centerBin = peakKeV / 25.0;
            for (int i = 0; i < 64; i++) {
                double d = (i - centerBin) / sigmaBins;
                double gauss = Math.exp(-0.5 * d * d) * 100.0 * (1.0 - tail * 0.7);
                double holeTail = (i < centerBin)
                        ? tail * 75.0 * Math.exp(-(centerBin - i) / (singlePolarity ? 1.5 : 6.5)) : 0.0;
                spec[i] = gauss + holeTail + 1.5;
            }
        }
        boolean pass = singlePolarity && in.thmAnnealedTeFree() && peakKeV > 0.0;
        String id = pass ? in.sourceNuclideId() : "";
        String status = !in.thmAnnealedTeFree() ? "czt_te_inclusions_anneal_needed"
                : !singlePolarity ? "czt_planar_hole_tailing_use_frisch"
                : peakKeV <= 0.0 ? "insert_gamma_source" : "czt_room_temp_1_4pct_ok";
        return new CztResult(fwhm, tail, eCce, spec, pass, id, status);
    }

    public static LaBr3Result evaluateLaBr3(LaBr3Input in) {
        requireFinite(in.moistureDamage());
        double[] spec = new double[64]; // 0 .. 1600 keV (25 keV/bin)
        boolean ruined = in.moistureDamage() >= 0.45;
        if (ruined) {
            return new LaBr3Result(99.0, 16.0, false, true, spec, "", "labr3_hyper_hygroscopic_ruined");
        }
        double fwhm = 2.80 * (1.0 + in.moistureDamage() * 2.5);
        // Always includes natural La-138 intrinsic background lines at 788.7 keV & 1435.8 keV!
        addPeak(spec, 788.7 / 25.0, 0.85, 28.0);
        addPeak(spec, 1435.8 / 25.0, 1.05, 42.0);
        for (int i = 0; i < 64; i++) spec[i] += 1.2;

        String src = in.sourceNuclideId() == null ? "" : in.sourceNuclideId();
        boolean hasSrc = !in.emptyChamberSelfBgTest() && !src.isEmpty();
        if (hasSrc) {
            double e = switch (src) {
                case "cs137" -> 661.7;
                case "co60" -> 1332.5;
                case "au198" -> 411.8;
                case "k40" -> 1460.8;
                default -> 0;
            };
            if(e<=0)hasSrc=false;
            else addPeak(spec, e / 25.0, Math.max(0.7, (e * fwhm / 100.0 / 2.355) / 25.0), 110.0);
        }
        String id = in.emptyChamberSelfBgTest() ? "la138" : (hasSrc && in.hermeticallySealed() ? src : "");
        String status = !in.hermeticallySealed() ? "labr3_unsealed_rapid_deliquescence"
                : in.emptyChamberSelfBgTest() ? "labr3_la138_self_background_detected"
                : hasSrc ? "labr3_2_8pct_16ns_optimal" : "labr3_la138_self_background_detected";
        return new LaBr3Result(fwhm, DetectorArchetype.LABR3_CE.decayTimeNs, true, false, spec, id, status);
    }

    public static SddResult evaluateSdd(SddInput in) {
        double[] spec = new double[64]; // 0 .. 12.8 keV (0.2 keV/bin)
        double tempC = in.peltierCoolerOn() ? -30.0 : 22.0;
        double fwhmEv = in.peltierCoolerOn() ? 125.0 : 540.0;
        if (!in.driftRingLadderIntact()) fwhmEv *= 3.8;

        if (in.target() != null && in.target() != XrfTarget.NONE) {
            double bin = in.target().lineKeV / 0.2;
            double sigmaBins = Math.max(0.45, (fwhmEv / 1000.0 / 2.355) / 0.2);
            addPeak(spec, bin, sigmaBins, in.driftRingLadderIntact() ? 115.0 : 40.0);
            // Companion K-beta / L-beta secondary fluorescence line
            addPeak(spec, Math.min(62.0, bin + 3.2), sigmaBins, in.driftRingLadderIntact() ? 22.0 : 10.0);
        }
        for (int i = 0; i < 64; i++) spec[i] += in.peltierCoolerOn() ? 1.0 : 6.0;

        boolean ok = in.peltierCoolerOn() && in.driftRingLadderIntact()
                && in.target() != null && in.target() != XrfTarget.NONE;
        String status = !in.driftRingLadderIntact() ? "sdd_drift_ring_fault"
                : !in.peltierCoolerOn() ? "sdd_peltier_off_warm_noise"
                : (in.target() == null || in.target() == XrfTarget.NONE) ? "sdd_insert_xrf_target"
                : "sdd_125ev_xrf_resolved";
        return new SddResult(tempC, fwhmEv, spec, ok, ok ? in.target().id : "", status);
    }

    private static void addPeak(double[] bins, double center, double sigma, double amp) {
        for (int i = 0; i < bins.length; i++) {
            double d = (i - center) / sigma;
            bins[i] += amp * Math.exp(-0.5 * d * d);
        }
    }
}
