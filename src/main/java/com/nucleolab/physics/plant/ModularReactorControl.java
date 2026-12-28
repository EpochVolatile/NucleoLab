package com.nucleolab.physics.plant;

/** Operator controls fed into the modular reactor physics kernel. */
public record ModularReactorControl(
        double rodInsertion,     // 0.0 (withdrawn) .. 1.0 (fully inserted)
        double pumpDemand,       // 0.0 .. 1.0
        boolean scramRequested,
        boolean safetyInterlock,
        boolean testFreezePlug,
        boolean enabled,
        boolean onlineRefuelRequested
) {
    public ModularReactorControl {
        rodInsertion = Math.clamp(rodInsertion, 0.0, 1.0);
        pumpDemand = Math.clamp(pumpDemand, 0.0, 1.0);
    }

    public ModularReactorControl(double rodInsertion, double pumpDemand, boolean scramRequested,
                                 boolean safetyInterlock, boolean testFreezePlug, boolean enabled) {
        this(rodInsertion, pumpDemand, scramRequested, safetyInterlock, testFreezePlug, enabled, false);
    }
}
