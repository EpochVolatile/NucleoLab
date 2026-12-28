package com.nucleolab.metrology;

import com.nucleolab.advanced.AdvancedContent;
import com.nucleolab.advanced.PassiveDosimeterBadgeItem;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.ic.IcContent;
import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.radiation.RadiationContent;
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
 * Milestone 6.0.0 Content Registry: Ionizing Radiation Metrology & Primary Standards
 * covering Dosimetry (FAIC, Graphite Cavity, Water Calorimeter, ISO 4037 Water Slab Phantom Rail),
 * Activity (4pi-beta-gamma Coincidence, 3-PMT TDCR LSC, 4pi-gamma Hospital Well Calibrator, HPGe Eu-152/TCS),
 * and Neutron Metrology (MnSO4 Bath, ISO 8529 Low-Scatter Shadow Cone Hall, Thermal Graphite Pile + Cd Ratio).
 */
public final class MetrologyContent {
    public static final Supplier<DataComponentType<CalibrationCertificateComponent>> CERT_DATA =
            COMPONENTS.register("calibration_certificate", () -> DataComponentType.<CalibrationCertificateComponent>builder()
                    .persistent(CalibrationCertificateComponent.CODEC)
                    .networkSynchronized(CalibrationCertificateComponent.STREAM_CODEC).build());

    // Items & Metrology Accessories
    public static final DeferredItem<CalibrationCertificateItem> CALIBRATION_CERTIFICATE =
            ITEMS.register("calibration_certificate", CalibrationCertificateItem::new);
    public static final DeferredItem<Item> ISO_WATER_PHANTOM = simpleItem("iso_water_phantom");
    public static final DeferredItem<Item> SHADOW_CONE_ASSEMBLY = simpleItem("shadow_cone_assembly");
    public static final DeferredItem<Item> CADMIUM_FOIL_COVER = simpleItem("cadmium_foil_cover");
    public static final DeferredItem<Item> MNSO4_BATH_SOLUTION = simpleItem("mnso4_bath_solution");
    public static final DeferredItem<Item> AMBE_NEUTRON_SOURCE = simpleItem("ambe_neutron_source");

    // 6 Metrology Standard Benches (2 Dosimetry + 2 Activity + 2 Neutron)
    public static final DeferredBlock<MachineBlock> DOSIMETRY_PRIMARY_STANDARD =
            block("dosimetry_primary_standard", () -> new StandardsDeskBlock(DosimetryStandardBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ISO_DOSIMETRY_RAIL =
            block("iso_dosimetry_rail", () -> new StandardsDeskBlock(IsoDosimetryRailBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ABSOLUTE_ACTIVITY_BENCH =
            block("absolute_activity_bench", () -> new StandardsDeskBlock(AbsoluteActivityBlockEntity::new));
    public static final DeferredBlock<MachineBlock> CLINICAL_CALIBRATOR_BENCH =
            block("clinical_calibrator_tcs_bench", () -> new StandardsDeskBlock(ClinicalCalibratorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> MANGANESE_BATH_TANK =
            block("manganese_bath_tank", () -> new StandardsDeskBlock(ManganeseBathBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NEUTRON_CALIBRATION_HALL =
            block("neutron_calibration_hall_bench", () -> new HallBlock(NeutronCalibrationBlockEntity::new));

    public static final Supplier<BlockEntityType<DosimetryStandardBlockEntity>> DOSIMETRY_STD_ENTITY =
            ENTITIES.register("dosimetry_primary_standard", () -> BlockEntityType.Builder
                    .of(DosimetryStandardBlockEntity::new, DOSIMETRY_PRIMARY_STANDARD.get()).build(null));
    public static final Supplier<BlockEntityType<IsoDosimetryRailBlockEntity>> ISO_RAIL_ENTITY =
            ENTITIES.register("iso_dosimetry_rail", () -> BlockEntityType.Builder
                    .of(IsoDosimetryRailBlockEntity::new, ISO_DOSIMETRY_RAIL.get()).build(null));
    public static final Supplier<BlockEntityType<AbsoluteActivityBlockEntity>> ABS_ACTIVITY_ENTITY =
            ENTITIES.register("absolute_activity_bench", () -> BlockEntityType.Builder
                    .of(AbsoluteActivityBlockEntity::new, ABSOLUTE_ACTIVITY_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<ClinicalCalibratorBlockEntity>> CLINICAL_CAL_ENTITY =
            ENTITIES.register("clinical_calibrator_tcs_bench", () -> BlockEntityType.Builder
                    .of(ClinicalCalibratorBlockEntity::new, CLINICAL_CALIBRATOR_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<ManganeseBathBlockEntity>> MNBATH_ENTITY =
            ENTITIES.register("manganese_bath_tank", () -> BlockEntityType.Builder
                    .of(ManganeseBathBlockEntity::new, MANGANESE_BATH_TANK.get()).build(null));
    public static final Supplier<BlockEntityType<NeutronCalibrationBlockEntity>> NEUTRON_CAL_ENTITY =
            ENTITIES.register("neutron_calibration_hall_bench", () -> BlockEntityType.Builder
                    .of(NeutronCalibrationBlockEntity::new, NEUTRON_CALIBRATION_HALL.get()).build(null));

    public static final MachineMenu.Layout DOSIMETRY_STD_MENU = MachineMenu.Layout.sideBySide(
            "dosimetry_primary_standard", 10,
            new Port(20, 191, s -> s.is(CALIBRATION_CERTIFICATE.get()) || s.is(DetectorContent.SPECTRUM_DATA_CARD.get())),
            Port.output(104, 191));

    public static final MachineMenu.Layout ISO_RAIL_MENU = MachineMenu.Layout.sideBySide(
            "iso_dosimetry_rail", 10,
            new Port(14, 191, s -> s.getItem() instanceof PassiveDosimeterBadgeItem
                    || s.is(RadiationContent.GEIGER.get()) || s.is(DetectorContent.GAS_DETECTOR_ASSEMBLY.get())
                    || s.is(RadiationContent.DOSIMETER.get())),
            new Port(44, 191, s -> s.is(ISO_WATER_PHANTOM.get())),
            new Port(74, 191, s -> s.is(CALIBRATION_CERTIFICATE.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout ABS_ACTIVITY_MENU = MachineMenu.Layout.sideBySide(
            "absolute_activity_bench", 10,
            new Port(16, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(DetectorContent.LSC_VIAL.get())),
            new Port(52, 191, s -> s.is(CALIBRATION_CERTIFICATE.get())),
            Port.output(108, 191));

    public static final MachineMenu.Layout CLINICAL_CAL_MENU = MachineMenu.Layout.sideBySide(
            "clinical_calibrator_tcs_bench", 10,
            new Port(16, 191, s -> s.is(SampleContent.SAMPLE.get())),
            new Port(52, 191, s -> s.is(CALIBRATION_CERTIFICATE.get())),
            Port.output(108, 191));

    public static final MachineMenu.Layout MNBATH_MENU = MachineMenu.Layout.sideBySide(
            "manganese_bath_tank", 10,
            new Port(14, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(AMBE_NEUTRON_SOURCE.get())),
            new Port(44, 191, s -> s.is(MNSO4_BATH_SOLUTION.get())),
            new Port(74, 191, s -> s.is(CALIBRATION_CERTIFICATE.get())),
            Port.output(114, 191));

    public static final MachineMenu.Layout NEUTRON_CAL_MENU = MachineMenu.Layout.hall(
            "neutron_calibration_hall_bench", 6,
            new Port(14, 191, s -> s.is(IcContent.HE3_NEUTRON_TUBE.get()) || s.is(IcContent.BF3_NEUTRON_TUBE.get())
                    || s.is(IcContent.GOLD_ACTIVATION_FOIL.get())),
            new Port(44, 191, s -> s.is(SHADOW_CONE_ASSEMBLY.get()) || s.is(CADMIUM_FOIL_COVER.get())),
            new Port(74, 191, s -> s.is(CALIBRATION_CERTIFICATE.get())),
            Port.output(114, 191));

    private MetrologyContent() {}

    public static void register(IEventBus bus) {
        ReferenceStation.values();
        bus.addListener(MetrologyContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DOSIMETRY_STD_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ISO_RAIL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ABS_ACTIVITY_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CLINICAL_CAL_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MNBATH_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NEUTRON_CAL_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
