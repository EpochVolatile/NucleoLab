package com.nucleolab.physics.fusionlab;

import java.util.List;

/**
 * Complete catalog of 10 real-world fusion experimental device archetypes and engineering platforms
 * organized by confinement family: 7 Magnetic Confinement (MCF), 2 Inertial Confinement (ICF),
 * and 1 Fusion Engineering Platform (CRAFT). None is presented as a commercial power station.
 */
public enum FusionArchetype {
    TOKAMAK_SUPERCONDUCTING("tokamak_superconducting", ConfinementCategory.MAGNETIC,
            MagnetTechnology.LTS_SUPERCONDUCTING, 0.060, true, true,
            "ITER / BEST / HL-3 / EAST / KSTAR / JT-60SA / JET"),
    TOKAMAK_HTS_COMPACT("tokamak_hts_compact", ConfinementCategory.MAGNETIC,
            MagnetTechnology.HTS_HIGH_FIELD, 0.055, true, true,
            "SPARC (CFS REBCO 12 T)"),
    TOKAMAK_COPPER("tokamak_copper", ConfinementCategory.MAGNETIC,
            MagnetTechnology.COPPER_PULSE, 0.048, true, true,
            "J-TEXT / DIII-D / ASDEX-U / TCV / SUNIST"),
    STELLARATOR("stellarator", ConfinementCategory.MAGNETIC,
            MagnetTechnology.LTS_SUPERCONDUCTING, 0.050, false, true,
            "Wendelstein 7-X / LHD"),
    SPHERICAL_TOKAMAK("spherical_tokamak", ConfinementCategory.MAGNETIC,
            MagnetTechnology.COPPER_PULSE, 0.320, true, true,
            "NSTX-U / MAST-U / EXL-50U"),
    REVERSED_FIELD_PINCH("reversed_field_pinch", ConfinementCategory.MAGNETIC,
            MagnetTechnology.COPPER_PULSE, 0.120, true, true,
            "KTX (科大一环) / RFX-mod / MST"),
    MAGNETIC_MIRROR("magnetic_mirror", ConfinementCategory.MAGNETIC,
            MagnetTechnology.LTS_SUPERCONDUCTING, 0.250, false, true,
            "GDT / WHAM Tandem Mirror"),
    LASER_ICF("laser_icf", ConfinementCategory.INERTIAL,
            MagnetTechnology.PULSED_POWER, 0.0, false, true,
            "NIF / 神光系列 (SG-III) / LMJ"),
    Z_PINCH("z_pinch", ConfinementCategory.INERTIAL,
            MagnetTechnology.PULSED_POWER, 0.0, false, true,
            "Sandia Z Machine / 中国电磁驱动聚变平台"),
    CRAFT_ENGINEERING("craft_engineering", ConfinementCategory.ENGINEERING,
            MagnetTechnology.LTS_SUPERCONDUCTING, 0.0, false, true,
            "CRAFT (夸父聚变工程研究设施)");

    public static final List<FusionArchetype> CATALOG = List.of(values());

    public final String id;
    public final ConfinementCategory category;
    public final MagnetTechnology defaultMagnet;
    public final double betaLimit;
    public final boolean hasPlasmaCurrent;
    public final boolean live;
    public final String referenceFacilities;

    FusionArchetype(String id, ConfinementCategory category, MagnetTechnology defaultMagnet,
                    double betaLimit, boolean hasPlasmaCurrent, boolean live,
                    String referenceFacilities) {
        this.id = id;
        this.category = category;
        this.defaultMagnet = defaultMagnet;
        this.betaLimit = betaLimit;
        this.hasPlasmaCurrent = hasPlasmaCurrent;
        this.live = live;
        this.referenceFacilities = referenceFacilities;
    }

    public boolean isTokamakFamily() {
        return this == TOKAMAK_SUPERCONDUCTING || this == TOKAMAK_HTS_COMPACT
                || this == TOKAMAK_COPPER || this == SPHERICAL_TOKAMAK;
    }

    public static FusionArchetype byId(String id) {
        for (var a : values()) {
            if (a.id.equals(id)) return a;
        }
        return TOKAMAK_SUPERCONDUCTING;
    }
}
