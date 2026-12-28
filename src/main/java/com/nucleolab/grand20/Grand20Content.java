package com.nucleolab.grand20;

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
 * Milestone 20.0.0 Grand Sanctuary Registry
 * (22 Stages, 140 Achievements, 120 Guided Experiments, 75 Core Nuclides, 36 True 1:1 Monuments [Exact 6x6 BlueprintView!], 27-Mode Trophy!):
 *  - 1:1 11x9x11 LEGEND-1000 / CDEX-1T 0vbb Neutrinoless Double-Beta Ge-76 LAr Cryostat
 *  - 1:1 13x9x13 Deep-Space 1 MWe Nuclear Electric Propulsion (NEP) Xenon Hall/Ion Thruster Bay
 *  - 1:1 11x9x11 ITER 20 K Shattered-Pellet Disruption & Runaway-Electron Mitigation Bay (SPI)
 *  - Survival Nuclear Facility Diagnostics Survey Tablet & Enriched Ge-76 Crystal Boule
 */
public final class Grand20Content {
    // Survival Facility Diagnostics Tablet & Enriched Ge-76 Boule
    public static final DeferredItem<FacilitySurveyTabletItem> RADIATION_SURVEY_TABLET =
            ITEMS.register("radiation_survey_tablet", FacilitySurveyTabletItem::new);
    public static final DeferredItem<Item> ENRICHED_GE76_BOULE =
            ITEMS.registerSimpleItem("enriched_ge76_boule", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks (33 -> EXACT 36 True 1:1 Monuments!)
    public static final DeferredBlock<Block> ENRICHED_GE76_CRYOSTAT = block("enriched_ge76_cryostat",
            () -> com.nucleolab.machine.EquipmentBlock.part("enriched_ge76_cryostat", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F, 10.0F)));
    public static final DeferredBlock<Block> XENON_HALL_THRUSTER_RING = block("xenon_hall_thruster_ring",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));
    public static final DeferredBlock<Block> SHATTERED_PELLET_GUN_WALL = block("shattered_pellet_gun_wall",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F, 9.0F)));

    // 3 New Grand 20.0 Consoles
    public static final DeferredBlock<MachineBlock> DOUBLE_BETA_CONSOLE =
            block("double_beta_console", () -> new HallBlock(DoubleBetaBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NEP_THRUSTER_CONSOLE =
            block("nep_thruster_console", () -> new HallBlock(NepThrusterBlockEntity::new));
    public static final DeferredBlock<MachineBlock> DISRUPTION_SPI_CONSOLE =
            block("disruption_spi_console", () -> new HallBlock(DisruptionSpiBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<DoubleBetaBlockEntity>> DOUBLE_BETA_ENTITY =
            ENTITIES.register("double_beta_console", () -> BlockEntityType.Builder
                    .of(DoubleBetaBlockEntity::new, DOUBLE_BETA_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<NepThrusterBlockEntity>> NEP_THRUSTER_ENTITY =
            ENTITIES.register("nep_thruster_console", () -> BlockEntityType.Builder
                    .of(NepThrusterBlockEntity::new, NEP_THRUSTER_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<DisruptionSpiBlockEntity>> DISRUPTION_SPI_ENTITY =
            ENTITIES.register("disruption_spi_console", () -> BlockEntityType.Builder
                    .of(DisruptionSpiBlockEntity::new, DISRUPTION_SPI_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout DOUBLE_BETA_MENU = MachineMenu.Layout.hall(
            "double_beta_console", 5,
            new Port(18, 191, s -> s.is(ENRICHED_GE76_BOULE.get()) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout NEP_THRUSTER_MENU = MachineMenu.Layout.hall(
            "nep_thruster_console", 5,
            new Port(18, 191, s -> s.is(Items.BLUE_ICE) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout DISRUPTION_SPI_MENU = MachineMenu.Layout.hall(
            "disruption_spi_console", 5,
            new Port(18, 191, s -> s.is(Items.PACKED_ICE) || s.is(Items.BLUE_ICE) || s.is(SampleContent.SAMPLE.get())));

    private Grand20Content() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(Grand20Content::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DOUBLE_BETA_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NEP_THRUSTER_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DISRUPTION_SPI_ENTITY.get(), (be, s) -> be.automation());
    }
}
