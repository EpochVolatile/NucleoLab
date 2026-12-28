package com.nucleolab.physics.reactor;

public record ReactorControlInput(double controlRodInsertion, boolean scramRequested,
                                  boolean safetyInterlockEnabled, double coolingRateMWPerK) {
    public ReactorControlInput {
        if (!(controlRodInsertion >= 0 && controlRodInsertion <= 1) ||
                !(coolingRateMWPerK >= 0) || !Double.isFinite(coolingRateMWPerK)) {
            throw new IllegalArgumentException("Invalid control input");
        }
    }
}
