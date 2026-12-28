package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.resources.ResourceLocation;

/**
 * 85 Visible Vanilla-Style Achievements (L Key -> "NucleoLab Achievements / 核理成就殿堂")
 * with TASK / GOAL / CHALLENGE frames, toast popups, chat announcements for challenges, and real XP rewards!
 */
public enum NuclearAchievement {
    // 1. Radiation, Decay & Nuclide Cartography
    ALARA_INITIATE("alara_initiate", null, AdvancementType.TASK, 25),
    THREE_CHANNEL_SHIELD("three_channel_shield", ALARA_INITIATE, AdvancementType.GOAL, 50),
    NUCLIDE_EXPLORER_25("nuclide_explorer_25", THREE_CHANNEL_SHIELD, AdvancementType.GOAL, 150),
    NUCLIDE_CARTOGRAPHER_52("nuclide_cartographer_52", NUCLIDE_EXPLORER_25, AdvancementType.CHALLENGE, 500),
    EXOSUIT_GUARDIAN("exosuit_guardian", THREE_CHANNEL_SHIELD, AdvancementType.GOAL, 100),
    COSMOGENIC_ICE_CORE_CLOCK("cosmogenic_ice_core_clock", NUCLIDE_EXPLORER_25, AdvancementType.GOAL, 100),
    TARGETED_ALPHA_THERAPY("targeted_alpha_therapy", COSMOGENIC_ICE_CORE_CLOCK, AdvancementType.GOAL, 140),

    // 2. Fission Reactors, Cross-Sections, Safety & Closed Fuel Cycle
    BLUE_CHERENKOV("blue_cherenkov", null, AdvancementType.TASK, 40),
    MONUMENTAL_PWR_ENGINEER("monumental_pwr_engineer", BLUE_CHERENKOV, AdvancementType.GOAL, 80),
    GEN_IV_INNOVATOR("gen_iv_innovator", MONUMENTAL_PWR_ENGINEER, AdvancementType.GOAL, 150),
    FISSION_FLEET_ADMIRAL("fission_fleet_admiral", GEN_IV_INNOVATOR, AdvancementType.CHALLENGE, 350),
    ZERO_AC_SBO_SURVIVOR("zero_ac_sbo_survivor", MONUMENTAL_PWR_ENGINEER, AdvancementType.GOAL, 120),
    CLOSED_CYCLE_PUREX("closed_cycle_purex", ZERO_AC_SBO_SURVIVOR, AdvancementType.GOAL, 150),
    DOPPLER_NEGATIVE_FEEDBACK("doppler_negative_feedback", BLUE_CHERENKOV, AdvancementType.GOAL, 120),
    XENON_POISON_SPECTRUM("xenon_poison_spectrum", DOPPLER_NEGATIVE_FEEDBACK, AdvancementType.GOAL, 100),
    MATERIALS_100_DPA_SURVIVOR("materials_100_dpa_survivor", CLOSED_CYCLE_PUREX, AdvancementType.GOAL, 140),
    SENIOR_REACTOR_OPERATOR("senior_reactor_operator", ZERO_AC_SBO_SURVIVOR, AdvancementType.GOAL, 200),
    ZERO_ERROR_EOP_COMMANDER("zero_error_eop_commander", SENIOR_REACTOR_OPERATOR, AdvancementType.CHALLENGE, 400),

    // 3. Fusion, Space Nuclear & ADS Transmutation
    LAWSON_BREAKEVEN("lawson_breakeven", null, AdvancementType.TASK, 60),
    GRAND_FUSION_PIONEER("grand_fusion_pioneer", LAWSON_BREAKEVEN, AdvancementType.CHALLENGE, 350),
    MARS_IN_115_DAYS("mars_in_115_days", LAWSON_BREAKEVEN, AdvancementType.GOAL, 150),
    LUNAR_NIGHT_KILOPOWER("lunar_night_kilopower", MARS_IN_115_DAYS, AdvancementType.GOAL, 120),
    WASTE_TO_300_YEARS_ADS("waste_to_300_years_ads", LUNAR_NIGHT_KILOPOWER, AdvancementType.CHALLENGE, 300),
    TMR_RAD_HARD_ENGINEER("tmr_rad_hard_engineer", MARS_IN_115_DAYS, AdvancementType.GOAL, 120),

    // 4. Radiation Detectors, Nuclear Medicine, I&C & National Metrology
    GAMMA_SPECTROSCOPIST("gamma_spectroscopist", null, AdvancementType.TASK, 50),
    SPLIT_U235_RA226_DOUBLET("split_u235_ra226_doublet", GAMMA_SPECTROSCOPIST, AdvancementType.GOAL, 120),
    SAFETY_RPS_VOTER("safety_rps_voter", SPLIT_U235_RA226_DOUBLET, AdvancementType.GOAL, 100),
    ALL_22_DETECTOR_MASTER("all_22_detector_master", SAFETY_RPS_VOTER, AdvancementType.CHALLENGE, 400),
    NATIONAL_METROLOGIST("national_metrologist", GAMMA_SPECTROSCOPIST, AdvancementType.GOAL, 150),
    BRAGG_ZERO_EXIT_SURGEON("bragg_zero_exit_surgeon", NATIONAL_METROLOGIST, AdvancementType.GOAL, 150),
    PET_CT_TOF_RADIOLOGIST("pet_ct_tof_radiologist", BRAGG_ZERO_EXIT_SURGEON, AdvancementType.GOAL, 150),
    SPECT_VS_PET_SENSITIVITY("spect_vs_pet_sensitivity", PET_CT_TOF_RADIOLOGIST, AdvancementType.GOAL, 120),
    DUAL_BEAM_NDT_INSPECTOR("dual_beam_ndt_inspector", NATIONAL_METROLOGIST, AdvancementType.GOAL, 120),

    // 5. Megascience, Forensics, Astrophysics, 1:1 Monuments & Grand Laureate Mastery
    STANDARD_MODEL_17("standard_model_17", null, AdvancementType.CHALLENGE, 350),
    CSNS_SPALLATION_DIRECTOR("csns_spallation_director", STANDARD_MODEL_17, AdvancementType.GOAL, 130),
    SSRF_XFEL_PHOTON_MASTER("ssrf_xfel_photon_master", CSNS_SPALLATION_DIRECTOR, AdvancementType.GOAL, 130),
    LHAASO_PEVATRON_HUNTER("lhaaso_pevatron_hunter", SSRF_XFEL_PHOTON_MASTER, AdvancementType.GOAL, 140),
    ISLAND_OF_STABILITY("island_of_stability", STANDARD_MODEL_17, AdvancementType.GOAL, 150),
    DEEP_UNDERGROUND_HUNTER("deep_underground_hunter", STANDARD_MODEL_17, AdvancementType.GOAL, 120),
    IAEA_CHIEF_INSPECTOR("iaea_chief_inspector", DEEP_UNDERGROUND_HUNTER, AdvancementType.GOAL, 120),
    FOUR_POINT_FIVE_GYR("four_point_five_gyr", IAEA_CHIEF_INSPECTOR, AdvancementType.GOAL, 120),
    MONUMENTAL_ONE_TO_ONE("monumental_one_to_one", ISLAND_OF_STABILITY, AdvancementType.CHALLENGE, 250),
    PHYSICS_QUIZ_CHAMPION("physics_quiz_champion", FOUR_POINT_FIVE_GYR, AdvancementType.GOAL, 150),
    NUCLEOLAB_ACADEMICIAN_80("nucleolab_academician_80", MONUMENTAL_ONE_TO_ONE, AdvancementType.CHALLENGE, 1000),
    GRAND_LAUREATE_84("grand_laureate_84", NUCLEOLAB_ACADEMICIAN_80, AdvancementType.CHALLENGE, 1500),
    // 6. 12.0.0 Nobel Hall of Nuclear & Particle Physics (+10 Achievements -> 55 Total!)
    BUBBLE_PAIR_SPIRALS("bubble_pair_spirals", STANDARD_MODEL_17, AdvancementType.GOAL, 120),
    GARGAMELLE_NEUTRAL_CURRENT("gargamelle_neutral_current", BUBBLE_PAIR_SPIRALS, AdvancementType.CHALLENGE, 250),
    SUPER_K_CHERENKOV_RING("super_k_cherenkov_ring", DEEP_UNDERGROUND_HUNTER, AdvancementType.GOAL, 150),
    SNO_SOLAR_NEUTRINO_SOLVED("sno_solar_neutrino_solved", SUPER_K_CHERENKOV_RING, AdvancementType.CHALLENGE, 300),
    MOSSBAUER_RECOILLESS_FE57("mossbauer_recoilless_fe57", FOUR_POINT_FIVE_GYR, AdvancementType.GOAL, 140),
    POUND_REBKA_GRAVITY_SHIFT("pound_rebka_gravity_shift", MOSSBAUER_RECOILLESS_FE57, AdvancementType.CHALLENGE, 350),
    QUASISTABLE_BISMUTH_209("quasistable_bismuth_209", TARGETED_ALPHA_THERAPY, AdvancementType.GOAL, 120),
    DEEP_OCEAN_ARGON_39("deep_ocean_argon_39", COSMOGENIC_ICE_CORE_CLOCK, AdvancementType.GOAL, 120),
    ARCHITECT_SCALE_INSPECTOR("architect_scale_inspector", MONUMENTAL_ONE_TO_ONE, AdvancementType.GOAL, 150),
    NOBEL_LAUREATE_88("nobel_laureate_88", GRAND_LAUREATE_84, AdvancementType.CHALLENGE, 2000),
    // 7. 13.0.0 Quantum & Precision Nuclear Physics Institute (+10 Achievements -> 65 Total!)
    SEMF_BINDING_CURVE_MASTER("semf_binding_curve_master", BLUE_CHERENKOV, AdvancementType.GOAL, 120),
    IRON_PEAK_SUPERNOVA_WALL("iron_peak_supernova_wall", SEMF_BINDING_CURVE_MASTER, AdvancementType.GOAL, 150),
    PENNING_TRAP_PPB("penning_trap_ppb", ISLAND_OF_STABILITY, AdvancementType.GOAL, 150),
    LI11_NEUTRON_HALO("li11_neutron_halo", PENNING_TRAP_PPB, AdvancementType.GOAL, 160),
    DOUBLY_MAGIC_SN132("doubly_magic_sn132", PENNING_TRAP_PPB, AdvancementType.GOAL, 160),
    ANTIPROTON_CPT_SYMMETRY("antiproton_cpt_symmetry", PENNING_TRAP_PPB, AdvancementType.CHALLENGE, 300),
    WU_CRYO_10MK_SPIN("wu_cryo_10mk_spin", GARGAMELLE_NEUTRAL_CURRENT, AdvancementType.GOAL, 160),
    WU_PARITY_BROKEN_1957("wu_parity_broken_1957", WU_CRYO_10MK_SPIN, AdvancementType.CHALLENGE, 350),
    ALARA_EMERGENCY_MEDIC("alara_emergency_medic", EXOSUIT_GUARDIAN, AdvancementType.TASK, 100),
    QUANTUM_LAUREATE_92("quantum_laureate_92", NOBEL_LAUREATE_88, AdvancementType.CHALLENGE, 2500),
    // 8. 14.0.0 Applied Nuclear Industry, Radon Safety & Deep-Space RTG Bay (+10 Achievements -> 75 Total!)
    FOOD_ZERO_INDUCED_BQ("food_zero_induced_bq", ALARA_INITIATE, AdvancementType.GOAL, 120),
    STERILE_25KGY_MEDICAL("sterile_25kgy_medical", FOOD_ZERO_INDUCED_BQ, AdvancementType.GOAL, 150),
    RADON_BASEMENT_DETECTIVE("radon_basement_detective", THREE_CHANNEL_SHIELD, AdvancementType.TASK, 100),
    SUBSLAB_RADON_GUARDIAN("subslab_radon_guardian", RADON_BASEMENT_DETECTIVE, AdvancementType.GOAL, 160),
    PO210_ALPHA_PROGENY("po210_alpha_progeny", SUBSLAB_RADON_GUARDIAN, AdvancementType.GOAL, 140),
    VOYAGER_45YR_MMRTG("voyager_45yr_mmrtg", LUNAR_NIGHT_KILOPOWER, AdvancementType.GOAL, 180),
    STIRLING_26PCT_RTG("stirling_26pct_rtg", VOYAGER_45YR_MMRTG, AdvancementType.GOAL, 180),
    AM241_CENTURY_BATTERY("am241_century_battery", VOYAGER_45YR_MMRTG, AdvancementType.GOAL, 150),
    IR192_WELD_INSPECTOR("ir192_weld_inspector", DUAL_BEAM_NDT_INSPECTOR, AdvancementType.GOAL, 140),
    APPLIED_LAUREATE_96("applied_laureate_96", QUANTUM_LAUREATE_92, AdvancementType.CHALLENGE, 3000),
    // 9. 15.0.0 Centennial Capstone (+10 Achievements -> 85 Total!)
    SCANPYRAMIDS_BIG_VOID("scanpyramids_big_void", LHAASO_PEVATRON_HUNTER, AdvancementType.GOAL, 180),
    VOLCANO_CORIUM_MUOGRAPHY("volcano_corium_muography", SCANPYRAMIDS_BIG_VOID, AdvancementType.GOAL, 180),
    COSMIC_MUON_SURVEYOR("cosmic_muon_surveyor", ALARA_INITIATE, AdvancementType.TASK, 100),
    LI6_TRITIUM_BREEDER("li6_tritium_breeder", GRAND_FUSION_PIONEER, AdvancementType.GOAL, 160),
    CRYO_24K_DISTILLATION("cryo_24k_distillation", LI6_TRITIUM_BREEDER, AdvancementType.GOAL, 200),
    DOUBLY_MAGIC_HE4_ASH("doubly_magic_he4_ash", SEMF_BINDING_CURVE_MASTER, AdvancementType.GOAL, 140),
    ZRCO_HYDRIDE_SAFETY("zrco_hydride_safety", CRYO_24K_DISTILLATION, AdvancementType.GOAL, 150),
    NUCLIDE_CARTOGRAPHER_64("nuclide_cartographer_64", NUCLIDE_CARTOGRAPHER_52, AdvancementType.CHALLENGE, 1000),
    MONUMENTAL_21_ARCHITECT("monumental_21_architect", ARCHITECT_SCALE_INSPECTOR, AdvancementType.CHALLENGE, 500),
    CENTENNIAL_100_LAUREATE("centennial_100_laureate", APPLIED_LAUREATE_96, AdvancementType.CHALLENGE, 5000),
    // 10. 16.0.0 Nuclear History, Natural Reactors & Deep-Time AMS (+15 Achievements -> 100/100 EXACT Achievement Hall!)
    OKLO_1_7GA_CRITICALITY("oklo_1_7ga_criticality", BLUE_CHERENKOV, AdvancementType.GOAL, 160),
    OKLO_GEYSER_SELF_REGULATION("oklo_geyser_self_regulation", OKLO_1_7GA_CRITICALITY, AdvancementType.GOAL, 180),
    OKLO_CLAY_CONTAINMENT("oklo_clay_containment", OKLO_GEYSER_SELF_REGULATION, AdvancementType.GOAL, 160),
    GEOCHRON_FIELD_HAMMER("geochron_field_hammer", ALARA_INITIATE, AdvancementType.TASK, 100),
    CP1_AGOT_PURE_GRAPHITE("cp1_agot_pure_graphite", BLUE_CHERENKOV, AdvancementType.GOAL, 150),
    CP1_FIRST_CHAIN_REACTION("cp1_first_chain_reaction", CP1_AGOT_PURE_GRAPHITE, AdvancementType.CHALLENGE, 350),
    CP1_SCRAM_AXE_MAN("cp1_scram_axe_man", CP1_FIRST_CHAIN_REACTION, AdvancementType.GOAL, 160),
    AMS_NEGATIVE_ION_N14_KILL("ams_negative_ion_n14_kill", FOUR_POINT_FIVE_GYR, AdvancementType.GOAL, 160),
    AMS_5MV_MOLECULAR_SHATTER("ams_5mv_molecular_shatter", AMS_NEGATIVE_ION_N14_KILL, AdvancementType.GOAL, 180),
    AMS_AL26_EARLY_SOLAR_HEAT("ams_al26_early_solar_heat", AMS_5MV_MOLECULAR_SHATTER, AdvancementType.GOAL, 200),
    AMS_PU244_KILONOVA_TRACER("ams_pu244_kilonova_tracer", AMS_AL26_EARLY_SOLAR_HEAT, AdvancementType.CHALLENGE, 350),
    NUCLIDE_CARTOGRAPHER_66("nuclide_cartographer_66", NUCLIDE_CARTOGRAPHER_64, AdvancementType.CHALLENGE, 1200),
    MONUMENTAL_24_ARCHITECT("monumental_24_architect", MONUMENTAL_21_ARCHITECT, AdvancementType.CHALLENGE, 600),
    QUIZ_90_SCHOLAR("quiz_90_scholar", PHYSICS_QUIZ_CHAMPION, AdvancementType.GOAL, 250),
    GRAND_HISTORIAN_104("grand_historian_104", CENTENNIAL_100_LAUREATE, AdvancementType.CHALLENGE, 6000),
    // 11. 17.0.0 Precision Quantum Frontier (+10 Achievements -> 110 Total!)
    COLD_NEUTRON_SANS_HYDROGEN("cold_neutron_sans_hydrogen", CSNS_SPALLATION_DIRECTOR, AdvancementType.GOAL, 170),
    POLARIZED_SPIN_VORTEX("polarized_spin_vortex", COLD_NEUTRON_SANS_HYDROGEN, AdvancementType.GOAL, 190),
    UCN_BOTTLE_877S("ucn_bottle_877s", PENNING_TRAP_PPB, AdvancementType.GOAL, 180),
    NEUTRON_LIFETIME_10S_PUZZLE("neutron_lifetime_10s_puzzle", UCN_BOTTLE_877S, AdvancementType.CHALLENGE, 380),
    MUON_G2_MAGIC_MOMENTUM("muon_g2_magic_momentum", WU_PARITY_BROKEN_1957, AdvancementType.CHALLENGE, 400),
    NEUTRON_SPIN_NAVIGATOR("neutron_spin_navigator", GEOCHRON_FIELD_HAMMER, AdvancementType.TASK, 110),
    NUCLIDE_CARTOGRAPHER_68("nuclide_cartographer_68", NUCLIDE_CARTOGRAPHER_66, AdvancementType.CHALLENGE, 1400),
    MONUMENTAL_27_ARCHITECT("monumental_27_architect", MONUMENTAL_24_ARCHITECT, AdvancementType.CHALLENGE, 750),
    QUIZ_100_CENTURION("quiz_100_centurion", QUIZ_90_SCHOLAR, AdvancementType.CHALLENGE, 500),
    PRECISION_LAUREATE_108("precision_laureate_108", GRAND_HISTORIAN_104, AdvancementType.CHALLENGE, 7500),
    // 12. 18.0.0 Cosmos, Antimatter & Multimessenger Astrophysics (+10 Achievements -> EXACT 120 Achievements!)
    ALPHA_G_ANTIMATTER_FALLS_DOWN("alpha_g_antimatter_falls_down", ANTIPROTON_CPT_SYMMETRY, AdvancementType.CHALLENGE, 400),
    ANTIHYDROGEN_1S2S_CPT("antihydrogen_1s2s_cpt", ALPHA_G_ANTIMATTER_FALLS_DOWN, AdvancementType.GOAL, 220),
    ANTIMATTER_FLASK_GUARDIAN("antimatter_flask_guardian", NEUTRON_SPIN_NAVIGATOR, AdvancementType.TASK, 120),
    GW170817_KILONOVA_GOLD("gw170817_kilonova_gold", AMS_PU244_KILONOVA_TRACER, AdvancementType.CHALLENGE, 450),
    SN1987A_CO56_LIGHTCURVE("sn1987a_co56_lightcurve", IRON_PEAK_SUPERNOVA_WALL, AdvancementType.GOAL, 200),
    BOREXINO_BE7_SOLAR_PP("borexino_be7_solar_pp", SNO_SOLAR_NEUTRINO_SOLVED, AdvancementType.GOAL, 220),
    MASSIVE_STAR_CNO_T17("massive_star_cno_t17", BOREXINO_BE7_SOLAR_PP, AdvancementType.GOAL, 240),
    NUCLIDE_CARTOGRAPHER_70("nuclide_cartographer_70", NUCLIDE_CARTOGRAPHER_68, AdvancementType.CHALLENGE, 1600),
    MONUMENTAL_30_ARCHITECT("monumental_30_architect", MONUMENTAL_27_ARCHITECT, AdvancementType.CHALLENGE, 1000),
    COSMOS_SUPREME_LAUREATE_112("cosmos_supreme_laureate_112", PRECISION_LAUREATE_108, AdvancementType.CHALLENGE, 10000),
    // 13. 19.0.0 Nuclear Engineering Frontier Hall (+10 Achievements -> EXACT 130 Achievements!)
    HMINUS_STRIPPER_CYCLOTRON("hminus_stripper_cyclotron", PET_CT_TOF_RADIOLOGIST, AdvancementType.GOAL, 220),
    AC225_ALPHA_CYCLOTRON("ac225_alpha_cyclotron", HMINUS_STRIPPER_CYCLOTRON, AdvancementType.GOAL, 250),
    MSR_FLIBE_REDOX_MASTER("msr_flibe_redox_master", GEN_IV_INNOVATOR, AdvancementType.GOAL, 240),
    MSR_XENON_SPARGING_ZERO_PIT("msr_xenon_sparging_zero_pit", MSR_FLIBE_REDOX_MASTER, AdvancementType.CHALLENGE, 400),
    DIVERTOR_RADIATIVE_DETACHMENT("divertor_radiative_detachment", GRAND_FUSION_PIONEER, AdvancementType.GOAL, 260),
    RMP_ELM_SUPPRESSION_MASTER("rmp_elm_suppression_master", DIVERTOR_RADIATIVE_DETACHMENT, AdvancementType.CHALLENGE, 450),
    ALARA_WRIST_DOSIMETER("alara_wrist_dosimeter", ANTIMATTER_FLASK_GUARDIAN, AdvancementType.TASK, 120),
    NUCLIDE_CARTOGRAPHER_72("nuclide_cartographer_72", NUCLIDE_CARTOGRAPHER_70, AdvancementType.CHALLENGE, 1800),
    MONUMENTAL_33_ARCHITECT("monumental_33_architect", MONUMENTAL_30_ARCHITECT, AdvancementType.CHALLENGE, 1200),
    ENGINEERING_SUPREME_116("engineering_supreme_116", COSMOS_SUPREME_LAUREATE_112, AdvancementType.CHALLENGE, 12000),
    // 14. 20.0.0 Grand Sanctuary (+10 Achievements -> EXACT 140 Achievements!)
    LEGEND_GE76_MAJORANA("legend_ge76_majorana", DEEP_UNDERGROUND_HUNTER, AdvancementType.CHALLENGE, 450),
    CDEX_LAR_PSD_ZERO_BG("cdex_lar_psd_zero_bg", LEGEND_GE76_MAJORANA, AdvancementType.GOAL, 260),
    NEP_JUPITER_1MWE_HALL("nep_jupiter_1mwe_hall", MARS_IN_115_DAYS, AdvancementType.GOAL, 260),
    NEP_GRIDDED_ION_5600S("nep_gridded_ion_5600s", NEP_JUPITER_1MWE_HALL, AdvancementType.CHALLENGE, 420),
    ITER_SPI_DISRUPTION_SHIELD("iter_spi_disruption_shield", RMP_ELM_SUPPRESSION_MASTER, AdvancementType.GOAL, 280),
    ROSENBLUTH_RUNAWAY_KILLER("rosenbluth_runaway_killer", ITER_SPI_DISRUPTION_SHIELD, AdvancementType.CHALLENGE, 480),
    FACILITY_SURVEY_TABLET_AUDITOR("facility_survey_tablet_auditor", ALARA_WRIST_DOSIMETER, AdvancementType.TASK, 140),
    NUCLIDE_CARTOGRAPHER_75("nuclide_cartographer_75", NUCLIDE_CARTOGRAPHER_72, AdvancementType.CHALLENGE, 2000),
    MONUMENTAL_36_ARCHITECT("monumental_36_architect", MONUMENTAL_33_ARCHITECT, AdvancementType.CHALLENGE, 1500),
    GRAND_SANCTUARY_120_LAUREATE("grand_sanctuary_120_laureate", ENGINEERING_SUPREME_116, AdvancementType.CHALLENGE, 15000),
    // 15. 21.0.0 Quantum & Bio-Nuclear Frontiers (+10 Achievements -> EXACT 150 Achievements!)
    MRI_ZERO_IONIZING_LARMOR("mri_zero_ionizing_larmor", PET_CT_TOF_RADIOLOGIST, AdvancementType.GOAL, 260),
    MRI_T2_FLUID_CONTRAST("mri_t2_fluid_contrast", MRI_ZERO_IONIZING_LARMOR, AdvancementType.GOAL, 240),
    RADIOBIOLOGY_LQ_FRACTIONATION("radiobiology_lq_fractionation", BRAGG_ZERO_EXIT_SURGEON, AdvancementType.GOAL, 260),
    HIGH_LET_HYPOXIA_CONQUEROR("high_let_hypoxia_conqueror", RADIOBIOLOGY_LQ_FRACTIONATION, AdvancementType.CHALLENGE, 480),
    TH229_VUV_NUCLEAR_CLOCK("th229_vuv_nuclear_clock", POUND_REBKA_GRAVITY_SHIFT, AdvancementType.CHALLENGE, 520),
    SUB_MILLIMETER_GRAVITY_CLOCK("sub_millimeter_gravity_clock", TH229_VUV_NUCLEAR_CLOCK, AdvancementType.CHALLENGE, 580),
    FIVE_GAUSS_MAGNET_SENTINEL("five_gauss_magnet_sentinel", FACILITY_SURVEY_TABLET_AUDITOR, AdvancementType.TASK, 150),
    NUCLIDE_CARTOGRAPHER_78("nuclide_cartographer_78", NUCLIDE_CARTOGRAPHER_75, AdvancementType.CHALLENGE, 2500),
    MONUMENTAL_39_ARCHITECT("monumental_39_architect", MONUMENTAL_36_ARCHITECT, AdvancementType.CHALLENGE, 1800),
    QUANTUM_BIO_150_LAUREATE("quantum_bio_150_laureate", GRAND_SANCTUARY_120_LAUREATE, AdvancementType.CHALLENGE, 20000),
    // 16. 22.0.0 Nuclear Civilization & Extreme Frontier Pavilion (+10 Achievements -> EXACT 160 Achievements!)
    GIRDLER_SULFIDE_D2O_9975("girdler_sulfide_d2o_9975", MONUMENTAL_PWR_ENGINEER, AdvancementType.GOAL, 260),
    CANDU_HEAVY_WATER_TOWER("candu_heavy_water_tower", GIRDLER_SULFIDE_D2O_9975, AdvancementType.GOAL, 280),
    DHE3_ANEUTRONIC_DIRECT("dhe3_aneutronic_direct", GRAND_FUSION_PIONEER, AdvancementType.GOAL, 300),
    PB11_BREMSSTRAHLUNG_SLAYER("pb11_bremsstrahlung_slayer", DHE3_ANEUTRONIC_DIRECT, AdvancementType.CHALLENGE, 520),
    MED_ZERO_BQ_DESALINATION("med_zero_bq_desalination", MONUMENTAL_PWR_ENGINEER, AdvancementType.GOAL, 260),
    WARM_NUCLEAR_CITY_CHP("warm_nuclear_city_chp", MED_ZERO_BQ_DESALINATION, AdvancementType.GOAL, 300),
    WHO_TRITIUM_WATER_GUARDIAN("who_tritium_water_guardian", FIVE_GAUSS_MAGNET_SENTINEL, AdvancementType.TASK, 160),
    NUCLIDE_CARTOGRAPHER_80("nuclide_cartographer_80", NUCLIDE_CARTOGRAPHER_78, AdvancementType.CHALLENGE, 3000),
    MONUMENTAL_42_ARCHITECT("monumental_42_architect", MONUMENTAL_39_ARCHITECT, AdvancementType.CHALLENGE, 2400),
    NUCLEAR_CIVILIZATION_160_CROWN("nuclear_civilization_160_crown", QUANTUM_BIO_150_LAUREATE, AdvancementType.CHALLENGE, 25000);

    public static final ResourceLocation ROOT = NucleoLab.id("achievements/root");

    public final String id;
    public final NuclearAchievement parent;
    public final AdvancementType frame;
    public final int xpReward;

    NuclearAchievement(String id, NuclearAchievement parent, AdvancementType frame, int xpReward) {
        this.id = id;
        this.parent = parent;
        this.frame = frame;
        this.xpReward = xpReward;
    }

    public ResourceLocation advancementId() {
        return NucleoLab.id("achievements/" + id);
    }
}
