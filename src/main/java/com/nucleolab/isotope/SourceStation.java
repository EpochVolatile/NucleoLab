package com.nucleolab.isotope;

import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.machine.MachineBlock;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

public final class SourceStation extends MachineBlock {
    public static final DirectionProperty FACE = HORIZONTAL_FACING;
    final Isotopes.Stage stage;

    public SourceStation(Isotopes.Stage stage) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).lightLevel(s -> s.getValue(LIT) ? 6 : 0), SourceBench::new);
        this.stage = stage;
        registerDefaultState(defaultBlockState().setValue(FACE, Direction.NORTH).setValue(LIT, false));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACE, LIT);
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACE, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACE, r.rotate(s.getValue(FACE))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACE))); }
    @Override public void appendHoverText(ItemStack item, Item.TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Isotopes.text("tip." + stage.key));
    }

    @Override protected ItemInteractionResult useItemOn(ItemStack item, BlockState state, Level world, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (stage == Isotopes.Stage.GAUGE && hand == InteractionHand.MAIN_HAND && item.is(Items.PAPER)) {
            if (player instanceof ServerPlayer user && world.getBlockEntity(pos) instanceof SourceBench bench)
                bench.print(user);
            return ItemInteractionResult.sidedSuccess(world.isClientSide);
        }
        return super.useItemOn(item, state, world, pos, player, hand, hit);
    }

    @Override protected boolean isSignalSource(BlockState state) { return stage == Isotopes.Stage.GAUGE; }
    @Override protected int getSignal(BlockState s, BlockGetter world, BlockPos p, Direction d) {
        return stage == Isotopes.Stage.GAUGE && world.getBlockEntity(p) instanceof SourceBench b ? b.signal() : 0;
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return true; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level world, BlockPos p) {
        return world.getBlockEntity(p) instanceof SourceBench b ? b.signal() : 0;
    }
    @Override protected void onRemove(BlockState s, Level world, BlockPos p, BlockState next, boolean moving) {
        super.onRemove(s, world, p, next, moving);
        if (!world.isClientSide && !next.is(this)) {
            if (stage == Isotopes.Stage.GAUGE) world.updateNeighborsAt(p, this);
            world.updateNeighbourForOutputSignal(p, this);
        }
    }

    /** A passive scintillator head with no inventory and no tick cost. */
    public static final class Receiver extends InstrumentBlock {
        Receiver() {
            super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion());
            registerDefaultState(defaultBlockState().setValue(FACE, Direction.NORTH));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
            b.add(FACE);
        }
        @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
            return defaultBlockState().setValue(FACE, context.getHorizontalDirection().getOpposite());
        }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACE, r.rotate(s.getValue(FACE))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACE))); }
        @Override public void appendHoverText(ItemStack item, Item.TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
            tips.add(Isotopes.text("tip.transmission_receiver"));
        }
    }
}
