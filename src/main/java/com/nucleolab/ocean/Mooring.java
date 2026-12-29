package com.nucleolab.ocean;

import java.util.*;
import com.nucleolab.physics.ocean.OceanModel;
import com.nucleolab.team.Access;
import net.minecraft.core.*;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.material.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import static com.nucleolab.ocean.SeaLab.*;

/** The only inventory is in the foot. The eight risers use its ownership and loot. */
public final class Mooring extends Block implements EntityBlock {
    public static final IntegerProperty HEIGHT=IntegerProperty.create("span",1,OceanModel.CABLE);
    public static final BooleanProperty LIVE=BlockStateProperties.LIT;
    private static final VoxelShape[] HULL=new VoxelShape[9];
    static {
        for(int n=0;n<9;n++){
            var solid=Shapes.empty();
            for(var b:pieces(n))solid=Shapes.or(solid,box(b[0],b[1],b[2],b[3],b[4],b[5]));
            HULL[n]=solid.optimize();
        }
    }
    private static Properties fittings(){
        return Properties.of().strength(1.25f,6).sound(SoundType.COPPER).noOcclusion().forceSolidOn()
                .pushReaction(PushReaction.BLOCK);
    }
    Mooring(){
        super(fittings().lightLevel(s->s.getValue(LIVE)?10:0));
        registerDefaultState(defaultBlockState().setValue(LIVE,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(LIVE);}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new OpticalLine(p,s);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l,BlockState s,BlockEntityType<T> t){
        return l.isClientSide || t!=SENSOR.get()?null:(level,pos,state,be)->((OpticalLine)be).tick((ServerLevel)level);
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return HULL[0];}
    @Override protected FluidState getFluidState(BlockState s){return Fluids.WATER.getSource(false);}
    @Override protected boolean hasAnalogOutputSignal(BlockState s){return true;}
    @Override protected int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){
        return l.getBlockEntity(p) instanceof OpticalLine a?a.signal():0;
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moved){
        if(l instanceof ServerLevel server && !next.is(this) && !l.restoringBlockSnapshots){
            if(l.getBlockEntity(p) instanceof OpticalLine a)a.unload(server);
            for(int h=1;h<=OceanModel.CABLE;h++){
                var at=p.above(h);
                if(riser(l.getBlockState(at),h))l.setBlock(at,Blocks.WATER.defaultBlockState(),3);
            }
            l.updateNeighbourForOutputSignal(p,this);
        }
        super.onRemove(s,l,p,next,moved);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player user,BlockHitResult hit){
        if(user instanceof ServerPlayer actor && l.getBlockEntity(p) instanceof OpticalLine line && Access.view(actor,line))
            actor.displayClientMessage(line.report(),true);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos p,Player user,
                                                        InteractionHand hand,BlockHitResult hit){
        if(stack.isEmpty() || stack.is(Access.CARD.get()))return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if(user instanceof ServerPlayer actor && l.getBlockEntity(p) instanceof OpticalLine line)
            line.service(actor,stack);
        return ItemInteractionResult.sidedSuccess(l.isClientSide);
    }

    public static BlockPos origin(BlockState s,BlockPos pos){
        return s.getBlock() instanceof Riser?pos.below(s.getValue(HEIGHT)):pos;
    }
    static boolean riser(BlockState state,int h){return state.is(CABLE.get()) && state.getValue(HEIGHT)==h;}
    public static boolean install(ServerPlayer user,BlockPos p,ItemStack kit,ItemStack cell){
        var l=user.serverLevel();
        if(!active(user)||!kit.is(LINE.get()) || !OpticalLine.usable(cell,l.getGameTime())
                || Seafloor.loaded(l,p)==null || !l.getBlockState(p.below()).isFaceSturdy(l,p.below(),Direction.UP)
                || !Seafloor.mayWork(user,p.below()) || !l.getWorldBorder().isWithinBounds(p))return false;
        List<BlockSnapshot> saved=new ArrayList<>();
        for(int h=0;h<=OceanModel.CABLE;h++){
            var at=p.above(h);
            if(!Seafloor.mayWork(user,at) || !Seafloor.raw(l.getBlockState(at))
                    || !l.getEntities((net.minecraft.world.entity.Entity)null,HULL[h].bounds().move(at),e->!e.isSpectator()).isEmpty())
                return false;
            saved.add(BlockSnapshot.create(l.dimension(),l,at));
        }
        boolean installed=false;
        try{
            for(int h=0;h<=OceanModel.CABLE;h++){
                var state=h==0?BASE.get().defaultBlockState():CABLE.get().defaultBlockState().setValue(HEIGHT,h);
                if(!l.setBlock(p.above(h),state,2))return false;
            }
            if(EventHooks.onMultiBlockPlace(user,saved,Direction.UP) || !(l.getBlockEntity(p) instanceof OpticalLine line)
                    || !line.intact(l) || !kit.is(LINE.get()) || !OpticalLine.usable(cell,l.getGameTime()))return false;
            Access.placed(line,user);
            line.install(cell);
            kit.shrink(1);
            installed=true;
            return true;
        }finally{
            if(!installed){
                boolean old=l.restoringBlockSnapshots;
                l.restoringBlockSnapshots=true;
                try{
                    for(int h=OceanModel.CABLE;h>=0;h--){
                        var state=l.getBlockState(p.above(h));
                        if(h==0?state.is(BASE.get()):riser(state,h))saved.get(h).restore(3);
                    }
                }finally{l.restoringBlockSnapshots=old;}
            }
        }
    }

    public static final class Riser extends Block {
        Riser(){
            super(fittings().lightLevel(s->s.getValue(LIVE)?(s.getValue(HEIGHT)==8?10:12):0));
            registerDefaultState(defaultBlockState().setValue(LIVE,false));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(HEIGHT,LIVE);}
        @Override protected FluidState getFluidState(BlockState s){return Fluids.WATER.getSource(false);}
        @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
            return HULL[s.getValue(HEIGHT)];
        }
        @Override public ItemStack getCloneItemStack(LevelReader l,BlockPos p,BlockState s){return LINE.toStack();}
        @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player user,BlockHitResult hit){
            var base=origin(s,p);
            if(!l.getBlockState(base).is(BASE.get())||!l.mayInteract(user,base))return InteractionResult.PASS;
            return l.getBlockState(base).useWithoutItem(l,user,hit.withPosition(base));
        }
        @Override public BlockState playerWillDestroy(Level l,BlockPos p,BlockState s,Player player){
            if(!l.isClientSide&&player.isCreative()&&l.getBlockState(origin(s,p)).is(BASE.get()))
                l.destroyBlock(origin(s,p),false);
            return super.playerWillDestroy(l,p,s,player);
        }
        @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
            if(!l.isClientSide&&!l.restoringBlockSnapshots&&!next.is(this)&&l.getBlockState(origin(s,p)).is(BASE.get()))
                l.destroyBlock(origin(s,p),true);
            super.onRemove(s,l,p,next,moving);
        }
    }
    /** Geometry shared by datagen, selection and collision. Index 6 is a material slot. */
    public static List<int[]> pieces(int n){
        var v=new ArrayList<int[]>();
        if(n==0){
            for(int x:new int[]{0,12})for(int z:new int[]{0,12})v.add(new int[]{x,0,z,x+4,2,z+4,0});
            for(int i:new int[]{1,13}){
                v.add(new int[]{i,2,1,i+2,4,15,1});
                v.add(new int[]{3,2,i,13,4,i+2,1});
            }
            v.add(new int[]{3,3,4,13,9,12,0});
            v.add(new int[]{4,4,3,12,9,13,0});
            v.add(new int[]{5,4,2,11,8,3,3});
            v.add(new int[]{5,9,5,11,11,11,1});
            v.add(new int[]{7,11,7,9,16,9,2});
            for(int x:new int[]{3,12})v.add(new int[]{x,6,7,x+1,16,8,1});
        }else{
            for(int x:new int[]{3,12})v.add(new int[]{x,0,7,x+1,n==8?8:16,8,1});
            v.add(new int[]{7,0,7,9,n==8?6:16,9,2});
            if(n==8){
                v.add(new int[]{2,6,2,14,12,14,4});
                v.add(new int[]{4,4,4,12,14,12,4});
                v.add(new int[]{6,14,6,10,16,10,1});
                v.add(new int[]{1,7,5,15,10,11,4});
                v.add(new int[]{5,7,1,11,10,15,4});
            }else if(n%2==0){
                v.add(new int[]{3,7,5,13,9,11,1});
                v.add(new int[]{5,5,4,11,11,12,2});
                v.add(new int[]{4,5,5,12,11,11,2});
                v.add(new int[]{5,4,5,11,12,11,2});
                for(int x:new int[]{5,9})for(int y:new int[]{5,9})for(int z:new int[]{3,12})
                    v.add(new int[]{x,y,z,x+2,y+2,z+1,3});
                for(int x:new int[]{3,12})for(int z:new int[]{5,9})
                    v.add(new int[]{x,7,z,x+1,9,z+2,3});
                for(int y:new int[]{3,12})for(int z:new int[]{5,9})
                    v.add(new int[]{7,y,z,9,y+1,z+2,3});
            }else v.add(new int[]{6,6,6,10,8,10,4});
        }
        return v;
    }
}
