package com.nucleolab.physics.fusionlab;

/**
 * Physical geometry and subsystem inventory scanned from a monumental 1:1 Steve-scale
 * Magnetic Confinement Fusion (MCF) experimental facility.
 */
public record McfFacilitySpec(
        FusionArchetype archetype,
        MagnetTechnology magnetTech,
        int width,
        int height,
        int depth,
        double majorRadiusM,
        double minorRadiusM,
        int coilCount,
        int blanketCount,
        int divertorCount,
        int heatingInjectorCount,
        int cryoUnitCount,
        boolean hasCentralSolenoid,
        boolean hasTwistedCoils,
        boolean hasEndMirrorPlugs,
        boolean vacuumSealed,
        double baseMirrorRatio
) {
    public double aspectRatio() {
        return minorRadiusM > 0 ? majorRadiusM / minorRadiusM : 0.0;
    }

    public boolean cryoSatisfied() {
        return !magnetTech.requiresCryo || cryoUnitCount > 0;
    }

    public boolean ready() {
        return vacuumSealed && coilCount >= 4 && cryoSatisfied();
    }

    public String diagnosticKey() {
        if (!vacuumSealed) return "vacuum";
        if (coilCount < 4) return "coils";
        if (!cryoSatisfied()) return "cryo";
        return "ready";
    }

    public static McfFacilitySpec iterReference() {
        return new McfFacilitySpec(FusionArchetype.TOKAMAK_SUPERCONDUCTING,
                MagnetTechnology.LTS_SUPERCONDUCTING, 15, 11, 15, 5.0, 1.8,
                36, 48, 16, 4, 4, true, false, false, true, 1.0);
    }

    public static McfFacilitySpec eastReference() {
        return new McfFacilitySpec(FusionArchetype.TOKAMAK_SUPERCONDUCTING,
                MagnetTechnology.LTS_SUPERCONDUCTING, 15, 11, 15, 4.6, 1.5,
                32, 32, 16, 4, 4, true, false, false, true, 1.0);
    }

    public static McfFacilitySpec sparcReference() {
        return new McfFacilitySpec(FusionArchetype.TOKAMAK_HTS_COMPACT,
                MagnetTechnology.HTS_HIGH_FIELD, 9, 7, 9, 3.0, 1.0,
                24, 24, 8, 2, 2, true, false, false, true, 1.0);
    }

    public static McfFacilitySpec jtextReference() {
        return new McfFacilitySpec(FusionArchetype.TOKAMAK_COPPER,
                MagnetTechnology.COPPER_PULSE, 11, 7, 11, 3.6, 1.1,
                24, 0, 8, 2, 0, true, false, false, true, 1.0);
    }

    public static McfFacilitySpec stellaratorReference() {
        return new McfFacilitySpec(FusionArchetype.STELLARATOR,
                MagnetTechnology.LTS_SUPERCONDUCTING, 15, 9, 15, 5.2, 1.2,
                40, 24, 10, 4, 4, false, true, false, true, 1.0);
    }

    public static McfFacilitySpec sphericalTokamakReference() {
        return new McfFacilitySpec(FusionArchetype.SPHERICAL_TOKAMAK,
                MagnetTechnology.COPPER_PULSE, 11, 9, 11, 3.2, 2.1,
                24, 16, 12, 2, 0, true, false, false, true, 1.0);
    }

    public static McfFacilitySpec rfpReference() {
        return new McfFacilitySpec(FusionArchetype.REVERSED_FIELD_PINCH,
                MagnetTechnology.COPPER_PULSE, 13, 5, 13, 4.8, 0.9,
                24, 0, 0, 1, 0, false, false, false, true, 1.0);
    }

    public static McfFacilitySpec mirrorReference() {
        return new McfFacilitySpec(FusionArchetype.MAGNETIC_MIRROR,
                MagnetTechnology.LTS_SUPERCONDUCTING, 7, 7, 15, 6.0, 1.1,
                20, 0, 0, 2, 2, false, false, true, true, 6.0);
    }
}
