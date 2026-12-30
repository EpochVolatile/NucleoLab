package com.nucleolab.guide;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.collider.StandardModelParticle;
import com.nucleolab.physics.collider.DetectorEvent;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.plant.ReactorArchetype;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FieldGuideTest {
    private static final Path DATA = Path.of(System.getProperty("nucleolab.projectRoot", "."), "src/generated/resources");

    @Test
    void allExperimentsArticlesAndNuclidesHaveLocalizedEntries() throws IOException {
        assertEquals(6, Experiment.stageOne().size());
        assertEquals(8, Experiment.stageTwo().size());
        assertEquals(3, Experiment.stageThree().size());
        assertEquals(10, Experiment.stageFour().size());
        assertEquals(6, Experiment.stageFive().size());
        assertEquals(9, Experiment.stageSix().size());
        assertEquals(8, Experiment.stageSeven().size());
        assertEquals(5, Experiment.stageEight().size());
        assertEquals(7, Experiment.stageNine().size());
        assertEquals(7, Experiment.stageTen().size());
        assertEquals(7, Experiment.stageEleven().size());
        assertEquals(4, Experiment.stageTwelve().size());
        assertEquals(4, Experiment.stageThirteen().size());
        assertEquals(4, Experiment.stageFourteen().size());
        assertEquals(4, Experiment.stageFifteen().size());
        assertEquals(4, Experiment.stageSixteen().size());
        assertEquals(4, Experiment.stageSeventeen().size());
        assertEquals(4, Experiment.stageEighteen().size());
        assertEquals(4, Experiment.stageNineteen().size());
        assertEquals(4, Experiment.stageTwenty().size());
        assertEquals(4, Experiment.stageTwentyOne().size());
        assertEquals(4, Experiment.stageTwentyTwo().size());
        assertEquals(4, Experiment.stageTwentyThree().size());
        assertEquals(4, Experiment.stageTwentyFour().size());
        assertEquals(128, Experiment.values().length);
        assertEquals(80, NuclideRegistry.core().size());
        assertTrue(FusionArchetype.CATALOG.stream().allMatch(a -> a.live), "All 10 fusion routes must be live");
        assertEquals(22, DetectorArchetype.CATALOG.size(), "Unified Detector Atlas must catalog 22 detectors");
        assertTrue(DetectorArchetype.CATALOG.stream().allMatch(a -> a.live), "All 22/22 detectors must be live!");
        assertEquals(22, DetectorArchetype.liveCount(), "All 22/22 detectors must be live!");
        for (String locale : List.of("zh_cn", "en_us")) {
            var lang = read("assets/nucleolab/lang/" + locale + ".json");
            for (String reading : List.of("rate", "peak_rate", "threshold")) {
                String line=lang.get("reading.nucleolab."+reading).getAsString();
                assertTrue(line.contains("µSv/h"), line);
                assertEquals(1, line.split("%s", -1).length - 1, line);
            }
            for (var key : List.of("guide.nucleolab.datlas.col_scint", "guide.nucleolab.datlas.col_other"))
                assertTrue(lang.get(key).getAsString().contains("%s"), key);
            for (var exp : Experiment.values()) {
                for (var part : List.of("title", "goal", "steps", "result")) require(lang, exp.id + "." + part);
                for (var part : List.of("title", "body", "note")) require(lang, "article." + exp.article + "." + part);
            }
            for (var spec : NuclideRegistry.core()) require(lang, "nuclide." + spec.id());
            for (var arch : ReactorArchetype.CATALOG) {
                for (var part : List.of("short", "axes", "desc", "safety")) require(lang, "atlas." + part + "." + arch.id);
            }
            for (var farch : FusionArchetype.CATALOG) {
                assertFalse(lang.get("fusionlab.nucleolab.arch." + farch.id).getAsString().isBlank(), farch.id);
                for (var part : List.of("short", "axes", "desc", "challenge", "site")) require(lang, "fatlas." + part + "." + farch.id);
            }
            for (var darch : DetectorArchetype.CATALOG) {
                assertFalse(lang.get("detector.nucleolab.arch." + darch.id).getAsString().isBlank(), darch.id);
                for (var part : List.of("short", "desc", "risk", "use")) require(lang, "datlas." + part + "." + darch.id);
            }
            for (var particle : StandardModelParticle.ALL) {
                require(lang, "sm.name." + particle.id());
                require(lang, "sm.hint." + particle.id());
            }
            for (var tag : DetectorEvent.Tag.values()) {
                var key = "collider.nucleolab.tag." + tag.name().toLowerCase(java.util.Locale.ROOT);
                assertFalse(lang.get(key).getAsString().isBlank());
            }
            for (var article : List.of("fuel", "waste", "confinement", "neutrinos")) {
                for (var part : List.of("title", "body", "note")) require(lang, "article." + article + "." + part);
            }
            for (var part : List.of("floor", "core", "water", "power", "apps", "cloud", "beam", "fuel",
                    "fusion_floor", "fusion_ring", "fusion_roof", "collider")) require(lang, "plan." + part + ".body");
        }
    }

    @Test
    void advancementsRequireEveryListedStep() throws IOException {
        for (var exp : Experiment.values()) {
            var json = read("data/nucleolab/advancement/experiments/" + exp.id + ".json");
            assertEquals(Set.copyOf(exp.criteria), json.getAsJsonObject("criteria").keySet());
            var groups = json.getAsJsonArray("requirements");
            assertEquals(exp.criteria.size(), groups.size());
            for (var group : groups) assertEquals(1, group.getAsJsonArray().size());
            assertEquals("guide.nucleolab." + exp.id + ".title",
                    json.getAsJsonObject("display").getAsJsonObject("title").get("translate").getAsString());
        }
    }

    @Test
    void attachmentAndNetworkPreservePartialProgress() {
        var data = new PlayerDiscoveryData(Set.of("k40", "u238"), Set.of(Experiment.CHART.id), Set.of("radiations"));
        var json = PlayerDiscoveryData.CODEC.encodeStart(JsonOps.INSTANCE, data).getOrThrow();
        assertEquals(data, PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
        var buf = Unpooled.buffer();
        try {
            var packet = new SyncDiscoveryPayload(data, 5, true);
            SyncDiscoveryPayload.CODEC.encode(buf, packet);
            assertEquals(packet, SyncDiscoveryPayload.CODEC.decode(buf));
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }

    @Test
    void legacyNotebookDefaultsAndMagneticComparisonsRoundTrip() {
        var old = JsonParser.parseString("""
                {"nuclides":["mo99"],"experiments":["exp_01_background"],"articles":["background"]}
                """);
        var read = PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, old).getOrThrow();
        assertTrue(read.discoveredParticles().isEmpty());
        assertTrue(read.standardModel().isEmpty());
        assertTrue(read.deflections().isEmpty());
        assertTrue(read.completed(Experiment.BACKGROUND));
        assertTrue(read.discoveredNuclides().contains("mo99"));
        var newData = read.withObservations(Set.of("electron", "positron"), Set.of("electron@1", "positron@-1"));
        var json = PlayerDiscoveryData.CODEC.encodeStart(JsonOps.INSTANCE, newData).getOrThrow();
        assertEquals(newData, PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow());
        var buf = Unpooled.buffer();
        try {
            var packet = new SyncDiscoveryPayload(newData, 0, false);
            SyncDiscoveryPayload.CODEC.encode(buf, packet);
            assertEquals(packet, SyncDiscoveryPayload.CODEC.decode(buf));
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }

    @Test void stageTwoNotebookKeepsAllFiveFieldsWhenTheWallIsAdded() {
        var old = JsonParser.parseString("""
                {"nuclides":["sr90","u235"],"experiments":["exp_14_xenon_and_fuel_cycle"],"articles":["xenon"],
                 "particles":["electron","cosmic_muon"],"deflections":["electron@-1"]}
                """);
        var legacy = PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, old).getOrThrow();
        assertEquals(new PlayerDiscoveryData(Set.of("sr90","u235"), Set.of(Experiment.FUEL_CYCLE.id), Set.of("xenon"),
                Set.of("electron","cosmic_muon"), Set.of("electron@-1"), Set.of(), Set.of()), legacy);
        assertTrue(legacy.reactorArchetypes().isEmpty());
        assertTrue(legacy.fusionArchetypes().isEmpty());
        assertTrue(legacy.detectorArchetypes().isEmpty());
        var full = legacy.withStandardModel(Set.copyOf(StandardModelParticle.IDS))
                .withReactorArchetypes(Set.of("pwr", "bwr", "msr_thermal", "sfr"))
                .withDetectorArchetypes(Set.of("nai_tl", "lyso_ce"));
        assertEquals(full, full.withObservations(legacy.discoveredParticles(), legacy.deflections()));
        var saved = PlayerDiscoveryData.CODEC.encodeStart(JsonOps.INSTANCE, full).getOrThrow();
        assertEquals(17, saved.getAsJsonObject().getAsJsonArray("standard_model").size());
        assertEquals(4, saved.getAsJsonObject().getAsJsonArray("reactor_archetypes").size());
        assertEquals(2, saved.getAsJsonObject().getAsJsonArray("detector_archetypes").size());
        assertEquals(full, PlayerDiscoveryData.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow());
        var buf = Unpooled.buffer();
        try {
            var packet = new SyncDiscoveryPayload(full, 7, 3, true, true);
            SyncDiscoveryPayload.CODEC.encode(buf, packet);
            assertEquals(packet, SyncDiscoveryPayload.CODEC.decode(buf));
            assertFalse(buf.isReadable());
        } finally {
            buf.release();
        }
    }

    @Test
    void optionalModSoftCompatRecipesCarryModLoadedConditions() throws IOException {
        for (var pair : List.of(
                List.of("create", "data/nucleolab/recipe/compat/create/crystal_puller_head_brass.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/optical_polishing_bench_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/inert_gas_cylinder_pressurized.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/gas_tube_fabricator_pump.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/p10_gas_cylinder_valve.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/cvd_reactor_controller_vacuum.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/semiconductor_fab_bench_stage.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/bonner_sphere_pe_molded.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/auto_crdm_controller_servo.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/neutron_detector_bench_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/zone_refining_furnace_coil.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/dosimetry_reader_oven_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/beam_profiler_2d_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/iso_dosimetry_rail_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/manganese_bath_tank_pump.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/shadow_cone_assembly_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/fodo_quadrupole_magnet_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/hot_cell_workstation_manipulator.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/radiotherapy_gantry_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/undulator_magnet_array_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/spallation_neutron_source_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/onion_solenoid_coil_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/fuel_cascade_purex_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/containment_safety_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/materials_pie_hotcell_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/gantry_steel_drum_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/centrifuge_rotor_column_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/nuclear_rocket_test_stand_create.json"),
                List.of("create", "data/nucleolab/recipe/compat/create/space_radiator_panel_create.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/spectrum_data_card_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/sipm_sensor_silicon.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/mca_spectrometer_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/gas_detector_test_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/hpge_cryostat_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/charge_sensitive_preamp_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/semiconductor_test_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/nim_coincidence_module_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/rps_voting_cabinet_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/control_room_console_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/spad_microcell_wafer_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/metrology_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/modern_spectrometer_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/calibration_certificate_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/absolute_activity_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/clinical_calibrator_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/tandem_linac_injector_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/ring_accelerator_console_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/isotope_target_station_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/synchrotron_light_source_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/deep_underground_lab_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/cosmic_rib_observatory_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/nuclear_forensics_bench_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/dating_astrophysics_lab_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/tmr_radhard_chip_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/isotopic_survey_scanner_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/ads_transmutation_console_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/nuclear_quiz_terminal_ae2.json"),
                List.of("ae2", "data/nucleolab/recipe/compat/ae2/kilopower_space_reactor_ae2.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/hermetic_window_seal_solder.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/purified_halide_salt_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/ceramic_feedthrough_seal.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/guard_ring_tinkers.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/n_type_silicon_wafer_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/gold_evaporation_target_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/fission_chamber_probe_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/ic_signal_cable_shielded.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/raw_ge_6n_ingot_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/dynode_chain_assembly_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/dosimetry_primary_standard_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/cadmium_foil_cover_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/niobium_srf_cavity_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/beam_dump_shield_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/tungsten_spallation_target_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/onion_collider_hall_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/irradiated_alloy_coupon_smeltery.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/aerospace_ndt_bench_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/containment_concrete_dome_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/core_catcher_crucible_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/ntr_graphite_nozzle_alloy.json"),
                List.of("tconstruct", "data/nucleolab/recipe/compat/tconstruct/carbide_ntr_fuel_rod_smeltery.json")
        )) {
            var json = read(pair.get(1));
            var conds = json.getAsJsonArray("neoforge:conditions");
            assertNotNull(conds, "Missing neoforge:conditions in " + pair.get(1));
            var c0 = conds.get(0).getAsJsonObject();
            assertEquals("neoforge:mod_loaded", c0.get("type").getAsString());
            assertEquals(pair.get(0), c0.get("modid").getAsString());
        }
    }

    private static JsonObject read(String path) throws IOException {
        return JsonParser.parseString(Files.readString(DATA.resolve(path))).getAsJsonObject();
    }

    private static void require(JsonObject lang, String id) {
        var value = lang.get("guide.nucleolab." + id);
        assertNotNull(value, id);
        assertFalse(value.getAsString().isBlank(), id);
    }
}
