package com.nucleolab.physics.quantumbio;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java 3.0 Tesla Superconducting Nuclear Magnetic Resonance (MRI / NMR) Simulator (21.0.0):
 *  - Demonstrates the #1 NON-IONIZING application of nuclear physics in medicine (zero radiation dose!):
 *    * Proton (1H) Larmor precession frequency: f_0 = gamma_H * B_0, with gamma_H = 42.5775 MHz/T
 *      (1.5 T -> 63.87 MHz; 3.0 T -> 127.73 MHz; 7.0 T research -> 298.04 MHz).
 *    * T1 (spin-lattice longitudinal recovery) and T2 (spin-spin transverse dephasing) tissue contrast:
 *        - T1-weighted (short TR=500 ms, short TE=15 ms): White matter bright, CSF water dark!
 *        - T2-weighted (long TR=3500 ms, long TE=100 ms): Fluid/CSF & edema lesions glow bright!
 *    * Real MRI safety physics:
 *        - Superconducting NbTi magnet requires 4.2 K liquid helium bath (quench vents He gas!).
 *        - 5-Gauss (0.5 mT) exclusion zone prevents ferromagnetic steel cylinders from turning into
 *          lethal missiles pulled into the 3.0 T bore!
 *        - RF Faraday cage room shields external MHz radio noise that would destroy microvolt FID signals.
 */
public final class NuclearMriSimulator {
    private NuclearMriSimulator() {}

    public static final double PROTON_GYROMAGNETIC_MHZ_PER_T = 42.577478518;

    public enum PulseSequence {
        T1_WEIGHTED("t1_weighted", 500.0, 15.0),
        T2_WEIGHTED("t2_weighted", 3500.0, 100.0),
        PROTON_DENSITY("proton_density", 3000.0, 12.0);

        public final String id;
        public final double trMs;
        public final double teMs;

        PulseSequence(String id, double trMs, double teMs) {
            this.id = id;
            this.trMs = trMs;
            this.teMs = teMs;
        }
    }

    public record MriInput(
            PulseSequence sequence,
            double fieldTesla,         // 1.5, 3.0, or 7.0 T
            boolean liquidHe4KOn,
            boolean rfFaradayCageClosed,
            boolean ferromagneticClear,
            boolean monumentalScale
    ) {}

    public record MriResult(
            double larmorFreqMHz,
            double snr,
            double whiteMatterSignal,
            double csfFluidSignal,
            double ionizingDoseUSv, // ALWAYS 0.00 uSv!
            boolean scanDiagnostic,
            String statusCode,
            double[] fidEchoCurve20
    ) {}

    public static MriResult evaluate(MriInput in) {
        requireFinite(in.fieldTesla());
        double b0 = Math.clamp(in.fieldTesla(), 0.5, 9.4);
        double freqMHz = in.liquidHe4KOn() ? PROTON_GYROMAGNETIC_MHZ_PER_T * b0 : 0.0;
        double tr = in.sequence().trMs;
        double te = in.sequence().teMs;

        // Realistic 3 T brain relaxation constants (ms):
        // White matter: T1 = 830 ms, T2 = 80 ms; CSF water: T1 = 4100 ms, T2 = 1600 ms
        double wmSig = (1.0 - Math.exp(-tr / 830.0)) * Math.exp(-te / 80.0);
        double csfSig = (1.0 - Math.exp(-tr / 4100.0)) * Math.exp(-te / 1600.0);

        double baseSnr = in.liquidHe4KOn() ? (b0 * 28.0 * (in.monumentalScale() ? 1.25 : 1.0)) : 0.0;
        if (!in.rfFaradayCageClosed()) baseSnr *= 0.08; // External RF radio noise buries uV NMR echo!
        if (!in.ferromagneticClear()) baseSnr = 0.0;      // Emergency magnet quench & missile hazard!

        // 20-step Free Induction Decay (FID) + Spin-Echo envelope (0..200 ms)
        double[] curve = new double[20];
        double refT2 = in.sequence() == PulseSequence.T2_WEIGHTED ? 160.0 : 65.0;
        for (int i = 0; i < 20; i++) {
            double tMs = i * 10.0;
            double env = Math.exp(-tMs / refT2);
            double echo = 0.55 * Math.exp(-Math.pow((tMs - 110.0) / 22.0, 2.0));
            double noise = in.rfFaradayCageClosed() ? 0.0 : (0.35 * Math.abs(Math.sin(i * 2.1)));
            double val = (in.liquidHe4KOn() && in.ferromagneticClear()) ? (env * 0.65 + echo + noise) : 0.05;
            curve[i] = Math.clamp(val, 0.04, 1.0);
        }

        boolean ok = in.liquidHe4KOn() && in.rfFaradayCageClosed() && in.ferromagneticClear() && baseSnr >= 40.0;
        String status;
        if (!in.ferromagneticClear()) status = "ferromagnetic_missile_hazard";
        else if (!in.liquidHe4KOn()) status = "magnet_quenched_no_lhe";
        else if (!in.rfFaradayCageClosed()) status = "rf_cage_interference";
        else if (in.sequence() == PulseSequence.T2_WEIGHTED) status = "mri_t2_fluid_contrast_ok";
        else status = "mri_zero_dose_diagnostic";

        return new MriResult(freqMHz, baseSnr, wmSig, csfSig, 0.0, ok, status, curve);
    }
}
