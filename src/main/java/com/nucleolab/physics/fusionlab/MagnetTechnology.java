package com.nucleolab.physics.fusionlab;

/**
 * Magnet and driver technologies distinguishing pulsed copper experimental devices,
 * steady-state low-temperature superconductors (NbTi/Nb3Sn), and compact high-field
 * high-temperature superconductors (REBCO).
 */
public enum MagnetTechnology {
    COPPER_PULSE("copper_pulse", 3.5, 35.0, false, 58.0),
    LTS_SUPERCONDUCTING("lts_superconducting", 6.0, Double.POSITIVE_INFINITY, true, 14.0),
    HTS_HIGH_FIELD("hts_high_field", 12.0, Double.POSITIVE_INFINITY, true, 16.0),
    PULSED_POWER("pulsed_power", 0.0, 0.0, false, 0.0);

    public final String id;
    public final double maxFieldTesla;
    public final double maxPulseSeconds;
    public final boolean requiresCryo;
    public final double baselinePowerMW;

    MagnetTechnology(String id, double maxFieldTesla, double maxPulseSeconds,
                     boolean requiresCryo, double baselinePowerMW) {
        this.id = id;
        this.maxFieldTesla = maxFieldTesla;
        this.maxPulseSeconds = maxPulseSeconds;
        this.requiresCryo = requiresCryo;
        this.baselinePowerMW = baselinePowerMW;
    }

    public boolean isSuperconducting() {
        return this == LTS_SUPERCONDUCTING || this == HTS_HIGH_FIELD;
    }
}
