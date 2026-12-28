package com.nucleolab.precision;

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
 * Milestone 17.0.0 Precision Quantum Frontier Registry
 * (100/100 Bilingual Quiz Bank, 110 Achievements, 108 Guided Experiments, 68 Core Nuclides, 27 True 1:1 Monuments!):
 *  - 1:1 11x7x11 Cold-Neutron Scattering & Ni-58 Supermirror SANS Diffractometer
 *  - 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle & 10-Second Lifetime Puzzle Lab
 *  - 1:1 11x9x11 Muon (g - 2) 3.094 GeV/c Magic-Momentum Superconducting Storage Ring
 *  - Survival Portable Magnetic-Field & Neutron-Flux Spin Compass
 */
public final class PrecisionContent {
    // Survival Tool & Optical Wafer
    public static final DeferredItem<NeutronSpinCompassItem> NEUTRON_SPIN_COMPASS =
            ITEMS.register("neutron_spin_compass", NeutronSpinCompassItem::new);
    public static final DeferredItem<Item> NI58_SUPERMIRROR_WAFER =
            ITEMS.registerSimpleItem("ni58_supermirror_wafer", new Item.Properties());

    // 3 New 1:1 Monumental Structural Blocks
    public static final DeferredBlock<Block> NEUTRON_SUPERMIRROR_GUIDE = block("neutron_supermirror_guide",
            () -> com.nucleolab.machine.EquipmentBlock.part("neutron_supermirror_guide", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.0F, 8.0F)));
    public static final DeferredBlock<Block> UCN_MAGNETIC_TRAP_COIL = block("ucn_magnetic_trap_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("ucn_magnetic_trap_coil", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));
    public static final DeferredBlock<Block> MUON_STORAGE_MAGNET = block("muon_storage_magnet",
            () -> com.nucleolab.machine.EquipmentBlock.part("muon_storage_magnet", Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(3.5F, 8.0F)));

    // 3 New Precision Frontier Consoles
    public static final DeferredBlock<MachineBlock> NEUTRON_DIFFRACTOMETER_CONSOLE =
            block("neutron_diffractometer_console", () -> new HallBlock(NeutronOpticsBlockEntity::new));
    public static final DeferredBlock<MachineBlock> UCN_LIFETIME_BOTTLE_CONSOLE =
            block("ucn_lifetime_bottle_console", () -> new HallBlock(UltracoldNeutronBlockEntity::new));
    public static final DeferredBlock<MachineBlock> MUON_G2_RING_CONSOLE =
            block("muon_g2_ring_console", () -> new HallBlock(MuonG2RingBlockEntity::new));

    // BlockEntity Types
    public static final Supplier<BlockEntityType<NeutronOpticsBlockEntity>> SANS_ENTITY =
            ENTITIES.register("neutron_diffractometer_console", () -> BlockEntityType.Builder
                    .of(NeutronOpticsBlockEntity::new, NEUTRON_DIFFRACTOMETER_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<UltracoldNeutronBlockEntity>> UCN_ENTITY =
            ENTITIES.register("ucn_lifetime_bottle_console", () -> BlockEntityType.Builder
                    .of(UltracoldNeutronBlockEntity::new, UCN_LIFETIME_BOTTLE_CONSOLE.get()).build(null));
    public static final Supplier<BlockEntityType<MuonG2RingBlockEntity>> MUON_G2_ENTITY =
            ENTITIES.register("muon_g2_ring_console", () -> BlockEntityType.Builder
                    .of(MuonG2RingBlockEntity::new, MUON_G2_RING_CONSOLE.get()).build(null));

    // Side-by-Side Menu Layouts
    public static final MachineMenu.Layout SANS_MENU = MachineMenu.Layout.hall(
            "neutron_diffractometer_console", 5,
            new Port(18, 191, s -> s.is(NI58_SUPERMIRROR_WAFER.get()) || s.is(Items.BLUE_ICE) || s.is(SampleContent.SAMPLE.get())),
            new Port(72,191,s -> s.is(Items.HONEY_BOTTLE)||s.is(Items.COPPER_INGOT)
                    ||s.is(Items.AMETHYST_SHARD)||s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout UCN_MENU = MachineMenu.Layout.hall(
            "ucn_lifetime_bottle_console", 5,
            new Port(18, 191, s -> s.is(Items.BLUE_ICE) || s.is(SampleContent.SAMPLE.get())));

    public static final MachineMenu.Layout MUON_G2_MENU = MachineMenu.Layout.hall(
            "muon_g2_ring_console", 5,
            new Port(18, 191, s -> s.is(MUON_STORAGE_MAGNET.asItem()) || s.is(Items.AMETHYST_SHARD) || s.is(SampleContent.SAMPLE.get())));

    private PrecisionContent() {}

    public static void init(IEventBus modBus) {
        modBus.addListener(PrecisionContent::registerCapabilities);
    }

    private static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, SANS_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, UCN_ENTITY.get(), (be, s) -> be.automation());
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, MUON_G2_ENTITY.get(), (be, s) -> be.automation());
    }
}
