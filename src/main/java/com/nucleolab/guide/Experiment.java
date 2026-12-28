package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** Each completed experiment also records the corresponding field observation in the encyclopedia. */
public enum Experiment {
    BACKGROUND("exp_01_background", "background", "measured"),
    SHIELDING("exp_02_alara_shielding", "alara", "alpha_wood", "beta_glass", "gamma_lead"),
    CHART("exp_03_nuclide_chart", "radiations", "identified"),
    HALF_LIFE("exp_04_half_life", "fission", "daughter"),
    CRITICALITY("exp_05_criticality", "cherenkov", "sustained"),
    POWER("exp_06_clean_power", "defense", "generated"),
    MEDICAL("exp_07_medical_elution", "medicine", "eluted"),
    IRRADIATION("exp_08_gamma_irradiator", "irradiation", "processed"),
    RTG("exp_09_rtg_comparison", "rtg", "pu238", "sr90"),
    TRACKS("exp_10_cloud_chamber_tracks", "cloud", "alpha", "electron", "cosmic_muon"),
    POSITRON("exp_11_positron_deflection", "positron", "opposite"),
    RUTHERFORD("exp_12_rutherford_nucleus", "nucleus", "forward_and_back"),
    CYCLOTRON("exp_13_cyclotron_resonance", "resonance", "synthesized"),
    FUEL_CYCLE("exp_14_xenon_and_fuel_cycle", "xenon", "enrich_or_peak", "cool_or_peak", "vitrify_or_peak"),
    TOKAMAK("exp_15_tokamak_breakeven", "fusion", "sustained_q"),
    DETECTORS("exp_16_detector_signatures", "detectors", "track", "ecal", "jet", "missing"),
    HIGGS("exp_17_higgs_and_standard_model", "higgs", "diphoton"),
    PWR_LOOP("exp_18_pwr_secondary_loop", "pwr_bwr", "sustained"),
    BWR_DIRECT("exp_19_bwr_direct_cycle", "bwr_n16", "n16_turbine"),
    MSR_DRAIN("exp_20_msr_freeze_plug", "thorium_msr", "drained"),
    SFR_BREED("exp_21_sfr_fast_breeder", "fast_sfr", "breeding"),
    PHWR_NATURAL_U("exp_22_phwr_natural_uranium", "phwr_candu", "online_refuel"),
    VHTR_HYDROGEN("exp_23_vhtr_process_heat", "vhtr_heat", "hydrogen"),
    RBMK_VOID_SAFETY("exp_24_rbmk_positive_void", "rbmk_void", "interlock_trip"),
    GEN_IV_MASTERY("exp_25_gen_iv_portfolio", "gif_gen_iv", "lfr", "gfr", "scwr"),
    MAGNOX_AGR_CO2("exp_26_magnox_agr_co2", "magnox_agr", "co2_online_refuel"),
    SMR_AND_PRODUCTION("exp_27_smr_and_production", "smr_production", "smr_integral", "production_pile"),
    GRAND_TOKAMAK("exp_28_grand_tokamak", "grand_tokamak", "superconducting", "hts_or_copper"),
    STELLARATOR_AND_ST("exp_29_stellarator_and_st", "stellarator_st", "stellarator", "spherical_tokamak"),
    RFP_AND_MIRROR("exp_30_rfp_and_mirror", "rfp_mirror", "rfp", "mirror"),
    LASER_ICF_IGNITION("exp_31_laser_icf_ignition", "laser_icf", "target_ignition"),
    Z_PINCH_PRESSURE("exp_32_z_pinch_pressure", "z_pinch", "megabar_pinch"),
    CRAFT_QUALIFICATION("exp_33_craft_engineering", "craft_platform", "all_pillars"),
    PLASTIC_AND_LSC("exp_34_plastic_and_lsc", "plastic_lsc", "plastic", "lsc"),
    CRYSTAL_AND_OPTICS("exp_35_crystal_growth_and_optics", "crystal_optics", "grown", "assembled"),
    MCA_CALIBRATION_ID("exp_36_mca_calibration_and_id", "mca_spectroscopy", "calibrated", "identified"),
    HIGH_Z_LYSO_BGO("exp_37_high_z_lyso_bgo", "lyso_bgo", "czochralski_probe"),
    GAS_DETECTORS_PLATEAU("exp_38_gas_detectors_and_plateau", "gas_detectors", "ion_chamber", "proportional", "gm_plateau"),
    HPGE_CRYO_DOUBLET("exp_39_hpge_cryo_resolution", "hpge_semiconductor", "cooled_77k", "doublet_split"),
    THREE_GEN_MASTERY("exp_40_three_gen_detector_mastery", "detector_evolution", "all_three_families"),
    SEMICONDUCTOR_TRIAD("exp_41_semiconductor_sbd_pin_diamond", "semiconductor_triad", "sbd_alpha", "pin_xray", "diamond_harsh"),
    SEMICONDUCTOR_MASTERY("exp_42_full_semiconductor_and_hpge", "semiconductor_mastery", "all_four_semiconductors"),
    NEUTRON_BONNER_PSD("exp_43_neutron_bonner_fission_psd", "neutron_detection", "bonner_he3", "fission_or_clyc", "au198_hpge"),
    NIM_SHAPING_PET_VETO("exp_44_nim_shaping_pet_veto", "nim_electronics", "shaping_opt", "pet_coincidence", "cosmic_veto"),
    RPS_PID_CONTROL("exp_45_rps_2of3_and_pid_control", "nuclear_ic_safety", "rps_1of3_no_scram", "rps_2of3_scram", "auto_crdm_pid"),
    IC_FACILITY_MASTERY("exp_46_live_facility_ic_mastery", "control_room_scada", "arm_harsh_field", "scada_integrated", "all_17_detectors"),
    UPSTREAM_REFINING_QA("exp_47_upstream_refining_metrology", "upstream_metrology", "zone_12n_or_fz", "pmt_or_sipm_fab", "cv_or_he_qa"),
    MODERN_SPECS_CZT_SDD("exp_48_czt_labr3_sdd_modern_specs", "modern_spectrometers", "czt_frisch", "labr3_la138", "sdd_xrf"),
    TLD_OSL_DOSIMETRY("exp_49_tld_osl_personal_dosimetry", "passive_dosimetry", "badge_readout", "badge_anneal_zero"),
    MWPC_GEM_MASTERY("exp_50_mwpc_gem_and_22_mastery", "beam_trackers_2d", "gem_or_mwpc_2d", "all_five_families"),
    DOSIMETRY_PRIMARY_STANDARDS("exp_51_dosimetry_primary_standards", "dosimetry_standards", "faic_or_cavity", "water_calorimeter"),
    ISO_PHANTOM_CALIBRATION("exp_52_iso_water_phantom_hp10", "iso_water_phantom", "hp10_phantom_cert"),
    ACTIVITY_ABSOLUTE_METROLOGY("exp_53_4pi_coincidence_and_tdcr", "activity_absolute", "coinc_4pi", "tdcr_lsc"),
    CLINICAL_WELL_AND_TCS("exp_54_well_calibrator_and_hpge_tcs", "well_and_tcs", "well_calibrator", "hpge_eu152_tcs"),
    NEUTRON_METROLOGY_STANDARDS("exp_55_mnbath_shadow_cone_rcd", "neutron_metrology", "manganese_bath", "shadow_cone", "cadmium_ratio"),
    TANDEM_AND_SRF_LINAC("exp_56_tandem_and_srf_linac", "tandem_linac", "tandem_stripper", "srf_linac_2k"),
    ISOCHRONOUS_CYCLOTRON("exp_57_isochronous_spiral_cyclotron", "isochronous_cyc", "isochronous_avf"),
    SYNCHROTRON_FODO_RING("exp_58_synchrotron_fodo_and_lwfa", "synchrotron_lwfa", "fodo_synchrotron", "lwfa_wakefield"),
    DUAL_ROUTE_ISOTOPES("exp_59_reactor_rabbit_and_accel_target", "dual_isotopes", "reactor_rabbit", "accel_high_flux"),
    HOT_CELL_RADIOPHARMA("exp_60_hot_cell_hepa_and_qc", "hot_cell_qc", "clinical_vial_released"),
    PROTON_BRAGG_GANTRY("exp_61_proton_carbon_bragg_peak", "hadron_bragg", "bragg_zero_exit"),
    BNCT_CELLULAR_THERAPY("exp_62_bnct_boron_neutron_capture", "bnct_therapy", "bnct_qualified"),
    CSNS_SPALLATION_TOF("exp_63_csns_spallation_tof", "csns_spallation", "spallation_tof"),
    SSRF_UNDULATOR_BRAGG("exp_64_ssrf_undulator_bragg", "ssrf_xfel", "undulator_bragg"),
    ONION_COLLIDER_LAYERS("exp_65_onion_collider_layers", "onion_collider", "all_six_layers"),
    JUNO_REACTOR_NEUTRINOS("exp_66_juno_reactor_neutrinos", "juno_neutrino", "oscillation_ibd"),
    PANDAX_XENON_DARK_MATTER("exp_67_pandax_xenon_dark_matter", "pandax_dark_matter", "wimp_s1_s2"),
    LHAASO_PEV_COSMIC("exp_68_lhaaso_pev_cosmic_array", "lhaaso_eas", "pevatron_gamma"),
    HIAF_RIB_SUPERHEAVY("exp_69_hiaf_rib_and_superheavy", "hiaf_rib", "sn132_or_superheavy"),
    CLOSED_FUEL_PUREX_REPO("exp_70_closed_fuel_purex_repository", "closed_fuel_purex", "uf6_swu", "purex_mox", "geo_repository"),
    CONTAINMENT_AND_CORE_FQ("exp_71_containment_par_and_core_fq", "containment_safety", "passive_containment", "core_loading_fq"),
    MATERIALS_DPA_PIE("exp_72_nuclear_materials_dpa_pie", "materials_dpa_pie", "high_dpa_alloy"),
    IAEA_NUCLEAR_FORENSICS("exp_73_iaea_nuclear_forensics", "nuclear_forensics", "forensics_case_solved"),
    RADIOMETRIC_DATING_CLOCKS("exp_74_radiometric_dating_clocks", "radiometric_dating", "zircon_or_c14_age"),
    NUCLEAR_ASTROPHYSICS_NI56("exp_75_nuclear_astrophysics_ni56", "nuclear_astrophysics", "stellar_nucleosynthesis"),
    AEROSPACE_SEE_AND_NDT("exp_76_aerospace_see_and_dual_ndt", "aerospace_ndt", "tmr_radhard_see", "neutron_ndt_water"),
    NERVA_NUCLEAR_ROCKET("exp_77_nerva_nuclear_rocket", "nerva_rocket", "ntr_900s_lh2"),
    KILOPOWER_SPACE_REACTOR("exp_78_kilopower_space_reactor", "kilopower_lunar", "lunar_radiator_t4"),
    ADS_SUBCRITICAL_TRANSMUTATION("exp_79_ads_subcritical_transmutation", "ads_transmutation", "ads_minor_actinide"),
    MONUMENTAL_AND_QUIZ_MASTERY("exp_80_monumental_and_quiz_mastery", "monumental_mastery", "monumental_1to1", "physics_quiz_pass"),
    PET_CT_AND_SPECT("exp_81_pet_ct_and_spect_imaging", "pet_spect_imaging", "tof_pet_ct", "spect_collimated"),
    NEUTRON_CROSS_SECTION_DOPPLER("exp_82_neutron_cross_sections_doppler", "doppler_cross_section", "u238_doppler", "xe135_resonance"),
    CONTROL_ROOM_EMERGENCY_DRILLS("exp_83_control_room_emergency_drills", "emergency_eop_drills", "sro_licensed"),
    CLINICAL_AND_SRO_MASTERY("exp_84_clinical_medicine_and_sro_mastery", "grand_laureate_11", "medicine_sro_complete"),
    BUBBLE_CHAMBER_TRACKS("exp_85_bubble_chamber_and_gargamelle", "bubble_chamber_nobel", "pair_or_vee", "gargamelle_nc"),
    SUPER_K_AND_SNO("exp_86_super_k_and_sno_neutrinos", "super_k_sno_nobel", "super_k_upward", "sno_nc_100pct"),
    POUND_REBKA_MOSSBAUER("exp_87_mossbauer_pound_rebka_gravity", "mossbauer_gravity_nobel", "gravity_redshift_proven"),
    NOBEL_HALL_MASTERY("exp_88_nobel_hall_grand_synthesis", "nobel_grand_synthesis", "nobel_triad_complete"),
    SEMF_BINDING_CURVE("exp_89_semf_binding_energy_and_iron_wall", "semf_iron_wall", "fusion_or_fission", "iron_wall_fe56"),
    PENNING_TRAP_WEIGHING("exp_90_penning_trap_halo_and_cpt", "penning_trap_mass", "li11_halo", "sn132_or_cpt"),
    WU_PARITY_VIOLATION("exp_91_wu_1957_parity_violation", "wu_parity_1957", "b_up_asymmetry", "b_down_reversal"),
    QUANTUM_NUCLEAR_MASTERY("exp_92_quantum_nuclear_grand_mastery", "quantum_nuclear_synthesis", "quantum_triad_complete"),
    GAMMA_STERILIZATION_PLANT("exp_93_gamma_sterilization_zero_bq", "gamma_sterilization_14", "food_3kgy_zero_bq", "medical_25kgy_sal"),
    RADON_HOME_MITIGATION("exp_94_radon_home_mitigation", "radon_mitigation_14", "granite_detected", "subslab_safe_who"),
    DEEP_SPACE_MMRTG_BAY("exp_95_voyager_mmrtg_and_stirling", "mmrtg_stirling_14", "voyager_45yr", "stirling_26pct"),
    APPLIED_NUCLEAR_MASTERY("exp_96_applied_nuclear_mastery", "applied_nuclear_14", "applied_triad_complete"),
    COSMIC_MUOGRAPHY("exp_97_cosmic_muography_tomography", "muography_15", "khufu_big_void", "volcano_or_corium"),
    TRITIUM_CRYO_DISTILLATION("exp_98_tritium_breeding_and_24k_column", "tritium_cycle_15", "li6_tbr_above_105", "cryo_24k_dt_closed"),
    FIELD_INSTRUMENTS_AND_SCALE("exp_99_field_muon_and_scale_inspector", "field_tools_15", "muon_overburden_scan", "scale_1to1_audit"),
    CENTENNIAL_NUCLEAR_MASTERY("exp_100_centennial_grand_mastery", "centennial_100_15", "centennial_triad_complete"),
    // Stage 18 (16.0.0 Nuclear History, Natural Reactors & Deep-Time AMS -> 104 Guided Experiments!)
    OKLO_NATURAL_REACTOR("exp_101_oklo_natural_reactor", "oklo_natural_fission", "oklo_1_7ga", "oklo_geyser_clay"),
    CHICAGO_PILE_1942("exp_102_chicago_pile_1942", "chicago_pile_one", "cp1_critical", "cp1_scram_axe"),
    AMS_ULTRATRACE_ISOBARS("exp_103_ams_ultratrace_isobars", "ams_5mv_ultratrace", "ams_isobar_kill", "ams_al26_pu244"),
    NUCLEAR_HISTORY_MASTERY("exp_104_nuclear_history_mastery", "nuclear_history_hall", "all_history"),
    // Stage 19 (17.0.0 Precision Quantum Frontier -> 108 Guided Experiments!)
    NEUTRON_SANS_OPTICS("exp_105_cold_neutron_sans_optics", "neutron_sans_17", "sans_cold_ni58", "sans_mag_spin"),
    UCN_LIFETIME_PUZZLE("exp_106_ucn_magnetic_bottle_puzzle", "ucn_lifetime_17", "ucn_bottle_877", "ucn_beam_887"),
    MUON_G2_MAGIC_RING("exp_107_muon_g2_magic_momentum", "muon_g2_17", "g2_magic_wiggle", "g2_1to1_ring"),
    PRECISION_FRONTIER_MASTERY("exp_108_precision_frontier_mastery", "precision_hall_17", "all_precision"),
    // Stage 20 (18.0.0 Cosmos, Antimatter & Multimessenger Astrophysics -> 112 Guided Experiments, 20 Complete Stages!)
    ALPHA_G_ANTIMATTER_GRAVITY("exp_109_alpha_g_antimatter_gravity", "alpha_g_18", "antimatter_falls_down", "laser_1s2s_cpt"),
    GW170817_KILONOVA_RPROCESS("exp_110_gw170817_kilonova_and_sn1987a", "gw170817_18", "kilonova_gold", "sn1987a_co56"),
    SOLAR_CORE_PP_AND_CNO("exp_111_solar_core_pp_and_cno_fusion", "solar_core_18", "solar_be7_pp", "massive_cno_t17"),
    COSMOS_SUPREME_MASTERY("exp_112_cosmos_antimatter_grand_mastery", "cosmos_hall_18", "all_cosmos"),
    // Stage 21 (19.0.0 Nuclear Engineering Frontier Hall -> 116 Guided Experiments across 21 Stages!)
    MEDICAL_CYCLOTRON_HMINUS("exp_113_medical_cyclotron_hminus", "med_cyc_19", "f18_stripper_run", "ac225_alpha_run"),
    MSR_FLIBE_REDOX_SPARGING("exp_114_msr_flibe_redox_sparging", "msr_chem_19", "li7_redox_ok", "he_sparge_pa233"),
    DIVERTOR_DETACHMENT_ELM("exp_115_divertor_detachment_elm", "divertor_19", "radiative_detached", "rmp_elm_free"),
    ENGINEERING_FRONTIER_MASTERY("exp_116_engineering_frontier_mastery", "eng_hall_19", "all_eng_frontier"),
    // Stage 22 (20.0.0 Grand Sanctuary -> EXACT 120 Guided Experiments across 22 Complete Stages!)
    LEGEND_GE76_DOUBLE_BETA("exp_117_legend_ge76_double_beta", "legend_20", "legend_1e28_run", "legend_1to1_scale"),
    NEP_XENON_ION_PROPULSION("exp_118_nep_xenon_ion_propulsion", "nep_20", "nep_jupiter_ok", "nep_gridded_5600"),
    ITER_SPI_DISRUPTION_SHIELD("exp_119_iter_spi_disruption_shield", "spi_20", "spi_pellet_ok", "rosenbluth_safe"),
    GRAND_SANCTUARY_MASTERY("exp_120_grand_sanctuary_mastery", "grand_20_crown", "all_grand_20"),
    // Stage 23 (21.0.0 Quantum & Bio-Nuclear Frontiers -> 124 Guided Experiments across 23 Stages!)
    NUCLEAR_MRI_LARMOR_ZERO_DOSE("exp_121_nuclear_mri_larmor_zero_dose", "mri_21", "mri_t1_ok", "mri_t2_ok"),
    RADIOBIOLOGY_LET_RBE_HYPOXIA("exp_122_radiobiology_let_rbe_hypoxia", "radiobio_21", "let_window_ok", "c12_hypoxia_ok"),
    TH229_NUCLEAR_OPTICAL_CLOCK("exp_123_th229_nuclear_optical_clock", "th229_21", "th229_vuv_lock", "sub_mm_gravity"),
    QUANTUM_BIO_LAUREATE_124("exp_124_quantum_bio_grand_laureate", "qbio_21_crown", "all_qbio_21"),
    // Stage 24 (22.0.0 Nuclear Civilization Pavilion -> 128 Guided Experiments across 24 Complete Stages!)
    HEAVY_WATER_GIRDLER_SULFIDE("exp_125_heavy_water_girdler_sulfide", "d2o_22", "d2o_9975_ok", "d2o_1to1_tower"),
    ANEUTRONIC_FRC_DIRECT_POWER("exp_126_aneutronic_frc_direct_power", "frc_22", "dhe3_direct_ok", "pb11_hot_ion"),
    NUCLEAR_DESALINATION_CHP("exp_127_nuclear_desalination_chp", "desal_22", "med_zero_bq", "city_chp_82pct"),
    NUCLEAR_CIVILIZATION_CROWN_128("exp_128_nuclear_civilization_crown", "civ_22_crown", "all_civ_22");

    public static List<Experiment> stageOne() {
        return List.of(BACKGROUND, SHIELDING, CHART, HALF_LIFE, CRITICALITY, POWER);
    }

    public static List<Experiment> stageTwo() {
        return List.of(MEDICAL, IRRADIATION, RTG, TRACKS, POSITRON, RUTHERFORD, CYCLOTRON, FUEL_CYCLE);
    }

    public static List<Experiment> stageThree() {
        return List.of(TOKAMAK, DETECTORS, HIGGS);
    }

    public static List<Experiment> stageFour() {
        return List.of(PWR_LOOP, BWR_DIRECT, MSR_DRAIN, SFR_BREED,
                PHWR_NATURAL_U, VHTR_HYDROGEN, RBMK_VOID_SAFETY, GEN_IV_MASTERY,
                MAGNOX_AGR_CO2, SMR_AND_PRODUCTION);
    }

    public static List<Experiment> stageFive() {
        return List.of(GRAND_TOKAMAK, STELLARATOR_AND_ST, RFP_AND_MIRROR,
                LASER_ICF_IGNITION, Z_PINCH_PRESSURE, CRAFT_QUALIFICATION);
    }

    public static List<Experiment> stageSix() {
        return List.of(PLASTIC_AND_LSC, CRYSTAL_AND_OPTICS, MCA_CALIBRATION_ID, HIGH_Z_LYSO_BGO,
                GAS_DETECTORS_PLATEAU, HPGE_CRYO_DOUBLET, THREE_GEN_MASTERY,
                SEMICONDUCTOR_TRIAD, SEMICONDUCTOR_MASTERY);
    }

    public static List<Experiment> stageSeven() {
        return List.of(NEUTRON_BONNER_PSD, NIM_SHAPING_PET_VETO, RPS_PID_CONTROL, IC_FACILITY_MASTERY,
                UPSTREAM_REFINING_QA, MODERN_SPECS_CZT_SDD, TLD_OSL_DOSIMETRY, MWPC_GEM_MASTERY);
    }

    public static List<Experiment> stageEight() {
        return List.of(DOSIMETRY_PRIMARY_STANDARDS, ISO_PHANTOM_CALIBRATION, ACTIVITY_ABSOLUTE_METROLOGY,
                CLINICAL_WELL_AND_TCS, NEUTRON_METROLOGY_STANDARDS);
    }

    public static List<Experiment> stageNine() {
        return List.of(TANDEM_AND_SRF_LINAC, ISOCHRONOUS_CYCLOTRON, SYNCHROTRON_FODO_RING,
                DUAL_ROUTE_ISOTOPES, HOT_CELL_RADIOPHARMA, PROTON_BRAGG_GANTRY, BNCT_CELLULAR_THERAPY);
    }

    public static List<Experiment> stageTen() {
        return List.of(CSNS_SPALLATION_TOF, SSRF_UNDULATOR_BRAGG, ONION_COLLIDER_LAYERS,
                JUNO_REACTOR_NEUTRINOS, PANDAX_XENON_DARK_MATTER, LHAASO_PEV_COSMIC, HIAF_RIB_SUPERHEAVY);
    }

    public static List<Experiment> stageEleven() {
        return List.of(CLOSED_FUEL_PUREX_REPO, CONTAINMENT_AND_CORE_FQ, MATERIALS_DPA_PIE,
                IAEA_NUCLEAR_FORENSICS, RADIOMETRIC_DATING_CLOCKS, NUCLEAR_ASTROPHYSICS_NI56, AEROSPACE_SEE_AND_NDT);
    }

    public static List<Experiment> stageTwelve() {
        return List.of(NERVA_NUCLEAR_ROCKET, KILOPOWER_SPACE_REACTOR,
                ADS_SUBCRITICAL_TRANSMUTATION, MONUMENTAL_AND_QUIZ_MASTERY);
    }

    public static List<Experiment> stageThirteen() {
        return List.of(PET_CT_AND_SPECT, NEUTRON_CROSS_SECTION_DOPPLER,
                CONTROL_ROOM_EMERGENCY_DRILLS, CLINICAL_AND_SRO_MASTERY);
    }

    public static List<Experiment> stageFourteen() {
        return List.of(BUBBLE_CHAMBER_TRACKS, SUPER_K_AND_SNO,
                POUND_REBKA_MOSSBAUER, NOBEL_HALL_MASTERY);
    }

    public static List<Experiment> stageFifteen() {
        return List.of(SEMF_BINDING_CURVE, PENNING_TRAP_WEIGHING,
                WU_PARITY_VIOLATION, QUANTUM_NUCLEAR_MASTERY);
    }

    public static List<Experiment> stageSixteen() {
        return List.of(GAMMA_STERILIZATION_PLANT, RADON_HOME_MITIGATION,
                DEEP_SPACE_MMRTG_BAY, APPLIED_NUCLEAR_MASTERY);
    }

    public static List<Experiment> stageSeventeen() {
        return List.of(COSMIC_MUOGRAPHY, TRITIUM_CRYO_DISTILLATION,
                FIELD_INSTRUMENTS_AND_SCALE, CENTENNIAL_NUCLEAR_MASTERY);
    }

    public static List<Experiment> stageEighteen() {
        return List.of(OKLO_NATURAL_REACTOR, CHICAGO_PILE_1942,
                AMS_ULTRATRACE_ISOBARS, NUCLEAR_HISTORY_MASTERY);
    }

    public static List<Experiment> stageNineteen() {
        return List.of(NEUTRON_SANS_OPTICS, UCN_LIFETIME_PUZZLE,
                MUON_G2_MAGIC_RING, PRECISION_FRONTIER_MASTERY);
    }

    public static List<Experiment> stageTwenty() {
        return List.of(ALPHA_G_ANTIMATTER_GRAVITY, GW170817_KILONOVA_RPROCESS,
                SOLAR_CORE_PP_AND_CNO, COSMOS_SUPREME_MASTERY);
    }

    public static List<Experiment> stageTwentyOne() {
        return List.of(MEDICAL_CYCLOTRON_HMINUS, MSR_FLIBE_REDOX_SPARGING,
                DIVERTOR_DETACHMENT_ELM, ENGINEERING_FRONTIER_MASTERY);
    }

    public static List<Experiment> stageTwentyTwo() {
        return List.of(LEGEND_GE76_DOUBLE_BETA, NEP_XENON_ION_PROPULSION,
                ITER_SPI_DISRUPTION_SHIELD, GRAND_SANCTUARY_MASTERY);
    }

    public static List<Experiment> stageTwentyThree() {
        return List.of(NUCLEAR_MRI_LARMOR_ZERO_DOSE, RADIOBIOLOGY_LET_RBE_HYPOXIA,
                TH229_NUCLEAR_OPTICAL_CLOCK, QUANTUM_BIO_LAUREATE_124);
    }

    public static List<Experiment> stageTwentyFour() {
        return List.of(HEAVY_WATER_GIRDLER_SULFIDE, ANEUTRONIC_FRC_DIRECT_POWER,
                NUCLEAR_DESALINATION_CHP, NUCLEAR_CIVILIZATION_CROWN_128);
    }

    public static List<Experiment> stageOneToThree() {
        return List.of(BACKGROUND, SHIELDING, CHART, HALF_LIFE, CRITICALITY, POWER,
                MEDICAL, IRRADIATION, RTG, TRACKS, POSITRON, RUTHERFORD, CYCLOTRON, FUEL_CYCLE,
                TOKAMAK, DETECTORS, HIGGS);
    }

    public final String id;
    public final String article;
    public final List<String> criteria;

    Experiment(String id, String article, String... criteria) {
        this.id = id;
        this.article = article;
        this.criteria = List.of(criteria);
    }

    public ResourceLocation advancement() {
        return NucleoLab.id("experiments/" + id);
    }
}
