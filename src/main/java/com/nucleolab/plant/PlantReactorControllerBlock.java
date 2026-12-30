package com.nucleolab.plant;

import com.nucleolab.machine.InstrumentBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

public final class PlantReactorControllerBlock extends InstrumentBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public PlantReactorControllerBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().strength(4, 12));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override protected BlockState mirror(BlockState state, Mirror mirror) {
        return rotate(state, mirror.getRotation(state.getValue(FACING)));
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlantReactorControllerBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide || type != PlantContent.REACTOR_ENTITY.get()) return null;
        return (world, pos, block, entity) -> ((PlantReactorControllerBlockEntity) entity).tickServer();
    }

    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack item,
            BlockState state, Level level, BlockPos pos, Player player, net.minecraft.world.InteractionHand hand, BlockHitResult hit){
        if(player instanceof ServerPlayer user&&level.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity c
                &&IndustrialService.service(c,user,item))return net.minecraft.world.ItemInteractionResult.SUCCESS;
        return super.useItemOn(item,state,level,pos,player,hand,hit);
    }
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player instanceof ServerPlayer server
                && level.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity controller) {
            controller.inspect();
            controller.reportFault(server);
            if(com.nucleolab.team.Progression.routes.getAsBoolean())
                server.sendSystemMessage(com.nucleolab.team.Collective.text("plant."+IndustrialService.route(controller).name(),controller.batchProgress()));
            server.openMenu(controller, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if(!state.is(next.getBlock()) && level.getBlockEntity(pos) instanceof PlantReactorControllerBlockEntity core)
            core.disconnect();
        com.nucleolab.machine.MachineBlock.dropInventory(this, level, pos, next);
        super.onRemove(state, level, pos, next, moving);
    }
}
