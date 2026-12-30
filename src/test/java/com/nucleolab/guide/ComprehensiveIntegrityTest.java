package com.nucleolab.guide;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 15.1.0 Comprehensive Generated-Resource & Data Integrity Suite:
 *  - Exact 100% en_us / zh_cn key-set parity with zero blank translations
 *  - Every core nuclide fits cleanly within NuclideChart's (N <= 160, Z <= 104) bounds (Cf-252 regression guard!)
 *  - Every Experiment & NuclearAchievement has a generated advancement JSON + localized en_us/zh_cn text
 *  - Zero recipe input signature collisions across ALL base recipes AND ALL per-modid soft-compat recipes!
 */
final class ComprehensiveIntegrityTest {
    private static final Path GEN = Path.of(System.getProperty("nucleolab.projectRoot", "."))
            .resolve("src/generated/resources");

    @Test
    void fieldTorchesFollowVanillaParentsAndWallRotations() throws IOException {
        var assets=GEN.resolve("assets/nucleolab");
        var states=JsonParser.parseString(Files.readString(assets.resolve("blockstates/field_torch.json")))
                .getAsJsonObject().getAsJsonObject("variants");
        var turns=Map.of("up",0,"east",0,"west",180,"north",270,"south",90);
        for(var entry:turns.entrySet())for(int fire=0;fire<=3;fire++){
            String mount=entry.getKey();
            var variant=states.getAsJsonObject("fire="+fire+",mount="+mount);
            assertEquals(entry.getValue().intValue(),variant.has("y")?variant.get("y").getAsInt():0);
            String id=variant.get("model").getAsString().substring("nucleolab:".length());
            var model=JsonParser.parseString(Files.readString(assets.resolve("models/"+id+".json"))).getAsJsonObject();
            boolean up=mount.equals("up");
            String parent=fire==0?(up?"template_torch":"template_torch_wall"):(up?"torch":"wall_torch");
            assertEquals("minecraft:block/"+parent,model.get("parent").getAsString());
            assertFalse(model.has("elements"),"Do not override the continuous vanilla shaft");
            assertEquals("minecraft:cutout",model.get("render_type").getAsString());
            if(fire==0)assertEquals("nucleolab:block/spent_wick",model.getAsJsonObject("textures").get("torch").getAsString());
        }
    }

    @Test
    void bilingualLangFilesHaveExactKeyParityAndZeroBlankValues() throws IOException {
        JsonObject en = JsonParser.parseString(Files.readString(GEN.resolve("assets/nucleolab/lang/en_us.json"), StandardCharsets.UTF_8)).getAsJsonObject();
        JsonObject zh = JsonParser.parseString(Files.readString(GEN.resolve("assets/nucleolab/lang/zh_cn.json"), StandardCharsets.UTF_8)).getAsJsonObject();

        assertEquals(en.keySet(), zh.keySet(), "en_us.json and zh_cn.json key sets must match 100%");
        assertTrue(en.size() >= 3800, "Expected >= 3800 bilingual keys, got " + en.size());

        for (String key : en.keySet()) {
            assertFalse(en.get(key).getAsString().isBlank(), "Blank en_us value for " + key);
            assertFalse(zh.get(key).getAsString().isBlank(), "Blank zh_cn value for " + key);
        }

        // Verify every Experiment, Achievement, and Quiz question is present in both locales
        for (Experiment exp : Experiment.values()) {
            String titleKey = "guide.nucleolab." + exp.id + ".title";
            assertTrue(en.has(titleKey) && zh.has(titleKey), "Missing lang key: " + titleKey);
            assertTrue(Files.exists(GEN.resolve("data/nucleolab/advancement/" + exp.advancement().getPath() + ".json")),
                    "Missing experiment advancement JSON: " + exp.id);
        }
        for (NuclearAchievement ach : NuclearAchievement.values()) {
            String titleKey = "ach.nucleolab." + ach.id + ".title";
            assertTrue(en.has(titleKey) && zh.has(titleKey), "Missing achievement lang key: " + titleKey);
            assertTrue(Files.exists(GEN.resolve("data/nucleolab/advancement/" + ach.advancementId().getPath() + ".json")),
                    "Missing achievement advancement JSON: " + ach.id);
        }
        for (var q : NuclearQuizBank.QUESTIONS) {
            assertTrue(en.has(q.promptKey()) && zh.has(q.promptKey()), "Missing quiz prompt for Q" + q.id());
            assertTrue(en.has(q.explainKey()) && zh.has(q.explainKey()), "Missing quiz explain for Q" + q.id());
            for (int i = 0; i < 4; i++) {
                assertTrue(en.has(q.choiceKey(i)) && zh.has(q.choiceKey(i)), "Missing quiz choice for Q" + q.id());
            }
            assertTrue(NuclearQuizBank.grade(q.id() - 1, q.correctIndex(), 0, 0).correct(),
                    "Quiz Q" + q.id() + " correct answer grading failed");
        }
        for (var mono : MonumentalKind.values()) {
            String k = "ui2.nucleolab.mono." + mono.id;
            assertTrue(en.has(k) && zh.has(k), "Missing Lab Notebook BlueprintView key: " + k);
        }
    }

    private static void ingredient(JsonElement value, Set<String> required) {
        var ingredient = value.getAsJsonObject();
        if (ingredient.has("item")) {
            String id = ingredient.get("item").getAsString();
            if (id.startsWith("nucleolab:")) required.add(id.substring("nucleolab:".length()));
            else assertTrue(id.startsWith("minecraft:"), "Unexpected required mod " + id);
        } else {
            String tag = ingredient.get("tag").getAsString();
            assertTrue(tag.startsWith("c:") || tag.startsWith("minecraft:"), "Check tag route " + tag);
        }
    }

    @Test
    void standaloneCraftingDependenciesResolveFromWorldAndMachineSources() throws IOException {
        Set<String> machineAndWorldgenItems = Set.of(
                // Survey finds, field stations and their process outputs in FieldGameTests.
                "sealed_nickel_source", "monazite_sand", "zircon_ore", "fluorite_cluster", "brine_ore",
                "oklo_seam", "hardy_wheat", "hardy_potato", "hardy_carrot",
                "hardy_oak", "rare_earth", "yb_target", "zircon_cladding",
                "hafnium_rod", "lithium6_blanket", "lithium7_salt", "haleu_pellet",
                "uranium_grain", "mineral_tailings", "ancient_case", "mapped_case",
                "relic_plan", "cracked_assembly", "mapped_fuel", "sterile_ration",
                "clean_hydrogen", "muon_record", "field_journal", "broken_meter",
                // Clinical outputs and villager gifts are exercised by OncologyGameTests.
                "iodine_capsule", "lutetium_rlt", "actinium_rlt", "boron_bpa",
                "diagnosis_report", "recovery_certificate", "healer_pennant",
                "borax_ore", "galena_ore", "uraninite_ore",
                "nuclear_graphite", "stored_carbonate", // Produced by the powered kiln and DAC in ClimateGameTests.
                "at211_tat_vial", "depleted_uranium_ingot", "detector_probe", "enriched_uranium_pellet",
                "fdg_f18_vial", "gas_detector_assembly", "hpge_12n_ingot", "hydrogen_cell", "lsc_vial",
                "lu177_psma_vial", "operator_license_badge", "poly_cvd_diamond_wafer", "sc_cvd_diamond_wafer",
                "scintillator_ingot", "selected_seeds", "semiconductor_detector_assembly", "spent_fuel_assembly",
                "tc99m_tracer", "vitrified_waste_block"
        );
        // Conditional integrations cannot be the sole route. Resolve dependencies to a fixed point
        // so two recipes that only produce one another do not count as a survival route.
        Map<String, List<Set<String>>> dependencies = new HashMap<>();
        Set<String> craftable = new HashSet<>();
        try (var walk = Files.walk(GEN.resolve("data/nucleolab/recipe"))) {
            for (Path p : walk.filter(f -> f.toString().endsWith(".json")).toList()) {
                JsonObject obj = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                if ("nucleolab:process".equals(obj.get("type").getAsString())) {
                    assertFalse(obj.has("neoforge:conditions"));
                    Set<String> inputs=new HashSet<>();
                    inputs.add(obj.get("machine").getAsString().replace("nucleolab:",""));
                    for(var in:obj.getAsJsonArray("inputs")){
                        ingredient(in,inputs);
                        var tag=in.getAsJsonObject().get("tag");
                        if(tag!=null && tag.getAsString().startsWith("c:")){
                            var file=GEN.resolve("data/c/tags/item/"+tag.getAsString().substring(2)+".json");
                            var members=JsonParser.parseString(Files.readString(file)).getAsJsonObject().getAsJsonArray("values");
                            assertFalse(members.isEmpty(),file.toString());
                            for(var member:members)inputs.add(member.getAsString().replace("nucleolab:",""));
                        }
                    }
                    for(var output:obj.getAsJsonArray("products")){
                        String id=output.getAsJsonObject().get("id").getAsString().replace("nucleolab:","");
                        dependencies.computeIfAbsent(id,k->new ArrayList<>()).add(inputs);
                    }
                    continue;
                }
                JsonElement res = obj.get("result");
                if (res != null && res.isJsonObject() && res.getAsJsonObject().has("id")) {
                    if (obj.has("neoforge:conditions")) continue;
                    String output = res.getAsJsonObject().get("id").getAsString().replace("nucleolab:", "");
                    Set<String> required = new HashSet<>();
                    if (obj.has("key")) obj.getAsJsonObject("key").entrySet().forEach(e -> ingredient(e.getValue(), required));
                    if (obj.has("ingredients")) obj.getAsJsonArray("ingredients").forEach(e -> ingredient(e, required));
                    dependencies.computeIfAbsent(output, k -> new ArrayList<>()).add(required);
                }
            }
        }
        // LightingGameTests covers placement of a vanilla torch in survival and
        // all five mounts. The recovered handle is a block drop, not a recipe.
        var handle = JsonParser.parseString(Files.readString(
                GEN.resolve("data/nucleolab/loot_table/blocks/field_torch.json"))).getAsJsonObject()
                .getAsJsonArray("pools").get(0).getAsJsonObject()
                .getAsJsonArray("entries").get(0).getAsJsonObject();
        assertEquals("minecraft:item", handle.get("type").getAsString());
        assertEquals("nucleolab:field_torch", handle.get("name").getAsString());
        dependencies.put("field_torch", List.of(Set.of("minecraft:torch")));
        dependencies.put("minecraft:torch", List.of(Set.of())); // Vanilla stick + coal or charcoal.
        // ExtremeOutpostGameTests follows collection through the lowered drill,
        // and checks both ways to feed the core to HEPS. Resolve all mod parts
        // of the bay, the empty chassis and the supply before admitting a core.
        dependencies.put("surface_core", List.of(Set.of("stirling_dock", "vacuum_wing", "radiator_truss",
                "polar_relay", "rover_drill", "rover_kit", "reserve_pack", "outpost_terminal",
                "light_feeder", "light_conduit", "work_strip", "high_bay", "carbide_ntr_fuel_rod")));
        // Follow the powered machines here as well as in the source-specific graph.
        dependencies.put("abyss_water",List.of(Set.of("sounder_kit","reserve_pack","fuel_column_naval_compact","echo_sounder")));
        dependencies.put("manganese_nodule",List.of(Set.of("sounder_kit","reserve_pack","fuel_column_naval_compact","echo_sounder")));
        dependencies.put("coincidence_film",List.of(Set.of("abyss_array","ni63_power_module","sounder_kit",
                "fuel_column_naval_compact","reserve_pack","echo_sounder")));
        dependencies.put("return_capsule", List.of(Set.of("isotope_rabbit", "nickel_target",
                "pool_reactor_controller", "heat_exchanger", "steam_turbine", "energy_buffer")));
        dependencies.put("assayed_source", List.of(Set.of("source_assay", "source_jacket",
                "return_capsule", "nuclide_analyzer", "nuclide_sample")));
        for (String source : List.of("ni63","c14","h3","pu238","sr90","am241")) {
            var converter = Set.of("ni63","c14","h3").contains(source) ? "diamond_junction" : "thermopile_stack";
            dependencies.put(source + "_power_module", List.of(Set.of("assayed_source", converter, "isotope_cell_press")));
        }
        dependencies.put("particle_core",List.of(Set.of("cloud_chamber","holographic_pedestal","archive_glass")));
        dependencies.put("track_portrait",List.of(Set.of("cloud_chamber","museum_exhibit_wall","archive_glass")));
        dependencies.put("museum_specimen",List.of(Set.of("coincidence_film","holographic_pedestal","archive_glass")));
        dependencies.put("defence_medal",List.of(Set.of("defence_journal","plant_reactor_controller","salt_accumulator",
                "work_order","blueprint_cannon","builders_chest","commissioning_certificate")));
        dependencies.put("commissioning_certificate",List.of(Set.of("engineering_table","builders_chest",
                "work_order","blueprint_cannon","pgna_sorter","energy_buffer","steam_turbine","heat_exchanger")));
        boolean changed;
        do {
            changed = false;
            for (var entry : dependencies.entrySet()) {
                if (entry.getValue().stream().anyMatch(route -> route.stream()
                        .allMatch(id -> machineAndWorldgenItems.contains(id) || craftable.contains(id)))) {
                    changed |= craftable.add(entry.getKey());
                }
            }
        } while (changed);
        int checked = 0;
        try (var items = Files.list(GEN.resolve("assets/nucleolab/models/item"))) {
            for (Path p : items.filter(f -> f.toString().endsWith(".json")).toList()) {
                String id = p.getFileName().toString().replace(".json", "");
                assertTrue(craftable.contains(id) || machineAndWorldgenItems.contains(id),
                        "UNOBTAINABLE ITEM IN SURVIVAL (no recipe / ore / machine output): " + id);
                checked++;
            }
        }
        assertTrue(checked >= 355, "Expected >= 355 registered items verified, got " + checked);
    }

    @Test
    void allCoreNuclidesFitInsideNuclideChartPlotBounds() {
        // Regression guard for 15.1.0 Cf-252 (N=154, Z=98) clipping fix!
        for (var spec : NuclideRegistry.core()) {
            assertTrue(spec.neutronNumber() <= 160,
                    spec.label() + " N=" + spec.neutronNumber() + " exceeds NuclideChart nRange=160!");
            assertTrue(spec.atomicNumberZ() <= 104,
                    spec.label() + " Z=" + spec.atomicNumberZ() + " exceeds NuclideChart zRange=104!");
        }
    }

    @Test
    void zeroRecipeInputCollisionsAcrossAllBaseAndCompatRecipes() throws IOException {
        Path recipeDir = GEN.resolve("data/nucleolab/recipe");
        Map<String, String> baseSignatures = new HashMap<>();
        Map<String, String> compatSignatures = new HashMap<>();
        int totalRecipes = 0;

        try (var walk = Files.walk(recipeDir)) {
            for (Path p : walk.filter(f -> f.toString().endsWith(".json")).toList()) {
                JsonObject obj = JsonParser.parseString(Files.readString(p, StandardCharsets.UTF_8)).getAsJsonObject();
                String type = obj.get("type").getAsString();
                String sig = recipeSignature(type, obj);
                if (sig == null) continue;
                totalRecipes++;
                String rel = recipeDir.relativize(p).toString();

                if (obj.has("neoforge:conditions")) {
                    String modid = obj.getAsJsonArray("neoforge:conditions").get(0).getAsJsonObject().get("modid").getAsString();
                    String key = modid + "|" + sig;
                    assertNull(compatSignatures.put(key, rel), "Compat recipe collision [" + modid + "]: " + rel + " vs " + compatSignatures.get(key));
                } else {
                    assertNull(baseSignatures.put(sig, rel), "Base recipe collision: " + rel + " vs " + baseSignatures.get(sig));
                }
            }
        }
        assertTrue(totalRecipes >= 450, "Expected >= 450 total recipes scanned, got " + totalRecipes);
    }

    private static String recipeSignature(String type, JsonObject obj) {
        if ("minecraft:crafting_shaped".equals(type)) {
            var keyObj = obj.getAsJsonObject("key");
            StringBuilder sb = new StringBuilder("shaped:");
            for (JsonElement row : obj.getAsJsonArray("pattern")) {
                for (char ch : row.getAsString().toCharArray()) {
                    if (ch == ' ') {
                        sb.append("_;");
                    } else {
                        sb.append(ingredientSpec(keyObj.get(String.valueOf(ch)))).append(';');
                    }
                }
                sb.append('/');
            }
            return sb.toString();
        }
        if ("minecraft:crafting_shapeless".equals(type)) {
            List<String> ings = new ArrayList<>();
            for (JsonElement el : obj.getAsJsonArray("ingredients")) {
                ings.add(ingredientSpec(el));
            }
            Collections.sort(ings);
            return "shapeless:" + String.join("+", ings);
        }
        return null;
    }

    private static String ingredientSpec(JsonElement el) {
        if (el == null) return "?";
        if (el.isJsonObject()) {
            JsonObject o = el.getAsJsonObject();
            if (o.has("item")) return "i:" + o.get("item").getAsString();
            if (o.has("tag")) return "t:" + o.get("tag").getAsString();
        }
        return el.toString();
    }
}
