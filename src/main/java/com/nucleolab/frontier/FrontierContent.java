package com.nucleolab.frontier;

import com.nucleolab.NucleoLab;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.nucleolab.NucleoLab.*;
import static net.minecraft.world.item.ArmorItem.Type.*;

/**
 * Milestone 10.0.0 Content Registry:
 *  - Lead-Borated Radiation Exosuit (4-piece γ/n composite armor) & Isotopic Survey Scanner
 *  - 24 True 1:1 Steve-Scale Monumental Multiblock Structural Blocks (Onion Collider, Gen-III+ Double Containment,
 *    2 K SRF LINAC / FODO Ring, 11 m Proton Gantry, JUNO Acrylic Sphere, UF6/PUREX Canyon, NERVA Rocket & Kilopower)
 *  - 5 Interactive Frontier Stations: NERVA Nuclear Thermal Rocket Test Stand, Kilopower Lunar Micro-Reactor,
 *    ADS Subcritical Minor-Actinide Transmuter, Interactive Nuclear Physics Quiz Terminal & 3D Hologram Trophy Pedestal!
 */
public final class FrontierContent {
    private static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> EXOSUIT_MATERIAL = ARMOR_MATERIALS.register("lead_exosuit",
            () -> new ArmorMaterial(Map.of(HELMET, 3, CHESTPLATE, 7, LEGGINGS, 6, BOOTS, 3), 14,
                    SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.of(Items.IRON_INGOT),
                    List.of(new ArmorMaterial.Layer(NucleoLab.id("lead_exosuit"))), 2.0f, 0.1f));

    // Lead-Borated Exosuit (attenuates α 100%, β 100%, γ 85%, n 75%)
    public static final DeferredItem<ArmorItem> EXOSUIT_HELMET = exosuit(HELMET);
    public static final DeferredItem<ArmorItem> EXOSUIT_CHESTPLATE = exosuit(CHESTPLATE);
    public static final DeferredItem<ArmorItem> EXOSUIT_LEGGINGS = exosuit(LEGGINGS);
    public static final DeferredItem<ArmorItem> EXOSUIT_BOOTS = exosuit(BOOTS);

    // Functional Survival Gear & Frontier Hardware Items
    public static final DeferredItem<IsotopicSurveyScannerItem> ISOTOPIC_SURVEY_SCANNER =
            ITEMS.register("isotopic_survey_scanner", IsotopicSurveyScannerItem::new);
    public static final DeferredItem<Item> CARBIDE_NTR_FUEL_ROD = simpleItem("carbide_ntr_fuel_rod");
    public static final DeferredItem<Item> LIQUID_HYDROGEN_TANK = simpleItem("liquid_hydrogen_tank");
    public static final DeferredItem<Item> MINOR_ACTINIDE_TARGET = simpleItem("minor_actinide_target");
    public static final DeferredItem<AcademicianMedallionItem> ACADEMICIAN_MEDALLION =
            ITEMS.register("academician_medallion", AcademicianMedallionItem::new);

    // 24 Monumental 1:1 Multiblock Structural Blocks
    // 1) 6-Layer Onion Collider Hall (11x11x13)
    public static final DeferredBlock<Block> VERTEX_SILICON_BARREL = metal("vertex_silicon_barrel");
    public static final DeferredBlock<Block> GEM_TRACKER_SHELL = metal("gem_tracker_shell");
    public static final DeferredBlock<Block> CRYSTAL_ECAL_RING = metal("crystal_ecal_ring");
    public static final DeferredBlock<Block> HADRON_HCAL_IRON = heavy("hadron_hcal_iron");
    public static final DeferredBlock<Block> SOLENOID_CRYOSTAT_RING = heavy("solenoid_cryostat_ring");
    public static final DeferredBlock<Block> MUON_CHAMBER_PLATE = metal("muon_chamber_plate");

    // 2) Gen-III+ Double Concrete Containment Building (15x17x15)
    public static final DeferredBlock<Block> CONTAINMENT_CONCRETE_DOME = heavy("containment_concrete_dome");
    public static final DeferredBlock<Block> STEEL_LINER_WALL = heavy("steel_liner_wall");
    public static final DeferredBlock<Block> PAR_RECOMBINER_UNIT = metal("par_recombiner_unit");
    public static final DeferredBlock<Block> CORE_CATCHER_CRUCIBLE = heavy("core_catcher_crucible");
    public static final DeferredBlock<Block> PRHR_GRAVITY_TANK = metal("prhr_gravity_tank");

    // 3) 2 K SRF LINAC Tunnel, FODO Synchrotron Ring & 11 m Proton Gantry
    public static final DeferredBlock<Block> SRF_CRYOMODULE_BLOCK = block("srf_cryomodule_block",
            () -> com.nucleolab.machine.EquipmentBlock.part("srf_cryomodule_block", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));
    public static final DeferredBlock<Block> FODO_DIPOLE_MAGNET = block("fodo_dipole_magnet",
            () -> com.nucleolab.machine.EquipmentBlock.part("fodo_dipole_magnet", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));
    public static final DeferredBlock<Block> RF_KLYSTRON_TOWER = block("rf_klystron_tower",
            () -> com.nucleolab.machine.EquipmentBlock.part("rf_klystron_tower", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));
    public static final DeferredBlock<Block> GANTRY_STEEL_DRUM = block("gantry_steel_drum",
            () -> com.nucleolab.machine.EquipmentBlock.part("gantry_steel_drum", Properties.ofFullCopy(Blocks.OBSIDIAN).strength(5.0F, 12.0F)));
    public static final DeferredBlock<Block> SUPERCONDUCTING_BENDING_MAGNET = block("superconducting_bending_magnet",
            () -> com.nucleolab.machine.EquipmentBlock.part("superconducting_bending_magnet", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));
    public static final DeferredBlock<Block> TREATMENT_COUCH_BLOCK = block("treatment_couch_block",
            () -> com.nucleolab.machine.EquipmentBlock.part("treatment_couch_block", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));

    // 4) Deep Underground JUNO Sphere & UF6/PUREX Canyon
    public static final DeferredBlock<TransparentBlock> ACRYLIC_VESSEL_SHELL = block("acrylic_vessel_shell",
            () -> new TransparentBlock(Properties.ofFullCopy(Blocks.GLASS).strength(2.0F).noOcclusion()));
    public static final DeferredBlock<Block> PMT_ARRAY_WALL = metal("pmt_array_wall");
    public static final DeferredBlock<Block> WATER_SHIELD_VETO_WALL = heavy("water_shield_veto_wall");
    public static final DeferredBlock<Block> CENTRIFUGE_ROTOR_COLUMN = metal("centrifuge_rotor_column");
    public static final DeferredBlock<Block> PUREX_PULSE_COLUMN = metal("purex_pulse_column");

    // 5) Space Rocket & Kilopower Structural Hardware
    public static final DeferredBlock<Block> NTR_GRAPHITE_NOZZLE = heavy("ntr_graphite_nozzle");
    public static final DeferredBlock<Block> SPACE_RADIATOR_PANEL = metal("space_radiator_panel");

    // 5 New Playable Interactive Frontier Stations
    public static final DeferredBlock<MachineBlock> NUCLEAR_ROCKET_TEST_STAND =
            block("nuclear_rocket_test_stand", () -> new HallBlock(NuclearRocketBlockEntity::new));
    public static final DeferredBlock<MachineBlock> KILOPOWER_SPACE_REACTOR =
            block("kilopower_space_reactor", () -> new FloorInstrumentBlock(KilopowerBlockEntity::new));
    public static final DeferredBlock<MachineBlock> ADS_TRANSMUTATION_CONSOLE =
            block("ads_transmutation_console", () -> new HallBlock(AdsTransmutationBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NUCLEAR_QUIZ_TERMINAL =
            block("nuclear_quiz_terminal", () -> new FloorInstrumentBlock(NuclearQuizBlockEntity::new));
    public static final DeferredBlock<NuclearTrophyBlock> NUCLEAR_TROPHY_PEDESTAL =
            block("nuclear_trophy_pedestal", NuclearTrophyBlock::new);

    public static final Supplier<BlockEntityType<NuclearRocketBlockEntity>> NUCLEAR_ROCKET_ENTITY =
            ENTITIES.register("nuclear_rocket_test_stand", () -> BlockEntityType.Builder
                    .of(NuclearRocketBlockEntity::new, NUCLEAR_ROCKET_TEST_STAND.get()).build(null));
    public static final Supplier<BlockEntityType<KilopowerBlockEntity>> KILOPOWER_ENTITY =
            ENTITIES.register("kilopower_space_reactor", () -> BlockEntityType.Builder
                    .of(KilopowerBlockEntity::new, KILOPOWER_SPACE_REACTOR.get()).build(null));
    public static final Supplier<BlockEntityType<AdsTransmutationBlockEntity>> ADS_ENTITY =
            ENTITIES.register("ads_transmutation_console", () -> BlockEntityType.Builder
                    .of(AdsTransmutationBlockEntity::new, ADS_TRANSMUTATION_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<NuclearQuizBlockEntity>> QUIZ_ENTITY =
            ENTITIES.register("nuclear_quiz_terminal", () -> BlockEntityType.Builder
                    .of(NuclearQuizBlockEntity::new, NUCLEAR_QUIZ_TERMINAL.get()).build(null));
    public static final Supplier<BlockEntityType<NuclearTrophyBlockEntity>> TROPHY_ENTITY =
            ENTITIES.register("nuclear_trophy_pedestal", () -> BlockEntityType.Builder
                    .of(NuclearTrophyBlockEntity::new, NUCLEAR_TROPHY_PEDESTAL.get()).build(null));

    public static final MachineMenu.Layout ROCKET_MENU = MachineMenu.Layout.hall(
            "nuclear_rocket_test_stand", 6,
            new Port(18, 191, s -> s.is(CARBIDE_NTR_FUEL_ROD.get())),
            new Port(54, 191, s -> s.is(LIQUID_HYDROGEN_TANK.get()) || s.is(Items.WATER_BUCKET)),
            Port.output(106, 191));

    public static final MachineMenu.Layout KILOPOWER_MENU = MachineMenu.Layout.sideBySide(
            "kilopower_space_reactor", 6,
            new Port(20, 191, s -> s.is(CARBIDE_NTR_FUEL_ROD.get()) || s.is(SPACE_RADIATOR_PANEL.asItem())),
            Port.output(106, 191));

    public static final MachineMenu.Layout ADS_MENU = MachineMenu.Layout.hall(
            "ads_transmutation_console", 6,
            new Port(18, 191, s -> s.is(MINOR_ACTINIDE_TARGET.get()) || s.is(SampleContent.SAMPLE.get())),
            new Port(54, 191, s -> s.is(Items.IRON_BLOCK) || s.is(Items.GOLD_INGOT)),
            Port.output(106, 191));

    public static final MachineMenu.Layout QUIZ_MENU = MachineMenu.Layout.sideBySide(
            "nuclear_quiz_terminal", 6,
            Port.output(106, 191));

    private FrontierContent() {}

    public static void register(IEventBus bus) {
        ARMOR_MATERIALS.register(bus);
        bus.addListener(FrontierContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, NUCLEAR_ROCKET_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, KILOPOWER_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ADS_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, QUIZ_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredBlock<Block> metal(String name) {
        return block(name, () -> new Block(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 6.0F)));
    }

    private static DeferredBlock<Block> heavy(String name) {
        return block(name, () -> new Block(Properties.ofFullCopy(Blocks.OBSIDIAN).strength(5.0F, 12.0F)));
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }

    private static DeferredItem<ArmorItem> exosuit(ArmorItem.Type type) {
        return ITEMS.register("exosuit_" + type.getName(), () ->
                new ArmorItem(EXOSUIT_MATERIAL, type, new Item.Properties().durability(type.getDurability(18))));
    }
}
