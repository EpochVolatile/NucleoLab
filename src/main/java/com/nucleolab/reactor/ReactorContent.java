package com.nucleolab.reactor;

import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;

import static com.nucleolab.NucleoLab.*;

public final class ReactorContent {
    public static final DeferredBlock<PoolReactorControllerBlock> CONTROLLER =
            block("pool_reactor_controller", PoolReactorControllerBlock::new);
    public static final DeferredBlock<Block> WALL = part("reactor_pool_wall");
    public static final DeferredBlock<Block> GRID = part("reactor_core_grid");
    public static final DeferredBlock<Block> FUEL = part("leu_fuel_assembly");
    public static final DeferredBlock<Block> GRAPHITE = part("graphite_moderator");
    public static final DeferredBlock<Block> CONTROL = part("control_rod_assembly");
    public static final Supplier<BlockEntityType<PoolReactorControllerBlockEntity>> ENTITY = ENTITIES.register("pool_reactor_controller",
            () -> BlockEntityType.Builder.of(PoolReactorControllerBlockEntity::new, CONTROLLER.get()).build(null));
    public static final Supplier<MenuType<PoolReactorMenu>> MENU = MENUS.register("pool_reactor_controller",
            () -> IMenuTypeExtension.create((id, inventory, buf) -> new PoolReactorMenu(id, inventory, buf.readBlockPos())));

    private ReactorContent() {}

    public static void register(IEventBus bus) {
        bus.addListener(ReactorContent::payloads);
    }

    private static void payloads(RegisterPayloadHandlersEvent event) {
        var network = event.registrar("2");
        network.playToClient(SyncReactorTelemetryPayload.TYPE, SyncReactorTelemetryPayload.CODEC, (p, ctx) -> {
            var level = ctx.player().level();
            if (level.isLoaded(p.pos()) && level.getBlockEntity(p.pos()) instanceof PoolReactorControllerBlockEntity be) {
                be.receive(p);
            }
        });
        network.playToServer(ReactorControlActionPayload.TYPE, ReactorControlActionPayload.CODEC, (p, ctx) -> {
            if (ctx.player() instanceof ServerPlayer player && p.apply(player)
                    && player.containerMenu instanceof PoolReactorMenu menu) menu.reactor().synchronize();
        });
    }

    private static DeferredBlock<Block> part(String id) {
        return block(id, () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    }
}
