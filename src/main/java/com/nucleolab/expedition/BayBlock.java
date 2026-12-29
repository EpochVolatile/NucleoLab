package com.nucleolab.expedition;

import com.nucleolab.light.LightMesh;
import com.nucleolab.team.Access;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

public class BayBlock extends Block {
    enum Form { PLANT, FIN, TRUSS, RELAY, CORE, PLATE }
    final Form form;
    private final LightMesh[][] meshes=new LightMesh[2][4];
    BayBlock(Form form){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.8f).noOcclusion()
                .pushReaction(PushReaction.BLOCK).lightLevel(s->s.getValue(LIT)?6:0));
        this.form=form;
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH).setValue(LIT,false));
        for(int i=0;i<2;i++)for(int n=0;n<4;n++)meshes[i][n]=BayHardware.draw(form,n,i!=0);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
        b.add(HORIZONTAL_FACING,LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        return defaultBlockState().setValue(HORIZONTAL_FACING,ctx.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s,Rotation r){
        return s.setValue(HORIZONTAL_FACING,r.rotate(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected BlockState mirror(BlockState s,Mirror m){return rotate(s,m.getRotation(s.getValue(HORIZONTAL_FACING)));}
    public LightMesh mesh(boolean live,Direction face){return meshes[live?1:0][LightMesh.orientation(face)];}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext ctx){
        return mesh(s.getValue(LIT),s.getValue(HORIZONTAL_FACING)).shape();
    }
    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext ctx,List<Component> lines,TooltipFlag flags){
        if(form==Form.PLANT){
            lines.add(Polar.msg("blueprint"));lines.add(Polar.msg("fuel"));lines.add(Polar.msg("fit"));
        }else if(form==Form.FIN||form==Form.TRUSS)lines.add(Polar.msg("wing"));
        else if(form==Form.RELAY)lines.add(Polar.msg("relay"));
        else{
            lines.add(Polar.msg(Polar.full(stack)?(form==Form.CORE?"alloy":"cosmic"):(form==Form.CORE?"huntHot":"huntEnd")));
            lines.add(Polar.msg("pair"));
            lines.add(Polar.msg("labs"));
        }
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos pos,Player p,BlockHitResult hit){
        if(!(this instanceof Plant)){
            if(!l.isClientSide)p.displayClientMessage(Polar.msg(form==Form.FIN||form==Form.TRUSS?"wing":form==Form.RELAY?"relay":s.getValue(LIT)?"pair":
                    form==Form.CORE?"huntHot":"huntEnd"),true);
            return InteractionResult.sidedSuccess(l.isClientSide);
        }
        if(p instanceof ServerPlayer user && l.getBlockEntity(pos) instanceof KiloDock dock && Access.view(user,dock)){
            if(user.isShiftKeyDown()&&user.getMainHandItem().isEmpty()&&user.getOffhandItem().isEmpty()){
                if(writable(user,dock))dock.service(user,ItemStack.EMPTY);
            }else dock.report(user);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    private static boolean writable(ServerPlayer user,KiloDock dock){
        return user.mayBuild()&&!user.isSpectator()&&user.canInteractWithBlock(dock.getBlockPos(),1)
                &&user.serverLevel().mayInteract(user,dock.getBlockPos())&&Access.write(user,dock);
    }

    public static final class Plant extends BayBlock implements EntityBlock {
        Plant(){super(Form.PLANT);}
        @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s){return new KiloDock(p,s);}
        @Override protected void tick(BlockState state,ServerLevel l,BlockPos p,RandomSource random){
            if(l.getBlockEntity(p) instanceof KiloDock dock)dock.dispatch(l);
        }
        @Override protected ItemInteractionResult useItemOn(ItemStack stack,BlockState s,Level l,BlockPos pos,
                Player p,InteractionHand hand,BlockHitResult hit){
            if(!KiloDock.tool(stack)){
                if(stack.isEmpty()&&KiloDock.tool(p.getOffhandItem()))return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            if(p instanceof ServerPlayer user&&l.getBlockEntity(pos) instanceof KiloDock dock&&writable(user,dock))
                dock.service(user,stack);
            return ItemInteractionResult.sidedSuccess(l.isClientSide);
        }
    }
}
