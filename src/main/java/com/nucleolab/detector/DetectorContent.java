package com.nucleolab.detector;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.NucleoLab;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.CreativeModeTab;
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
 * Radiation Detector & Gamma Spectroscopy content registry (Part 1: Scintillation fabrication,
 * optical chain, and MCA spectroscopy; Part 2 adds Gas Proportional/Ionization & 77 K HPGe).
 */
public final class DetectorContent {
    // Persistent item DataComponents
    public static final Supplier<DataComponentType<ScintillatorCrystalComponent>> CRYSTAL_DATA =
            COMPONENTS.register("scintillator_crystal", () -> DataComponentType.<ScintillatorCrystalComponent>builder()
                    .persistent(ScintillatorCrystalComponent.CODEC)
                    .networkSynchronized(ScintillatorCrystalComponent.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<DetectorProbeComponent>> PROBE_DATA =
            COMPONENTS.register("detector_probe", () -> DataComponentType.<DetectorProbeComponent>builder()
                    .persistent(DetectorProbeComponent.CODEC)
                    .networkSynchronized(DetectorProbeComponent.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<SpectrumReportComponent>> REPORT_DATA =
            COMPONENTS.register("spectrum_report", () -> DataComponentType.<SpectrumReportComponent>builder()
                    .persistent(SpectrumReportComponent.CODEC)
                    .networkSynchronized(SpectrumReportComponent.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<GasDetectorComponent>> GAS_DATA =
            COMPONENTS.register("gas_detector", () -> DataComponentType.<GasDetectorComponent>builder()
                    .persistent(GasDetectorComponent.CODEC)
                    .networkSynchronized(GasDetectorComponent.STREAM_CODEC).build());
    public static final Supplier<DataComponentType<SemiconductorDetectorComponent>> SEMICONDUCTOR_DATA =
            COMPONENTS.register("semiconductor_detector", () -> DataComponentType.<SemiconductorDetectorComponent>builder()
                    .persistent(SemiconductorDetectorComponent.CODEC)
                    .networkSynchronized(SemiconductorDetectorComponent.STREAM_CODEC).build());

    // Raw, purified, optical and optoelectronic materials
    public static final DeferredItem<Item> PURIFIED_STYRENE = simpleItem("purified_styrene");
    public static final DeferredItem<Item> ORGANIC_FLUOR_POWDER = simpleItem("organic_fluor_powder");
    public static final DeferredItem<Item> PURIFIED_HALIDE_SALT = simpleItem("purified_halide_salt");
    public static final DeferredItem<Item> RARE_EARTH_OXIDE = simpleItem("rare_earth_oxide");
    public static final DeferredItem<Item> THALLIUM_DOPANT = simpleItem("thallium_dopant");
    public static final DeferredItem<Item> CERIUM_DOPANT = simpleItem("cerium_dopant");
    public static final DeferredItem<Item> INERT_GAS_CYLINDER = simpleItem("inert_gas_cylinder");
    public static final DeferredItem<Item> BARIUM_SULFATE_COATING = simpleItem("barium_sulfate_coating");
    public static final DeferredItem<Item> OPTICAL_SILICONE_GREASE = simpleItem("optical_silicone_grease");
    public static final DeferredItem<Item> HERMETIC_WINDOW_SEAL = simpleItem("hermetic_window_seal");
    public static final DeferredItem<Item> PMT_TUBE = simpleItem("pmt_tube");
    public static final DeferredItem<Item> SIPM_SENSOR = simpleItem("sipm_sensor");
    public static final DeferredItem<Item> LIGHT_TIGHT_HOUSING = simpleItem("light_tight_housing");

    // WP-35 Gas-Filled Detector Components (Ionization Chamber, Proportional Counter, G-M Tube)
    public static final DeferredItem<Item> GRAPHITE_CATHODE_SHELL = simpleItem("graphite_cathode_shell");
    public static final DeferredItem<Item> POLISHED_METAL_CYLINDER = simpleItem("polished_metal_cylinder");
    public static final DeferredItem<Item> TUNGSTEN_ANODE_WIRE = simpleItem("tungsten_anode_wire");
    public static final DeferredItem<Item> CERAMIC_FEEDTHROUGH = simpleItem("ceramic_feedthrough");
    public static final DeferredItem<Item> GUARD_RING_ASSEMBLY = simpleItem("guard_ring_assembly");
    public static final DeferredItem<Item> MICA_ENTRANCE_WINDOW = simpleItem("mica_entrance_window");
    public static final DeferredItem<Item> P10_GAS_CYLINDER = simpleItem("p10_gas_cylinder");
    public static final DeferredItem<Item> HALOGEN_QUENCH_GAS = simpleItem("halogen_quench_gas");
    public static final DeferredItem<Item> ORGANIC_QUENCH_GAS = simpleItem("organic_quench_gas");
    public static final DeferredItem<Item> COAXIAL_SIGNAL_CABLE = simpleItem("coaxial_signal_cable");
    public static final DeferredItem<GasDetectorItem> GAS_DETECTOR_ASSEMBLY =
            ITEMS.register("gas_detector_assembly", GasDetectorItem::new);

    // WP-36 77 K LN2-Cooled HPGe Semiconductor Detector Items & 3x3x4 Cryostat Blocks
    public static final DeferredItem<Item> LIQUID_NITROGEN_CANISTER = simpleItem("liquid_nitrogen_canister");
    public static final DeferredItem<Item> HPGE_CRYSTAL_CORE = simpleItem("hpge_crystal_core");

    // WP-39 Semiconductor Detector Tech Branch (SBD, Si PIN, CVD Diamond & CSPA)
    public static final DeferredItem<Item> N_TYPE_SILICON_WAFER = simpleItem("n_type_silicon_wafer");
    public static final DeferredItem<Item> HIGH_RESISTIVITY_SILICON_WAFER = simpleItem("high_resistivity_silicon_wafer");
    public static final DeferredItem<Item> GOLD_EVAPORATION_TARGET = simpleItem("gold_evaporation_target");
    public static final DeferredItem<Item> SIO2_PASSIVATION_FILM = simpleItem("sio2_passivation_film");
    public static final DeferredItem<Item> DOPANT_IMPLANT_KIT = simpleItem("dopant_implant_kit");
    public static final DeferredItem<Item> METHANE_HYDROGEN_GAS = simpleItem("methane_hydrogen_gas");
    public static final DeferredItem<Item> DIAMOND_SEED_SUBSTRATE = simpleItem("diamond_seed_substrate");
    public static final DeferredItem<Item> SC_CVD_DIAMOND_WAFER = simpleItem("sc_cvd_diamond_wafer");
    public static final DeferredItem<Item> POLY_CVD_DIAMOND_WAFER = simpleItem("poly_cvd_diamond_wafer");
    public static final DeferredItem<Item> CHARGE_SENSITIVE_PREAMP = simpleItem("charge_sensitive_preamp");
    public static final DeferredItem<SemiconductorDetectorItem> SEMICONDUCTOR_DETECTOR =
            ITEMS.register("semiconductor_detector_assembly", SemiconductorDetectorItem::new);

    // Stateful detector intermediates, probes & data cards
    public static final DeferredItem<ScintillatorIngotItem> SCINTILLATOR_INGOT =
            ITEMS.register("scintillator_ingot", ScintillatorIngotItem::new);
    public static final DeferredItem<LscVialItem> LSC_VIAL =
            ITEMS.register("lsc_vial", LscVialItem::new);
    public static final DeferredItem<DetectorProbeItem> DETECTOR_PROBE =
            ITEMS.register("detector_probe", DetectorProbeItem::new);
    public static final DeferredItem<SpectrumDataCardItem> SPECTRUM_DATA_CARD =
            ITEMS.register("spectrum_data_card", SpectrumDataCardItem::new);
    public static final DeferredItem<HandheldGammaSpectrometerItem> HANDHELD_SPECTROMETER =
            ITEMS.register("handheld_gamma_spectrometer", HandheldGammaSpectrometerItem::new);

    // 3x3x3 Low-Background Lead-Shielded MCA Gamma Spectrometer
    public static final DeferredBlock<McaSpectrometerBlock> MCA_SPECTROMETER =
            block("mca_spectrometer_controller", McaSpectrometerBlock::new);
    public static final DeferredBlock<Block> MCA_LEAD_CASTLE =
            block("mca_lead_castle",
            () -> com.nucleolab.machine.EquipmentBlock.part("mca_lead_castle", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 8.0f)));
    public static final DeferredBlock<MachineBlock> GAS_TUBE_FABRICATOR =
            block("gas_tube_fabricator", () -> new FloorInstrumentBlock(GasTubeFabricatorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> GAS_DETECTOR_TEST_BENCH =
            block("gas_detector_test_bench", () -> new com.nucleolab.machine.LabFixtures.Bench(GasDetectorTestBenchBlockEntity::new));
    public static final DeferredBlock<HpgeCryostatBlock> HPGE_CRYOSTAT =
            block("hpge_cryostat_controller", HpgeCryostatBlock::new);
    public static final DeferredBlock<Block> LN2_DEWAR_TANK = block("ln2_dewar_tank",
            () -> com.nucleolab.machine.EquipmentBlock.part("ln2_dewar_tank", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 8.0f)));
    public static final DeferredBlock<Block> HPGE_DETECTOR_HEAD = block("hpge_detector_head",
            () -> com.nucleolab.machine.EquipmentBlock.part("hpge_detector_head", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 8.0f)));
    public static final DeferredBlock<CvdReactorControllerBlock> CVD_REACTOR_CONTROLLER =
            block("cvd_reactor_controller", CvdReactorControllerBlock::new);
    public static final DeferredBlock<Block> CVD_CHAMBER_CASING = solid("cvd_chamber_casing");
    public static final DeferredBlock<MachineBlock> SEMICONDUCTOR_FAB_BENCH =
            block("semiconductor_fab_bench", () -> new FloorInstrumentBlock(SemiconductorFabBenchBlockEntity::new));
    public static final DeferredBlock<MachineBlock> SEMICONDUCTOR_TEST_BENCH =
            block("semiconductor_test_bench", () -> new com.nucleolab.machine.LabFixtures.Bench(SemiconductorTestBenchBlockEntity::new));

    // 1:1 Single-Crystal Growth Furnace (3x5x3 Bridgman & Czochralski)
    public static final DeferredBlock<CrystalFurnaceControllerBlock> CRYSTAL_FURNACE_CONTROLLER =
            block("crystal_furnace_controller", CrystalFurnaceControllerBlock::new);
    public static final DeferredBlock<Block> CRYSTAL_FURNACE_CASING =
            solid("crystal_furnace_casing");
    public static final DeferredBlock<Block> CRYSTAL_PULLER_HEAD =
            block("crystal_puller_head",
            () -> com.nucleolab.machine.EquipmentBlock.part("crystal_puller_head", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 8.0f)));

    // Cleanroom Fabrication Benches
    public static final DeferredBlock<MachineBlock> POLYMERIZATION_BENCH =
            block("polymerization_bench", () -> new FloorInstrumentBlock(PolymerizationBenchBlockEntity::new));
    public static final DeferredBlock<MachineBlock> OPTICAL_POLISHING_BENCH =
            block("optical_polishing_bench", () -> new FloorInstrumentBlock(OpticalPolishingBenchBlockEntity::new));
    public static final DeferredBlock<MachineBlock> GLOVEBOX_ASSEMBLY_BENCH =
            block("glovebox_assembly_bench", () -> new FloorInstrumentBlock(GloveboxAssemblyBenchBlockEntity::new));

    // BlockEntityTypes
    public static final Supplier<BlockEntityType<CrystalFurnaceControllerBlockEntity>> FURNACE_ENTITY =
            ENTITIES.register("crystal_furnace_controller", () -> BlockEntityType.Builder
                    .of(CrystalFurnaceControllerBlockEntity::new, CRYSTAL_FURNACE_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<PolymerizationBenchBlockEntity>> POLYMER_ENTITY =
            ENTITIES.register("polymerization_bench", () -> BlockEntityType.Builder
                    .of(PolymerizationBenchBlockEntity::new, POLYMERIZATION_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<OpticalPolishingBenchBlockEntity>> OPTICAL_ENTITY =
            ENTITIES.register("optical_polishing_bench", () -> BlockEntityType.Builder
                    .of(OpticalPolishingBenchBlockEntity::new, OPTICAL_POLISHING_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<GloveboxAssemblyBenchBlockEntity>> GLOVEBOX_ENTITY =
            ENTITIES.register("glovebox_assembly_bench", () -> BlockEntityType.Builder
                    .of(GloveboxAssemblyBenchBlockEntity::new, GLOVEBOX_ASSEMBLY_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<McaSpectrometerBlockEntity>> MCA_ENTITY =
            ENTITIES.register("mca_spectrometer_controller", () -> BlockEntityType.Builder
                    .of(McaSpectrometerBlockEntity::new, MCA_SPECTROMETER.get()).build(null));
    public static final Supplier<BlockEntityType<GasTubeFabricatorBlockEntity>> GAS_FABRICATOR_ENTITY =
            ENTITIES.register("gas_tube_fabricator", () -> BlockEntityType.Builder
                    .of(GasTubeFabricatorBlockEntity::new, GAS_TUBE_FABRICATOR.get()).build(null));
    public static final Supplier<BlockEntityType<GasDetectorTestBenchBlockEntity>> GAS_BENCH_ENTITY =
            ENTITIES.register("gas_detector_test_bench", () -> BlockEntityType.Builder
                    .of(GasDetectorTestBenchBlockEntity::new, GAS_DETECTOR_TEST_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<HpgeCryostatBlockEntity>> HPGE_ENTITY =
            ENTITIES.register("hpge_cryostat_controller", () -> BlockEntityType.Builder
                    .of(HpgeCryostatBlockEntity::new, HPGE_CRYOSTAT.get()).build(null));
    public static final Supplier<BlockEntityType<CvdReactorBlockEntity>> CVD_REACTOR_ENTITY =
            ENTITIES.register("cvd_reactor_controller", () -> BlockEntityType.Builder
                    .of(CvdReactorBlockEntity::new, CVD_REACTOR_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<SemiconductorFabBenchBlockEntity>> SEMI_FAB_ENTITY =
            ENTITIES.register("semiconductor_fab_bench", () -> BlockEntityType.Builder
                    .of(SemiconductorFabBenchBlockEntity::new, SEMICONDUCTOR_FAB_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<SemiconductorTestBenchBlockEntity>> SEMI_BENCH_ENTITY =
            ENTITIES.register("semiconductor_test_bench", () -> BlockEntityType.Builder
                    .of(SemiconductorTestBenchBlockEntity::new, SEMICONDUCTOR_TEST_BENCH.get()).build(null));

    // Machine Menus
    public static final MachineMenu.Layout FURNACE_MENU = MachineMenu.Layout.sideBySide(
            "crystal_furnace_controller", 16,
            new Port(16, 191, s -> s.is(PURIFIED_HALIDE_SALT.get()) || s.is(RARE_EARTH_OXIDE.get())),
            new Port(44, 191, s -> s.is(THALLIUM_DOPANT.get()) || s.is(CERIUM_DOPANT.get())),
            new Port(72, 191, s -> s.is(INERT_GAS_CYLINDER.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout POLYMER_MENU = MachineMenu.Layout.sideBySide(
            "polymerization_bench", 10,
            new Port(16, 191, s -> s.is(PURIFIED_STYRENE.get())),
            new Port(44, 191, s -> s.is(ORGANIC_FLUOR_POWDER.get())),
            new Port(72, 191, s -> s.is(INERT_GAS_CYLINDER.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout OPTICAL_MENU = MachineMenu.Layout.sideBySide(
            "optical_polishing_bench", 10,
            new Port(22, 191, s -> s.is(SCINTILLATOR_INGOT.get())),
            new Port(58, 191, s -> s.is(BARIUM_SULFATE_COATING.get())),
            Port.output(112, 191));

    public static final MachineMenu.Layout GLOVEBOX_MENU = MachineMenu.Layout.sideBySide(
            "glovebox_assembly_bench", 12,
            new Port(14, 157, s -> s.is(SCINTILLATOR_INGOT.get())),
            new Port(40, 157, s -> s.is(PMT_TUBE.get()) || s.is(SIPM_SENSOR.get())),
            new Port(66, 157, s -> s.is(OPTICAL_SILICONE_GREASE.get())),
            new Port(92, 157, s -> s.is(HERMETIC_WINDOW_SEAL.get())),
            new Port(118, 157, s -> s.is(LIGHT_TIGHT_HOUSING.get())),
            Port.output(114, 193));

    public static final MachineMenu.Layout MCA_MENU = MachineMenu.Layout.sideBySide(
            "mca_spectrometer_controller", 12,
            new Port(16, 191, s -> s.is(DETECTOR_PROBE.get()) || s.is(LSC_VIAL.get()) || PulseAcquisition.accepts(s)),
            new Port(44, 191, s -> s.is(SampleContent.SAMPLE.get())),
            new Port(72, 191, s -> s.is(SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout GAS_FABRICATOR_MENU = MachineMenu.Layout.sideBySide(
            "gas_tube_fabricator", 12,
            new Port(14, 157, s -> s.is(GRAPHITE_CATHODE_SHELL.get()) || s.is(POLISHED_METAL_CYLINDER.get())),
            new Port(40, 157, s -> s.is(TUNGSTEN_ANODE_WIRE.get()) || s.is(MICA_ENTRANCE_WINDOW.get())),
            new Port(66, 157, s -> s.is(CERAMIC_FEEDTHROUGH.get())),
            new Port(92, 157, s -> s.is(GUARD_RING_ASSEMBLY.get())),
            new Port(118, 157, s -> s.is(INERT_GAS_CYLINDER.get()) || s.is(P10_GAS_CYLINDER.get())
                    || s.is(HALOGEN_QUENCH_GAS.get()) || s.is(ORGANIC_QUENCH_GAS.get())),
            Port.output(114, 193));

    public static final MachineMenu.Layout GAS_BENCH_MENU = MachineMenu.Layout.sideBySide(
            "gas_detector_test_bench", 12,
            new Port(16, 191, s -> s.is(GAS_DETECTOR_ASSEMBLY.get())),
            new Port(44, 191, s -> s.is(SampleContent.SAMPLE.get())),
            new Port(72, 191, s -> s.is(SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout HPGE_MENU = MachineMenu.Layout.sideBySide(
            "hpge_cryostat_controller", 12,
            new Port(16, 191, s -> s.is(LIQUID_NITROGEN_CANISTER.get())),
            new Port(44, 191, s -> s.is(SampleContent.SAMPLE.get())),
            new Port(72, 191, s -> s.is(SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout CVD_REACTOR_MENU = MachineMenu.Layout.sideBySide(
            "cvd_reactor_controller", 10,
            new Port(22, 191, s -> s.is(METHANE_HYDROGEN_GAS.get())),
            new Port(58, 191, s -> s.is(DIAMOND_SEED_SUBSTRATE.get())),
            Port.output(112, 191));

    public static final MachineMenu.Layout SEMI_FAB_MENU = MachineMenu.Layout.sideBySide(
            "semiconductor_fab_bench", 8,
            new Port(14, 157, s -> s.is(N_TYPE_SILICON_WAFER.get()) || s.is(HIGH_RESISTIVITY_SILICON_WAFER.get())
                    || s.is(SC_CVD_DIAMOND_WAFER.get()) || s.is(POLY_CVD_DIAMOND_WAFER.get())),
            new Port(40, 157, s -> s.is(GOLD_EVAPORATION_TARGET.get()) || s.is(DOPANT_IMPLANT_KIT.get())),
            new Port(66, 157, s -> s.is(SIO2_PASSIVATION_FILM.get())),
            new Port(92, 157, s -> s.is(GUARD_RING_ASSEMBLY.get())),
            new Port(118, 157, s -> s.is(CERAMIC_FEEDTHROUGH.get())),
            Port.output(114, 193));

    public static final MachineMenu.Layout SEMI_BENCH_MENU = MachineMenu.Layout.sideBySide(
            "semiconductor_test_bench", 8,
            new Port(16, 191, s -> s.is(SEMICONDUCTOR_DETECTOR.get())),
            new Port(44, 191, s -> s.is(SampleContent.SAMPLE.get())),
            new Port(72, 191, s -> s.is(SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    private DetectorContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(DetectorContent::capabilities);
    }

    public static void references(CreativeModeTab.Output output) {
        output.accept(LscVialItem.of(ScintillatorCrystalComponent.ideal(DetectorArchetype.LIQUID_SCINTILLATOR)));
        output.accept(DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)));
        output.accept(DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true)));
        output.accept(DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.NAI_TL, PhotodetectorType.PMT_BIALKALI, true)));
        output.accept(DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.BGO, PhotodetectorType.PMT_BIALKALI, true)));
        output.accept(DetectorProbeItem.of(DetectorProbeComponent.ideal(
                DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
        output.accept(HandheldGammaSpectrometerItem.withProbe(DetectorProbeComponent.ideal(
                DetectorArchetype.CSI_TL, PhotodetectorType.SIPM_ARRAY, true)));
        output.accept(GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.IONIZATION_CHAMBER, true)));
        output.accept(GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.PROPORTIONAL_COUNTER, true)));
        output.accept(GasDetectorItem.of(GasDetectorComponent.ideal(DetectorArchetype.GEIGER_MULLER, true)));
        output.accept(SemiconductorDetectorItem.of(SemiconductorDetectorComponent.ideal(DetectorArchetype.SBD_SILICON, true)));
        output.accept(SemiconductorDetectorItem.of(SemiconductorDetectorComponent.ideal(DetectorArchetype.SI_PIN, true)));
        output.accept(SemiconductorDetectorItem.of(SemiconductorDetectorComponent.ideal(DetectorArchetype.CVD_DIAMOND, true)));
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FURNACE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, FURNACE_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.energy()));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, FURNACE_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.gasTank(),false));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, POLYMER_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, POLYMER_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.gasTank(),false));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, OPTICAL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GLOVEBOX_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MCA_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GAS_FABRICATOR_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, GAS_FABRICATOR_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.gasTank(),false));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GAS_BENCH_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, HPGE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, HPGE_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.ln2Tank(),false));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CVD_REACTOR_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, CVD_REACTOR_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.energy()));
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, CVD_REACTOR_ENTITY.get(), (be, side) -> AutomationPorts.fluid(be,be.gasTank(),false));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SEMI_FAB_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SEMI_BENCH_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private static DeferredBlock<Block> solid(String name) {
        return block(name, () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5f, 8.0f)));
    }
}
