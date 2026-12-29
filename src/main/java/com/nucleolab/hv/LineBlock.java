package com.nucleolab.hv;

import com.nucleolab.command.PlannedPlacement;
import com.nucleolab.hv.LineShape.Kind;
import com.nucleolab.team.AccessPolicy;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

/** One purchased foundation owns the whole structure, including its only inventory and drop. */
public final class LineBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACE=BlockStateProperties.HORIZONTAL_FACING;
    public final Kind kind;
    LineBlock(Kind kind){
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().forceSolidOn().dynamicShape()
                .pushReaction(PushReaction.BLOCK).strength(2.5f).lightLevel(s->s.getValue(LIT)?6:0));
        this.kind=kind;
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH).setValue(LIT,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(FACE,LIT);}
    @Override protected BlockState rotate(BlockState s,Rotation r){return s.setValue(FACE,r.rotate(s.getValue(FACE)));}
    @Override protected BlockState mirror(BlockState s,Mirror m){return s.setValue(FACE,m.mirror(s.getValue(FACE)));}
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return LineShape.base(kind).shape(s.getValue(FACE));
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState s){return new LineEntity(pos,s);}
    /** Report the first real obstruction. Do not fetch a neighbour to measure it. */
    public BlockPos obstacle(Level l,BlockPos origin,Direction front,Player placer){
        for(var cell:LineShape.cells(kind)){
            var p=origin.offset(cell.delta(front));
            if(!l.isInWorldBounds(p)||!l.isLoaded(p)||!l.getWorldBorder().isWithinBounds(p))return p;
            if(!l.isEmptyBlock(p)&&(!p.equals(origin)||!l.getBlockState(p).canBeReplaced()
                    ||!l.getFluidState(p).isEmpty()||l.getBlockEntity(p)!=null))return p;
            if(placer instanceof ServerPlayer sp && (!l.mayInteract(sp,p)
                    ||Access.right(sp,p)!=AccessPolicy.Right.WRITE||PlannedPlacement.reserved(sp.serverLevel(),p)))return p;
            if(!l.isUnobstructed(null,cell.shape(front).move(p.getX(),p.getY(),p.getZ())))return p;
        }
        return null;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx){
        var front=ctx.getHorizontalDirection().getOpposite();
        var at=ctx.getClickedPos();
        var problem=obstacle(ctx.getLevel(),at,front,ctx.getPlayer());
        if(problem==null)return defaultBlockState().setValue(FACE,front);
        if(ctx.getPlayer() instanceof ServerPlayer sp)
            sp.displayClientMessage(HighVoltage.msg("space",problem.getX(),problem.getY(),problem.getZ()),true);
        return null;
    }
    @Override public void setPlacedBy(Level l,BlockPos pos,BlockState s,LivingEntity who,ItemStack item){
        if(!(l instanceof ServerLevel world))return;
        var face=s.getValue(FACE);
        for(var cell:LineShape.cells(kind)){
            if(cell.offset.equals(BlockPos.ZERO))continue;
            var p=pos.offset(cell.delta(face));
            if(!world.isLoaded(p)||!world.isEmptyBlock(p)||!world.setBlock(p,LineShape.state(cell,face),UPDATE_ALL)){
                // A neighbouring mod may have changed a cell after the clearance survey.
                world.destroyBlock(pos,!(who instanceof Player user && user.isCreative()));
                return;
            }
        }
        if(world.getBlockEntity(pos) instanceof LineEntity unit){
            unit.commission();
            if(who instanceof ServerPlayer p)Access.placed(unit,p);
        }
    }
    @Override protected void onRemove(BlockState s,Level l,BlockPos pos,BlockState next,boolean moving){
        if(!next.is(this)&&l instanceof ServerLevel world&&!l.restoringBlockSnapshots){
            if(kind==Kind.PYLON)LineLedger.get(world).cut(world,pos);
            var front=s.getValue(FACE);
            for(var cell:LineShape.cells(kind)){
                if(cell.offset.equals(BlockPos.ZERO))continue;
                var p=pos.offset(cell.delta(front));
                if(l.isLoaded(p)&&l.getBlockState(p)==LineShape.state(cell,front))l.removeBlock(p,false);
            }
        }
        super.onRemove(s,l,pos,next,moving);
    }
    @Override protected void tick(BlockState s,ServerLevel world,BlockPos pos,net.minecraft.util.RandomSource random){
        if(world.getBlockEntity(pos) instanceof LineEntity unit)unit.service(world);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s,Level l,BlockPos p,Player user,BlockHitResult hit){
        if(!user.getMainHandItem().isEmpty())return InteractionResult.PASS;
        if(user instanceof ServerPlayer sp && l.getBlockEntity(p) instanceof LineEntity unit)unit.inspect(sp);
        return InteractionResult.sidedSuccess(l.isClientSide);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s){return true;}
    @Override protected int getAnalogOutputSignal(BlockState s,Level l,BlockPos p){
        return l.getBlockEntity(p) instanceof LineEntity unit?unit.signal():0;
    }
    @Override public void appendHoverText(ItemStack stack,Item.TooltipContext ctx,List<Component> tips,TooltipFlag flag){
        tips.add(HighVoltage.msg("tip."+kind.name().toLowerCase(Locale.ROOT)));
    }
}
