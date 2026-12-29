package com.nucleolab.machine;

import static com.nucleolab.machine.InstrumentPixels.*;

/** One pixel-space description for the baked model, picking and physical contact. */
public final class InstrumentGeometry {
    private InstrumentGeometry() {}

    @FunctionalInterface
    public interface Parts {
        void part(float x, float y, float z, float u, float v, float w, String finish, float tilt);
    }

    public static void describe(String type, Parts m) {
        // All coordinates use the 16 px grid. No element extends into a neighbour.
        if (type.equals("cloud_chamber")) {
            box(m, 0, 0, 0, 16, 14, 16, "basin");
            for (int edge : new int[]{0, 14}) {
                box(m, edge, 14, 0, edge + 2, 16, 16, "bottom");
                box(m, 2, 14, edge, 14, 16, edge + 2, "bottom");
            }
            return;
        }
        if (type.equals("spent_fuel_rack")) {
            for (int y : new int[]{0, 13}) box(m, 0, y, 0, 16, y + 3, 16, "plate");
            for (int x : new int[]{1, 6, 11}) for (int z : new int[]{1, 6, 11})
                box(m, x, 3, z, x + 4, 13, z + 4, "side");
            return;
        }
        var p = new InstrumentPixels();
        switch (type) {
            case "farmer_jig","p10_jig","gm_jig","sbd_jig","pin_jig","diamond_jig" -> DetectorPixels.fixture(p,type);
            case "nim_shaper" -> DetectorPixels.bin(p,1);
            case "nim_pair" -> DetectorPixels.bin(p,2);
            case "nim_veto" -> DetectorPixels.bin(p,3);
            case "mca_nai" -> DetectorPixels.analyzer(p,1);
            case "mca_ore" -> DetectorPixels.analyzer(p,2);
            case "mca_vial" -> DetectorPixels.analyzer(p,3);
            case "mca_alpha" -> DetectorPixels.analyzer(p,4);
            case "isotope_rabbit", "source_assay", "isotope_cell_press", "isotope_power_dock",
                    "transmission_gauge", "transmission_receiver" -> IsotopePixels.draw(type, p);
            case "nuclide_analyzer" -> nuclideAnalyzer(p);
            case "pool_reactor_controller" -> poolReactorController(p);
            case "medical_isotope_generator" -> medicalIsotopeGenerator(p);
            case "gamma_irradiator" -> gammaIrradiator(p);
            case "rtg_generator" -> rtgGenerator(p);
            case "cyclotron" -> cyclotron(p);
            case "rutherford_bench" -> rutherfordBench(p);
            case "gas_centrifuge" -> gasCentrifuge(p);
            case "vitrification_kiln" -> vitrificationKiln(p);
            case "tokamak_controller" -> tokamakController(p);
            case "fusion_facility_controller" -> fusionFacilityController(p);
            case "laser_icf_controller" -> laserIcfController(p);
            case "z_pinch_controller" -> zPinchController(p);
            case "craft_platform_controller" -> craftPlatformController(p);
            case "mca_spectrometer_controller" -> mcaSpectrometerController(p);
            case "gas_tube_fabricator" -> gasTubeFabricator(p);
            case "gas_detector_test_bench" -> gasDetectorTestBench(p);
            case "hpge_cryostat_controller" -> hpgeCryostatController(p);
            case "cvd_reactor_controller" -> cvdReactorController(p);
            case "semiconductor_fab_bench" -> semiconductorFabBench(p);
            case "semiconductor_test_bench" -> semiconductorTestBench(p);
            case "crystal_furnace_controller" -> crystalFurnaceController(p);
            case "polymerization_bench" -> polymerizationBench(p);
            case "optical_polishing_bench" -> opticalPolishingBench(p);
            case "glovebox_assembly_bench" -> gloveboxAssemblyBench(p);
            case "neutron_detector_bench" -> neutronDetectorBench(p);
            case "nim_electronics_crate" -> nimElectronicsCrate(p);
            case "rps_voting_cabinet" -> rpsVotingCabinet(p);
            case "auto_crdm_controller" -> autoCrdmController(p);
            case "area_radiation_monitor" -> areaRadiationMonitor(p);
            case "control_room_console" -> controlRoomConsole(p);
            case "zone_refining_furnace" -> zoneRefiningFurnace(p);
            case "optoelectronics_fab_bench" -> optoelectronicsFabBench(p);
            case "metrology_characterization_bench" -> metrologyCharacterizationBench(p);
            case "czt_collimator" -> {
                p.plinth(PORCELAIN,16,14,3);
                p.box(GRAPHITE,1,3,3,14,1,10);
                p.drum(TEAL,6,4,6,8,1);
                p.drum(GOLD,6,5,6,4,1);
                p.box(ALLOY,3,4,10,6,9,3);
                p.box(TEAL,3,10,3,6,4,9);
                p.box(GRAPHITE,4,9,4,4,1,4);
                p.ring(STEEL,6,7,6,4,2,2);
                p.box(STEEL,11,4,4,4,6,8);
                p.panel(11,5,3,4,4);
                p.box(TRACE,12,10,5,2,1,1);
            }
            case "labr_phototube" -> {
                p.plinth(PORCELAIN,16,14,3);
                for(int x:new int[]{6,12})p.box(STEEL,x,3,4,2,6,8);
                p.barrel(GRAPHITE,4,9,8,8,0,11);
                p.barrel(GOLD,4,9,8,10,0,1);
                p.barrel(AMBER,5,9,8,8,0,4);
                p.barrel(COPPER,9,9,8,10,0,1);
                p.barrel(GRILLE,13,9,8,8,0,2);
                p.barrel(GLASS,3,9,8,6,0,1);
                p.box(STEEL,1,3,6,1,7,4);
                p.box(TRACE,1,8,7,1,2,2);
                p.panel(7,3,2,7,3);
            }
            case "sdd_peltier" -> {
                p.plinth(PORCELAIN,16,14,3);
                p.box(COBALT,2,3,10,12,8,4);
                p.box(GRAPHITE,3,11,4,10,2,10);
                for(int z=4;z<=12;z+=2)p.box(ALLOY,3,13,z,10,2,1);
                p.drum(STEEL,8,8,6,6,3);
                p.drum(TEAL,8,7,6,4,1);
                p.drum(GOLD,8,6,6,2,1);
                p.drum(GRAPHITE,8,3,6,8,2);
                p.drum(COPPER,8,5,6,4,1);
                p.box(TRACE,2,8,9,2,1,1);
                p.box(RED,12,8,9,2,1,1);
            }
            case "modern_spectrometer_bench" -> modernSpectrometerBench(p);
            case "dosimetry_reader_oven" -> dosimetryReaderOven(p);
            case "beam_profiler_2d" -> beamProfiler2d(p);
            case "dosimetry_primary_standard" -> dosimetryPrimaryStandard(p);
            case "iso_dosimetry_rail" -> isoDosimetryRail(p);
            case "absolute_activity_bench" -> absoluteActivityBench(p);
            case "clinical_calibrator_tcs_bench" -> clinicalCalibratorTcsBench(p);
            case "manganese_bath_tank" -> manganeseBathTank(p);
            case "neutron_calibration_hall_bench" -> neutronCalibrationHallBench(p);
            case "tandem_linac_injector" -> tandemLinacInjector(p);
            case "ring_accelerator_console" -> ringAcceleratorConsole(p);
            case "isotope_target_station" -> isotopeTargetStation(p);
            case "hot_cell_workstation" -> hotCellWorkstation(p);
            case "radiotherapy_gantry_console" -> radiotherapyGantryConsole(p);
            case "spallation_neutron_source" -> spallationNeutronSource(p);
            case "synchrotron_light_source" -> synchrotronLightSource(p);
            case "onion_collider_hall" -> onionColliderHall(p);
            case "deep_underground_lab" -> deepUndergroundLab(p);
            case "cosmic_rib_observatory" -> cosmicRibObservatory(p);
            case "fuel_cascade_purex_bench" -> fuelCascadePurexBench(p);
            case "containment_safety_console" -> containmentSafetyConsole(p);
            case "materials_pie_hotcell" -> materialsPieHotcell(p);
            case "nuclear_forensics_bench" -> nuclearForensicsBench(p);
            case "dating_astrophysics_lab" -> datingAstrophysicsLab(p);
            case "aerospace_ndt_bench" -> aerospaceNdtBench(p);
            case "nuclear_rocket_test_stand" -> nuclearRocketTestStand(p);
            case "kilopower_space_reactor" -> kilopowerSpaceReactor(p);
            case "ads_transmutation_console" -> adsTransmutationConsole(p);
            case "nuclear_quiz_terminal" -> nuclearQuizTerminal(p);
            case "spect_camera_console" -> {
                p.plinth(STEEL, 16, 14, 2);
                p.box(COBALT, 2, 2, 7, 12, 2, 7);
                for (int x : new int[]{1, 12}) {
                    p.box(PORCELAIN, x, 3, 7, 3, 11, 4);
                    p.box(TEAL, x, 5, 3, 3, 6, 4);
                }
                p.box(ALLOY, 5, 2, 1, 6, 3, 11);
                p.box(DISPLAY, 5, 11, 10, 6, 4, 1);
            }
            case "pet_ct_scanner_console" -> petCtScannerConsole(p);
            case "neutron_cross_section_bench" -> neutronCrossSectionBench(p);
            case "emergency_drill_console" -> emergencyDrillConsole(p);
            case "bubble_chamber_console" -> bubbleChamberConsole(p);
            case "solar_neutrino_observatory" -> solarNeutrinoObservatory(p);
            case "mossbauer_gravity_tower" -> mossbauerGravityTower(p);
            case "binding_energy_bench" -> bindingEnergyBench(p);
            case "penning_trap_spectrometer" -> penningTrapSpectrometer(p);
            case "wu_parity_cryostat" -> wuParityCryostat(p);
            case "industrial_irradiator_console" -> industrialIrradiatorConsole(p);
            case "radon_mitigation_bench" -> radonMitigationBench(p);
            case "space_rtg_bay_console" -> spaceRtgBayConsole(p);
            case "muography_scanner_console" -> muographyScannerConsole(p);
            case "tritium_fuel_plant_console" -> tritiumFuelPlantConsole(p);
            case "oklo_natural_reactor_console" -> okloNaturalReactorConsole(p);
            case "cp1_historic_pile_console" -> cp1HistoricPileConsole(p);
            case "ams_spectrometer_console" -> amsSpectrometerConsole(p);
            case "neutron_diffractometer_console" -> neutronDiffractometerConsole(p);
            case "ucn_lifetime_bottle_console" -> ucnLifetimeBottleConsole(p);
            case "muon_g2_ring_console" -> muonG2RingConsole(p);
            case "antimatter_trap_console" -> antimatterTrapConsole(p);
            case "gw_kilonova_console" -> gwKilonovaConsole(p);
            case "solar_core_console" -> solarCoreConsole(p);
            case "medical_cyclotron_vault_console" -> medicalCyclotronVaultConsole(p);
            case "msr_chemistry_console" -> msrChemistryConsole(p);
            case "divertor_plasma_console" -> divertorPlasmaConsole(p);
            case "double_beta_console" -> doubleBetaConsole(p);
            case "nep_thruster_console" -> nepThrusterConsole(p);
            case "disruption_spi_console" -> disruptionSpiConsole(p);
            case "mri_nmr_console" -> mriNmrConsole(p);
            case "radiobiology_lab_console" -> radiobiologyLabConsole(p);
            case "nuclear_clock_console" -> nuclearClockConsole(p);
            case "heavy_water_tower_console" -> heavyWaterTowerConsole(p);
            case "aneutronic_frc_console" -> aneutronicFrcConsole(p);
            case "nuclear_cogeneration_console" -> nuclearCogenerationConsole(p);
            case "collider_controller" -> colliderController(p);
            case "plant_reactor_controller" -> plantReactorController(p);
            case "turbine_controller" -> turbineController(p);
            default -> { new EquipmentGeometry(m).draw(type); return; }
        }
        // Tabletop instruments use a fraction of the supporting block.
        switch (type) {
            case "nuclide_analyzer" -> p.emit(scaled(m, 13, 10, 12));
            case "medical_isotope_generator" -> p.emit(scaled(m, 9, 11, 9));
            case "rtg_generator" -> p.emit(scaled(m, 11, 13, 11));
            case "rutherford_bench" -> p.emit(scaled(m, 16, 10, 16));
            case "nim_electronics_crate" -> p.emit(scaled(m, 12, 9, 13));
            case "radon_mitigation_bench" -> p.emit(scaled(m, 13, 15, 14));
            default -> p.emit(m);
        }
    }

    private static Parts scaled(Parts target, int width, int height, int depth) {
        return (x,y,z,u,v,w,mat,tilt) -> target.part(
                8+(x-8)*width/16, y*height/16, 8+(z-8)*depth/16,
                8+(u-8)*width/16, v*height/16, 8+(w-8)*depth/16, mat, tilt);
    }

    private static void nuclideAnalyzer(InstrumentPixels p) {
        p.plinth(STEEL, 16, 12, 2);
        p.box(GRAPHITE, 1, 2, 3, 9, 7, 10);
        p.box(PORCELAIN, 1, 8, 4, 9, 5, 9);
        p.panel(1, 5, 2, 9, 7);
        p.box(TRACE, 2, 3, 2, 6, 1, 1);
        p.box(GRILLE, 2, 13, 6, 6, 1, 5);
        p.drum(ALLOY, 12, 2, 8, 6, 4);
        p.ring(COPPER, 12, 6, 8, 6, 2, 2);
        p.box(GRAPHITE, 13, 8, 7, 1, 6, 2);
        p.box(STEEL, 10, 13, 7, 3, 1, 2);
        p.box(COBALT, 11, 10, 6, 3, 2, 4);
    }

    private static void poolReactorController(InstrumentPixels p) {
        p.mount(14, 3);
        p.plinth(STEEL, 16, 14, 2);
        // Open horseshoe console around a recessed pool diagram.
        p.ring(PORCELAIN, 8, 2, 7, 12, 8, 6);
        p.drum(TEAL, 8, 2, 7, 8, 3);
        p.drum(GLASS, 8, 5, 7, 8, 1);
        p.ring(TEAL, 8, 7, 7, 12, 8, 2);
        for (int side : new int[]{1,13}) {
            p.box(STEEL, side, 2, 5, 2, 8, 4);
            p.box(AMBER, side, 9, 4, 2, 1, 6);
        }
        p.box(STEEL, 2, 2, 13, 2, 9, 1);
        p.box(STEEL, 12, 2, 13, 2, 9, 1);
        p.panel(4, 2, 0, 8, 5);
        p.box(STEEL, 1, 9, 6, 14, 1, 2);
        p.box(AMBER, 8, 10, 5, 3, 2, 4);
        p.box(GRAPHITE, 2, 10, 13, 12, 5, 1);
        p.box(TRACE, 3, 11, 12, 6, 3, 1);
        p.box(GOLD, 10, 11, 12, 2, 3, 1);
    }

    private static void medicalIsotopeGenerator(InstrumentPixels p) {
        // Shielded transport caddy and lift handle behind a stepped insert.
        p.plinth(STEEL, 14, 12, 2);
        p.drum(TEAL, 8, 2, 9, 12, 3);
        p.ring(PORCELAIN, 8, 5, 9, 12, 8, 6);
        p.ring(COPPER, 8, 11, 9, 12, 8, 1);
        p.box(null, 4, 5, 2, 8, 8, 5);
        p.drum(ALLOY, 8, 5, 8, 4, 6);
        p.box(COBALT, 6, 11, 7, 2, 2, 2);
        p.box(RED, 8, 11, 7, 2, 2, 2);
        for(int x:new int[]{2,13}){
            p.box(AMBER, x, 10, 8, 1, 2, 2);
            p.box(STEEL, x, 12, 8, 1, 4, 2);
        }
        p.box(STEEL, 3, 15, 8, 10, 1, 2);
        p.panel(5, 2, 2, 6, 3);
    }

    private static void gammaIrradiator(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.drum(ALLOY, 7, 2, 8, 12, 10);
        p.ring(AMBER, 7, 10, 8, 12, 8, 2);
        p.drum(GRAPHITE, 7, 12, 8, 8, 1);
        p.box(STEEL, 4, 13, 7, 6, 1, 2);
        p.box(GRAPHITE, 3, 3, 0, 8, 3, 4);
        p.panel(4, 6, 1, 6, 4);
        p.box(AMBER, 5, 4, 0, 4, 1, 1);
        p.box(COBALT, 13, 2, 5, 3, 6, 6);
        p.box(GRILLE, 13, 3, 4, 3, 4, 1);
    }

    private static void rtgGenerator(InstrumentPixels p) {
        p.plinth(STEEL, 12, 12, 2);
        p.drum(COPPER, 8, 2, 8, 7, 1);
        p.drum(GRAPHITE, 8, 3, 8, 7, 10);
        // Eight radial fins with stepped shoulders, leaving air between blades.
        for(int i=0;i<8;i++){
            double a=i*Math.PI/4;
            for(int j=3;j<=7;j++){
                int x=(int)Math.floor(8+j*Math.cos(a)+.001);
                int z=(int)Math.floor(8+j*Math.sin(a)+.001);
                p.box(j==7?ALLOY:STEEL,x,3+(j==7?1:0),z,1,j==7?8:10,1);
                if((i&1)==1 && j<7)p.box(STEEL,x+(Math.cos(a)>0?1:-1),3,z,1,10,1);
            }
        }
        p.ring(AMBER,8,13,8,8,4,1);
        p.drum(ALLOY,8,13,8,4,2);
        p.box(TRACE,7,1,1,2,2,2);
    }

    private static void cyclotron(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(COBALT, 8, 2, 8, 12, 4);
        p.drum(COPPER, 8, 6, 8, 14, 2);
        p.drum(GOLD, 8, 8, 8, 12, 1);
        p.box(GRAPHITE, 7, 8, 2, 2, 1, 12);
        p.drum(COPPER, 8, 9, 8, 14, 2);
        p.drum(COBALT, 8, 11, 8, 12, 3);
        p.drum(ALLOY, 8, 14, 8, 8, 1);
        for (int x : new int[]{0, 14}) {
            p.box(STEEL, x, 3, 5, 2, 11, 6);
        }
        p.panel(4, 2, 1, 8, 4);
        p.box(STEEL, 11, 8, 1, 5, 1, 3);
        // Tangential extraction port, target flange and two return lines.
        p.portal(GOLD,13,8,0,4,2,2);
        p.box(TEAL,11,6,1,1,3,1);
        p.box(COPPER,14,8,2,1,5,1);
        p.ring(STEEL,8,15,8,8,4,1);
    }

    private static void rutherfordBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 12, 2);
        p.drum(GRAPHITE, 9, 2, 8, 12, 2);
        p.ring(ALLOY, 9, 4, 8, 12, 8, 1);
        p.box(STEEL, 0, 2, 6, 8, 2, 4);
        p.barrel(COBALT, 0, 7, 8, 6, 0, 4);
        p.barrel(COPPER, 4, 7, 8, 4, 0, 2);
        p.box(GOLD, 8, 4, 7, 1, 7, 2);
        p.box(GLASS, 12, 5, 4, 2, 5, 4);
        p.box(RED, 13, 4, 4, 1, 1, 3);
        // Swivelling microscope outside the gold foil. Leave the scattering plane exposed.
        p.box(GRAPHITE,13,3,7,2,7,2);
        p.barrel(TEAL,10,9,8,4,2,6);
        p.barrel(GOLD,14,9,8,4,2,1);
        p.box(COPPER,5,4,11,1,1,2);
        p.box(COPPER,8,4,12,1,1,2);
        p.panel(5, 1, 1, 6, 4);
    }

    private static void gasCentrifuge(InstrumentPixels p) {
        p.plinth(STEEL, 12, 12, 2);
        p.drum(ALLOY, 7, 2, 8, 8, 11);
        p.ring(COBALT, 7, 3, 8, 8, 4, 1);
        p.drum(GRAPHITE, 7, 13, 8, 8, 1);
        p.drum(COPPER, 7, 14, 8, 4, 2);
        p.box(GRAPHITE, 12, 2, 6, 2, 9, 4);
        p.box(COPPER, 10, 10, 7, 4, 1, 2);
        p.panel(4, 5, 3, 6, 5);
        p.box(STEEL, 2, 3, 8, 1, 11, 1);
        p.box(STEEL, 2, 13, 8, 4, 1, 1);
    }

    private static void vitrificationKiln(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 2);
        p.box(RED, 2, 2, 4, 10, 8, 9);
        for (int y : new int[]{3, 8}) {
            p.box(STEEL, 1, y, 3, 12, 1, 11);
        }
        p.box(GRAPHITE, 3, 5, 3, 8, 3, 1);
        p.box(AMBER, 5, 5, 2, 4, 2, 1);
        p.drum(STEEL, 7, 10, 8, 6, 3);
        p.drum(COPPER, 7, 13, 8, 8, 1);
        p.ring(ALLOY, 7, 14, 8, 10, 6, 2);
        p.box(STEEL, 13, 2, 6, 2, 11, 3);
        p.box(ALLOY, 10, 11, 6, 4, 2, 3);
        p.box(DISPLAY, 13, 4, 5, 2, 4, 1);
    }

    private static void tokamakController(InstrumentPixels p) {
        p.mount(10, 2);
        p.plinth(STEEL, 16, 14, 3);
        p.ring(TEAL, 8, 5, 7, 14, 6, 5);
        p.ring(ALLOY, 8, 4, 7, 12, 6, 1);
        p.ring(ALLOY, 8, 10, 7, 12, 6, 1);
        p.drum(GRAPHITE, 8, 3, 7, 4, 10);
        p.drum(AMBER, 8, 13, 7, 6, 1);
        for (int x : new int[]{1, 12}) {
            p.box(COPPER, x, 3, 6, 3, 9, 2);
        }
        for (int z : new int[]{0, 11}) {
            p.box(COPPER, 7, 3, z, 2, 9, 3);
        }
        p.panel(2, 2, 1, 5, 4);
    }

    private static void fusionFacilityController(InstrumentPixels p) {
        p.mount(16, 3);
        p.box(GRAPHITE, 1, 0, 5, 14, 4, 9);
        p.portal(PORCELAIN, 7, 9, 7, 12, 6, 6);
        p.portal(TEAL, 7, 9, 6, 12, 8, 1);
        p.portal(GLASS, 7, 9, 12, 6, 0, 1);
        for (int x : new int[]{1, 9}) {
            p.box(COPPER, x, 3, 4, 3, 6, 3);
        }
        p.portal(ALLOY, 7, 8, 2, 4, 0, 6);
        p.portal(GLASS, 7, 8, 2, 2, 0, 1);
        p.box(GRAPHITE, 12, 2, 7, 4, 11, 6);
        p.box(TRACE, 13, 4, 6, 2, 7, 1);
        p.panel(3, 0, 4, 7, 4);
    }

    private static void laserIcfController(InstrumentPixels p) {
        p.mount(8, 2);
        p.plinth(GRAPHITE, 14, 14, 2);
        p.drum(STEEL, 8, 2, 8, 6, 3);
        p.drum(ALLOY, 8, 5, 8, 10, 2);
        p.drum(PORCELAIN, 8, 7, 8, 12, 5);
        p.drum(ALLOY, 8, 12, 8, 10, 2);
        p.drum(TEAL, 8, 14, 8, 6, 2);
        p.barrel(COPPER, 0, 9, 8, 4, 0, 16);
        p.portal(COBALT, 8, 9, 0, 6, 2, 4);
        p.portal(GLASS, 8, 9, 1, 2, 0, 2);
        p.panel(4, 2, 2, 8, 4);
    }

    private static void zPinchController(InstrumentPixels p) {
        p.mount(12, 2);
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(STEEL, 8, 2, 7, 14, 3);
        p.ring(COPPER, 8, 5, 7, 14, 10, 2);
        p.ring(ALLOY, 8, 6, 7, 10, 6, 2);
        p.drum(COBALT, 8, 5, 7, 6, 4);
        p.box(GOLD, 7, 9, 6, 2, 4, 2);
        p.box(GRAPHITE, 5, 13, 5, 6, 1, 4);
        p.box(COPPER, 7, 13, 8, 2, 1, 7);
        for (int x : new int[]{2, 12}) {
            p.box(PORCELAIN, x, 5, 6, 2, 6, 2);
        }
        p.panel(4, 1, 0, 8, 4);
    }

    private static void craftPlatformController(InstrumentPixels p) {
        p.mount(8, 1);
        p.plinth(ALLOY, 16, 12, 2);
        for (int x : new int[]{0, 14}) {
            p.box(STEEL, x, 2, 6, 2, 13, 7);
        }
        p.box(AMBER, 0, 14, 5, 16, 2, 10);
        p.box(GRAPHITE, 6, 12, 7, 4, 2, 3);
        p.portal(COPPER, 8, 8, 6, 10, 6, 5);
        p.portal(PORCELAIN, 8, 8, 5, 10, 8, 1);
        for (int x : new int[]{3, 11}) {
            p.box(GRAPHITE, x, 2, 6, 2, 3, 5);
        }
        p.panel(2, 1, 1, 8, 5);
    }

    private static void mcaSpectrometerController(InstrumentPixels p) {
        p.mount(16, 4);
        p.box(GRAPHITE, 0, 1, 4, 16, 13, 9);
        p.box(ALLOY, 1, 7, 3, 14, 7, 1);
        p.box(TRACE, 2, 8, 2, 10, 5, 1);
        p.box(COPPER, 13, 9, 2, 2, 2, 1);
        p.box(COBALT, 1, 2, 2, 14, 4, 2);
        p.box(DISPLAY, 2, 2, 1, 6, 4, 1);
        for (int x : new int[]{9, 11, 13}) {
            p.box(GOLD, x, 3, 1, 1, 2, 1);
        }
        p.box(GRILLE, 2, 14, 6, 12, 1, 5);
    }

    private static void gasTubeFabricator(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        p.box(GRAPHITE, 1, 2, 4, 14, 4, 9);
        for (int x : new int[]{1, 10}) {
            p.box(STEEL, x, 6, 4, 2, 4, 7);
        }
        p.barrel(GLASS, 1, 10, 7, 4, 0, 11);
        for (int x : new int[]{1, 10}) {
            p.barrel(COPPER, x, 10, 7, 6, 0, 2);
        }
        p.drum(COBALT, 13, 6, 11, 4, 8);
        p.drum(ALLOY, 13, 14, 11, 2, 2);
        p.box(COPPER, 10, 14, 10, 3, 1, 1);
        p.box(COPPER, 10, 12, 10, 1, 2, 1);
        p.panel(2, 2, 3, 7, 4);
    }

    private static void gasDetectorTestBench(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 2);
        p.box(PORCELAIN, 1, 2, 6, 9, 8, 7);
        p.box(TRACE, 2, 5, 5, 7, 4, 1);
        p.panel(1, 2, 4, 5, 4);
        for (int x : new int[]{2, 8}) {
            p.box(STEEL, x, 2, 2, 2, 3, 2);
        }
        p.barrel(COPPER, 1, 6, 3, 4, 0, 10);
        p.barrel(GRAPHITE, 0, 6, 3, 2, 0, 2);
        p.box(COBALT, 12, 2, 4, 3, 10, 8);
        for (int y : new int[]{4, 7, 10}) {
            p.box(ALLOY, 11, y, 3, 4, 1, 2);
        }
        p.box(RED, 13, 12, 6, 1, 2, 2);
    }

    private static void hpgeCryostatController(InstrumentPixels p) {
        p.mount(8, 2);
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(COBALT, 10, 2, 10, 10, 7);
        p.ring(ALLOY, 10, 8, 10, 10, 6, 1);
        p.drum(ALLOY, 10, 9, 10, 6, 2);
        p.drum(STEEL, 10, 11, 10, 4, 3);
        p.box(STEEL, 4, 12, 8, 7, 2, 3);
        p.box(ALLOY, 3, 9, 8, 2, 5, 2);
        p.drum(PORCELAIN, 4, 7, 7, 6, 5);
        p.drum(COPPER, 4, 12, 7, 6, 1);
        p.drum(ALLOY, 4, 13, 7, 4, 3);
        p.panel(7, 3, 4, 6, 5);
    }

    private static void cvdReactorController(InstrumentPixels p) {
        // Resonant cavity, offset rectangular waveguide, front optical port and side load lock.
        p.mount(9, 2);
        p.plinth(COBALT, 16, 14, 2);
        p.drum(STEEL, 6, 2, 9, 12, 2);
        p.drum(COPPER, 6, 4, 9, 10, 1);
        p.drum(ALLOY, 6, 5, 9, 10, 5);
        p.drum(GRAPHITE, 6, 10, 9, 12, 1);
        p.drum(STEEL, 6, 11, 9, 10, 1);
        p.drum(PORCELAIN, 6, 12, 9, 6, 2);
        p.box(ALLOY, 3, 14, 7, 12, 2, 4);
        p.box(COBALT, 12, 11, 6, 3, 5, 6);
        p.portal(STEEL, 6, 7, 1, 8, 0, 5);
        p.portal(GRAPHITE, 6, 7, 0, 6, 0, 1);
        p.portal(GLASS, 6, 7, 0, 4, 0, 1);
        p.box(TRACE, 5, 6, 0, 2, 1, 1);
        p.box(STEEL, 10, 5, 7, 6, 4, 5);
        p.box(GRAPHITE, 14, 4, 6, 1, 6, 7);
        p.box(AMBER, 15, 6, 6, 1, 2, 1);
        p.box(ALLOY, 11, 2, 2, 5, 5, 4);
        p.panel(11, 3, 1, 5, 4);
    }

    private static void semiconductorFabBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 14, 3);
        p.box(GRAPHITE, 1, 3, 3, 14, 2, 10);
        p.drum(COBALT, 7, 5, 7, 8, 1);
        p.box(PORCELAIN, 2, 5, 11, 12, 9, 3);
        p.box(PORCELAIN, 2, 13, 3, 12, 2, 9);
        p.drum(STEEL, 7, 9, 7, 4, 4);
        p.drum(GOLD, 7, 8, 7, 4, 1);
        for (int x : new int[]{1, 13}) {
            p.box(AMBER, x, 5, 3, 2, 9, 8);
        }
        p.panel(3, 1, 2, 8, 4);
    }

    private static void semiconductorTestBench(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 3);
        p.box(GRAPHITE, 1, 3, 3, 14, 1, 10);
        p.drum(STEEL, 8, 4, 7, 8, 1);
        p.drum(COBALT, 8, 5, 7, 6, 1);
        for (int x : new int[]{1, 13}) {
            p.box(TEAL, x, 4, 5, 2, 5, 4);
        }
        p.box(STEEL, 2, 8, 6, 5, 1, 2);
        p.box(STEEL, 10, 8, 6, 4, 1, 2);
        for (int x : new int[]{6, 10}) {
            p.box(GOLD, x, 6, 7, 1, 2, 1);
        }
        p.box(PORCELAIN, 4, 4, 11, 8, 8, 3);
        p.panel(4, 7, 10, 8, 5);
    }

    private static void crystalFurnaceController(InstrumentPixels p) {
        // A two-rail pull frame around a sight glass, below the actual growth column.
        p.mount(6, 2);
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(STEEL, 8, 2, 9, 10, 2);
        p.drum(COPPER, 8, 4, 9, 10, 1);
        p.drum(ALLOY, 8, 5, 9, 8, 2);
        p.drum(PORCELAIN, 8, 7, 9, 10, 1);
        p.drum(GLASS, 8, 8, 9, 6, 3);
        p.drum(STEEL, 8, 11, 9, 8, 1);
        p.box(COPPER, 7, 12, 8, 2, 3, 2);
        for(int x:new int[]{1,13}){
            p.box(COBALT,x,2,8,2,13,3);
            p.box(ALLOY,x,3,7,1,11,1);
            p.box(AMBER,x,10,7,2,1,2);
        }
        p.box(STEEL,1,14,7,14,1,5);
        p.box(GRAPHITE,6,14,7,4,2,4);
        p.portal(GRAPHITE,8,6,3,4,0,3);
        p.portal(AMBER,8,6,2,2,0,1);
        p.box(ALLOY,1,2,2,5,5,3);
        p.panel(1,3,1,5,4);
        p.box(GRILLE,11,2,2,4,4,3);
    }

    private static void polymerizationBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 12, 3);
        for (int x : new int[]{4, 12}) {
            p.drum(GLASS, x, 3, 8, 6, 6);
        }
        for (int x : new int[]{4, 12}) {
            p.drum(ALLOY, x, 9, 8, 6, 1);
        }
        for (int x : new int[]{4, 12}) {
            p.drum(TEAL, x, 10, 8, 4, 3);
        }
        for (int x : new int[]{4, 12}) {
            p.box(COPPER, x, 13, 8, 1, 2, 1);
        }
        p.box(STEEL, 4, 15, 8, 9, 1, 1);
        p.panel(5, 1, 2, 6, 4);
    }

    private static void opticalPolishingBench(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.box(COBALT, 1, 2, 3, 14, 4, 10);
        p.panel(2, 2, 2, 8, 4);
        p.drum(ALLOY, 6, 6, 7, 10, 1);
        p.drum(TEAL, 6, 7, 7, 8, 1);
        p.drum(GRAPHITE, 13, 6, 7, 4, 2);
        p.box(STEEL, 11, 6, 10, 2, 8, 3);
        p.box(PORCELAIN, 5, 13, 6, 8, 2, 5);
        p.box(COPPER, 6, 10, 7, 2, 3, 2);
        p.drum(ALLOY, 7, 9, 8, 4, 1);
    }

    private static void gloveboxAssemblyBench(InstrumentPixels p) {
        p.plinth(STEEL, 16, 12, 3);
        p.box(PORCELAIN, 0, 3, 3, 12, 10, 10);
        p.box(GLASS, 1, 7, 2, 10, 5, 1);
        for (int x : new int[]{3, 9}) {
            p.portal(GRAPHITE, x, 6, 1, 4, 0, 2);
        }
        for (int x : new int[]{3, 9}) {
            p.portal(STEEL, x, 6, 0, 2, 0, 1);
        }
        p.barrel(ALLOY, 12, 7, 8, 8, 0, 3);
        p.barrel(TEAL, 15, 7, 8, 6, 0, 1);
        p.box(GRILLE, 1, 13, 4, 10, 2, 8);
        p.box(DISPLAY, 4, 3, 2, 4, 1, 1);
    }

    private static void neutronDetectorBench(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        p.box(STEEL, 1, 2, 10, 14, 6, 4);
        p.panel(7, 4, 9, 8, 4);
        p.box(TRACE, 2, 5, 9, 4, 2, 1);
        p.drum(TEAL, 5, 2, 6, 6, 2);
        p.drum(PORCELAIN, 5, 4, 6, 8, 6);
        p.drum(PORCELAIN, 5, 10, 6, 6, 1);
        p.drum(PORCELAIN, 5, 11, 6, 4, 1);
        p.drum(ALLOY, 12, 2, 6, 6, 4);
        p.drum(ALLOY, 12, 6, 6, 4, 1);
        p.drum(AMBER, 11, 2, 2, 4, 3);
    }

    private static void nimElectronicsCrate(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 2);
        p.box(ALLOY, 0, 2, 3, 16, 11, 11);
        p.box(GRAPHITE, 1, 3, 2, 14, 9, 1);
        for (int x : new int[]{1, 4, 7, 10}) {
            p.box(PORCELAIN, x, 3, 1, 2, 9, 1);
        }
        for (int x : new int[]{1, 4, 7, 10}) {
            for (int y : new int[]{4, 7}) {
                p.box(COPPER, x, y, 0, 1, 1, 1);
            }
        }
        for (int x : new int[]{1, 4, 7, 10}) {
            p.box(TEAL, x, 10, 0, 2, 1, 1);
        }
        p.box(COBALT, 13, 3, 1, 2, 9, 1);
        p.box(DISPLAY, 13, 7, 0, 2, 4, 1);
        p.box(GRILLE, 2, 13, 5, 12, 1, 6);
    }

    private static void rpsVotingCabinet(InstrumentPixels p) {
        p.plinth(STEEL, 16, 10, 2);
        for (int x : new int[]{1, 6, 11}) {
            p.box(GRAPHITE, x, 2, 4, 4, 12, 8);
        }
        for (int x : new int[]{1, 6, 11}) {
            p.box(DISPLAY, x, 8, 3, 4, 5, 1);
        }
        for (int x : new int[]{1, 6, 11}) {
            p.box(GRILLE, x, 3, 3, 4, 4, 1);
        }
        for (int x : new int[]{2, 7, 12}) {
            p.box(STEEL, x, 14, 6, 2, 1, 3);
        }
        p.box(RED, 2, 15, 6, 2, 1, 3);
        p.box(AMBER, 7, 15, 6, 2, 1, 3);
        p.box(TEAL, 12, 15, 6, 2, 1, 3);
    }

    private static void autoCrdmController(InstrumentPixels p) {
        p.plinth(TEAL, 16, 12, 2);
        p.box(STEEL, 1, 2, 5, 9, 6, 7);
        for (int x : new int[]{1, 4, 7}) {
            p.box(ALLOY, x, 8, 7, 2, 8, 2);
        }
        for (int x : new int[]{1, 4, 7}) {
            p.box(GRAPHITE, x, 8, 6, 2, 8, 1);
        }
        p.box(AMBER, 1, 12, 5, 2, 2, 1);
        p.box(AMBER, 4, 9, 5, 2, 2, 1);
        p.box(AMBER, 7, 14, 5, 2, 2, 1);
        p.box(PORCELAIN, 10, 2, 4, 5, 11, 9);
        p.panel(10, 6, 3, 5, 6);
        p.box(TRACE, 11, 3, 3, 3, 2, 1);
        p.box(COPPER, 2, 4, 4, 6, 2, 1);
    }

    private static void areaRadiationMonitor(InstrumentPixels p) {
        p.plinth(AMBER, 12, 10, 2);
        p.box(STEEL, 6, 2, 7, 4, 10, 3);
        p.box(PORCELAIN, 3, 5, 4, 10, 7, 6);
        p.panel(3, 6, 3, 7, 5);
        p.box(GRILLE, 10, 6, 3, 3, 4, 1);
        p.box(ALLOY, 2, 6, 7, 1, 3, 1);
        p.drum(GRAPHITE, 2, 3, 8, 4, 7);
        p.drum(STEEL, 8, 12, 7, 6, 1);
        p.drum(AMBER, 8, 13, 7, 4, 1);
        p.drum(RED, 8, 14, 7, 4, 2);
    }

    private static void controlRoomConsole(InstrumentPixels p) {
        for (int x : new int[]{2, 11}) {
            p.box(GRAPHITE, x, 0, 4, 3, 7, 9);
        }
        p.box(STEEL, 0, 6, 1, 16, 2, 13);
        p.box(ALLOY, 2, 8, 10, 12, 8, 3);
        p.panel(4, 9, 9, 8, 7);
        for (int x : new int[]{0, 12}) {
            p.box(GRAPHITE, x, 9, 7, 4, 6, 4);
        }
        for (int x : new int[]{0, 12}) {
            p.box(TRACE, x, 10, 6, 4, 4, 1);
        }
        p.box(COBALT, 1, 8, 3, 14, 1, 4);
        p.box(AMBER, 2, 9, 3, 3, 1, 1);
        p.box(RED, 12, 9, 3, 2, 1, 1);
        p.box(GRILLE, 6, 9, 4, 5, 1, 2);
    }

    private static void zoneRefiningFurnace(InstrumentPixels p) {
        p.plinth(STEEL, 16, 10, 2);
        p.box(GRAPHITE, 0, 2, 4, 16, 4, 8);
        p.panel(3, 2, 3, 7, 4);
        for (int x : new int[]{0, 13}) {
            p.box(ALLOY, x, 6, 5, 3, 6, 6);
        }
        p.barrel(PORCELAIN, 0, 10, 8, 4, 0, 16);
        p.barrel(COPPER, 6, 10, 8, 10, 6, 4);
        p.box(RED, 6, 5, 6, 4, 2, 4);
        p.box(STEEL, 5, 6, 12, 6, 2, 2);
    }

    private static void optoelectronicsFabBench(InstrumentPixels p) {
        p.plinth(COBALT, 16, 14, 3);
        p.drum(STEEL, 6, 3, 8, 10, 2);
        p.drum(GLASS, 6, 5, 8, 8, 7);
        p.drum(GLASS, 6, 12, 8, 6, 2);
        p.drum(COPPER, 6, 14, 8, 4, 1);
        p.drum(ALLOY, 6, 15, 8, 2, 1);
        p.barrel(ALLOY, 9, 6, 8, 4, 0, 6);
        p.box(GRAPHITE, 12, 3, 5, 3, 8, 6);
        p.box(GRILLE, 12, 11, 5, 3, 1, 6);
        p.panel(1, 1, 2, 8, 4);
    }

    private static void metrologyCharacterizationBench(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.box(STEEL, 1, 2, 4, 14, 3, 9);
        p.panel(2, 1, 3, 6, 4);
        p.box(GRAPHITE, 4, 5, 4, 9, 1, 6);
        p.box(TEAL, 5, 6, 5, 7, 1, 4);
        p.box(COBALT, 11, 5, 9, 3, 10, 4);
        p.box(COBALT, 2, 13, 5, 12, 2, 6);
        p.box(PORCELAIN, 3, 11, 5, 9, 2, 4);
        for (int x : new int[]{4, 6, 8, 10}) {
            p.box(GOLD, x, 8, 6, 1, 3, 1);
        }
    }

    private static void modernSpectrometerBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 14, 3);
        p.box(ALLOY, 1, 3, 3, 10, 4, 10);
        p.box(GRAPHITE, 2, 7, 4, 8, 1, 8);
        p.drum(COPPER, 6, 8, 8, 4, 1);
        p.box(PORCELAIN, 1, 7, 11, 10, 7, 2);
        p.box(GLASS, 2, 9, 10, 8, 4, 1);
        p.box(STEEL, 12, 3, 5, 3, 8, 7);
        p.barrel(COBALT, 9, 10, 7, 4, 0, 7);
        p.panel(2, 3, 2, 7, 4);
        p.box(RED, 12, 11, 8, 2, 1, 2);
    }

    private static void dosimetryReaderOven(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 3);
        p.box(PORCELAIN, 1, 3, 3, 9, 10, 10);
        p.portal(ALLOY, 5, 8, 1, 8, 0, 2);
        p.portal(RED, 5, 8, 0, 6, 0, 1);
        p.portal(AMBER, 5, 8, 0, 4, 0, 1);
        p.box(GRILLE, 2, 13, 4, 7, 1, 8);
        p.box(STEEL, 10, 3, 4, 5, 7, 9);
        p.panel(10, 5, 3, 5, 5);
        p.box(GRAPHITE, 9, 3, 0, 6, 1, 5);
        p.box(TEAL, 10, 4, 1, 4, 1, 2);
    }

    private static void beamProfiler2d(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 10, 2);
        for (int x : new int[]{1, 13}) {
            p.box(GRAPHITE, x, 2, 6, 2, 12, 4);
        }
        p.box(STEEL, 2, 3, 6, 12, 12, 3);
        p.box(GLASS, 3, 4, 5, 10, 10, 1);
        for (int x : new int[]{4, 7, 10}) {
            p.box(TEAL, x, 4, 4, 1, 10, 1);
        }
        for (int y : new int[]{5, 8, 11}) {
            p.box(GOLD, 3, y, 4, 10, 1, 1);
        }
        p.box(COBALT, 4, 15, 6, 8, 1, 3);
        p.box(DISPLAY, 12, 5, 3, 3, 6, 2);
    }

    private static void dosimetryPrimaryStandard(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        for (int x : new int[]{2, 12}) {
            p.box(PORCELAIN, x, 2, 4, 2, 12, 8);
        }
        for (int y : new int[]{4, 12}) {
            p.box(COPPER, 4, y, 4, 8, 1, 8);
        }
        p.barrel(GRAPHITE, 0, 8, 8, 6, 0, 3);
        p.barrel(GRAPHITE, 13, 8, 8, 4, 0, 3);
        for (int x : new int[]{0, 13}) {
            p.box(null, x, 7, 7, 3, 2, 2);
        }
        for (int x : new int[]{4, 10}) {
            p.box(COBALT, x, 2, 5, 2, 2, 6);
        }
        p.panel(5, 1, 2, 6, 4);
    }

    private static void isoDosimetryRail(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 10, 2);
        for (int z : new int[]{4, 10}) {
            p.box(ALLOY, 0, 2, z, 16, 1, 2);
        }
        p.box(COBALT, 0, 3, 3, 4, 7, 10);
        p.barrel(STEEL, 2, 8, 8, 6, 0, 4);
        p.barrel(RED, 6, 8, 8, 2, 0, 1);
        p.box(STEEL, 9, 3, 3, 6, 2, 10);
        p.box(PORCELAIN, 10, 5, 4, 4, 9, 8);
        p.box(TEAL, 9, 5, 7, 1, 9, 2);
        p.panel(0, 3, 2, 5, 5);
        p.box(AMBER, 11, 14, 7, 2, 1, 2);
    }

    private static void absoluteActivityBench(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 3);
        p.drum(GRAPHITE, 8, 3, 8, 8, 5);
        p.drum(TEAL, 8, 8, 8, 6, 2);
        p.drum(PORCELAIN, 8, 10, 8, 4, 2);
        for (int x : new int[]{0, 11}) {
            p.barrel(COPPER, x, 7, 8, 6, 0, 5);
        }
        p.portal(COBALT, 8, 7, 10, 6, 0, 6);
        for (int x : new int[]{0, 14}) {
            p.barrel(GRAPHITE, x, 7, 8, 6, 0, 2);
        }
        p.panel(4, 2, 2, 8, 5);
    }

    private static void clinicalCalibratorTcsBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 12, 2);
        p.drum(GRAPHITE, 5, 2, 8, 10, 3);
        p.ring(ALLOY, 5, 5, 8, 10, 4, 6);
        p.ring(COPPER, 5, 11, 8, 8, 4, 1);
        for (int x : new int[]{3, 6}) {
            p.box(STEEL, x, 10, 10, 1, 5, 1);
        }
        p.box(STEEL, 3, 15, 10, 4, 1, 1);
        p.box(GRAPHITE, 11, 2, 6, 4, 9, 5);
        p.panel(10, 6, 5, 6, 6);
        p.box(TEAL, 11, 4, 4, 4, 1, 2);
    }

    private static void manganeseBathTank(InstrumentPixels p) {
        p.plinth(GRAPHITE, 14, 12, 2);
        p.drum(STEEL, 8, 2, 8, 6, 2);
        p.drum(TEAL, 8, 4, 8, 10, 2);
        p.drum(ALLOY, 8, 6, 8, 12, 5);
        p.drum(TEAL, 8, 11, 8, 10, 2);
        p.drum(ALLOY, 8, 13, 8, 6, 1);
        p.drum(COPPER, 8, 14, 8, 2, 2);
        for (int x : new int[]{1, 14}) {
            p.box(STEEL, x, 2, 7, 1, 8, 2);
        }
        p.panel(5, 2, 2, 6, 4);
    }

    private static void neutronCalibrationHallBench(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        for (int x : new int[]{1, 8, 13}) {
            p.box(STEEL, x, 2, 7, 2, 6, 2);
        }
        p.drum(AMBER, 2, 8, 8, 4, 3);
        p.barrel(COPPER, 5, 9, 8, 2, 0, 2);
        p.barrel(GRAPHITE, 7, 9, 8, 4, 0, 2);
        p.barrel(STEEL, 9, 9, 8, 6, 0, 2);
        p.drum(PORCELAIN, 14, 7, 8, 4, 4);
        p.panel(1, 1, 3, 6, 4);
    }

    private static void tandemLinacInjector(InstrumentPixels p) {
        p.plinth(STEEL, 16, 12, 2);
        for (int x : new int[]{1, 12}) {
            p.box(GRAPHITE, x, 2, 5, 3, 5, 6);
        }
        p.barrel(ALLOY, 0, 8, 8, 4, 0, 16);
        p.barrel(COPPER, 0, 8, 8, 10, 0, 4);
        for (int x : new int[]{5, 8, 11, 14}) {
            p.barrel(COBALT, x, 8, 8, 8, 0, 2);
        }
        p.box(TEAL, 5, 13, 7, 11, 1, 2);
        for (int x : new int[]{5, 14}) {
            p.box(ALLOY, x, 11, 7, 1, 2, 2);
        }
        p.panel(3, 1, 3, 7, 4);
    }

    private static void ringAcceleratorConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 16, 2);
        for (int x : new int[]{2, 12}) {
            for (int z : new int[]{3, 11}) {
                p.box(STEEL, x, 2, z, 2, 4, 2);
            }
        }
        p.ring(ALLOY, 8, 5, 8, 16, 10, 2);
        for (int z : new int[]{0, 12}) {
            p.box(COBALT, 5, 4, z, 6, 5, 4);
        }
        for (int x : new int[]{0, 12}) {
            p.box(COPPER, x, 4, 5, 4, 5, 6);
        }
        p.box(TEAL, 9, 6, 1, 7, 2, 2);
        p.box(ALLOY, 5, 9, 12, 6, 3, 3);
        p.box(TRACE, 6, 9, 15, 4, 3, 1);
        p.panel(4, 1, 0, 8, 4);
    }

    private static void isotopeTargetStation(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 2);
        p.box(STEEL, 7, 2, 2, 8, 10, 12);
        for (int x : new int[]{7, 13}) {
            p.box(AMBER, x, 3, 2, 2, 8, 12);
        }
        p.barrel(ALLOY, 0, 8, 8, 6, 0, 8);
        p.barrel(COBALT, 4, 8, 8, 8, 0, 3);
        p.drum(COPPER, 11, 12, 8, 6, 1);
        p.drum(ALLOY, 11, 13, 8, 4, 3);
        p.panel(8, 4, 1, 6, 6);
        p.box(STEEL, 1, 2, 7, 2, 4, 2);
    }

    private static void hotCellWorkstation(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.box(ALLOY, 1, 2, 4, 14, 11, 10);
        p.box(GLASS, 3, 6, 3, 10, 6, 1);
        p.box(AMBER, 2, 5, 2, 12, 1, 2);
        for (int x : new int[]{3, 11}) {
            p.box(GRAPHITE, x, 10, 1, 2, 2, 3);
        }
        for (int x : new int[]{3, 11}) {
            p.box(STEEL, x, 5, 1, 1, 6, 1);
        }
        for (int x : new int[]{2, 10}) {
            p.box(COPPER, x, 4, 0, 3, 2, 2);
        }
        p.box(GRILLE, 3, 13, 5, 10, 3, 8);
        p.box(DISPLAY, 6, 2, 3, 4, 3, 1);
    }

    private static void radiotherapyGantryConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.portal(PORCELAIN, 8, 9, 8, 14, 10, 5);
        p.box(null, 0, 6, 8, 7, 8, 5);
        p.box(STEEL, 1, 2, 9, 13, 3, 3);
        p.box(COBALT, 6, 13, 5, 5, 3, 6);
        p.box(GRAPHITE, 7, 10, 5, 3, 3, 4);
        p.box(AMBER, 7, 9, 6, 3, 1, 2);
        p.box(STEEL, 6, 2, 3, 4, 4, 4);
        p.box(PORCELAIN, 5, 6, 0, 6, 1, 12);
        p.panel(10, 1, 2, 6, 4);
    }

    private static void spallationNeutronSource(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(ALLOY, 8, 2, 9, 12, 7);
        p.drum(RED, 8, 9, 9, 12, 1);
        p.drum(PORCELAIN, 8, 10, 9, 10, 2);
        p.drum(COBALT, 8, 12, 9, 6, 1);
        p.barrel(TEAL, 0, 5, 9, 4, 0, 16);
        p.portal(STEEL, 8, 5, 0, 4, 0, 5);
        for (int x : new int[]{1, 12}) {
            p.box(COBALT, x, 2, 2, 3, 5, 4);
        }
        for (int x : new int[]{3, 10}) {
            p.box(COBALT, x, 4, 4, 3, 2, 4);
        }
        p.box(DISPLAY, 6, 3, 0, 4, 4, 1);
    }

    private static void synchrotronLightSource(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.ring(TEAL, 6, 2, 9, 12, 8, 3);
        for (int x : new int[]{0, 9}) {
            p.box(GRAPHITE, x, 2, 4, 3, 5, 5);
        }
        p.box(ALLOY, 0, 6, 5, 16, 2, 2);
        for (int x : new int[]{2, 6, 10}) {
            p.box(COBALT, x, 4, 4, 2, 6, 4);
        }
        for (int x : new int[]{4, 8, 12}) {
            p.box(RED, x, 4, 4, 2, 6, 4);
        }
        p.panel(1, 1, 2, 7, 4);
        p.box(GOLD,9,4,11,7,1,1);
        p.box(ALLOY,14,2,10,2,2,4);
        p.box(TEAL,14,4,10,2,4,4);
        p.box(GLASS,14,6,9,2,2,1);
    }

    private static void onionColliderHall(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        for (int x : new int[]{2, 11}) {
            p.box(STEEL, x, 2, 5, 3, 6, 8);
        }
        p.portal(RED, 8, 9, 5, 14, 4, 8);
        p.portal(PORCELAIN, 8, 9, 4, 12, 4, 1);
        p.portal(COBALT, 8, 9, 3, 10, 4, 1);
        p.portal(COPPER, 8, 9, 2, 8, 4, 1);
        p.portal(TEAL, 8, 9, 1, 6, 2, 1);
        p.portal(GRAPHITE, 8, 9, 0, 4, 2, 1);
        p.box(DISPLAY, 6, 1, 2, 4, 3, 2);
    }

    private static void deepUndergroundLab(InstrumentPixels p) {
        p.plinth(STEEL, 14, 14, 2);
        p.drum(COBALT, 8, 3, 8, 8, 2);
        p.drum(GLASS, 8, 5, 8, 12, 7);
        p.drum(COBALT, 8, 12, 8, 8, 2);
        p.drum(GOLD, 8, 14, 8, 4, 1);
        p.ring(GOLD, 8, 8, 8, 14, 10, 1);
        for (int x : new int[]{2, 12}) {
            for (int z : new int[]{2, 12}) {
                p.box(GRAPHITE, x, 2, z, 2, 11, 2);
            }
        }
        for (int z : new int[]{3, 12}) {
            p.box(STEEL, 3, 12, z, 10, 1, 1);
        }
        p.panel(5, 1, 2, 6, 4);
    }

    private static void cosmicRibObservatory(InstrumentPixels p) {
        p.plinth(TEAL, 16, 16, 2);
        for (int x : new int[]{2, 8, 14}) {
            for (int z : new int[]{3, 9, 14}) {
                p.drum(ALLOY, x, 2, z, 4, 2);
            }
        }
        for (int x : new int[]{2, 8, 14}) {
            for (int z : new int[]{3, 9, 14}) {
                p.drum(COBALT, x, 4, z, 2, 1);
            }
        }
        p.box(GRAPHITE, 7, 2, 7, 2, 11, 2);
        p.box(PORCELAIN, 5, 12, 5, 6, 2, 6);
        p.portal(COPPER, 8, 13, 4, 4, 0, 3);
        p.portal(GLASS, 8, 13, 3, 2, 0, 1);
        p.panel(9, 2, 0, 6, 4);
        p.box(GOLD,3,5,12,12,1,1);
        for(int x:new int[]{3,9,13}){
            p.box(STEEL,x,2,11,2,3,3);
            p.barrel(x==9?COPPER:TEAL,x,6,12,4,2,2);
        }
    }

    private static void fuelCascadePurexBench(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        for (int x : new int[]{3, 8, 13}) {
            p.drum(STEEL, x, 2, 10, 4, 10);
        }
        for (int x : new int[]{3, 8, 13}) {
            p.drum(TEAL, x, 11, 10, 4, 2);
        }
        for (int x : new int[]{3, 8, 13}) {
            p.box(COPPER, x, 13, 10, 1, 2, 1);
        }
        p.box(ALLOY, 3, 15, 10, 11, 1, 1);
        p.box(PORCELAIN, 1, 2, 2, 8, 5, 5);
        p.panel(1, 3, 1, 8, 4);
        for (int x : new int[]{10, 13}) {
            p.box(GRAPHITE, x, 2, 3, 2, 6, 3);
        }
        p.box(STEEL, 11, 7, 4, 3, 1, 6);
    }

    private static void containmentSafetyConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.drum(PORCELAIN, 8, 2, 9, 12, 8);
        p.drum(COBALT, 8, 9, 9, 12, 1);
        p.drum(PORCELAIN, 8, 10, 9, 12, 2);
        p.drum(PORCELAIN, 8, 12, 9, 10, 2);
        p.drum(PORCELAIN, 8, 14, 9, 6, 1);
        p.drum(TEAL, 8, 15, 9, 4, 1);
        p.box(GRAPHITE, 2, 2, 1, 12, 4, 4);
        p.panel(4, 3, 0, 8, 4);
        for (int x : new int[]{2, 12}) {
            p.box(AMBER, x, 5, 1, 2, 1, 2);
        }
    }

    private static void materialsPieHotcell(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 3);
        p.box(GRAPHITE, 1, 3, 5, 14, 11, 9);
        p.box(ALLOY, 2, 4, 4, 8, 10, 1);
        p.portal(COPPER, 6, 10, 2, 6, 0, 3);
        p.portal(GLASS, 6, 10, 1, 4, 0, 1);
        p.box(PORCELAIN, 3, 4, 1, 6, 2, 4);
        p.panel(10, 6, 4, 5, 6);
        for (int x : new int[]{1, 13}) {
            p.box(AMBER, x, 14, 6, 2, 2, 6);
        }
        p.box(GRILLE, 5, 14, 7, 6, 1, 6);
    }

    private static void nuclearForensicsBench(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 13, 2);
        p.box(GRAPHITE, 2, 2, 5, 6, 2, 6);
        p.drum(ALLOY, 5, 4, 7, 6, 1);
        p.box(COBALT, 3, 4, 10, 3, 8, 2);
        p.box(COBALT, 3, 11, 6, 3, 2, 5);
        p.drum(STEEL, 5, 8, 7, 4, 3);
        p.drum(GRAPHITE, 5, 13, 7, 2, 3);
        p.box(GRAPHITE, 11, 2, 8, 2, 5, 3);
        p.panel(8, 6, 7, 8, 6);
        p.drum(COPPER, 12, 2, 4, 6, 1);
        for (int x : new int[]{10, 12, 14}) {
            p.box(PORCELAIN, x, 3, 4, 1, 2, 1);
        }
    }

    private static void datingAstrophysicsLab(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.drum(STEEL, 5, 2, 6, 8, 2);
        for (int x : new int[]{3, 6}) {
            for (int z : new int[]{4, 7}) {
                p.box(COPPER, x, 4, z, 2, 1, 2);
            }
        }
        p.ring(COBALT, 9, 5, 9, 12, 6, 5);
        p.box(null, 3, 5, 3, 6, 5, 6);
        p.box(GRAPHITE, 6, 2, 11, 6, 3, 4);
        p.box(ALLOY, 2, 5, 8, 7, 2, 2);
        p.box(PORCELAIN, 11, 2, 2, 4, 6, 4);
        p.box(DISPLAY, 11, 4, 1, 4, 4, 1);
    }

    private static void aerospaceNdtBench(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        for (int x : new int[]{1, 13}) {
            p.box(STEEL, x, 2, 4, 2, 11, 8);
        }
        p.box(AMBER, 0, 12, 4, 16, 2, 8);
        p.barrel(ALLOY, 0, 9, 8, 6, 0, 5);
        p.box(COBALT, 12, 6, 4, 1, 6, 8);
        p.box(PORCELAIN, 3, 4, 0, 10, 1, 16);
        for (int z : new int[]{1, 4, 7, 10, 13}) {
            p.box(STEEL, 4, 5, z, 8, 1, 1);
        }
        p.panel(2, 1, 1, 6, 4);
    }

    private static void nuclearRocketTestStand(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        for (int x : new int[]{0, 14}) {
            p.box(AMBER, x, 2, 6, 2, 14, 5);
        }
        p.box(STEEL, 0, 15, 6, 16, 1, 5);
        p.drum(ALLOY, 8, 10, 8, 8, 5);
        p.drum(COPPER, 8, 9, 8, 6, 2);
        p.drum(STEEL, 8, 7, 8, 4, 2);
        p.drum(STEEL, 8, 6, 8, 6, 1);
        p.ring(GRAPHITE, 8, 4, 8, 8, 4, 2);
        p.ring(ALLOY, 8, 3, 8, 10, 6, 1);
        p.panel(1, 1, 2, 6, 4);
    }

    private static void kilopowerSpaceReactor(InstrumentPixels p) {
        p.plinth(STEEL, 12, 12, 2);
        p.drum(ALLOY, 8, 2, 8, 6, 5);
        p.drum(AMBER, 8, 7, 8, 10, 2);
        for (int x : new int[]{5, 9}) {
            p.box(GRAPHITE, x, 9, 7, 2, 6, 3);
        }
        p.box(COBALT, 0, 9, 6, 4, 7, 4);
        p.box(COBALT, 12, 9, 6, 4, 7, 4);
        for (int y : new int[]{10, 13}) {
            p.box(COPPER, 0, y, 7, 16, 1, 1);
        }
        p.panel(5, 1, 4, 6, 4);
    }

    private static void adsTransmutationConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 14, 14, 2);
        p.drum(GRAPHITE, 8, 2, 8, 12, 7);
        p.drum(STEEL, 8, 9, 8, 10, 2);
        p.ring(AMBER, 8, 11, 8, 8, 4, 1);
        p.drum(TEAL, 8, 11, 8, 4, 5);
        p.barrel(COBALT, 0, 14, 8, 4, 0, 8);
        for (int x : new int[]{1, 4}) {
            p.barrel(ALLOY, x, 14, 8, 4, 0, 1);
        }
        p.panel(4, 3, 1, 8, 5);
    }

    private static void nuclearQuizTerminal(InstrumentPixels p) {
        p.plinth(COBALT, 14, 12, 2);
        p.box(GRAPHITE, 6, 2, 8, 4, 10, 4);
        p.box(PORCELAIN, 1, 7, 7, 14, 9, 4);
        p.panel(2, 8, 6, 12, 7);
        p.box(STEEL, 2, 4, 2, 12, 2, 7);
        for (int x : new int[]{3, 6, 9, 12}) {
            p.box(TEAL, x, 6, 3, 1, 1, 2);
        }
        p.box(RED, 14, 8, 8, 2, 3, 2);
    }

    private static void petCtScannerConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.portal(PORCELAIN, 8, 9, 9, 14, 6, 4);
        p.portal(TEAL, 8, 9, 8, 14, 6, 1);
        p.portal(PORCELAIN, 8, 9, 5, 12, 6, 3);
        for (int x : new int[]{2, 11}) {
            p.box(ALLOY, x, 2, 7, 3, 5, 6);
        }
        p.box(STEEL, 6, 2, 2, 4, 4, 3);
        p.box(PORCELAIN, 6, 6, 0, 4, 1, 14);
        p.box(COBALT, 6, 7, 1, 4, 1, 6);
        p.box(DISPLAY, 1, 6, 5, 3, 3, 2);
    }

    private static void neutronCrossSectionBench(InstrumentPixels p) {
        p.plinth(STEEL, 16, 10, 2);
        for (int x : new int[]{1, 7, 13}) {
            p.box(GRAPHITE, x, 2, 7, 2, 7, 2);
        }
        p.barrel(TEAL, 0, 9, 8, 6, 0, 4);
        p.barrel(ALLOY, 3, 9, 8, 2, 0, 10);
        p.barrel(COPPER, 7, 9, 8, 10, 0, 2);
        p.barrel(GRAPHITE, 12, 9, 8, 6, 0, 4);
        p.panel(1, 1, 4, 6, 4);
    }

    private static void emergencyDrillConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 13, 2);
        p.box(STEEL, 2, 2, 4, 12, 5, 9);
        p.box(GRAPHITE, 0, 7, 1, 16, 2, 13);
        p.box(ALLOY, 0, 9, 9, 16, 7, 4);
        for (int x : new int[]{1, 8}) {
            p.panel(x, 9, 8, 7, 5);
        }
        for (int x : new int[]{1, 4, 7, 10, 13}) {
            p.box(AMBER, x, 14, 8, 2, 1, 1);
        }
        p.box(RED, 12, 9, 2, 2, 2, 2);
        p.box(GRILLE, 2, 9, 2, 8, 1, 4);
    }

    private static void bubbleChamberConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        for (int x : new int[]{2, 12}) {
            p.box(STEEL, x, 2, 5, 2, 8, 8);
        }
        p.portal(COPPER, 8, 8, 4, 12, 0, 9);
        p.portal(ALLOY, 8, 8, 3, 12, 8, 1);
        p.portal(GLASS, 8, 8, 3, 8, 0, 1);
        for (int x : new int[]{4, 8, 12}) {
            p.box(GRAPHITE, x, 12, 7, 1, 4, 3);
        }
        p.box(PORCELAIN, 3, 15, 6, 11, 1, 5);
        p.panel(5, 1, 2, 6, 4);
    }

    private static void solarNeutrinoObservatory(InstrumentPixels p) {
        p.plinth(STEEL, 14, 14, 2);
        p.drum(COBALT, 8, 2, 8, 14, 2);
        p.ring(COBALT, 8, 4, 8, 14, 10, 10);
        p.box(null, 4, 5, 0, 8, 9, 8);
        for (int x : new int[]{5, 8, 11}) {
            for (int y : new int[]{5, 8, 11}) {
                p.box(GOLD, x, y, 11, 1, 2, 2);
            }
        }
        p.drum(GLASS, 8, 4, 8, 10, 1);
        p.ring(ALLOY, 8, 14, 8, 14, 10, 1);
        p.panel(4, 1, 1, 8, 4);
    }

    private static void mossbauerGravityTower(InstrumentPixels p) {
        p.plinth(GRAPHITE, 14, 10, 2);
        for (int x : new int[]{2, 12}) {
            p.box(RED, x, 2, 6, 2, 14, 5);
        }
        p.box(ALLOY, 2, 15, 5, 12, 1, 7);
        p.drum(COPPER, 8, 12, 8, 4, 3);
        p.drum(ALLOY, 8, 2, 8, 6, 3);
        p.drum(TEAL, 8, 5, 8, 4, 1);
        for (int y : new int[]{4, 7, 10, 13}) {
            p.box(PORCELAIN, 2, y, 5, 2, 1, 1);
        }
        p.panel(8, 1, 4, 6, 4);
    }

    private static void bindingEnergyBench(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        p.box(GRAPHITE, 1, 2, 6, 14, 5, 6);
        p.panel(2, 2, 5, 12, 5);
        p.box(TEAL, 1, 7, 8, 2, 3, 2);
        p.box(TEAL, 3, 7, 8, 2, 6, 2);
        p.box(AMBER, 5, 7, 8, 2, 9, 2);
        p.box(COBALT, 7, 7, 8, 2, 8, 2);
        p.box(COBALT, 9, 7, 8, 2, 7, 2);
        p.box(COBALT, 11, 7, 8, 2, 6, 2);
        p.box(COBALT, 13, 7, 8, 2, 5, 2);
        for (int x : new int[]{2, 6, 10}) {
            p.box(PORCELAIN, x, 2, 3, 3, 1, 2);
        }
    }

    private static void penningTrapSpectrometer(InstrumentPixels p) {
        p.plinth(PORCELAIN, 16, 12, 2);
        for (int x : new int[]{2, 11}) {
            p.box(GRAPHITE, x, 2, 5, 3, 5, 7);
        }
        p.barrel(ALLOY, 1, 8, 8, 12, 4, 14);
        for (int x : new int[]{0, 14}) {
            p.barrel(COBALT, x, 8, 8, 12, 4, 2);
        }
        p.barrel(COPPER, 7, 8, 8, 12, 4, 2);
        for (int x : new int[]{4, 10}) {
            p.box(STEEL, x, 13, 7, 2, 3, 2);
        }
        p.panel(4, 2, 2, 8, 4);
    }

    private static void wuParityCryostat(InstrumentPixels p) {
        p.plinth(STEEL, 14, 12, 2);
        for (int x : new int[]{2, 13}) {
            p.box(GRAPHITE, x, 2, 7, 1, 13, 3);
        }
        p.drum(ALLOY, 8, 13, 8, 12, 2);
        p.drum(COPPER, 8, 11, 8, 10, 2);
        p.drum(ALLOY, 8, 8, 8, 6, 3);
        p.box(GOLD, 7, 5, 7, 2, 3, 2);
        for (int x : new int[]{3, 10}) {
            p.box(COBALT, x, 2, 5, 3, 5, 6);
        }
        p.drum(TEAL, 8, 15, 8, 6, 1);
        p.panel(5, 1, 3, 6, 4);
    }

    private static void industrialIrradiatorConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.box(PORCELAIN, 0, 2, 4, 4, 11, 10);
        p.box(PORCELAIN, 4, 2, 10, 12, 11, 4);
        p.box(PORCELAIN, 12, 2, 5, 4, 11, 5);
        p.box(STEEL, 0, 13, 4, 16, 1, 10);
        p.box(AMBER, 0, 11, 3, 4, 2, 1);
        p.box(AMBER, 12, 11, 4, 4, 2, 1);
        p.box(GRAPHITE, 3, 4, 0, 9, 1, 10);
        for (int z : new int[]{1, 4, 7}) {
            p.box(COPPER, 4, 5, z, 7, 1, 1);
        }
        p.box(ALLOY, 7, 10, 7, 1, 3, 1);
        p.box(COBALT, 5, 7, 6, 5, 3, 3);
        p.box(DISPLAY, 0, 5, 3, 4, 5, 1);
    }

    private static void radonMitigationBench(InstrumentPixels p) {
        p.plinth(STEEL, 14, 12, 2);
        p.box(PORCELAIN, 2, 2, 3, 8, 9, 9);
        p.panel(2, 5, 2, 8, 6);
        p.box(GRILLE, 3, 3, 2, 6, 2, 1);
        p.drum(TEAL, 12, 2, 9, 6, 11);
        p.ring(ALLOY, 12, 13, 9, 6, 4, 2);
        p.barrel(ALLOY, 9, 11, 9, 4, 0, 4);
        p.portal(GRAPHITE, 12, 6, 4, 4, 0, 3);
        p.box(TRACE, 11, 5, 3, 2, 2, 1);
    }

    private static void spaceRtgBayConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        for (int x : new int[]{2, 12}) {
            p.box(GRAPHITE, x, 2, 5, 2, 5, 8);
        }
        p.portal(ALLOY, 8, 8, 4, 12, 0, 11);
        p.portal(GRAPHITE, 8, 8, 2, 14, 0, 2);
        p.portal(COPPER, 8, 8, 1, 12, 8, 1);
        p.portal(GLASS, 8, 8, 1, 8, 0, 1);
        p.drum(COBALT, 8, 13, 10, 6, 3);
        for (int x : new int[]{0, 14}) {
            p.box(STEEL, x, 6, 3, 2, 5, 2);
        }
        p.box(DISPLAY, 6, 6, 0, 4, 4, 1);
    }

    private static void muographyScannerConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 12, 2);
        for (int x : new int[]{2, 13}) {
            for (int z : new int[]{4, 11}) {
                p.box(STEEL, x, 2, z, 1, 14, 1);
            }
        }
        for (int y : new int[]{3, 8, 13}) {
            p.box(COBALT, 1, y, 2, 14, 1, 12);
        }
        for (int y : new int[]{4, 9, 14}) {
            p.box(TEAL, 1, y, 3, 14, 1, 10);
        }
        for (int y : new int[]{3, 8, 13}) {
            p.box(COPPER, 0, y, 3, 1, 2, 10);
        }
        p.panel(4, 1, 1, 8, 4);
    }

    private static void tritiumFuelPlantConsole(InstrumentPixels p) {
        p.plinth(COBALT, 16, 14, 2);
        p.drum(ALLOY, 5, 2, 9, 6, 13);
        p.drum(TEAL, 12, 2, 9, 4, 9);
        for (int y : new int[]{4, 8, 12}) {
            p.ring(COPPER, 5, y, 9, 8, 6, 1);
        }
        p.box(STEEL, 5, 15, 8, 8, 1, 2);
        p.box(STEEL, 11, 11, 8, 2, 4, 2);
        p.box(GRAPHITE, 8, 2, 2, 7, 5, 5);
        p.panel(8, 3, 1, 7, 4);
    }

    private static void okloNaturalReactorConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.box(GRAPHITE, 1, 2, 3, 10, 3, 10);
        p.box(COPPER, 2, 5, 3, 10, 2, 10);
        p.box(STEEL, 1, 7, 4, 12, 2, 9);
        p.box(RED, 3, 9, 5, 9, 3, 8);
        p.box(COPPER, 4, 12, 7, 7, 1, 6);
        p.box(TEAL, 4, 4, 3, 2, 2, 6);
        p.box(TEAL, 6, 5, 3, 2, 2, 6);
        p.box(TEAL, 8, 6, 3, 2, 2, 6);
        p.box(ALLOY, 12, 2, 3, 3, 11, 4);
        p.panel(10, 4, 2, 6, 5);
    }

    private static void cp1HistoricPileConsole(InstrumentPixels p) {
        p.plinth(COPPER, 16, 14, 2);
        p.box(GRAPHITE, 1, 2, 2, 14, 5, 12);
        p.box(GRAPHITE, 2, 7, 3, 12, 3, 10);
        p.box(GRAPHITE, 4, 10, 4, 8, 2, 8);
        p.box(STEEL, 5, 12, 5, 6, 1, 6);
        for (int x : new int[]{1, 14}) {
            p.box(COPPER, x, 2, 1, 1, 11, 1);
        }
        p.box(COPPER, 1, 12, 1, 14, 1, 1);
        for (int y : new int[]{4, 6}) {
            p.box(ALLOY, 1, y, 1, 14, 1, 1);
        }
        for (int x : new int[]{4, 8, 12}) {
            p.box(COPPER, x, 2, 0, 1, 4, 4);
        }
        p.panel(5, 7, 2, 6, 4);
    }

    private static void amsSpectrometerConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.box(GRAPHITE, 6, 2, 5, 8, 5, 9);
        p.ring(COBALT, 8, 6, 8, 14, 6, 5);
        p.box(null, 0, 6, 0, 9, 5, 10);
        p.barrel(ALLOY, 0, 8, 11, 4, 0, 9);
        for (int x : new int[]{9, 13}) {
            p.box(TEAL, x, 6, 1, 2, 4, 7);
        }
        p.box(PORCELAIN, 8, 2, 1, 8, 4, 4);
        p.panel(9, 2, 0, 6, 4);
        p.box(STEEL, 1, 2, 10, 2, 5, 2);
    }

    private static void neutronDiffractometerConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 10, 2);
        for (int x : new int[]{1, 6, 12}) {
            p.box(GRAPHITE, x, 2, 6, 2, 6, 4);
        }
        p.barrel(TEAL, 0, 9, 8, 4, 0, 10);
        p.barrel(ALLOY, 10, 9, 8, 10, 0, 6);
        p.barrel(COBALT, 10, 9, 8, 10, 6, 1);
        p.drum(COPPER, 6, 7, 8, 4, 6);
        p.panel(0, 1, 3, 6, 4);
    }

    private static void ucnLifetimeBottleConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 14, 14, 2);
        p.drum(ALLOY, 8, 2, 8, 12, 3);
        p.ring(COPPER, 8, 5, 8, 14, 10, 4);
        p.ring(TEAL, 8, 9, 8, 14, 10, 1);
        p.box(STEEL, 7, 9, 13, 2, 6, 2);
        p.box(STEEL, 7, 14, 7, 2, 2, 8);
        p.box(PORCELAIN, 7, 10, 7, 2, 4, 2);
        p.panel(4, 2, 2, 8, 4);
    }

    private static void muonG2RingConsole(InstrumentPixels p) {
        p.plinth(STEEL, 14, 14, 2);
        for (int x : new int[]{2, 12}) {
            for (int z : new int[]{2, 12}) {
                p.box(GRAPHITE, x, 2, z, 2, 4, 2);
            }
        }
        p.ring(COBALT, 8, 5, 8, 16, 10, 2);
        p.ring(GOLD, 8, 7, 8, 16, 12, 1);
        p.ring(COBALT, 8, 8, 8, 16, 10, 2);
        for (int x : new int[]{1, 12}) {
            for (int z : new int[]{5, 9}) {
                p.box(PORCELAIN, x, 6, z, 3, 3, 2);
            }
        }
        for (int z : new int[]{0, 12}) {
            p.box(RED, 7, 6, z, 2, 3, 4);
        }
        p.panel(4, 1, 2, 8, 4);
    }

    private static void antimatterTrapConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 14, 12, 2);
        p.drum(STEEL, 8, 2, 8, 4, 14);
        for (int y : new int[]{3, 12}) {
            p.drum(COBALT, 8, y, 8, 8, 3);
        }
        for (int y : new int[]{6, 8, 10}) {
            p.ring(COPPER, 8, y, 8, 6, 4, 1);
        }
        for (int x : new int[]{2, 13}) {
            p.box(GRAPHITE, x, 2, 7, 1, 14, 2);
        }
        p.box(ALLOY, 2, 15, 7, 12, 1, 2);
        p.panel(4, 1, 3, 8, 4);
    }

    private static void gwKilonovaConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 16, 2);
        p.barrel(ALLOY, 3, 6, 4, 4, 0, 11);
        p.portal(ALLOY, 3, 6, 4, 4, 0, 10);
        for (int x : new int[]{3, 13}) {
            p.drum(TEAL, x, 2, 4, 6, 7);
        }
        p.drum(TEAL, 3, 2, 13, 6, 7);
        for (int x : new int[]{3, 13}) {
            p.drum(STEEL, x, 9, 4, 4, 1);
        }
        p.drum(STEEL, 3, 9, 13, 4, 1);
        p.panel(6, 1, 1, 7, 4);
    }

    private static void solarCoreConsole(InstrumentPixels p) {
        p.plinth(TEAL, 14, 14, 2);
        p.drum(ALLOY, 8, 2, 8, 8, 3);
        p.drum(COPPER, 8, 5, 8, 12, 6);
        p.drum(GOLD, 8, 11, 8, 10, 2);
        p.drum(ALLOY, 8, 13, 8, 6, 1);
        p.drum(GRAPHITE, 8, 14, 8, 2, 2);
        p.portal(PORCELAIN, 8, 8, 7, 14, 12, 2);
        p.barrel(PORCELAIN, 7, 8, 8, 14, 12, 2);
        p.panel(5, 1, 2, 6, 4);
    }

    private static void medicalCyclotronVaultConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 14, 2);
        p.drum(PORCELAIN, 8, 2, 8, 14, 10);
        p.drum(TEAL, 8, 12, 8, 14, 1);
        p.drum(PORCELAIN, 8, 13, 8, 12, 1);
        p.box(GRAPHITE, 7, 2, 1, 2, 12, 14);
        p.box(COPPER, 7, 5, 0, 2, 6, 2);
        for (int x : new int[]{1, 12}) {
            p.box(ALLOY, x, 3, 3, 3, 7, 2);
        }
        p.barrel(COBALT, 12, 8, 8, 4, 0, 4);
        p.box(DISPLAY, 2, 6, 2, 4, 4, 1);
    }

    private static void msrChemistryConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        p.drum(STEEL, 5, 2, 8, 8, 8);
        for (int y : new int[]{4, 7}) {
            p.ring(COPPER, 5, y, 8, 10, 6, 1);
        }
        p.drum(ALLOY, 5, 10, 8, 6, 1);
        p.drum(TEAL, 12, 2, 10, 6, 5);
        p.drum(GRAPHITE, 12, 7, 10, 4, 2);
        p.box(ALLOY, 4, 11, 8, 2, 4, 2);
        p.box(ALLOY, 5, 14, 8, 8, 1, 2);
        p.box(ALLOY, 12, 9, 9, 1, 5, 1);
        p.panel(8, 2, 3, 7, 5);
        p.box(STEEL, 9, 2, 4, 5, 2, 4);
    }

    private static void divertorPlasmaConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        p.box(STEEL, 1, 2, 11, 14, 11, 3);
        for (int x : new int[]{1, 12}) {
            p.box(GRAPHITE, x, 2, 3, 3, 7, 8);
        }
        p.box(COPPER, 4, 2, 3, 2, 5, 8);
        p.box(COPPER, 10, 2, 3, 2, 5, 8);
        p.box(STEEL, 6, 2, 3, 4, 3, 8);
        p.box(COBALT, 4, 12, 4, 8, 3, 8);
        p.drum(TEAL, 8, 10, 7, 4, 2);
        p.panel(5, 1, 2, 6, 4);
    }

    private static void doubleBetaConsole(InstrumentPixels p) {
        p.plinth(STEEL, 14, 14, 2);
        p.drum(COBALT, 8, 2, 8, 12, 3);
        p.ring(ALLOY, 8, 5, 8, 12, 8, 7);
        p.box(null, 2, 5, 0, 12, 7, 9);
        p.ring(COBALT, 8, 12, 8, 12, 8, 1);
        p.box(ALLOY, 3, 12, 7, 10, 1, 2);
        for (int x : new int[]{4, 7, 10}) {
            p.box(STEEL, x, 6, 7, 1, 6, 1);
        }
        for (int x : new int[]{4, 7, 10}) {
            for (int y : new int[]{6, 9}) {
                p.box(COPPER, x, y, 6, 2, 2, 3);
            }
        }
        p.panel(4, 1, 2, 8, 4);
    }

    private static void nepThrusterConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 14, 14, 2);
        for (int x : new int[]{2, 12}) {
            p.box(STEEL, x, 2, 5, 2, 5, 8);
        }
        p.portal(ALLOY, 8, 8, 5, 12, 0, 10);
        p.portal(COBALT, 8, 8, 3, 12, 8, 2);
        p.portal(TEAL, 8, 8, 3, 8, 0, 2);
        for (int x : new int[]{5, 7, 9}) {
            p.box(GRAPHITE, x, 5, 2, 1, 6, 1);
        }
        p.portal(COPPER, 8, 8, 13, 12, 6, 1);
        p.drum(STEEL, 8, 14, 9, 4, 2);
        p.box(DISPLAY, 1, 4, 3, 3, 3, 2);
    }

    private static void disruptionSpiConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        p.box(GRAPHITE, 1, 2, 4, 5, 11, 9);
        p.box(COBALT, 10, 2, 5, 3, 9, 7);
        for (int y : new int[]{6, 9, 12}) {
            p.barrel(STEEL, 1, y, 7, 2, 0, 14);
        }
        for (int y : new int[]{6, 9, 12}) {
            p.barrel(COPPER, 6, y, 7, 2, 0, 2);
        }
        p.box(ALLOY, 13, 5, 4, 2, 8, 3);
        p.box(TEAL, 14, 6, 2, 2, 6, 3);
        p.panel(1, 3, 3, 5, 6);
    }

    private static void mriNmrConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 14, 2);
        p.portal(PORCELAIN, 8, 9, 6, 14, 6, 10);
        p.portal(TEAL, 8, 9, 5, 12, 6, 1);
        p.portal(ALLOY, 8, 9, 4, 8, 6, 1);
        for (int x : new int[]{2, 11}) {
            p.box(COBALT, x, 2, 8, 3, 4, 7);
        }
        p.box(STEEL, 6, 2, 1, 4, 4, 4);
        p.box(PORCELAIN, 6, 6, 0, 4, 1, 14);
        p.box(GLASS, 6, 7, 0, 4, 1, 4);
        p.box(DISPLAY, 2, 7, 5, 2, 4, 1);
    }

    private static void radiobiologyLabConsole(InstrumentPixels p) {
        p.plinth(PORCELAIN, 14, 12, 2);
        p.box(STEEL, 10, 2, 9, 3, 13, 4);
        p.box(STEEL, 4, 13, 7, 8, 2, 5);
        p.drum(COBALT, 6, 10, 8, 6, 4);
        p.drum(COPPER, 6, 8, 8, 2, 2);
        p.box(TEAL, 2, 6, 3, 11, 1, 8);
        p.drum(GLASS, 6, 7, 8, 4, 1);
        p.drum(GRAPHITE, 6, 2, 8, 4, 4);
        p.panel(7, 1, 3, 7, 4);
    }

    private static void nuclearClockConsole(InstrumentPixels p) {
        p.plinth(GRAPHITE, 16, 14, 2);
        p.box(STEEL, 1, 2, 2, 14, 1, 12);
        for (int x : new int[]{2, 12}) {
            for (int z : new int[]{3, 11}) {
                p.box(ALLOY, x, 3, z, 2, 5, 2);
            }
        }
        for (int x : new int[]{2, 12}) {
            for (int z : new int[]{3, 11}) {
                p.box(COBALT, x, 8, z, 2, 2, 2);
            }
        }
        p.box(GOLD, 3, 8, 3, 10, 1, 1);
        p.box(GOLD, 12, 8, 4, 1, 1, 8);
        p.barrel(ALLOY, 4, 7, 11, 6, 0, 8);
        p.drum(GLASS, 7, 3, 5, 6, 8);
        p.drum(TEAL, 7, 11, 5, 6, 1);
        p.panel(8, 1, 1, 7, 4);
    }

    private static void heavyWaterTowerConsole(InstrumentPixels p) {
        p.plinth(ALLOY, 16, 12, 2);
        p.drum(STEEL, 4, 2, 9, 6, 13);
        p.drum(TEAL, 12, 2, 9, 6, 10);
        for (int y : new int[]{5, 10}) {
            p.ring(AMBER, 4, y, 9, 8, 6, 1);
        }
        for (int y : new int[]{4, 9}) {
            p.ring(ALLOY, 12, y, 9, 8, 6, 1);
        }
        p.box(ALLOY, 4, 15, 8, 9, 1, 2);
        p.box(ALLOY, 11, 12, 8, 2, 3, 2);
        p.panel(5, 1, 3, 6, 4);
    }

    private static void aneutronicFrcConsole(InstrumentPixels p) {
        p.plinth(STEEL, 16, 12, 2);
        for (int x : new int[]{1, 12}) {
            p.box(GRAPHITE, x, 2, 6, 3, 7, 5);
        }
        p.barrel(ALLOY, 0, 9, 8, 6, 0, 16);
        p.barrel(GLASS, 5, 9, 8, 10, 0, 6);
        for (int x : new int[]{2, 12}) {
            p.barrel(COPPER, x, 9, 8, 10, 0, 2);
        }
        for (int x : new int[]{5, 10}) {
            p.barrel(TEAL, x, 9, 8, 12, 8, 1);
        }
        p.panel(5, 1, 3, 6, 4);
    }

    private static void nuclearCogenerationConsole(InstrumentPixels p) {
        p.plinth(COBALT, 16, 14, 2);
        for (int y : new int[]{4, 7, 10}) {
            p.barrel(ALLOY, 0, y, 9, 4, 0, 10);
        }
        for (int x : new int[]{1, 7}) {
            p.box(COPPER, x, 2, 6, 1, 10, 6);
        }
        p.drum(TEAL, 13, 2, 8, 6, 11);
        p.drum(PORCELAIN, 13, 13, 8, 6, 1);
        p.box(STEEL, 8, 11, 7, 5, 2, 2);
        p.panel(2, 2, 5, 6, 4);
    }

    private static void colliderController(InstrumentPixels p) {
        p.mount(14, 2);
        p.plinth(GRAPHITE, 16, 14, 2);
        for (int x : new int[]{1, 13}) {
            p.box(STEEL, x, 2, 5, 2, 8, 6);
        }
        p.barrel(ALLOY, 0, 9, 8, 4, 0, 16);
        p.barrel(RED, 4, 9, 8, 12, 0, 8);
        p.barrel(GRAPHITE, 7, 9, 8, 12, 0, 2);
        for (int x : new int[]{3, 11}) {
            p.barrel(COPPER, x, 9, 8, 10, 0, 2);
        }
        p.panel(4, 1, 2, 8, 5);
    }

    private static void plantReactorController(InstrumentPixels p) {
        p.mount(16, 3);
        p.plinth(GRAPHITE, 14, 12, 2);
        p.drum(STEEL, 8, 2, 7, 10, 8);
        p.drum(ALLOY, 8, 10, 7, 12, 2);
        p.drum(PORCELAIN, 8, 12, 7, 8, 1);
        for (int x : new int[]{5, 8, 11}) {
            for (int z : new int[]{5, 8}) {
                p.box(COPPER, x, 13, z, 1, 3, 1);
            }
        }
        p.barrel(ALLOY, 0, 8, 7, 4, 0, 16);
        p.panel(4, 3, 1, 8, 5);
    }

    private static void turbineController(InstrumentPixels p) {
        p.mount(10, 2);
        p.plinth(STEEL, 16, 14, 3);
        for (int x : new int[]{1, 13}) {
            p.box(GRAPHITE, x, 3, 5, 2, 5, 6);
        }
        p.barrel(ALLOY, 0, 9, 8, 4, 0, 16);
        p.barrel(COPPER, 1, 9, 8, 6, 0, 2);
        p.barrel(COPPER, 4, 9, 8, 8, 0, 2);
        p.barrel(COPPER, 7, 9, 8, 10, 0, 2);
        p.barrel(TEAL, 10, 9, 8, 12, 0, 4);
        p.barrel(STEEL, 14, 9, 8, 8, 0, 1);
        p.panel(2, 1, 2, 8, 4);
    }

    private static void box(Parts m, float x, float y, float z, float u, float v, float w, String finish) {
        m.part(x, y, z, u, v, w, finish, 0);
    }
}
