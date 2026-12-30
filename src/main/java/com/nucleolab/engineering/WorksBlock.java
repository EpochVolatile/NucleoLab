package com.nucleolab.engineering;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** The same solid members feed the model generator, ray tests and collision. */
public final class WorksBlock extends Block implements EntityBlock {
    public enum Design { TABLE, STORES, CANNON, SLIP }
    public final Design design;
    public final List<int[]> members;
    private final Map<Direction,VoxelShape> shapes=new EnumMap<>(Direction.class);
    public WorksBlock(Design design) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().forceSolidOn().strength(2.4f)
                .pushReaction(PushReaction.BLOCK).lightLevel(s -> s.getValue(BlockStateProperties.LIT)?7:0));
        this.design=design;
        members=parts(design);
        for(var d:Direction.Plane.HORIZONTAL) {
            VoxelShape shape=Shapes.empty();
            for(var b:members) shape=Shapes.or(shape,piece(b,d));
            shapes.put(d,shape.optimize());
        }
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH)
                .setValue(BlockStateProperties.LIT,false));
    }
    private static VoxelShape piece(int[] b,Direction d) {
        int x=b[0],z=b[2],x1=b[3],z1=b[5];
        for(int i=0;i<d.get2DDataValue()+2;i++){
            int next=16-z1, end=16-z;
            z=x;z1=x1;x=next;x1=end;
        }
        return Block.box(x,b[1],z,x1,b[4],z1);
    }
    private static List<int[]> parts(Design design) {
        var out=new ArrayList<int[]>();
        // Slots: dark steel, machined alloy, enamel, copper, teal, amber, lit gauge, paper.
        switch(design){
            case TABLE -> {
                for(int x:new int[]{1,13}){
                    out.add(new int[]{x,0,2,x+2,1,15,0});
                    out.add(new int[]{x,1,5,x+2,9,11,1});
                    out.add(new int[]{x,3,6,x+2,6,10,4});
                    out.add(new int[]{x,9,8,x+2,14,13,0});
                }
                out.add(new int[]{2,5,10,14,6,12,3});
                for(int j=0;j<5;j++){
                    int z=1+j*3;
                    out.add(new int[]{0,9+j,z,16,11+j,z+3,4});
                    out.add(new int[]{2,11+j,z,13,12+j,z+2,j==4?1:7});
                    out.add(new int[]{12,11+j,z,13,12+j,z+3,3});
                }
                out.add(new int[]{1,11,0,15,12,1,1});
                out.add(new int[]{3,12,2,7,13,3,5});
                out.add(new int[]{3,14,8,8,15,9,4});
                out.add(new int[]{7,15,10,8,16,12,4});
                out.add(new int[]{13,15,13,16,16,16,6});
            }
            case STORES -> {
                for(int z:new int[]{1,12})out.add(new int[]{0,0,z,16,2,z+3,0});
                out.add(new int[]{1,2,1,15,11,15,4});
                for(int y:new int[]{2,6,10})out.add(new int[]{0,y,1,16,y+1,15,1});
                out.add(new int[]{1,11,2,15,13,14,1});
                out.add(new int[]{2,13,3,14,14,13,4});
                for(int x:new int[]{2,12}) {
                    out.add(new int[]{x,2,0,x+2,11,16,3});
                    out.add(new int[]{x,11,1,x+2,13,15,3});
                    out.add(new int[]{x,13,2,x+2,15,14,5});
                }
                out.add(new int[]{5,7,0,11,10,1,7});
                out.add(new int[]{6,8,0,9,9,1,6});
                out.add(new int[]{7,10,1,9,12,3,0});
            }
            case CANNON -> {
                for(int x:new int[]{0,12})for(int z:new int[]{0,12}) {
                    out.add(new int[]{x,0,z,x+4,2,z+4,0});
                    out.add(new int[]{x+1,2,z+1,x+3,4,z+3,5});
                }
                out.add(new int[]{1,2,3,15,4,13,1});
                out.add(new int[]{3,2,1,13,4,15,1});
                out.add(new int[]{5,2,0,11,4,1,6});
                out.add(new int[]{3,4,2,13,5,14,4});
                out.add(new int[]{2,4,4,14,5,12,4});
                out.add(new int[]{4,5,3,12,7,13,0});
                out.add(new int[]{3,5,5,13,7,11,0});
                out.add(new int[]{4,7,4,12,8,12,3});
                for(int i:new int[]{1,14})out.add(new int[]{i,4,6,i+1,5,10,5});
                // Hydraulic riser with toothed azimuth ring and two stabilisers.
                out.add(new int[]{5,8,5,11,14,11,1});
                out.add(new int[]{4,8,6,12,13,10,4});
                out.add(new int[]{6,8,4,10,13,12,4});
                out.add(new int[]{6,9,3,10,11,4,6});
                for(int i:new int[]{4,10})for(int k:new int[]{4,10}){
                    out.add(new int[]{i,8,k,i+2,10,k+2,0});
                    out.add(new int[]{i,10,k,i+2,13,k+2,3});
                }
                out.add(new int[]{3,13,5,13,15,11,0});
                out.add(new int[]{5,13,3,11,15,13,0});
                out.add(new int[]{4,14,4,12,16,12,1});
                out.add(new int[]{4,13,4,12,14,12,5});
            }
            case SLIP -> {
                for(int x:new int[]{1,12}){
                    out.add(new int[]{x,0,0,x+3,3,16,0});
                    out.add(new int[]{x,3,1,x+3,4,15,1});
                    for(int z:new int[]{1,11}){
                        out.add(new int[]{x,4,z,x+3,10,z+4,4});
                        out.add(new int[]{x,10,z,x+3,12,z+4,5});
                        int u=x==1?x+2:x-2;
                        out.add(new int[]{u,8,z,u+3,10,z+4,1});
                        out.add(new int[]{u,10,z+1,u+3,11,z+3,0});
                    }
                }
                out.add(new int[]{4,1,2,12,3,5,1});
                out.add(new int[]{4,1,11,12,3,14,1});
                out.add(new int[]{6,3,2,10,5,4,3});
                out.add(new int[]{5,4,0,11,7,2,6});
                out.add(new int[]{6,3,11,10,6,14,3});
                out.add(new int[]{7,6,12,9,9,13,1});
            }
        }
        return List.copyOf(out);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(HORIZONTAL_FACING,BlockStateProperties.LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext c) {
        if(design==Design.CANNON) {
            var l=c.getLevel();
            var top=c.getClickedPos().above();
            if(l.isOutsideBuildHeight(top)||!l.getWorldBorder().isWithinBounds(top)||!l.isEmptyBlock(top)
                    ||c.getPlayer()!=null&&!l.mayInteract(c.getPlayer(),top)
                    ||!l.isUnobstructed(null,Shapes.box(0,0,0,1,.75,1).move(top.getX(),top.getY(),top.getZ())))return null;
        }
        return defaultBlockState().setValue(HORIZONTAL_FACING,c.getHorizontalDirection().getOpposite());
    }
    @Override protected void onPlace(BlockState s,Level l,BlockPos p,BlockState old,boolean moving) {
        super.onPlace(s,l,p,old,moving);
        if(!old.is(this))com.nucleolab.oncology.StationTop.attach(l,p,s);
    }
    @Override public void setPlacedBy(Level l,BlockPos p,BlockState s,net.minecraft.world.entity.LivingEntity who,
                                       net.minecraft.world.item.ItemStack stack){
        com.nucleolab.oncology.StationTop.attach(l,p,s);
    }
    @Override protected void tick(BlockState state,net.minecraft.server.level.ServerLevel l,BlockPos pos,
                                  net.minecraft.util.RandomSource random) {
        com.nucleolab.oncology.StationTop.attach(l,pos,state);
    }
    @Override protected BlockState rotate(BlockState s,Rotation r) {
        return s.setValue(HORIZONTAL_FACING,r.rotate(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.rotate(m.getRotation(s.getValue(HORIZONTAL_FACING)));}
    // The quarter-height foot is not a step through the ram. The sparse
    // upper cell leaves sight lines open, but a walking mob needs the aisle.
    @Override public PathType getBlockPathType(BlockState state,BlockGetter world,BlockPos pos,
                                                net.minecraft.world.entity.Mob mob){
        return design==Design.CANNON || design==Design.STORES || design==Design.TABLE ? PathType.FENCE
                : super.getBlockPathType(state,world,pos,mob);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return shapes.get(s.getValue(HORIZONTAL_FACING));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new Works(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState state,BlockEntityType<T> type) {
        if (l.isClientSide || type!=Engineering.WORKS.get() || design!=Design.CANNON && design!=Design.SLIP) return null;
        return (world,pos,s,t) -> ((Works)t).tick();
    }
    @Override protected InteractionResult useWithoutItem(BlockState state,Level level,BlockPos pos,Player user,BlockHitResult hit) {
        if (user.getMainHandItem().is(Engineering.BOARD.get())) return InteractionResult.PASS;
        if (user instanceof ServerPlayer p && level.getBlockEntity(pos) instanceof Works unit) unit.use(p);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!next.is(this)&&!l.isClientSide&&!l.restoringBlockSnapshots&&l.getBlockEntity(p) instanceof Works w) w.removeContents();
        if(design==Design.CANNON&&!l.isClientSide&&!l.restoringBlockSnapshots
                &&!com.nucleolab.oncology.StationTop.needed(next)
                &&l.getBlockState(p.above()).is(com.nucleolab.NucleoLab.STATION_TOP.get()))l.removeBlock(p.above(),false);
        super.onRemove(s,l,p,next,moving);
    }
}
