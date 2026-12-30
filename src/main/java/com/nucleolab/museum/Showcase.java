package com.nucleolab.museum;

import com.nucleolab.light.LightMesh;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

/** One metre countertop vitrine or a 435 mm deep, arch-topped shadow box. */
public final class Showcase extends Block implements EntityBlock {
    public final boolean wall;
    private final LightMesh[] meshes=new LightMesh[4];
    Showcase(boolean wall){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.8f).noOcclusion()
                .pushReaction(PushReaction.BLOCK).lightLevel(s->s.getValue(LIT)?10:0));
        this.wall=wall;
        var b=wall?arch():lantern();
        for(int i=0;i<4;i++)meshes[i]=b.draw(i);
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH).setValue(LIT,false));
    }
    public LightMesh mesh(Direction facing){return meshes[LightMesh.orientation(facing)];}

    private static LightMesh.Build lantern(){
        var b=new LightMesh.Build();
        b.disc(0,.875,7.75,"carbon");
        b.disc(.875,.5,7.5,"strap");
        b.disc(1.375,1,7.125,"cabinet");
        b.disc(2.375,.375,6.625,"pearl");
        b.disc(2.75,.5,5.5,"carbon");
        b.disc(3.25,.25,4.625,"pool");
        b.box(5,.7,.125,11,2.375,.875,"strap");
        b.box(5.375,1,0,10.625,2,.25,"caption");
        // Faceted curved glass consists of thin shell segments, not a solid cylinder.
        for(int turn=0;turn<4;turn++){
            var panel=new LightMesh.Build();
            panel.box(5,2.75,1.75,11,13.625,2,"crystal");
            panel.box(3,2.75,2,5,13.625,3,"crystal");
            panel.box(11,2.75,2,13,13.625,3,"crystal");
            panel.box(2.75,2.75,2.75,3.5,13.625,3.5,"strap");
            panel.box(2.5,3,2.5,3.75,4,3.75,"metal");
            panel.box(2.5,12.5,2.5,3.75,13.5,3.75,"pearl");
            for(var p:panel.draw(turn).parts())
                b.box(p.x(),p.y(),p.z(),p.x2(),p.y2(),p.z2(),p.material());
        }
        b.disc(13.625,.375,6.75,"strap");
        b.disc(14,.625,7,"cabinet");
        b.disc(14.625,.5,6.25,"patina");
        b.disc(15.125,.375,5,"strap");
        b.disc(15.5,.5,3.5,"pearl");
        return b;
    }
    private static LightMesh.Build arch(){
        var b=new LightMesh.Build();
        b.box(1,1,15.25,15,11,16,"metal");
        b.box(.5,.5,13.75,15.5,10.5,15.25,"cabinet");
        b.box(1.5,2,13.5,14.5,10.5,13.75,"velvet");
        for(int x=0;x<16;x++){
            int height=x<1||x>14?10:x<2||x>13?12:x<3||x>12?13:x<5||x>10?14:x<6||x>9?15:16;
            if(height>10){
                b.box(x,10.5,13.75,x+1,height,15.25,"cabinet");
                b.box(x,10,13.5,x+1,height-.5,13.75,"velvet");
                b.box(x,height-1,10,x+1,height,14,"strap");
                b.box(x,height-1.375,10.5,x+1,height-1,12.5,"pearl");
            }
        }
        for(double x:new double[]{.25,14.25}){
            b.box(x,1.25,10.25,x+1.5,10.5,14,"cabinet");
            b.box(x+.25,2,9.875,x+1.25,10.25,10.25,"strap");
            b.box(x-.125,9.75,9.75,x+1.625,11.25,14,"metal");
        }
        b.box(.125,0,9.125,15.875,.625,15.75,"carbon");
        b.box(.375,.625,9.375,15.625,1.75,15.5,"strap");
        b.box(1.5,1.75,10.375,14.5,2.25,13.75,"pearl");
        b.box(3,.375,9.0,13,1.875,9.5,"caption");
        b.box(1.75,2.25,9.625,14.25,11,9.875,"crystal");
        b.box(3,11,9.625,13,13,9.875,"crystal");
        b.box(5,13,9.625,11,14,9.875,"crystal");
        return b;
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(HORIZONTAL_FACING,LIT);}
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        var face=wall && ctx.getClickedFace().getAxis().isHorizontal()?ctx.getClickedFace():ctx.getHorizontalDirection().getOpposite();
        return defaultBlockState().setValue(HORIZONTAL_FACING,face);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(HORIZONTAL_FACING,r.rotate(s.getValue(HORIZONTAL_FACING)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(HORIZONTAL_FACING)));}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return mesh(s.getValue(HORIZONTAL_FACING)).shape();}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new Cabinet(p,s);}
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,
            Player player,InteractionHand hand,BlockHitResult hit){
        if(Stamp.read(stack)==null)return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(player instanceof ServerPlayer p && l.getBlockEntity(pos) instanceof Cabinet c)c.offer(p,stack);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player player,BlockHitResult hit){
        if(!player.getMainHandItem().isEmpty() && !player.getMainHandItem().is(Museum.BLANK.get()))return InteractionResult.PASS;
        if(player instanceof ServerPlayer p && l.getBlockEntity(pos) instanceof Cabinet c)c.visit(p);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState next,boolean moving){
        if(!next.is(this) && !l.isClientSide && !l.restoringBlockSnapshots && l.getBlockEntity(pos) instanceof Cabinet c)
            c.eject();
        super.onRemove(s,l,pos,next,moving);
    }
}
