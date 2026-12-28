package com.nucleolab.physics.fusion;

import java.util.Objects;

public record TokamakControlInput(FusionFuel fuel, double heatingPowerMW, double magneticFieldTesla,
                                  double fuelInjection, boolean enabled) {
    public TokamakControlInput {
        Objects.requireNonNull(fuel);
        if (!(heatingPowerMW >= 0 && heatingPowerMW <= 500 && magneticFieldTesla >= 0 && magneticFieldTesla <= 50
                && fuelInjection >= 0 && fuelInjection <= 20)) throw new IllegalArgumentException("Invalid plasma control");
    }
}
