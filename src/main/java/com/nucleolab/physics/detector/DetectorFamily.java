package com.nucleolab.physics.detector;

/** High-level physical detection principle uniting the three generations of nuclear detectors. */
public enum DetectorFamily {
    GAS_FILLED("gas_filled"),
    SCINTILLATOR_ORGANIC("scintillator_organic"),
    SCINTILLATOR_LIQUID("scintillator_liquid"),
    SCINTILLATOR_INORGANIC("scintillator_inorganic"),
    SEMICONDUCTOR("semiconductor"),
    NEUTRON("neutron"),
    DOSIMETRY("dosimetry");

    public final String id;

    DetectorFamily(String id) {
        this.id = id;
    }

    public boolean isScintillator() {
        return this == SCINTILLATOR_ORGANIC
                || this == SCINTILLATOR_LIQUID
                || this == SCINTILLATOR_INORGANIC;
    }
}
