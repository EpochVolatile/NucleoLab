package com.nucleolab.physics.fusionlab;

/**
 * Operator control settings for a Magnetic Confinement Fusion experimental facility.
 */
public record McfControlInput(
        FusionPlasmaFuel fuel,
        double magneticFieldTesla,
        double heatingPowerMW,
        double fuelDensityTarget,
        double mirrorRatioSetting,
        boolean enabled
) {
    public McfControlInput {
        fuel = fuel == null ? FusionPlasmaFuel.DD : fuel;
        magneticFieldTesla = Math.max(0.0, Math.min(14.0, magneticFieldTesla));
        heatingPowerMW = Math.max(0.0, Math.min(120.0, heatingPowerMW));
        fuelDensityTarget = Math.max(0.1, Math.min(2.8, fuelDensityTarget));
        mirrorRatioSetting = Math.max(1.5, Math.min(12.0, mirrorRatioSetting));
    }

    public static McfControlInput idle(FusionPlasmaFuel fuel) {
        return new McfControlInput(fuel, 3.0, 20.0, 0.8, 4.0, false);
    }
}
