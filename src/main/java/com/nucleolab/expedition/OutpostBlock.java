package com.nucleolab.expedition;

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
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

public final class OutpostBlock extends Block implements EntityBlock {
    public static final IntegerProperty FITTED=IntegerProperty.create("sockets",0,5);
    OutpostBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.7f).noOcclusion()
                .lightLevel(s->s.getValue(LIT)?3:0));
        registerDefaultState(defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH)
                .setValue(FITTED,0).setValue(OCCUPIED,false).setValue(LIT,false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b) {
        b.add(HORIZONTAL_FACING,FITTED,OCCUPIED,LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(HORIZONTAL_FACING,ctx.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s,Rotation r) {
        return s.setValue(HORIZONTAL_FACING,r.rotate(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected BlockState mirror(BlockState s,Mirror m) {
        return s.setValue(HORIZONTAL_FACING,m.mirror(s.getValue(HORIZONTAL_FACING)));
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter world,BlockPos p,CollisionContext ctx) {
        return TerminalMesh.get(s.getValue(FITTED),s.getValue(OCCUPIED),s.getValue(HORIZONTAL_FACING)).shape();
    }
    @Override public BlockEntity newBlockEntity(BlockPos p,BlockState s) { return new Outpost(p,s); }
    @Override protected void tick(BlockState s,ServerLevel level,BlockPos p,RandomSource random) {
        if (level.getBlockEntity(p) instanceof Outpost outpost) outpost.tickSite(level);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level level, BlockPos pos,
                                                       Player player, InteractionHand hand, BlockHitResult hit) {
        if (!Cells.fits(stack) && !stack.is(Expedition.SLATE.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (player instanceof ServerPlayer user && user.mayBuild() && !user.isSpectator()
                && user.serverLevel().mayInteract(user,pos) && level.getBlockEntity(pos) instanceof Outpost outpost)
            outpost.fit(user,stack);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level level, BlockPos p, Player player, BlockHitResult hit) {
        var off=player.getOffhandItem();
        if (!player.getMainHandItem().isEmpty() || Cells.fits(off) || off.is(Expedition.SLATE.get()))
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer user && !user.isSpectator() && level.getBlockEntity(p) instanceof Outpost station)
            station.open(user);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level l,BlockPos p) {
        return l.getBlockEntity(p) instanceof Outpost a ? a.signal() : 0;
    }
    @Override protected void onRemove(BlockState s,Level level,BlockPos p,BlockState next,boolean moving) {
        if (!next.is(this) && level instanceof ServerLevel world && !level.restoringBlockSnapshots
                && world.getBlockEntity(p) instanceof Outpost outpost) outpost.spill(world);
        super.onRemove(s,level,p,next,moving);
        if (!next.is(this) && !level.isClientSide) level.updateNeighbourForOutputSignal(p,this);
    }
    @Override public void appendHoverText(ItemStack item,Item.TooltipContext ctx,List<Component> lines,TooltipFlag flag) {
        lines.add(Expedition.say("tip.hub"));
    }
}
