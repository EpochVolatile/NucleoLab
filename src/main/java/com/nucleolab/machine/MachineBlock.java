package com.nucleolab.machine;

import com.nucleolab.server.Performance;

import com.nucleolab.detector.SampleHandoff;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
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

    @Override protected boolean hasAnalogOutputSignal(BlockState state) {
        return state.is(com.nucleolab.fuel.FuelContent.CENTRIFUGE.get())
                || state.is(com.nucleolab.fuel.FuelContent.KILN.get());
    }
    @Override protected int getAnalogOutputSignal(BlockState state,Level level,BlockPos pos){
        if(!(level.getBlockEntity(pos) instanceof LabMachine m))return 0;
        for(int slot=0;slot<m.layout.ports.size();slot++)
            if(m.layout.ports.get(slot).canExtract() && !m.stack(slot).isEmpty())return 15;
        return m.stack(0).isEmpty()?0:1;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return factory.apply(pos, state);
    }

    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                           BlockEntityType<T> type) {
        if (level.isClientSide) return null;
        return (world, pos, block, entity) -> {
            if (entity instanceof com.nucleolab.frontier.HallConsole console) {
                var server=(ServerLevel)world;
                long start=Performance.begin(server,Performance.Part.REACTOR,pos.asLong());
                try { ((LabMachine)console).tick(server); }
                finally { Performance.end(server,Performance.Part.REACTOR,start); }
            } else if (entity instanceof LabMachine machine) machine.tick((ServerLevel) world);
        };
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack item, BlockState state, Level level, BlockPos pos,
                                                         Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand==InteractionHand.MAIN_HAND && !item.isEmpty() && level.getBlockEntity(pos) instanceof LabMachine bench
                && SampleHandoff.accepts(bench,item)) {
            if (player instanceof ServerPlayer user) SampleHandoff.load(user,bench);
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.useItemOn(item,state,level,pos,player,hand,hit);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                                          Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server && level.getBlockEntity(pos) instanceof LabMachine machine) {
            if (!SampleHandoff.collect(server,machine)) server.openMenu(machine, pos);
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
