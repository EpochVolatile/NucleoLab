package com.nucleolab.physics.ic;

import static com.nucleolab.physics.Quantities.requireFinite;

import com.nucleolab.physics.detector.DetectorArchetype;

/**
 * Pure-Java physics kernel for a Modular NIM (Nuclear Instrumentation Module) Electronics Crate:
 *  1. Programmable HV Power Supply with overcurrent / breakdown trip protection.
 *  2. Shaping Amplifier (shaping time tau = 0.5..12 us):
 *     - Authentic noise vs count-rate pile-up trade-off:
 *       ENC_noise(tau) = sqrt(A/tau + B + C*tau)  (series voltage noise at small tau, parallel leakage noise at large tau)
 *       Pile-up fraction = 1 - exp(-2 * rate * 2.4 * tau)
 *  3. Dual-Channel Coincidence (PET 511 keV Back-to-Back Annihilation Imaging):
 *     - True coincidences vs accidental random coincidences R_acc = 2 * tau_window * R1 * R2
 *     - Shows why fast 40 ns LYSO(Ce) with a narrow 4 ns window vastly outperforms slow 1000 ns CsI(Tl)!
 *  4. Cosmic-Ray Muon Anti-Coincidence Veto:
 *     - Plastic scintillator veto paddle above an HPGe / NaI lead castle rejects >85% of cosmic-ray continuum!
 */
public final class NimElectronicsSimulator {
    public static final int CURVE_POINTS = 24; // tau from 0.5 to 12.0 us in 0.5 us steps

    private NimElectronicsSimulator() {}

    public enum NimMode {
        SHAPING_SINGLE("shaping_single"),
        PET_COINCIDENCE("pet_coincidence"),
        COSMIC_VETO("cosmic_veto");

        public final String id;

        NimMode(String id) {
            this.id = id;
        }

        public static NimMode byId(String id) {
            for (var m : values()) if (m.id.equals(id)) return m;
            return SHAPING_SINGLE;
        }
    }

    public record NimInput(
            NimMode mode,
            boolean hvModuleInstalled,
            boolean shapingAmpInstalled,
            boolean coincidenceModuleInstalled,
            double hvSetpointV,
            double detectorBreakdownV,
            double shapingTimeMicroSeconds,   // 0.5 .. 12.0 us
            double coincidenceWindowNs,       // 2.0 .. 100.0 ns
            double inputRateCps,              // Single-channel rate (e.g. 500 .. 80,000 cps)
            DetectorArchetype primaryDetector,
            DetectorArchetype secondaryDetector, // Opposing LYSO for PET, or Plastic paddle for Cosmic Veto!
            boolean positron511SourcePresent     // F-18 or Na-22 source for PET back-to-back 511 keV photons
    ) {}

    public record NimResult(
            boolean hvTripActive,
            double electronicNoiseKeV,
            double pileupLossPercent,
            double effectiveThroughputCps,
            double trueCoincidenceCps,
            double accidentalCoincidenceCps,
            double petSignalToRandomRatio,
            double cosmicBackgroundSuppressionPercent,
            double[] noiseCurve24,
            double[] pileupCurve24,
            boolean optimalSetup,
            String statusCode
    ) {}

    /** Electronic noise FWHM contribution (keV) vs shaping time tau (us): series (1/tau) + flicker + parallel (tau). */
    public static double electronicNoiseKeV(double tauUs) {
        requireFinite(tauUs);
        double t = Math.max(0.25, tauUs);
        // Classic minimum around tau ~ 2.0 - 4.0 us!
        return Math.sqrt(1.8 / t + 0.35 + 0.22 * t);
    }

    /** Pulse pile-up fraction 1 - exp(-2 * R * T_pulse) where total shaped pulse width T_pulse ~ 2.4 * tau. */
    public static double pileupLossPercent(double rateCps, double tauUs) {
        requireFinite(rateCps, tauUs);
        double pulseSec = Math.max(0.25, tauUs) * 2.4e-6;
        return 100.0 * (1.0 - Math.exp(-2.0 * Math.max(0.0, rateCps) * pulseSec));
    }

    public static NimResult evaluate(NimInput in) {
        requireFinite(in.hvSetpointV(), in.detectorBreakdownV(), in.shapingTimeMicroSeconds(),
                in.coincidenceWindowNs(), in.inputRateCps());
        double inputRate = Math.max(0, in.inputRateCps());
        double[] noiseCurve = new double[CURVE_POINTS];
        double[] pileCurve = new double[CURVE_POINTS];
        for (int i = 0; i < CURVE_POINTS; i++) {
            double tau = 0.5 + i * 0.5;
            noiseCurve[i] = electronicNoiseKeV(tau);
            pileCurve[i] = pileupLossPercent(inputRate, tau);
        }

        if (!in.hvModuleInstalled()) {
            return new NimResult(false, 0, 0, 0, 0, 0, 0, 0, noiseCurve, pileCurve, false, "need_hv_module");
        }
        boolean hvTrip = in.hvSetpointV() > in.detectorBreakdownV();
        if (hvTrip) {
            return new NimResult(true, 99.0, 100.0, 0, 0, 0, 0, 0, noiseCurve, pileCurve, false, "hv_overcurrent_trip");
        }
        if (!in.shapingAmpInstalled()) {
            return new NimResult(false, 25.0, 0, inputRate, 0, 0, 0, 0, noiseCurve, pileCurve, false, "need_shaping_amp");
        }

        double noiseKeV = electronicNoiseKeV(in.shapingTimeMicroSeconds());
        double pilePct = pileupLossPercent(inputRate, in.shapingTimeMicroSeconds());
        double throughput = inputRate * (1.0 - pilePct / 100.0);

        if (in.mode() == NimMode.SHAPING_SINGLE) {
            boolean ok = noiseKeV < 1.55 && pilePct < 25.0;
            String st = pilePct >= 25.0 ? "high_pileup_reduce_tau"
                    : noiseKeV >= 1.55 ? "high_noise_adjust_tau" : "shaping_optimal";
            return new NimResult(false, noiseKeV, pilePct, throughput, 0, 0, 0, 0,
                    noiseCurve, pileCurve, ok, st);
        }

        if (!in.coincidenceModuleInstalled()) {
            return new NimResult(false, noiseKeV, pilePct, throughput, 0, 0, 0, 0,
                    noiseCurve, pileCurve, false, "need_coincidence_module");
        }

        if (in.mode() == NimMode.PET_COINCIDENCE) {
            boolean hasTwoFast = in.primaryDetector() != null && in.secondaryDetector() != null
                    && in.primaryDetector().gammaPhotopeakCapable && in.secondaryDetector().gammaPhotopeakCapable;
            if (!hasTwoFast || !in.positron511SourcePresent()) {
                return new NimResult(false, noiseKeV, pilePct, throughput, 0, 0, 0, 0,
                        noiseCurve, pileCurve, false,
                        !hasTwoFast ? "pet_needs_two_gamma_detectors" : "pet_needs_f18_or_na22");
            }
            // Effective timing window cannot beat detector decay-time jitter (LYSO 40 ns -> ~4 ns; CsI 1000 ns -> ~85 ns)
            double detTimingNs = Math.max(in.primaryDetector().decayTimeNs, in.secondaryDetector().decayTimeNs) * 0.10;
            double effWindowNs = Math.max(in.coincidenceWindowNs(), detTimingNs);
            double r1 = inputRate;
            double trueCps = r1 * 0.14 * (in.primaryDetector().densityGcm3 / 7.1) * (in.secondaryDetector().densityGcm3 / 7.1);
            // Exact textbook accidental random coincidence formula: R_acc = 2 * tau_w * R1 * R2
            double accCps = 2.0 * (effWindowNs * 1.0e-9) * r1 * r1;
            double ratio = accCps > 1e-6 ? trueCps / accCps : 9999.0;
            boolean ok = trueCps >= 50.0 && ratio >= 5.0;
            return new NimResult(false, noiseKeV, pilePct, throughput, trueCps, accCps, ratio, 0,
                    noiseCurve, pileCurve, ok, ok ? "pet_coincidence_locked" : "pet_window_too_wide_or_slow");
        }

        // COSMIC_VETO: Plastic scintillator paddle atop an HPGe / inorganic MCA lead castle
        boolean hasPaddle = in.secondaryDetector() == DetectorArchetype.PLASTIC_SCINTILLATOR;
        boolean hasMain = in.primaryDetector() != null
                && (in.primaryDetector() == DetectorArchetype.HPGE_SEMICONDUCTOR || in.primaryDetector().gammaPhotopeakCapable);
        if (!hasPaddle || !hasMain) {
            return new NimResult(false, noiseKeV, pilePct, throughput, 0, 0, 0, 0,
                    noiseCurve, pileCurve, false, "veto_needs_plastic_and_gamma");
        }
        // Plastic EJ-200 (2.1 ns) provides >87% active cosmic-muon rejection with minimal dead-time!
        double suppression = 88.5 * Math.min(1.0, Math.max(0.45, in.coincidenceWindowNs() / 20.0));
        boolean ok = suppression >= 80.0;
        return new NimResult(false, noiseKeV, pilePct, throughput, 0, 0, 0, suppression,
                noiseCurve, pileCurve, ok, ok ? "cosmic_veto_active" : "veto_window_too_narrow");
    }
}
