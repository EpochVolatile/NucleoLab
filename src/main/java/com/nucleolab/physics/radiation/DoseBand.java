package com.nucleolab.physics.radiation;

/** Game feedback only. The thresholds are not exposure limits. */
public enum DoseBand {
    BACKGROUND, ELEVATED, CAUTION, HAZARD, CRITICAL;

    public static DoseBand at(double rate) {
        if (rate < 0.2) return BACKGROUND;
        if (rate < 2) return ELEVATED;
        if (rate < 20) return CAUTION;
        if (rate < 100) return HAZARD;
        return CRITICAL;
    }
}
