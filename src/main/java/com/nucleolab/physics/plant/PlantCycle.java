package com.nucleolab.physics.plant;

/**
 * Teaching routes for the named exhibits. The cold end describes a site choice,
 * not an intrinsic property of the reactor. Shaft length is in game blocks.
 */
public enum PlantCycle {
    PWR(15, Sink.NATURAL),
    BWR(16, Sink.SHORE),
    MSR(0, Sink.RADIATOR),
    SFR(17, Sink.NATURAL),
    PHWR(16, Sink.SHORE),
    VHTR(14, Sink.FANS),
    RBMK(17, Sink.POND),
    LFR(14, Sink.FANS),
    GFR(13, Sink.DRY),
    SCWR(17, Sink.DRY),
    NAVAL(11, Sink.MARINE),
    MAGNOX(14, Sink.NATURAL),
    SMR(12, Sink.FANS),
    PRODUCTION(0, Sink.RIVER);

    public enum Sink {
        NATURAL, FANS, DRY, RADIATOR, SHORE, POND, MARINE, RIVER;
        public boolean evaporative() { return this == NATURAL || this == FANS; }
    }

    public final int shaft;
    public final Sink sink;
    PlantCycle(int shaft, Sink sink) { this.shaft=shaft; this.sink=sink; }
    public boolean generates() { return shaft > 0; }

    public boolean connected(PlantAssemblySpec spec) {
        if (!spec.hasCoolingTower() || spec.hasTurbine() != generates()) return false;
        return switch (this) {
            case PWR, NAVAL -> spec.hasSteamGenerator() && spec.hasPressurizer();
            case BWR, RBMK, PRODUCTION -> !spec.hasSteamGenerator();
            case MSR -> spec.hasIntermediateHx() && spec.hasFreezePlug() && !spec.hasSteamGenerator();
            case SFR -> spec.hasIntermediateHx() && spec.hasSteamGenerator() && !spec.sodiumWaterHazard();
            case GFR -> spec.hasIntermediateHx() && !spec.hasSteamGenerator();
            case SCWR -> spec.topology() == LoopTopology.SUPERCRITICAL_ONCE_THROUGH
                    && !spec.hasSteamGenerator() && !spec.hasPressurizer();
            case SMR -> spec.hasIntegralModule() && spec.hasSteamGenerator();
            case LFR -> spec.hasCoolantHeater() && spec.hasSteamGenerator();
            default -> spec.hasSteamGenerator();
        };
    }
}
