package com.nucleolab.megascience;

import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.SampleContent;
import java.util.function.Supplier;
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
 * Milestone 8.0.0 Content Registry: Five Non-Fusion Megascience Facilities:
 *  1. Spallation Neutron Source (CSNS / SNS / ESS)
 *  2. Synchrotron Radiation Light Source & XFEL (SSRF / HEPS / LCLS)
 *  3. 1:1 Modular 6-Layer Onion Collider Hall (BEPC-II / LHC / CEPC)
 *  4. Deep Underground Low-Background Lab (CJPL / JUNO 20-kt Neutrino Sphere & PandaX Xe-136 Dark Matter TPC)
 *  5. LHAASO PeV Cosmic-Ray Array & HIAF/FRIB Radioactive Ion Beam / Superheavy Separator!
 */
public final class MegascienceContent {
    // 6 Megascience Core Hardware Items
    public static final DeferredItem<Item> TUNGSTEN_SPALLATION_TARGET = simpleItem("tungsten_spallation_target");
    public static final DeferredItem<Item> UNDULATOR_MAGNET_ARRAY = simpleItem("undulator_magnet_array");
    public static final DeferredItem<Item> ONION_SOLENOID_COIL = simpleItem("onion_solenoid_coil");
    public static final DeferredItem<Item> LIQUID_XENON_BOTTLE = simpleItem("liquid_xenon_bottle");
    public static final DeferredItem<Item> LHAASO_SCINTILLATOR_TILE = simpleItem("lhaaso_scintillator_tile");
    public static final DeferredItem<Item> CALCIUM48_ION_CAPSULE = simpleItem("calcium48_ion_capsule");

    // 5 Playable Megascience Facility Stations
    public static final DeferredBlock<MachineBlock> SPALLATION_NEUTRON_SOURCE =
            block("spallation_neutron_source", () -> new HallBlock(SpallationSourceBlockEntity::new));
    public static final DeferredBlock<MachineBlock> SYNCHROTRON_LIGHT_SOURCE =
            block("synchrotron_light_source", () -> new HallBlock(SynchrotronLightBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ONION_COLLIDER_HALL =
            block("onion_collider_hall", () -> new HallBlock(OnionColliderBlockEntity::new));
    public static final DeferredBlock<MachineBlock> DEEP_UNDERGROUND_LAB =
            block("deep_underground_lab", () -> new HallBlock(DeepUndergroundBlockEntity::new));
    public static final DeferredBlock<MachineBlock> COSMIC_RIB_OBSERVATORY =
            block("cosmic_rib_observatory", () -> new FloorInstrumentBlock(CosmicRibBlockEntity::new));

    public static final Supplier<BlockEntityType<SpallationSourceBlockEntity>> SPALLATION_ENTITY =
            ENTITIES.register("spallation_neutron_source", () -> BlockEntityType.Builder
                    .of(SpallationSourceBlockEntity::new, SPALLATION_NEUTRON_SOURCE.get()).build(null));
    public static final Supplier<BlockEntityType<SynchrotronLightBlockEntity>> LIGHT_SOURCE_ENTITY =
            ENTITIES.register("synchrotron_light_source", () -> BlockEntityType.Builder
                    .of(SynchrotronLightBlockEntity::new, SYNCHROTRON_LIGHT_SOURCE.get()).build(null));
    public static final Supplier<BlockEntityType<OnionColliderBlockEntity>> ONION_COLLIDER_ENTITY =
            ENTITIES.register("onion_collider_hall", () -> BlockEntityType.Builder
                    .of(OnionColliderBlockEntity::new, ONION_COLLIDER_HALL.get()).build(null));
    public static final Supplier<BlockEntityType<DeepUndergroundBlockEntity>> DEEP_LAB_ENTITY =
            ENTITIES.register("deep_underground_lab", () -> BlockEntityType.Builder
                    .of(DeepUndergroundBlockEntity::new, DEEP_UNDERGROUND_LAB.get()).build(null));
    public static final Supplier<BlockEntityType<CosmicRibBlockEntity>> COSMIC_RIB_ENTITY =
            ENTITIES.register("cosmic_rib_observatory", () -> BlockEntityType.Builder
                    .of(CosmicRibBlockEntity::new, COSMIC_RIB_OBSERVATORY.get()).build(null));

    public static final MachineMenu.Layout SPALLATION_MENU = MachineMenu.Layout.hall(
            "spallation_neutron_source", 6,
            new Port(20, 191, s -> s.is(TUNGSTEN_SPALLATION_TARGET.get())),
            new Port(56, 191, s -> s.is(DetectorContent.LIQUID_NITROGEN_CANISTER.get()) || s.is(Items.BLUE_ICE)),
            Port.output(106, 191));

    public static final MachineMenu.Layout LIGHT_SOURCE_MENU = MachineMenu.Layout.hall(
            "synchrotron_light_source", 6,
            new Port(20, 191, s -> s.is(UNDULATOR_MAGNET_ARRAY.get())),
            new Port(56, 191, s -> s.is(Items.DIAMOND) || s.is(Items.QUARTZ)),
            Port.output(106, 191));

    public static final MachineMenu.Layout ONION_COLLIDER_MENU = MachineMenu.Layout.hall(
            "onion_collider_hall", 6,
            new Port(14, 191, s -> s.is(AdvancedContent.SDD_XRF_PROBE.get()) || s.is(DetectorContent.SEMICONDUCTOR_DETECTOR.get())),
            new Port(44, 191, s -> s.is(AdvancedContent.GEM_TRIPLE_FOIL.get()) || s.is(AdvancedContent.MWPC_WIRE_PLANE.get())),
            new Port(74, 191, s -> s.is(DetectorContent.DETECTOR_PROBE.get()) || s.is(AdvancedContent.LABR3_DETECTOR_PROBE.get())),
            new Port(104, 191, s -> s.is(ONION_SOLENOID_COIL.get())));

    public static final MachineMenu.Layout DEEP_LAB_MENU = MachineMenu.Layout.hall(
            "deep_underground_lab", 6,
            new Port(18, 191, s -> s.is(DetectorContent.LSC_VIAL.get()) || s.is(LIQUID_XENON_BOTTLE.get())),
            new Port(54, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(DetectorContent.PMT_TUBE.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout COSMIC_RIB_MENU = MachineMenu.Layout.sideBySide(
            "cosmic_rib_observatory", 6,
            new Port(20, 191, s -> s.is(LHAASO_SCINTILLATOR_TILE.get()) || s.is(CALCIUM48_ION_CAPSULE.get())),
            new Port(56, 191, s -> s.is(DetectorContent.PMT_TUBE.get()) || s.is(SampleContent.SAMPLE.get())),
            Port.output(106, 191));

    private MegascienceContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(MegascienceContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SPALLATION_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LIGHT_SOURCE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ONION_COLLIDER_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DEEP_LAB_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, COSMIC_RIB_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
