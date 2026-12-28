package com.nucleolab.physics.frontier;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Accelerator-Driven Subcritical System (ADS — CiADS / MYRRHA) Transmutation Kernel (WP-74):
 *  - Couples a 1.0 GeV high-current proton SRF LINAC onto a Liquid Lead-Bismuth Eutectic (LBE) spallation target
 *    inside a strictly SUBCRITICAL (k_eff = 0.95 - 0.98) fast blanket loaded with Minor Actinides (Np-237, Am-241, Cm-244).
 *  - Exact Subcritical Multiplication M = 1 / (1 - k_eff): thermal power responds instantaneously to proton current I_beam;
 *    beam trip (I = 0) shuts fission down to 0 MW immediately with ZERO possibility of prompt-critical runaway!
 *  - Transmutes long-lived minor actinides, cutting HLW radiotoxicity storage horizon from 300,000 yr to ~300 yr!
 */
public final class AdsTransmutationSimulator {
    private AdsTransmutationSimulator() {}

    public record AdsInput(
            double protonBeamCurrentMa,    // 0 - 15 mA @ 1.0 GeV
            double subcriticalKeff,        // Safe operating band 0.92 - 0.98 (rejects >= 0.99!)
            boolean lbeSpallationTargetOn,
            boolean minorActinideLoaded,   // Np-237 / Am-241 / Cm-244
            boolean beamTripTest
    ) {}

    public record AdsResult(
            double multiplicationFactorM,
            double thermalPowerMW,
            double actinideTransmutedKgPerYr,
            double wasteToxicityHorizonYears,
            boolean transmutationQualified,
            String statusCode
    ) {}

    public static AdsResult evaluate(AdsInput in) {
        requireFinite(in.protonBeamCurrentMa(), in.subcriticalKeff());
        double k = Math.max(0.50, Math.min(1.02, in.subcriticalKeff()));
        if (k >= 0.99) {
            return new AdsResult(999.0, 0.0, 0.0, 300000.0, false, "ads10_unsafe_near_critical_keep_keff_below_0985");
        }
        if (!in.lbeSpallationTargetOn()) {
            return new AdsResult(1.0 / (1.0 - k), 0.0, 0.0, 300000.0, false, "ads10_install_lbe_spallation_target");
        }
        if (in.beamTripTest() || in.protonBeamCurrentMa() <= 0.05) {
            return new AdsResult(1.0 / (1.0 - k), 0.0, 0.0, 300000.0, false, "ads10_beam_off_instant_zero_power_safe");
        }
        if (!in.minorActinideLoaded()) {
            return new AdsResult(1.0 / (1.0 - k), 0.0, 0.0, 300000.0, false, "ads10_load_minor_actinide_cm244_am241");
        }
        double currentMa = Math.max(0.1, Math.min(20.0, in.protonBeamCurrentMa()));
        double mult = 1.0 / (1.0 - k); // e.g. k=0.97 -> M = 33.33
        // 1.0 GeV proton beam: ~25 spallation neutrons/p; each multiplied by M/(nu) yielding ~200 MeV/fission
        double pBeamMW = currentMa; // 1 mA * 1 GeV = 1 MW beam power
        double pThermalMW = pBeamMW * 1.45 * mult; // 5 mA @ k=0.97 -> ~242 MWth!
        double transmutedKgYr = pThermalMW * 0.36; // ~87 kg/yr minor actinides burned!
        double horizonYr = Math.max(280.0, 300000.0 / (1.0 + transmutedKgYr * 11.5));
        boolean ok = k >= 0.94 && k <= 0.985 && currentMa >= 3.0 && horizonYr <= 500.0;
        String status = ok ? "ads10_subcritical_transmutation_active" : "ads10_raise_beam_or_keff_097";
        return new AdsResult(mult, pThermalMW, transmutedKgYr, horizonYr, ok, status);
    }
}
