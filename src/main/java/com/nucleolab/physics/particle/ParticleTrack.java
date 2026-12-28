package com.nucleolab.physics.particle;

import java.util.List;

public record ParticleTrack(ParticleSpecies species, List<TrackPoint> points, double signedCurvature,
                            double kineticEnergyMeV, double magneticFieldTesla) {
    public ParticleTrack {
        points = List.copyOf(points);
    }
}
