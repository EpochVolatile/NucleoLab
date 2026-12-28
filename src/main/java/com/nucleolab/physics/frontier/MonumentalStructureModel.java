package com.nucleolab.physics.frontier;

/**
 * Pure-Java 1:1 Steve-Scale Monumental Multiblock Validation & Scale Bonus Kernel (WP-76):
 * Nominal game dimensions in blocks, excluding approaches. These are not surveyed building sizes.
 * Defines game performance bonuses when players assemble
 * complete multiblocks around NucleoLab's 6.0-10.0 consoles (while keeping compact benches operable!).
 */
public final class MonumentalStructureModel {
    private MonumentalStructureModel() {}

    public enum MonumentalKind {
        ONION_COLLIDER_1TO1("onion_collider_1to1", 11, 11, 13, 6),
        CONTAINMENT_DOME_1TO1("containment_dome_1to1", 15, 17, 15, 5),
        PROTON_GANTRY_1TO1("proton_gantry_1to1", 11, 11, 11, 3),
        LINAC_RING_1TO1("linac_ring_1to1", 15, 5, 15, 3),
        JUNO_SPHERE_1TO1("juno_sphere_1to1", 11, 11, 11, 3),
        FUEL_CASCADE_1TO1("fuel_cascade_1to1", 15, 7, 13, 2),
        NTR_ROCKET_STAND_1TO1("ntr_rocket_1to1", 9, 13, 9, 2),
        ADS_CORE_1TO1("ads_core_1to1", 9, 11, 9, 2),
        CSNS_SPALLATION_1TO1("csns_spallation_1to1", 15, 9, 15, 3),
        SSRF_UNDULATOR_1TO1("ssrf_undulator_1to1", 17, 7, 17, 3),
        METROLOGY_HALL_1TO1("metrology_hall_1to1", 17, 9, 13, 3),
        PET_CT_SUITE_1TO1("pet_ct_suite_1to1", 7, 5, 9, 2),
        BUBBLE_CHAMBER_1TO1("bubble_chamber_1to1", 7, 7, 7, 2),
        SUPER_K_TANK_1TO1("super_k_tank_1to1", 15, 15, 15, 2),
        POUND_REBKA_TOWER_1TO1("pound_rebka_tower_1to1", 7, 19, 7, 2),
        PENNING_TRAP_1TO1("penning_trap_1to1", 7, 7, 7, 2),
        WU_CRYOSTAT_1TO1("wu_cryostat_1to1", 7, 7, 7, 2),
        GAMMA_BUNKER_1TO1("gamma_bunker_1to1", 11, 9, 11, 2),
        MMRTG_CHAMBER_1TO1("mmrtg_chamber_1to1", 9, 7, 9, 2),
        MUOGRAPHY_TELESCOPE_1TO1("muography_telescope_1to1", 9, 9, 9, 2),
        TRITIUM_TOWER_1TO1("tritium_tower_1to1", 9, 13, 9, 2),
        OKLO_REACTOR_1TO1("oklo_reactor_1to1", 11, 9, 11, 2),
        CP1_PILE_1TO1("cp1_pile_1to1", 13, 9, 13, 2),
        AMS_FACILITY_1TO1("ams_facility_1to1", 11, 7, 9, 2),
        NEUTRON_SANS_1TO1("neutron_sans_1to1", 11, 7, 11, 2),
        UCN_BOTTLE_1TO1("ucn_bottle_1to1", 9, 9, 9, 2),
        MUON_G2_RING_1TO1("muon_g2_ring_1to1", 11, 9, 11, 2),
        ALPHA_G_TOWER_1TO1("alpha_g_tower_1to1", 11, 9, 11, 2),
        LIGO_KILONOVA_1TO1("ligo_kilonova_1to1", 13, 7, 13, 2),
        SOLAR_CORE_1TO1("solar_core_1to1", 11, 9, 11, 2),
        MEDICAL_CYCLOTRON_1TO1("medical_cyclotron_1to1", 11, 9, 11, 2),
        MSR_CHEMISTRY_LOOP_1TO1("msr_chemistry_loop_1to1", 11, 9, 11, 2),
        DIVERTOR_TESTBED_1TO1("divertor_testbed_1to1", 11, 9, 11, 2),
        LEGEND_GE76_1TO1("legend_ge76_1to1", 11, 9, 11, 2),
        NEP_THRUSTER_BAY_1TO1("nep_thruster_bay_1to1", 13, 9, 13, 2),
        SPI_MITIGATOR_1TO1("spi_mitigator_1to1", 11, 9, 11, 2),
        MRI_3T_SUITE_1TO1("mri_3t_suite_1to1", 11, 9, 11, 2),
        RADIOBIOLOGY_LAB_1TO1("radiobiology_lab_1to1", 11, 9, 11, 2),
        TH229_NUCLEAR_CLOCK_1TO1("th229_nuclear_clock_1to1", 11, 9, 11, 2),
        HEAVY_WATER_TOWER_1TO1("heavy_water_tower_1to1", 7, 7, 5, 2),
        ANEUTRONIC_FRC_1TO1("aneutronic_frc_1to1", 11, 9, 11, 2),
        NUCLEAR_DESALINATION_1TO1("nuclear_desalination_1to1", 11, 9, 11, 2);

        public final String id;
        public final int widthM;
        public final int heightM;
        public final int depthM;
        public final int requiredSubsystems;

        MonumentalKind(String id, int widthM, int heightM, int depthM, int requiredSubsystems) {
            this.id = id;
            this.widthM = widthM;
            this.heightM = heightM;
            this.depthM = depthM;
            this.requiredSubsystems = requiredSubsystems;
        }
    }

    public record ScanSummary(
            MonumentalKind kind,
            int structuralBlocksFound,
            int subsystemsMatched,
            boolean fullOneToOneScale,
            double precisionBonusMultiplier
    ) {}

    public static ScanSummary evaluate(MonumentalKind kind, int structuralBlocks, int matchedSubsystems) {
        return evaluate(kind, structuralBlocks, matchedSubsystems, true);
    }

    public static ScanSummary evaluate(MonumentalKind kind, int structuralBlocks, int matchedSubsystems,
                                       boolean completeLayout) {
        int minBlocks = switch (kind) {
            case ONION_COLLIDER_1TO1 -> 48;
            case CONTAINMENT_DOME_1TO1 -> 90;
            case PROTON_GANTRY_1TO1 -> 32;
            case LINAC_RING_1TO1 -> 24;
            case JUNO_SPHERE_1TO1 -> 44;
            case FUEL_CASCADE_1TO1 -> 20;
            case NTR_ROCKET_STAND_1TO1 -> 28;
            case ADS_CORE_1TO1 -> 24;
            case CSNS_SPALLATION_1TO1 -> 36;
            case SSRF_UNDULATOR_1TO1 -> 32;
            case METROLOGY_HALL_1TO1 -> 28;
            case PET_CT_SUITE_1TO1 -> 22;
            case BUBBLE_CHAMBER_1TO1 -> 24;
            case SUPER_K_TANK_1TO1 -> 64;
            case POUND_REBKA_TOWER_1TO1 -> 42;
            case PENNING_TRAP_1TO1 -> 24;
            case WU_CRYOSTAT_1TO1 -> 24;
            case GAMMA_BUNKER_1TO1 -> 44;
            case MMRTG_CHAMBER_1TO1 -> 30;
            case MUOGRAPHY_TELESCOPE_1TO1 -> 28;
            case TRITIUM_TOWER_1TO1 -> 36;
            case OKLO_REACTOR_1TO1 -> 36;
            case CP1_PILE_1TO1 -> 48;
            case AMS_FACILITY_1TO1 -> 28;
            case NEUTRON_SANS_1TO1 -> 28;
            case UCN_BOTTLE_1TO1 -> 32;
            case MUON_G2_RING_1TO1 -> 36;
            case ALPHA_G_TOWER_1TO1 -> 34;
            case LIGO_KILONOVA_1TO1 -> 32;
            case SOLAR_CORE_1TO1 -> 36;
            case MEDICAL_CYCLOTRON_1TO1 -> 36;
            case MSR_CHEMISTRY_LOOP_1TO1 -> 34;
            case DIVERTOR_TESTBED_1TO1 -> 36;
            case LEGEND_GE76_1TO1 -> 34;
            case NEP_THRUSTER_BAY_1TO1 -> 36;
            case SPI_MITIGATOR_1TO1 -> 34;
            case MRI_3T_SUITE_1TO1 -> 36;
            case RADIOBIOLOGY_LAB_1TO1 -> 34;
            case TH229_NUCLEAR_CLOCK_1TO1 -> 34;
            case HEAVY_WATER_TOWER_1TO1 -> 36;
            case ANEUTRONIC_FRC_1TO1 -> 34;
            case NUCLEAR_DESALINATION_1TO1 -> 36;
        };
        boolean full = completeLayout && structuralBlocks >= minBlocks && matchedSubsystems >= kind.requiredSubsystems;
        double bonus = full ? 2.5 : (structuralBlocks >= minBlocks / 3 ? 1.35 : 1.0);
        return new ScanSummary(kind, structuralBlocks, matchedSubsystems, full, bonus);
    }
}
