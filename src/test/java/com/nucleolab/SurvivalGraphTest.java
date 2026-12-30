package com.nucleolab;

import com.google.gson.JsonObject;
import com.nucleolab.process.ProcessSpec;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Supply / existence graph. Every ingredient on one edge is required.
 * Different edges to the same product are alternatives. Never seed a machine output. */
class SurvivalGraphTest {
    @Test void firstFieldWorkHasAnIndependentForestAndMineRoute() throws IOException {
        var supplies=new HashSet<>(List.of(("minecraft:copper_ingot minecraft:stick minecraft:charcoal minecraft:iron_ingot "
                +"minecraft:compass minecraft:redstone minecraft:glass minecraft:tripwire_hook minecraft:cauldron "
                +"minecraft:copper_block minecraft:hopper minecraft:dispenser minecraft:repeater minecraft:lever "
                +"minecraft:iron_nugget minecraft:redstone_torch minecraft:paper minecraft:flint").split(" ")));
        // The two engineering recipes take a previously built trunk or a separation product.
        supplies.addAll(List.of("nucleolab:power_trunk","nucleolab:rare_earth"));
        for(String output:List.of("lab_notebook","ore_compass","gamma_prospector","neutron_logging_rig",
                "separation_tower","priority_tap","pgna_sorter","charcoal_wick")){
            var file=DATA.resolve("recipe/fieldwork/"+output+".json");
            assertTrue(Files.isRegularFile(file),"No local fallback for "+output);
            var json=read(file);
            var parts=json.getAsJsonArray("ingredients");
            assertTrue(parts.size()>1&&parts.size()<=(output.equals("lab_notebook")?4:9),output);
            for(var part:parts)assertTrue(supplies.contains(part.getAsJsonObject().get("item").getAsString()),
                    "Unexplained prerequisite in "+file+" "+part);
            var product=json.getAsJsonObject("result").get("id").getAsString();
            assertEquals("nucleolab:"+output,product);
            supplies.add(product);
        }
    }

    private static final Path ROOT = Path.of(System.getProperty("nucleolab.projectRoot", "."));
    private static final Path GENERATED = ROOT.resolve("src/generated/resources");
    private static final Path DATA = GENERATED.resolve("data/nucleolab");
    private static final Path ASSETS = GENERATED.resolve("assets/nucleolab");
    private static final String ORES =
            "galena_ore borax_ore uraninite_ore monazite_sand zircon_ore fluorite_cluster brine_ore";
    private static final Map<String, Set<String>> TAGS = Map.of(
            "ae2", Set.of("c:gems/fluix","c:gems/certus_quartz","c:silicon"),
            "create", Set.of("c:plates/copper","c:plates/iron","c:ingots/brass"),
            "tconstruct", Set.of("c:ingots/amethyst_bronze","c:gems/quartz"));

    private record Edge(String product, List<String> needs, String source) {}
    private final List<Edge> edges = new ArrayList<>();

    private static List<Path> files(Path dir) throws IOException {
        try (var stream = Files.walk(dir)) {
            return stream.filter(p -> p.toString().endsWith(".json")).sorted().toList();
        }
    }
    private static JsonObject read(Path path) throws IOException {
        return JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    }
    private static Set<String> ids(Path dir) throws IOException {
        Set<String> result = new TreeSet<>();
        for (var file : files(dir)) result.add(file.getFileName().toString().replace(".json",""));
        return result;
    }

    private void processes(String products, String inputs) {
        var needs=new ArrayList<>(List.of(inputs.split(" ")));
        // A part in a recipe is still a kit. A machine used in an action must
        // also have an independent path through installation and calibration.
        for(var name:inputs.split(" "))if(com.nucleolab.engineering.Precision.kits().containsKey(name))
            needs.add("@installed/"+name);
        for (String id : products.split(" ")) edges.add(new Edge(id,needs,"process"));
    }

    private void addProcess(Path path,JsonObject recipe,Set<String> items,Set<String> goals) {
        String machine=recipe.get("machine").getAsString().replace("nucleolab:","");
        assertTrue(items.contains(machine),path.toString());
        var inputs=recipe.getAsJsonArray("inputs");
        var outputs=recipe.getAsJsonArray("products");
        String nuclide=recipe.has("nuclide")?recipe.get("nuclide").getAsString():"";
        var mode=recipe.has("mode")?ProcessSpec.Mode.valueOf(recipe.get("mode").getAsString().toUpperCase(Locale.ROOT)):
                ProcessSpec.Mode.DIRECT;
        var spec=new ProcessSpec(machine,mode,inputs.size(),outputs.size(),recipe.get("fe").getAsInt(),
                recipe.get("ticks").getAsInt(),recipe.has("water_mb")?recipe.get("water_mb").getAsInt():0,nuclide);
        assertNull(spec.error(),path.toString());
        var needs=new ArrayList<>(List.of(machine));
        if(com.nucleolab.engineering.Precision.kits().containsKey(machine))needs.add("@installed/"+machine);
        if(machine.equals("orbital_console"))needs.add("@orbit");
        if(machine.equals("xfel_console"))needs.add("@xfel");
        if(spec.fe()>0)needs.add("@power");
        if(spec.water()>0)needs.add("minecraft:water_bucket");
        if(!nuclide.isEmpty())needs.add("@"+nuclide);
        switch(mode){
            case EXHIBIT -> needs.add("@observed/"+outputs.get(0).getAsJsonObject().get("id").getAsString().replace("nucleolab:",""));
            case WELL -> needs.addAll(List.of("uraninite_ore","injection_well"));
            case HYDROGEN -> needs.add("@helium");
            case COOLED -> needs.addAll(List.of("spent_fuel_rack","minecraft:water_bucket"));
            case CHECKED -> needs.addAll(List.of("@hot","reference_well","clinical_calibrator_tcs_bench"));
            default -> {}
        }
        for(var in:inputs) {
            var ingredient=in.getAsJsonObject();
            assertEquals(1,ingredient.size());
            if(ingredient.has("tag"))needs.add("#"+ingredient.get("tag").getAsString());
            else {
                String id=ingredient.get("item").getAsString().replace("nucleolab:","");
                needs.add(machine.equals("vehicle_assembly_dock")?"@packed/"+id:id);
            }
        }
        // Every individual process must close, even when its product has an easier alternative.
        String route="@"+path.toString().replace((char)92,'/');
        edges.add(new Edge(route,needs,route));
        goals.add(route);
        for(var output:outputs) {
            var o=output.getAsJsonObject();
            int count=o.has("count")?o.get("count").getAsInt():1;
            assertTrue(count>0 && count<=64,path.toString());
            String id=o.get("id").getAsString().replace("nucleolab:","");
            assertTrue(items.contains(id)||id.startsWith("minecraft:"),id);
            edges.add(new Edge(id,List.of(route),route));
        }
    }

    private void commonTags(Set<String> items) throws IOException {
        var folder=GENERATED.resolve("data/c/tags/item");
        for(var path:files(folder)){
            String key="#c:"+folder.relativize(path).toString().replace((char)92,'/').replace(".json","");
            var values=read(path).getAsJsonArray("values");
            assertFalse(values.isEmpty(),key);
            for(var member:values){
                var id=member.getAsString().replace("nucleolab:","");
                assertTrue(items.contains(id)||id.startsWith("#c:")||id.startsWith("minecraft:"),member.toString());
                edges.add(new Edge(key,List.of(id),key));
            }
        }
        processes("#minecraft:saplings","minecraft:oak_sapling");
    }

    private void machines() {
        // @ nodes distinguish installed facilities, samples, batches and energy provenance.
        processes("minecraft:comparator minecraft:observer", "minecraft:quartz minecraft:redstone");
        processes("minecraft:oak_slab","minecraft:oak_planks");
        processes("minecraft:barrel","minecraft:oak_planks minecraft:oak_slab");
        processes("minecraft:cartography_table","minecraft:oak_planks minecraft:paper");
        processes("@builder1","@clean energy_buffer engineering_table builders_chest blueprint_cannon work_order");
        processes("@builder2","@builder1 separation_tower pgna_sorter");
        processes("@builder3","@builder2 vehicle_assembly_dock neutron_chamber flash_suite");
        processes("@observed/particle_core @observed/track_portrait","cloud_chamber @power");
        processes("@observed/museum_specimen","@ocean coincidence_film");
        processes("defence_medal","defence_journal @installed/plant_reactor_controller @installed/salt_accumulator @power");
        processes("minecraft:cyan_stained_glass","minecraft:glass minecraft:cyan_dye");
        processes("minecraft:smooth_quartz_stairs","minecraft:smooth_quartz");
        processes("minecraft:gray_dye","minecraft:black_dye minecraft:white_dye");
        processes("minecraft:light_gray_dye","minecraft:gray_dye minecraft:white_dye");
        for(var shade:List.of("gray","light_gray"))
            processes("minecraft:"+shade+"_concrete","minecraft:sand minecraft:gravel minecraft:"+shade+"_dye minecraft:water_bucket");
        processes("@orbit","@installed/orbital_console @power reserve_pack carbide_ntr_fuel_rod liquid_xenon_bottle "
                +"orbital_heat_pipe titanium_leaf radiator_spar radiator_manifold docking_bearing spin_hub rover_coupler "
                +"xenon_ion_optics burst_monitor orbital_crucible minecraft:cyan_stained_glass minecraft:smooth_quartz_stairs "
                +"minecraft:polished_deepslate minecraft:smooth_quartz_slab minecraft:polished_andesite minecraft:sea_lantern "
                +"minecraft:blue_terracotta minecraft:gray_concrete minecraft:light_blue_stained_glass minecraft:waxed_cut_copper "
                +"minecraft:smooth_quartz minecraft:light_gray_concrete");
        processes("@xfel","@installed/xfel_console niobium_cavity sc_undulator beam_bellows xfel_lens pump_optics xfel_sensor pump_probe_stage @power "
                +"minecraft:blue_terracotta minecraft:cyan_concrete minecraft:dark_prismarine_slab minecraft:iron_bars "
                +"minecraft:light_blue_stained_glass minecraft:polished_andesite minecraft:polished_andesite_slab "
                +"minecraft:polished_deepslate minecraft:sea_lantern minecraft:smooth_quartz minecraft:smooth_quartz_slab "
                +"minecraft:smooth_stone minecraft:smooth_stone_slab minecraft:waxed_cut_copper minecraft:waxed_cut_copper_slab "
                +"minecraft:waxed_oxidized_cut_copper");
        processes("minecraft:daylight_detector","minecraft:oak_slab minecraft:glass minecraft:quartz");
        processes("minecraft:blue_terracotta","minecraft:clay_ball minecraft:blue_dye minecraft:furnace");
        processes("minecraft:light_blue_stained_glass","minecraft:glass minecraft:light_blue_dye");
        processes("minecraft:dark_prismarine_slab","minecraft:prismarine_shard minecraft:black_dye");
        processes("minecraft:polished_andesite minecraft:polished_andesite_slab","minecraft:cobblestone minecraft:quartz");
        processes("minecraft:polished_deepslate","minecraft:deepslate");
        processes("minecraft:smooth_stone minecraft:smooth_stone_slab","minecraft:cobblestone minecraft:furnace");
        processes("minecraft:smooth_quartz minecraft:smooth_quartz_slab","minecraft:quartz_block minecraft:furnace");
        processes("minecraft:waxed_cut_copper minecraft:waxed_cut_copper_slab minecraft:waxed_oxidized_cut_copper",
                "minecraft:cut_copper minecraft:honeycomb");
        processes("minecraft:sea_lantern","minecraft:prismarine_shard minecraft:prismarine_crystals");
        processes("minecraft:cyan_concrete","minecraft:sand minecraft:gravel minecraft:cyan_dye minecraft:water_bucket");
        processes("minecraft:cut_copper","minecraft:copper_block");
        processes("commissioning_certificate","@installed/pgna_sorter");
        for(var entry:com.nucleolab.engineering.Precision.kits().entrySet()){
            var key=entry.getKey();
            edges.add(new Edge("@installed/"+key,List.of(key,"@builder"+entry.getValue()),"calibration"));
        }
        processes("@pool", "pool_reactor_controller reactor_pool_wall reactor_core_grid graphite_moderator leu_fuel_assembly control_rod_assembly minecraft:water_bucket");
        processes("@clean", "@pool heat_exchanger steam_turbine minecraft:water_bucket");
        processes("@power", "coal_generator minecraft:coal");
        processes("@power", "@clean");
        processes("minecraft:cobbled_deepslate", "minecraft:deepslate minecraft:iron_pickaxe");
        processes("minecraft:stick", "minecraft:oak_planks");
        processes("minecraft:torch", "minecraft:stick minecraft:charcoal");
        processes("field_torch", "minecraft:torch");
        processes("@lit", "@power light_feeder light_conduit work_strip charcoal_wick field_torch");
        processes("@lighting", "@lit @clean high_bay yard_flood");
        processes("minecraft:minecart", "minecraft:iron_ingot");
        processes("@ocean","sounder_kit reserve_pack fuel_column_naval_compact echo_sounder");
        processes("abyss_water","@ocean minecraft:glass_bottle");
        processes("manganese_nodule","@ocean");
        processes("coincidence_film","@ocean abyss_array ni63_power_module minecraft:paper");
        processes("@expedition", "@microgrid @isotopes rover_kit field_slate outpost_terminal");
        processes("@dock","@expedition stirling_dock vacuum_wing radiator_truss polar_relay carbide_ntr_fuel_rod light_feeder light_conduit work_strip high_bay");
        processes("surface_core","@dock rover_drill minecraft:cobbled_deepslate");
        processes("@sortie","surface_core @dock titanium_shell survey_dish island_drive alloy_core_case cosmic_plate_case");
        processes("@microgrid", "@lighting island_inverter storage_frame reserve_pack power_trunk priority_tap load_bank");
        processes("@course", "science_lectern mist_lab geiger_desk science_board village_boiler carbon_analyzer");
        processes("nuclear_graphite", "@clean graphite_kiln minecraft:coal");
        processes("stored_carbonate", "@clean dac_tower");
        processes("@transition", "@course induction_furnace district_grid nuclear_graphite stored_carbonate");
        processes("enriched_uranium_pellet depleted_uranium_ingot", "gas_centrifuge uraninite_ore @power");
        processes("spent_fuel_assembly", "@pool");
        processes("vitrified_waste_block", "spent_fuel_assembly spent_fuel_rack minecraft:water_bucket vitrification_kiln minecraft:glass borax_ore @power");
        processes("tc99m_tracer", "medical_isotope_generator @mo99");
        processes("selected_seeds", "gamma_irradiator @co60 minecraft:wheat_seeds");
        processes("operator_license_badge", "emergency_drill_console");
        processes("lsc_vial scintillator_ingot", "polymerization_bench purified_styrene organic_fluor_powder inert_gas_cylinder @power");
        processes("detector_probe", "scintillator_ingot optical_polishing_bench glovebox_assembly_bench pmt_tube optical_silicone_grease hermetic_window_seal light_tight_housing");
        processes("gas_detector_assembly", "gas_tube_fabricator polished_metal_cylinder tungsten_anode_wire ceramic_feedthrough guard_ring_assembly inert_gas_cylinder");
        processes("hpge_12n_ingot", "zone_refining_furnace raw_ge_6n_ingot @power");
        processes("poly_cvd_diamond_wafer sc_cvd_diamond_wafer", "cvd_reactor_controller cvd_chamber_casing diamond_seed_substrate methane_hydrogen_gas @power");
        processes("semiconductor_detector_assembly", "semiconductor_fab_bench n_type_silicon_wafer dopant_implant_kit gold_evaporation_target sio2_passivation_film guard_ring_assembly ceramic_feedthrough");
        processes("@qc", "absolute_activity_bench calibration_certificate @co60");
        processes("@hot", "@qc hot_cell_workstation lead_glass lead_block hepa_filter_cartridge");
        processes("@target", "isotope_target_station minecraft:iron_ingot minecraft:water_bucket");
        processes("fdg_f18_vial at211_tat_vial", "@target @hot");
        processes("lu177_psma_vial", "@target @hot yb_target");
        processes("iodine_capsule", "@target @hot reference_well clinical_calibrator_tcs_bench radiopharmacy_qc");
        processes("lutetium_rlt", "lu177_psma_vial reference_well clinical_calibrator_tcs_bench radiopharmacy_qc");
        processes("actinium_rlt", "medical_cyclotron_vault_console @ra226 @hot reference_well clinical_calibrator_tcs_bench radiopharmacy_qc");
        processes("boron_bpa", "borax_ore minecraft:sugar radiopharmacy_qc");
        processes("@prevention", "radon_monitor radon_exhaust minecraft:redstone_block consultation_desk");
        processes("diagnosis_report", "@prevention pet_ct_scanner_console @f18 reference_well clinical_calibrator_tcs_bench");
        processes("recovery_certificate healer_pennant", "diagnosis_report radiotherapy_gantry_console");
        processes("@clinic", "recovery_certificate spect_camera_console @tc99m mri_nmr_console flash_suite boron_bpa iodine_capsule lutetium_rlt actinium_rlt");
        processes("rare_earth yb_target mineral_tailings", "separation_tower @power monazite_sand");
        processes("zircon_cladding hafnium_rod", "separation_tower @power zircon_ore");
        processes("lithium6_blanket lithium7_salt", "separation_tower @power brine_ore");
        processes("yellowcake", "isl_wellhead injection_well uraninite_ore minecraft:water_bucket @power");
        processes("uranium_grain", "pgna_sorter mineral_tailings @power");
        processes("haleu_pellet", "gas_centrifuge uf6_feed @power");
        processes("@mine", "gamma_prospector neutron_logging_rig haleu_pellet uranium_grain lithium7_salt fluorite_cluster yellowcake hafnium_rod zircon_cladding");
        processes("mapped_case", "ancient_case neutron_chamber");
        processes("relic_plan rare_core", "mapped_case heps_diffraction");
        processes("mapped_fuel", "cracked_assembly heps_nano");
        processes("long_life_fuel", "mapped_fuel heps_nano zircon_cladding");
        processes("@breeder", "breeding_chamber @co60");
        processes("hardy_wheat", "@breeder minecraft:wheat_seeds");
        processes("hardy_oak", "@breeder minecraft:oak_sapling");
        processes("hardy_potato", "@breeder minecraft:potato");
        processes("hardy_carrot", "@breeder minecraft:carrot");
        processes("sterile_ration", "@breeder minecraft:bread");
        processes("sealed_nickel_source", "@pool nickel_target");
        // Keep the isotope identity on each path, so a cobalt batch cannot
        // satisfy a missing thermal or direct source in the survival graph.
        processes("minecraft:dropper", "minecraft:cobblestone minecraft:redstone");
        processes("@return_ni63 return_capsule", "nickel_target @clean isotope_rabbit");
        processes("@return_co60 return_capsule", "co59_target @clean isotope_rabbit");
        processes("@seal_ni63 assayed_source", "@return_ni63 source_assay source_jacket @power");
        processes("@seal_ni63 assayed_source", "sealed_nickel_source source_assay source_jacket @power");
        processes("@seal_co60 assayed_source", "@return_co60 source_assay source_jacket @power");
        for (String source : List.of("c14","h3","pu238","sr90","am241","co60","cs137")) {
            processes("@seal_" + source + " assayed_source",
                    "@" + source + " nuclide_analyzer source_assay source_jacket @power");
        }
        for (String source : List.of("ni63","c14","h3","pu238","sr90","am241")) {
            var converter = Set.of("ni63","c14","h3").contains(source) ? "diamond_junction" : "thermopile_stack";
            processes(source + "_power_module", "@seal_" + source + " " + converter + " isotope_cell_press @power");
        }
        processes("@transmission", "transmission_gauge transmission_receiver @seal_co60 @seal_cs137 minecraft:paper minecraft:glass");
        processes("@isotopes", "@return_ni63 @return_co60 @transmission isotope_power_dock ni63_power_module c14_power_module h3_power_module pu238_power_module sr90_power_module am241_power_module");
        processes("@helium", "plant_reactor_controller vessel_hull fuel_column_triso moderator_graphite_column coolant_port coolant_pump coolant_pipe crdm_drive intermediate_hx_unit turbine_controller turbine_casing turbine_shaft turbine_blade_rotor generator_coil_block condenser_basin cooling_tower_shell @power");
        processes("hydrogen_cell", "@helium process_heat_reformer");
        processes("clean_hydrogen", "@helium iodine_plant minecraft:water_bucket");
        processes("@backend", "vitrified_waste_block disposal_canister deep_repository monitoring_well bentonite minecraft:granite");
        processes("@grid", "sealed_nickel_source demo_grid deuterium_cell lithium6_blanket nickel_diamond_cell isotope_monitor clean_hydrogen");
    }

    @Test void standaloneOverworldClosure() throws IOException {
        Set<String> items = ids(ASSETS.resolve("models/item"));
        Set<String> goals = new TreeSet<>(items);
        goals.addAll(List.of("@transition","@prevention","@clinic","@mine","@backend","@grid","@isotopes","@lighting","@microgrid","@expedition","@sortie","@ocean"));
        goals.add("@builder3");
        for(var host:com.nucleolab.engineering.Precision.kits().keySet())goals.add("@installed/"+host);
        Set<String> known = new TreeSet<>();
        // Explicit vanilla supply. Quartz blocks and brewing stands come from villages.
        for (String id : ("""
                amethyst_shard apple arrow black_dye black_wool blast_furnace blue_dye blue_ice bone bone_block bone_meal book
                brewing_stand brick bricks bucket cauldron charcoal clay_ball clock coal coal_block cobblestone compass copper_block copper_ingot
                cyan_dye deepslate deepslate_bricks diamond diamond_block dispenser emerald ender_pearl furnace glass glass_bottle
                glass_pane glow_ink_sac glowstone glowstone_dust gold_block gold_ingot gold_nugget golden_apple granite gravel gray_dye
                green_dye honeycomb hopper ice ink_sac iron_axe iron_bars iron_block iron_door iron_ingot iron_nugget iron_pickaxe
                iron_trapdoor kelp lantern lapis_lazuli leather lectern lever light_blue_dye light_gray_dye lightning_rod lime_dye magenta_dye
                oak_planks obsidian orange_dye packed_ice painting paper pink_dye piston potato prismarine_shard prismarine_crystals purple_dye quartz_block
                rail red_dye redstone redstone_block redstone_lamp redstone_torch repeater sand sandstone slime_ball snow_block snowball
                spyglass sticky_piston stonecutter string sugar tinted_glass tripwire_hook water_bucket wheat_seeds white_concrete
                white_dye white_wool yellow_dye bread carrot oak_sapling feather
                """).strip().split("\\s+")) known.add("minecraft:" + id);
        known.addAll(List.of(ORES.split(" ")));
        // DiscoveryFeature -> FieldSites.stock, including the underground cache.
        known.addAll(List.of("ancient_case","cracked_assembly","broken_meter","field_journal","muon_record","oklo_seam"));
        machines();
        commonTags(items);
        known.addAll(List.of("minecraft:wheat","minecraft:cooked_beef"));
        var optional = new TreeMap<String,Integer>();
        var shapeless = new HashMap<List<String>,Path>();
        Path root = DATA.resolve("recipe");
        for (var path : files(root)) {
            var json = read(path);
            var relative = root.relativize(path);
            boolean compat = relative.startsWith("compat");
            String mod = compat ? relative.getName(1).toString() : "";
            assertEquals(compat, json.has("neoforge:conditions"), path.toString());
            if (compat) {
                var conditions = json.getAsJsonArray("neoforge:conditions");
                assertEquals(1,conditions.size());
                var test = conditions.get(0).getAsJsonObject();
                assertEquals("neoforge:mod_loaded",test.get("type").getAsString());
                assertEquals(mod,test.get("modid").getAsString());
                optional.merge(mod,1,Integer::sum);
            }
            if(json.get("type").getAsString().equals("nucleolab:process")){
                assertFalse(compat);
                assertTrue(relative.startsWith("process"));
                addProcess(relative,json,items,goals);
                continue;
            }
            var parts = new ArrayList<JsonObject>();
            switch (json.get("type").getAsString()) {
                case "minecraft:crafting_shapeless" -> json.getAsJsonArray("ingredients").forEach(a -> parts.add(a.getAsJsonObject()));
                case "minecraft:crafting_shaped" -> {
                    var key = json.getAsJsonObject("key");
                    var rows = json.getAsJsonArray("pattern");
                    assertTrue(rows.size() <= 3);
                    for (var row : rows) {
                        assertEquals(rows.get(0).getAsString().length(),row.getAsString().length());
                        assertTrue(row.getAsString().length() <= 3);
                        for (char c : row.getAsString().toCharArray())
                            if (c != ' ') parts.add(key.getAsJsonObject(String.valueOf(c)));
                    }
                }
                default -> fail(path.toString());
            }
            assertTrue(!parts.isEmpty() && parts.size() <= 9, path.toString());
            var needs = new ArrayList<String>();
            for (var part : parts) {
                assertEquals(1,part.size());
                if (part.has("tag")) {
                    String tag = part.get("tag").getAsString();
                    if(compat)assertTrue(TAGS.get(mod).contains(tag),path+" "+tag);
                    else assertTrue(tag.startsWith("c:") && edges.stream().anyMatch(edge->edge.product.equals("#"+tag)),
                            "Missing compulsory local tag "+tag);
                    needs.add("#" + tag);
                } else {
                    String id = part.get("item").getAsString();
                    assertTrue(id.startsWith("minecraft:") || id.startsWith("nucleolab:") && items.contains(id.substring(10)), id);
                    needs.add(id.replace("nucleolab:",""));
                }
            }
            var result = json.getAsJsonObject("result");
            String product = result.get("id").getAsString().replace("nucleolab:","");
            assertTrue(items.contains(product) || product.startsWith("minecraft:"),path.toString());
            assertTrue(result.get("count").getAsInt() > 0 && result.get("count").getAsInt() <= 64);
            if (json.has("ingredients")) {
                Collections.sort(needs);
                assertNull(shapeless.put(needs,path),path.toString());
            }
            if (compat) {
                assertTrue(needs.stream().anyMatch(n -> n.startsWith("#")),path.toString());
                continue;
            }
            if(product.equals("sounder_kit")||product.equals("rover_kit")){
                assertTrue(result.getAsJsonObject("components").get("nucleolab:assembly_required").getAsBoolean());
                product="@packed/"+product;
            }
            edges.add(new Edge(product,needs,relative.toString()));
            if (product.equals("nuclide_sample")) {
                // NuclideSampleItem defaults to fresh U-238. Its codec omits the default patch.
                String id = "u238";
                if (result.has("components")) {
                    var sample = result.getAsJsonObject("components").getAsJsonObject("nucleolab:sample");
                    id = sample.get("primary").getAsString();
                    assertTrue(sample.getAsJsonObject("composition").get(id).getAsDouble() > 0);
                } else assertTrue(path.getFileName().toString().startsWith("sample_u238"));
                edges.add(new Edge("@" + id,needs,relative.toString()));
                goals.add("@" + id);
            }
        }
        assertEquals(TAGS.keySet(),optional.keySet());
        // Keep one constructive witness for each product. A witness can only
        // refer to earlier rows, even when several alternative recipes cycle.
        var trace = new ArrayList<String>();
        trace.add("Output\tSource\tPrerequisites");
        for (String seed : known) trace.add(seed + "\tworld\t");
        int before;
        do {
            before = known.size();
            for (var edge : edges) {
                if (known.containsAll(edge.needs) && known.add(edge.product)) {
                    trace.add(edge.product + "\t" + edge.source.replace((char) 92, '/') +
                            "\t" + String.join(" ",edge.needs));
                }
            }
        } while (known.size() != before);
        goals.removeAll(known);
        assertTrue(goals.isEmpty(), () -> goals + " blocked by " + edges.stream().filter(e -> goals.contains(e.product))
                .map(e -> e.product + " <- " + e.needs.stream().filter(n -> !known.contains(n)).toList()).toList());
        String report = System.getProperty("nucleolab.survivalRoutes");
        if (report != null) {
            Path file = Path.of(report);
            Files.createDirectories(file.getParent());
            Files.write(file, trace);
        }
        System.out.println("Overworld items=" + items.size() + " edges=" + edges.size() + " optional=" + optional);
    }

    @Test void dropsAndWorldgen() throws IOException {
        Path loot = DATA.resolve("loot_table/blocks");
        var blocks = ids(ASSETS.resolve("blockstates"));
        var items = ids(ASSETS.resolve("models/item"));
        // The optical riser returns its foot. A temporary searchlight leaves only the original water.
        var sections = Set.of("instrument_section", "station_top", "transmission_section", "abyss_riser", "dive_light");
        assertEquals(sections, blocks.stream().filter(b -> !items.contains(b))
                .collect(java.util.stream.Collectors.toSet()));
        assertEquals(blocks,ids(loot));
        for (String id : blocks) {
            var table = read(loot.resolve(id + ".json"));
            if (sections.contains(id)) {
                assertTrue(!table.has("pools") || table.getAsJsonArray("pools").isEmpty(), id);
                continue; // Only the controller may drop the item.
            }
            assertTrue(table.toString().contains("\"name\":\"nucleolab:" + id + "\""),id);
        }
        var pickaxe = read(GENERATED.resolve("data/minecraft/tags/block/mineable/pickaxe.json")).toString();
        for (String id : ORES.split(" ")) {
            assertTrue(pickaxe.contains("nucleolab:" + id));
            var drop = read(loot.resolve(id + ".json")).toString();
            for (var key : List.of("minecraft:fortune","minecraft:silk_touch","natural"))
                assertTrue(drop.contains(key),id + " " + key);
            String feature = id.equals("monazite_sand") || id.equals("brine_ore") ? "discovery" : id;
            var configured = read(DATA.resolve("worldgen/configured_feature/" + feature + ".json"));
            if (!feature.equals("discovery")) assertTrue(configured.toString().contains("\"natural\":\"true\""));
            assertTrue(Files.exists(DATA.resolve("worldgen/placed_feature/" + feature + ".json")));
            assertTrue(files(DATA.resolve("neoforge/biome_modifier")).stream().map(p -> {
                try { return read(p).toString(); } catch (IOException ex) { throw new java.io.UncheckedIOException(ex); }
            }).anyMatch(s -> s.contains("nucleolab:" + feature)));
        }
    }
}
