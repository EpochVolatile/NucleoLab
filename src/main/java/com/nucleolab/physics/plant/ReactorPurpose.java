package com.nucleolab.physics.plant;

/** Orthogonal classification by engineering mission/purpose. */
public enum ReactorPurpose {
    POWER_COMMERCIAL("power_commercial"),
    POWER_NAVAL_COMPACT("power_naval_compact"),
    RESEARCH_TEST("research_test"),
    PRODUCTION_BREEDER("production_breeder");

    public final String id;

    ReactorPurpose(String id) {
        this.id = id;
    }
}
