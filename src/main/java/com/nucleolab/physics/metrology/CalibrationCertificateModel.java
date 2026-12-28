package com.nucleolab.physics.metrology;

/**
 * Pure-Java ISO/IEC 17025 GUM Uncertainty Budget & Traceable Calibration Certificate Model.
 */
public final class CalibrationCertificateModel {
    public static final long DEFAULT_VALIDITY_TICKS = 72_000L; // 60 real minutes of operation

    private CalibrationCertificateModel() {}

    public enum Domain {
        DOSIMETRY("dosimetry"),
        ACTIVITY("activity"),
        NEUTRON("neutron");

        public final String id;

        Domain(String id) { this.id = id; }
    }

    public enum TraceabilityTier {
        PRIMARY_BIPM_NIM("primary_standard"),
        SECONDARY_SSDL("secondary_ssdl"),
        FIELD_CALIBRATED("field_calibrated");

        public final String id;

        TraceabilityTier(String id) { this.id = id; }
    }

    public record UncertaintyBudget(
            double typeAPercent,
            double typeBPercent,
            double combinedUcPercent,
            double expandedU95Percent
    ) {}

    public static UncertaintyBudget gumBudget(int counts, double typeBPercent) {
        double typeA = counts > 0 ? (100.0 / Math.sqrt(counts)) : 100.0;
        double tb = Math.max(0.05, typeBPercent);
        double uc = Math.sqrt(typeA * typeA + tb * tb);
        return new UncertaintyBudget(typeA, tb, uc, 2.0 * uc);
    }

    public static boolean isExpired(long issuedTick, long currentTick, double accumulatedDriftPct) {
        if (currentTick < issuedTick) return false;
        return (currentTick - issuedTick) > DEFAULT_VALIDITY_TICKS || accumulatedDriftPct >= 5.0;
    }
}
