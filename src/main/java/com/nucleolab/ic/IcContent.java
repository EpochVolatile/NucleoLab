package com.nucleolab.ic;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

/**
 * Milestone 5.0.0 Content Registry: Neutron Detectors, Modular NIM Nuclear Electronics,
 * and Safety-Grade Nuclear Instrumentation & Control (I&C) Modules.
 */
public final class IcContent {
    public static final Supplier<DataComponentType<IcLinkComponent>> IC_LINK_DATA =
            COMPONENTS.register("ic_link", () -> DataComponentType.<IcLinkComponent>builder()
                    .persistent(IcLinkComponent.CODEC)
                    .networkSynchronized(IcLinkComponent.STREAM_CODEC).build());

    // WP-42 Neutron Detectors & Modular NIM Crate Items
    public static final DeferredItem<Item> HE3_NEUTRON_TUBE = simpleItem("he3_neutron_tube");
    public static final DeferredItem<Item> BF3_NEUTRON_TUBE = simpleItem("bf3_neutron_tube");
    public static final DeferredItem<Item> FISSION_CHAMBER_PROBE = simpleItem("fission_chamber_probe");
    public static final DeferredItem<Item> CLYC_PSD_PROBE = simpleItem("clyc_psd_probe");
    public static final DeferredItem<Item> GOLD_ACTIVATION_FOIL = simpleItem("gold_activation_foil");
    public static final DeferredItem<Item> BONNER_SPHERE_PE = simpleItem("bonner_sphere_pe");
    public static final DeferredItem<Item> NIM_HV_MODULE = simpleItem("nim_hv_module");
    public static final DeferredItem<Item> NIM_SHAPING_AMP_MODULE = simpleItem("nim_shaping_amp_module");
    public static final DeferredItem<Item> NIM_COINCIDENCE_MODULE = simpleItem("nim_coincidence_module");
    public static final DeferredItem<IcSignalCableItem> IC_SIGNAL_CABLE =
            ITEMS.register("ic_signal_cable", IcSignalCableItem::new);

    // WP-42 Neutron & NIM Benches
    public static final DeferredBlock<MachineBlock> NEUTRON_DETECTOR_BENCH =
            block("neutron_detector_bench", () -> new FloorInstrumentBlock(NeutronDetectorBenchBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NIM_ELECTRONICS_CRATE =
            block("nim_electronics_crate", () -> new com.nucleolab.machine.LabFixtures.Bin(NimCrateBlockEntity::new));

    // WP-43 Safety-Grade Nuclear I&C Modules & Live Facility Coupling
    public static final DeferredBlock<MachineBlock> RPS_VOTING_CABINET =
            block("rps_voting_cabinet", () -> new FloorInstrumentBlock(RpsVotingCabinetBlockEntity::new));
    public static final DeferredBlock<MachineBlock> AUTO_CRDM_CONTROLLER =
            block("auto_crdm_controller", () -> new FloorInstrumentBlock(AutoCrdmControllerBlockEntity::new));
    public static final DeferredBlock<AreaRadiationMonitorBlock> AREA_RADIATION_MONITOR =
            block("area_radiation_monitor", AreaRadiationMonitorBlock::new);
    public static final DeferredBlock<MachineBlock> CONTROL_ROOM_CONSOLE =
            block("control_room_console", () -> new FloorInstrumentBlock(ControlRoomConsoleBlockEntity::new));

    public static final Supplier<BlockEntityType<NeutronDetectorBenchBlockEntity>> NEUTRON_BENCH_ENTITY =
            ENTITIES.register("neutron_detector_bench", () -> BlockEntityType.Builder
                    .of(NeutronDetectorBenchBlockEntity::new, NEUTRON_DETECTOR_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<NimCrateBlockEntity>> NIM_CRATE_ENTITY =
            ENTITIES.register("nim_electronics_crate", () -> BlockEntityType.Builder
                    .of(NimCrateBlockEntity::new, NIM_ELECTRONICS_CRATE.get()).build(null));
    public static final Supplier<BlockEntityType<RpsVotingCabinetBlockEntity>> RPS_ENTITY =
            ENTITIES.register("rps_voting_cabinet", () -> BlockEntityType.Builder
                    .of(RpsVotingCabinetBlockEntity::new, RPS_VOTING_CABINET.get()).build(null));
    public static final Supplier<BlockEntityType<AutoCrdmControllerBlockEntity>> AUTO_CRDM_ENTITY =
            ENTITIES.register("auto_crdm_controller", () -> BlockEntityType.Builder
                    .of(AutoCrdmControllerBlockEntity::new, AUTO_CRDM_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<AreaRadiationMonitorBlockEntity>> ARM_ENTITY =
            ENTITIES.register("area_radiation_monitor", () -> BlockEntityType.Builder
                    .of(AreaRadiationMonitorBlockEntity::new, AREA_RADIATION_MONITOR.get()).build(null));
    public static final Supplier<BlockEntityType<ControlRoomConsoleBlockEntity>> CONTROL_ROOM_ENTITY =
            ENTITIES.register("control_room_console", () -> BlockEntityType.Builder
                    .of(ControlRoomConsoleBlockEntity::new, CONTROL_ROOM_CONSOLE.get()).build(null));

    public static final MachineMenu.Layout NEUTRON_BENCH_MENU = MachineMenu.Layout.sideBySide(
            "neutron_detector_bench", 8,
            new Port(16, 191, s -> s.is(HE3_NEUTRON_TUBE.get()) || s.is(BF3_NEUTRON_TUBE.get())
                    || s.is(FISSION_CHAMBER_PROBE.get()) || s.is(CLYC_PSD_PROBE.get())
                    || s.is(GOLD_ACTIVATION_FOIL.get())),
            new Port(44, 191, s -> s.is(BONNER_SPHERE_PE.get())),
            new Port(72, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout NIM_CRATE_MENU = MachineMenu.Layout.sideBySide(
            "nim_electronics_crate", 8,
            new Port(14, 157, s -> s.is(NIM_HV_MODULE.get())),
            new Port(40, 157, s -> s.is(NIM_SHAPING_AMP_MODULE.get())),
            new Port(66, 157, s -> s.is(NIM_COINCIDENCE_MODULE.get())),
            new Port(92, 157, s -> NimCrateBlockEntity.archetypeFromStack(s) != null),
            new Port(118, 157, s -> NimCrateBlockEntity.archetypeFromStack(s) != null),
            new Port(114, 193, s -> s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout RPS_MENU = MachineMenu.Layout.sideBySide(
            "rps_voting_cabinet", 8,
            new Port(22, 191, RpsVotingCabinetBlockEntity::isValidChannelDetector),
            new Port(62, 191, RpsVotingCabinetBlockEntity::isValidChannelDetector),
            new Port(102, 191, RpsVotingCabinetBlockEntity::isValidChannelDetector));

    public static final MachineMenu.Layout AUTO_CRDM_MENU = MachineMenu.Layout.sideBySide(
            "auto_crdm_controller", 8,
            new Port(62, 191, s -> AutoCrdmControllerBlockEntity.mountedNisArchetype(s) != null));

    public static final MachineMenu.Layout ARM_MENU = MachineMenu.Layout.sideBySide(
            "area_radiation_monitor", 8,
            new Port(62, 191, RpsVotingCabinetBlockEntity::isValidChannelDetector));

    public static final MachineMenu.Layout CONTROL_ROOM_MENU = MachineMenu.Layout.sideBySide(
            "control_room_console", 9,
            new Port(36, 191, s -> s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(90, 191));

    private IcContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(IcContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NEUTRON_BENCH_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NIM_CRATE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RPS_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AUTO_CRDM_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ARM_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONTROL_ROOM_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
