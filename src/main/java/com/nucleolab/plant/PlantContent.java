package com.nucleolab.plant;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

/**
 * Giant modular nuclear reactor vessels, animated CRDM drives, visible flowing coolant pipes,
 * centrifugal primary pumps, pressurizers, steam generators, intermediate sodium heat exchangers,
 * and MSR freeze-plug drain halls — sized to true Steve-scale industrial proportions (1 block = 1 m).
 */
public final class PlantContent {
    public static final DeferredBlock<PlantReactorControllerBlock> REACTOR_CONTROLLER =
            block("plant_reactor_controller", PlantReactorControllerBlock::new);
    public static final DeferredBlock<Block> VESSEL_HULL = solid("vessel_hull");
    public static final DeferredBlock<TransparentBlock> VESSEL_WINDOW = block("vessel_window",
            () -> new TransparentBlock(Properties.ofFullCopy(Blocks.GLASS).strength(4, 12).noOcclusion()));
    public static final DeferredBlock<Block> COOLANT_PORT = block("coolant_port",
            () -> com.nucleolab.machine.EquipmentBlock.part("coolant_port", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));

    public static final DeferredBlock<Block> FUEL_LEU = solid("fuel_column_leu");
    public static final DeferredBlock<Block> FUEL_MOX = solid("fuel_column_mox");
    public static final DeferredBlock<Block> FUEL_THORIUM_SALT = solid("fuel_column_thorium_salt");
    public static final DeferredBlock<Block> FUEL_NATURAL_U = solid("fuel_column_natural_u");
    public static final DeferredBlock<Block> FUEL_TRISO = solid("fuel_column_triso");
    public static final DeferredBlock<Block> FUEL_NAVAL_COMPACT = solid("fuel_column_naval_compact");
    public static final DeferredBlock<Block> FERTILE_BLANKET = solid("fertile_blanket_column");
    public static final DeferredBlock<Block> MOD_WATER = solid("moderator_water_column");
    public static final DeferredBlock<Block> MOD_HEAVY_WATER = solid("moderator_heavy_water_column");
    public static final DeferredBlock<Block> MOD_GRAPHITE = solid("moderator_graphite_column");

    public static final DeferredBlock<CrdmDriveBlock> CRDM_DRIVE = block("crdm_drive", CrdmDriveBlock::new);
    public static final DeferredBlock<CoolantPipeBlock> COOLANT_PIPE = block("coolant_pipe", CoolantPipeBlock::new);
    public static final DeferredBlock<CoolantPumpBlock> COOLANT_PUMP = block("coolant_pump", CoolantPumpBlock::new);
    public static final DeferredBlock<PressurizerBlock> PRESSURIZER = block("pressurizer_unit", PressurizerBlock::new);
    public static final DeferredBlock<Block> STEAM_GENERATOR = block("steam_generator_unit",
            () -> com.nucleolab.machine.EquipmentBlock.part("steam_generator_unit", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));
    public static final DeferredBlock<Block> INTERMEDIATE_HX = block("intermediate_hx_unit",
            () -> com.nucleolab.machine.EquipmentBlock.part("intermediate_hx_unit", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));
    public static final DeferredBlock<FreezePlugBlock> FREEZE_PLUG = block("freeze_plug_block", FreezePlugBlock::new);
    public static final DeferredBlock<Block> SALT_DRAIN_TANK = block("salt_drain_tank",
            () -> com.nucleolab.machine.EquipmentBlock.part("salt_drain_tank", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));
    public static final DeferredBlock<ProcessHeatReformerBlock> PROCESS_HEAT_REFORMER =
            block("process_heat_reformer", ProcessHeatReformerBlock::new);
    public static final DeferredBlock<OnlineRefuelMachineBlock> ONLINE_REFUEL_MACHINE =
            block("online_refuel_machine", OnlineRefuelMachineBlock::new);
    public static final DeferredBlock<Block> COOLANT_HEATER = block("coolant_heater_unit",
            () -> com.nucleolab.machine.EquipmentBlock.part("coolant_heater_unit", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));
    public static final DeferredItem<Item> HYDROGEN_CELL =
            ITEMS.registerSimpleItem("hydrogen_cell", new Item.Properties());

    // WP-17: Monumental 5x5x15..7x7x21 multi-stage rotating turbine-generator & 15x21x15 hyperbolic cooling tower
    public static final DeferredBlock<GiantTurbineControllerBlock> TURBINE_CONTROLLER =
            block("turbine_controller", GiantTurbineControllerBlock::new);
    public static final DeferredBlock<Block> TURBINE_CASING = solid("turbine_casing");
    public static final DeferredBlock<TransparentBlock> TURBINE_WINDOW = block("turbine_window",
            () -> new TransparentBlock(Properties.ofFullCopy(Blocks.GLASS).strength(4, 12).noOcclusion()));
    public static final DeferredBlock<Block> TURBINE_SHAFT = solid("turbine_shaft");
    public static final DeferredBlock<Block> TURBINE_BLADE = solid("turbine_blade_rotor");
    public static final DeferredBlock<Block> GENERATOR_COIL = solid("generator_coil_block");
    public static final DeferredBlock<Block> COOLING_TOWER_SHELL = solid("cooling_tower_shell");
    public static final DeferredBlock<CondenserBasinBlock> CONDENSER_BASIN =
            block("condenser_basin", CondenserBasinBlock::new);

    public static final Supplier<BlockEntityType<PlantReactorControllerBlockEntity>> REACTOR_ENTITY =
            ENTITIES.register("plant_reactor_controller", () -> BlockEntityType.Builder
                    .of(PlantReactorControllerBlockEntity::new, REACTOR_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<CrdmDriveBlockEntity>> CRDM_ENTITY =
            ENTITIES.register("crdm_drive", () -> BlockEntityType.Builder
                    .of(CrdmDriveBlockEntity::new, CRDM_DRIVE.get()).build(null));
    public static final Supplier<BlockEntityType<CoolantPipeBlockEntity>> PIPE_ENTITY =
            ENTITIES.register("coolant_pipe", () -> BlockEntityType.Builder
                    .of(CoolantPipeBlockEntity::new, COOLANT_PIPE.get()).build(null));
    public static final Supplier<BlockEntityType<CoolantPumpBlockEntity>> PUMP_ENTITY =
            ENTITIES.register("coolant_pump", () -> BlockEntityType.Builder
                    .of(CoolantPumpBlockEntity::new, COOLANT_PUMP.get()).build(null));
    public static final Supplier<BlockEntityType<PressurizerBlockEntity>> PRESSURIZER_ENTITY =
            ENTITIES.register("pressurizer_unit", () -> BlockEntityType.Builder
                    .of(PressurizerBlockEntity::new, PRESSURIZER.get()).build(null));
    public static final Supplier<BlockEntityType<FreezePlugBlockEntity>> FREEZE_PLUG_ENTITY =
            ENTITIES.register("freeze_plug_block", () -> BlockEntityType.Builder
                    .of(FreezePlugBlockEntity::new, FREEZE_PLUG.get()).build(null));
    public static final Supplier<BlockEntityType<GiantTurbineControllerBlockEntity>> TURBINE_ENTITY =
            ENTITIES.register("turbine_controller", () -> BlockEntityType.Builder
                    .of(GiantTurbineControllerBlockEntity::new, TURBINE_CONTROLLER.get()).build(null));
    public static final Supplier<BlockEntityType<CondenserBasinBlockEntity>> CONDENSER_ENTITY =
            ENTITIES.register("condenser_basin", () -> BlockEntityType.Builder
                    .of(CondenserBasinBlockEntity::new, CONDENSER_BASIN.get()).build(null));
    public static final Supplier<BlockEntityType<ProcessHeatReformerBlockEntity>> REFORMER_ENTITY =
            ENTITIES.register("process_heat_reformer", () -> BlockEntityType.Builder
                    .of(ProcessHeatReformerBlockEntity::new, PROCESS_HEAT_REFORMER.get()).build(null));
    public static final Supplier<BlockEntityType<OnlineRefuelMachineBlockEntity>> REFUELER_ENTITY =
            ENTITIES.register("online_refuel_machine", () -> BlockEntityType.Builder
                    .of(OnlineRefuelMachineBlockEntity::new, ONLINE_REFUEL_MACHINE.get()).build(null));

    public static final MachineMenu.Layout REACTOR_MENU = MachineMenu.Layout.sideBySide(
            "plant_reactor_controller", 24, Port.output(112, 191));
    public static final MachineMenu.Layout TURBINE_MENU = MachineMenu.Layout.display(
            "turbine_controller", 12);

    private PlantContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(PlantContent::capabilities);
        PlantPowerBridge.install(new PlantPowerBridge.Hook() {
            @Override public boolean isTurbineController(net.minecraft.world.level.block.state.BlockState state) {
                return state.is(TURBINE_CONTROLLER.get());
            }

            @Override public boolean isCondenserBasin(net.minecraft.world.level.block.state.BlockState state) {
                return state.is(CONDENSER_BASIN.get());
            }

            @Override public void collectTurbineExhaust(net.minecraft.server.level.ServerLevel level,
                                                        net.minecraft.core.BlockPos turbinePos,
                                                        java.util.ArrayDeque<net.minecraft.core.BlockPos> out,
                                                        java.util.HashSet<net.minecraft.core.BlockPos> seen) {
                if (turbinePos != null && level.isLoaded(turbinePos)
                        && level.getBlockEntity(turbinePos) instanceof GiantTurbineControllerBlockEntity be) {
                    var s = be.inspect();
                    for (var port : s.exhaustPorts()) {
                        if (seen.add(port)) out.add(port);
                    }
                }
            }

            @Override public int turbineStages(net.minecraft.server.level.ServerLevel level,
                                               net.minecraft.core.BlockPos turbinePos) {
                if (turbinePos != null && level.isLoaded(turbinePos)
                        && level.getBlockEntity(turbinePos) instanceof GiantTurbineControllerBlockEntity be) {
                    var s = be.inspect();
                    return s.valid() ? s.stages() : 0;
                }
                return 0;
            }

            @Override public boolean coolingTowerValid(net.minecraft.server.level.ServerLevel level,
                                                       net.minecraft.core.BlockPos basinPos) {
                if (basinPos != null && level.isLoaded(basinPos)
                        && level.getBlockEntity(basinPos) instanceof CondenserBasinBlockEntity be) {
                    return be.inspect().valid();
                }
                return false;
            }

            @Override public void syncPowerIsland(net.minecraft.server.level.ServerLevel level,
                                                  net.minecraft.core.BlockPos turbinePos,
                                                  net.minecraft.core.BlockPos basinPos,
                                                  com.nucleolab.physics.plant.PowerIslandState island,
                                                  com.nucleolab.physics.plant.CoolantType coolant, boolean running, boolean step) {
                if (turbinePos != null && level.isLoaded(turbinePos)
                        && level.getBlockEntity(turbinePos) instanceof GiantTurbineControllerBlockEntity tb) {
                    tb.receiveIslandUpdate(level, island, coolant, running, basinPos != null, step);
                }
                if (basinPos != null && level.isLoaded(basinPos)
                        && level.getBlockEntity(basinPos) instanceof CondenserBasinBlockEntity cb) {
                    cb.syncPlume((float) island.coolingPlumeIntensity());
                }
            }
        });
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REACTOR_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, REFORMER_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, TURBINE_ENTITY.get(), (be, side) -> AutomationPorts.energy(be,be.energy()));
    }

    private static DeferredBlock<Block> solid(String id) {
        return block(id, () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4, 12)));
    }
}
