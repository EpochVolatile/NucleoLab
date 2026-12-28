package com.nucleolab.advanced;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.physics.advanced.PassiveDosimetrySimulator.DosimeterKind;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

/**
 * Milestone 5.1.0 Content Registry: Upstream Semiconductor Purification (12N Ge Zone Refining,
 * CZ vs FZ Silicon), Vacuum PMT / SiPM Optoelectronics, Precision C-V/4-Point/He-Leak Metrology,
 * Modern Spectrometers (CZT, LaBr3, SDD), Wearable TLD/OSL Dosimetry & 2D MWPC/Triple-GEM Trackers.
 */
public final class AdvancedContent {
    public static final Supplier<DataComponentType<PassiveBadgeComponent>> PASSIVE_BADGE_DATA =
            COMPONENTS.register("passive_badge", () -> DataComponentType.<PassiveBadgeComponent>builder()
                    .persistent(PassiveBadgeComponent.CODEC)
                    .networkSynchronized(PassiveBadgeComponent.STREAM_CODEC).build());

    // WP-47 Upstream Purification & Optoelectronics Items
    public static final DeferredItem<Item> RAW_GE_6N_INGOT = simpleItem("raw_ge_6n_ingot");
    public static final DeferredItem<Item> HPGE_12N_INGOT = simpleItem("hpge_12n_ingot");
    public static final DeferredItem<Item> POLYSILICON_ROD = simpleItem("polysilicon_rod");
    public static final DeferredItem<Item> DYNODE_CHAIN_ASSEMBLY = simpleItem("dynode_chain_assembly");
    public static final DeferredItem<Item> SPAD_MICROCELL_WAFER = simpleItem("spad_microcell_wafer");

    // WP-48 Modern Spectrometers, Wearable TLD/OSL Badges & 2D MWPC/Triple-GEM Items
    public static final DeferredItem<Item> CZT_DETECTOR_PROBE = simpleItem("czt_detector_probe");
    public static final DeferredItem<Item> LABR3_DETECTOR_PROBE = simpleItem("labr3_detector_probe");
    public static final DeferredItem<Item> SDD_XRF_PROBE = simpleItem("sdd_xrf_probe");
    public static final DeferredItem<PassiveDosimeterBadgeItem> TLD_BADGE =
            ITEMS.register("tld_badge", () -> new PassiveDosimeterBadgeItem(DosimeterKind.TLD_LIF));
    public static final DeferredItem<PassiveDosimeterBadgeItem> OSL_BADGE =
            ITEMS.register("osl_badge", () -> new PassiveDosimeterBadgeItem(DosimeterKind.OSL_AL2O3));
    public static final DeferredItem<Item> MWPC_WIRE_PLANE = simpleItem("mwpc_wire_plane");
    public static final DeferredItem<Item> GEM_TRIPLE_FOIL = simpleItem("gem_triple_foil");

    // WP-47 Upstream Machines
    public static final DeferredBlock<MachineBlock> ZONE_REFINING_FURNACE =
            block("zone_refining_furnace", () -> new FloorInstrumentBlock(ZoneRefiningBlockEntity::new));
    public static final DeferredBlock<MachineBlock> OPTOELECTRONICS_FAB_BENCH =
            block("optoelectronics_fab_bench", () -> new FloorInstrumentBlock(OptoelectronicsFabBlockEntity::new));
    public static final DeferredBlock<MachineBlock> METROLOGY_BENCH =
            block("metrology_characterization_bench", () -> new FloorInstrumentBlock(MetrologyBenchBlockEntity::new));

    // WP-48 Modern Spectrometer, Passive Dosimetry Reader & 2D Beam Profiler
    public static final DeferredBlock<MachineBlock> MODERN_SPECTROMETER_BENCH =
            block("modern_spectrometer_bench", com.nucleolab.machine.SpectrometerBench::new);
    public static final DeferredBlock<MachineBlock> DOSIMETRY_READER_OVEN =
            block("dosimetry_reader_oven", () -> new FloorInstrumentBlock(DosimetryReaderBlockEntity::new));
    public static final DeferredBlock<MachineBlock> BEAM_PROFILER_2D =
            block("beam_profiler_2d", () -> new FloorInstrumentBlock(BeamProfiler2DBlockEntity::new));

    public static final Supplier<BlockEntityType<ZoneRefiningBlockEntity>> ZONE_REFINING_ENTITY =
            ENTITIES.register("zone_refining_furnace", () -> BlockEntityType.Builder
                    .of(ZoneRefiningBlockEntity::new, ZONE_REFINING_FURNACE.get()).build(null));
    public static final Supplier<BlockEntityType<OptoelectronicsFabBlockEntity>> OPTO_FAB_ENTITY =
            ENTITIES.register("optoelectronics_fab_bench", () -> BlockEntityType.Builder
                    .of(OptoelectronicsFabBlockEntity::new, OPTOELECTRONICS_FAB_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<MetrologyBenchBlockEntity>> METROLOGY_ENTITY =
            ENTITIES.register("metrology_characterization_bench", () -> BlockEntityType.Builder
                    .of(MetrologyBenchBlockEntity::new, METROLOGY_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<ModernSpectrometerBlockEntity>> MODERN_SPEC_ENTITY =
            ENTITIES.register("modern_spectrometer_bench", () -> BlockEntityType.Builder
                    .of(ModernSpectrometerBlockEntity::new, MODERN_SPECTROMETER_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<DosimetryReaderBlockEntity>> DOSIMETRY_ENTITY =
            ENTITIES.register("dosimetry_reader_oven", () -> BlockEntityType.Builder
                    .of(DosimetryReaderBlockEntity::new, DOSIMETRY_READER_OVEN.get()).build(null));
    public static final Supplier<BlockEntityType<BeamProfiler2DBlockEntity>> BEAM_PROFILER_ENTITY =
            ENTITIES.register("beam_profiler_2d", () -> BlockEntityType.Builder
                    .of(BeamProfiler2DBlockEntity::new, BEAM_PROFILER_2D.get()).build(null));

    public static final MachineMenu.Layout ZONE_REFINING_MENU = MachineMenu.Layout.sideBySide(
            "zone_refining_furnace", 6,
            new Port(24, 191, s -> s.is(RAW_GE_6N_INGOT.get()) || s.is(POLYSILICON_ROD.get())),
            Port.output(98, 191));

    public static final MachineMenu.Layout OPTO_FAB_MENU = MachineMenu.Layout.sideBySide(
            "optoelectronics_fab_bench", 7,
            new Port(18, 191, s -> s.is(DYNODE_CHAIN_ASSEMBLY.get()) || s.is(SPAD_MICROCELL_WAFER.get())),
            new Port(48, 191, s -> s.is(Items.GLASS_BOTTLE) || s.is(DetectorContent.CERAMIC_FEEDTHROUGH.get())),
            Port.output(104, 191));

    public static final MachineMenu.Layout METROLOGY_MENU = MachineMenu.Layout.sideBySide(
            "metrology_characterization_bench", 7,
            new Port(20, 191, MetrologyBenchBlockEntity::isValidSample),
            new Port(56, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(104, 191));

    public static final MachineMenu.Layout MODERN_SPEC_MENU = MachineMenu.Layout.sideBySide(
            "modern_spectrometer_bench", 6,
            new Port(14, 191, s -> s.is(CZT_DETECTOR_PROBE.get()) || s.is(LABR3_DETECTOR_PROBE.get())
                    || s.is(SDD_XRF_PROBE.get())),
            new Port(42, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(Items.IRON_INGOT)
                    || s.is(Items.COPPER_INGOT) || s.is(Items.GOLD_INGOT) || s.is(RadiationContent.LEAD.asItem())),
            new Port(72, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout DOSIMETRY_MENU = MachineMenu.Layout.sideBySide(
            "dosimetry_reader_oven", 6,
            new Port(20, 191, s -> s.getItem() instanceof PassiveDosimeterBadgeItem),
            new Port(56, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(104, 191));

    public static final MachineMenu.Layout BEAM_PROFILER_MENU = MachineMenu.Layout.sideBySide(
            "beam_profiler_2d", 6,
            new Port(20, 191, s -> s.is(MWPC_WIRE_PLANE.get()) || s.is(GEM_TRIPLE_FOIL.get())),
            new Port(56, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(104, 191));

    private AdvancedContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(AdvancedContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ZONE_REFINING_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OPTO_FAB_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, METROLOGY_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MODERN_SPEC_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DOSIMETRY_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BEAM_PROFILER_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
