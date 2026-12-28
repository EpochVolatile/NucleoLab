package com.nucleolab.nobel;

import com.nucleolab.frontier.FrontierContent;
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
 * Milestone 12.0.0 Content Registry — Nobel Hall of Nuclear & Particle Physics:
 *  - Liquid-Hydrogen Bubble Chamber (+ 1:1 7x7x7 Superconducting Bubble Chamber structural window)
 *  - Super-Kamiokande & SNO Heavy-Water Neutrino Cherenkov Observatory (+ 1:1 15x15x15 Tank)
 *  - Mössbauer Recoilless Resonance & Pound–Rebka 19 m Gravitational Redshift Tower
 *  - Survival 1:1 Monumental Blueprint & Scale Inspector Tool (works on ALL 15 monumental facilities!)
 */
public final class NobelContent {
    // New Items
    public static final DeferredItem<BlueprintScaleInspectorItem> BLUEPRINT_SCALE_INSPECTOR =
            ITEMS.register("blueprint_scale_inspector", BlueprintScaleInspectorItem::new);
    public static final DeferredItem<Item> HEAVY_WATER_D2O_DRUM = simpleItem("heavy_water_d2o_drum");
    public static final DeferredItem<Item> CO57_MOSSBAUER_FOIL = simpleItem("co57_mossbauer_foil");

    // 1:1 Monumental Nobel Structural Blocks
    public static final DeferredBlock<Block> BUBBLE_CHAMBER_WINDOW = block("bubble_chamber_window",
            () -> new TransparentBlock(Properties.ofFullCopy(Blocks.GLASS).strength(2.5F, 8.0F).noOcclusion().lightLevel(s -> 5)));
    public static final DeferredBlock<Block> MOSSBAUER_TOWER_COLUMN = block("mossbauer_tower_column",
            () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));

    // 3 New Nobel Interactive Consoles
    public static final DeferredBlock<MachineBlock> BUBBLE_CHAMBER_CONSOLE =
            block("bubble_chamber_console", () -> new HallBlock(BubbleChamberBlockEntity::new));
    public static final DeferredBlock<MachineBlock> SOLAR_NEUTRINO_OBSERVATORY =
            block("solar_neutrino_observatory", () -> new HallBlock(SolarNeutrinoBlockEntity::new));
    public static final DeferredBlock<MachineBlock> MOSSBAUER_GRAVITY_TOWER =
            block("mossbauer_gravity_tower", () -> new HallBlock(MossbauerTowerBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<BubbleChamberBlockEntity>> BUBBLE_ENTITY =
            ENTITIES.register("bubble_chamber_console", () -> BlockEntityType.Builder
                    .of(BubbleChamberBlockEntity::new, BUBBLE_CHAMBER_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<SolarNeutrinoBlockEntity>> SOLAR_NEUTRINO_ENTITY =
            ENTITIES.register("solar_neutrino_observatory", () -> BlockEntityType.Builder
                    .of(SolarNeutrinoBlockEntity::new, SOLAR_NEUTRINO_OBSERVATORY.get()).build(null));
    public static final Supplier<BlockEntityType<MossbauerTowerBlockEntity>> MOSSBAUER_ENTITY =
            ENTITIES.register("mossbauer_gravity_tower", () -> BlockEntityType.Builder
                    .of(MossbauerTowerBlockEntity::new, MOSSBAUER_GRAVITY_TOWER.get()).build(null));

    // Menu Layouts
    public static final MachineMenu.Layout BUBBLE_MENU = MachineMenu.Layout.hall(
            "bubble_chamber_console", 5,
            new Port(18, 191, s -> s.is(FrontierContent.LIQUID_HYDROGEN_TANK.get())));

    public static final MachineMenu.Layout SOLAR_NEUTRINO_MENU = MachineMenu.Layout.hall(
            "solar_neutrino_observatory", 5,
            new Port(18, 191, s -> s.is(Items.WATER_BUCKET) || s.is(HEAVY_WATER_D2O_DRUM.get())),
            new Port(44, 191, s -> s.is(HEAVY_WATER_D2O_DRUM.get())));

    public static final MachineMenu.Layout MOSSBAUER_MENU = MachineMenu.Layout.hall(
            "mossbauer_gravity_tower", 5,
            new Port(18, 191, s -> s.is(CO57_MOSSBAUER_FOIL.get()) || s.is(SampleContent.SAMPLE.get())));

    private NobelContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(NobelContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BUBBLE_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SOLAR_NEUTRINO_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MOSSBAUER_ENTITY.get(), (be, s) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
