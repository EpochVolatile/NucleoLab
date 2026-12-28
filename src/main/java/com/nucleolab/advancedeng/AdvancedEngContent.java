package com.nucleolab.advancedeng;

import com.nucleolab.fuel.FuelContent;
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
 * Milestone 9.0.0 Ultimate Edition Content Registry:
 *  1. Closed Nuclear Fuel Cycle (UF6 SWU Centrifuge Cascade + PUREX TBP MOX + Deep Geological Repository)
 *  2. Defense-in-Depth Double Containment Safety (PRHR, PAR H2 Recombiner, Core Catcher, KI) & 3x3 Core Loading Fq Optimizer
 *  3. Nuclear Materials Irradiation Damage (dpa) & PIE Hot Cell (Carbon Steel / 316SS / Zircaloy / ODS / SiC)
 *  4. IAEA Nuclear Forensics & Safeguards Bench (HPGe Enrichment + Th-230/U-234 Age + Pu-240 Multiplicity)
 *  5. Radiometric Dating (C-14 / K-Ar / U-Pb) & Stellar Nucleosynthesis Astrophysics Lab
 *  6. Aerospace Heavy-Ion SEE (Commercial vs TMR Rad-Hard Chip) & Industrial Dual-Beam X/n NDT Radiography!
 */
public final class AdvancedEngContent {
    // 8 Ultimate Engineering & Interdisciplinary Items
    public static final DeferredItem<Item> UF6_CYLINDER = simpleItem("uf6_cylinder");
    public static final DeferredItem<Item> TBP_SOLVENT_REAGENT = simpleItem("tbp_solvent_reagent");
    public static final DeferredItem<Item> RECYCLED_MOX_PELLET = simpleItem("recycled_mox_pellet");
    public static final DeferredItem<Item> KI_IODIDE_TABLET = simpleItem("ki_iodide_tablet");
    public static final DeferredItem<Item> IRRADIATED_ALLOY_COUPON = simpleItem("irradiated_alloy_coupon");
    public static final DeferredItem<Item> FORENSIC_SEIZED_SAMPLE = simpleItem("forensic_seized_sample");
    public static final DeferredItem<Item> ANCIENT_FOSSIL_SPECIMEN = simpleItem("ancient_fossil_specimen");
    public static final DeferredItem<Item> TMR_RADHARD_CHIP = simpleItem("tmr_radhard_chip");

    // 6 Playable Ultimate Edition Stations
    public static final DeferredBlock<MachineBlock> FUEL_CASCADE_PUREX_BENCH =
            block("fuel_cascade_purex_bench", () -> new HallBlock(FuelCascadePurexBlockEntity::new));
    public static final DeferredBlock<MachineBlock> CONTAINMENT_SAFETY_CONSOLE =
            block("containment_safety_console", () -> new HallBlock(ContainmentSafetyBlockEntity::new));
    public static final DeferredBlock<MachineBlock> MATERIALS_PIE_HOTCELL =
            block("materials_pie_hotcell", () -> new FloorInstrumentBlock(MaterialsPieBlockEntity::new));
    public static final DeferredBlock<MachineBlock> NUCLEAR_FORENSICS_BENCH =
            block("nuclear_forensics_bench", () -> new FloorInstrumentBlock(NuclearForensicsBlockEntity::new));
    public static final DeferredBlock<MachineBlock> DATING_ASTROPHYSICS_LAB =
            block("dating_astrophysics_lab", () -> new FloorInstrumentBlock(DatingAstrophysicsBlockEntity::new));
    public static final DeferredBlock<MachineBlock> AEROSPACE_NDT_BENCH =
            block("aerospace_ndt_bench", () -> new FloorInstrumentBlock(AerospaceNdtBlockEntity::new));

    public static final Supplier<BlockEntityType<FuelCascadePurexBlockEntity>> FUEL_CASCADE_ENTITY =
            ENTITIES.register("fuel_cascade_purex_bench", () -> BlockEntityType.Builder
                    .of(FuelCascadePurexBlockEntity::new, FUEL_CASCADE_PUREX_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<ContainmentSafetyBlockEntity>> CONTAINMENT_ENTITY =
            ENTITIES.register("containment_safety_console", () -> BlockEntityType.Builder
                    .of(ContainmentSafetyBlockEntity::new, CONTAINMENT_SAFETY_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<MaterialsPieBlockEntity>> MATERIALS_PIE_ENTITY =
            ENTITIES.register("materials_pie_hotcell", () -> BlockEntityType.Builder
                    .of(MaterialsPieBlockEntity::new, MATERIALS_PIE_HOTCELL.get()).build(null));
    public static final Supplier<BlockEntityType<NuclearForensicsBlockEntity>> FORENSICS_ENTITY =
            ENTITIES.register("nuclear_forensics_bench", () -> BlockEntityType.Builder
                    .of(NuclearForensicsBlockEntity::new, NUCLEAR_FORENSICS_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<DatingAstrophysicsBlockEntity>> DATING_ASTRO_ENTITY =
            ENTITIES.register("dating_astrophysics_lab", () -> BlockEntityType.Builder
                    .of(DatingAstrophysicsBlockEntity::new, DATING_ASTROPHYSICS_LAB.get()).build(null));
    public static final Supplier<BlockEntityType<AerospaceNdtBlockEntity>> AEROSPACE_NDT_ENTITY =
            ENTITIES.register("aerospace_ndt_bench", () -> BlockEntityType.Builder
                    .of(AerospaceNdtBlockEntity::new, AEROSPACE_NDT_BENCH.get()).build(null));

    public static final MachineMenu.Layout FUEL_CASCADE_MENU = MachineMenu.Layout.hall(
            "fuel_cascade_purex_bench", 6,
            new Port(18, 191, s -> s.is(UF6_CYLINDER.get()) || s.is(FuelContent.SPENT.get()) || s.is(FuelContent.WASTE.asItem())),
            new Port(54, 191, s -> s.is(TBP_SOLVENT_REAGENT.get()) || s.is(Items.COPPER_INGOT) || s.is(Items.CLAY_BALL)),
            Port.output(106, 191));

    public static final MachineMenu.Layout CONTAINMENT_MENU = MachineMenu.Layout.hall(
            "containment_safety_console", 6,
            new Port(18, 191, s -> s.is(KI_IODIDE_TABLET.get())),
            new Port(54, 191, s -> s.is(SampleContent.SAMPLE.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout MATERIALS_PIE_MENU = MachineMenu.Layout.sideBySide(
            "materials_pie_hotcell", 6,
            new Port(20, 191, s -> s.is(IRRADIATED_ALLOY_COUPON.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout FORENSICS_MENU = MachineMenu.Layout.sideBySide(
            "nuclear_forensics_bench", 6,
            new Port(20, 191, s -> s.is(FORENSIC_SEIZED_SAMPLE.get())),
            Port.output(106, 191));

    public static final MachineMenu.Layout DATING_ASTRO_MENU = MachineMenu.Layout.sideBySide(
            "dating_astrophysics_lab", 6,
            new Port(20, 191, s -> s.is(ANCIENT_FOSSIL_SPECIMEN.get()) ||
                    s.get(SampleContent.COMPONENT.get())!=null && "ni56".equals(s.get(SampleContent.COMPONENT.get()).primaryNuclideId())),
            Port.output(106, 191));

    public static final MachineMenu.Layout AEROSPACE_NDT_MENU = MachineMenu.Layout.sideBySide(
            "aerospace_ndt_bench", 6,
            new Port(20, 191, s -> s.is(TMR_RADHARD_CHIP.get()) || s.is(Items.IRON_INGOT)),
            Port.output(106, 191));

    private AdvancedEngContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(AdvancedEngContent::capabilities);
    }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FUEL_CASCADE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CONTAINMENT_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MATERIALS_PIE_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, FORENSICS_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, DATING_ASTRO_ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, AEROSPACE_NDT_ENTITY.get(), (be, side) -> be.automation());
    }

    private static DeferredItem<Item> simpleItem(String name) {
        return ITEMS.registerSimpleItem(name, new Item.Properties());
    }
}
