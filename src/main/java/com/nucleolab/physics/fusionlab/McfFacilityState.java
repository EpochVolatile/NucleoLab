package com.nucleolab.physics.fusionlab;

/**
 * Immutable simulation state for a Magnetic Confinement Fusion experimental facility,
 * explicitly tracking scientific plasma gain (Q_plasma) separately from wall-plug gain (Q_wall).
 */
public record McfFacilityState(
        double temperatureKeV,
        double density1e20m3,
        double confinementTimeS,
        double tripleProduct,
        double plasmaCurrentMA,
        double betaPercent,
        double betaFraction,
        double fieldReversalF,
        double lossConeFraction,
        double divertorHeatFluxMWm2,
        double fusionPowerMW,
        double auxHeatingMW,
        double wallPlugInputMW,
        double qPlasma,
        double qWall,
        double pulseElapsedSeconds,
        double coilThermalFraction,
        double plasmaGlow,
        boolean hMode,
        boolean disruptionLatched,
        String statusCode
) {
    public static McfFacilityState idle() {
        return new McfFacilityState(0, 0, 0, 0, 0, 0, 0, 1.0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, false, false, "idle");
    }

    public boolean burningPlasma() {
        return qPlasma >= 5.0 && plasmaGlow > 0.1;
    }

    public boolean scientificGain() {
        return qPlasma >= 1.0 && plasmaGlow > 0.1;
    }
}
