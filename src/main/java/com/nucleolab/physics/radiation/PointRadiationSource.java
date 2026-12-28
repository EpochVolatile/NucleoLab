package com.nucleolab.physics.radiation;

import java.util.Objects;

public record PointRadiationSource(Vec3d position, DoseBreakdown strength) {
    public PointRadiationSource {
        Objects.requireNonNull(position);
        Objects.requireNonNull(strength);
    }
}
