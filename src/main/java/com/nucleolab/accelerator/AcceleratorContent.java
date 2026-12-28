package com.nucleolab.accelerator;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.metrology.MetrologyContent;
import com.nucleolab.radiation.RadiationContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

/**
 * Milestone 7.0.0 Content Registry: Realistic Accelerator Engineering Ladder (Tandem Van de Graaff,
 * 2 K Nb SRF LINAC, Spiral-Sector Isochronous Cyclotron, FODO Synchrotron Storage Ring & LWFA),
 * Dual-Route Isotope Production (Reactor Rabbit + High-Current Target), Lead-Glass HEPA Hot Cell,
 * Radiopharmaceuticals (F-18 FDG, Lu-177 PSMA, At-211 TAT) & Hadron Radiotherapy (Proton/C-12 Bragg Peak & BNCT).
 */
public final class AcceleratorContent {
    public static final Supplier<DataComponentType<IsotopeTargetComponent>> TARGET_DATA =
            COMPONENTS.register("isotope_target", () -> DataComponentType.<IsotopeTargetComponent>builder()
                    .persistent(IsotopeTargetComponent.CODEC)
                    .networkSynchronized(IsotopeTargetComponent.STREAM_CODEC).build());

    public static final Supplier<DataComponentType<ClinicalBatch>> CLINICAL_BATCH =
            COMPONENTS.register("clinical_batch", () -> DataComponentType.<ClinicalBatch>builder()
                    .persistent(ClinicalBatch.CODEC).networkSynchronized(ClinicalBatch.STREAM).build());

    // 8 Items
    public static final DeferredItem<Item> CARBON_STRIPPER_FOIL = simpleItem("carbon_stripper_foil");
    public static final DeferredItem<Item> NIOBIUM_SRF_CAVITY = simpleItem("niobium_srf_cavity");
    public static final DeferredItem<Item> FODO_QUADRUPOLE_MAGNET = simpleItem("fodo_quadrupole_magnet");
    public static final DeferredItem<IrradiatedCapsuleItem> IRRADIATED_TARGET_CAPSULE =
            ITEMS.register("irradiated_target_capsule", IrradiatedCapsuleItem::new);
    public static final DeferredItem<Item> HEPA_FILTER_CARTRIDGE = simpleItem("hepa_filter_cartridge");
    public static final DeferredItem<Item> FDG_F18_VIAL = simpleItem("fdg_f18_vial");
    public static final DeferredItem<Item> LU177_PSMA_VIAL = simpleItem("lu177_psma_vial");
    public static final DeferredItem<Item> AT211_TAT_VIAL = simpleItem("at211_tat_vial");

    // 6 Blocks (5 Interactive Stations + Heavy Water-Cooled Beam Dump Shield)
    public static final DeferredBlock<MachineBlock> TANDEM_LINAC_INJECTOR =
            block("tandem_linac_injector", () -> new HallBlock(TandemLinacBlockEntity::new));
    public static final DeferredBlock<MachineBlock> RING_ACCELERATOR_CONSOLE =
            block("ring_accelerator_console", () -> new HallBlock(RingAcceleratorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ISOTOPE_TARGET_STATION =
            block("isotope_target_station", () -> new FloorInstrumentBlock(IsotopeTargetBlockEntity::new));
    public static final DeferredBlock<MachineBlock> HOT_CELL_WORKSTATION =
            block("hot_cell_workstation", () -> new FloorInstrumentBlock(HotCellBlockEntity::new));
    public static final DeferredBlock<MachineBlock> RADIOTHERAPY_GANTRY =
            block("radiotherapy_gantry_console", () -> new HallBlock(RadiotherapyBlockEntity::new));
    public static final DeferredBlock<Block> BEAM_DUMP_SHIELD =
            block("beam_dump_shield", () -> com.nucleolab.machine.EquipmentBlock.part("beam_dump_shield", BlockBehaviour.Properties.of()
                    .strength(5.0f, 12.0f).requiresCorrectToolForDrops().sound(SoundType.METAL)));

    public static final Supplier<BlockEntityType<TandemLinacBlockEntity>> TANDEM_LINAC_ENTITY =
            ENTITIES.register("tandem_linac_injector", () -> BlockEntityType.Builder
                    .of(TandemLinacBlockEntity::new, TANDEM_LINAC_INJECTOR.get()).build(null));
    public static final Supplier<BlockEntityType<RingAcceleratorBlockEntity>> RING_ACCEL_ENTITY =
            ENTITIES.register("ring_accelerator_console", () -> BlockEntityType.Builder
                    .of(RingAcceleratorBlockEntity::new, RING_ACCELERATOR_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<IsotopeTargetBlockEntity>> ISOTOPE_TARGET_ENTITY =
            ENTITIES.register("isotope_target_station", () -> BlockEntityType.Builder
                    .of(IsotopeTargetBlockEntity::new, ISOTOPE_TARGET_STATION.get()).build(null));
    public static final Supplier<BlockEntityType<HotCellBlockEntity>> HOT_CELL_ENTITY =
            ENTITIES.register("hot_cell_workstation", () -> BlockEntityType.Builder
                    .of(HotCellBlockEntity::new, HOT_CELL_WORKSTATION.get()).build(null));
    public static final Supplier<BlockEntityType<RadiotherapyBlockEntity>> RADIOTHERAPY_ENTITY =
            ENTITIES.register("radiotherapy_gantry_console", () -> BlockEntityType.Builder
                    .of(RadiotherapyBlockEntity::new, RADIOTHERAPY_GANTRY.get()).build(null));

    public static final MachineMenu.Layout TANDEM_LINAC_MENU = MachineMenu.Layout.hall(
            "tandem_linac_injector", 6,
            new Port(20, 191, s -> s.is(CARBON_STRIPPER_FOIL.get()) || s.is(NIOBIUM_SRF_CAVITY.get())),
            new Port(56, 191, s -> s.is(DetectorContent.INERT_GAS_CYLINDER.get()) || s.is(DetectorContent.LIQUID_NITROGEN_CANISTER.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout RING_ACCEL_MENU = MachineMenu.Layout.hall(
            "ring_accelerator_console", 6,
            new Port(20, 191, s -> s.is(FODO_QUADRUPOLE_MAGNET.get()) || s.is(NIOBIUM_SRF_CAVITY.get())),
            new Port(56, 191, s -> s.is(BEAM_DUMP_SHIELD.asItem()) || s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout ISOTOPE_TARGET_MENU = MachineMenu.Layout.sideBySide(
            "isotope_target_station", 6,
            new Port(20, 191, s -> s.is(IRRADIATED_TARGET_CAPSULE.get()) || s.is(Items.GLASS_BOTTLE) || s.is(com.nucleolab.field.Field.YB.get())),
            new Port(56, 191, s -> s.is(Items.WATER_BUCKET) || s.is(DetectorContent.INERT_GAS_CYLINDER.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout HOT_CELL_MENU = MachineMenu.Layout.sideBySide(
            "hot_cell_workstation", 6,
            new Port(14, 191, s -> s.is(IRRADIATED_TARGET_CAPSULE.get())),
            new Port(44, 191, s -> s.is(HEPA_FILTER_CARTRIDGE.get())),
            new Port(74, 191, s -> s.is(MetrologyContent.CALIBRATION_CERTIFICATE.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout RADIOTHERAPY_MENU = MachineMenu.Layout.hall(
            "radiotherapy_gantry_console", 6,
            new Port(20, 191, s -> s.is(RadiationContent.BORAX.asItem()) || s.is(FODO_QUADRUPOLE_MAGNET.get())),
            new Port(56, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(106, 191));

    private AcceleratorContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(AcceleratorContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, TANDEM_LINAC_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RING_ACCEL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ISOTOPE_TARGET_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HOT_CELL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RADIOTHERAPY_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
