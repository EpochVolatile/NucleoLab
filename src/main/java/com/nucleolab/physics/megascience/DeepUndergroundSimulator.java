package com.nucleolab.physics.megascience;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Deep Underground Low-Background Physics Kernel (CJPL Jinping / JUNO Jiangmen / PandaX-4T):
 *  1. Rock Overburden Muon Attenuation (2400 m rock suppresses cosmic muons by >10^6x!).
 *  2. JUNO 20-kt Liquid Scintillator Neutrino Sphere: 3-flavor reactor anti-neutrino oscillation
 *     P(nu_e -> nu_e) over 53 km baseline + Inverse Beta Decay (IBD) prompt e+ & delayed Gd-157 capture!
 *  3. PandaX / XENONnT Dual-Phase Liquid Xenon-136 TPC: log10(S2/S1) WIMP Nuclear Recoil vs ER rejection!
 */
public final class DeepUndergroundSimulator {
    private DeepUndergroundSimulator() {}

    public record JunoInput(
            double overburdenMetersRock,
            double reactorBaselineKm,
            double neutrinoEnergyMeV,
            boolean gd157DopedScintillator,
            boolean liquidScintillatorFilled
    ) {}

    public record JunoResult(
            double cosmicMuonRateHzM2,
            double survivalProbabilityPee,
            double ibdCoincidenceRatePerDay,
            double energyResolutionAt1MeVPct,
            boolean oscillationMeasured,
            String statusCode
    ) {}

    public record PandaXInput(
            double overburdenMetersRock,
            boolean liquidXenon136Filled,
            boolean dualPhaseElectricFieldOn,
            boolean testWimpNuclearRecoil
    ) {}

    public record PandaXResult(
            double cosmicMuonRateHzM2,
            double s1PromptPhotons,
            double s2ElectroluminescencePhotons,
            double log10S2OverS1,
            boolean nuclearRecoilSeparated,
            String statusCode
    ) {}

    public static double muonRateHzM2(double rockMeters) {
        requireFinite(rockMeters);
        double depth = Math.max(0.0, Math.min(3000.0, rockMeters));
        // Surface ~180 mu/(m^2 s), dropping exponentially (~e^-depth/175 m) to <2e-4 at 2400 m Jinping!
        return 180.0 * Math.exp(-depth / 175.0);
    }

    public static JunoResult evaluateJuno(JunoInput in) {
        requireFinite(in.overburdenMetersRock(), in.reactorBaselineKm(), in.neutrinoEnergyMeV());
        double mu = muonRateHzM2(in.overburdenMetersRock());
        if (!in.liquidScintillatorFilled()) {
            return new JunoResult(mu, 1.0, 0.0, 15.0, false, "juno_empty_20kt_acrylic_sphere");
        }
        if (in.overburdenMetersRock() < 500.0) {
            return new JunoResult(mu, 1.0, 0.0, 3.0, false, "underground_too_shallow_cosmic_muon_flood");
        }
        double L = Math.max(1.0, Math.min(200.0, in.reactorBaselineKm()));
        double E = Math.max(1.81, Math.min(10.0, in.neutrinoEnergyMeV())); // IBD threshold 1.806 MeV
        // Standard PDG 3-flavor survival probability:
        double sin2_2t13 = 0.085;
        double sin2_2t12 = 0.851;
        double cos4_t13 = Math.pow(1.0 - 0.022, 2.0);
        double d31 = 1.267 * 2.51e-3 * L * 1000.0 / E;
        double d21 = 1.267 * 7.53e-5 * L * 1000.0 / E;
        double pee = 1.0 - sin2_2t13 * Math.pow(Math.sin(d31), 2.0)
                - cos4_t13 * sin2_2t12 * Math.pow(Math.sin(d21), 2.0);
        double ibdDay = (in.gd157DopedScintillator() ? 64.0 : 48.0) * Math.pow(53.0 / Math.max(10.0, L), 2.0) * pee;
        boolean ok = in.gd157DopedScintillator() && L >= 35.0 && L <= 70.0;
        String status = !in.gd157DopedScintillator() ? "juno_add_gd157_for_delayed_neutron_tag"
                : !ok ? "juno_set_53km_oscillation_minimum"
                : "juno_reactor_neutrino_oscillation_locked";
        return new JunoResult(mu, pee, ibdDay, 3.0, ok, status);
    }

    public static PandaXResult evaluatePandaX(PandaXInput in) {
        requireFinite(in.overburdenMetersRock());
        double mu = muonRateHzM2(in.overburdenMetersRock());
        if (!in.liquidXenon136Filled()) {
            return new PandaXResult(mu, 0, 0, 0, false, "pandax_fill_liquid_xe136_tpc");
        }
        if (in.overburdenMetersRock() < 1200.0) {
            return new PandaXResult(mu, 50, 2000, 1.6, false, "underground_too_shallow_cosmic_muon_flood");
        }
        if (!in.dualPhaseElectricFieldOn()) {
            return new PandaXResult(mu, 40, 0, 0, false, "pandax_drift_extraction_field_off");
        }
        // Nuclear Recoil (WIMP): compact dense track -> stronger recombination -> LOW S2/S1 (~18)
        // Electronic Recoil (gamma/beta BG): sparse track -> HIGH S2/S1 (~190) -> >99.5% rejection!
        double s1 = 42.0;
        double s2 = in.testWimpNuclearRecoil() ? 760.0 : 8100.0;
        double logRatio = Math.log10(s2 / s1);
        boolean nrOk = in.testWimpNuclearRecoil() && logRatio < 1.5;
        return new PandaXResult(mu, s1, s2, logRatio, nrOk,
                nrOk ? "pandax_wimp_nr_band_separated" : "pandax_electronic_recoil_background_rejected");
    }
}
