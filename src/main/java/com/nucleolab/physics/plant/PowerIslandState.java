package com.nucleolab.physics.plant;

/** Live mechanical, thermal-hydraulic, and electrical state of the Create-style giant power island. */
public record PowerIslandState(
        double pumpRpm,
        double coolantFlowFraction,
        double steamInletK,
        double turbineRpm,
        double thermalEfficiency,
        double electricalFePerTick,
        double coolingPlumeIntensity,
        double bwrTurbineN16Gamma
) {
    public static final PowerIslandState IDLE = new PowerIslandState(0, 0, 300.0, 0, 0, 0, 0, 0);
}
