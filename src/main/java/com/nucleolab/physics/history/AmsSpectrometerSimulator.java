package com.nucleolab.physics.history;

/**
 * Pure-Java 5 MV Tandem Accelerator Mass Spectrometry (AMS) Ultratrace Physics Kernel:
 *  - Explains why AMS achieves 10^-15 isotopic sensitivity (1,000,000x faster/smaller than decay counting!):
 *    1. Cs+ Sputter Negative-Ion Source kills N-14 isobar automatically (N-14^- is electronically UNSTABLE!).
 *    2. 5 MV Tandem Argon Gas Stripper strips to q=+3/+4, Coulomb-exploding ALL molecular isobars (13CH, 12CH2, 26MgH)!
 *    3. 90-degree Analyzing Magnet + Delta-E / E Bragg Ionization Chamber separates remaining atomic isobars
 *       to quantify C-14 (archaeology), Al-26 (early Solar System asteroid melting, t1/2 = 0.717 Ma),
 *       and Pu-244 (deep-sea kilonova neutron-star merger tracer, t1/2 = 80.8 Ma)!
 */
public final class AmsSpectrometerSimulator {
    private AmsSpectrometerSimulator() {}

    public enum AmsIsotope {
        C14_RADIOCARBON("c14", "¹⁴C", "¹⁴N⁻ (Unstable!)", "¹³CH / ¹²CH₂", 1.2e-12, 3),
        AL26_SOLAR_CLOCK("al26", "²⁶Al", "²⁶Mg⁻ (Unstable!)", "²⁵MgH / ¹³C₂", 5.0e-14, 3),
        PU244_KILONOVA("pu244", "²⁴⁴Pu", "²⁴⁴Cm / ²³⁸U Tail", "²³⁸U⁶Li / ²³²Th¹²C", 1.8e-15, 4),
        BE10_QUARTZ("be10","¹⁰Be","¹⁰B","⁹BeH",3.0e-13,3);

        public final String id;
        public final String label;
        public final String atomicIsobar;
        public final String molecularIsobar;
        public final double targetRatio;
        public final int optimalChargeState;

        AmsIsotope(String id, String label, String atomicIsobar, String molecularIsobar,
                   double targetRatio, int optimalChargeState) {
            this.id = id;
            this.label = label;
            this.atomicIsobar = atomicIsobar;
            this.molecularIsobar = molecularIsobar;
            this.targetRatio = targetRatio;
            this.optimalChargeState = optimalChargeState;
        }
    }

    public record AmsInput(
            AmsIsotope isotope,
            boolean negativeIonSourceOn, // True = Cs+ sputter negative ion (kills N-14 / Mg-26!); False = Positive ion (swamped!)
            int terminalVoltageMv,       // 1..6 MV (need >= 5 MV for clean q>=+3 molecular shatter!)
            boolean argonStripperOn,     // True = strips to q=+3/+4 destroying molecules
            boolean braggDeltaEEOn,      // True = Delta-E / E Bragg chamber cleanly identifies nuclear Z!
            boolean monumentalOneToOne
    ) {}

    public record AmsResult(
            double finalBeamEnergyMeV,
            double isobarRejectionLog10,     // Up to 10^15 rejection factor!
            double measuredRatio,
            double decayCountSpeedupFactor,  // ~1,000,000x advantage over waiting for beta decay!
            boolean atomicIsobarKilled,
            boolean molecularIsobarShattered,
            boolean ultratraceLocked,
            double[] braggSpectrum20,
            String statusCode
    ) {}

    public static AmsResult evaluate(AmsInput in) {
        int mv = Math.clamp(in.terminalVoltageMv(), 1, 6);
        int q = in.argonStripperOn() ? in.isotope().optimalChargeState : 1;
        // Tandem acceleration energy: E = V_term * (1 + q)
        double energyMeV = mv * (1.0 + q);

        boolean atomicKilled = in.negativeIonSourceOn();
        boolean molShattered = in.argonStripperOn() && mv >= 5;
        boolean locked = atomicKilled && molShattered && in.braggDeltaEEOn();

        double logRej = 2.0
                + (atomicKilled ? 6.0 : 0.0)
                + (molShattered ? 5.0 : (in.argonStripperOn() ? 2.0 : 0.0))
                + (in.braggDeltaEEOn() ? 2.2 : 0.0)
                + (in.monumentalOneToOne() ? 0.6 : 0.0);

        double ratio = locked ? in.isotope().targetRatio : in.isotope().targetRatio * Math.pow(10.0, Math.max(0.0, 14.0 - logRej));
        double speedup = locked ? (in.monumentalOneToOne() ? 1_250_000.0 : 1_000_000.0) : 12.0;

        double[] bragg = new double[20];
        for (int i = 0; i < 20; i++) {
            double x = i / 19.0;
            // Clean sharp signal peak at x=0.72 when locked; huge interfering isobar flood at x=0.32 otherwise!
            double sig = Math.exp(-Math.pow((x - 0.72) / 0.07, 2)) * (locked ? 0.96 : 0.25);
            double bg = (atomicKilled ? 0.03 : 0.95) * Math.exp(-Math.pow((x - 0.28) / 0.14, 2))
                    + (molShattered ? 0.02 : 0.88) * Math.exp(-Math.pow((x - 0.50) / 0.12, 2));
            bragg[i] = Math.clamp(sig + bg, 0.02, 1.0);
        }

        String status;
        if (!in.negativeIonSourceOn()) {
            status = "h16_ams_positive_source_swamped_by_isobar";
        } else if (!in.argonStripperOn() || mv < 5) {
            status = "h16_ams_raise_5mv_stripper_shatter_molecules";
        } else if (!in.braggDeltaEEOn()) {
            status = "h16_ams_enable_bragg_deltae_detector";
        } else {
            status = switch (in.isotope()) {
                case C14_RADIOCARBON -> "h16_ams_c14_ultratrace_1e12_locked";
                case BE10_QUARTZ -> "ams_quartz";
                case AL26_SOLAR_CLOCK -> "h16_ams_al26_early_solar_clock_locked";
                case PU244_KILONOVA -> "h16_ams_pu244_kilonova_1e15_locked";
            };
        }

        return new AmsResult(energyMeV, logRej, ratio, speedup, atomicKilled, molShattered, locked, bragg, status);
    }
}
