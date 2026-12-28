package com.nucleolab.physics.nuclide;

import java.util.Objects;

/** Representative line or beta mean. Intensity is conditional on this branch being selected. */
public record RadiationEmission(RadiationType type, double energyMeV, double intensityPerDecay) {
    public RadiationEmission {
        Objects.requireNonNull(type);
        if (!Double.isFinite(energyMeV) || energyMeV <= 0 ||
                !Double.isFinite(intensityPerDecay) || intensityPerDecay <= 0) {
            throw new IllegalArgumentException("Invalid emission");
        }
    }
}
