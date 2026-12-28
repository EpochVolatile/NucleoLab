package com.nucleolab.engfrontier;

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
 * Milestone 19.0.0 Nuclear Engineering Frontier Hall Registry
 * (21 Stages, 130 Achievements, 116 Guided Experiments, 72 Core Nuclides, 33 True 1:1 Monuments, 24-Mode Trophy!):
 *  - 1:1 11x9x11 18 MeV H- Stripper-Foil Medical Radioisotope Cyclotron Vault
 *  - 1:1 11x9x11 Thorium FLiBe Molten-Salt Chemistry, Redox & Online Xe-135 He-Sparging Loop
 *  - 1:1 11x9x11 Tokamak Tungsten Monoblock Divertor Radiative Detachment & RMP ELM Testbed
 *  - Survival Digital ALARA Wristwatch Dosimeter & 99.99% 7Li-Enriched FLiBe Salt
 */
public final class EngFrontierContent {
    // Survival ALARA Tool & Enriched Molten Salt Material
    public static final DeferredItem<RadDosimeterWatchItem> RAD_DOSIMETER_WATCH =
            ITEMS.register("rad_dosimeter_watch", RadDosimeterWatchItem::new);
    public static final DeferredItem<Item> FLIBE_ENRICHED_SALT =
            ITEMS.registerSimpleItem("flibe_enriched_salt", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> CYCLOTRON_SELF_SHIELD_WALL = block("cyclotron_self_shield_wall",
            () -> new Block(Properties.ofFullCopy(Blocks.STONE_BRICKS).strength(4.0F, 10.0F)));
    public static final DeferredBlock<Block> HASTELLOY_SALT_VESSEL = block("hastelloy_salt_vessel",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(4.0F, 9.0F)));
    public static final DeferredBlock<Block> TUNGSTEN_MONOBLOCK_TILE = block("tungsten_monoblock_tile",
            () -> new Block(Properties.ofFullCopy(Blocks.NETHERITE_BLOCK).strength(5.0F, 12.0F)));

    // 3 New Engineering Frontier Consoles
    public static final DeferredBlock<MachineBlock> MEDICAL_CYCLOTRON_CONSOLE =
            block("medical_cyclotron_vault_console", () -> new HallBlock(MedicalCyclotronBlockEntity::new));
    public static final DeferredBlock<MachineBlock> MSR_CHEMISTRY_CONSOLE =
            block("msr_chemistry_console", () -> new HallBlock(MsrChemistryBlockEntity::new));
    public static final DeferredBlock<MachineBlock> DIVERTOR_PLASMA_CONSOLE =
            block("divertor_plasma_console", () -> new HallBlock(DivertorPlasmaBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<MedicalCyclotronBlockEntity>> MEDICAL_CYCLOTRON_ENTITY =
            ENTITIES.register("medical_cyclotron_vault_console", () -> BlockEntityType.Builder
                    .of(MedicalCyclotronBlockEntity::new, MEDICAL_CYCLOTRON_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<MsrChemistryBlockEntity>> MSR_CHEMISTRY_ENTITY =
            ENTITIES.register("msr_chemistry_console", () -> BlockEntityType.Builder
                    .of(MsrChemistryBlockEntity::new, MSR_CHEMISTRY_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<DivertorPlasmaBlockEntity>> DIVERTOR_PLASMA_ENTITY =
            ENTITIES.register("divertor_plasma_console", () -> BlockEntityType.Builder
                    .of(DivertorPlasmaBlockEntity::new, DIVERTOR_PLASMA_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout MEDICAL_CYCLOTRON_MENU = MachineMenu.Layout.hall(
            "medical_cyclotron_vault_console", 6,
            new Port(18, 191, s -> s.is(RAD_DOSIMETER_WATCH.get()) || s.is(Items.WATER_BUCKET) || s.is(SampleContent.SAMPLE.get())),
            Port.output(106,191));

    public static final MachineMenu.Layout MSR_CHEMISTRY_MENU = MachineMenu.Layout.hall(
            "msr_chemistry_console", 5,
            new Port(18, 191, s -> s.is(FLIBE_ENRICHED_SALT.get()) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout DIVERTOR_PLASMA_MENU = MachineMenu.Layout.hall(
            "divertor_plasma_console", 5,
            new Port(18, 191, s -> s.is(TUNGSTEN_MONOBLOCK_TILE.asItem()) || s.is(SampleContent.SAMPLE.get())));

    private EngFrontierContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(EngFrontierContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MEDICAL_CYCLOTRON_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MSR_CHEMISTRY_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DIVERTOR_PLASMA_ENTITY.get(), (be, s) -> be.automation());
    }
}
