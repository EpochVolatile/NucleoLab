package com.nucleolab.physics.precision;

/**
 * Pure-Java Ultracold Neutron (UCN) Magnetic Bottle & Neutron Lifetime Puzzle Kernel:
 *  - UCN energy < 300 neV (v < 7.5 m/s, T < 3.5 mK) — slow enough to reflect from solid surfaces and
 *    levitate in a Halbach permanent-magnet magneto-gravitational bowl (mu_n * B ~ 60 neV/T, m*g*h ~ 102 neV/m)!
 *  - Compares the two real-world experimental methods behind the famous ~10-second (4-sigma) Neutron Lifetime Puzzle:
 *      * UCN Magnetic Bottle (UCNtau, Los Alamos): counts SURVIVING neutrons -> tau_n = 877.75 ± 0.36 s
 *      * Cold-Beam Proton Trap (NIST): counts DECAY PROTONS -> tau_n = 887.7 ± 2.2 s!
 */
public final class UltracoldNeutronSimulator {
    private UltracoldNeutronSimulator() {}

    public enum MeasurementMethod {
        MAGNETIC_BOTTLE_UCNTAU("bottle_ucntau", 877.75, 0.36),
        COLD_BEAM_PROTON_TRAP("beam_proton", 887.70, 2.20);

        public final String id;
        public final double trueTauSeconds;
        public final double sigmaSeconds;

        MeasurementMethod(String id, double trueTauSeconds, double sigmaSeconds) {
            this.id = id;
            this.trueTauSeconds = trueTauSeconds;
            this.sigmaSeconds = sigmaSeconds;
        }
    }

    public record UcnInput(
            MeasurementMethod method,
            int neutronEnergyNeV,        // 150 neV (trappable UCN!) vs 600 neV (escapes magnetic bowl!)
            boolean halbachMagneticTrap, // Eliminates material-wall upscattering losses!
            boolean solidDeuteriumSource,// 5 K Solid-D2 superthermal UCN converter
            boolean monumentalOneToOne
    ) {}

    public record UcnResult(
            double neutronVelocityMs,
            double maxJumpHeightMeters,
            double measuredTauSeconds,
            double uncertaintySeconds,
            double bottleBeamDeltaSeconds,
            boolean ucnTrappedCleanly,
            boolean puzzleDiscrepancyMeasured,
            double[] decayCurve24,       // Exponential survival / proton count curve over 0..1800 s
            String statusCode
    ) {}

    public static UcnResult evaluate(UcnInput in) {
        int eNeV = Math.clamp(in.neutronEnergyNeV(), 50, 900);
        // v = sqrt(2 E / m_n): 100 neV -> 4.37 m/s; 300 neV -> 7.58 m/s
        double velMs = 4.374 * Math.sqrt(eNeV / 100.0);
        // Gravitational height: h = E / (102.5 neV/m)
        double heightM = eNeV / 102.5;

        boolean slowEnough = eNeV <= 300;
        boolean beam=in.method()==MeasurementMethod.COLD_BEAM_PROTON_TRAP;
        boolean trapped = in.solidDeuteriumSource() && (beam || slowEnough && in.halbachMagneticTrap());
        double unc = trapped ? (in.monumentalOneToOne() ? in.method().sigmaSeconds * 0.85 : in.method().sigmaSeconds)
                : 42.0;
        double tau = trapped ? in.method().trueTauSeconds : (in.halbachMagneticTrap() ? 760.0 : 620.0);
        double delta = Math.abs(MeasurementMethod.COLD_BEAM_PROTON_TRAP.trueTauSeconds
                - MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU.trueTauSeconds); // 9.95 s!

        double[] curve = new double[24];
        for (int i = 0; i < 24; i++) {
            double tSec = i * (1800.0 / 23.0);
            double surv = Math.exp(-tSec / Math.max(200.0, tau));
            curve[i] = in.method() == MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU ? surv : (1.0 - surv);
        }

        String status;
        if (!in.solidDeuteriumSource()) {
            status = "p17_ucn_enable_5k_solid_d2_converter";
        } else if (!beam && !slowEnough) {
            status = "p17_ucn_energy_above_300nev_escapes_trap";
        } else if (!beam && !in.halbachMagneticTrap()) {
            status = "p17_ucn_material_wall_loss_enable_halbach";
        } else if (in.method() == MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU) {
            status = "p17_ucn_bottle_877_75s_locked";
        } else {
            status = "p17_ucn_beam_887_7s_10s_puzzle_confirmed";
        }

        return new UcnResult(velMs, heightM, tau, unc, delta, trapped, trapped, curve, status);
    }
}
