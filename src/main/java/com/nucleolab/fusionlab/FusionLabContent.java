package com.nucleolab.fusionlab;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

import static com.nucleolab.NucleoLab.*;

/**
 * 1:1 realistic Steve-scale (1 block = 1 m) Magnetic Confinement Fusion experimental facility
 * blocks: monumental cryostat hull, LTS/HTS/Copper/Stellarator magnets, central solenoid,
 * tungsten divertor, NBI/RF heating injectors, and 4.2 K cryo-plant units.
 */
public final class FusionLabContent {
    public static final DeferredBlock<FusionFacilityControllerBlock> CONTROLLER =
            block("fusion_facility_controller", FusionFacilityControllerBlock::new);
    public static final DeferredBlock<Block> CRYOSTAT_WALL = solid("fusion_cryostat_wall");
    public static final DeferredBlock<Block> TOROIDAL_COIL = block("fusion_toroidal_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("fusion_toroidal_coil", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> HTS_COIL = block("hts_rebco_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("hts_rebco_coil", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> COPPER_COIL = block("copper_tf_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("copper_tf_coil", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> STELLARATOR_COIL = block("twisted_stellarator_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("twisted_stellarator_coil", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> CENTRAL_SOLENOID = block("central_solenoid_block",
            () -> com.nucleolab.machine.EquipmentBlock.part("central_solenoid_block", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> TUNGSTEN_DIVERTOR = block("tungsten_divertor_block",
            () -> com.nucleolab.machine.EquipmentBlock.part("tungsten_divertor_block", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> NBI_INJECTOR = block("nbi_heating_injector",
            () -> new HeatingBench(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> CRYO_PLANT = block("cryo_plant_unit",
            () -> com.nucleolab.machine.EquipmentBlock.part("cryo_plant_unit", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));

    // WP-28: 1:1 11x11x11 Laser ICF Target Chamber Sphere (NIF / SG-III / LMJ)
    public static final DeferredBlock<LaserIcfControllerBlock> LASER_ICF_CONTROLLER =
            block("laser_icf_controller", LaserIcfControllerBlock::new);
    public static final DeferredBlock<Block> TARGET_CHAMBER_HULL = solid("target_chamber_hull");
    public static final DeferredBlock<Block> LASER_BEAMLINE_PORT = block("laser_beamline_port",
            () -> com.nucleolab.machine.EquipmentBlock.part("laser_beamline_port", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> HOHLRAUM_PEDESTAL = block("hohlraum_target_pedestal",
            () -> com.nucleolab.machine.EquipmentBlock.part("hohlraum_target_pedestal", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> CAPACITOR_BANK = block("pulsed_capacitor_bank",
            () -> com.nucleolab.machine.EquipmentBlock.part("pulsed_capacitor_bank", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));

    // WP-29: 13x7x13 Sandia Z-Pinch Radial Deck & 15x9x13 CRAFT Engineering Platform
    public static final DeferredBlock<ZPinchControllerBlock> Z_PINCH_CONTROLLER =
            block("z_pinch_controller", ZPinchControllerBlock::new);
    public static final DeferredBlock<Block> MARX_TRANSMISSION_LINE = block("marx_transmission_line",
            () -> com.nucleolab.machine.EquipmentBlock.part("marx_transmission_line", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> Z_PINCH_WIRE_ARRAY = block("z_pinch_wire_array",
            () -> com.nucleolab.machine.EquipmentBlock.part("z_pinch_wire_array", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<CraftPlatformControllerBlock> CRAFT_CONTROLLER =
            block("craft_platform_controller", CraftPlatformControllerBlock::new);
    public static final DeferredBlock<Block> MAGNET_QUENCH_BAY = block("magnet_quench_bay",
            () -> com.nucleolab.machine.EquipmentBlock.part("magnet_quench_bay", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> DIVERTOR_HEAT_TESTBED = block("divertor_heat_testbed",
            () -> com.nucleolab.machine.EquipmentBlock.part("divertor_heat_testbed", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    public static final DeferredBlock<Block> BLANKET_BREEDING_RIG = block("blanket_breeding_rig",
            () -> com.nucleolab.machine.EquipmentBlock.part("blanket_breeding_rig", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));

    public static final Supplier<BlockEntityType<FusionFacilityControllerBlockEntity>> ENTITY =
            ENTITIES.register("fusion_facility_controller", () -> BlockEntityType.Builder
                    .of(FusionFacilityControllerBlockEntity::new, CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<LaserIcfControllerBlockEntity>> LASER_ICF_ENTITY =
            ENTITIES.register("laser_icf_controller", () -> BlockEntityType.Builder
                    .of(LaserIcfControllerBlockEntity::new, LASER_ICF_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<ZPinchControllerBlockEntity>> Z_PINCH_ENTITY =
            ENTITIES.register("z_pinch_controller", () -> BlockEntityType.Builder
                    .of(ZPinchControllerBlockEntity::new, Z_PINCH_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<CraftPlatformControllerBlockEntity>> CRAFT_ENTITY =
            ENTITIES.register("craft_platform_controller", () -> BlockEntityType.Builder
                    .of(CraftPlatformControllerBlockEntity::new, CRAFT_CONTROLLER.get()).build(null));

    public static final MachineMenu.Layout MENU = MachineMenu.Layout.sideBySide(
            "fusion_facility_controller", 24,
            new Port(19, 191, s -> s.is(FusionContent.DEUTERIUM.get())),
            new Port(62, 191, s -> s.is(FusionContent.DEUTERIUM.get())
                    || s.is(FusionContent.TRITIUM.get())
                    || s.is(FusionContent.HELIUM3.get())),
            Port.output(112, 191)).fusion();
    public static final MachineMenu.Layout LASER_ICF_MENU = MachineMenu.Layout.sideBySide(
            "laser_icf_controller", 16,
            new Port(19, 191, s -> s.is(FusionContent.DEUTERIUM.get())),
            new Port(62, 191, s -> s.is(FusionContent.DEUTERIUM.get())
                    || s.is(FusionContent.TRITIUM.get())
                    || s.is(FusionContent.HELIUM3.get()))).fusion();
    public static final MachineMenu.Layout Z_PINCH_MENU = MachineMenu.Layout.sideBySide(
            "z_pinch_controller", 14,
            new Port(19, 191, s -> s.is(FusionContent.DEUTERIUM.get())),
            new Port(62, 191, s -> s.is(FusionContent.DEUTERIUM.get())
                    || s.is(FusionContent.TRITIUM.get())
                    || s.is(FusionContent.HELIUM3.get()))).fusion();
    public static final MachineMenu.Layout CRAFT_MENU = MachineMenu.Layout.display(
            "craft_platform_controller", 14).fusion();

    private FusionLabContent() {}

    public static void register(IEventBus bus) {
        FusionAuxiliary.Port.values();
        WestPulseNet.bind(bus);
        bus.addListener(FusionLabContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.energy()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, LASER_ICF_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, LASER_ICF_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.energy()));
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, Z_PINCH_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, Z_PINCH_ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.energy()));
    }

    private static DeferredBlock<Block> solid(String name) {
        return block(name, () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.5f, 12.0f)));
    }
}
