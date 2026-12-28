package com.nucleolab.quantumbio;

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
 * Milestone 21.0.0 Quantum & Bio-Nuclear Frontiers Registry
 * (23 Stages, 150 Achievements, 124 Guided Experiments, 78 Core Nuclides, 39 True 1:1 Monuments, 30-Mode Trophy, 120-Q Quiz!):
 *  - 1:1 11x9x11 3.0 Tesla Superconducting MRI / NMR Scanner Suite (Non-Ionizing 1H Larmor Precession!)
 *  - 1:1 11x9x11 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Chamber
 *  - 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Solid-State Nuclear Optical Clock
 *  - Survival 5-Gauss Superconducting Stray-Field Magnetometer Wand & Th-229 CaF2 Crystal
 */
public final class QuantumBioContent {
    // Survival 5-Gauss Magnetometer & Th-229 Doped CaF2 Crystal
    public static final DeferredItem<GaussMagnetometerItem> GAUSS_MAGNETOMETER_WAND =
            ITEMS.register("gauss_magnetometer_wand", GaussMagnetometerItem::new);
    public static final DeferredItem<Item> TH229_CAF2_CRYSTAL =
            ITEMS.registerSimpleItem("th229_caf2_crystal", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks (36 -> EXACT 39 True 1:1 Monuments!)
    public static final DeferredBlock<Block> SUPERCONDUCTING_MRI_BORE = block("superconducting_mri_bore",
            () -> com.nucleolab.machine.EquipmentBlock.part("superconducting_mri_bore", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 9.0F)));
    public static final DeferredBlock<Block> MICROBEAM_CELL_CHAMBER = block("microbeam_cell_chamber",
            () -> com.nucleolab.machine.EquipmentBlock.part("microbeam_cell_chamber", Properties.ofFullCopy(Blocks.GLASS).strength(2.5F, 6.0F).noOcclusion()));
    public static final DeferredBlock<Block> TH229_VUV_CAVITY_WALL = block("th229_vuv_cavity_wall",
            () -> com.nucleolab.machine.EquipmentBlock.part("th229_vuv_cavity_wall", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F, 9.0F)));

    // 3 New Quantum & Bio-Nuclear Consoles
    public static final DeferredBlock<MachineBlock> MRI_NMR_CONSOLE =
            block("mri_nmr_console", () -> new HallBlock(NuclearMriBlockEntity::new));
    public static final DeferredBlock<MachineBlock> RADIOBIOLOGY_LAB_CONSOLE =
            block("radiobiology_lab_console", () -> new HallBlock(RadiobiologyLabBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NUCLEAR_CLOCK_CONSOLE =
            block("nuclear_clock_console", () -> new HallBlock(ThoriumClockBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<NuclearMriBlockEntity>> MRI_NMR_ENTITY =
            ENTITIES.register("mri_nmr_console", () -> BlockEntityType.Builder
                    .of(NuclearMriBlockEntity::new, MRI_NMR_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<RadiobiologyLabBlockEntity>> RADIOBIOLOGY_ENTITY =
            ENTITIES.register("radiobiology_lab_console", () -> BlockEntityType.Builder
                    .of(RadiobiologyLabBlockEntity::new, RADIOBIOLOGY_LAB_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<ThoriumClockBlockEntity>> NUCLEAR_CLOCK_ENTITY =
            ENTITIES.register("nuclear_clock_console", () -> BlockEntityType.Builder
                    .of(ThoriumClockBlockEntity::new, NUCLEAR_CLOCK_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout MRI_NMR_MENU = MachineMenu.Layout.hall(
            "mri_nmr_console", 6,
            new Port(18, 191, s -> s.is(GAUSS_MAGNETOMETER_WAND.get()) || s.is(Items.WATER_BUCKET) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout RADIOBIOLOGY_MENU = MachineMenu.Layout.hall(
            "radiobiology_lab_console", 5,
            new Port(18, 191, s -> s.is(Items.GLASS_BOTTLE) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout NUCLEAR_CLOCK_MENU = MachineMenu.Layout.hall(
            "nuclear_clock_console", 6,
            new Port(18, 191, s -> s.is(TH229_CAF2_CRYSTAL.get()) || s.is(SampleContent.SAMPLE.get())));

    private QuantumBioContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(QuantumBioContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MRI_NMR_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RADIOBIOLOGY_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NUCLEAR_CLOCK_ENTITY.get(), (be, s) -> be.automation());
    }
}
