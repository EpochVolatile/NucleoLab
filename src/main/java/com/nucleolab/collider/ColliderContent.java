package com.nucleolab.collider;

import com.nucleolab.machine.AutomationPorts;
import com.nucleolab.machine.MachineMenu;
import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredBlock;

import static com.nucleolab.NucleoLab.*;

public final class ColliderContent {
    public static final DeferredBlock<ColliderControllerBlock> CONTROLLER =
            block("collider_controller", ColliderControllerBlock::new);
    public static final DeferredBlock<Block> PIPE = block("beam_pipe",
            () -> com.nucleolab.machine.EquipmentBlock.part("beam_pipe", Block.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> DETECTOR = block("detector_chamber",
            () -> com.nucleolab.machine.EquipmentBlock.part("detector_chamber", Block.Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(s -> 8)));
    public static final DeferredBlock<StandardModelDisplayBlock> DISPLAY =
            block("standard_model_display", StandardModelDisplayBlock::new);
    public static final Supplier<BlockEntityType<ColliderControllerBlockEntity>> ENTITY = ENTITIES.register(
            "collider_controller", () -> BlockEntityType.Builder.of(ColliderControllerBlockEntity::new, CONTROLLER.get()).build(null));
    public static final MachineMenu.Layout MENU = MachineMenu.Layout.display("collider_controller", 17);

    private ColliderContent() {}

    public static void register(IEventBus bus) { bus.addListener(ColliderContent::capabilities); }

    private static void capabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ENTITY.get(), (be, side) -> AutomationPorts.input(be,be.input()));
    }
}
