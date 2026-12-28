package com.nucleolab.history;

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
 * Milestone 16.0.0 Nuclear History, Natural Reactors & Deep-Time Cosmogenic AMS Registry
 * (100/100 Visible Vanilla Achievements, 104 Guided Experiments, 66 Core Nuclides, 24 True 1:1 Monuments!):
 *  - 1:1 11x9x11 Oklo (Gabon, 1.7 Ga) Natural Nuclear Fission Reactor
 *  - 1:1 13x9x13 Chicago Pile-1 (Dec 2, 1942) Historic Graphite-Uranium Pile
 *  - 1:1 11x7x9 5 MV Tandem Accelerator Mass Spectrometry (AMS) Facility (C-14, Al-26, Pu-244)
 *  - Survival Oklo Geochronology Rock Hammer (oklo_geochron_hammer)
 */
public final class HistoryContent {
    // Survival Tool & Specimen
    public static final DeferredItem<OkloGeochronHammerItem> OKLO_GEOCHRON_HAMMER =
            ITEMS.register("oklo_geochron_hammer", OkloGeochronHammerItem::new);
    public static final DeferredItem<Item> GABON_URANINITE_CORE =
            ITEMS.registerSimpleItem("gabon_uraninite_core", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> OKLO_SANDSTONE_MATRIX = block("oklo_sandstone_matrix",
            () -> new Block(Properties.ofFullCopy(Blocks.SANDSTONE).strength(2.5F, 6.0F)));
    public static final DeferredBlock<Block> CP1_GRAPHITE_BRICK = block("cp1_graphite_brick",
            () -> new Block(Properties.ofFullCopy(Blocks.DEEPSLATE_BRICKS).strength(3.0F, 7.0F)));
    public static final DeferredBlock<Block> AMS_MAGNET_YOKE = block("ams_magnet_yoke",
            () -> com.nucleolab.machine.EquipmentBlock.part("ams_magnet_yoke", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));

    // 3 New Nuclear History Consoles
    public static final DeferredBlock<MachineBlock> OKLO_REACTOR_CONSOLE =
            block("oklo_natural_reactor_console", () -> new HallBlock(OkloNaturalReactorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> CP1_PILE_CONSOLE =
            block("cp1_historic_pile_console", () -> new HallBlock(ChicagoPileBlockEntity::new));
    public static final DeferredBlock<MachineBlock> AMS_SPECTROMETER_CONSOLE =
            block("ams_spectrometer_console", () -> new HallBlock(AmsSpectrometerBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<OkloNaturalReactorBlockEntity>> OKLO_ENTITY =
            ENTITIES.register("oklo_natural_reactor_console", () -> BlockEntityType.Builder
                    .of(OkloNaturalReactorBlockEntity::new, OKLO_REACTOR_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<ChicagoPileBlockEntity>> CP1_ENTITY =
            ENTITIES.register("cp1_historic_pile_console", () -> BlockEntityType.Builder
                    .of(ChicagoPileBlockEntity::new, CP1_PILE_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<AmsSpectrometerBlockEntity>> AMS_ENTITY =
            ENTITIES.register("ams_spectrometer_console", () -> BlockEntityType.Builder
                    .of(AmsSpectrometerBlockEntity::new, AMS_SPECTROMETER_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout OKLO_MENU = MachineMenu.Layout.hall(
            "oklo_natural_reactor_console", 5,
            new Port(18, 191, s -> s.is(com.nucleolab.advancedeng.AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.get()) || s.is(Items.CHARCOAL) || s.is(GABON_URANINITE_CORE.get()) || s.is(Items.SANDSTONE) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout CP1_MENU = MachineMenu.Layout.hall(
            "cp1_historic_pile_console", 5,
            new Port(18, 191, s -> s.is(CP1_GRAPHITE_BRICK.asItem()) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout AMS_MENU = MachineMenu.Layout.hall(
            "ams_spectrometer_console", 6,
            new Port(18, 191, s -> s.is(com.nucleolab.advancedeng.AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.get()) || s.is(Items.CHARCOAL) || s.is(GABON_URANINITE_CORE.get()) || s.is(Items.QUARTZ) || s.is(SampleContent.SAMPLE.get())));

    private HistoryContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(HistoryContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OKLO_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CP1_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AMS_ENTITY.get(), (be, s) -> be.automation());
    }
}
