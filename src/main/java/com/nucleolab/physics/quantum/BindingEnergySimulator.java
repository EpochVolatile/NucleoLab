package com.nucleolab.physics.quantum;

/**
 * Pure-Java Nuclear Binding Energy & Bethe–Weizsäcker Semi-Empirical Mass Formula (SEMF) Kernel (13.0.0, WP-100):
 *  B(A, Z) = a_V*A - a_S*A^(2/3) - a_C*Z*(Z-1)/A^(1/3) - a_A*(A - 2Z)^2/A + δ(A,Z) + ShellMagic(Z, N)
 * Explains visually & quantitatively WHY light nuclei release energy by FUSION (D+T -> He-4, +17.59 MeV),
 * heavy nuclei release energy by FISSION (U-235 -> Ba-141 + Kr-92 + 3n, ~+200 MeV),
 * and Fe-56 / Ni-62 sits at the exothermic summit (~8.79 MeV/A) — making Fe+Fe fusion ENDOTHERMIC (Supernova Iron Wall)!
 */
public final class BindingEnergySimulator {
    private BindingEnergySimulator() {}

    // Classic Bethe–Weizsäcker coefficients (MeV)
    private static final double A_V = 15.75;
    private static final double A_S = 17.80;
    private static final double A_C = 0.711;
    private static final double A_A = 23.70;
    private static final double A_P = 11.18;
    private static final int[] MAGIC = {2, 8, 20, 28, 50, 82, 126};

    public enum ReactionChannel {
        DT_FUSION("dt_fusion", 2, 1, 3, 1, 17.59, true),
        HE3_FUSION("dhe3_fusion", 2, 1, 3, 2, 18.35, true),
        U235_FISSION("u235_fission", 235, 92, 1, 0, 202.5, true),
        IRON_WALL_FUSION("iron_wall", 56, 26, 56, 26, -68.4, false); // Endothermic Fe-56 + Fe-56 -> Supernova core collapse!

        public final String id;
        public final int a1, z1, a2, z2;
        public final double qValueMeV;
        public final boolean exothermic;

        ReactionChannel(String id, int a1, int z1, int a2, int z2, double qValueMeV, boolean exothermic) {
            this.id = id;
            this.a1 = a1;
            this.z1 = z1;
            this.a2 = a2;
            this.z2 = z2;
            this.qValueMeV = qValueMeV;
            this.exothermic = exothermic;
        }
    }

    public record BindingResult(
            ReactionChannel channel,
            double bindingPerNucleonMeV,
            double qValueMeV,
            double massDefectMilliU, // Δm = Q / 931.494 MeV/u (in milli-atomic-mass-units!)
            boolean exothermic,
            double[] baCurve32,      // 32 points of B/A (MeV) from A=4 to A=238 along the beta-stability valley!
            String statusKey
    ) {}

    /** Computes Bethe–Weizsäcker B/A (MeV/nucleon) with shell magic stabilization. */
    public static double bindingPerNucleon(int a, int z) {
        if (a <= 1) return 0.0;
        if (a == 2 && z == 1) return 1.112;
        if (a == 3 && z == 1) return 2.827;
        if (a == 4 && z == 2) return 7.074; // Doubly magic He-4 jump!
        int n = a - z;
        double a13 = Math.cbrt(a);
        double vol = A_V * a;
        double surf = A_S * a13 * a13;
        double coul = A_C * z * (z - 1.0) / a13;
        double asym = A_A * Math.pow(a - 2.0 * z, 2.0) / a;
        double pair = 0.0;
        if ((z & 1) == 0 && (n & 1) == 0) pair = A_P / Math.sqrt(a);
        else if ((z & 1) == 1 && (n & 1) == 1) pair = -A_P / Math.sqrt(a);
        double shell = (isMagic(z) ? 2.4 : 0.0) + (isMagic(n) ? 2.4 : 0.0);
        return Math.max(0.0, (vol - surf - coul - asym + pair + shell) / a);
    }

    public static boolean isMagic(int num) {
        for (int m : MAGIC) if (m == num) return true;
        return false;
    }

    public static BindingResult evaluate(ReactionChannel ch) {
        double[] curve = new double[32];
        for (int i = 0; i < 32; i++) {
            int a = 4 + (int) Math.round(i * (234.0 / 31.0));
            // Valley of beta stability: Z ≈ A / (2 + 0.015 * A^(2/3))
            int z = Math.max(1, (int) Math.round(a / (2.0 + 0.015 * Math.pow(a, 2.0 / 3.0))));
            curve[i] = bindingPerNucleon(a, z);
        }
        double ba = bindingPerNucleon(ch.a1, ch.z1);
        double dmMilliU = (ch.qValueMeV / 931.494102) * 1000.0;
        String key = switch (ch) {
            case DT_FUSION -> "q13_semf_dt_fusion_17mev_to_he4";
            case HE3_FUSION -> "q13_semf_dhe3_fusion_aneutronic";
            case U235_FISSION -> "q13_semf_u235_fission_200mev_climb";
            case IRON_WALL_FUSION -> "q13_semf_iron_wall_endothermic_supernova";
        };
        return new BindingResult(ch, ba, ch.qValueMeV, dmMilliU, ch.exothermic, curve, key);
    }
}
