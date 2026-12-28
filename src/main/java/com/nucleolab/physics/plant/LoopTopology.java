package com.nucleolab.physics.plant;

/** Primary-to-power heat transfer circuit architecture. */
public enum LoopTopology {
    NONE,
    DIRECT_SINGLE,
    DUAL_STEAM_GENERATOR,
    TRIPLE_INTERMEDIATE_LOOP,
    SALT_DRAIN_LOOP,
    INTEGRAL_PASSIVE,
    SUPERCRITICAL_ONCE_THROUGH,
    INDIRECT_GAS_CYCLE,
    ONCE_THROUGH_HEAT_SINK
}
