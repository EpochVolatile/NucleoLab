package com.nucleolab.physics.detector;

/** Fabrication route corresponding to real nuclear detector material synthesis. */
public enum GrowthRoute {
    GAS_TUBE("gas_tube"),
    ORGANIC_POLYMERIZATION("organic_polymerization"),
    LIQUID_COCKTAIL("liquid_cocktail"),
    BRIDGMAN("bridgman"),
    CZOCHRALSKI("czochralski"),
    SURFACE_BARRIER_SILICON("surface_barrier_silicon"),
    PLANAR_PIN_SILICON("planar_pin_silicon"),
    CVD_DIAMOND("cvd_diamond"),
    ZONE_REFINING_HPGE("zone_refining_hpge"),
    NEUTRON_CONVERSION("neutron_conversion"),
    THM_COMPOUND("thm_compound"),
    SILICON_DRIFT("silicon_drift"),
    PASSIVE_DOSIMETER("passive_dosimeter"),
    MICRO_PATTERN_GAS("micro_pattern_gas");

    public final String id;

    GrowthRoute(String id) {
        this.id = id;
    }
}
