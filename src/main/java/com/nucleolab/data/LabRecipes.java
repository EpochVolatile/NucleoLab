package com.nucleolab.data;

import com.nucleolab.NucleoLab;
import com.nucleolab.engineering.Engineering;
import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advancedeng.AdvancedEngContent;
import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.precision.PrecisionContent;
import com.nucleolab.cosmos.CosmosContent;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.grand20.Grand20Content;
import com.nucleolab.quantumbio.QuantumBioContent;
import com.nucleolab.civ22.Civ22Content;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.fuel.FuelContent;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.medicine.MedicineContent;
import com.nucleolab.megascience.MegascienceContent;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.quantum.QuantumContent;
import com.nucleolab.collider.ColliderContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.particle.ParticleContent;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.sample.SampleContent;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import com.nucleolab.isotope.Isotopes;
import com.nucleolab.light.Lighting;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.HighVoltage;
import com.nucleolab.expedition.Expedition;
import com.nucleolab.expedition.Polar;
import com.nucleolab.ocean.SeaLab;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import static com.nucleolab.radiation.RadiationContent.*;
import static com.nucleolab.reactor.ReactorContent.*;
import static com.nucleolab.power.PowerContent.*;
import static com.nucleolab.apps.AppsContent.*;

import static com.nucleolab.climate.ClimateContent.Kind.*;

final class LabRecipes extends RecipeProvider {
    LabRecipes(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput out) {
        var radiator=com.nucleolab.orbital.Orbit.PANEL;
        mix(out,radiator,16,FrontierContent.SPACE_RADIATOR_PANEL,Items.COPPER_INGOT,Items.IRON_NUGGET);
        mix(out,com.nucleolab.orbital.Orbit.SPAR,8,Items.IRON_BARS,Items.COPPER_INGOT,Items.IRON_INGOT,Items.GOLD_NUGGET);
        mix(out,com.nucleolab.orbital.Orbit.BEARING,4,Items.IRON_BLOCK,Items.IRON_NUGGET,Items.COMPARATOR,Items.COPPER_INGOT,Items.SEA_LANTERN);
        mix(out,com.nucleolab.orbital.Orbit.MANIFOLD,2,com.nucleolab.orbital.Orbit.SPAR,Items.COPPER_INGOT,
                Items.LIGHT_BLUE_STAINED_GLASS,Items.SEA_LANTERN);
        mix(out,com.nucleolab.orbital.Orbit.REACTOR,4,FrontierContent.SPACE_RADIATOR_PANEL,Items.GOLD_INGOT,
                Items.IRON_BLOCK,Items.COPPER_BLOCK);
        mix(out,com.nucleolab.orbital.Orbit.BRIDGE,1,com.nucleolab.orbital.Orbit.REACTOR,
                Items.SPYGLASS,Items.CLOCK,Items.COMPARATOR,Items.DIAMOND,DetectorContent.SIPM_SENSOR);
        mix(out,com.nucleolab.orbital.Orbit.SENSOR,2,DetectorContent.SIPM_SENSOR,Items.SPYGLASS,
                DetectorContent.HERMETIC_WINDOW_SEAL,DetectorContent.N_TYPE_SILICON_WAFER);
        mix(out,com.nucleolab.orbital.Orbit.HUB,1,com.nucleolab.orbital.Orbit.BEARING,Items.COMPARATOR,
                Items.AMETHYST_SHARD,Items.SEA_LANTERN);
        mix(out,com.nucleolab.orbital.Orbit.DRIVE,2,Grand20Content.XENON_HALL_THRUSTER_RING,Items.IRON_BARS,
                Items.GOLD_INGOT,Items.QUARTZ,Items.REDSTONE);
        mix(out,com.nucleolab.orbital.Orbit.DOCK,1,Items.GOLD_INGOT,Items.COMPARATOR,Items.COPPER_BLOCK,Items.IRON_BLOCK);
        mix(out,com.nucleolab.orbital.Orbit.GROWER,1,DetectorContent.INERT_GAS_CYLINDER,Items.QUARTZ_BLOCK,
                Items.GOLD_INGOT,Items.BLUE_ICE,Items.DIAMOND);
        mix(out,com.nucleolab.orbital.Orbit.HEAD,1,com.nucleolab.orbital.Orbit.GE,
                com.nucleolab.orbital.Orbit.DRAWING,DetectorContent.CERAMIC_FEEDTHROUGH,
                DetectorContent.CHARGE_SENSITIVE_PREAMP,DetectorContent.COAXIAL_SIGNAL_CABLE);
        var optics=com.nucleolab.megascience.MegascienceContent.UNDULATOR_MAGNET_ARRAY;
        var coil=com.nucleolab.fusionlab.FusionLabContent.HTS_COIL;
        mix(out,com.nucleolab.xfel.Xfel.CONSOLE,1,optics,coil,Items.COMPARATOR,Items.SPYGLASS,Items.DIAMOND_BLOCK);
        mix(out,com.nucleolab.xfel.Xfel.CAVITY,4,coil,Items.IRON_BLOCK,Items.BLUE_ICE,Items.COPPER_INGOT);
        mix(out,com.nucleolab.xfel.Xfel.POLES,8,optics,Items.IRON_BLOCK,Items.BLUE_ICE,Items.GOLD_INGOT);
        mix(out,com.nucleolab.xfel.Xfel.PIPE,12,Items.IRON_BARS,Items.COPPER_INGOT,Items.IRON_NUGGET);
        mix(out,com.nucleolab.xfel.Xfel.LENS,3,Items.SPYGLASS,Items.AMETHYST_SHARD,Items.IRON_INGOT);
        mix(out,com.nucleolab.xfel.Xfel.PIXEL,4,Items.DAYLIGHT_DETECTOR,Items.QUARTZ,Items.COPPER_INGOT);
        mix(out,com.nucleolab.xfel.Xfel.PUMP,2,Items.AMETHYST_SHARD,Items.REDSTONE_TORCH,Items.GOLD_INGOT);
        mix(out,com.nucleolab.xfel.Xfel.STAGE,1,com.nucleolab.xfel.Xfel.LENS,Items.CLOCK,Items.COMPARATOR,Items.DIAMOND);
        mix(out,com.nucleolab.xfel.Xfel.TAPE,2,coil,Items.PAPER,Items.COPPER_INGOT);
        new ProcessData(out).generate();
        mix(out,com.nucleolab.museum.Museum.JOURNAL,1,Items.BOOK,Items.COMPASS,Items.REDSTONE,Items.CYAN_DYE);
        mix(out,com.nucleolab.museum.Museum.BLANK,4,Items.GLASS_PANE,Items.AMETHYST_SHARD,Items.PAPER,Items.GOLD_NUGGET);
        mix(out,com.nucleolab.museum.Museum.PEDESTAL,1,Items.TINTED_GLASS,Items.GLASS_PANE,
                Items.COPPER_INGOT,Items.IRON_INGOT,Items.GOLD_NUGGET,Items.REDSTONE_TORCH);
        mix(out,com.nucleolab.museum.Museum.WALL,1,Items.PAINTING,Items.GLASS_PANE,
                Items.COPPER_INGOT,Items.GOLD_NUGGET,Items.REDSTONE_TORCH);
        // The drawing office bootstraps with vanilla materials, even without grid power.
        mix(out, Engineering.TABLE, 1, Items.CARTOGRAPHY_TABLE, Items.COPPER_INGOT, Items.PAPER, Items.YELLOW_DYE);
        mix(out, Engineering.STORES, 1, Items.BARREL, Items.IRON_INGOT, Items.COPPER_INGOT, Items.STRING);
        mix(out, Engineering.BOARD, 1, Items.PAPER, Items.FEATHER, Items.COPPER_INGOT, Items.OAK_SLAB);
        mix(out, Engineering.CANNON, 1, Items.DISPENSER, Items.PISTON, Items.REPEATER, Items.LAPIS_LAZULI,
                Items.IRON_INGOT, Items.IRON_INGOT, Items.COPPER_INGOT, Items.LIGHTNING_ROD);
        mix(out, Engineering.SLIP, 1, Items.PISTON, Items.PISTON, Items.IRON_BARS, Items.RAIL, Items.RAIL,
                Items.COPPER_INGOT, Items.REDSTONE, Items.IRON_BLOCK);
        commodities(out);
        overworld(out);
        field(out);
        isotopes(out);
        lighting(out);
        grid(out);
        expedition(out);
        climate(out);
        mix(out,com.nucleolab.oncology.Clinic.MONITOR,1,Items.COPPER_INGOT,Items.REDSTONE,Items.GLASS_PANE,Items.COMPASS);
        mix(out,com.nucleolab.oncology.Clinic.FAN,1,Items.IRON_INGOT,Items.IRON_INGOT,Items.COPPER_INGOT,Items.PISTON,Items.REDSTONE);
        mix(out,com.nucleolab.oncology.Clinic.DESK,1,Items.LECTERN,Items.PAPER,Items.RED_DYE,Items.QUARTZ);
        mix(out,com.nucleolab.oncology.Clinic.BENCH,1,Items.BREWING_STAND,Items.CAULDRON,Items.GLASS,Items.COMPARATOR,
            com.nucleolab.radiation.RadiationContent.LEAD);
        mix(out,com.nucleolab.oncology.Clinic.FLASH,1,com.nucleolab.accelerator.AcceleratorContent.RADIOTHERAPY_GANTRY,
            Items.NETHER_STAR,Items.BEACON,Items.DIAMOND_BLOCK,Items.REPEATER,Items.LIGHTNING_ROD,Items.QUARTZ_BLOCK);
        mix(out, NucleoLab.FIELD_ITEM, 8, Items.IRON_INGOT, Items.QUARTZ, Items.BLUE_DYE);
        mix(out, NucleoLab.ARC_ITEM, 8, Items.IRON_INGOT, Items.QUARTZ, Items.CYAN_DYE);
        mix(out, NucleoLab.LAB_BADGE, 1, Items.IRON_NUGGET, Items.LIGHT_BLUE_DYE);
        mix(out, GuideContent.NOTEBOOK, 1, Items.BOOK, Items.BLUE_DYE);
        mix(out, GuideContent.QUEST_BOOK, 1, Items.BOOK, Items.COPPER_INGOT);
        fieldworkRecipes(out);
        mix(out, LEAD, 2, GALENA, Items.COAL);
        mix(out, LEAD_GLASS, 4, LEAD, Items.GLASS, Items.GLASS, Items.GLASS, Items.GLASS);
        mix(out, CONCRETE, 4, Items.GRAVEL, Items.SAND, Items.IRON_INGOT, Items.CLAY_BALL);
        mix(out, PARAFFIN, 2, Items.HONEYCOMB, Items.WHITE_DYE);
        mix(out, ALPHA, 1, Items.COPPER_INGOT, Items.REDSTONE, Items.YELLOW_DYE);
        mix(out, BETA, 1, Items.COPPER_INGOT, Items.REDSTONE, Items.BLUE_DYE);
        mix(out, GAMMA, 1, Items.COPPER_INGOT, Items.REDSTONE, Items.PURPLE_DYE);
        mix(out, GEIGER, 1, Items.REDSTONE, Items.COPPER_INGOT, Items.GLASS, Items.IRON_INGOT);
        mix(out, DOSIMETER, 1, Items.REDSTONE, Items.PAPER, Items.IRON_NUGGET);
        tailor(out, HOOD, "WWW", "WGW");
        tailor(out, COAT, "W W", "WWW", "WWW");
        tailor(out, PANTS, "WWW", "W W", "W W");
        tailor(out, SHOES, "W W", "W W");
        mix(out, SampleContent.ANALYZER, 1, GEIGER, Items.IRON_INGOT, Items.AMETHYST_SHARD, Items.GLASS);
        sample(out, "u238", URANINITE, Items.PAPER);
        sample(out, "u235", URANINITE, Items.REDSTONE);
        sample(out, "th232", URANINITE, BORAX);
        sample(out, "k40", Items.POTATO, BORAX);
        mix(out, WALL, 8, CONCRETE, CONCRETE, Items.IRON_INGOT);
        mix(out, com.nucleolab.reactor.ReactorContent.GRID, 9, CONCRETE, Items.IRON_BARS, Items.IRON_BARS);
        mix(out, FUEL, 1, URANINITE, Items.IRON_BARS, Items.LIGHT_BLUE_DYE);
        mix(out, GRAPHITE, 3, Items.COAL_BLOCK, Items.CLAY_BALL);
        mix(out, CONTROL, 1, BORAX, Items.IRON_BARS, Items.REDSTONE);
        mix(out, CONTROLLER, 1, Items.COMPARATOR, GEIGER, Items.IRON_INGOT, Items.GLASS);
        mix(out, EXCHANGER, 1, Items.BUCKET, Items.COPPER_BLOCK, Items.IRON_INGOT);
        mix(out, TURBINE, 1, Items.IRON_BLOCK, Items.COPPER_INGOT, Items.REDSTONE, Items.IRON_TRAPDOOR);
        mix(out, BUFFER, 1, Items.REDSTONE_BLOCK, Items.COPPER_INGOT, Items.IRON_INGOT);
        mix(out, MEDICAL, 1, LEAD_GLASS, Items.GLASS_BOTTLE, Items.HOPPER, Items.IRON_INGOT);
        mix(out, IRRADIATOR, 1, LEAD, LEAD_GLASS, Items.IRON_DOOR, Items.COMPARATOR);
        mix(out, RTG, 1, LEAD, Items.COPPER_BLOCK, Items.REDSTONE, Items.IRON_BARS);
        mix(out, PU_CORE, 1, ALPHA, LEAD, Items.AMETHYST_SHARD);
        mix(out, SR_CORE, 1, BETA, LEAD, Items.QUARTZ);
        mix(out, ParticleContent.CHAMBER, 1, Items.TINTED_GLASS, Items.BLACK_WOOL, Items.IRON_INGOT, Items.LANTERN);
        mix(out, ParticleContent.COIL, 1, Items.COPPER_INGOT, Items.COPPER_INGOT, Items.IRON_BLOCK, Items.REDSTONE);
        mix(out, ParticleContent.CYCLOTRON, 1, ParticleContent.COIL, ParticleContent.COIL,
                BUFFER, Items.COMPARATOR, Items.COPPER_BLOCK);
        mix(out, ParticleContent.BENCH, 1, Items.SPYGLASS, Items.IRON_INGOT, Items.GLASS, Items.REDSTONE);
        mix(out, ParticleContent.O18, 1, Items.SNOWBALL, Items.IRON_NUGGET, Items.GLASS);
        mix(out, ParticleContent.NE22, 1, Items.GLOWSTONE_DUST, Items.IRON_NUGGET, Items.GLASS);
        mix(out, ParticleContent.MO98, 1, Items.AMETHYST_SHARD, Items.IRON_NUGGET, Items.GLASS);
        mix(out, ParticleContent.CO59, 1, Items.LAPIS_LAZULI, Items.IRON_NUGGET, Items.GLASS);
        mix(out, FuelContent.CENTRIFUGE, 1, TURBINE, Items.IRON_BLOCK, Items.COMPARATOR, Items.REDSTONE);
        mix(out, FuelContent.RACK, 1, LEAD, Items.IRON_BARS, Items.IRON_BARS, Items.BUCKET);
        mix(out, FuelContent.KILN, 1, Items.BLAST_FURNACE, LEAD_GLASS, Items.COPPER_INGOT, Items.COMPARATOR);
        mix(out, FuelContent.SHIELD, 1, FuelContent.DEPLETED, FuelContent.DEPLETED, Items.IRON_BARS);
        mix(out, FusionContent.CONTROLLER, 1, BUFFER, Items.AMETHYST_SHARD, Items.COMPARATOR, LEAD_GLASS);
        mix(out, FusionContent.COIL, 4, ParticleContent.COIL, Items.PACKED_ICE, Items.GOLD_INGOT);
        mix(out, FusionContent.BLANKET, 4, Items.COPPER_INGOT, Items.BRICK, BORAX, Items.IRON_BARS);
        mix(out, FusionContent.WINDOW, 4, LEAD_GLASS, Items.IRON_BARS, Items.QUARTZ);
        mix(out, FusionContent.DEUTERIUM, 4, Items.GLASS_BOTTLE, Items.SNOWBALL, Items.LIGHT_BLUE_DYE);
        mix(out, FusionContent.TRITIUM, 2, Items.GLASS_BOTTLE, Items.SLIME_BALL, Items.MAGENTA_DYE);
        mix(out, FusionContent.HELIUM3, 2, Items.GLASS_BOTTLE, Items.END_STONE, Items.CYAN_DYE);
        mix(out, ColliderContent.PIPE, 6, Items.COPPER_INGOT, Items.IRON_BARS, Items.TINTED_GLASS);
        mix(out, ColliderContent.DETECTOR, 1, Items.OBSERVER, Items.AMETHYST_SHARD, Items.GOLD_INGOT, LEAD_GLASS);
        mix(out, ColliderContent.CONTROLLER, 1, BUFFER, ParticleContent.COIL, Items.COMPARATOR, Items.QUARTZ);
        mix(out, ColliderContent.DISPLAY, 1, Items.PAINTING, Items.GLOW_INK_SAC, Items.BOOK, Items.COPPER_INGOT);
        mix(out, PlantContent.VESSEL_HULL, 8, WALL, Items.IRON_BLOCK, CONCRETE);
        mix(out, PlantContent.VESSEL_WINDOW, 4, LEAD_GLASS, PlantContent.VESSEL_HULL);
        mix(out, PlantContent.COOLANT_PORT, 4, PlantContent.VESSEL_HULL, Items.COPPER_BLOCK);
        mix(out, PlantContent.REACTOR_CONTROLLER, 1, CONTROLLER, PlantContent.VESSEL_HULL, Items.COMPARATOR);
        mix(out, PlantContent.FUEL_LEU, 4, FUEL, Items.IRON_BARS);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PlantContent.FUEL_MOX, 2)
                .requires(AdvancedEngContent.RECYCLED_MOX_PELLET).requires(Items.IRON_BARS)
                .unlockedBy("recycled", has(AdvancedEngContent.RECYCLED_MOX_PELLET))
                .save(out, NucleoLab.id("mox_from_recovered_pellet"));
        mix(out, PlantContent.FUEL_MOX, 4, FuelContent.PELLET, FuelContent.DEPLETED, Items.REDSTONE);
        mix(out, PlantContent.FUEL_THORIUM_SALT, 4, URANINITE, BORAX, Items.MAGMA_CREAM);
        mix(out, PlantContent.FUEL_NATURAL_U, 4, URANINITE, Items.IRON_BARS);
        mix(out, PlantContent.FUEL_TRISO, 4, FuelContent.PELLET, GRAPHITE, Items.CLAY_BALL);
        mix(out, PlantContent.FUEL_NAVAL_COMPACT, 4, FuelContent.PELLET, Items.GOLD_INGOT, Items.IRON_BLOCK);
        mix(out, PlantContent.FERTILE_BLANKET, 4, FuelContent.DEPLETED, BORAX, Items.IRON_BARS);
        mix(out, PlantContent.MOD_WATER, 4, Items.WATER_BUCKET, Items.GLASS, Items.IRON_BARS);
        mix(out, PlantContent.MOD_HEAVY_WATER, 4, Items.WATER_BUCKET, FusionContent.DEUTERIUM, Items.GLASS);
        mix(out, PlantContent.MOD_GRAPHITE, 4, GRAPHITE, Items.COAL_BLOCK);
        mix(out, PlantContent.PROCESS_HEAT_REFORMER, 1, EXCHANGER, Items.BLAST_FURNACE, Items.COPPER_BLOCK);
        mix(out, PlantContent.ONLINE_REFUEL_MACHINE, 1, PlantContent.VESSEL_HULL, Items.PISTON, Items.HOPPER);
        mix(out, PlantContent.COOLANT_HEATER, 1, LEAD, Items.BLAZE_POWDER, Items.COPPER_BLOCK);
        mix(out, PlantContent.CRDM_DRIVE, 2, CONTROL, Items.PISTON, Items.IRON_BLOCK);
        mix(out, PlantContent.COOLANT_PIPE, 8, Items.GLASS, Items.COPPER_INGOT, Items.IRON_INGOT);
        mix(out, PlantContent.COOLANT_PUMP, 1, TURBINE, Items.COPPER_BLOCK, Items.REDSTONE_BLOCK);
        mix(out, PlantContent.PRESSURIZER, 1, PlantContent.VESSEL_HULL, Items.BLAZE_POWDER, Items.GLASS);
        mix(out, PlantContent.STEAM_GENERATOR, 1, EXCHANGER, Items.COPPER_BLOCK, PlantContent.VESSEL_HULL);
        mix(out, PlantContent.INTERMEDIATE_HX, 1, EXCHANGER, Items.IRON_BLOCK, PlantContent.VESSEL_HULL);
        mix(out, PlantContent.FREEZE_PLUG, 2, Items.BLUE_ICE, Items.COPPER_INGOT, PlantContent.VESSEL_HULL);
        mix(out, PlantContent.SALT_DRAIN_TANK, 8, CONCRETE, Items.COPPER_INGOT, LEAD);
        mix(out, PlantContent.TURBINE_CASING, 8, PlantContent.VESSEL_HULL, Items.COPPER_INGOT);
        mix(out, PlantContent.TURBINE_WINDOW, 4, PlantContent.VESSEL_WINDOW, Items.GLASS);
        mix(out, PlantContent.TURBINE_CONTROLLER, 1, TURBINE, PlantContent.TURBINE_CASING, Items.COMPARATOR);
        mix(out, PlantContent.TURBINE_SHAFT, 4, Items.IRON_BLOCK, Items.IRON_INGOT);
        mix(out, PlantContent.TURBINE_BLADE, 4, Items.IRON_INGOT, Items.GOLD_INGOT, PlantContent.TURBINE_SHAFT);
        mix(out, PlantContent.GENERATOR_COIL, 4, Items.COPPER_BLOCK, Items.REDSTONE_BLOCK, Items.IRON_INGOT);
        mix(out, PlantContent.COOLING_TOWER_SHELL, 16, CONCRETE, Items.WHITE_CONCRETE, Items.IRON_BARS);
        mix(out, PlantContent.CONDENSER_BASIN, 1, EXCHANGER, Items.WATER_BUCKET, PlantContent.COOLING_TOWER_SHELL);
        mix(out, FusionLabContent.CRYOSTAT_WALL, 8, PlantContent.VESSEL_HULL, Items.IRON_BLOCK, Items.BLUE_ICE);
        mix(out, FusionLabContent.CONTROLLER, 1, FusionContent.CONTROLLER, FusionLabContent.CRYOSTAT_WALL, Items.COMPARATOR);
        for (var aux : com.nucleolab.fusionlab.FusionAuxiliary.Port.values())
            mix(out, aux.block, 1, Items.COPPER_BLOCK, Items.REPEATER, Items.IRON_INGOT, aux.component);
        mix(out, FusionLabContent.TOROIDAL_COIL, 4, FusionContent.COIL, Items.IRON_BLOCK, Items.BLUE_ICE);
        mix(out, FusionLabContent.HTS_COIL, 4, FusionLabContent.TOROIDAL_COIL, Items.GOLD_BLOCK, Items.DIAMOND);
        mix(out, FusionLabContent.COPPER_COIL, 4, ParticleContent.COIL, Items.COPPER_BLOCK, Items.WATER_BUCKET);
        mix(out, FusionLabContent.STELLARATOR_COIL, 4, FusionLabContent.TOROIDAL_COIL, Items.EMERALD, Items.QUARTZ);
        mix(out, FusionLabContent.CENTRAL_SOLENOID, 4, FusionLabContent.TOROIDAL_COIL, Items.COPPER_BLOCK, Items.IRON_BARS);
        mix(out, FusionLabContent.TUNGSTEN_DIVERTOR, 4, Items.NETHERITE_SCRAP, Items.IRON_BLOCK, Items.BASALT);
        mix(out, FusionLabContent.NBI_INJECTOR, 2, ParticleContent.CYCLOTRON, FusionLabContent.CRYOSTAT_WALL, Items.AMETHYST_SHARD);
        mix(out, FusionLabContent.CRYO_PLANT, 2, Items.BLUE_ICE, Items.PACKED_ICE, Items.IRON_BLOCK, Items.REDSTONE_BLOCK);
        mix(out, FusionLabContent.TARGET_CHAMBER_HULL, 8, CONCRETE, Items.IRON_BLOCK, Items.QUARTZ_BLOCK);
        mix(out, FusionLabContent.LASER_ICF_CONTROLLER, 1, FusionLabContent.CONTROLLER, FusionLabContent.TARGET_CHAMBER_HULL, Items.AMETHYST_SHARD);
        mix(out, FusionLabContent.LASER_BEAMLINE_PORT, 4, Items.AMETHYST_SHARD, Items.GLASS, Items.COPPER_INGOT, Items.REDSTONE);
        mix(out, FusionLabContent.HOHLRAUM_PEDESTAL, 1, Items.GOLD_BLOCK, Items.IRON_BARS, Items.END_ROD);
        mix(out, FusionLabContent.CAPACITOR_BANK, 4, BUFFER, Items.COPPER_BLOCK, Items.REDSTONE_BLOCK);
        mix(out, FusionLabContent.Z_PINCH_CONTROLLER, 1, FusionLabContent.CONTROLLER, FusionLabContent.CAPACITOR_BANK, Items.LIGHTNING_ROD);
        mix(out, FusionLabContent.MARX_TRANSMISSION_LINE, 8, Items.COPPER_BLOCK, Items.WATER_BUCKET, Items.IRON_INGOT);
        mix(out, FusionLabContent.Z_PINCH_WIRE_ARRAY, 2, FusionLabContent.TUNGSTEN_DIVERTOR, Items.IRON_BARS, Items.COPPER_INGOT);
        mix(out, FusionLabContent.CRAFT_CONTROLLER, 1, FusionLabContent.CONTROLLER, FusionLabContent.CRYO_PLANT, Items.EMERALD);
        mix(out, FusionLabContent.MAGNET_QUENCH_BAY, 1, FusionLabContent.TOROIDAL_COIL, FusionLabContent.CRYO_PLANT, Items.COMPARATOR);
        mix(out, FusionLabContent.DIVERTOR_HEAT_TESTBED, 1, FusionLabContent.TUNGSTEN_DIVERTOR, FusionLabContent.NBI_INJECTOR, Items.IRON_BLOCK);
        mix(out, FusionLabContent.BLANKET_BREEDING_RIG, 1, FusionContent.BLANKET, Items.COPPER_BLOCK, Items.COMPARATOR);
        // WP-32 Scintillation Detector Fabrication Recipes (100% standalone playable)
        mix(out, DetectorContent.PURIFIED_STYRENE, 4, Items.COAL, Items.SUGAR, Items.GLASS_BOTTLE);
        mix(out, DetectorContent.ORGANIC_FLUOR_POWDER, 4, Items.GLOWSTONE_DUST, Items.SUGAR, BORAX);
        mix(out, DetectorContent.PURIFIED_HALIDE_SALT, 4, Items.QUARTZ, Items.GLOWSTONE_DUST, Items.CLAY_BALL);
        mix(out, DetectorContent.RARE_EARTH_OXIDE, 2, Items.AMETHYST_SHARD, Items.END_STONE, Items.QUARTZ);
        mix(out, DetectorContent.THALLIUM_DOPANT, 4, GALENA, Items.GOLD_NUGGET, Items.REDSTONE);
        mix(out, DetectorContent.CERIUM_DOPANT, 4, Items.AMETHYST_SHARD, Items.BLAZE_POWDER, Items.QUARTZ);
        mix(out, DetectorContent.INERT_GAS_CYLINDER, 4, Items.IRON_INGOT, Items.GLASS_BOTTLE, Items.BLUE_ICE);
        mix(out, DetectorContent.BARIUM_SULFATE_COATING, 4, Items.WHITE_DYE, Items.QUARTZ, Items.CLAY_BALL);
        mix(out, DetectorContent.OPTICAL_SILICONE_GREASE, 4, Items.SLIME_BALL, Items.QUARTZ, Items.GLASS_BOTTLE);
        mix(out, DetectorContent.HERMETIC_WINDOW_SEAL, 2, Items.IRON_INGOT, Items.GLASS_PANE, Items.COPPER_INGOT);
        mix(out, DetectorContent.PMT_TUBE, 1, Items.GLASS_BOTTLE, Items.COPPER_INGOT, Items.GOLD_INGOT, Items.REDSTONE);
        mix(out, DetectorContent.SIPM_SENSOR, 1, Items.QUARTZ, Items.AMETHYST_SHARD, Items.REDSTONE, Items.COPPER_INGOT);
        mix(out, DetectorContent.LIGHT_TIGHT_HOUSING, 2, LEAD, Items.BLACK_WOOL, Items.IRON_INGOT);
        mix(out, DetectorContent.SPECTRUM_DATA_CARD, 1, Items.PAPER, Items.REDSTONE, Items.QUARTZ);
        mix(out, DetectorContent.CRYSTAL_FURNACE_CASING, 8, Items.BRICKS, Items.IRON_BLOCK, Items.COPPER_INGOT);
        mix(out, DetectorContent.CRYSTAL_FURNACE_CONTROLLER, 1, DetectorContent.CRYSTAL_FURNACE_CASING, Items.BLAST_FURNACE, Items.COMPARATOR);
        mix(out, DetectorContent.CRYSTAL_PULLER_HEAD, 1, DetectorContent.CRYSTAL_FURNACE_CASING, Items.PISTON, Items.GOLD_BLOCK, Items.AMETHYST_SHARD);
        mix(out, DetectorContent.POLYMERIZATION_BENCH, 1, Items.BREWING_STAND, Items.IRON_INGOT, Items.GLASS, Items.COMPARATOR);
        mix(out, DetectorContent.OPTICAL_POLISHING_BENCH, 1, Items.STONECUTTER, Items.QUARTZ_BLOCK, Items.IRON_INGOT);
        mix(out, DetectorContent.GLOVEBOX_ASSEMBLY_BENCH, 1, LEAD_GLASS, Items.IRON_BLOCK, Items.COMPARATOR, Items.GLASS);
        mix(out, DetectorContent.MCA_LEAD_CASTLE, 6, LEAD, LEAD, Items.COPPER_INGOT);
        mix(out, DetectorContent.MCA_SPECTROMETER, 1, SampleContent.ANALYZER, DetectorContent.MCA_LEAD_CASTLE, Items.COMPARATOR, Items.AMETHYST_SHARD);
        mix(out, DetectorContent.HANDHELD_SPECTROMETER, 1, GEIGER, Items.COMPARATOR, Items.COPPER_INGOT, Items.GLASS_PANE);
        // WP-35 Gas-Filled Detector Materials & Benches (100% standalone playable)
        mix(out, DetectorContent.GRAPHITE_CATHODE_SHELL, 2, GRAPHITE, Items.IRON_INGOT);
        mix(out, DetectorContent.POLISHED_METAL_CYLINDER, 2, Items.IRON_INGOT, Items.COPPER_INGOT, Items.SAND);
        mix(out, DetectorContent.TUNGSTEN_ANODE_WIRE, 4, Items.IRON_NUGGET, Items.COPPER_INGOT, Items.STRING);
        mix(out, DetectorContent.CERAMIC_FEEDTHROUGH, 4, Items.CLAY_BALL, Items.QUARTZ, Items.COPPER_INGOT);
        mix(out, DetectorContent.GUARD_RING_ASSEMBLY, 2, DetectorContent.CERAMIC_FEEDTHROUGH, Items.GOLD_NUGGET, Items.COPPER_INGOT);
        mix(out, DetectorContent.MICA_ENTRANCE_WINDOW, 4, Items.GLASS_PANE, Items.QUARTZ);
        mix(out, DetectorContent.P10_GAS_CYLINDER, 4, DetectorContent.INERT_GAS_CYLINDER, Items.COAL, Items.SUGAR);
        mix(out, DetectorContent.HALOGEN_QUENCH_GAS, 4, DetectorContent.INERT_GAS_CYLINDER, Items.GLOWSTONE_DUST, BORAX);
        mix(out, DetectorContent.ORGANIC_QUENCH_GAS, 4, DetectorContent.INERT_GAS_CYLINDER, Items.SUGAR, Items.APPLE);
        mix(out, DetectorContent.COAXIAL_SIGNAL_CABLE, 4, Items.COPPER_INGOT, Items.REDSTONE, Items.BLACK_WOOL);
        mix(out, DetectorContent.GAS_TUBE_FABRICATOR, 1, Items.BLAST_FURNACE, DetectorContent.CERAMIC_FEEDTHROUGH, Items.IRON_BLOCK, Items.PISTON);
        mix(out, DetectorContent.GAS_DETECTOR_TEST_BENCH, 1, GEIGER, DetectorContent.COAXIAL_SIGNAL_CABLE, Items.COMPARATOR, Items.IRON_BLOCK);
        // WP-36 77 K LN2 HPGe Semiconductor Detector
        mix(out, DetectorContent.LIQUID_NITROGEN_CANISTER, 4, DetectorContent.INERT_GAS_CYLINDER, Items.BLUE_ICE, Items.PACKED_ICE);
        mix(out, DetectorContent.HPGE_CRYSTAL_CORE, 1, Items.DIAMOND, Items.AMETHYST_SHARD, Items.QUARTZ_BLOCK, DetectorContent.RARE_EARTH_OXIDE);
        mix(out, DetectorContent.LN2_DEWAR_TANK, 1, Items.IRON_BLOCK, Items.BLUE_ICE, DetectorContent.LIQUID_NITROGEN_CANISTER, Items.COPPER_BLOCK);
        mix(out, DetectorContent.HPGE_DETECTOR_HEAD, 1, DetectorContent.HPGE_CRYSTAL_CORE, Items.COPPER_BLOCK, DetectorContent.CERAMIC_FEEDTHROUGH, DetectorContent.COAXIAL_SIGNAL_CABLE);
        mix(out, DetectorContent.HPGE_CRYOSTAT, 1, DetectorContent.MCA_SPECTROMETER, DetectorContent.HPGE_DETECTOR_HEAD, DetectorContent.LN2_DEWAR_TANK);
        // WP-39 Semiconductor Detector Tech Branch (100% standalone playable)
        mix(out, DetectorContent.N_TYPE_SILICON_WAFER, 4, Items.QUARTZ, Items.SAND, Items.IRON_NUGGET);
        mix(out, DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER, 2, DetectorContent.N_TYPE_SILICON_WAFER, Items.AMETHYST_SHARD, Items.QUARTZ_BLOCK);
        mix(out, DetectorContent.GOLD_EVAPORATION_TARGET, 4, Items.GOLD_INGOT, Items.GOLD_NUGGET, Items.IRON_INGOT);
        mix(out, DetectorContent.SIO2_PASSIVATION_FILM, 4, Items.GLASS_PANE, Items.QUARTZ, Items.SAND);
        mix(out, DetectorContent.DOPANT_IMPLANT_KIT, 4, BORAX, Items.REDSTONE, Items.GLOWSTONE_DUST);
        mix(out, DetectorContent.METHANE_HYDROGEN_GAS, 4, DetectorContent.INERT_GAS_CYLINDER, Items.COAL, Items.WATER_BUCKET);
        mix(out, DetectorContent.DIAMOND_SEED_SUBSTRATE, 2, Items.DIAMOND, Items.QUARTZ);
        mix(out, DetectorContent.CHARGE_SENSITIVE_PREAMP, 2, DetectorContent.COAXIAL_SIGNAL_CABLE, Items.COMPARATOR, Items.GOLD_NUGGET, Items.QUARTZ);
        mix(out, DetectorContent.CVD_CHAMBER_CASING, 8, Items.IRON_BLOCK, Items.QUARTZ_BLOCK, Items.COPPER_INGOT);
        mix(out, DetectorContent.CVD_REACTOR_CONTROLLER, 1, DetectorContent.CVD_CHAMBER_CASING, Items.AMETHYST_SHARD, Items.COMPARATOR, Items.REDSTONE_BLOCK);
        mix(out, DetectorContent.SEMICONDUCTOR_FAB_BENCH, 1, DetectorContent.GLOVEBOX_ASSEMBLY_BENCH, DetectorContent.CERAMIC_FEEDTHROUGH, Items.PISTON);
        mix(out, DetectorContent.SEMICONDUCTOR_TEST_BENCH, 1, DetectorContent.CHARGE_SENSITIVE_PREAMP, DetectorContent.COAXIAL_SIGNAL_CABLE, Items.COMPARATOR, Items.IRON_BLOCK);
        // WP-42 Neutron Detectors & Modular NIM Electronics (100% standalone playable)
        mix(out, IcContent.HE3_NEUTRON_TUBE, 1, DetectorContent.POLISHED_METAL_CYLINDER, DetectorContent.TUNGSTEN_ANODE_WIRE, FusionContent.HELIUM3, DetectorContent.CERAMIC_FEEDTHROUGH);
        mix(out, IcContent.BF3_NEUTRON_TUBE, 1, DetectorContent.POLISHED_METAL_CYLINDER, DetectorContent.TUNGSTEN_ANODE_WIRE, BORAX, DetectorContent.CERAMIC_FEEDTHROUGH);
        mix(out, IcContent.FISSION_CHAMBER_PROBE, 1, DetectorContent.POLISHED_METAL_CYLINDER, URANINITE, DetectorContent.GUARD_RING_ASSEMBLY, DetectorContent.CERAMIC_FEEDTHROUGH);
        mix(out, IcContent.CLYC_PSD_PROBE, 1, DetectorContent.PURIFIED_HALIDE_SALT, DetectorContent.CERIUM_DOPANT, DetectorContent.SIPM_SENSOR, DetectorContent.HERMETIC_WINDOW_SEAL);
        mix(out, IcContent.GOLD_ACTIVATION_FOIL, 4, Items.GOLD_NUGGET, Items.GOLD_NUGGET, Items.PAPER);
        mix(out, IcContent.BONNER_SPHERE_PE, 1, PARAFFIN, PARAFFIN, Items.WHITE_WOOL);
        mix(out, IcContent.NIM_HV_MODULE, 1, BUFFER, DetectorContent.CERAMIC_FEEDTHROUGH, Items.COMPARATOR, Items.COPPER_INGOT);
        mix(out, IcContent.NIM_SHAPING_AMP_MODULE, 1, DetectorContent.CHARGE_SENSITIVE_PREAMP, Items.COMPARATOR, Items.REDSTONE, Items.IRON_INGOT);
        mix(out, IcContent.NIM_COINCIDENCE_MODULE, 1, Items.COMPARATOR, Items.COMPARATOR, Items.QUARTZ, DetectorContent.COAXIAL_SIGNAL_CABLE);
        mix(out, IcContent.IC_SIGNAL_CABLE, 1, DetectorContent.COAXIAL_SIGNAL_CABLE, Items.REDSTONE, Items.GOLD_NUGGET);
        mix(out, IcContent.NEUTRON_DETECTOR_BENCH, 1, DetectorContent.GAS_DETECTOR_TEST_BENCH, PARAFFIN, Items.COMPARATOR);
        mix(out, IcContent.NIM_ELECTRONICS_CRATE, 1, Items.IRON_BLOCK, DetectorContent.COAXIAL_SIGNAL_CABLE, Items.COMPARATOR, Items.REDSTONE_BLOCK);
        // WP-43 Safety-Grade Nuclear I&C Modules & Main Control Room SCADA
        mix(out, IcContent.RPS_VOTING_CABINET, 1, IcContent.NIM_COINCIDENCE_MODULE, IcContent.IC_SIGNAL_CABLE, Items.REDSTONE_BLOCK, Items.IRON_BLOCK);
        mix(out, IcContent.AUTO_CRDM_CONTROLLER, 1, IcContent.NIM_SHAPING_AMP_MODULE, IcContent.IC_SIGNAL_CABLE, Items.COMPARATOR, Items.PISTON);
        mix(out, IcContent.AREA_RADIATION_MONITOR, 1, GEIGER, IcContent.IC_SIGNAL_CABLE, Items.REDSTONE_LAMP, Items.COMPARATOR);
        mix(out, IcContent.CONTROL_ROOM_CONSOLE, 1, IcContent.RPS_VOTING_CABINET, IcContent.AUTO_CRDM_CONTROLLER, IcContent.AREA_RADIATION_MONITOR, Items.GLASS_PANE);
        // WP-47 Upstream Semiconductor Purification, Optoelectronics & Precision Metrology
        mix(out, AdvancedContent.RAW_GE_6N_INGOT, 2, DetectorContent.RARE_EARTH_OXIDE, Items.IRON_INGOT, Items.COAL);
        mix(out, AdvancedContent.POLYSILICON_ROD, 4, Items.QUARTZ, Items.SAND, Items.CHARCOAL);
        mix(out, AdvancedContent.DYNODE_CHAIN_ASSEMBLY, 2, Items.COPPER_INGOT, Items.GOLD_NUGGET, Items.IRON_NUGGET);
        mix(out, AdvancedContent.SPAD_MICROCELL_WAFER, 2, DetectorContent.N_TYPE_SILICON_WAFER, Items.REDSTONE, Items.AMETHYST_SHARD);
        mix(out, AdvancedContent.ZONE_REFINING_FURNACE, 1, Items.BLAST_FURNACE, Items.COPPER_BLOCK, Items.GLASS, Items.COMPARATOR);
        mix(out, AdvancedContent.OPTOELECTRONICS_FAB_BENCH, 1, DetectorContent.GLOVEBOX_ASSEMBLY_BENCH, Items.GLASS_BOTTLE, Items.REDSTONE_BLOCK);
        mix(out, AdvancedContent.METROLOGY_BENCH, 1, DetectorContent.SEMICONDUCTOR_TEST_BENCH, Items.COMPARATOR, Items.COPPER_INGOT);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.HPGE_CRYSTAL_CORE, 2)
                .requires(AdvancedContent.HPGE_12N_INGOT)
                .requires(Items.DIAMOND)
                .unlockedBy("hpge12n", has(AdvancedContent.HPGE_12N_INGOT))
                .save(out, NucleoLab.id("hpge_crystal_core_from_12n_zone_refined"));
        // WP-48 Modern Spectrometers, Wearable TLD/OSL Dosimeters & 2D MWPC/Triple-GEM
        mix(out, AdvancedContent.CZT_DETECTOR_PROBE, 1, DetectorContent.RARE_EARTH_OXIDE, DetectorContent.CHARGE_SENSITIVE_PREAMP, DetectorContent.GOLD_EVAPORATION_TARGET, DetectorContent.CERAMIC_FEEDTHROUGH);
        mix(out, AdvancedContent.LABR3_DETECTOR_PROBE, 1, DetectorContent.RARE_EARTH_OXIDE, DetectorContent.CERIUM_DOPANT, DetectorContent.HERMETIC_WINDOW_SEAL, DetectorContent.PMT_TUBE);
        mix(out, AdvancedContent.SDD_XRF_PROBE, 1, DetectorContent.HIGH_RESISTIVITY_SILICON_WAFER, DetectorContent.SIO2_PASSIVATION_FILM, DetectorContent.CHARGE_SENSITIVE_PREAMP, Items.BLUE_ICE);
        mix(out, AdvancedContent.TLD_BADGE, 1, Items.QUARTZ, BORAX, Items.PAPER, Items.IRON_NUGGET);
        mix(out, AdvancedContent.OSL_BADGE, 1, Items.AMETHYST_SHARD, Items.COAL, Items.PAPER, Items.IRON_NUGGET);
        mix(out, AdvancedContent.MWPC_WIRE_PLANE, 1, DetectorContent.TUNGSTEN_ANODE_WIRE, DetectorContent.TUNGSTEN_ANODE_WIRE, DetectorContent.CERAMIC_FEEDTHROUGH, DetectorContent.P10_GAS_CYLINDER);
        mix(out, AdvancedContent.GEM_TRIPLE_FOIL, 1, Items.COPPER_INGOT, Items.GOLD_NUGGET, DetectorContent.MICA_ENTRANCE_WINDOW, DetectorContent.P10_GAS_CYLINDER);
        mix(out, AdvancedContent.MODERN_SPECTROMETER_BENCH, 1, DetectorContent.MCA_SPECTROMETER, DetectorContent.CHARGE_SENSITIVE_PREAMP, Items.COMPARATOR);
        mix(out, AdvancedContent.DOSIMETRY_READER_OVEN, 1, Items.FURNACE, Items.AMETHYST_SHARD, Items.COMPARATOR, Items.IRON_BLOCK);
        mix(out, AdvancedContent.BEAM_PROFILER_2D, 1, DetectorContent.GAS_DETECTOR_TEST_BENCH, IcContent.IC_SIGNAL_CABLE, Items.GLASS_PANE);
        sample(out, "h3", FusionContent.TRITIUM, Items.WATER_BUCKET);
        sample(out, "ra226", URANINITE, Items.GLOWSTONE_DUST);
        sample(out, "cs137", URANINITE, Items.LAPIS_LAZULI);
        sample(out, "co60", ParticleContent.CO59, Items.BLAZE_POWDER);
        sample(out, "am241", URANINITE, Items.GOLD_NUGGET);
        sample(out, "fe55", Items.IRON_INGOT, Items.REDSTONE);
        sample(out, "au198", Items.GOLD_INGOT, URANINITE);
        sample(out, "la138", DetectorContent.RARE_EARTH_OXIDE, Items.AMETHYST_SHARD);
        sample(out, "mn56", Items.IRON_NUGGET, Items.REDSTONE);
        sample(out, "cf252", URANINITE, Items.DIAMOND);
        sample(out, "eu152", DetectorContent.RARE_EARTH_OXIDE, Items.EMERALD);
        sample(out, "lu177", DetectorContent.RARE_EARTH_OXIDE, Items.LAPIS_LAZULI);
        sample(out, "ga68", Items.COPPER_INGOT, Items.AMETHYST_SHARD);
        sample(out, "c11", Items.COAL, Items.GLOWSTONE_DUST);
        sample(out, "at211", LEAD, Items.BLAZE_POWDER);
        sample(out, "xe136", DetectorContent.INERT_GAS_CYLINDER, Items.BLUE_ICE);
        sample(out, "sn132", Items.IRON_INGOT, Items.AMETHYST_SHARD);
        sample(out, "gd157", DetectorContent.RARE_EARTH_OXIDE, BORAX);
        sample(out, "pu240", URANINITE, Items.OBSIDIAN);
        sample(out, "sm149", DetectorContent.RARE_EARTH_OXIDE, Items.REDSTONE);
        sample(out, "ni56", Items.IRON_BLOCK, Items.BLAZE_POWDER);
        sample(out, "cm244", URANINITE, Items.ENDER_PEARL);
        sample(out, "kr85", DetectorContent.INERT_GAS_CYLINDER, Items.GLOWSTONE_DUST);

        // 10.0.0 Exosuit Armor, Survey Scanner, Space/ADS Frontier & 24 Monumental 1:1 Multiblock Structural Blocks
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, FrontierContent.EXOSUIT_HELMET)
                .define('L', LEAD).define('G', LEAD_GLASS)
                .pattern("LLL").pattern("LGL")
                .unlockedBy("lead", has(LEAD)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, FrontierContent.EXOSUIT_CHESTPLATE)
                .define('L', LEAD).define('P', PARAFFIN)
                .pattern("L L").pattern("LPL").pattern("LLL")
                .unlockedBy("lead", has(LEAD)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, FrontierContent.EXOSUIT_LEGGINGS)
                .define('L', LEAD).define('P', PARAFFIN)
                .pattern("LLL").pattern("P P").pattern("L L")
                .unlockedBy("lead", has(LEAD)).save(out);
        ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, FrontierContent.EXOSUIT_BOOTS)
                .define('L', LEAD).define('P', PARAFFIN)
                .pattern("P P").pattern("L L")
                .unlockedBy("lead", has(LEAD)).save(out);
        mix(out, FrontierContent.ISOTOPIC_SURVEY_SCANNER, 1, GEIGER, Items.COMPASS, Items.AMETHYST_SHARD, Items.GOLD_INGOT);
        mix(out, FrontierContent.CARBIDE_NTR_FUEL_ROD, 2, FuelContent.PELLET, GRAPHITE, Items.BLAZE_ROD);
        mix(out, FrontierContent.LIQUID_HYDROGEN_TANK, 4, PlantContent.HYDROGEN_CELL, Items.BLUE_ICE, Items.IRON_INGOT);
        mix(out, FrontierContent.MINOR_ACTINIDE_TARGET, 2, URANINITE, LEAD, Items.BLAZE_POWDER, Items.IRON_NUGGET);
        mix(out, FrontierContent.ACADEMICIAN_MEDALLION, 1, NucleoLab.LAB_BADGE, Items.DIAMOND, Items.GOLD_INGOT);

        monument(out, FrontierContent.VERTEX_SILICON_BARREL, Items.IRON_INGOT, DetectorContent.N_TYPE_SILICON_WAFER, Items.CYAN_DYE);
        monument(out, FrontierContent.GEM_TRACKER_SHELL, Items.IRON_INGOT, AdvancedContent.GEM_TRIPLE_FOIL, Items.LIGHT_BLUE_DYE);
        monument(out, FrontierContent.CRYSTAL_ECAL_RING, Items.IRON_INGOT, DetectorContent.RARE_EARTH_OXIDE, Items.YELLOW_DYE);
        monument(out, FrontierContent.HADRON_HCAL_IRON, CONCRETE, Items.IRON_BLOCK, Items.GREEN_DYE);
        monument(out, FrontierContent.SOLENOID_CRYOSTAT_RING, Items.IRON_INGOT, MegascienceContent.ONION_SOLENOID_COIL, Items.PURPLE_DYE);
        monument(out, FrontierContent.MUON_CHAMBER_PLATE, CONCRETE, DetectorContent.POLISHED_METAL_CYLINDER, Items.RED_DYE);
        monument(out, FrontierContent.CONTAINMENT_CONCRETE_DOME, CONCRETE, Items.IRON_BARS, Items.LIGHT_GRAY_DYE);
        monument(out, FrontierContent.STEEL_LINER_WALL, Items.IRON_INGOT, CONCRETE, Items.GRAY_DYE);
        monument(out, FrontierContent.PAR_RECOMBINER_UNIT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.LIME_DYE);
        monument(out, FrontierContent.CORE_CATCHER_CRUCIBLE, CONCRETE, Items.OBSIDIAN, Items.ORANGE_DYE);
        monument(out, FrontierContent.PRHR_GRAVITY_TANK, Items.IRON_INGOT, Items.WATER_BUCKET, Items.BLUE_DYE);
        monument(out, FrontierContent.SRF_CRYOMODULE_BLOCK, Items.IRON_INGOT, AcceleratorContent.NIOBIUM_SRF_CAVITY, Items.BLUE_ICE);
        monument(out, FrontierContent.FODO_DIPOLE_MAGNET, Items.IRON_INGOT, AcceleratorContent.FODO_QUADRUPOLE_MAGNET, Items.REDSTONE);
        monument(out, FrontierContent.RF_KLYSTRON_TOWER, Items.IRON_INGOT, Items.COPPER_BLOCK, Items.AMETHYST_SHARD);
        monument(out, FrontierContent.GANTRY_STEEL_DRUM, CONCRETE, Items.IRON_BLOCK, Items.WHITE_DYE);
        monument(out, FrontierContent.SUPERCONDUCTING_BENDING_MAGNET, Items.IRON_INGOT, ParticleContent.COIL, Items.MAGENTA_DYE);
        monument(out, FrontierContent.TREATMENT_COUCH_BLOCK, Items.IRON_INGOT, Items.WHITE_WOOL, Items.LIGHT_BLUE_DYE);
        monument(out, FrontierContent.ACRYLIC_VESSEL_SHELL, Items.GLASS, Items.GOLD_NUGGET, Items.ORANGE_DYE);
        monument(out, FrontierContent.PMT_ARRAY_WALL, Items.IRON_INGOT, DetectorContent.PMT_TUBE, Items.GOLD_INGOT);
        monument(out, FrontierContent.WATER_SHIELD_VETO_WALL, CONCRETE, Items.WATER_BUCKET, Items.CYAN_DYE);
        monument(out, FrontierContent.CENTRIFUGE_ROTOR_COLUMN, Items.IRON_INGOT, AdvancedEngContent.UF6_CYLINDER, Items.LIME_DYE);
        monument(out, FrontierContent.PUREX_PULSE_COLUMN, Items.IRON_INGOT, AdvancedEngContent.TBP_SOLVENT_REAGENT, Items.YELLOW_DYE);
        monument(out, FrontierContent.NTR_GRAPHITE_NOZZLE, GRAPHITE, Items.IRON_BLOCK, Items.BLACK_DYE);
        monument(out, FrontierContent.SPACE_RADIATOR_PANEL, Items.IRON_INGOT, Items.COPPER_INGOT, Items.ORANGE_DYE);

        mix(out, FrontierContent.NUCLEAR_ROCKET_TEST_STAND, 1, FrontierContent.CARBIDE_NTR_FUEL_ROD, FrontierContent.LIQUID_HYDROGEN_TANK, FrontierContent.NTR_GRAPHITE_NOZZLE, Items.COMPARATOR);
        mix(out, FrontierContent.KILOPOWER_SPACE_REACTOR, 1, FrontierContent.CARBIDE_NTR_FUEL_ROD, FrontierContent.SPACE_RADIATOR_PANEL, RTG);
        mix(out, FrontierContent.ADS_TRANSMUTATION_CONSOLE, 1, FrontierContent.MINOR_ACTINIDE_TARGET, FrontierContent.SRF_CRYOMODULE_BLOCK, MegascienceContent.SPALLATION_NEUTRON_SOURCE);
        mix(out, FrontierContent.NUCLEAR_QUIZ_TERMINAL, 1, GuideContent.NOTEBOOK, Items.COMPARATOR, Items.REDSTONE_LAMP);
        mix(out, FrontierContent.NUCLEAR_TROPHY_PEDESTAL, 1, FrontierContent.ACADEMICIAN_MEDALLION, Items.QUARTZ_BLOCK, Items.AMETHYST_SHARD);

        // 11.0.0 Clinical PET/CT & SPECT Suite, Cross-Section Doppler Lab & Control Room Emergency Drills
        mix(out, MedicineContent.AC225_TAT_VIAL, 2, ALPHA, Items.GLASS_BOTTLE, Items.AMETHYST_SHARD, Items.GOLD_NUGGET);
        monument(out, MedicineContent.PET_LYSO_DETECTOR_RING, Items.IRON_INGOT, DetectorContent.RARE_EARTH_OXIDE, Items.LIGHT_BLUE_DYE);
        monument(out, MedicineContent.CT_HELICAL_GANTRY_ARCH, Items.QUARTZ_BLOCK, Items.IRON_BLOCK, Items.CYAN_DYE);
        mix(out, MedicineContent.SPECT, 1, MedicineContent.PET_CT_SCANNER_CONSOLE, Items.IRON_INGOT, Items.COMPARATOR);
        mix(out, MedicineContent.PET_CT_SCANNER_CONSOLE, 1, MedicineContent.PET_LYSO_DETECTOR_RING, MedicineContent.CT_HELICAL_GANTRY_ARCH, AcceleratorContent.RADIOTHERAPY_GANTRY);
        mix(out, MedicineContent.NEUTRON_CROSS_SECTION_BENCH, 1, IcContent.NEUTRON_DETECTOR_BENCH, GRAPHITE, Items.COMPARATOR, URANINITE);
        mix(out, MedicineContent.EMERGENCY_DRILL_CONSOLE, 1, IcContent.CONTROL_ROOM_CONSOLE, IcContent.RPS_VOTING_CABINET, Items.REDSTONE_LAMP);
        sample(out, "ac225", MedicineContent.AC225_TAT_VIAL, Items.AMETHYST_SHARD);
        sample(out, "gd155", BORAX, Items.LAPIS_LAZULI);
        sample(out, "be10", Items.SNOWBALL, Items.QUARTZ);

        // 12.0.0 Nobel Hall of Nuclear & Particle Physics + 1:1 Monumental Scale Inspector
        mix(out, NobelContent.BLUEPRINT_SCALE_INSPECTOR, 1, FrontierContent.ISOTOPIC_SURVEY_SCANNER, Items.SPYGLASS, Items.GOLD_INGOT);
        mix(out, NobelContent.HEAVY_WATER_D2O_DRUM, 2, Items.WATER_BUCKET, Items.ICE, Items.IRON_INGOT, Items.LIGHT_BLUE_DYE);
        mix(out, NobelContent.CO57_MOSSBAUER_FOIL, 2, GAMMA, Items.IRON_NUGGET, Items.GOLD_NUGGET);
        monument(out, NobelContent.BUBBLE_CHAMBER_WINDOW, Items.GLASS, Items.IRON_INGOT, Items.LIGHT_BLUE_DYE);
        monument(out, NobelContent.MOSSBAUER_TOWER_COLUMN, Items.IRON_INGOT, CONCRETE, Items.PURPLE_DYE);
        mix(out, NobelContent.BUBBLE_CHAMBER_CONSOLE, 1, NobelContent.BUBBLE_CHAMBER_WINDOW, FrontierContent.LIQUID_HYDROGEN_TANK, ParticleContent.COIL);
        mix(out, NobelContent.SOLAR_NEUTRINO_OBSERVATORY, 1, NobelContent.HEAVY_WATER_D2O_DRUM, FrontierContent.PMT_ARRAY_WALL, MegascienceContent.DEEP_UNDERGROUND_LAB);
        mix(out, NobelContent.MOSSBAUER_GRAVITY_TOWER, 1, NobelContent.CO57_MOSSBAUER_FOIL, NobelContent.MOSSBAUER_TOWER_COLUMN, Items.COMPARATOR);
        sample(out, "co57", NobelContent.CO57_MOSSBAUER_FOIL, Items.IRON_NUGGET);
        sample(out, "bi209", GALENA, Items.AMETHYST_SHARD);
        sample(out, "ar39", Items.WATER_BUCKET, Items.PRISMARINE_SHARD);

        // 13.0.0 Quantum & Precision Nuclear Physics Institute + Survival ALARA Emergency Kit
        mix(out, QuantumContent.NUCLEAR_EMERGENCY_KIT, 2, AdvancedEngContent.KI_IODIDE_TABLET, Items.WATER_BUCKET, Items.PAPER, Items.GOLDEN_APPLE);
        mix(out, QuantumContent.CMN_CRYO_CRYSTAL, 2, DetectorContent.RARE_EARTH_OXIDE, Items.BLUE_ICE, Items.AMETHYST_SHARD);
        monument(out, QuantumContent.PENNING_ELECTRODE_RING, Items.GOLD_INGOT, Items.IRON_INGOT, Items.YELLOW_DYE);
        monument(out, QuantumContent.ADIABATIC_CRYOSTAT_WALL, Items.COPPER_INGOT, Items.BLUE_ICE, Items.LIGHT_BLUE_DYE);
        mix(out, QuantumContent.BINDING_ENERGY_BENCH, 1, SampleContent.ANALYZER, Items.IRON_BLOCK, Items.COMPARATOR);
        mix(out, QuantumContent.PENNING_TRAP_SPECTROMETER, 1, QuantumContent.PENNING_ELECTRODE_RING, FrontierContent.SOLENOID_CRYOSTAT_RING, Items.COMPARATOR);
        mix(out, QuantumContent.WU_PARITY_CRYOSTAT, 1, QuantumContent.ADIABATIC_CRYOSTAT_WALL, QuantumContent.CMN_CRYO_CRYSTAL, ParticleContent.COIL);
        sample(out, "li11", BORAX, Items.AMETHYST_SHARD);
        sample(out, "fe56", Items.IRON_INGOT, Items.GOLD_NUGGET);

        // 14.0.0 Applied Nuclear Industry, Radon Safety & Deep-Space MMRTG Bay
        mix(out, AppliedContent.GAMMA_RADIOGRAPHY_CAMERA, 1, GAMMA, LEAD, Items.SPYGLASS, Items.IRON_INGOT);
        mix(out, AppliedContent.GPHS_PU238_MODULE, 2, RTG, GRAPHITE, Items.BLAZE_POWDER);
        monument(out, AppliedContent.IRRADIATOR_MAZE_CONCRETE, CONCRETE, LEAD, Items.YELLOW_DYE);
        monument(out, AppliedContent.THERMAL_VAC_CHAMBER_WALL, Items.IRON_INGOT, Items.BLUE_ICE, Items.GRAY_DYE);
        mix(out, AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE, 1, IRRADIATOR, AppliedContent.IRRADIATOR_MAZE_CONCRETE, Items.COMPARATOR);
        mix(out, AppliedContent.RADON_MITIGATION_BENCH, 1, GEIGER, Items.GRANITE, Items.IRON_BARS, Items.COMPARATOR);
        mix(out, AppliedContent.SPACE_RTG_BAY_CONSOLE, 1, RTG, AppliedContent.GPHS_PU238_MODULE, AppliedContent.THERMAL_VAC_CHAMBER_WALL);
        sample(out, "po210", ALPHA, Items.GRANITE);
        sample(out, "ir192", GAMMA, Items.COPPER_INGOT);

        // 15.0.0 Centennial Capstone: Cosmic Muography & 24 K Tritium Fuel Cycle
        mix(out, CentennialContent.MUON_POCKET_SCANNER, 1, DetectorContent.PURIFIED_STYRENE, Items.COMPASS, Items.AMETHYST_SHARD);
        mix(out, CentennialContent.LI6_BREEDER_PEBBLE, 4, BORAX, Items.CLAY_BALL, Items.QUARTZ);
        monument(out, CentennialContent.MUON_HODOSCOPE_PLANE, Items.IRON_INGOT, DetectorContent.PURIFIED_STYRENE, Items.LIGHT_BLUE_DYE);
        monument(out, CentennialContent.CRYO_DISTILLATION_COLUMN, Items.IRON_INGOT, Items.BLUE_ICE, Items.LIME_DYE);
        mix(out, CentennialContent.MUOGRAPHY_SCANNER_CONSOLE, 1, CentennialContent.MUON_HODOSCOPE_PLANE, MegascienceContent.COSMIC_RIB_OBSERVATORY, Items.COMPARATOR);
        mix(out, CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE, 1, CentennialContent.CRYO_DISTILLATION_COLUMN, CentennialContent.LI6_BREEDER_PEBBLE, FusionContent.BLANKET);
        sample(out, "li6", CentennialContent.LI6_BREEDER_PEBBLE, Items.QUARTZ);
        sample(out, "he4", FusionContent.DEUTERIUM, Items.AMETHYST_SHARD);

        // 16.0.0 Nuclear History, Natural Reactors & Deep-Time AMS (Oklo, CP-1, 5 MV AMS)
        mix(out, HistoryContent.OKLO_GEOCHRON_HAMMER, 1, Items.IRON_PICKAXE, Items.SANDSTONE, Items.COMPASS);
        mix(out, HistoryContent.GABON_URANINITE_CORE, 2, URANINITE, Items.SANDSTONE, Items.CLAY_BALL);
        monument(out, HistoryContent.OKLO_SANDSTONE_MATRIX, Items.SANDSTONE, HistoryContent.GABON_URANINITE_CORE, Items.CLAY_BALL);
        monument(out, HistoryContent.CP1_GRAPHITE_BRICK, GRAPHITE, Items.DEEPSLATE_BRICKS, Items.COAL_BLOCK);
        monument(out, HistoryContent.AMS_MAGNET_YOKE, Items.IRON_BLOCK, ParticleContent.COIL, Items.ORANGE_DYE);
        mix(out, HistoryContent.OKLO_REACTOR_CONSOLE, 1, HistoryContent.OKLO_SANDSTONE_MATRIX, Items.WATER_BUCKET, Items.COMPARATOR);
        mix(out, HistoryContent.CP1_PILE_CONSOLE, 1, HistoryContent.CP1_GRAPHITE_BRICK, CONTROLLER, Items.IRON_AXE);
        mix(out, HistoryContent.AMS_SPECTROMETER_CONSOLE, 1, HistoryContent.AMS_MAGNET_YOKE, AcceleratorContent.TANDEM_LINAC_INJECTOR, Items.COMPARATOR);
        sample(out, "al26", HistoryContent.GABON_URANINITE_CORE, Items.QUARTZ);
        sample(out, "pu244", HistoryContent.GABON_URANINITE_CORE, Items.AMETHYST_SHARD);

        // 17.0.0 Precision Quantum Frontier (Cold-Neutron SANS, UCN Bottle, Muon g-2 Ring)
        mix(out, PrecisionContent.NEUTRON_SPIN_COMPASS, 1, Items.COMPASS, ParticleContent.COIL, Items.AMETHYST_SHARD);
        mix(out, PrecisionContent.NI58_SUPERMIRROR_WAFER, 4, Items.IRON_INGOT, Items.GLASS_PANE, Items.CYAN_DYE);
        monument(out, PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE, Items.IRON_BLOCK, PrecisionContent.NI58_SUPERMIRROR_WAFER, Items.LIGHT_BLUE_DYE);
        monument(out, PrecisionContent.UCN_MAGNETIC_TRAP_COIL, Items.IRON_BLOCK, ParticleContent.COIL, Items.MAGENTA_DYE);
        monument(out, PrecisionContent.MUON_STORAGE_MAGNET, Items.IRON_BLOCK, ParticleContent.COIL, Items.YELLOW_DYE);
        mix(out, PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE, 1, PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE, MegascienceContent.SPALLATION_NEUTRON_SOURCE, Items.COMPARATOR);
        mix(out, PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE, 1, PrecisionContent.UCN_MAGNETIC_TRAP_COIL, Items.BLUE_ICE, Items.CLOCK);
        mix(out, PrecisionContent.MUON_G2_RING_CONSOLE, 1, PrecisionContent.MUON_STORAGE_MAGNET, AcceleratorContent.RING_ACCELERATOR_CONSOLE, Items.CLOCK);
        sample(out, "ni58", PrecisionContent.NI58_SUPERMIRROR_WAFER, Items.QUARTZ);
        sample(out, "b10", BORAX, Items.CYAN_DYE);

        // 18.0.0 Cosmos, Antimatter & Multimessenger Astrophysics (ALPHA-g, LIGO GW170817, Borexino Solar Core)
        mix(out, CosmosContent.ANTIMATTER_CONTAINMENT_FLASK, 1, Items.GLASS_BOTTLE, ParticleContent.COIL, Items.BLUE_ICE);
        mix(out, CosmosContent.RPROCESS_KILONOVA_INGOT, 2, Items.GOLD_INGOT, Items.NETHERITE_SCRAP, Items.AMETHYST_SHARD);
        monument(out, CosmosContent.ANTIPROTON_DECELERATOR_RING, Items.IRON_BLOCK, ParticleContent.COIL, Items.RED_DYE);
        monument(out, CosmosContent.LIGO_VACUUM_BEAM_TUBE, Items.IRON_BLOCK, Items.SPYGLASS, Items.LIGHT_BLUE_DYE);
        monument(out, CosmosContent.BOREXINO_SCINTILLATOR_DOME, Items.GLASS, DetectorContent.LSC_VIAL, Items.YELLOW_DYE);
        mix(out, CosmosContent.ANTIMATTER_TRAP_CONSOLE, 1, CosmosContent.ANTIPROTON_DECELERATOR_RING, QuantumContent.PENNING_TRAP_SPECTROMETER, Items.BLUE_ICE);
        mix(out, CosmosContent.GW_KILONOVA_CONSOLE, 1, CosmosContent.LIGO_VACUUM_BEAM_TUBE, CosmosContent.RPROCESS_KILONOVA_INGOT, Items.COMPARATOR);
        mix(out, CosmosContent.SOLAR_CORE_CONSOLE, 1, CosmosContent.BOREXINO_SCINTILLATOR_DOME, NobelContent.SOLAR_NEUTRINO_OBSERVATORY, Items.GLOWSTONE);
        sample(out, "be7", CosmosContent.BOREXINO_SCINTILLATOR_DOME, Items.GLOWSTONE_DUST);
        sample(out, "co56", CosmosContent.RPROCESS_KILONOVA_INGOT, Items.IRON_NUGGET);

        // 19.0.0 Nuclear Engineering Frontier Hall (18 MeV H- Medical Cyclotron, FLiBe MSR Loop, W-184 Divertor)
        mix(out, EngFrontierContent.RAD_DOSIMETER_WATCH, 1, DOSIMETER, Items.CLOCK, Items.GOLD_NUGGET);
        mix(out, EngFrontierContent.FLIBE_ENRICHED_SALT, 4, CentennialContent.LI6_BREEDER_PEBBLE, Items.QUARTZ, Items.LIME_DYE);
        monument(out, EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL, CONCRETE, BORAX, Items.CYAN_DYE);
        monument(out, EngFrontierContent.HASTELLOY_SALT_VESSEL, Items.IRON_BLOCK, EngFrontierContent.FLIBE_ENRICHED_SALT, Items.LIME_DYE);
        monument(out, EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE, Items.NETHERITE_SCRAP, Items.IRON_BLOCK, Items.GRAY_DYE);
        mix(out, EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE, 1, EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL, ParticleContent.CYCLOTRON, Items.COMPARATOR);
        mix(out, EngFrontierContent.MSR_CHEMISTRY_CONSOLE, 1, EngFrontierContent.HASTELLOY_SALT_VESSEL, EngFrontierContent.FLIBE_ENRICHED_SALT, Items.COMPARATOR);
        mix(out, EngFrontierContent.DIVERTOR_PLASMA_CONSOLE, 1, EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE, FusionLabContent.TUNGSTEN_DIVERTOR, Items.COMPARATOR);
        sample(out, "li7", EngFrontierContent.FLIBE_ENRICHED_SALT, Items.LIME_DYE);
        sample(out, "w184", EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE, Items.IRON_NUGGET);

        // 20.0.0 Grand Sanctuary (LEGEND Ge-76 0vbb, Deep-Space 1 MWe NEP Xenon Ion, ITER 20 K SPI)
        mix(out, Grand20Content.RADIATION_SURVEY_TABLET, 1, GEIGER, NobelContent.BLUEPRINT_SCALE_INSPECTOR, Items.AMETHYST_SHARD);
        mix(out, Grand20Content.ENRICHED_GE76_BOULE, 2, DetectorContent.HPGE_DETECTOR_HEAD, Items.QUARTZ, Items.GOLD_NUGGET);
        monument(out, Grand20Content.ENRICHED_GE76_CRYOSTAT, Items.IRON_BLOCK, Grand20Content.ENRICHED_GE76_BOULE, Items.LIGHT_BLUE_DYE);
        monument(out, Grand20Content.XENON_HALL_THRUSTER_RING, Items.IRON_BLOCK, MegascienceContent.LIQUID_XENON_BOTTLE, Items.CYAN_DYE);
        monument(out, Grand20Content.SHATTERED_PELLET_GUN_WALL, Items.IRON_BLOCK, Items.BLUE_ICE, Items.WHITE_DYE);
        mix(out, Grand20Content.DOUBLE_BETA_CONSOLE, 1, Grand20Content.ENRICHED_GE76_CRYOSTAT, DetectorContent.HPGE_CRYOSTAT, Items.COMPARATOR);
        mix(out, Grand20Content.NEP_THRUSTER_CONSOLE, 1, Grand20Content.XENON_HALL_THRUSTER_RING, FrontierContent.NUCLEAR_ROCKET_TEST_STAND, Items.COMPARATOR);
        mix(out, Grand20Content.DISRUPTION_SPI_CONSOLE, 1, Grand20Content.SHATTERED_PELLET_GUN_WALL, EngFrontierContent.DIVERTOR_PLASMA_CONSOLE, Items.COMPARATOR);
        sample(out, "ge76", Grand20Content.ENRICHED_GE76_BOULE, Items.QUARTZ);
        sample(out, "xe131", MegascienceContent.LIQUID_XENON_BOTTLE, Items.CYAN_DYE);
        sample(out, "ca48", MegascienceContent.CALCIUM48_ION_CAPSULE, Items.QUARTZ);

        // 21.0.0 Quantum & Bio-Nuclear Frontiers (3.0 T MRI, Radiobiology LET/RBE, Th-229 Nuclear Clock)
        mix(out, QuantumBioContent.GAUSS_MAGNETOMETER_WAND, 1, Items.COMPASS, ParticleContent.COIL, Items.IRON_INGOT);
        mix(out, QuantumBioContent.TH229_CAF2_CRYSTAL, 2, Items.AMETHYST_SHARD, Items.QUARTZ, Items.GLOWSTONE_DUST);
        monument(out, QuantumBioContent.SUPERCONDUCTING_MRI_BORE, Items.WHITE_CONCRETE, ParticleContent.COIL, Items.LIGHT_BLUE_DYE);
        monument(out, QuantumBioContent.MICROBEAM_CELL_CHAMBER, Items.GLASS, Items.IRON_INGOT, Items.LIME_DYE);
        monument(out, QuantumBioContent.TH229_VUV_CAVITY_WALL, Items.IRON_BLOCK, QuantumBioContent.TH229_CAF2_CRYSTAL, Items.PURPLE_DYE);
        mix(out, QuantumBioContent.MRI_NMR_CONSOLE, 1, QuantumBioContent.SUPERCONDUCTING_MRI_BORE, MedicineContent.PET_CT_SCANNER_CONSOLE, Items.COMPARATOR);
        mix(out, QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE, 1, QuantumBioContent.MICROBEAM_CELL_CHAMBER, AcceleratorContent.RADIOTHERAPY_GANTRY, Items.COMPARATOR);
        mix(out, QuantumBioContent.NUCLEAR_CLOCK_CONSOLE, 1, QuantumBioContent.TH229_VUV_CAVITY_WALL, QuantumBioContent.TH229_CAF2_CRYSTAL, Items.CLOCK);
        sample(out, "h1", Items.WATER_BUCKET, Items.LIGHT_BLUE_DYE);
        sample(out, "c12", GRAPHITE, Items.COAL);
        sample(out, "th229", QuantumBioContent.TH229_CAF2_CRYSTAL, Items.PURPLE_DYE);

        // 22.0.0 Nuclear Civilization Pavilion (Girdler-Sulfide D2O Tower, Aneutronic FRC, Nuclear Desalination & CHP)
        mix(out, Civ22Content.DEUTERATED_WATER_AMPOULE, 2, Items.WATER_BUCKET, Items.BLUE_ICE, Items.GLASS_BOTTLE);
        mix(out, Civ22Content.TRITIUM_WATER_TESTER, 1, DOSIMETER, Items.GLASS_BOTTLE, Items.LIGHT_BLUE_DYE);
        monument(out, Civ22Content.GIRDLER_SULFIDE_COLUMN, Items.IRON_BLOCK, Civ22Content.DEUTERATED_WATER_AMPOULE, Items.CYAN_DYE);
        monument(out, Civ22Content.FRC_DIRECT_CONVERTER_RING, Items.COPPER_BLOCK, ParticleContent.COIL, Items.EMERALD);
        monument(out, Civ22Content.MED_DESALINATION_EVAPORATOR, Items.IRON_BLOCK, Items.WATER_BUCKET, Items.LIGHT_BLUE_DYE);
        mix(out, Civ22Content.HEAVY_WATER_TOWER_CONSOLE, 1, Civ22Content.GIRDLER_SULFIDE_COLUMN, Civ22Content.DEUTERATED_WATER_AMPOULE, Items.COMPARATOR);
        mix(out, Civ22Content.ANEUTRONIC_FRC_CONSOLE, 1, Civ22Content.FRC_DIRECT_CONVERTER_RING, FusionContent.CONTROLLER, Items.COMPARATOR);
        mix(out, Civ22Content.NUCLEAR_COGENERATION_CONSOLE, 1, Civ22Content.MED_DESALINATION_EVAPORATOR, PlantContent.TURBINE_CONTROLLER, Items.COMPARATOR);
        sample(out, "h2", Civ22Content.DEUTERATED_WATER_AMPOULE, Items.CYAN_DYE);
        sample(out, "he3", Civ22Content.FRC_DIRECT_CONVERTER_RING, Items.EMERALD);

        // Reference vials for the chart. Dye is a classroom label, not an isotope-production process.
        sample(out, "th234", URANINITE, Items.WHITE_DYE);
        sample(out, "pa234", URANINITE, Items.ORANGE_DYE);
        sample(out, "u234", URANINITE, Items.MAGENTA_DYE);
        sample(out, "th230", URANINITE, Items.LIGHT_BLUE_DYE);
        sample(out, "rn222", URANINITE, Items.YELLOW_DYE);
        sample(out, "po218", URANINITE, Items.LIME_DYE);
        sample(out, "pb210", URANINITE, Items.PINK_DYE);
        sample(out, "pb206", URANINITE, Items.GRAY_DYE);
        sample(out, "u239", FuelContent.DEPLETED, Items.WHITE_DYE);
        sample(out, "np239", FuelContent.DEPLETED, Items.ORANGE_DYE);
        sample(out, "pu239", FuelContent.DEPLETED, Items.MAGENTA_DYE);
        sample(out, "pa233", FuelContent.DEPLETED, Items.LIGHT_BLUE_DYE);
        sample(out, "u233", FuelContent.DEPLETED, Items.YELLOW_DYE);
        sample(out, "pu238", FuelContent.DEPLETED, Items.LIME_DYE);
        sample(out, "c14", GRAPHITE, Items.WHITE_DYE);
        sample(out, "i131", GRAPHITE, Items.ORANGE_DYE);
        sample(out, "xe135", GRAPHITE, Items.MAGENTA_DYE);
        sample(out, "mo99", GRAPHITE, Items.LIGHT_BLUE_DYE);
        sample(out, "tc99m", GRAPHITE, Items.YELLOW_DYE);
        sample(out, "tc99", GRAPHITE, Items.LIME_DYE);
        sample(out, "sr90", GRAPHITE, Items.PINK_DYE);
        sample(out, "f18", GRAPHITE, Items.GRAY_DYE);
        sample(out, "na22", GRAPHITE, Items.LIGHT_GRAY_DYE);
        sample(out, "i135", GRAPHITE, Items.CYAN_DYE);
        sample(out, "n16", GRAPHITE, Items.PURPLE_DYE);

        // 9.0.0 Ultimate Edition: Closed Fuel Cycle, Containment, PIE, Forensics, Dating/Astro & Aerospace/NDT
        mix(out, AdvancedEngContent.UF6_CYLINDER, 2, URANINITE, Items.QUARTZ, Items.IRON_INGOT, Items.GLASS_BOTTLE);
        mix(out, AdvancedEngContent.TBP_SOLVENT_REAGENT, 4, Items.BONE_MEAL, Items.WATER_BUCKET, Items.GLASS_BOTTLE, Items.COAL);
        mix(out, AdvancedEngContent.RECYCLED_MOX_PELLET, 2, FuelContent.PELLET, Items.BLAZE_POWDER, Items.IRON_NUGGET);
        mix(out, AdvancedEngContent.KI_IODIDE_TABLET, 6, Items.KELP, Items.SUGAR, Items.PAPER);
        mix(out, AdvancedEngContent.IRRADIATED_ALLOY_COUPON, 4, Items.IRON_INGOT, Items.COPPER_INGOT, Items.QUARTZ, Items.COAL);
        mix(out, AdvancedEngContent.FORENSIC_SEIZED_SAMPLE, 2, URANINITE, LEAD, Items.PAPER, Items.REDSTONE);
        mix(out, AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN, 2, Items.BONE, Items.DEEPSLATE, Items.GOLD_NUGGET);
        mix(out, AdvancedEngContent.TMR_RADHARD_CHIP, 2, Items.COMPARATOR, Items.COMPARATOR, Items.COMPARATOR, Items.GOLD_INGOT);
        mix(out, AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH, 1, AdvancedEngContent.UF6_CYLINDER, AdvancedEngContent.TBP_SOLVENT_REAGENT, FuelContent.CENTRIFUGE);
        mix(out, AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE, 1, AdvancedEngContent.KI_IODIDE_TABLET, CONCRETE, Items.COMPARATOR, Items.IRON_BLOCK);
        mix(out, AdvancedEngContent.MATERIALS_PIE_HOTCELL, 1, AdvancedEngContent.IRRADIATED_ALLOY_COUPON, LEAD_GLASS, Items.PISTON);
        mix(out, AdvancedEngContent.NUCLEAR_FORENSICS_BENCH, 1, AdvancedEngContent.FORENSIC_SEIZED_SAMPLE, DetectorContent.MCA_SPECTROMETER, Items.COMPARATOR);
        mix(out, AdvancedEngContent.DATING_ASTROPHYSICS_LAB, 1, AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN, SampleContent.ANALYZER, Items.AMETHYST_SHARD);
        mix(out, AdvancedEngContent.AEROSPACE_NDT_BENCH, 1, AdvancedEngContent.TMR_RADHARD_CHIP, IcContent.NEUTRON_DETECTOR_BENCH, Items.GLASS_PANE);

        // 8.0.0 Five Non-Fusion Megascience Facilities
        mix(out, MegascienceContent.TUNGSTEN_SPALLATION_TARGET, 1, Items.IRON_BLOCK, Items.WATER_BUCKET, LEAD);
        mix(out, MegascienceContent.UNDULATOR_MAGNET_ARRAY, 2, ParticleContent.COIL, Items.IRON_INGOT, Items.AMETHYST_SHARD);
        mix(out, MegascienceContent.ONION_SOLENOID_COIL, 1, FusionLabContent.TOROIDAL_COIL, Items.COPPER_BLOCK, Items.BLUE_ICE);
        mix(out, MegascienceContent.LIQUID_XENON_BOTTLE, 2, DetectorContent.INERT_GAS_CYLINDER, Items.BLUE_ICE, Items.GLASS_BOTTLE, Items.IRON_INGOT);
        mix(out, MegascienceContent.LHAASO_SCINTILLATOR_TILE, 4, DetectorContent.PURIFIED_STYRENE, DetectorContent.ORGANIC_FLUOR_POWDER, Items.WATER_BUCKET);
        mix(out, MegascienceContent.CALCIUM48_ION_CAPSULE, 2, Items.BONE_BLOCK, Items.AMETHYST_SHARD, Items.GLASS_BOTTLE);
        mix(out, MegascienceContent.SPALLATION_NEUTRON_SOURCE, 1, MegascienceContent.TUNGSTEN_SPALLATION_TARGET, AcceleratorContent.RING_ACCELERATOR_CONSOLE, Items.BLUE_ICE);
        mix(out, MegascienceContent.SYNCHROTRON_LIGHT_SOURCE, 1, MegascienceContent.UNDULATOR_MAGNET_ARRAY, AcceleratorContent.RING_ACCELERATOR_CONSOLE, Items.DIAMOND);
        mix(out, MegascienceContent.ONION_COLLIDER_HALL, 1, MegascienceContent.ONION_SOLENOID_COIL, ColliderContent.DETECTOR, AdvancedContent.BEAM_PROFILER_2D);
        mix(out, MegascienceContent.DEEP_UNDERGROUND_LAB, 1, MegascienceContent.LIQUID_XENON_BOTTLE, DetectorContent.LSC_VIAL, CONCRETE);
        mix(out, MegascienceContent.COSMIC_RIB_OBSERVATORY, 1, MegascienceContent.LHAASO_SCINTILLATOR_TILE, MegascienceContent.CALCIUM48_ION_CAPSULE, Items.COMPARATOR);

        // 7.0.0 Realistic Accelerators, Dual-Route Isotope Production & Nuclear Medicine
        mix(out, AcceleratorContent.CARBON_STRIPPER_FOIL, 4, Items.COAL, Items.PAPER, Items.GOLD_NUGGET);
        mix(out, AcceleratorContent.NIOBIUM_SRF_CAVITY, 2, Items.IRON_BLOCK, Items.BLUE_ICE, Items.COPPER_BLOCK, Items.AMETHYST_SHARD);
        mix(out, AcceleratorContent.FODO_QUADRUPOLE_MAGNET, 2, ParticleContent.COIL, Items.IRON_INGOT, Items.REDSTONE);
        mix(out, AcceleratorContent.IRRADIATED_TARGET_CAPSULE, 4, Items.IRON_INGOT, Items.GLASS_BOTTLE, Items.COPPER_INGOT);
        mix(out, AcceleratorContent.HEPA_FILTER_CARTRIDGE, 2, Items.PAPER, Items.WHITE_WOOL, Items.IRON_BARS);
        mix(out, AcceleratorContent.BEAM_DUMP_SHIELD, 2, LEAD, CONCRETE, Items.WATER_BUCKET);
        mix(out, AcceleratorContent.TANDEM_LINAC_INJECTOR, 1, AcceleratorContent.NIOBIUM_SRF_CAVITY, ParticleContent.CYCLOTRON, Items.COMPARATOR);
        mix(out, AcceleratorContent.RING_ACCELERATOR_CONSOLE, 1, AcceleratorContent.FODO_QUADRUPOLE_MAGNET, ParticleContent.CYCLOTRON, AcceleratorContent.BEAM_DUMP_SHIELD);
        mix(out, AcceleratorContent.ISOTOPE_TARGET_STATION, 1, AcceleratorContent.IRRADIATED_TARGET_CAPSULE, Items.WATER_BUCKET, LEAD, Items.HOPPER);
        mix(out, AcceleratorContent.HOT_CELL_WORKSTATION, 1, LEAD_GLASS, LEAD, AcceleratorContent.HEPA_FILTER_CARTRIDGE, Items.PISTON);
        mix(out, AcceleratorContent.RADIOTHERAPY_GANTRY, 1, AcceleratorContent.FODO_QUADRUPOLE_MAGNET, Items.IRON_BLOCK, BORAX, Items.COMPARATOR);

        // 6.0.0 Metrology Items & Primary Standard Benches
        mix(out, MetrologyContent.CALIBRATION_CERTIFICATE, 4, Items.PAPER, Items.GOLD_NUGGET, Items.INK_SAC);
        for (var ref:com.nucleolab.metrology.ReferenceStation.values())
            mix(out,ref.block,1,Items.IRON_INGOT,Items.COMPARATOR,Items.QUARTZ,ref.component);
        mix(out, MetrologyContent.ISO_WATER_PHANTOM, 1, Items.WATER_BUCKET, Items.GLASS, Items.GLASS, Items.IRON_INGOT);
        mix(out, MetrologyContent.SHADOW_CONE_ASSEMBLY, 1, Items.IRON_BLOCK, PARAFFIN, BORAX);
        mix(out, MetrologyContent.CADMIUM_FOIL_COVER, 2, Items.IRON_INGOT, Items.GOLD_NUGGET, BORAX);
        mix(out, MetrologyContent.MNSO4_BATH_SOLUTION, 2, Items.WATER_BUCKET, Items.PINK_DYE, Items.IRON_NUGGET, Items.GLOWSTONE_DUST);
        mix(out, MetrologyContent.AMBE_NEUTRON_SOURCE, 1, ALPHA, Items.EMERALD, LEAD);
        mix(out, MetrologyContent.DOSIMETRY_PRIMARY_STANDARD, 1, DetectorContent.GAS_DETECTOR_TEST_BENCH, DetectorContent.GUARD_RING_ASSEMBLY, Items.WATER_BUCKET, Items.COMPARATOR);
        mix(out, MetrologyContent.ISO_DOSIMETRY_RAIL, 1, Items.RAIL, Items.RAIL, MetrologyContent.ISO_WATER_PHANTOM, Items.REDSTONE_TORCH);
        mix(out, MetrologyContent.ABSOLUTE_ACTIVITY_BENCH, 1, IcContent.NIM_ELECTRONICS_CRATE, DetectorContent.PMT_TUBE, DetectorContent.LSC_VIAL, Items.COMPARATOR);
        mix(out, MetrologyContent.CLINICAL_CALIBRATOR_BENCH, 1, DetectorContent.MCA_SPECTROMETER, DetectorContent.GAS_DETECTOR_TEST_BENCH, Items.GOLD_INGOT);
        mix(out, MetrologyContent.MANGANESE_BATH_TANK, 1, Items.CAULDRON, MetrologyContent.MNSO4_BATH_SOLUTION, Items.GLASS, DetectorContent.MCA_SPECTROMETER);
        mix(out, MetrologyContent.NEUTRON_CALIBRATION_HALL, 1, IcContent.NEUTRON_DETECTOR_BENCH, MetrologyContent.SHADOW_CONE_ASSEMBLY, Items.IRON_BARS, GRAPHITE);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FUEL)
                .requires(FuelContent.PELLET).requires(Items.IRON_BARS)
                .unlockedBy("pellet", has(FuelContent.PELLET)).save(out, NucleoLab.id("leu_fuel_assembly_from_pellet"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, SampleContent.sample("u238"))
                .requires(FuelContent.DEPLETED).requires(Items.GLASS_BOTTLE)
                .unlockedBy("depleted", has(FuelContent.DEPLETED)).save(out, NucleoLab.id("sample_u238_from_depleted"));

        // WP-34 Optional Soft-Compat Conditional Recipes (zero hard dependencies; only load when target mod is present!)
        var createOut = out.withConditions(new ModLoadedCondition("create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.CRYSTAL_PULLER_HEAD)
                .requires(DetectorContent.CRYSTAL_FURNACE_CASING)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.PISTON)
                .unlockedBy("casing", has(DetectorContent.CRYSTAL_FURNACE_CASING))
                .save(createOut, NucleoLab.id("compat/create/crystal_puller_head_brass"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.OPTICAL_POLISHING_BENCH)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.QUARTZ_BLOCK)
                .requires(Items.SAND)
                .unlockedBy("quartz", has(Items.QUARTZ_BLOCK))
                .save(createOut, NucleoLab.id("compat/create/optical_polishing_bench_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.INERT_GAS_CYLINDER, 6)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(Items.GLASS_BOTTLE)
                .requires(Items.BLUE_ICE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(createOut, NucleoLab.id("compat/create/inert_gas_cylinder_pressurized"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.GAS_TUBE_FABRICATOR)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(DetectorContent.CERAMIC_FEEDTHROUGH)
                .requires(Items.BLAST_FURNACE)
                .requires(Items.PISTON)
                .unlockedBy("ceramic", has(DetectorContent.CERAMIC_FEEDTHROUGH))
                .save(createOut, NucleoLab.id("compat/create/gas_tube_fabricator_pump"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.P10_GAS_CYLINDER, 6)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(DetectorContent.INERT_GAS_CYLINDER)
                .requires(Items.COAL)
                .unlockedBy("inert", has(DetectorContent.INERT_GAS_CYLINDER))
                .save(createOut, NucleoLab.id("compat/create/p10_gas_cylinder_valve"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.CVD_REACTOR_CONTROLLER)
                .requires(DetectorContent.CVD_CHAMBER_CASING)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.AMETHYST_SHARD)
                .requires(Items.COMPARATOR)
                .unlockedBy("cvd_casing", has(DetectorContent.CVD_CHAMBER_CASING))
                .save(createOut, NucleoLab.id("compat/create/cvd_reactor_controller_vacuum"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.SEMICONDUCTOR_FAB_BENCH)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(DetectorContent.GLOVEBOX_ASSEMBLY_BENCH)
                .requires(DetectorContent.CERAMIC_FEEDTHROUGH)
                .requires(Items.PISTON)
                .unlockedBy("glove", has(DetectorContent.GLOVEBOX_ASSEMBLY_BENCH))
                .save(createOut, NucleoLab.id("compat/create/semiconductor_fab_bench_stage"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.BONNER_SPHERE_PE, 2)
                .requires(PARAFFIN)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.WHITE_WOOL)
                .unlockedBy("paraffin", has(PARAFFIN))
                .save(createOut, NucleoLab.id("compat/create/bonner_sphere_pe_molded"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.AUTO_CRDM_CONTROLLER)
                .requires(IcContent.NIM_SHAPING_AMP_MODULE)
                .requires(IcContent.IC_SIGNAL_CABLE)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.PISTON)
                .unlockedBy("cable", has(IcContent.IC_SIGNAL_CABLE))
                .save(createOut, NucleoLab.id("compat/create/auto_crdm_controller_servo"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.NEUTRON_DETECTOR_BENCH)
                .requires(DetectorContent.GAS_DETECTOR_TEST_BENCH)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(PARAFFIN)
                .unlockedBy("paraffin", has(PARAFFIN))
                .save(createOut, NucleoLab.id("compat/create/neutron_detector_bench_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.ZONE_REFINING_FURNACE)
                .requires(Items.BLAST_FURNACE)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.GLASS)
                .unlockedBy("blast", has(Items.BLAST_FURNACE))
                .save(createOut, NucleoLab.id("compat/create/zone_refining_furnace_coil"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.DOSIMETRY_READER_OVEN)
                .requires(Items.FURNACE)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.AMETHYST_SHARD)
                .requires(Items.COMPARATOR)
                .unlockedBy("furnace", has(Items.FURNACE))
                .save(createOut, NucleoLab.id("compat/create/dosimetry_reader_oven_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.BEAM_PROFILER_2D)
                .requires(DetectorContent.GAS_DETECTOR_TEST_BENCH)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(IcContent.IC_SIGNAL_CABLE)
                .unlockedBy("cable", has(IcContent.IC_SIGNAL_CABLE))
                .save(createOut, NucleoLab.id("compat/create/beam_profiler_2d_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.ISO_DOSIMETRY_RAIL)
                .requires(Items.RAIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(MetrologyContent.ISO_WATER_PHANTOM)
                .unlockedBy("phantom", has(MetrologyContent.ISO_WATER_PHANTOM))
                .save(createOut, NucleoLab.id("compat/create/iso_dosimetry_rail_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.MANGANESE_BATH_TANK)
                .requires(Items.CAULDRON)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(MetrologyContent.MNSO4_BATH_SOLUTION)
                .unlockedBy("mnso4", has(MetrologyContent.MNSO4_BATH_SOLUTION))
                .save(createOut, NucleoLab.id("compat/create/manganese_bath_tank_pump"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.SHADOW_CONE_ASSEMBLY, 2)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(PARAFFIN)
                .requires(BORAX)
                .unlockedBy("paraffin", has(PARAFFIN))
                .save(createOut, NucleoLab.id("compat/create/shadow_cone_assembly_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.FODO_QUADRUPOLE_MAGNET, 4)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.REDSTONE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/fodo_quadrupole_magnet_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.HOT_CELL_WORKSTATION)
                .requires(LEAD_GLASS)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(AcceleratorContent.HEPA_FILTER_CARTRIDGE)
                .requires(Items.PISTON)
                .unlockedBy("hepa", has(AcceleratorContent.HEPA_FILTER_CARTRIDGE))
                .save(createOut, NucleoLab.id("compat/create/hot_cell_workstation_manipulator"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.RADIOTHERAPY_GANTRY)
                .requires(AcceleratorContent.FODO_QUADRUPOLE_MAGNET)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(BORAX)
                .unlockedBy("fodo", has(AcceleratorContent.FODO_QUADRUPOLE_MAGNET))
                .save(createOut, NucleoLab.id("compat/create/radiotherapy_gantry_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.UNDULATOR_MAGNET_ARRAY, 4)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/undulator_magnet_array_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.SPALLATION_NEUTRON_SOURCE)
                .requires(MegascienceContent.TUNGSTEN_SPALLATION_TARGET)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("tgt", has(MegascienceContent.TUNGSTEN_SPALLATION_TARGET))
                .save(createOut, NucleoLab.id("compat/create/spallation_neutron_source_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.ONION_SOLENOID_COIL, 2)
                .requires(FusionLabContent.TOROIDAL_COIL)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("coil", has(FusionLabContent.TOROIDAL_COIL))
                .save(createOut, NucleoLab.id("compat/create/onion_solenoid_coil_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.FUEL_CASCADE_PUREX_BENCH)
                .requires(AdvancedEngContent.UF6_CYLINDER)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(AdvancedEngContent.TBP_SOLVENT_REAGENT)
                .unlockedBy("uf6", has(AdvancedEngContent.UF6_CYLINDER))
                .save(createOut, NucleoLab.id("compat/create/fuel_cascade_purex_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.CONTAINMENT_SAFETY_CONSOLE)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(AdvancedEngContent.KI_IODIDE_TABLET)
                .unlockedBy("ki", has(AdvancedEngContent.KI_IODIDE_TABLET))
                .save(createOut, NucleoLab.id("compat/create/containment_safety_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.MATERIALS_PIE_HOTCELL)
                .requires(LEAD_GLASS)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(AdvancedEngContent.IRRADIATED_ALLOY_COUPON)
                .unlockedBy("coupon", has(AdvancedEngContent.IRRADIATED_ALLOY_COUPON))
                .save(createOut, NucleoLab.id("compat/create/materials_pie_hotcell_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.GANTRY_STEEL_DRUM, 8)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("concrete", has(CONCRETE))
                .save(createOut, NucleoLab.id("compat/create/gantry_steel_drum_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.CENTRIFUGE_ROTOR_COLUMN, 8)
                .requires(AdvancedEngContent.UF6_CYLINDER)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(LabItemTags.cTag("plates/iron"))
                .unlockedBy("uf6", has(AdvancedEngContent.UF6_CYLINDER))
                .save(createOut, NucleoLab.id("compat/create/centrifuge_rotor_column_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.NUCLEAR_ROCKET_TEST_STAND)
                .requires(FrontierContent.CARBIDE_NTR_FUEL_ROD)
                .requires(FrontierContent.NTR_GRAPHITE_NOZZLE)
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("ntr", has(FrontierContent.CARBIDE_NTR_FUEL_ROD))
                .save(createOut, NucleoLab.id("compat/create/nuclear_rocket_test_stand_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.SPACE_RADIATOR_PANEL, 8)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.ORANGE_DYE)
                .unlockedBy("orange", has(Items.ORANGE_DYE))
                .save(createOut, NucleoLab.id("compat/create/space_radiator_panel_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.CT_HELICAL_GANTRY_ARCH, 12)
                .requires(Items.QUARTZ_BLOCK)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.CYAN_DYE)
                .unlockedBy("quartz", has(Items.QUARTZ_BLOCK))
                .save(createOut, NucleoLab.id("compat/create/ct_helical_gantry_arch_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.PET_LYSO_DETECTOR_RING, 12)
                .requires(DetectorContent.RARE_EARTH_OXIDE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("oxide", has(DetectorContent.RARE_EARTH_OXIDE))
                .save(createOut, NucleoLab.id("compat/create/pet_lyso_detector_ring_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.PET_CT_SCANNER_CONSOLE)
                .requires(MedicineContent.PET_LYSO_DETECTOR_RING)
                .requires(MedicineContent.CT_HELICAL_GANTRY_ARCH)
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("lyso", has(MedicineContent.PET_LYSO_DETECTOR_RING))
                .save(createOut, NucleoLab.id("compat/create/pet_ct_scanner_console_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.BUBBLE_CHAMBER_CONSOLE)
                .requires(NobelContent.BUBBLE_CHAMBER_WINDOW)
                .requires(FrontierContent.LIQUID_HYDROGEN_TANK)
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("win", has(NobelContent.BUBBLE_CHAMBER_WINDOW))
                .save(createOut, NucleoLab.id("compat/create/bubble_chamber_console_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.MOSSBAUER_TOWER_COLUMN, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.PURPLE_DYE)
                .unlockedBy("conc", has(CONCRETE))
                .save(createOut, NucleoLab.id("compat/create/mossbauer_tower_column_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.BLUEPRINT_SCALE_INSPECTOR)
                .requires(Items.SPYGLASS)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(GEIGER)
                .unlockedBy("geiger", has(GEIGER))
                .save(createOut, NucleoLab.id("compat/create/blueprint_scale_inspector_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.PENNING_ELECTRODE_RING, 12)
                .requires(Items.GOLD_INGOT)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("gold", has(Items.GOLD_INGOT))
                .save(createOut, NucleoLab.id("compat/create/penning_electrode_ring_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.ADIABATIC_CRYOSTAT_WALL, 12)
                .requires(LabItemTags.cTag("plates/copper"))
                .requires(Items.BLUE_ICE)
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(createOut, NucleoLab.id("compat/create/adiabatic_cryostat_wall_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.WU_PARITY_CRYOSTAT)
                .requires(QuantumContent.ADIABATIC_CRYOSTAT_WALL)
                .requires(QuantumContent.CMN_CRYO_CRYSTAL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("cmn", has(QuantumContent.CMN_CRYO_CRYSTAL))
                .save(createOut, NucleoLab.id("compat/create/wu_parity_cryostat_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.IRRADIATOR_MAZE_CONCRETE, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("conc", has(CONCRETE))
                .save(createOut, NucleoLab.id("compat/create/irradiator_maze_concrete_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.THERMAL_VAC_CHAMBER_WALL, 12)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.BLUE_ICE)
                .requires(Items.GRAY_DYE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(createOut, NucleoLab.id("compat/create/thermal_vac_chamber_wall_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.RADON_MITIGATION_BENCH)
                .requires(GEIGER)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.GRANITE)
                .unlockedBy("geiger", has(GEIGER))
                .save(createOut, NucleoLab.id("compat/create/radon_mitigation_bench_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.MUON_HODOSCOPE_PLANE, 12)
                .requires(DetectorContent.PURIFIED_STYRENE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("sty", has(DetectorContent.PURIFIED_STYRENE))
                .save(createOut, NucleoLab.id("compat/create/muon_hodoscope_plane_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.CRYO_DISTILLATION_COLUMN, 12)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.BLUE_ICE)
                .requires(Items.LIME_DYE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(createOut, NucleoLab.id("compat/create/cryo_distillation_column_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE)
                .requires(CentennialContent.CRYO_DISTILLATION_COLUMN)
                .requires(CentennialContent.LI6_BREEDER_PEBBLE)
                .requires(LabItemTags.cTag("ingots/brass"))
                .unlockedBy("li6", has(CentennialContent.LI6_BREEDER_PEBBLE))
                .save(createOut, NucleoLab.id("compat/create/tritium_fuel_plant_console_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.OKLO_SANDSTONE_MATRIX, 12)
                .requires(HistoryContent.GABON_URANINITE_CORE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.SANDSTONE)
                .unlockedBy("oklo", has(HistoryContent.GABON_URANINITE_CORE))
                .save(createOut, NucleoLab.id("compat/create/oklo_sandstone_matrix_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.CP1_GRAPHITE_BRICK, 12)
                .requires(GRAPHITE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.DEEPSLATE_BRICKS)
                .unlockedBy("graphite", has(GRAPHITE))
                .save(createOut, NucleoLab.id("compat/create/cp1_graphite_brick_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.AMS_MAGNET_YOKE, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.ORANGE_DYE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/ams_magnet_yoke_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE, 12)
                .requires(PrecisionContent.NI58_SUPERMIRROR_WAFER)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("ni58", has(PrecisionContent.NI58_SUPERMIRROR_WAFER))
                .save(createOut, NucleoLab.id("compat/create/neutron_supermirror_guide_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.UCN_MAGNETIC_TRAP_COIL, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.MAGENTA_DYE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/ucn_magnetic_trap_coil_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.MUON_STORAGE_MAGNET, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/muon_storage_magnet_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.ANTIPROTON_DECELERATOR_RING, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.RED_DYE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/antiproton_decelerator_ring_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.LIGO_VACUUM_BEAM_TUBE, 12)
                .requires(Items.SPYGLASS)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("spy", has(Items.SPYGLASS))
                .save(createOut, NucleoLab.id("compat/create/ligo_vacuum_beam_tube_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.BOREXINO_SCINTILLATOR_DOME, 12)
                .requires(DetectorContent.LSC_VIAL)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("lsc", has(DetectorContent.LSC_VIAL))
                .save(createOut, NucleoLab.id("compat/create/borexino_scintillator_dome_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(BORAX)
                .unlockedBy("borax", has(BORAX))
                .save(createOut, NucleoLab.id("compat/create/cyclotron_self_shield_wall_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.HASTELLOY_SALT_VESSEL, 12)
                .requires(EngFrontierContent.FLIBE_ENRICHED_SALT)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.LIME_DYE)
                .unlockedBy("flibe", has(EngFrontierContent.FLIBE_ENRICHED_SALT))
                .save(createOut, NucleoLab.id("compat/create/hastelloy_salt_vessel_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE, 12)
                .requires(Items.NETHERITE_SCRAP)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.GRAY_DYE)
                .unlockedBy("scrap", has(Items.NETHERITE_SCRAP))
                .save(createOut, NucleoLab.id("compat/create/tungsten_monoblock_tile_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.ENRICHED_GE76_CRYOSTAT, 12)
                .requires(Grand20Content.ENRICHED_GE76_BOULE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("ge76", has(Grand20Content.ENRICHED_GE76_BOULE))
                .save(createOut, NucleoLab.id("compat/create/enriched_ge76_cryostat_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.XENON_HALL_THRUSTER_RING, 12)
                .requires(MegascienceContent.LIQUID_XENON_BOTTLE)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.CYAN_DYE)
                .unlockedBy("xe", has(MegascienceContent.LIQUID_XENON_BOTTLE))
                .save(createOut, NucleoLab.id("compat/create/xenon_hall_thruster_ring_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.SHATTERED_PELLET_GUN_WALL, 12)
                .requires(Items.BLUE_ICE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.WHITE_DYE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(createOut, NucleoLab.id("compat/create/shattered_pellet_gun_wall_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.SUPERCONDUCTING_MRI_BORE, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.WHITE_CONCRETE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/superconducting_mri_bore_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.MICROBEAM_CELL_CHAMBER, 12)
                .requires(Items.GLASS)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIME_DYE)
                .unlockedBy("glass", has(Items.GLASS))
                .save(createOut, NucleoLab.id("compat/create/microbeam_cell_chamber_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.TH229_VUV_CAVITY_WALL, 12)
                .requires(QuantumBioContent.TH229_CAF2_CRYSTAL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.PURPLE_DYE)
                .unlockedBy("th229", has(QuantumBioContent.TH229_CAF2_CRYSTAL))
                .save(createOut, NucleoLab.id("compat/create/th229_vuv_cavity_wall_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.GIRDLER_SULFIDE_COLUMN, 12)
                .requires(Civ22Content.DEUTERATED_WATER_AMPOULE)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.CYAN_DYE)
                .unlockedBy("d2o", has(Civ22Content.DEUTERATED_WATER_AMPOULE))
                .save(createOut, NucleoLab.id("compat/create/girdler_sulfide_column_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.FRC_DIRECT_CONVERTER_RING, 12)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/brass"))
                .requires(Items.EMERALD)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(createOut, NucleoLab.id("compat/create/frc_direct_converter_ring_create"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.MED_DESALINATION_EVAPORATOR, 12)
                .requires(Items.WATER_BUCKET)
                .requires(LabItemTags.cTag("plates/iron"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("water", has(Items.WATER_BUCKET))
                .save(createOut, NucleoLab.id("compat/create/med_desalination_evaporator_create"));

        var ae2Out = out.withConditions(new ModLoadedCondition("ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.SPECTRUM_DATA_CARD)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.PAPER)
                .requires(Items.REDSTONE)
                .unlockedBy("paper", has(Items.PAPER))
                .save(ae2Out, NucleoLab.id("compat/ae2/spectrum_data_card_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.SIPM_SENSOR, 2)
                .requires(LabItemTags.cTag("silicon"))
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COPPER_INGOT)
                .unlockedBy("copper", has(Items.COPPER_INGOT))
                .save(ae2Out, NucleoLab.id("compat/ae2/sipm_sensor_silicon"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.MCA_SPECTROMETER)
                .requires(DetectorContent.MCA_LEAD_CASTLE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("castle", has(DetectorContent.MCA_LEAD_CASTLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/mca_spectrometer_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.GAS_DETECTOR_TEST_BENCH)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(DetectorContent.COAXIAL_SIGNAL_CABLE)
                .requires(Items.COMPARATOR)
                .requires(Items.IRON_BLOCK)
                .unlockedBy("coax", has(DetectorContent.COAXIAL_SIGNAL_CABLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/gas_detector_test_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.HPGE_CRYOSTAT)
                .requires(DetectorContent.MCA_SPECTROMETER)
                .requires(DetectorContent.HPGE_DETECTOR_HEAD)
                .requires(DetectorContent.LN2_DEWAR_TANK)
                .requires(LabItemTags.cTag("gems/fluix"))
                .unlockedBy("hpge", has(DetectorContent.HPGE_DETECTOR_HEAD))
                .save(ae2Out, NucleoLab.id("compat/ae2/hpge_cryostat_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.CHARGE_SENSITIVE_PREAMP, 3)
                .requires(LabItemTags.cTag("silicon"))
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(DetectorContent.COAXIAL_SIGNAL_CABLE)
                .unlockedBy("coax", has(DetectorContent.COAXIAL_SIGNAL_CABLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/charge_sensitive_preamp_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.SEMICONDUCTOR_TEST_BENCH)
                .requires(DetectorContent.CHARGE_SENSITIVE_PREAMP)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .requires(Items.IRON_BLOCK)
                .unlockedBy("cspa", has(DetectorContent.CHARGE_SENSITIVE_PREAMP))
                .save(ae2Out, NucleoLab.id("compat/ae2/semiconductor_test_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.NIM_COINCIDENCE_MODULE, 2)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(DetectorContent.COAXIAL_SIGNAL_CABLE)
                .requires(Items.COMPARATOR)
                .unlockedBy("coax", has(DetectorContent.COAXIAL_SIGNAL_CABLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/nim_coincidence_module_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.RPS_VOTING_CABINET)
                .requires(IcContent.NIM_COINCIDENCE_MODULE)
                .requires(IcContent.IC_SIGNAL_CABLE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.IRON_BLOCK)
                .unlockedBy("nim_coinc", has(IcContent.NIM_COINCIDENCE_MODULE))
                .save(ae2Out, NucleoLab.id("compat/ae2/rps_voting_cabinet_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.CONTROL_ROOM_CONSOLE)
                .requires(IcContent.RPS_VOTING_CABINET)
                .requires(IcContent.AUTO_CRDM_CONTROLLER)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.GLASS_PANE)
                .unlockedBy("rps", has(IcContent.RPS_VOTING_CABINET))
                .save(ae2Out, NucleoLab.id("compat/ae2/control_room_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.SPAD_MICROCELL_WAFER, 4)
                .requires(LabItemTags.cTag("silicon"))
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.REDSTONE)
                .unlockedBy("redstone", has(Items.REDSTONE))
                .save(ae2Out, NucleoLab.id("compat/ae2/spad_microcell_wafer_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.METROLOGY_BENCH)
                .requires(DetectorContent.SEMICONDUCTOR_TEST_BENCH)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("semi_bench", has(DetectorContent.SEMICONDUCTOR_TEST_BENCH))
                .save(ae2Out, NucleoLab.id("compat/ae2/metrology_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.MODERN_SPECTROMETER_BENCH)
                .requires(DetectorContent.MCA_SPECTROMETER)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(DetectorContent.CHARGE_SENSITIVE_PREAMP)
                .unlockedBy("mca", has(DetectorContent.MCA_SPECTROMETER))
                .save(ae2Out, NucleoLab.id("compat/ae2/modern_spectrometer_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.CALIBRATION_CERTIFICATE, 8)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.PAPER)
                .requires(Items.GOLD_NUGGET)
                .unlockedBy("paper", has(Items.PAPER))
                .save(ae2Out, NucleoLab.id("compat/ae2/calibration_certificate_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.ABSOLUTE_ACTIVITY_BENCH)
                .requires(IcContent.NIM_ELECTRONICS_CRATE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(DetectorContent.PMT_TUBE)
                .unlockedBy("nim", has(IcContent.NIM_ELECTRONICS_CRATE))
                .save(ae2Out, NucleoLab.id("compat/ae2/absolute_activity_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.CLINICAL_CALIBRATOR_BENCH)
                .requires(DetectorContent.MCA_SPECTROMETER)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.GOLD_INGOT)
                .unlockedBy("mca", has(DetectorContent.MCA_SPECTROMETER))
                .save(ae2Out, NucleoLab.id("compat/ae2/clinical_calibrator_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.TANDEM_LINAC_INJECTOR)
                .requires(AcceleratorContent.NIOBIUM_SRF_CAVITY)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("nb", has(AcceleratorContent.NIOBIUM_SRF_CAVITY))
                .save(ae2Out, NucleoLab.id("compat/ae2/tandem_linac_injector_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.RING_ACCELERATOR_CONSOLE)
                .requires(AcceleratorContent.FODO_QUADRUPOLE_MAGNET)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("fodo", has(AcceleratorContent.FODO_QUADRUPOLE_MAGNET))
                .save(ae2Out, NucleoLab.id("compat/ae2/ring_accelerator_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.ISOTOPE_TARGET_STATION)
                .requires(AcceleratorContent.IRRADIATED_TARGET_CAPSULE)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.WATER_BUCKET)
                .unlockedBy("cap", has(AcceleratorContent.IRRADIATED_TARGET_CAPSULE))
                .save(ae2Out, NucleoLab.id("compat/ae2/isotope_target_station_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.SYNCHROTRON_LIGHT_SOURCE)
                .requires(MegascienceContent.UNDULATOR_MAGNET_ARRAY)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.DIAMOND)
                .unlockedBy("und", has(MegascienceContent.UNDULATOR_MAGNET_ARRAY))
                .save(ae2Out, NucleoLab.id("compat/ae2/synchrotron_light_source_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.DEEP_UNDERGROUND_LAB)
                .requires(MegascienceContent.LIQUID_XENON_BOTTLE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(DetectorContent.LSC_VIAL)
                .unlockedBy("xe", has(MegascienceContent.LIQUID_XENON_BOTTLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/deep_underground_lab_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.COSMIC_RIB_OBSERVATORY)
                .requires(MegascienceContent.LHAASO_SCINTILLATOR_TILE)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(MegascienceContent.CALCIUM48_ION_CAPSULE)
                .unlockedBy("tile", has(MegascienceContent.LHAASO_SCINTILLATOR_TILE))
                .save(ae2Out, NucleoLab.id("compat/ae2/cosmic_rib_observatory_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.NUCLEAR_FORENSICS_BENCH)
                .requires(AdvancedEngContent.FORENSIC_SEIZED_SAMPLE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(DetectorContent.MCA_SPECTROMETER)
                .unlockedBy("seized", has(AdvancedEngContent.FORENSIC_SEIZED_SAMPLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/nuclear_forensics_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.DATING_ASTROPHYSICS_LAB)
                .requires(AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(SampleContent.ANALYZER)
                .unlockedBy("fossil", has(AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN))
                .save(ae2Out, NucleoLab.id("compat/ae2/dating_astrophysics_lab_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.TMR_RADHARD_CHIP, 4)
                .requires(LabItemTags.cTag("silicon"))
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.GOLD_INGOT)
                .unlockedBy("gold", has(Items.GOLD_INGOT))
                .save(ae2Out, NucleoLab.id("compat/ae2/tmr_radhard_chip_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.ISOTOPIC_SURVEY_SCANNER)
                .requires(GEIGER)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPASS)
                .unlockedBy("geiger", has(GEIGER))
                .save(ae2Out, NucleoLab.id("compat/ae2/isotopic_survey_scanner_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.ADS_TRANSMUTATION_CONSOLE)
                .requires(FrontierContent.MINOR_ACTINIDE_TARGET)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(FrontierContent.SRF_CRYOMODULE_BLOCK)
                .unlockedBy("ma", has(FrontierContent.MINOR_ACTINIDE_TARGET))
                .save(ae2Out, NucleoLab.id("compat/ae2/ads_transmutation_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.NUCLEAR_QUIZ_TERMINAL)
                .requires(GuideContent.NOTEBOOK)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPARATOR)
                .unlockedBy("book", has(GuideContent.NOTEBOOK))
                .save(ae2Out, NucleoLab.id("compat/ae2/nuclear_quiz_terminal_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.KILOPOWER_SPACE_REACTOR)
                .requires(FrontierContent.CARBIDE_NTR_FUEL_ROD)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(FrontierContent.SPACE_RADIATOR_PANEL)
                .unlockedBy("rad", has(FrontierContent.SPACE_RADIATOR_PANEL))
                .save(ae2Out, NucleoLab.id("compat/ae2/kilopower_space_reactor_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.PET_CT_SCANNER_CONSOLE)
                .requires(MedicineContent.PET_LYSO_DETECTOR_RING)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("lyso", has(MedicineContent.PET_LYSO_DETECTOR_RING))
                .save(ae2Out, NucleoLab.id("compat/ae2/pet_ct_scanner_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.NEUTRON_CROSS_SECTION_BENCH)
                .requires(IcContent.NEUTRON_DETECTOR_BENCH)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(GRAPHITE)
                .unlockedBy("graphite", has(GRAPHITE))
                .save(ae2Out, NucleoLab.id("compat/ae2/neutron_cross_section_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.EMERGENCY_DRILL_CONSOLE)
                .requires(IcContent.CONTROL_ROOM_CONSOLE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.REDSTONE_LAMP)
                .unlockedBy("cr", has(IcContent.CONTROL_ROOM_CONSOLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/emergency_drill_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.SOLAR_NEUTRINO_OBSERVATORY)
                .requires(NobelContent.HEAVY_WATER_D2O_DRUM)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(FrontierContent.PMT_ARRAY_WALL)
                .unlockedBy("d2o", has(NobelContent.HEAVY_WATER_D2O_DRUM))
                .save(ae2Out, NucleoLab.id("compat/ae2/solar_neutrino_observatory_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.MOSSBAUER_GRAVITY_TOWER)
                .requires(NobelContent.CO57_MOSSBAUER_FOIL)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(NobelContent.MOSSBAUER_TOWER_COLUMN)
                .unlockedBy("co57", has(NobelContent.CO57_MOSSBAUER_FOIL))
                .save(ae2Out, NucleoLab.id("compat/ae2/mossbauer_gravity_tower_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.BLUEPRINT_SCALE_INSPECTOR)
                .requires(Items.SPYGLASS)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPASS)
                .unlockedBy("spy", has(Items.SPYGLASS))
                .save(ae2Out, NucleoLab.id("compat/ae2/blueprint_scale_inspector_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.BINDING_ENERGY_BENCH)
                .requires(SampleContent.ANALYZER)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.IRON_BLOCK)
                .unlockedBy("iron", has(Items.IRON_BLOCK))
                .save(ae2Out, NucleoLab.id("compat/ae2/binding_energy_bench_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.PENNING_TRAP_SPECTROMETER)
                .requires(QuantumContent.PENNING_ELECTRODE_RING)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(FrontierContent.SOLENOID_CRYOSTAT_RING)
                .unlockedBy("penning", has(QuantumContent.PENNING_ELECTRODE_RING))
                .save(ae2Out, NucleoLab.id("compat/ae2/penning_trap_spectrometer_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.NUCLEAR_EMERGENCY_KIT, 3)
                .requires(AdvancedEngContent.KI_IODIDE_TABLET)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.GOLDEN_APPLE)
                .unlockedBy("ki", has(AdvancedEngContent.KI_IODIDE_TABLET))
                .save(ae2Out, NucleoLab.id("compat/ae2/nuclear_emergency_kit_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.INDUSTRIAL_IRRADIATOR_CONSOLE)
                .requires(IRRADIATOR)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(AppliedContent.IRRADIATOR_MAZE_CONCRETE)
                .unlockedBy("maze", has(AppliedContent.IRRADIATOR_MAZE_CONCRETE))
                .save(ae2Out, NucleoLab.id("compat/ae2/industrial_irradiator_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.SPACE_RTG_BAY_CONSOLE)
                .requires(AppliedContent.GPHS_PU238_MODULE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(AppliedContent.THERMAL_VAC_CHAMBER_WALL)
                .unlockedBy("gphs", has(AppliedContent.GPHS_PU238_MODULE))
                .save(ae2Out, NucleoLab.id("compat/ae2/space_rtg_bay_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.GAMMA_RADIOGRAPHY_CAMERA)
                .requires(GAMMA)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.SPYGLASS)
                .unlockedBy("gamma", has(GAMMA))
                .save(ae2Out, NucleoLab.id("compat/ae2/gamma_radiography_camera_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.MUOGRAPHY_SCANNER_CONSOLE)
                .requires(CentennialContent.MUON_HODOSCOPE_PLANE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("plane", has(CentennialContent.MUON_HODOSCOPE_PLANE))
                .save(ae2Out, NucleoLab.id("compat/ae2/muography_scanner_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.MUON_POCKET_SCANNER)
                .requires(DetectorContent.PURIFIED_STYRENE)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPASS)
                .unlockedBy("sty", has(DetectorContent.PURIFIED_STYRENE))
                .save(ae2Out, NucleoLab.id("compat/ae2/muon_pocket_scanner_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.TRITIUM_FUEL_PLANT_CONSOLE)
                .requires(CentennialContent.CRYO_DISTILLATION_COLUMN)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(CentennialContent.LI6_BREEDER_PEBBLE)
                .unlockedBy("li6", has(CentennialContent.LI6_BREEDER_PEBBLE))
                .save(ae2Out, NucleoLab.id("compat/ae2/tritium_fuel_plant_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.OKLO_REACTOR_CONSOLE)
                .requires(HistoryContent.OKLO_SANDSTONE_MATRIX)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.WATER_BUCKET)
                .unlockedBy("oklo", has(HistoryContent.OKLO_SANDSTONE_MATRIX))
                .save(ae2Out, NucleoLab.id("compat/ae2/oklo_natural_reactor_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.CP1_PILE_CONSOLE)
                .requires(HistoryContent.CP1_GRAPHITE_BRICK)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.IRON_AXE)
                .unlockedBy("cp1", has(HistoryContent.CP1_GRAPHITE_BRICK))
                .save(ae2Out, NucleoLab.id("compat/ae2/cp1_historic_pile_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.AMS_SPECTROMETER_CONSOLE)
                .requires(HistoryContent.AMS_MAGNET_YOKE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("ams", has(HistoryContent.AMS_MAGNET_YOKE))
                .save(ae2Out, NucleoLab.id("compat/ae2/ams_spectrometer_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.NEUTRON_DIFFRACTOMETER_CONSOLE)
                .requires(PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("guide", has(PrecisionContent.NEUTRON_SUPERMIRROR_GUIDE))
                .save(ae2Out, NucleoLab.id("compat/ae2/neutron_diffractometer_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.UCN_LIFETIME_BOTTLE_CONSOLE)
                .requires(PrecisionContent.UCN_MAGNETIC_TRAP_COIL)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.CLOCK)
                .unlockedBy("ucn", has(PrecisionContent.UCN_MAGNETIC_TRAP_COIL))
                .save(ae2Out, NucleoLab.id("compat/ae2/ucn_lifetime_bottle_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.MUON_G2_RING_CONSOLE)
                .requires(PrecisionContent.MUON_STORAGE_MAGNET)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.CLOCK)
                .unlockedBy("g2", has(PrecisionContent.MUON_STORAGE_MAGNET))
                .save(ae2Out, NucleoLab.id("compat/ae2/muon_g2_ring_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.ANTIMATTER_TRAP_CONSOLE)
                .requires(CosmosContent.ANTIPROTON_DECELERATOR_RING)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("ad", has(CosmosContent.ANTIPROTON_DECELERATOR_RING))
                .save(ae2Out, NucleoLab.id("compat/ae2/antimatter_trap_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.GW_KILONOVA_CONSOLE)
                .requires(CosmosContent.LIGO_VACUUM_BEAM_TUBE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("ligo", has(CosmosContent.LIGO_VACUUM_BEAM_TUBE))
                .save(ae2Out, NucleoLab.id("compat/ae2/gw_kilonova_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.SOLAR_CORE_CONSOLE)
                .requires(CosmosContent.BOREXINO_SCINTILLATOR_DOME)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.GLOWSTONE)
                .unlockedBy("dome", has(CosmosContent.BOREXINO_SCINTILLATOR_DOME))
                .save(ae2Out, NucleoLab.id("compat/ae2/solar_core_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.MEDICAL_CYCLOTRON_CONSOLE)
                .requires(EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("shield", has(EngFrontierContent.CYCLOTRON_SELF_SHIELD_WALL))
                .save(ae2Out, NucleoLab.id("compat/ae2/medical_cyclotron_vault_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.MSR_CHEMISTRY_CONSOLE)
                .requires(EngFrontierContent.HASTELLOY_SALT_VESSEL)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(EngFrontierContent.FLIBE_ENRICHED_SALT)
                .unlockedBy("hastelloy", has(EngFrontierContent.HASTELLOY_SALT_VESSEL))
                .save(ae2Out, NucleoLab.id("compat/ae2/msr_chemistry_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.DIVERTOR_PLASMA_CONSOLE)
                .requires(EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPARATOR)
                .unlockedBy("tungsten", has(EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE))
                .save(ae2Out, NucleoLab.id("compat/ae2/divertor_plasma_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.DOUBLE_BETA_CONSOLE)
                .requires(Grand20Content.ENRICHED_GE76_CRYOSTAT)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("ge76", has(Grand20Content.ENRICHED_GE76_CRYOSTAT))
                .save(ae2Out, NucleoLab.id("compat/ae2/double_beta_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.NEP_THRUSTER_CONSOLE)
                .requires(Grand20Content.XENON_HALL_THRUSTER_RING)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("hall", has(Grand20Content.XENON_HALL_THRUSTER_RING))
                .save(ae2Out, NucleoLab.id("compat/ae2/nep_thruster_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.DISRUPTION_SPI_CONSOLE)
                .requires(Grand20Content.SHATTERED_PELLET_GUN_WALL)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPARATOR)
                .unlockedBy("spi", has(Grand20Content.SHATTERED_PELLET_GUN_WALL))
                .save(ae2Out, NucleoLab.id("compat/ae2/disruption_spi_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.MRI_NMR_CONSOLE)
                .requires(QuantumBioContent.SUPERCONDUCTING_MRI_BORE)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("mri", has(QuantumBioContent.SUPERCONDUCTING_MRI_BORE))
                .save(ae2Out, NucleoLab.id("compat/ae2/mri_nmr_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.RADIOBIOLOGY_LAB_CONSOLE)
                .requires(QuantumBioContent.MICROBEAM_CELL_CHAMBER)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPARATOR)
                .unlockedBy("bio", has(QuantumBioContent.MICROBEAM_CELL_CHAMBER))
                .save(ae2Out, NucleoLab.id("compat/ae2/radiobiology_lab_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.NUCLEAR_CLOCK_CONSOLE)
                .requires(QuantumBioContent.TH229_VUV_CAVITY_WALL)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.CLOCK)
                .unlockedBy("clk", has(QuantumBioContent.TH229_VUV_CAVITY_WALL))
                .save(ae2Out, NucleoLab.id("compat/ae2/nuclear_clock_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.HEAVY_WATER_TOWER_CONSOLE)
                .requires(Civ22Content.GIRDLER_SULFIDE_COLUMN)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.COMPARATOR)
                .unlockedBy("gs", has(Civ22Content.GIRDLER_SULFIDE_COLUMN))
                .save(ae2Out, NucleoLab.id("compat/ae2/heavy_water_tower_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.ANEUTRONIC_FRC_CONSOLE)
                .requires(Civ22Content.FRC_DIRECT_CONVERTER_RING)
                .requires(LabItemTags.cTag("gems/fluix"))
                .requires(Items.EMERALD)
                .unlockedBy("frc", has(Civ22Content.FRC_DIRECT_CONVERTER_RING))
                .save(ae2Out, NucleoLab.id("compat/ae2/aneutronic_frc_console_ae2"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.NUCLEAR_COGENERATION_CONSOLE)
                .requires(Civ22Content.MED_DESALINATION_EVAPORATOR)
                .requires(LabItemTags.cTag("gems/certus_quartz"))
                .requires(Items.COMPARATOR)
                .unlockedBy("med", has(Civ22Content.MED_DESALINATION_EVAPORATOR))
                .save(ae2Out, NucleoLab.id("compat/ae2/nuclear_cogeneration_console_ae2"));

        var tconOut = out.withConditions(new ModLoadedCondition("tconstruct"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.HERMETIC_WINDOW_SEAL, 4)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.GLASS_PANE)
                .requires(Items.IRON_INGOT)
                .unlockedBy("glass", has(Items.GLASS_PANE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/hermetic_window_seal_solder"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.PURIFIED_HALIDE_SALT, 6)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(LabItemTags.cTag("gems/quartz"))
                .requires(Items.CLAY_BALL)
                .requires(Items.GLOWSTONE_DUST)
                .unlockedBy("quartz", has(Items.QUARTZ))
                .save(tconOut, NucleoLab.id("compat/tconstruct/purified_halide_salt_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.CERAMIC_FEEDTHROUGH, 6)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.CLAY_BALL)
                .requires(Items.QUARTZ)
                .unlockedBy("quartz", has(Items.QUARTZ))
                .save(tconOut, NucleoLab.id("compat/tconstruct/ceramic_feedthrough_seal"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.GUARD_RING_ASSEMBLY, 4)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(DetectorContent.CERAMIC_FEEDTHROUGH)
                .requires(Items.GOLD_NUGGET)
                .unlockedBy("ceramic", has(DetectorContent.CERAMIC_FEEDTHROUGH))
                .save(tconOut, NucleoLab.id("compat/tconstruct/guard_ring_tinkers"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.N_TYPE_SILICON_WAFER, 6)
                .requires(LabItemTags.cTag("gems/quartz"))
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.SAND)
                .unlockedBy("quartz", has(Items.QUARTZ))
                .save(tconOut, NucleoLab.id("compat/tconstruct/n_type_silicon_wafer_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, DetectorContent.GOLD_EVAPORATION_TARGET, 6)
                .requires(Items.GOLD_INGOT)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .unlockedBy("gold", has(Items.GOLD_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/gold_evaporation_target_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.FISSION_CHAMBER_PROBE, 2)
                .requires(DetectorContent.POLISHED_METAL_CYLINDER)
                .requires(URANINITE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(DetectorContent.CERAMIC_FEEDTHROUGH)
                .unlockedBy("uraninite", has(URANINITE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/fission_chamber_probe_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, IcContent.IC_SIGNAL_CABLE, 1)
                .requires(DetectorContent.COAXIAL_SIGNAL_CABLE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.REDSTONE)
                .unlockedBy("coax", has(DetectorContent.COAXIAL_SIGNAL_CABLE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/ic_signal_cable_shielded"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.RAW_GE_6N_INGOT, 4)
                .requires(DetectorContent.RARE_EARTH_OXIDE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.COAL)
                .unlockedBy("oxide", has(DetectorContent.RARE_EARTH_OXIDE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/raw_ge_6n_ingot_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedContent.DYNODE_CHAIN_ASSEMBLY, 4)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.GOLD_NUGGET)
                .requires(Items.COPPER_INGOT)
                .unlockedBy("copper", has(Items.COPPER_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/dynode_chain_assembly_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.DOSIMETRY_PRIMARY_STANDARD)
                .requires(DetectorContent.GUARD_RING_ASSEMBLY)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.WATER_BUCKET)
                .requires(Items.COMPARATOR)
                .unlockedBy("guard", has(DetectorContent.GUARD_RING_ASSEMBLY))
                .save(tconOut, NucleoLab.id("compat/tconstruct/dosimetry_primary_standard_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MetrologyContent.CADMIUM_FOIL_COVER, 4)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(BORAX)
                .requires(Items.IRON_NUGGET)
                .unlockedBy("borax", has(BORAX))
                .save(tconOut, NucleoLab.id("compat/tconstruct/cadmium_foil_cover_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.NIOBIUM_SRF_CAVITY, 4)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.BLUE_ICE)
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/niobium_srf_cavity_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AcceleratorContent.BEAM_DUMP_SHIELD, 4)
                .requires(LEAD)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(CONCRETE)
                .unlockedBy("lead", has(LEAD))
                .save(tconOut, NucleoLab.id("compat/tconstruct/beam_dump_shield_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.TUNGSTEN_SPALLATION_TARGET, 2)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.IRON_BLOCK)
                .requires(Items.WATER_BUCKET)
                .unlockedBy("iron", has(Items.IRON_BLOCK))
                .save(tconOut, NucleoLab.id("compat/tconstruct/tungsten_spallation_target_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MegascienceContent.ONION_COLLIDER_HALL)
                .requires(MegascienceContent.ONION_SOLENOID_COIL)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(ColliderContent.DETECTOR)
                .unlockedBy("sol", has(MegascienceContent.ONION_SOLENOID_COIL))
                .save(tconOut, NucleoLab.id("compat/tconstruct/onion_collider_hall_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.IRRADIATED_ALLOY_COUPON, 6)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.QUARTZ)
                .requires(Items.IRON_INGOT)
                .unlockedBy("iron", has(Items.IRON_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/irradiated_alloy_coupon_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AdvancedEngContent.AEROSPACE_NDT_BENCH)
                .requires(AdvancedEngContent.TMR_RADHARD_CHIP)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(IcContent.NEUTRON_DETECTOR_BENCH)
                .unlockedBy("tmr", has(AdvancedEngContent.TMR_RADHARD_CHIP))
                .save(tconOut, NucleoLab.id("compat/tconstruct/aerospace_ndt_bench_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.CONTAINMENT_CONCRETE_DOME, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.IRON_BARS)
                .unlockedBy("concrete", has(CONCRETE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/containment_concrete_dome_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.CORE_CATCHER_CRUCIBLE, 8)
                .requires(Items.OBSIDIAN)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(CONCRETE)
                .unlockedBy("obsidian", has(Items.OBSIDIAN))
                .save(tconOut, NucleoLab.id("compat/tconstruct/core_catcher_crucible_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.NTR_GRAPHITE_NOZZLE, 8)
                .requires(GRAPHITE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.IRON_BLOCK)
                .unlockedBy("graphite", has(GRAPHITE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/ntr_graphite_nozzle_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, FrontierContent.CARBIDE_NTR_FUEL_ROD, 4)
                .requires(FuelContent.PELLET)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(GRAPHITE)
                .unlockedBy("pellet", has(FuelContent.PELLET))
                .save(tconOut, NucleoLab.id("compat/tconstruct/carbide_ntr_fuel_rod_smeltery"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.PET_LYSO_DETECTOR_RING, 12)
                .requires(DetectorContent.RARE_EARTH_OXIDE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.LIGHT_BLUE_DYE)
                .unlockedBy("oxide", has(DetectorContent.RARE_EARTH_OXIDE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/pet_lyso_detector_ring_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, MedicineContent.AC225_TAT_VIAL, 4)
                .requires(ALPHA)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("alpha", has(ALPHA))
                .save(tconOut, NucleoLab.id("compat/tconstruct/ac225_tat_vial_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.CO57_MOSSBAUER_FOIL, 4)
                .requires(GAMMA)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.IRON_NUGGET)
                .unlockedBy("gamma", has(GAMMA))
                .save(tconOut, NucleoLab.id("compat/tconstruct/co57_mossbauer_foil_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, NobelContent.MOSSBAUER_TOWER_COLUMN, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.PURPLE_DYE)
                .unlockedBy("conc", has(CONCRETE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/mossbauer_tower_column_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.PENNING_ELECTRODE_RING, 12)
                .requires(Items.GOLD_INGOT)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("gold", has(Items.GOLD_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/penning_electrode_ring_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumContent.CMN_CRYO_CRYSTAL, 4)
                .requires(DetectorContent.RARE_EARTH_OXIDE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("oxide", has(DetectorContent.RARE_EARTH_OXIDE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/cmn_cryo_crystal_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.GPHS_PU238_MODULE, 4)
                .requires(RTG)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(GRAPHITE)
                .unlockedBy("rtg", has(RTG))
                .save(tconOut, NucleoLab.id("compat/tconstruct/gphs_pu238_module_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, AppliedContent.IRRADIATOR_MAZE_CONCRETE, 12)
                .requires(CONCRETE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.YELLOW_DYE)
                .unlockedBy("conc", has(CONCRETE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/irradiator_maze_concrete_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.LI6_BREEDER_PEBBLE, 8)
                .requires(BORAX)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.QUARTZ)
                .unlockedBy("borax", has(BORAX))
                .save(tconOut, NucleoLab.id("compat/tconstruct/li6_breeder_pebble_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CentennialContent.CRYO_DISTILLATION_COLUMN, 12)
                .requires(Items.BLUE_ICE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.LIME_DYE)
                .unlockedBy("ice", has(Items.BLUE_ICE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/cryo_distillation_column_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.OKLO_GEOCHRON_HAMMER)
                .requires(Items.SANDSTONE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.COMPASS)
                .unlockedBy("sandstone", has(Items.SANDSTONE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/oklo_geochron_hammer_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, HistoryContent.GABON_URANINITE_CORE, 4)
                .requires(URANINITE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.CLAY_BALL)
                .unlockedBy("uraninite", has(URANINITE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/gabon_uraninite_core_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.NI58_SUPERMIRROR_WAFER, 8)
                .requires(Items.IRON_INGOT)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.CYAN_DYE)
                .unlockedBy("iron", has(Items.IRON_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/ni58_supermirror_wafer_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, PrecisionContent.NEUTRON_SPIN_COMPASS)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.COMPASS)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(tconOut, NucleoLab.id("compat/tconstruct/neutron_spin_compass_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.RPROCESS_KILONOVA_INGOT, 4)
                .requires(Items.GOLD_INGOT)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("gold", has(Items.GOLD_INGOT))
                .save(tconOut, NucleoLab.id("compat/tconstruct/rprocess_kilonova_ingot_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CosmosContent.ANTIMATTER_CONTAINMENT_FLASK)
                .requires(ParticleContent.COIL)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("coil", has(ParticleContent.COIL))
                .save(tconOut, NucleoLab.id("compat/tconstruct/antimatter_containment_flask_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.FLIBE_ENRICHED_SALT, 8)
                .requires(BORAX)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.LIME_DYE)
                .unlockedBy("borax", has(BORAX))
                .save(tconOut, NucleoLab.id("compat/tconstruct/flibe_enriched_salt_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, EngFrontierContent.RAD_DOSIMETER_WATCH)
                .requires(DOSIMETER)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.CLOCK)
                .unlockedBy("dos", has(DOSIMETER))
                .save(tconOut, NucleoLab.id("compat/tconstruct/rad_dosimeter_watch_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.ENRICHED_GE76_BOULE, 4)
                .requires(DetectorContent.HPGE_DETECTOR_HEAD)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.QUARTZ)
                .unlockedBy("hpge", has(DetectorContent.HPGE_DETECTOR_HEAD))
                .save(tconOut, NucleoLab.id("compat/tconstruct/enriched_ge76_boule_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Grand20Content.RADIATION_SURVEY_TABLET)
                .requires(GEIGER)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.AMETHYST_SHARD)
                .unlockedBy("geiger", has(GEIGER))
                .save(tconOut, NucleoLab.id("compat/tconstruct/radiation_survey_tablet_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.TH229_CAF2_CRYSTAL, 4)
                .requires(Items.AMETHYST_SHARD)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.QUARTZ)
                .unlockedBy("amethyst", has(Items.AMETHYST_SHARD))
                .save(tconOut, NucleoLab.id("compat/tconstruct/th229_caf2_crystal_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, QuantumBioContent.GAUSS_MAGNETOMETER_WAND)
                .requires(QuantumBioContent.SUPERCONDUCTING_MRI_BORE)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.COMPASS)
                .unlockedBy("mri", has(QuantumBioContent.SUPERCONDUCTING_MRI_BORE))
                .save(tconOut, NucleoLab.id("compat/tconstruct/gauss_magnetometer_wand_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.DEUTERATED_WATER_AMPOULE, 4)
                .requires(Items.WATER_BUCKET)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.BLUE_ICE)
                .unlockedBy("water", has(Items.WATER_BUCKET))
                .save(tconOut, NucleoLab.id("compat/tconstruct/deuterated_water_ampoule_alloy"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Civ22Content.TRITIUM_WATER_TESTER)
                .requires(Civ22Content.MED_DESALINATION_EVAPORATOR)
                .requires(LabItemTags.cTag("ingots/amethyst_bronze"))
                .requires(Items.GLASS_BOTTLE)
                .unlockedBy("med", has(Civ22Content.MED_DESALINATION_EVAPORATOR))
                .save(tconOut, NucleoLab.id("compat/tconstruct/tritium_water_tester_alloy"));
    }

    private static void sample(RecipeOutput out, String id, ItemLike source, ItemLike token) {
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, SampleContent.sample(id))
                .requires(source).requires(token).requires(Items.GLASS_BOTTLE)
                .unlockedBy("source", has(source)).save(out, NucleoLab.id("sample_" + id));
    }

    // Keep dimension-specific recipes. Overworld alternatives use local processing
    // and rare finds, so end-game equipment still requires an industrial supply chain.
    private static void overworld(RecipeOutput out) {
        var rare = com.nucleolab.field.Field.RARE;
        var clad = com.nucleolab.field.Field.CLAD;
        var hafnium = com.nucleolab.field.Field.HAF;
        var magnet = com.nucleolab.field.Field.MAGNET;
        var core = com.nucleolab.field.Field.CORE;
        // A master mason sells quartz blocks. Cutting loses one of four crystals.
        local(out, Items.QUARTZ, 3, Items.QUARTZ_BLOCK);
        local(out, com.nucleolab.field.Field.DEMO, 1, magnet, magnet, com.nucleolab.field.Field.LI6,
                core, clad, FusionLabContent.HTS_COIL, Items.DIAMOND_BLOCK);
        local(out, com.nucleolab.oncology.Clinic.FLASH, 1, AcceleratorContent.RADIOTHERAPY_GANTRY,
                core, magnet, Items.DIAMOND_BLOCK, Items.REPEATER, Items.LIGHTNING_ROD, Items.QUARTZ_BLOCK);
        local(out, com.nucleolab.field.Field.HYDRO, 1, Items.BREWING_STAND, Items.CAULDRON, hafnium,
                magnet, PlantContent.COOLANT_HEATER);
        local(out, PlantContent.COOLANT_HEATER, 1, LEAD, Items.BLAST_FURNACE, Items.COPPER_BLOCK);
        local(out, PlantContent.PRESSURIZER, 1, PlantContent.VESSEL_HULL, PlantContent.COOLANT_HEATER, Items.GLASS);
        local(out, PlantContent.FUEL_THORIUM_SALT, 4, URANINITE, BORAX, com.nucleolab.field.Field.LI7);
        local(out, DetectorContent.CERIUM_DOPANT, 4, rare, Items.LAPIS_LAZULI, Items.QUARTZ);
        local(out, FusionContent.HELIUM3, 2, Items.GLASS_BOTTLE, FusionContent.DEUTERIUM, Items.CYAN_DYE);
        local(out, FusionLabContent.TUNGSTEN_DIVERTOR, 4, hafnium, Items.IRON_BLOCK, Items.DEEPSLATE_BRICKS);
        local(out, FusionLabContent.HOHLRAUM_PEDESTAL, 1, Items.GOLD_BLOCK, Items.IRON_BARS, Items.LIGHTNING_ROD);
        local(out, com.nucleolab.fusionlab.FusionAuxiliary.Port.EB.block, 1,
                Items.COPPER_BLOCK, Items.REPEATER, Items.IRON_INGOT, DetectorContent.TUNGSTEN_ANODE_WIRE);
        local(out, FrontierContent.CARBIDE_NTR_FUEL_ROD, 2, FuelContent.PELLET, GRAPHITE, clad);
        local(out, FrontierContent.MINOR_ACTINIDE_TARGET, 2, URANINITE, LEAD, rare, Items.IRON_NUGGET);
        local(out, AppliedContent.GPHS_PU238_MODULE, 2, RTG, GRAPHITE, clad);
        local(out, CosmosContent.RPROCESS_KILONOVA_INGOT, 2, Items.GOLD_INGOT, hafnium, Items.AMETHYST_SHARD);
        local(out, EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE, 8, hafnium, Items.IRON_BLOCK, Items.GRAY_DYE, Items.GRAY_DYE);
        local(out, AdvancedEngContent.RECYCLED_MOX_PELLET, 2, FuelContent.PELLET, FuelContent.DEPLETED, Items.IRON_NUGGET);
        for (String isotope : java.util.List.of("at211", "co60", "ni56")) {
            ItemLike target = switch (isotope) {
                case "at211" -> LEAD;
                case "co60" -> ParticleContent.CO59;
                default -> Items.IRON_BLOCK;
            };
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, SampleContent.sample(isotope))
                    .requires(target).requires(rare).requires(Items.GLASS_BOTTLE)
                    .unlockedBy("source", has(target)).save(out, NucleoLab.id("overworld/sample_" + isotope));
        }
    }

    private static void local(RecipeOutput out, ItemLike product, int count, ItemLike... ingredients) {
        String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(product.asItem()).getPath();
        var recipe = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, product, count);
        for (var item : ingredients) recipe.requires(item);
        recipe.unlockedBy("material", has(ingredients[0])).save(out, NucleoLab.id("overworld/" + id));
    }

    private static void climate(RecipeOutput out){
        var copper=Items.COPPER_INGOT;
        var iron=Items.IRON_INGOT;
        var signal=Items.REDSTONE;
        var lens=Items.GLASS;
        var carbon=com.nucleolab.climate.ClimateContent.GRAPHITE;
        mix(out,PODIUM.block,1,Items.LECTERN,copper,Items.BOOK);
        mix(out,TRACK.block,1,Items.SNOW_BLOCK,lens,Items.BLACK_DYE,copper);
        mix(out,METER.block,1,iron,copper,signal,Items.LEVER);
        mix(out,BOARD.block,1,Items.BLACK_DYE,Items.BOOK,Items.OAK_PLANKS);
        mix(out,BOILER.block,1,Items.FURNACE,Items.BRICKS,copper);
        mix(out,GENERATOR.block,1,Items.FURNACE,iron,copper,signal);
        mix(out,OBSERVER.block,1,Items.CLOCK,copper,lens,lens,signal);
        mix(out,FURNACE.block,1,Items.BLAST_FURNACE,copper,copper,signal,iron);
        mix(out,KILN.block,1,Items.BLAST_FURNACE,Items.BRICKS,Items.QUARTZ,copper,signal);
        mix(out,com.nucleolab.climate.ClimateContent.Kind.GRID.block,1,iron,iron,copper,copper,signal,Items.REPEATER);
        mix(out,DAC.block,1,carbon,carbon,Items.HONEYCOMB,Items.BUCKET,lens,copper,signal);
        mix(out,com.nucleolab.climate.ClimateContent.SCANNER,1,copper,Items.PAPER,signal,lens);
        mix(out,com.nucleolab.climate.ClimateContent.COMPASS,1,Items.COMPASS,copper,Items.AMETHYST_SHARD);
        mix(out,com.nucleolab.climate.ClimateContent.PLAN,1,Items.PAPER,Items.BLUE_DYE,copper);
        graphite(out,GRAPHITE,2,Items.CLAY_BALL);
        graphite(out,PlantContent.FUEL_TRISO,6,FuelContent.PELLET,Items.CLAY_BALL);
        graphite(out,PlantContent.MOD_GRAPHITE,4,iron);
        graphite(out,DetectorContent.GRAPHITE_CATHODE_SHELL,3,copper);
        graphite(out,QuantumContent.PENNING_ELECTRODE_RING,3,Items.GOLD_NUGGET);
    }

    private static void graphite(RecipeOutput out,ItemLike result,int count,ItemLike... other){
        var g=com.nucleolab.climate.ClimateContent.GRAPHITE;
        var b=ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,result,count).requires(g);
        for(var part:other)b.requires(part);
        b.unlockedBy("carbon",has(g)).save(out,NucleoLab.id("purified/"+net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(result.asItem()).getPath()));
    }

    private static void field(RecipeOutput out){
        mix(out,com.nucleolab.field.Field.PROBE,1,Items.COPPER_INGOT,Items.AMETHYST_SHARD,Items.COMPASS,Items.REDSTONE);
        mix(out,com.nucleolab.field.Field.RIG,1,com.nucleolab.field.Field.PROBE,Items.IRON_INGOT,Items.TRIPWIRE_HOOK,Items.SPYGLASS);
        mix(out,com.nucleolab.field.Field.TOWER,1,Items.BREWING_STAND,Items.COPPER_BLOCK,Items.HOPPER,Items.GLASS,Items.REDSTONE);
        mix(out,com.nucleolab.field.Field.INJECT,1,Items.BUCKET,Items.COPPER_INGOT,Items.PISTON,Items.GLASS);
        mix(out,com.nucleolab.field.Field.ISL,1,com.nucleolab.field.Field.INJECT,Items.HOPPER,Items.REDSTONE,Items.IRON_INGOT);
        mix(out,com.nucleolab.field.Field.PGNA,1,Items.HOPPER,com.nucleolab.field.Field.RARE,Items.DISPENSER,Items.COMPARATOR,com.nucleolab.field.Field.PROBE);
        mix(out,com.nucleolab.field.Field.MAGNET,4,Items.IRON_INGOT,Items.COPPER_INGOT,Items.REDSTONE,Items.QUARTZ);
        mix(out,com.nucleolab.field.Field.NANO,1,com.nucleolab.field.Field.MAGNET,com.nucleolab.field.Field.MAGNET,Items.SPYGLASS,com.nucleolab.field.Field.RARE,Items.DIAMOND);
        mix(out,com.nucleolab.field.Field.CDI,1,com.nucleolab.field.Field.NANO,Items.AMETHYST_SHARD,Items.COMPARATOR);
        mix(out,com.nucleolab.field.Field.RADIO,1,com.nucleolab.field.Field.MAGNET,Items.PISTON,com.nucleolab.field.Field.RARE,Items.GLASS,Items.OBSERVER);
        mix(out,com.nucleolab.field.Field.BREED,1,Items.GLASS,Items.GLASS,Items.DISPENSER,Items.COPPER_BLOCK,Items.CLOCK,Items.WHEAT_SEEDS);
        mix(out,com.nucleolab.field.Field.DEMO,1,com.nucleolab.field.Field.MAGNET,com.nucleolab.field.Field.MAGNET,com.nucleolab.field.Field.LI6,com.nucleolab.field.Field.CORE,Items.NETHER_STAR,com.nucleolab.field.Field.CLAD);
        mix(out,com.nucleolab.field.Field.HYDRO,1,Items.BREWING_STAND,Items.CAULDRON,com.nucleolab.field.Field.HAF,com.nucleolab.field.Field.MAGNET,Items.BLAZE_ROD);
        mix(out,com.nucleolab.field.Field.CLAY,9,Items.CLAY_BALL,Items.CLAY_BALL,Items.HONEYCOMB);
        mix(out,com.nucleolab.field.Field.REPO,1,com.nucleolab.field.Field.CLAY,Items.GRANITE,Items.COPPER_BLOCK,Items.IRON_BLOCK,Items.OBSERVER);
        mix(out,com.nucleolab.field.Field.WELL,1,Items.GLASS_BOTTLE,Items.OBSERVER,Items.COPPER_INGOT);
        mix(out,com.nucleolab.field.Field.RELAY,1,com.nucleolab.field.Field.PROBE,Items.REDSTONE_TORCH,Items.OBSERVER);
        mix(out,com.nucleolab.field.Field.CAN,1,FuelContent.WASTE,Items.COPPER_BLOCK,Items.IRON_BLOCK,Items.COPPER_INGOT);
        mix(out,com.nucleolab.field.Field.NI62,1,Items.IRON_NUGGET,Items.QUARTZ,com.nucleolab.field.Field.RARE);
        mix(out,com.nucleolab.field.Field.BATTERY,1,Items.DIAMOND,com.nucleolab.field.Field.NI63,Items.COMPARATOR);
        mix(out,com.nucleolab.field.Field.GAS,1,com.nucleolab.field.Field.FLUOR,com.nucleolab.field.Field.CAKE);
        mix(out,com.nucleolab.field.Field.CAKE,1,com.nucleolab.field.Field.DUST,com.nucleolab.field.Field.DUST,com.nucleolab.field.Field.DUST);
        mix(out,com.nucleolab.field.Field.NH3,4,com.nucleolab.field.Field.H2,Items.BONE_MEAL,Items.KELP);
        mix(out,com.nucleolab.field.Field.CORE,1,com.nucleolab.field.Field.PLAN,com.nucleolab.field.Field.RARE,Items.GOLD_INGOT);
        var rare=com.nucleolab.field.Field.RARE;
        alternative(out,"ce_la",DetectorContent.RARE_EARTH_OXIDE,3,rare,Items.QUARTZ);
        alternative(out,"la_probe",AdvancedContent.LABR3_DETECTOR_PROBE,1,rare,DetectorContent.PMT_TUBE,Items.GLASS);
        alternative(out,"ce_ring",MedicineContent.PET_LYSO_DETECTOR_RING,6,rare,Items.GLASS,Items.AMETHYST_SHARD);
        alternative(out,"salt_li7",EngFrontierContent.FLIBE_ENRICHED_SALT,4,com.nucleolab.field.Field.LI7,com.nucleolab.field.Field.FLUOR);
        alternative(out,"leu_blend",FuelContent.PELLET,3,com.nucleolab.field.Field.HALEU,FuelContent.DEPLETED);
        alternative(out,"long_life",com.nucleolab.field.Field.REPAIRED,1,com.nucleolab.field.Field.HALEU,
                com.nucleolab.field.Field.CLAD,Items.IRON_INGOT);
        alternative(out,"clean_boost",Items.FIREWORK_ROCKET,8,com.nucleolab.field.Field.H2,Items.PAPER);
        alternative(out,"green_fertilizer",Items.BONE_MEAL,12,com.nucleolab.field.Field.NH3);
    }

    private static void alternative(RecipeOutput out,String id,ItemLike result,int count,ItemLike... materials){
        var recipe=ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,result,count);
        for(var item:materials)recipe.requires(item);
        recipe.unlockedBy("material",has(materials[0])).save(out,com.nucleolab.NucleoLab.id("field/"+id));
    }

    private static void expedition(RecipeOutput out) {
        mix(out, SeaLab.HULL, 1, PlantContent.VESSEL_HULL, PlantContent.VESSEL_HULL, PlantContent.REACTOR_CONTROLLER,
                PlantContent.STEAM_GENERATOR, PlantContent.COOLANT_PUMP, PlantContent.TURBINE_SHAFT, Grid.BUS,
                Items.ORANGE_DYE, Items.IRON_BLOCK);
        mix(out, SeaLab.PING, 1, Items.COMPASS, Items.AMETHYST_SHARD, Items.COPPER_INGOT, Items.REDSTONE, Items.GLOW_INK_SAC);
        mix(out, SeaLab.LINE, 1, Items.IRON_BARS, Items.STRING, Items.COPPER_INGOT, Items.GLASS, Items.ORANGE_DYE,
                DetectorContent.PMT_TUBE, DetectorContent.PMT_TUBE, DetectorContent.PMT_TUBE, Items.COMPARATOR);
        alternative(out,"abyss_pmt",DetectorContent.PMT_TUBE,3,SeaLab.TRACE,Items.GLASS,Items.GOLD_NUGGET,Items.COPPER_INGOT);
        alternative(out,"ocean_ce",DetectorContent.CERIUM_DOPANT,2,DetectorContent.RARE_EARTH_OXIDE,Items.QUARTZ,Items.AMETHYST_SHARD);
        alternative(out,"ocean_fusion",FusionContent.DEUTERIUM,4,NobelContent.HEAVY_WATER_D2O_DRUM,
                Items.GLASS_BOTTLE,Items.REDSTONE,Items.IRON_INGOT);
        mix(out, Polar.PLANT, 1, FrontierContent.KILOPOWER_SPACE_REACTOR, Items.PISTON, Items.PISTON,
                Grid.BUS, Items.COMPARATOR, Items.COPPER_BLOCK);
        mix(out, Polar.TRUSS, 7, Items.IRON_BARS, Items.IRON_BARS, Items.COPPER_INGOT, Items.CYAN_DYE);
        mix(out, Polar.RELAY, 1, Polar.Gear.DISH.item, Items.IRON_INGOT, Items.REDSTONE);
        mix(out, Polar.FIN, 4, FrontierContent.SPACE_RADIATOR_PANEL, Items.IRON_BARS, Items.COPPER_INGOT,
                Items.BLACK_DYE);
        mix(out, Polar.Gear.ARM.item, 1, Items.IRON_PICKAXE, Items.PISTON, Items.COPPER_INGOT, Items.DIAMOND, Items.REDSTONE);
        mix(out, Polar.Gear.SHELL.item, 1, Items.IRON_BLOCK, Items.IRON_BLOCK, LEAD,
                Items.TINTED_GLASS, Items.WHITE_CONCRETE, Items.AMETHYST_SHARD);
        mix(out, Polar.Gear.DISH.item, 1, Items.IRON_BARS, Items.SPYGLASS, Items.AMETHYST_SHARD, Items.COMPARATOR, Items.COPPER_INGOT);
        mix(out, Polar.Gear.JET.item, 1, Items.ENDER_PEARL, Items.IRON_BARS, Items.GOLD_INGOT, Items.GLOWSTONE_DUST,
                Items.COPPER_INGOT, Items.COPPER_INGOT);
        mix(out, Polar.CORE, 1, Items.GLASS, Items.IRON_BARS, Items.COPPER_INGOT, Items.ORANGE_DYE);
        mix(out, Polar.PLATE, 1, Items.GLASS_PANE, Items.IRON_BARS, Items.COPPER_INGOT, Items.CYAN_DYE);
        mix(out, Expedition.KIT, 1, Items.MINECART, Items.IRON_BARS, Items.IRON_BARS, Items.LEATHER, Items.LEATHER,
                Items.COPPER_INGOT, Grid.BUS, Items.COMPASS, Items.REDSTONE);
        mix(out, Expedition.SLATE, 1, Items.BOOK, Items.COPPER_INGOT, Items.REDSTONE,
                Items.GLASS_PANE, com.nucleolab.radiation.RadiationContent.GEIGER);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, Expedition.SLATE)
                .requires(Expedition.SLATE).requires(Items.PAPER)
                .unlockedBy("slate", has(Expedition.SLATE)).save(out, NucleoLab.id("renew_field_slate"));
        mix(out, Expedition.HUB, 1, Grid.BUS, Items.IRON_BARS, Items.IRON_INGOT, Items.COMPARATOR,
                Items.COPPER_INGOT, Items.CLOCK, Items.REDSTONE, Items.GLASS_PANE);
    }

    private static void grid(RecipeOutput out) {
        mix(out, Grid.BUS, 10, Lighting.WIRE, Lighting.WIRE, Items.COPPER_INGOT, Items.GOLD_NUGGET);
        mix(out, com.nucleolab.team.Access.CARD, 1, Items.PAPER, Items.GOLD_NUGGET, Items.COPPER_INGOT, Items.REDSTONE);
        mix(out, Grid.ANCHOR, 1, Grid.BUS, Items.COMPASS, Items.COMPARATOR, Items.AMETHYST_SHARD,
                Items.COPPER_INGOT, Items.COPPER_INGOT, Items.IRON_BARS, Items.IRON_BARS, Items.ENDER_PEARL);
        mix(out, com.nucleolab.town.Town.PLAN, 1, Items.BOOK, Items.PAPER, Items.COPPER_INGOT, Items.CYAN_DYE);
        mix(out, Lighting.COVER, 1, Lighting.WIRE, Items.IRON_BARS, Items.COPPER_INGOT);
        mix(out, Lighting.LANTERN, 2, Lighting.STRIP, Lighting.WIRE, Items.GLASS, Items.GLASS,
                Items.COPPER_INGOT, Items.GOLD_NUGGET);
        mix(out, com.nucleolab.town.Town.PLINTH, 1, Items.DEEPSLATE_BRICKS, Items.WHITE_CONCRETE,
                Items.COPPER_INGOT, Items.GOLD_NUGGET, Items.REDSTONE);
        mix(out, com.nucleolab.town.Town.ORBIT, 1, Items.AMETHYST_SHARD, Items.GOLD_NUGGET,
                Items.IRON_BARS, Items.COPPER_INGOT, Items.COPPER_INGOT, Items.GLASS, Items.REDSTONE);
        mix(out, HighVoltage.PYLON, 1, Items.IRON_BLOCK, Items.IRON_BARS, Items.IRON_BARS, Items.IRON_BARS,
                Items.BRICK, Items.BRICK, Items.COPPER_INGOT, Grid.BUS, Items.REDSTONE);
        mix(out, HighVoltage.SPOOL, 2, Items.STICK, Items.IRON_INGOT, Items.IRON_INGOT,
                Lighting.WIRE, Lighting.WIRE, Lighting.WIRE, Items.QUARTZ);
        mix(out, HighVoltage.BOOST, 1, Items.IRON_BLOCK, Items.COPPER_BLOCK, Items.COPPER_BLOCK,
                Items.BRICK, Items.COMPARATOR, Grid.BUS, Items.ORANGE_DYE);
        mix(out, HighVoltage.DROP, 1, Items.IRON_BLOCK, Items.COPPER_BLOCK, Items.COPPER_BLOCK,
                Items.BRICK, Items.COMPARATOR, Grid.BUS, Items.BLUE_DYE);
        mix(out, HighVoltage.STORE, 1, Items.CAULDRON, Items.CAULDRON, com.nucleolab.field.Field.BRINE,
                Items.COPPER_BLOCK, Items.IRON_BLOCK, Items.IRON_BARS, Items.COMPARATOR, Grid.BUS, Items.GLASS);
        mix(out, Grid.PACK, 1, Items.IRON_INGOT, Items.COPPER_INGOT, Items.REDSTONE, Items.CHARCOAL, Items.REDSTONE);
        mix(out, Grid.RACK, 1, Items.IRON_BARS, Items.IRON_BARS, Items.IRON_INGOT, Grid.BUS);
        mix(out, Grid.HUB, 1, Lighting.FEED, Grid.BUS, Items.COMPARATOR, Items.COPPER_INGOT, Items.GOLD_INGOT);
        mix(out, Grid.TAP, 3, Grid.BUS, Items.COMPARATOR, Items.LEVER, Items.IRON_NUGGET);
        mix(out, Grid.BANK, 1, Items.IRON_BARS, Items.COPPER_INGOT, Items.COMPASS, Grid.BUS, Items.IRON_INGOT);
    }

    private static void lighting(RecipeOutput out) {
        mix(out, Lighting.WICK, 4, Items.CHARCOAL, Items.STRING);
        mix(out, Lighting.WIRE, 12, Items.COPPER_INGOT, Items.COPPER_INGOT, Items.BLACK_DYE);
        mix(out, Lighting.FEED, 1, Lighting.WIRE, Items.REDSTONE, Items.IRON_INGOT, Items.LEVER);
        mix(out, Lighting.STRIP, 2, Items.GLASS_PANE, Items.GLASS_PANE, Lighting.WIRE, Items.REDSTONE);
        mix(out, Lighting.BAY, 1, Lighting.STRIP, Items.IRON_NUGGET, Items.IRON_NUGGET, Items.IRON_BARS);
        mix(out, Lighting.FLOOD, 1, Lighting.STRIP, Lighting.STRIP, Items.IRON_INGOT, Items.GLASS);
    }

    private static void isotopes(RecipeOutput out) {
        mix(out, Isotopes.JACKET, 4, Items.IRON_INGOT, Items.IRON_INGOT, LEAD, Items.COPPER_INGOT);
        mix(out, Isotopes.JUNCTION, 2, Items.DIAMOND, Items.GOLD_NUGGET, Items.QUARTZ, Items.REDSTONE);
        mix(out, Isotopes.COUPLE, 1, Items.COPPER_INGOT, Items.IRON_INGOT, Items.GOLD_INGOT, Items.REPEATER);
        mix(out, Isotopes.RABBIT, 1, Items.DROPPER, Items.HOPPER, Items.GLASS, Items.COPPER_INGOT);
        mix(out, Isotopes.ASSAY, 1, Isotopes.JACKET, Items.COMPARATOR, Items.GLASS, Items.COPPER_BLOCK);
        mix(out, Isotopes.PRESS, 1, Items.PISTON, Items.IRON_BLOCK, Items.LEVER, Items.COPPER_INGOT);
        mix(out, Isotopes.DOCK, 1, Items.LIGHTNING_ROD, Items.IRON_BARS, Items.IRON_BARS, Items.REDSTONE_BLOCK);
        mix(out, Isotopes.GAUGE, 1, Isotopes.JACKET, Items.SPYGLASS, Items.COMPARATOR, Items.YELLOW_DYE);
        mix(out, Isotopes.RECEIVER, 1, Items.AMETHYST_SHARD, Items.SPYGLASS, Items.REDSTONE_TORCH, Items.COPPER_INGOT);
    }

    private static void commodities(RecipeOutput out) {
        for (var ore:com.nucleolab.process.Materials.MINERALS) {
            var mineral=LabItemTags.cTag("ores/"+ore);
            ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,com.nucleolab.process.Materials.item("raw_materials/"+ore))
                    .requires(mineral).unlockedBy("ore",has(mineral)).save(out);
        }
        for(var metal:com.nucleolab.process.Materials.METALS) {
            var ingot=LabItemTags.cTag("ingots/"+metal);
            ShapedRecipeBuilder.shaped(RecipeCategory.MISC,com.nucleolab.process.Materials.item("plates/"+metal),2)
                    .pattern("II").pattern(" R").define('I',ingot).define('R',Items.REDSTONE)
                    .unlockedBy("metal",has(ingot)).save(out);
        }
        var ingots=LabItemTags.cTag("ingots/lead");
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC,LEAD)
                .pattern("III").pattern("III").pattern("III").define('I',ingots)
                .unlockedBy("metal",has(ingots)).save(out,NucleoLab.id("pack_lead"));
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,com.nucleolab.process.Materials.item("ingots/lead"),9)
                .requires(LabItemTags.C_STORAGE_LEAD).unlockedBy("lead",has(LEAD)).save(out,NucleoLab.id("unpack_lead"));
        var lead=LabItemTags.cTag("plates/lead");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,LEAD_GLASS)
                .requires(lead).requires(Items.GLASS).unlockedBy("plate",has(lead)).save(out,NucleoLab.id("laminated_lead_glass"));
        var fluorite=LabItemTags.cTag("gems/fluorite");
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC,com.nucleolab.field.Field.GAS)
                .requires(fluorite).requires(com.nucleolab.field.Field.CAKE)
                .unlockedBy("gem",has(fluorite)).save(out,NucleoLab.id("fluorite_feed"));
    }

    // Keep the village and geode recipes. A field team can instead spend extra local material.
    private static void fieldworkRecipes(RecipeOutput out) {
        fieldwork(out, GuideContent.NOTEBOOK, 1, Items.COPPER_INGOT, Items.CHARCOAL, Items.STICK, Items.STICK);
        fieldwork(out, com.nucleolab.climate.ClimateContent.COMPASS, 1, Items.COMPASS,
                Items.COPPER_INGOT, Items.GLASS, Items.FLINT);
        fieldwork(out, Lighting.WICK, 2, Items.CHARCOAL, Items.FLINT, Items.STICK);
        fieldwork(out, com.nucleolab.field.Field.PROBE, 1, Items.COMPASS, Items.GLASS, Items.GLASS,
                Items.COPPER_INGOT, Items.COPPER_INGOT, Items.REDSTONE);
        fieldwork(out, com.nucleolab.field.Field.RIG, 1, com.nucleolab.field.Field.PROBE, Items.IRON_INGOT,
                Items.TRIPWIRE_HOOK, Items.GLASS, Items.COPPER_INGOT, Items.COPPER_INGOT, Items.REDSTONE);
        fieldwork(out, com.nucleolab.field.Field.TOWER, 1, Items.CAULDRON, Items.COPPER_BLOCK, Items.HOPPER,
                Items.GLASS, Items.GLASS, Items.REDSTONE);
        fieldwork(out, Grid.TAP, 2, Grid.BUS, Items.REPEATER, Items.REDSTONE_TORCH, Items.LEVER, Items.IRON_NUGGET);
        fieldwork(out, com.nucleolab.field.Field.PGNA, 1, Items.HOPPER, com.nucleolab.field.Field.RARE,
                Items.DISPENSER, Items.REPEATER, Items.REDSTONE_TORCH, com.nucleolab.field.Field.PROBE);
    }

    private static void fieldwork(RecipeOutput out, ItemLike product, int count, ItemLike... parts) {
        var builder=ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, product, count);
        for(var part:parts)builder.requires(part);
        var id=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(product.asItem());
        builder.unlockedBy("field_material",has(parts[0])).save(out,NucleoLab.id("fieldwork/"+id.getPath()));
    }

    private static void mix(RecipeOutput out, ItemLike result, int count, ItemLike... ingredients) {
        var product = new net.minecraft.world.item.ItemStack(result, count);
        if(result==Expedition.KIT || result==SeaLab.HULL) product.set(Engineering.PACKED.get(),true);
        var recipe = ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, product);
        for (var ingredient : ingredients) {
            if(ingredient==LEAD)recipe.requires(LabItemTags.C_STORAGE_LEAD);
            else if(ingredient==GALENA && result!=LEAD)recipe.requires(LabItemTags.C_ORES_LEAD);
            else if(ingredient==URANINITE)recipe.requires(LabItemTags.cTag("ores/uranium"));
            else if(ingredient==BORAX)recipe.requires(LabItemTags.cTag("ores/borax"));
            else recipe.requires(ingredient);
        }
        recipe.unlockedBy("ingredients", has(ingredients[0])).save(out);
    }

    private static void tailor(RecipeOutput out, ItemLike result, String... pattern) {
        var recipe = ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, result).define('W', Items.WHITE_WOOL);
        if (result == HOOD) recipe.define('G', Items.GLASS_PANE);
        for (String row : pattern) recipe.pattern(row);
        recipe.unlockedBy("wool", has(Items.WHITE_WOOL)).save(out);
    }

    private static void monument(RecipeOutput out, ItemLike result, ItemLike border, ItemLike core, ItemLike accent) {
        ShapedRecipeBuilder.shaped(RecipeCategory.BUILDING_BLOCKS, result, 8)
                .define('B', border).define('C', core).define('A', accent)
                .pattern("BBB").pattern("ACA").pattern("BBB")
                .unlockedBy("core", has(core)).save(out);
    }
}
