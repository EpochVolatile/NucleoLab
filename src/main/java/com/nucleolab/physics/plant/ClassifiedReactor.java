package com.nucleolab.physics.plant;

import java.util.List;

/** Complete orthogonal classification and safety-envelope profile for a built modular plant. */
public record ClassifiedReactor(
        ReactorArchetype archetype,
        NeutronSpectrum spectrum,
        ReactorPurpose purpose,
        boolean genIV,
        boolean operable,
        double voidReactivityCoeff,
        double xenonSensitivity,
        double breedingRatioPotential,
        String diagnosticCode,
        List<String> traits
) {
    public boolean breederCapable() {
        return breedingRatioPotential > 1.0;
    }
}
