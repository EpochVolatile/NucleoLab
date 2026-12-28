package com.nucleolab.physics.fusionlab;

import static com.nucleolab.physics.Quantities.requireFinite;

/**
 * Pure-Java pulsed physics models for Inertial Confinement Fusion (ICF) experimental shots:
 * 1. Laser ICF (NIF / SG-III 神光 / LMJ): indirect gold Hohlraum vs direct drive, explicitly
 *    contrasting scientific target gain Q_target = E_fus / E_laser (> 1.0 milestone!) against
 *    overall wall-plug gain Q_wall = E_fus / E_wall (~0.005–0.015 due to laser capacitor losses).
 * 2. Z-Pinch Electromagnetic Pulsed Power (Sandia Z / Chinese electromagnetic drive):
 *    20–26 MA nanosecond current pulse generating intense azimuthal pinch pressure
 *    P_B = B_theta^2 / (2 * mu_0) proportional to I^2 / r^2.
 */
public final class IcfPulseSimulator {
    private static final double MU_0 = 4.0 * Math.PI * 1e-7;

    private IcfPulseSimulator() {}

    public enum LaserDriveMode {
        INDIRECT_HOHLRAUM("indirect_hohlraum", 0.94, 1.00),
        DIRECT_DRIVE("direct_drive", 0.72, 1.18);

        public final String id;
        public final double symmetryFactor;
        public final double couplingFactor;

        LaserDriveMode(String id, double symmetryFactor, double couplingFactor) {
            this.id = id;
            this.symmetryFactor = symmetryFactor;
            this.couplingFactor = couplingFactor;
        }
    }

    public record LaserShotResult(
            double laserEnergyMJ,
            double wallEnergyMJ,
            double fusionYieldMJ,
            double qTarget,
            double qWall,
            double implosionSymmetry,
            double peakPressureGBar,
            boolean targetIgnitionAchieved
    ) {}

    public record ZPinchShotResult(
            double peakCurrentMA,
            double pinchRadiusMm,
            double magneticFieldTesla,
            double pinchPressureMBar,
            double xrayYieldMJ,
            double fusionYieldMJ,
            double qWall
    ) {}

    /**
     * Simulates a single high-energy Laser ICF shot (NIF / SG-III / LMJ scale).
     * At 2.05 MJ indirect Hohlraum drive with 16+ beamlines and DT cryogenic capsule,
     * reproduces NIF's Dec 2022 scientific target gain milestone (Q_target ~ 1.54, Q_wall ~ 0.01).
     */
    public static LaserShotResult fireLaserShot(double laserEnergyMJ, int beamlineCount,
                                                LaserDriveMode mode, FusionPlasmaFuel fuel) {
        requireFinite(laserEnergyMJ);
        double energy = Math.max(0.1, Math.min(4.0, laserEnergyMJ));
        int beams = Math.max(2, Math.min(24, beamlineCount));
        double beamSymmetry = Math.min(1.0, 0.55 + 0.45 * (beams / 16.0));
        double symmetry = beamSymmetry * mode.symmetryFactor;

        // Laser wall-plug conversion efficiency (~0.65% for flashlamp-pumped glass lasers like NIF)
        double wallEfficiency = 0.0065;
        double wallEnergyMJ = energy / wallEfficiency;

        double fuelFactor = switch (fuel) {
            case DT -> 1.0;
            case DD -> 0.06;
            case D_HE3 -> 0.14;
        };
        // Thresholded ignition curve: steep alpha self-heating cliff around ~1.8 MJ with high symmetry
        double drive = energy * mode.couplingFactor * Math.pow(symmetry, 2.2);
        double ignitionBoost = 1.0 / (1.0 + StrictMath.exp(-5.5 * (drive - 1.42)));
        double baseYield = energy * (0.16 + 1.72 * ignitionBoost) * fuelFactor;
        double fusionYieldMJ = Math.max(0.0, baseYield * Math.pow(symmetry, 1.5));

        double qTarget = fusionYieldMJ / energy;
        double qWall = fusionYieldMJ / wallEnergyMJ;
        double peakPressureGBar = 140.0 * drive * (0.5 + 0.7 * ignitionBoost);
        return new LaserShotResult(energy, wallEnergyMJ, fusionYieldMJ, qTarget, qWall,
                symmetry, peakPressureGBar, qTarget >= 1.0);
    }

    /**
     * Simulates a single Z-Pinch pulsed-power electromagnetic implosion shot (Sandia Z scale).
     * Azimuthal field B_theta = mu_0 * I / (2 * pi * r) yields magnetic pinch pressure
     * P_B = B_theta^2 / (2 * mu_0) = mu_0 * I^2 / (8 * pi^2 * r^2).
     */
    public static ZPinchShotResult fireZPinchShot(double peakCurrentMA, double pinchRadiusMm,
                                                  FusionPlasmaFuel fuel) {
        requireFinite(peakCurrentMA, pinchRadiusMm);
        double currentMA = Math.max(2.0, Math.min(30.0, peakCurrentMA));
        double radiusMm = Math.max(0.4, Math.min(5.0, pinchRadiusMm));
        double currentA = currentMA * 1e6;
        double radiusM = radiusMm * 1e-3;

        double bTheta = MU_0 * currentA / (2.0 * Math.PI * radiusM);
        double pressurePa = (bTheta * bTheta) / (2.0 * MU_0);
        double pressureMBar = pressurePa / 1e11; // 1 MBar = 10^11 Pa (91.7 MBar at 24 MA, 1 mm)

        double storedEnergyMJ = 0.042 * currentMA * currentMA; // ~22 MJ capacitor bank at 23 MA
        double xrayYieldMJ = 0.0038 * currentMA * currentMA * (1.0 / Math.sqrt(radiusMm));
        double fuelFactor = switch (fuel) {
            case DT -> 1.0;
            case DD -> 0.08;
            case D_HE3 -> 0.12;
        };
        double fusionYieldMJ = Math.min(storedEnergyMJ * 0.45,
                0.0014 * Math.pow(currentMA / 10.0, 3.2) * (1.0 / radiusMm) * fuelFactor);
        double qWall = storedEnergyMJ > 0 ? fusionYieldMJ / storedEnergyMJ : 0.0;

        return new ZPinchShotResult(currentMA, radiusMm, bTheta, pressureMBar,
                xrayYieldMJ, fusionYieldMJ, qWall);
    }
}
