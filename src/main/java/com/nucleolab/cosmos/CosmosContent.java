package com.nucleolab.cosmos;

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
 * Milestone 18.0.0 Cosmos, Antimatter & Multimessenger Astrophysics Registry
 * (20 Stages, 120 Achievements, 112 Guided Experiments, 70 Core Nuclides, 30 True 1:1 Monuments, 21-Mode Trophy!):
 *  - 1:1 11x9x11 CERN AD/ELENA & ALPHA-g Antihydrogen Gravity Drop Tower
 *  - 1:1 13x7x13 LIGO Laser Interferometer & GW170817 Kilonova r-Process Observatory
 *  - 1:1 11x9x11 Borexino Solar Core pp-Chain & CNO Catalytic Fusion Observatory
 *  - Survival Portable Magnetic Antimatter Containment Flask
 */
public final class CosmosContent {
    // Survival Tool & Kilonova Ingot
    public static final DeferredItem<AntimatterFlaskItem> ANTIMATTER_CONTAINMENT_FLASK =
            ITEMS.register("antimatter_containment_flask", AntimatterFlaskItem::new);
    public static final DeferredItem<Item> RPROCESS_KILONOVA_INGOT =
            ITEMS.registerSimpleItem("rprocess_kilonova_ingot", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> ANTIPROTON_DECELERATOR_RING = block("antiproton_decelerator_ring",
            () -> com.nucleolab.machine.EquipmentBlock.part("antiproton_decelerator_ring", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));
    public static final DeferredBlock<Block> LIGO_VACUUM_BEAM_TUBE = block("ligo_vacuum_beam_tube",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 8.0F)));
    public static final DeferredBlock<Block> BOREXINO_SCINTILLATOR_DOME = block("borexino_scintillator_dome",
            () -> new Block(Properties.ofFullCopy(Blocks.GLASS).strength(2.5F, 6.0F).noOcclusion()));

    // 3 New Cosmos & Antimatter Consoles
    public static final DeferredBlock<MachineBlock> ANTIMATTER_TRAP_CONSOLE =
            block("antimatter_trap_console", () -> new HallBlock(AntimatterTrapBlockEntity::new));
    public static final DeferredBlock<MachineBlock> GW_KILONOVA_CONSOLE =
            block("gw_kilonova_console", () -> new HallBlock(GwKilonovaBlockEntity::new));
    public static final DeferredBlock<MachineBlock> SOLAR_CORE_CONSOLE =
            block("solar_core_console", () -> new HallBlock(SolarCoreBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<AntimatterTrapBlockEntity>> ANTIMATTER_ENTITY =
            ENTITIES.register("antimatter_trap_console", () -> BlockEntityType.Builder
                    .of(AntimatterTrapBlockEntity::new, ANTIMATTER_TRAP_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<GwKilonovaBlockEntity>> GW_KILONOVA_ENTITY =
            ENTITIES.register("gw_kilonova_console", () -> BlockEntityType.Builder
                    .of(GwKilonovaBlockEntity::new, GW_KILONOVA_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<SolarCoreBlockEntity>> SOLAR_CORE_ENTITY =
            ENTITIES.register("solar_core_console", () -> BlockEntityType.Builder
                    .of(SolarCoreBlockEntity::new, SOLAR_CORE_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout ANTIMATTER_MENU = MachineMenu.Layout.hall(
            "antimatter_trap_console", 5,
            new Port(18, 191, s -> s.is(ANTIMATTER_CONTAINMENT_FLASK.get()) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout GW_KILONOVA_MENU = MachineMenu.Layout.hall(
            "gw_kilonova_console", 5,
            new Port(18, 191, s -> s.is(RPROCESS_KILONOVA_INGOT.get()) || s.is(Items.GOLD_INGOT) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout SOLAR_CORE_MENU = MachineMenu.Layout.hall(
            "solar_core_console", 5,
            new Port(18, 191, s -> s.is(Items.GLOWSTONE_DUST) || s.is(SampleContent.SAMPLE.get())));

    private CosmosContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(CosmosContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ANTIMATTER_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, GW_KILONOVA_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_CORE_ENTITY.get(), (be, s) -> be.automation());
    }
}
