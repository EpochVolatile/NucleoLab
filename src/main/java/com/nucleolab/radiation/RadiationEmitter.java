package com.nucleolab.radiation;

import com.nucleolab.physics.radiation.PointRadiationSource;
import java.util.Optional;

/** Implemented by loaded block entities. No independent index or chunk tickets. */
public interface RadiationEmitter {
    Optional<PointRadiationSource> emission();
}
