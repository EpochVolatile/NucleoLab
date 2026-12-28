package com.nucleolab.physics.nobel;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Mössbauer Recoilless Nuclear Resonance & Pound–Rebka Gravitational Redshift Tower Kernel (12.0.0, WP-93):
 * Uses Co-57 -> Fe-57 (14.41 keV, natural linewidth Γ = 4.67e-9 eV, Q = E/Γ ≈ 3.08e12):
 *  - Demonstrates free-atom recoil energy E_R = E_γ² / (2 M c²) = 1.95e-3 eV (>> Γ, destroying resonance!)
 *    vs solid-lattice recoilless Mössbauer emission (Lamb-Mössbauer factor f_LM ≈ 0.78).
 *  - Computes Einstein's General Relativity gravitational redshift Δf/f = g*H/c² over tower height H (m),
 *    and the compensating Doppler velocity v_comp = g*H/c (0.74 µm/s at H = 22.5 m) to restore resonance!
 */
public final class MossbauerGravitySimulator {
    private MossbauerGravitySimulator() {}

    public static final double FE57_ENERGY_EV = 14_412.5;
    public static final double FE57_NATURAL_GAMMA_EV = 4.67e-9;
    public static final double FREE_ATOM_RECOIL_EV = 1.956e-3; // E^2 / (2 * M_Fe57 * c^2)
    public static final double G_EARTH = 9.80665;
    public static final double C_LIGHT = 299_792_458.0;

    public record MossbauerInput(
            boolean hasCo57Source,
            boolean solidCrystalLattice,  // True = recoilless Mössbauer (f_LM ~0.78); False = free gas recoil fails!
            double towerHeightMeters,     // 1.0 m bench vs 19.0–22.5 m vertical Pound-Rebka tower!
            double piezoVelocityUmPerSec, // Compensating Doppler drive velocity (µm/s), optimal ≈ g*H/c * 1e6
            boolean magneticZeemanSplit,  // Shows 6-line α-Fe hyperfine sextet vs single gravity resonance dip
            boolean monumental1to1Tower
    ) {}

    public record MossbauerResult(
            double gravitationalShift1e15,  // Δf/f in units of 10^-15 (+2.46 at 22.5 m, +2.07 at 19.0 m)
            double requiredVelocityUmPerSec,// Exact v = g*H/c in µm/s (~0.62 µm/s at 19 m, ~0.74 µm/s at 22.5 m)
            double lambMossbauerFactor,
            double resonanceTransmissionDipPct,
            double[] spectrum24,            // 24-channel velocity transmission spectrum [0..1]
            boolean gravityRedshiftMeasured,
            String statusKey
    ) {}

    public static MossbauerResult evaluate(MossbauerInput in) {
        requireFinite(in.towerHeightMeters(), in.piezoVelocityUmPerSec());
        double[] spec = new double[24];
        for (int i = 0; i < 24; i++) spec[i] = 1.0;
        if (!in.hasCo57Source()) {
            return new MossbauerResult(0.0, 0.0, 0.0, 0.0, spec, false, "nobel12_mossbauer_load_co57_source");
        }
        if (!in.solidCrystalLattice()) {
            // Free-atom recoil (1.956 meV) is ~420,000x larger than natural linewidth (4.67 neV) -> ZERO resonance!
            return new MossbauerResult(0.0, 0.0, 0.0, 0.0, spec, false, "nobel12_mossbauer_free_atom_recoil_destroys_resonance");
        }
        double h = Math.clamp(in.towerHeightMeters(), 1.0, 30.0);
        double shift1e15 = (G_EARTH * h / (C_LIGHT * C_LIGHT)) * 1e15;
        double vReqUm = (G_EARTH * h / C_LIGHT) * 1e6; // µm/s
        double fLm = in.monumental1to1Tower() ? 0.82 : 0.76;

        // Build 24-bin velocity transmission curve
        if (in.magneticZeemanSplit()) {
            // Authentic 6-line α-Fe hyperfine Zeeman sextet (3:2:1:1:2:3 intensity ratio)
            int[] pos = {2, 6, 10, 13, 17, 21};
            double[] depth = {0.58, 0.38, 0.20, 0.20, 0.38, 0.58};
            for (int i = 0; i < 24; i++) {
                double dip = 0.0;
                for (int k = 0; k < 6; k++) {
                    double d = i - pos[k];
                    dip += depth[k] * fLm / (1.0 + d * d * 1.4);
                }
                spec[i] = Math.clamp(1.0 - dip, 0.15, 1.0);
            }
        } else {
            // Sharp single Lorentzian dip shifted by gravitational redshift unless compensated by piezo velocity!
            double errUm = in.piezoVelocityUmPerSec() - vReqUm;
            double centerBin = 11.5 + Math.clamp(errUm * 8.0, -8.0, 8.0);
            for (int i = 0; i < 24; i++) {
                double d = (i - centerBin) / 1.3;
                spec[i] = Math.clamp(1.0 - (0.68 * fLm) / (1.0 + d * d), 0.15, 1.0);
            }
        }

        double err = Math.abs(in.piezoVelocityUmPerSec() - vReqUm);
        double dipPct = (68.0 * fLm) / (1.0 + Math.pow(err / 0.18, 2.0));
        if (h < 15.0) {
            return new MossbauerResult(shift1e15, vReqUm, fLm, dipPct, spec, false, "nobel12_mossbauer_raise_tower_height_19m");
        }
        if (err > 0.12) {
            return new MossbauerResult(shift1e15, vReqUm, fLm, dipPct, spec, false, "nobel12_mossbauer_tune_piezo_velocity_to_gravity");
        }
        return new MossbauerResult(shift1e15, vReqUm, fLm, dipPct, spec, true,
                in.magneticZeemanSplit() ? "nobel12_mossbauer_zeeman_sextet_and_gr_locked" : "nobel12_pound_rebka_gravitational_redshift_proven");
    }
}
