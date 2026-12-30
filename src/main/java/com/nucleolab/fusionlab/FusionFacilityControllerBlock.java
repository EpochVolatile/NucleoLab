package com.nucleolab.fusionlab;

import com.nucleolab.machine.MachineBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

public final class FusionFacilityControllerBlock extends MachineBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    public FusionFacilityControllerBlock() {
        super(FusionFacilityControllerBlockEntity::new);
        registerDefaultState(defaultBlockState().setValue(FACING, Direction.NORTH));
    }

    @Override protected net.minecraft.world.ItemInteractionResult useItemOn(net.minecraft.world.item.ItemStack s,BlockState state,
            net.minecraft.world.level.Level l,net.minecraft.core.BlockPos pos,net.minecraft.world.entity.player.Player player,
            net.minecraft.world.InteractionHand hand,net.minecraft.world.phys.BlockHitResult hit){
        if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && s.is(com.nucleolab.xfel.Xfel.COIL.get())){
            if(player instanceof net.minecraft.server.level.ServerPlayer p && l.getBlockEntity(pos) instanceof FusionFacilityControllerBlockEntity unit)
                p.displayClientMessage(com.nucleolab.xfel.Xfel.text(unit.installTape(p)?"retrofit":"cold",unit.screenedTicks()),true);
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
        return super.useItemOn(s,state,l,pos,player,hand,hit);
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
}
