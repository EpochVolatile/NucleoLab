package com.nucleolab.fusion;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.machine.MachineMenu;
import com.nucleolab.machine.MachineMenu.Port;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import static com.nucleolab.NucleoLab.*;

public final class FusionContent {
    public static final DeferredItem<Item> DEUTERIUM = ITEMS.registerSimpleItem("deuterium_cell", new Item.Properties());
    public static final DeferredItem<Item> TRITIUM = ITEMS.registerSimpleItem("tritium_cell", new Item.Properties());
    public static final DeferredItem<Item> HELIUM3 = ITEMS.registerSimpleItem("helium3_cell", new Item.Properties());
    public static final DeferredBlock<TokamakControllerBlock> CONTROLLER = block("tokamak_controller", TokamakControllerBlock::new);
    public static final DeferredBlock<Block> COIL = block("superconducting_coil",
            () -> com.nucleolab.machine.EquipmentBlock.part("superconducting_coil", Block.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> BLANKET = block("tritium_blanket",
            () -> com.nucleolab.machine.EquipmentBlock.part("tritium_blanket", Block.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<TransparentBlock> WINDOW = block("vacuum_vessel_window",
            () -> new TransparentBlock(Block.Properties.ofFullCopy(Blocks.GLASS).strength(3, 8).noOcclusion()));
    public static final Supplier<BlockEntityType<TokamakControllerBlockEntity>> ENTITY = ENTITIES.register(
            "tokamak_controller", () -> BlockEntityType.Builder.of(TokamakControllerBlockEntity::new, CONTROLLER.get()).build(null));
    public static final MachineMenu.Layout MENU = MachineMenu.Layout.sideBySide("tokamak_controller", 17,
            new Port(19, 191, s -> s.is(DEUTERIUM.get())),
            new Port(62, 191, s -> s.is(TRITIUM.get()) || s.is(HELIUM3.get())), Port.output(112, 191));

    private FusionContent() {}

    public static void register(IEventBus bus) { bus.addListener(FusionContent::capabilities); }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, ENTITY.get(), (be, side) -> be.automation());
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), (be, side) -> AutomationPorts.energy(be,be.energy()));
    }
}
