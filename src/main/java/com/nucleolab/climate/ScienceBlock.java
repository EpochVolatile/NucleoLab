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
    // Partial machine casings are solid at a walking node's centre.
    // BLOCKED still allows climbing onto a single low unit with headroom.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }

    public final Kind kind;
    private final VoxelShape body;
    public static final net.minecraft.world.level.block.state.properties.DirectionProperty AXIS=
            net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
    public ScienceBlock(Kind kind) {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion()
            .lightLevel(s->s.hasProperty(Boiler.CLEAN)&&s.getValue(Boiler.CLEAN)?12:0));
        this.kind=kind;
        body=shape(kind,Direction.NORTH,false);
    }
    private static VoxelShape shape(Kind kind,Direction f,boolean clean) {
        VoxelShape shape=Shapes.empty();
        for(var b:parts(kind,clean)){
            int x=b[0],z=b[2],u=b[3],v=b[5];
            for(Direction d=Direction.NORTH;d!=f;d=d.getClockWise()){
                int temp=x,end=u;
                x=16-v;u=16-z;z=temp;v=end;
            }
            shape=Shapes.or(shape,Block.box(x,b[1],z,u,b[4],v));
        }
        return shape.optimize();
    }
    public static class Power extends ScienceBlock {
        private final java.util.Map<BlockState,VoxelShape> volumes=new java.util.HashMap<>();
        Power(Kind kind) {
            super(kind);
            registerDefaultState(defaultBlockState().setValue(AXIS,Direction.NORTH));
            for(var s:getStateDefinition().getPossibleStates())
                volumes.put(s,shape(kind,s.getValue(AXIS),s.hasProperty(Boiler.CLEAN)&&s.getValue(Boiler.CLEAN)));
        }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> b){
            b.add(AXIS);
        }
        @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c){
            return defaultBlockState().setValue(AXIS,c.getHorizontalDirection());
        }
        @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(AXIS,r.rotate(s.getValue(AXIS)));}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter w,BlockPos p,CollisionContext c){return volumes.get(s);}
    }
    public static final class Boiler extends Power {
        public static final net.minecraft.world.level.block.state.properties.BooleanProperty CLEAN=
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("district_heat");
        public Boiler(){
            super(Kind.BOILER);
            registerDefaultState(defaultBlockState().setValue(CLEAN,false));
        }
        @Override protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block,BlockState> builder){
            builder.add(AXIS,CLEAN);
        }
    }
    // Mechanical profile shared by datagen, picking and collision. The seventh value selects a finish.
    public static java.util.List<int[]> parts(Kind k){return parts(k,false);}
    public static java.util.List<int[]> parts(Kind k,boolean clean){
        if(k==Kind.BOILER)return boiler(clean);
        if(k==Kind.GENERATOR)return generator();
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
    private static java.util.List<int[]> boiler(boolean clean){
        var p=new java.util.ArrayList<int[]>();
        p.add(new int[]{3,0,2,13,2,13,3});
        p.add(new int[]{3,2,2,13,14,12,0});
        p.add(new int[]{3,14,2,13,16,13,1});
        p.add(new int[]{4,14,13,12,16,14,3});
        p.add(new int[]{5,14,14,8,16,15,2});
        p.add(new int[]{9,14,14,11,15,15,4});
        p.add(new int[]{5,10,0,11,14,2,3});
        if(clean){
            p.add(new int[]{4,3,12,12,13,13,3});
            for(int x:new int[]{4,7,10})p.add(new int[]{x,3,13,x+2,12,14,1});
            for(int y:new int[]{3,11})p.add(new int[]{4,y,14,12,y+2,15,4});
            p.add(new int[]{7,7,14,9,9,15,2});
        }else{
            for(int y:new int[]{2,8}){
                p.add(new int[]{4,y,12,12,y+5,13,3});
                p.add(new int[]{5,y+1,13,10,y+4,14,4});
                p.add(new int[]{10,y+1,13,11,y+4,15,1});
                p.add(new int[]{6,y+2,14,9,y+3,15,y==2?3:5});
            }
        }
        return p;
    }
    private static java.util.List<int[]> generator(){
        var p=new java.util.ArrayList<int[]>();
        p.add(new int[]{0,0,1,16,2,15,3});
        // Firebox, cylinder, shaft, flywheel and wound armature on one bedplate.
        p.add(new int[]{1,2,2,6,12,12,0});
        p.add(new int[]{1,12,2,6,13,12,4});
        p.add(new int[]{2,13,3,5,16,6,3});
        p.add(new int[]{2,5,12,5,10,13,3});
        p.add(new int[]{3,6,13,4,9,14,5});
        p.add(new int[]{6,12,4,10,13,6,1});
        p.add(new int[]{8,9,4,10,12,6,4});
        p.add(new int[]{6,6,5,16,8,7,4});
        for(int i=0;i<4;i++){
            int x=new int[]{6,8,10,14}[i],end=new int[]{8,10,14,16}[i];
            double radius=i==0?5:i==1?2:4;
            for(int y=2;y<=11;y++)for(int z=1;z<=10;z++){
                double d=Math.hypot(y-6.5,z-5.5);
                if(d>=radius||d<1.5||i==0&&d<3.6&&y!=6&&y!=7&&z!=5&&z!=6)continue;
                if(y>=6&&y<=7&&z>=5&&z<=6)continue;
                if(i==1&&y>=9&&z>=4&&z<6)continue;
                p.add(new int[]{x,y,z,end,y+1,z+1,i==2?6:i==0?1:3});
            }
        }
        p.add(new int[]{10,2,3,16,3,9,4});
        p.add(new int[]{10,2,10,15,6,14,0});
        p.add(new int[]{11,4,14,14,6,15,2});
        return p;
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
    @Override protected boolean hasAnalogOutputSignal(BlockState s){return kind.consumer()||kind==Kind.GENERATOR;}
    @Override protected int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){
        return l.getBlockEntity(p) instanceof ClimateUnit u?u.comparator():0;
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState next,boolean moving){
        if(!s.is(next.getBlock()) && l.getBlockEntity(pos) instanceof ClimateUnit unit){
            if(kind==Kind.PODIUM&&l instanceof net.minecraft.server.level.ServerLevel world&&!l.restoringBlockSnapshots)
                com.nucleolab.town.TownBook.get(world).remove(pos,true);
            if(kind==Kind.BOILER&&l instanceof net.minecraft.server.level.ServerLevel world&&!l.restoringBlockSnapshots)
                com.nucleolab.team.Community.broken(world,pos,unit);
            unit.drop();
        }
        super.onRemove(s,l,pos,next,moving);
    }
}
