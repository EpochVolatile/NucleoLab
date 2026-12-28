package com.nucleolab.centennial;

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
 * Milestone 15.0.0 Centennial Capstone Content Registry (100 Guided Experiments, 64 Core Nuclides, 85 Achievements!):
 *  - 1:1 9x9x9 Cosmic-Ray Muography Pyramid & Volcano Tomography Telescope
 *  - 1:1 9x13x9 Fusion Tritium Breeding (6Li(n,α)T) & 24 K Cryogenic Isotope Distillation Tower
 *  - Survival Portable Cosmic-Ray Muon Pocket Hodoscope (measures real overhead rock overburden in m.w.e.!)
 */
public final class CentennialContent {
    // New Items
    public static final DeferredItem<MuonPocketScannerItem> MUON_POCKET_SCANNER =
            ITEMS.register("muon_pocket_scanner", MuonPocketScannerItem::new);
    public static final DeferredItem<Item> LI6_BREEDER_PEBBLE =
            ITEMS.registerSimpleItem("li6_breeder_pebble", new Item.Properties());

    // 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> MUON_HODOSCOPE_PLANE = block("muon_hodoscope_plane",
            () -> com.nucleolab.machine.EquipmentBlock.part("muon_hodoscope_plane", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 8.0F)));
    public static final DeferredBlock<Block> CRYO_DISTILLATION_COLUMN = block("cryo_distillation_column",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));

    // 2 New Centennial Consoles
    public static final DeferredBlock<MachineBlock> MUOGRAPHY_SCANNER_CONSOLE =
            block("muography_scanner_console", () -> new HallBlock(MuographyScannerBlockEntity::new));
    public static final DeferredBlock<MachineBlock> TRITIUM_FUEL_PLANT_CONSOLE =
            block("tritium_fuel_plant_console", () -> new HallBlock(TritiumFuelPlantBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<MuographyScannerBlockEntity>> MUOGRAPHY_ENTITY =
            ENTITIES.register("muography_scanner_console", () -> BlockEntityType.Builder
                    .of(MuographyScannerBlockEntity::new, MUOGRAPHY_SCANNER_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<TritiumFuelPlantBlockEntity>> TRITIUM_PLANT_ENTITY =
            ENTITIES.register("tritium_fuel_plant_console", () -> BlockEntityType.Builder
                    .of(TritiumFuelPlantBlockEntity::new, TRITIUM_FUEL_PLANT_CONSOLE.get()).build(null));

    // Menu Layouts
    public static final MachineMenu.Layout MUOGRAPHY_MENU = MachineMenu.Layout.hall(
            "muography_scanner_console", 5,
            new Port(18, 191, s -> s.is(Items.SANDSTONE) || s.is(Items.BASALT) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout TRITIUM_PLANT_MENU = MachineMenu.Layout.hall(
            "tritium_fuel_plant_console", 6,
            new Port(18, 191, s -> s.is(LI6_BREEDER_PEBBLE.get()) || s.is(SampleContent.SAMPLE.get())));

    private CentennialContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(CentennialContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MUOGRAPHY_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TRITIUM_PLANT_ENTITY.get(), (be, s) -> be.automation());
    }
}
