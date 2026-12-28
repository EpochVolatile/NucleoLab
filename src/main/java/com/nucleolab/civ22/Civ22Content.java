package com.nucleolab.civ22;

import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

/**
 * Milestone 22.0.0 Nuclear Civilization & Extreme Frontier Pavilion Registry
 * (24 Stages, EXACT 160 Achievements, 128 Guided Experiments, EXACT 80 Core Nuclides,
 *  EXACT 42 True 1:1 Monuments [Full 6/6 BlueprintView Page 19!], 33-Mode Trophy, 180 Compat Recipes):
 *  - 1:1 11x9x11 Heavy-Water (D2O) Girdler-Sulfide Isotope Separation Tower (32 C Cold / 130 C Hot H2S Exchange!)
 *  - 1:1 11x9x11 Aneutronic D-He3 / p-B11 Field-Reversed Configuration (FRC) & Direct Electrostatic Converter
 *  - 1:1 11x9x11 Nuclear Desalination & District-Heating Cogeneration Plant (0.00 Bq/L 3-Loop Positive-Pressure Barrier!)
 *  - Survival Drinking-Water & Coolant Tritium Quality Tester + Reactor-Grade 99.75% D2O Ampoule
 */
public final class Civ22Content {
    // Survival Drinking-Water Radioactivity Tester & Reactor-Grade Heavy Water Ampoule
    public static final DeferredItem<TritiumWaterTesterItem> TRITIUM_WATER_TESTER =
            ITEMS.register("tritium_water_tester", TritiumWaterTesterItem::new);
    public static final DeferredItem<Item> DEUTERATED_WATER_AMPOULE =
            ITEMS.registerSimpleItem("deuterated_water_ampoule", new Item.Properties());

    // 3 Final 1:1 Monumental Structural Blocks (39 -> EXACT 42 True 1:1 Monuments!)
    public static final DeferredBlock<Block> GIRDLER_SULFIDE_COLUMN = block("girdler_sulfide_column",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 9.0F)));
    public static final DeferredBlock<Block> FRC_DIRECT_CONVERTER_RING = block("frc_direct_converter_ring",
            () -> new Block(Properties.ofFullCopy(Blocks.COPPER_BLOCK).strength(3.5F, 9.0F)));
    public static final DeferredBlock<Block> MED_DESALINATION_EVAPORATOR = block("med_desalination_evaporator",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 9.0F)));

    // 3 New Nuclear Civilization Consoles
    public static final DeferredBlock<MachineBlock> HEAVY_WATER_TOWER_CONSOLE =
            block("heavy_water_tower_console", () -> new HallBlock(HeavyWaterTowerBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ANEUTRONIC_FRC_CONSOLE =
            block("aneutronic_frc_console", () -> new HallBlock(AneutronicFrcBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NUCLEAR_COGENERATION_CONSOLE =
            block("nuclear_cogeneration_console", () -> new HallBlock(NuclearCogenerationBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<HeavyWaterTowerBlockEntity>> HEAVY_WATER_ENTITY =
            ENTITIES.register("heavy_water_tower_console", () -> BlockEntityType.Builder
                    .of(HeavyWaterTowerBlockEntity::new, HEAVY_WATER_TOWER_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<AneutronicFrcBlockEntity>> ANEUTRONIC_FRC_ENTITY =
            ENTITIES.register("aneutronic_frc_console", () -> BlockEntityType.Builder
                    .of(AneutronicFrcBlockEntity::new, ANEUTRONIC_FRC_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<NuclearCogenerationBlockEntity>> COGENERATION_ENTITY =
            ENTITIES.register("nuclear_cogeneration_console", () -> BlockEntityType.Builder
                    .of(NuclearCogenerationBlockEntity::new, NUCLEAR_COGENERATION_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout HEAVY_WATER_MENU = MachineMenu.Layout.hall(
            "heavy_water_tower_console", 6,
            new Port(18, 191, s -> s.is(DEUTERATED_WATER_AMPOULE.get()) || s.is(Items.WATER_BUCKET) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout ANEUTRONIC_FRC_MENU = MachineMenu.Layout.hall(
            "aneutronic_frc_console", 5,
            new Port(18, 191, s -> s.is(DEUTERATED_WATER_AMPOULE.get()) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout COGENERATION_MENU = MachineMenu.Layout.hall(
            "nuclear_cogeneration_console", 5,
            new Port(18, 191, s -> s.is(TRITIUM_WATER_TESTER.get()) || s.is(Items.WATER_BUCKET) || s.is(SampleContent.SAMPLE.get())));

    private Civ22Content() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(Civ22Content::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HEAVY_WATER_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ANEUTRONIC_FRC_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COGENERATION_ENTITY.get(), (be, s) -> be.automation());
    }
}
