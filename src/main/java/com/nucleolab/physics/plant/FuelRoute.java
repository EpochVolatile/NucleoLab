package com.nucleolab.physics.plant;

/** Orthogonal axis 4: nuclear fuel chemical form and fissile/fertile cycle. */
public enum FuelRoute {
    NATURAL_URANIUM("natural_uranium", false, 0.55, false),
    LEU_OXIDE("leu_oxide", false, 1.00, false),
    MOX_PLUTONIUM("mox_plutonium", true, 1.18, false),
    TRISO_PEBBLE("triso_pebble", false, 1.04, false),
    THORIUM_MOLTEN_SALT("thorium_molten_salt", true, 1.12, true),
    HEU_COMPACT("heu_compact", true, 1.26, false);

    public final String id;
    public final boolean fastCapable;
    public final double baseReactivityFactor;
    public final boolean liquidFuel;

    FuelRoute(String id, boolean fastCapable, double baseReactivityFactor, boolean liquidFuel) {
        this.id = id;
        this.fastCapable = fastCapable;
        this.baseReactivityFactor = baseReactivityFactor;
        this.liquidFuel = liquidFuel;
    }
}
