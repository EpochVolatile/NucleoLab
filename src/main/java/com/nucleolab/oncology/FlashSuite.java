package com.nucleolab.oncology;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

/** 3 x 3 x 2 ring plus the slide-out couch. The foot of the front ring is the only item drop. */
public final class FlashSuite extends Block {
    public static final IntegerProperty PART=IntegerProperty.create("segment",0,18);
    public static final DirectionProperty FACE=BlockStateProperties.HORIZONTAL_FACING;
    private final Map<BlockState,VoxelShape> shapes=new java.util.concurrent.ConcurrentHashMap<>();
    public FlashSuite(){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().lightLevel(s->s.getValue(PART)==7?12:3)
                .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK));
        registerDefaultState(defaultBlockState().setValue(PART,1).setValue(FACE,Direction.NORTH));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,FACE);}
    public static BlockPos offset(int i,Direction front){
        return i==18?BlockPos.ZERO.relative(front):BlockPos.ZERO.relative(front.getClockWise(),i%3-1)
                .above(i%9/3).relative(front.getOpposite(),i/9);
    }
    @Override protected VoxelShape getShape(BlockState state,BlockGetter l,BlockPos p,CollisionContext c){
        return shapes.computeIfAbsent(state,s -> Station.body(ClinicGeometry.ring(s.getValue(PART)),s.getValue(FACE)));
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        var dir=c.getHorizontalDirection().getOpposite();
        for(int i=0;i<=18;i++){
            var q=c.getClickedPos().offset(offset(i,dir));
            var level=c.getLevel();
            var part=defaultBlockState().setValue(FACE,dir).setValue(PART,i);
            if(level.isOutsideBuildHeight(q)||!level.isLoaded(q)||!level.getWorldBorder().isWithinBounds(q)
                || !level.getBlockState(q).isAir() || !level.isUnobstructed(part,q,CollisionContext.empty())
                || c.getPlayer()!=null && !level.mayInteract(c.getPlayer(),q))return null;
        }
        return defaultBlockState().setValue(FACE,dir);
    }
    @Override public void setPlacedBy(Level level,BlockPos pos,BlockState s,LivingEntity user,ItemStack stack){
        if(level.isClientSide)return;
        for(int i=0;i<=18;i++)if(i!=1)
            level.setBlock(pos.offset(offset(i,s.getValue(FACE))),s.setValue(PART,i),3);
    }
    @Override protected void onRemove(BlockState s,Level level,BlockPos p,BlockState next,boolean moving){
        if(!level.isClientSide && !level.restoringBlockSnapshots && !next.is(this)){
            var dir=s.getValue(FACE);
            var root=p.subtract(offset(s.getValue(PART),dir));
            if(s.getValue(PART)!=1){
                if(level.getBlockState(root)==s.setValue(PART,1))level.destroyBlock(root,true);
            }else for(int i=0;i<=18;i++)if(i!=1){
                var q=root.offset(offset(i,dir));
                if(level.getBlockState(q)==s.setValue(PART,i))level.removeBlock(q,false);
            }
        }
        super.onRemove(s,level,p,next,moving);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level level,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(hand==InteractionHand.MAIN_HAND && player instanceof ServerPlayer p){
            var dir=s.getValue(FACE);
            var root=pos.subtract(offset(s.getValue(PART),dir));
            for(int i=0;i<=18;i++){
                var q=root.offset(offset(i,dir));
                if(!level.isLoaded(q)||level.getBlockState(q)!=s.setValue(PART,i)){
                    Clinic.say(p,"broken");return ItemInteractionResult.FAIL;
                }
            }
            if(Treatment.flash(p)){
                var axis=root.getCenter().relative(dir.getOpposite(),.15);
                for(int i=0;i<12;i++)p.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                        axis.x,axis.y+.34+i*.08,axis.z,1,.025,.01,.025,0);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
}
