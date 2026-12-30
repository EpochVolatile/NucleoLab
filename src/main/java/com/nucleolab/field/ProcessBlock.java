package com.nucleolab.field;

import com.nucleolab.oncology.Station;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import static com.nucleolab.field.Field.*;

public class ProcessBlock extends Station implements EntityBlock {
    // Partial machine casings are solid at a walking node's centre.
    // BLOCKED still allows climbing onto a single low unit with headroom.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }

    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){
        return new ProcessUnit(p,s);
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){
        return l.isClientSide||type!=TYPE.get()?null:(world,p,state,be)->((ProcessUnit)be).tick();
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(stack.is(com.nucleolab.climate.ClimateContent.SCANNER.get()))return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if(hand==InteractionHand.MAIN_HAND && player instanceof ServerPlayer p){
            if(l.getBlockEntity(pos) instanceof ProcessUnit unit)unit.use(p,stack,p.getOffhandItem());
            else p.displayClientMessage(msg("hint."+getDescriptionId()),true);
        }
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState state){return true;}
    @Override protected int getAnalogOutputSignal(BlockState state,Level level,BlockPos pos){
        return level.getBlockEntity(pos) instanceof ProcessUnit u?u.comparator():0;
    }
    @Override protected boolean isSignalSource(BlockState s){return this==RELAY.get()||this==REPO.get();}
    @Override protected int getSignal(BlockState s,BlockGetter l,BlockPos p,Direction dir){
        return l.getBlockEntity(p) instanceof ProcessUnit u?u.signal():0;
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!s.is(next.getBlock()) && !l.isClientSide && l.getBlockEntity(p) instanceof ProcessUnit u)u.drop();
        super.onRemove(s,l,p,next,moving);
    }
}
