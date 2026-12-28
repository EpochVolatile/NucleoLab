package com.nucleolab.physics.fusionlab;

/**
 * Top-level scientific classification of nuclear fusion experimental devices and test facilities.
 * Virtually all existing facilities are scientific research or engineering platforms rather than
 * commercial grid power plants.
 */
public enum ConfinementCategory {
    MAGNETIC("magnetic"),
    INERTIAL("inertial"),
    ENGINEERING("engineering");

    public final String id;

    ConfinementCategory(String id) {
        this.id = id;
    }
}
