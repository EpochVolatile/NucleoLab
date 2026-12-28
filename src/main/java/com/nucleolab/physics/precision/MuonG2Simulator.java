package com.nucleolab.physics.precision;

/**
 * Pure-Java Fermilab / BNL Muon (g - 2) Magic-Momentum Storage Ring Physics Kernel:
 *  - Relativistic anomalous spin precession in B + E fields:
 *      omega_a = -(e/m) [ a_mu * B - (a_mu - 1/(gamma^2 - 1)) * (beta x E)/c ]
 *  - At the famous "Magic Momentum" p = 3.094 GeV/c (gamma = 29.3036), the bracket (a_mu - 1/(gamma^2 - 1)) = 0 EXACTLY!
 *    So electrostatic focusing quadrupoles DO NOT perturb muon spin precession!
 *  - Relativistic time dilation stretches muon lifetime from 2.197 us to gamma * tau = 64.4 us,
 *    producing the iconic modulated exponential "Wiggle Plot" measuring a_mu = 0.00116592059!
 */
public final class MuonG2Simulator {
    private static final double A_MU_EXP = 0.00116592059;
    private static final double MAGIC_MOMENTUM_MEV = 3094.0;
    private static final double MUON_MASS_MEV = 105.658;
    private static final double REST_LIFETIME_US = 2.197;

    private MuonG2Simulator() {}

    public record G2Input(
            int momentumMeV,        // 3094 MeV/c (Magic Momentum!) vs 2000 MeV/c (E-field sys error!)
            boolean nmrFieldShimmed,// 1.45 T superconducting magnet shimmed to <0.1 ppm via NMR trolley!
            boolean kickerPulsed,   // Fast inflector + magnetic kicker injecting polarized mu+ into ring
            boolean monumentalOneToOne
    ) {}

    public record G2Result(
            double lorentzGamma,
            double dilatedLifetimeUs,
            double eFieldSystematicsPpm, // ~0.0 ppm at Magic Momentum 3094 MeV/c; >350 ppm off-magic!
            double measuredAMuTimes1e6,  // ~1165.9206 (x10^-6)
            double precisionPpm,
            boolean magicMomentumLocked,
            boolean wiggleFitConverged,
            double[] wigglePlot24,       // Iconic decaying cosine oscillation N(t) = exp(-t/64.4us)*(1 + 0.4*cos(w_a t))!
            String statusCode
    ) {}

    public static G2Result evaluate(G2Input in) {
        int pMeV = Math.clamp(in.momentumMeV(), 1000, 5000);
        double gamma = Math.hypot(pMeV, MUON_MASS_MEV) / MUON_MASS_MEV;
        double tauUs = gamma * REST_LIFETIME_US;

        // Exact magic-gamma cancelation term: |a_mu - 1/(gamma^2 - 1)|
        double magicResid = Math.abs(A_MU_EXP - 1.0 / (gamma * gamma - 1.0));
        double eSysPpm = (magicResid / A_MU_EXP) * 420.0;
        boolean magicLocked = Math.abs(pMeV - MAGIC_MOMENTUM_MEV) <= 40;
        boolean converged = in.kickerPulsed() && in.nmrFieldShimmed() && magicLocked;

        double precPpm = converged ? (in.monumentalOneToOne() ? 0.20 : 0.46) : (eSysPpm + 18.0);
        double aMuE6 = (A_MU_EXP * 1e6) + (converged ? 0.0 : (eSysPpm * 0.001));

        double[] wiggle = new double[24];
        for (int i = 0; i < 24; i++) {
            double tUs = i * 9.0; // 0..207 us (~3.2 dilated lifetimes, ~47 spin precession cycles -> sampled cleanly)
            double env = Math.exp(-tUs / Math.max(15.0, tauUs));
            double osc = in.kickerPulsed() ? (0.55 + 0.42 * Math.cos(i * 1.18)) : 0.15;
            wiggle[i] = Math.clamp(env * osc + 0.03, 0.02, 1.0);
        }

        String status;
        if (!in.kickerPulsed()) {
            status = "p17_g2_fire_magnetic_kicker_to_store_muons";
        } else if (!in.nmrFieldShimmed()) {
            status = "p17_g2_shim_1_45t_magnet_with_nmr_trolley";
        } else if (!magicLocked) {
            status = "p17_g2_tune_magic_momentum_3094_mev";
        } else {
            status = "p17_g2_magic_wiggle_0_20ppm_locked";
        }

        return new G2Result(gamma, tauUs, eSysPpm, aMuE6, precPpm, magicLocked, converged, wiggle, status);
    }
}
