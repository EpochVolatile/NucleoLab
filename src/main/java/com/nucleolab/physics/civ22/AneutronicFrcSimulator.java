package com.nucleolab.physics.civ22;

/**
 * Pure-Java 1:1 Aneutronic D-He3 / p-B11 Field-Reversed Configuration (FRC) & Direct Converter Simulator (22.0.0):
 *  - Contrasts conventional D-T (15 keV, 80% energy in 14.1 MeV neutrons -> 35% steam cycle) against:
 *    * D + He-3 -> He-4 (3.6 MeV) + p (14.7 MeV): 60 keV, ~95.8% charged-particle energy (<5% D-D side neutrons),
 *      compatible with direct inductive / electrostatic energy conversion (~68% electrical efficiency!).
 *    * p + B-11 -> 3 He-4 (8.7 MeV): 180 keV, <0.1% neutrons (virtually zero vessel activation),
 *      but faces the severe Bremsstrahlung radiative wall (P_brem proportional to Z_eff^2 * sqrt(Te))
 *      requiring hot-ion / cool-electron (Ti >> Te) non-thermal decoupling!
 */
public final class AneutronicFrcSimulator {
    public enum AneutronicFuel {
        DT_BASELINE("dt", 15.0, 80.0, 1.00, 17.6),
        D_HE3_FRC("d_he3", 60.0, 4.2, 1.40, 18.3),
        P_B11_FRC("p_b11", 180.0, 0.08, 2.60, 8.7);

        public final String id;
        public final double optimalTiKev;
        public final double neutronEnergyPct;
        public final double zEff;
        public final double qValueMev;

        AneutronicFuel(String id, double optimalTiKev, double neutronEnergyPct, double zEff, double qValueMev) {
            this.id = id;
            this.optimalTiKev = optimalTiKev;
            this.neutronEnergyPct = neutronEnergyPct;
            this.zEff = zEff;
            this.qValueMev = qValueMev;
        }
    }

    public record FrcInput(
            AneutronicFuel fuel,
            boolean highBetaFrcMerge,
            boolean directElectrostaticConverter,
            boolean hotIonDecoupling,
            boolean monumentalScale
    ) {}

    public record FrcResult(
            double plasmaBeta,
            double neutronFractionPct,
            double electricEfficiencyPct,
            double fusionToBremRatio,
            boolean cleanDirectNetGain,
            String statusCode,
            double[] fusionVsBrem20
    ) {}

    private AneutronicFrcSimulator() {}

    public static FrcResult evaluate(FrcInput in) {
        AneutronicFuel fuel = in.fuel() != null ? in.fuel() : AneutronicFuel.D_HE3_FRC;
        double beta = in.highBetaFrcMerge() ? (in.monumentalScale() ? 0.88 : 0.82) : 0.08;
        double[] curve = new double[20];

        if (!in.highBetaFrcMerge()) {
            for (int i = 0; i < 20; i++) curve[i] = 0.08;
            return new FrcResult(beta, fuel.neutronEnergyPct, 0.0, 0.12, false, "low_beta_loss", curve);
        }

        // Compute realistic Fusion / Bremsstrahlung power ratio (P_brem scales strongly with Z_eff^2 * sqrt(Te))
        double teRatio = in.hotIonDecoupling() ? 0.42 : 1.0;
        double baseRatio = switch (fuel) {
            case DT_BASELINE -> 42.0;
            case D_HE3_FRC -> 2.85 / Math.sqrt(teRatio);
            case P_B11_FRC -> (in.hotIonDecoupling() ? 1.48 : 0.62);
        };
        if (in.monumentalScale()) baseRatio *= 1.12;

        double chargedFrac = Math.max(0.0, 1.0 - fuel.neutronEnergyPct / 100.0);
        double effPct = in.directElectrostaticConverter()
                ? (chargedFrac * 69.0 + (1.0 - chargedFrac) * 34.0)
                : 35.0;

        boolean bremWall = fuel == AneutronicFuel.P_B11_FRC && !in.hotIonDecoupling();
        boolean cleanGain = !bremWall && fuel != AneutronicFuel.DT_BASELINE
                && in.directElectrostaticConverter() && baseRatio >= 1.25;

        String status;
        if (bremWall) status = "bremsstrahlung_wall";
        else if (fuel == AneutronicFuel.DT_BASELINE) status = "dt_neutron_steam_only";
        else if (!in.directElectrostaticConverter()) status = "steam_limited_no_direct";
        else if (fuel == AneutronicFuel.P_B11_FRC) status = "pb11_aneutronic_lock";
        else status = "dhe3_direct_recovery";

        // 20-point reactivity / Bremsstrahlung margin across 10..200 keV ion temperature
        for (int i = 0; i < 20; i++) {
            double tKev = 10.0 + i * 10.0;
            double sigma = Math.exp(-Math.pow((Math.log(tKev) - Math.log(fuel.optimalTiKev)) / 0.68, 2.0));
            double bremPenalty = Math.min(0.65, 0.075 * fuel.zEff * fuel.zEff * Math.sqrt(tKev * teRatio / 60.0));
            double val = Math.max(0.04, Math.min(1.0, sigma - bremPenalty * 0.55 + (cleanGain ? 0.14 : 0.0)));
            curve[i] = val;
        }
        return new FrcResult(beta, fuel.neutronEnergyPct, effPct, baseRatio, cleanGain, status, curve);
    }
}
