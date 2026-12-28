package com.nucleolab.physics.reactor;

/** Flux and precursor population are relative game units. Status codes are translation suffixes. */
public record ReactorState(double neutronFlux, double delayedPrecursor, double keff, double coreTempKelvin,
                           double thermalPowerMW, double cherenkovIntensity, boolean scramActive,
                           boolean waterCovered, String statusCode) {
    public ReactorState {
        if (!Double.isFinite(neutronFlux + delayedPrecursor + keff + coreTempKelvin + thermalPowerMW + cherenkovIntensity)
                || neutronFlux < 0 || delayedPrecursor < 0 || keff < 0 || coreTempKelvin <= 0
                || thermalPowerMW < 0 || cherenkovIntensity < 0 || cherenkovIntensity > 1 || statusCode.isBlank()) {
            throw new IllegalArgumentException("Invalid reactor state");
        }
    }

    /** Wide operating window for the classroom exercise. Criticality in physics is exactly k = 1. */
    public boolean inTeachingBand() {
        return waterCovered && !scramActive && cherenkovIntensity > 0 && keff >= 0.98 && keff <= 1.02;
    }

    public static ReactorState cold() {
        return new ReactorState(0, 0, 0, ReactorSimulator.AMBIENT_K, 0, 0, false, false, "incomplete");
    }
}
