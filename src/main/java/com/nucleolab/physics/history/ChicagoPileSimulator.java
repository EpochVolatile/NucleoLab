package com.nucleolab.physics.history;

/**
 * Pure-Java Chicago Pile-1 (CP-1, December 2, 1942 — Enrico Fermi, Leo Szilard, University of Chicago Stagg Field):
 *  - Four-factor + non-leakage criticality: k_eff = eta * eps * p * f * P_NL
 *  - Demonstrates WHY boron-contaminated graphite (sigma_a = 15 mb) kills f and traps k_eff < 0.95,
 *    while Szilard/Fermi ultra-pure AGOT graphite (sigma_a = 4.5 mb) reaches k_eff = 1.0006!
 *  - Models gradual Cadmium Vernier/Zip Rod withdrawal (0..320 cm), delayed-neutron calm 60-second doubling period
 *    (beta_eff = 0.0065), and Norman Hilberry's legendary SCRAM Rope ("Safety Control Rod Axe Man")!
 */
public final class ChicagoPileSimulator {
    private static final double BETA_EFF = 0.0065;
    private static final double MEAN_DELAYED_TIME_S = 12.8;

    private ChicagoPileSimulator() {}

    public enum GraphitePurity {
        BORON_CONTAMINATED("boron_impure", 15.0, 0.855),
        AGOT_ULTRA_PURE("agot_pure", 4.5, 0.916);

        public final String id;
        public final double absorptionMb;
        public final double thermalUtilizationF;

        GraphitePurity(String id, double absorptionMb, double thermalUtilizationF) {
            this.id = id;
            this.absorptionMb = absorptionMb;
            this.thermalUtilizationF = thermalUtilizationF;
        }
    }

    public record Cp1Input(
            GraphitePurity graphite,
            int cadmiumRodWithdrawnCm, // 0 cm (fully inserted) .. 320 cm (withdrawn)
            boolean scramRopeCut,      // Norman Hilberry cuts the SCRAM axe rope -> instant gravity drop!
            boolean monumentalOneToOne
    ) {}

    public record Cp1Result(
            double kInf,
            double kEff,
            double reactivityPcm,
            double reactorPeriodSeconds,
            double thermalPowerWatts,  // CP-1 historic first run reached 0.5 W (later 200 W)!
            boolean selfSustainingCritical,
            boolean delayedNeutronSafe,
            boolean scramTripped,
            double[] bf3StripChart24,  // Historic BF3 neutron counter logarithmic strip chart!
            String statusCode
    ) {}

    public static Cp1Result evaluate(Cp1Input in) {
        int rodCm = in.scramRopeCut() ? 0 : Math.clamp(in.cadmiumRodWithdrawnCm(), 0, 320);

        // Four factors for natural U / UO2 heterogeneous graphite lattice (Fermi's Stagg Field ellipsoid)
        double eta = 1.318;
        double eps = 1.032;
        double p = 0.869;
        double f = in.graphite().thermalUtilizationF;
        double kInf = eta * eps * p * f; // Boron impure: ~1.010; AGOT ultra-pure: ~1.082!

        // Geometric non-leakage probability P_NL for 57-layer oblate spheroid (real CP-1 k_eff ~ 1.0006, strictly delayed-neutron!)
        double pNl = in.monumentalOneToOne() ? 0.9252 : 0.9246;
        // Cadmium rod worth: -0.052 when fully inserted (0 cm), 0.0 when withdrawn to 320 cm
        double rodWorth = -0.052 * Math.pow(1.0 - rodCm / 320.0, 1.35);
        double kEff = Math.max(0.82, kInf * pNl + rodWorth);

        double rho = (kEff - 1.0) / kEff;
        double rhoPcm = rho * 100_000.0;

        boolean critical = !in.scramRopeCut() && kEff >= 1.0002;
        boolean delayedSafe = rho < BETA_EFF; // Stays strictly below prompt-critical!

        double periodS;
        if (Math.abs(rho) < 1e-6) {
            periodS = 9999.0;
        } else if (rho > 0.0) {
            // Inhour approximation in delayed-neutron regime: T ~ ((beta - rho) * tau_d) / rho
            periodS = delayedSafe ? Math.max(2.0, ((BETA_EFF - rho) * MEAN_DELAYED_TIME_S) / rho) : 0.05;
        } else {
            periodS = -80.0;
        }

        double powerW = in.scramRopeCut() ? 0.001
                : (critical ? Math.min(200.0, 0.5 * Math.exp(Math.min(6.0, rhoPcm / 35.0)))
                : Math.max(0.005, 0.08 / Math.max(0.02, 1.0 - kEff)));

        double[] chart = new double[24];
        for (int i = 0; i < 24; i++) {
            double t = i / 23.0;
            if (in.scramRopeCut()) {
                chart[i] = i < 12 ? 0.45 + 0.03 * i : Math.max(0.04, 0.78 * Math.exp(-(i - 12) * 0.45));
            } else if (critical) {
                // Iconic Fermi exponential rising trace across the strip chart!
                chart[i] = Math.min(1.0, 0.08 * Math.exp(t * 2.45));
            } else {
                // Subcritical plateau (asymptotically flattens!)
                double level = Math.min(0.65, 0.06 + (kEff - 0.85) * 3.5);
                chart[i] = level * (1.0 - Math.exp(-t * 4.5));
            }
        }

        String status;
        if (in.scramRopeCut()) {
            status = "h16_cp1_scram_axe_rope_dropped_rod";
        } else if (in.graphite() == GraphitePurity.BORON_CONTAMINATED) {
            status = "h16_cp1_boron_graphite_poisoned_subcritical";
        } else if (!critical) {
            status = "h16_cp1_withdraw_cadmium_rod_to_critical";
        } else {
            status = "h16_cp1_dec2_1942_first_chain_reaction";
        }

        return new Cp1Result(kInf, kEff, rhoPcm, periodS, powerW, critical, delayedSafe, in.scramRopeCut(), chart, status);
    }
}
