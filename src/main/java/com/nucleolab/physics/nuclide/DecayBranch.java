package com.nucleolab.physics.nuclide;

import java.util.List;
import java.util.Objects;

public record DecayBranch(DecayMode mode, String daughterId, double branchingRatio,
                          List<RadiationEmission> emissions) {
    public DecayBranch {
        Objects.requireNonNull(mode);
        if (daughterId.isBlank() || !(branchingRatio > 0 && branchingRatio <= 1)) {
            throw new IllegalArgumentException("Invalid branch to " + daughterId);
        }
        emissions = List.copyOf(emissions);
    }
}
