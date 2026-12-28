package com.nucleolab.medicine;

import com.nucleolab.accelerator.AcceleratorContent;
import com.nucleolab.apps.AppsContent;
import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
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
 * Milestone 11.0.0 Content Registry:
 *  - Clinical PET/CT & SPECT Nuclear Medicine Tomograph (+ 1:1 7x5x9 Clinical PET/CT Suite structural blocks!)
 *  - Interactive Neutron Cross-Section & Breit-Wigner Doppler Broadening Lab
 *  - Interactive Nuclear Control Room Emergency Drill Simulator (6 EOP scenarios + SRO License Badge!)
 *  - Targeted Alpha Therapy Ac-225 Radiopharmaceutical Vial & Senior Reactor Operator Badge
 */
public final class MedicineContent {
    // New Items
    public static final DeferredItem<Item> AC225_TAT_VIAL = simpleItem("ac225_tat_vial");
    public static final DeferredItem<Item> OPERATOR_LICENSE_BADGE = simpleItem("operator_license_badge");

    // 1:1 Monumental Clinical PET/CT Structural Blocks
    public static final DeferredBlock<Block> PET_LYSO_DETECTOR_RING = block("pet_lyso_detector_ring",
            () -> com.nucleolab.machine.EquipmentBlock.part("pet_lyso_detector_ring", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F).lightLevel(s -> 6)));
    public static final DeferredBlock<Block> CT_HELICAL_GANTRY_ARCH = block("ct_helical_gantry_arch",
            () -> com.nucleolab.machine.EquipmentBlock.part("ct_helical_gantry_arch", Properties.ofFullCopy(Blocks.QUARTZ_BLOCK).strength(3.0F, 6.0F)));

    public static final DeferredBlock<MachineBlock> SPECT =
            block("spect_camera_console", () -> new HallBlock(PetCtScannerBlockEntity::new));

    public static final DeferredBlock<MachineBlock> PET_CT_SCANNER_CONSOLE =
            block("pet_ct_scanner_console", () -> new HallBlock(PetCtScannerBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NEUTRON_CROSS_SECTION_BENCH =
            block("neutron_cross_section_bench", () -> new FloorInstrumentBlock(NeutronCrossSectionBlockEntity::new));
    public static final DeferredBlock<MachineBlock> EMERGENCY_DRILL_CONSOLE =
            block("emergency_drill_console", () -> new FloorInstrumentBlock(EmergencyDrillBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<PetCtScannerBlockEntity>> PET_CT_ENTITY =
            ENTITIES.register("pet_ct_scanner_console", () -> BlockEntityType.Builder
                    .of(PetCtScannerBlockEntity::new, PET_CT_SCANNER_CONSOLE.get(), SPECT.get()).build(null));
    public static final Supplier<BlockEntityType<NeutronCrossSectionBlockEntity>> CROSS_SECTION_ENTITY =
            ENTITIES.register("neutron_cross_section_bench", () -> BlockEntityType.Builder
                    .of(NeutronCrossSectionBlockEntity::new, NEUTRON_CROSS_SECTION_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<EmergencyDrillBlockEntity>> EMERGENCY_DRILL_ENTITY =
            ENTITIES.register("emergency_drill_console", () -> BlockEntityType.Builder
                    .of(EmergencyDrillBlockEntity::new, EMERGENCY_DRILL_CONSOLE.get()).build(null));

    // Machine Menu Layouts
    public static final MachineMenu.Layout PET_CT_MENU = MachineMenu.Layout.hall(
            "pet_ct_scanner_console", 5,
            new Port(18, 191, s -> s.is(AcceleratorContent.FDG_F18_VIAL.get())
                    || s.is(AppsContent.TRACER.get())
                    || s.is(AcceleratorContent.LU177_PSMA_VIAL.get())
                    || s.is(AC225_TAT_VIAL.get())
                    || s.is(SampleContent.SAMPLE.get())),
            new Port(44, 191, s -> s.is(SampleContent.SAMPLE.get())
                    || s.is(AppsContent.TRACER.get())
                    || s.is(AcceleratorContent.FDG_F18_VIAL.get())));

    public static final MachineMenu.Layout CROSS_SECTION_MENU = MachineMenu.Layout.sideBySide(
            "neutron_cross_section_bench", 4,
            new Port(18, 191, s -> s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout EMERGENCY_DRILL_MENU = MachineMenu.Layout.sideBySide(
            "emergency_drill_console", 5,
            new Port(196, 191, s -> false)); // Output slot for Senior Reactor Operator License Badge!

    private MedicineContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(MedicineContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PET_CT_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CROSS_SECTION_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, EMERGENCY_DRILL_ENTITY.get(), (be, s) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
