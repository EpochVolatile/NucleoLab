package com.nucleolab.machine;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Common inventory, teardown and server tick behavior for tabletop instruments. */
public class MachineBlock extends InstrumentBlock implements EntityBlock {
    private final BiFunction<BlockPos, BlockState, ? extends LabMachine> factory;

    public MachineBlock(BiFunction<BlockPos, BlockState, ? extends LabMachine> factory) {
        this(Properties.ofFullCopy(Blocks.IRON_BLOCK), factory);
    }

    protected MachineBlock(Properties settings, BiFunction<BlockPos, BlockState, ? extends LabMachine> factory) {
        super(settings.noOcclusion());
        this.factory = factory;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (world, pos, block, entity) -> {
            if (entity instanceof LabMachine machine) machine.tick((ServerLevel) world);
        };
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof LabMachine machine) {
            server.openMenu(machine, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        dropInventory(this, level, pos, next);
        super.onRemove(state, level, pos, next, moving);
    }

    public static void dropInventory(Block block, Level level, BlockPos pos, BlockState next) {
        if (!next.is(block) && !level.isClientSide && level.getBlockEntity(pos) instanceof LabMachine machine) {
            for (int i = 0; i < machine.inventory().getSlots(); i++) {
                var stack = machine.inventory().getStackInSlot(i);
                if (!stack.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
            }
        }
    }
}
