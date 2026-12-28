package com.nucleolab.applied;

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
 * Milestone 14.0.0 Content Registry — Applied Nuclear Industry, Radon Safety & Deep-Space RTG Assembly Bay:
 *  - 1:1 11x9x11 Industrial Co-60 Panoramic Gamma Sterilization & Irradiation Plant
 *  - Indoor Radon-222 Mitigation & Lung-Dose ALARA Lab
 *  - 1:1 9x7x9 Interplanetary MMRTG & Stirling Thermal-Vacuum Test Chamber
 *  - Survival Handheld Ir-192 Industrial Gamma Radiography Camera (6 m wall/void/ore penetration NDT!)
 */
public final class AppliedContent {
    // New Items
    public static final DeferredItem<GammaRadiographyCameraItem> GAMMA_RADIOGRAPHY_CAMERA =
            ITEMS.register("gamma_radiography_camera", GammaRadiographyCameraItem::new);
    public static final DeferredItem<Item> GPHS_PU238_MODULE =
            ITEMS.registerSimpleItem("gphs_pu238_module", new Item.Properties());

    // 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> IRRADIATOR_MAZE_CONCRETE = block("irradiator_maze_concrete",
            () -> new Block(Properties.ofFullCopy(Blocks.GRAY_CONCRETE).strength(4.0F, 12.0F)));
    public static final DeferredBlock<Block> THERMAL_VAC_CHAMBER_WALL = block("thermal_vac_chamber_wall",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));

    // 3 New Applied Nuclear Consoles
    public static final DeferredBlock<MachineBlock> INDUSTRIAL_IRRADIATOR_CONSOLE =
            block("industrial_irradiator_console", () -> new HallBlock(IndustrialIrradiatorBlockEntity::new));
    public static final DeferredBlock<MachineBlock> RADON_MITIGATION_BENCH =
            block("radon_mitigation_bench", () -> new MachineBlock(RadonMitigationBlockEntity::new));
    public static final DeferredBlock<MachineBlock> SPACE_RTG_BAY_CONSOLE =
            block("space_rtg_bay_console", () -> new HallBlock(SpaceRtgBayBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<IndustrialIrradiatorBlockEntity>> IRRADIATOR_ENTITY =
            ENTITIES.register("industrial_irradiator_console", () -> BlockEntityType.Builder
                    .of(IndustrialIrradiatorBlockEntity::new, INDUSTRIAL_IRRADIATOR_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<RadonMitigationBlockEntity>> RADON_ENTITY =
            ENTITIES.register("radon_mitigation_bench", () -> BlockEntityType.Builder
                    .of(RadonMitigationBlockEntity::new, RADON_MITIGATION_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<SpaceRtgBayBlockEntity>> RTG_BAY_ENTITY =
            ENTITIES.register("space_rtg_bay_console", () -> BlockEntityType.Builder
                    .of(SpaceRtgBayBlockEntity::new, SPACE_RTG_BAY_CONSOLE.get()).build(null));

    // Menu Layouts
    public static final MachineMenu.Layout IRRADIATOR_MENU = MachineMenu.Layout.hall(
            "industrial_irradiator_console", 5,
            new Port(18, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(Items.APPLE) || s.is(Items.PAPER) || s.is(Items.GLASS_BOTTLE)));

    public static final MachineMenu.Layout RADON_MENU = MachineMenu.Layout.sideBySide(
            "radon_mitigation_bench", 5,
            new Port(18, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(Items.GRANITE) || s.is(Items.COBBLESTONE)));

    public static final MachineMenu.Layout RTG_BAY_MENU = MachineMenu.Layout.hall(
            "space_rtg_bay_console", 6,
            new Port(18, 191, s -> s.is(GPHS_PU238_MODULE.get()) || s.is(SampleContent.SAMPLE.get())));

    private AppliedContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(AppliedContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, IRRADIATOR_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RADON_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, RTG_BAY_ENTITY.get(), (be, s) -> be.automation());
    }
}
