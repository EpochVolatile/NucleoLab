package com.nucleolab.physics.plant;

/** Complete physical state of a giant modular reactor core. */
public record ModularReactorState(
        double neutronFlux,
        double delayedPrecursor,
        double keff,
        double coreTempK,
        double coolantOutletK,
        double pressureMPa,
        double thermalPowerMW,
        double voidFraction,
        double xenonDeltaK,
        double breedingRatio,
        double breedingProgress,
        double coreGlow,
        boolean freezePlugMelted,
        boolean saltDrained,
        boolean scramLatched,
        String statusCode,
        double processHeatMW,
        double hydrogenProgress,
        double fuelDepletion,
        int onlineRefuelCount
) {
    public ModularReactorState(
            double neutronFlux, double delayedPrecursor, double keff, double coreTempK,
            double coolantOutletK, double pressureMPa, double thermalPowerMW, double voidFraction,
            double xenonDeltaK, double breedingRatio, double breedingProgress, double coreGlow,
            boolean freezePlugMelted, boolean saltDrained, boolean scramLatched, String statusCode) {
        this(neutronFlux, delayedPrecursor, keff, coreTempK, coolantOutletK, pressureMPa,
                thermalPowerMW, voidFraction, xenonDeltaK, breedingRatio, breedingProgress, coreGlow,
                freezePlugMelted, saltDrained, scramLatched, statusCode, 0.0, 0.0, 0.0, 0);
    }

    public static final ModularReactorState COLD = new ModularReactorState(
            0, 0, 0.72, 300.0, 300.0, 0.1, 0, 0, 0, 0, 0, 0, false, false, false, "idle", 0, 0, 0, 0);

    public boolean operatingCritical() {
        return !scramLatched && !saltDrained && thermalPowerMW > 5.0 && keff >= 0.97 && keff <= 1.03;
    }
}
