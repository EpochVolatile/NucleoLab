package com.nucleolab.physics.megascience;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java Spallation Neutron Source Kernel (CSNS China Spallation Neutron Source / SNS / ESS):
 *  - Pulsed 1.6 GeV LINAC+RCS protons shatter a Tungsten (W) target yielding ~28 neutrons/proton
 *    with ZERO chain-reaction fission (k_eff = 0, intrinsically subcritical!).
 *  - 20 K Liquid-Hydrogen cryogenic moderator + Time-of-Flight (TOF) Bragg diffraction lambda = h*t/(m_n*L).
 */
public final class SpallationSourceSimulator {
    private SpallationSourceSimulator() {}

    public record SpallationInput(
            double protonEnergyGeV,
            double beamPowerKw,
            boolean tungstenTargetMounted,
            boolean liquidH2Moderator20K,
            double flightPathMeters
    ) {}

    public record SpallationResult(
            double neutronsPerProton,
            double totalNeutronsPerSec,
            double peakTofWavelengthAngstrom,
            double resolvedLatticeSpacingAngstrom,
            double keffAlwaysZero,
            boolean tofDiffractionLocked,
            String statusCode
    ) {}

    /** TOF in microseconds, lambda in angstroms. Timing contribution only. */
    public static double flightUs(double metres, double angstrom) {
        if (!(metres>0 && angstrom>0))return 0;
        double t=1_000_000 * metres * angstrom / 3956.0339;
        return Double.isFinite(t)?t:0;
    }

    public static double fractionalWidth(double metres,double angstrom,double pulseUs) {
        double t=flightUs(metres,angstrom);
        if(t==0 || !(pulseUs>=0))return 0;
        double width=pulseUs/t;
        return Double.isFinite(width)?width:0;
    }

    public static SpallationResult evaluate(SpallationInput in) {
        requireFinite(in.protonEnergyGeV(), in.beamPowerKw(), in.flightPathMeters());
        if (!in.tungstenTargetMounted()) {
            return new SpallationResult(0, 0, 0, 0, 0.0, false, "csns_missing_tungsten_target");
        }
        double eGeV = Math.max(0.4, Math.min(3.0, in.protonEnergyGeV()));
        double powerKw = Math.max(10.0, Math.min(2000.0, in.beamPowerKw()));
        // Empirical spallation yield on heavy Tungsten target: ~20 * (E_GeV - 0.12) neutrons/proton
        double nPerP = Math.max(4.0, 20.5 * (eGeV - 0.12));
        double protonsPerSec = (powerKw * 1000.0) / (eGeV * 1.602e-10);
        double totalN = protonsPerSec * nPerP;
        double lambdaA = in.liquidH2Moderator20K() ? 3.85 : 0.42; // 20 K cold neutrons ~3.85 A vs unmoderated fast!
        double dSpacingA = lambdaA / (2.0 * Math.sin(Math.toRadians(45.0))); // 90 deg detector bank (theta=45)
        boolean ok = in.liquidH2Moderator20K() && eGeV >= 1.0 && in.flightPathMeters() >= 15.0;
        String status = !in.liquidH2Moderator20K() ? "csns_warm_unmoderated_fast_neutrons"
                : eGeV < 1.0 ? "csns_raise_rcs_energy_1_6gev"
                : in.flightPathMeters()<15 ? "csns_short_path" : "csns_spallation_tof_diffraction_locked";
        return new SpallationResult(nPerP, totalN, lambdaA, dSpacingA, 0.0, ok, status);
    }
}
