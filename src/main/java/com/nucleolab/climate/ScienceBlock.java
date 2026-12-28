package com.nucleolab.climate;

import com.nucleolab.climate.ClimateContent.Kind;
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
import net.minecraft.world.phys.shapes.*;

public class ScienceBlock extends Block implements EntityBlock {
    public final Kind kind;
    private final VoxelShape body;
    public ScienceBlock(Kind kind) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion()
            .lightLevel(s->s.hasProperty(Boiler.CLEAN)&&s.getValue(Boiler.CLEAN)?12:0));
        this.kind=kind;
        VoxelShape shape=Shapes.empty();
        for(var b:parts(kind))shape=Shapes.or(shape,Block.box(b[0],b[1],b[2],b[3],b[4],b[5]));
        body=shape.optimize();
    }
    public static final class Boiler extends ScienceBlock {
        public static final net.minecraft.world.level.block.state.properties.BooleanProperty CLEAN=
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("district_heat");
        public Boiler(){
            super(Kind.BOILER);
            registerDefaultState(defaultBlockState().setValue(CLEAN,false));
        }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> builder){
            builder.add(CLEAN);
        }
    }
    // Mechanical profile shared by datagen, picking and collision. The seventh value selects a finish.
    public static java.util.List<int[]> parts(Kind k){
        var out=new java.util.ArrayList<int[]>();
        out.add(new int[]{1,0,1,15,2,15,0});
        if(k==Kind.BOARD || k==Kind.PODIUM || k==Kind.METER){
            out.add(new int[]{3,2,3,13,10,13,1});
            out.add(new int[]{0,10,0,16,12,16,0});
            if(k==Kind.BOARD)out.add(new int[]{0,12,6,16,16,10,2});
            else if(k==Kind.METER) {
                out.add(new int[]{2,12,4,7,16,12,2});
                out.add(new int[]{9,12,6,15,14,10,1});
            }else out.add(new int[]{2,12,3,14,14,13,2});
        }else{
            int[][] slices=switch(k){
                case OBSERVER -> new int[][]{{2,6,7,0},{6,10,8,2},{10,13,7,2},{13,15,5,2},{15,16,3,1}};
                case DAC -> new int[][]{{2,4,8,1},{4,7,7,0},{7,9,6,1},{9,13,7,0},{13,15,8,1},{15,16,6,2}};
                case BOILER,GENERATOR -> new int[][]{{2,9,7,0},{9,11,8,1},{11,13,6,0},{13,16,3,1}};
                case TRACK -> new int[][]{{2,5,7,0},{5,10,7,2},{10,11,8,1}};
                case GRID -> new int[][]{{2,5,7,1},{5,11,6,0},{11,13,8,2},{13,16,5,1}};
                case KILN -> new int[][]{{2,5,6,1},{5,12,8,0},{12,14,7,1},{14,16,5,2}};
                default -> new int[][]{{2,4,7,1},{4,8,8,0},{8,10,8,2},{10,12,7,1},{12,13,5,0}};
            };
            for(int[] a:slices){
                int radius=a[2];
                for(int dz=-radius;dz<radius;dz++){
                    int w=(int)Math.round(Math.sqrt(radius*radius-Math.pow(dz+.5,2)));
                    out.add(new int[]{8-w,a[0],8+dz,8+w,a[1],9+dz,a[3]});
                }
            }
        }
        return out;
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos pos,CollisionContext c){return body;}
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new ClimateUnit(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> type){
        return l.isClientSide || type!=ClimateContent.TYPE.get()?null:(world,p,state,be)->((ClimateUnit)be).tick();
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player player,InteractionHand hand,BlockHitResult hit){
        if(hand==InteractionHand.MAIN_HAND && stack.getItem() instanceof SurveyTool)return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        if(hand==InteractionHand.MAIN_HAND && player instanceof ServerPlayer sp && l.getBlockEntity(p) instanceof ClimateUnit u)u.use(sp,stack);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState next,boolean moving){
        if(!s.is(next.getBlock()) && l.getBlockEntity(pos) instanceof ClimateUnit unit)unit.drop();
        super.onRemove(s,l,pos,next,moving);
    }
}
