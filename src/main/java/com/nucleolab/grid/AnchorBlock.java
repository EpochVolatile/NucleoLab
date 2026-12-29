package com.nucleolab.grid;

import com.nucleolab.light.LightMesh;
import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static com.nucleolab.grid.GridBlock.FACE;

/** Ceramic beacon inside two segmented guard rings. All dimensions are sixteenths of a block. */
public final class AnchorBlock extends Block implements EntityBlock {
    private static final LightMesh[] BEACON=new LightMesh[4];
    static {
        var b=new LightMesh.Build();
        b.box(3,0,2,13,1.25,14,"carbon");
        b.box(2,0,3,3,1.25,13,"metal");b.box(13,0,3,14,1.25,13,"metal");
        b.box(4,1.25,3,12,2,13,"white");
        b.box(3,1.25,4,4,2,12,"metal");b.box(12,1.25,4,13,2,12,"metal");
        for(int a:new int[]{3,11})for(int z:new int[]{3,11})b.box(a,1.25,z,a+2,2.35,z+2,"brass");
        b.box(5,2,5,11,3.5,11,"direct");
        b.box(6,3.5,6,10,5,10,"metal");
        b.box(7,5,7,9,13.25,9,"led");
        b.box(6.5,13.25,6.5,9.5,14.25,9.5,"brass");
        b.box(7,14.25,7,9,16,9,"bus");
        for(int y:new int[]{5,11}) {
            for(int a:new int[]{2,13}){
                b.box(5,y,a,11,y+1,a+1,"trace");
                b.box(a,y,5,a+1,y+1,11,"metal");
            }
            for(int a:new int[]{3,11})for(int z:new int[]{3,11})b.box(a,y,z,a+2,y+1,z+2,"brass");
        }
        for(int x:new int[]{3,12}){
            b.box(x,2,7,x+1,12,9,"carbon");
            b.box(x,8,6.8,x+1,9,9.2,"orange");
            b.box(x,11.75,7.5,x+1,13.25,8.5,"metal");
        }
        b.box(3,12.75,7.5,13,13.25,8.5,"metal");
        b.box(5,1,1,11,4,3,"metal");
        b.box(5.5,1.5,.8,9,3.5,1,"scope");
        b.box(9.5,2,.7,10.5,3,1,"led");
        for(int i=0;i<4;i++)BEACON[i]=b.draw(i);
    }
    public static LightMesh mesh(Direction dir){return BEACON[LightMesh.orientation(dir)];}
    AnchorBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().strength(2).lightLevel(s->s.getValue(LIT)?9:0));
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH).setValue(LIT,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE,LIT);}
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return mesh(s.getValue(FACE)).shape();}
    @Override public BlockState getStateForPlacement(BlockPlaceContext c){
        if(c.getPlayer() instanceof ServerPlayer p && !AnchorBook.get(p.server).space(p.serverLevel(),p.getUUID())){
            p.displayClientMessage(AnchorBook.status(AnchorPolicy.State.LIMIT),true);return null;
        }
        return defaultBlockState().setValue(FACE,c.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACE,r.rotate(s.getValue(FACE)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(FACE)));}
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new AnchorEntity(p,s);}
    @Override public void setPlacedBy(Level l,BlockPos pos,BlockState s,LivingEntity who,ItemStack stack){
        super.setPlacedBy(l,pos,s,who,stack);
        if(l instanceof ServerLevel server && who instanceof ServerPlayer p && l.getBlockEntity(pos) instanceof AnchorEntity unit){
            Access.placed(unit,p);
            AnchorBook.get(p.server).arm(server,pos,p);
        }
    }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState s,BlockEntityType<T> type){
        if(level.isClientSide||type!=Grid.ANCHOR_ENTITY.get())return null;
        return (world,p,state,be)->((AnchorEntity)be).tick((ServerLevel)world);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player player,BlockHitResult hit){
        if(player instanceof ServerPlayer user && l.getBlockEntity(p) instanceof AnchorEntity unit)unit.inspect(user);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos p,BlockState next,boolean moving){
        if(!next.is(this) && l instanceof ServerLevel server)AnchorBook.get(server.getServer()).remove(server,p);
        super.onRemove(s,l,p,next,moving);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s){return true;}
    @Override protected int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){return s.getValue(LIT)?15:0;}
    @Override public void appendHoverText(ItemStack s,Item.TooltipContext ctx,List<Component> tips,TooltipFlag flag){
        tips.add(AnchorBook.msg("tip"));
    }
}
