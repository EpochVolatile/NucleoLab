package com.nucleolab.quantum;

import com.nucleolab.detector.DetectorContent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.frontier.HallBlock;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import com.nucleolab.radiation.RadiationContent;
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
 * Milestone 13.0.0 Content Registry — Quantum & Precision Nuclear Physics Institute:
 *  - Bethe–Weizsäcker SEMF Nuclear Binding Energy & Iron-Wall Simulator Bench
 *  - 7-Tesla Cryogenic Penning Trap Mass Spectrometer (+ 1:1 7x7x7 Penning Electrode Ring)
 *  - 1957 Chien-Shiung Wu 10 mK Co-60 Parity Violation Cryostat (+ 1:1 7x7x7 Adiabatic Cryostat Wall)
 *  - Survival ALARA Nuclear Emergency Decontamination & KI Kit Item
 */
public final class QuantumContent {
    // New Items
    public static final DeferredItem<NuclearEmergencyKitItem> NUCLEAR_EMERGENCY_KIT =
            ITEMS.register("nuclear_emergency_kit", NuclearEmergencyKitItem::new);
    public static final DeferredItem<Item> CMN_CRYO_CRYSTAL =
            ITEMS.registerSimpleItem("cmn_cryo_crystal", new Item.Properties());

    // 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> PENNING_ELECTRODE_RING = block("penning_electrode_ring",
            () -> com.nucleolab.machine.EquipmentBlock.part("penning_electrode_ring", Properties.ofFullCopy(Blocks.GOLD_BLOCK).strength(3.5F, 8.0F)));
    public static final DeferredBlock<Block> ADIABATIC_CRYOSTAT_WALL = block("adiabatic_cryostat_wall",
            () -> new Block(Properties.ofFullCopy(Blocks.COPPER_BLOCK).strength(3.5F, 8.0F)));

    // 3 New Quantum Nuclear Consoles
    public static final DeferredBlock<MachineBlock> BINDING_ENERGY_BENCH =
            block("binding_energy_bench", () -> new FloorInstrumentBlock(BindingEnergyBlockEntity::new));
    public static final DeferredBlock<MachineBlock> PENNING_TRAP_SPECTROMETER =
            block("penning_trap_spectrometer", () -> new HallBlock(PenningTrapBlockEntity::new));
    public static final DeferredBlock<MachineBlock> WU_PARITY_CRYOSTAT =
            block("wu_parity_cryostat", () -> new HallBlock(WuParityBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<BindingEnergyBlockEntity>> BINDING_ENTITY =
            ENTITIES.register("binding_energy_bench", () -> BlockEntityType.Builder
                    .of(BindingEnergyBlockEntity::new, BINDING_ENERGY_BENCH.get()).build(null));
    public static final Supplier<BlockEntityType<PenningTrapBlockEntity>> PENNING_ENTITY =
            ENTITIES.register("penning_trap_spectrometer", () -> BlockEntityType.Builder
                    .of(PenningTrapBlockEntity::new, PENNING_TRAP_SPECTROMETER.get()).build(null));
    public static final Supplier<BlockEntityType<WuParityBlockEntity>> WU_ENTITY =
            ENTITIES.register("wu_parity_cryostat", () -> BlockEntityType.Builder
                    .of(WuParityBlockEntity::new, WU_PARITY_CRYOSTAT.get()).build(null));

    // Menu Layouts
    public static final MachineMenu.Layout BINDING_MENU = MachineMenu.Layout.sideBySide(
            "binding_energy_bench", 4,
            new Port(18, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(Items.IRON_INGOT)));

    public static final MachineMenu.Layout PENNING_MENU = MachineMenu.Layout.hall(
            "penning_trap_spectrometer", 6,
            new Port(18, 191, s -> s.is(com.nucleolab.cosmos.CosmosContent.ANTIMATTER_CONTAINMENT_FLASK.get()) || s.is(SampleContent.SAMPLE.get())
                    || s.is(DetectorContent.LIQUID_NITROGEN_CANISTER.get())
                    || s.is(FrontierContent.LIQUID_HYDROGEN_TANK.get())));

    public static final MachineMenu.Layout WU_MENU = MachineMenu.Layout.hall(
            "wu_parity_cryostat", 5,
            new Port(18, 191, s -> s.is(SampleContent.SAMPLE.get()) || s.is(RadiationContent.GAMMA.asItem())
                    || s.is(CMN_CRYO_CRYSTAL.get())),
            new Port(44, 191, s -> s.is(CMN_CRYO_CRYSTAL.get()) || s.is(DetectorContent.LIQUID_NITROGEN_CANISTER.get())));

    private QuantumContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(QuantumContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, BINDING_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, PENNING_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, WU_ENTITY.get(), (be, s) -> be.automation());
    }
}
