package com.nucleolab.grid;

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
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.*;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
import static com.nucleolab.grid.Grid.Kind;

/** The face always looks at the operator. Ports use physical neighbours, never a radius. */
public final class GridBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACE=BlockStateProperties.HORIZONTAL_FACING;
    public static final IntegerProperty MODE=IntegerProperty.create("setting",0,4);
    // A suspended frame or conductor can intersect a villager at head height.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }

    public final Kind kind;

    GridBlock(Kind kind) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).strength(1.5f).noOcclusion()
                .lightLevel(s -> s.getValue(LIT) ? 2 : 0));
        this.kind=kind;
        registerDefaultState(defaultBlockState().setValue(FACE,Direction.NORTH)
                .setValue(LIT,false).setValue(MODE,kind==Kind.TAP ? 1 : 0));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACE, MODE, LIT); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos p, CollisionContext context) {
        return GridMesh.unit(kind,s.getValue(MODE),s.getValue(FACE)).shape();
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACE,context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACE,r.rotate(s.getValue(FACE))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.setValue(FACE,m.mirror(s.getValue(FACE))); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return switch(kind) {
            case HUB -> new Inverter(p,s);
            case RACK -> new Frame(p,s);
            case TAP, BANK -> new Branch(p,s);
        };
    }
    @Override protected void tick(BlockState s, ServerLevel world, BlockPos p, RandomSource random) {
        if (world.getBlockEntity(p) instanceof Inverter board) board.dispatchIfDue(world);
        else if (world.getBlockEntity(p) instanceof Branch branch) branch.expire(world);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level world, BlockPos p,
                                                       Player player, InteractionHand hand, BlockHitResult hit) {
        if (kind!=Kind.RACK || !stack.is(Grid.PACK.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (player instanceof ServerPlayer user && user.mayBuild() && !user.isSpectator()
                && world.getBlockEntity(p) instanceof Frame frame) frame.use(user,stack,false);
        return ItemInteractionResult.sidedSuccess(world.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level world, BlockPos p, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || kind==Kind.RACK && player.getOffhandItem().is(Grid.PACK.get()))
            return InteractionResult.PASS;
        if (player instanceof ServerPlayer user && !user.isSpectator()) {
            var be=world.getBlockEntity(p);
            if (be instanceof Inverter board) board.open(user);
            if (be instanceof Frame frame) frame.use(user,ItemStack.EMPTY,user.isShiftKeyDown() && user.mayBuild());
            if (be instanceof Branch branch) branch.use(user);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    @Override public void appendHoverText(ItemStack item, Item.TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
        lines.add(Grid.say("tip."+kind.name().toLowerCase(java.util.Locale.ROOT)));
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return kind==Kind.HUB || kind==Kind.RACK; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level world, BlockPos p) {
        return world.getBlockEntity(p) instanceof Inverter i ? i.signal() : world.getBlockEntity(p) instanceof Frame f?f.comparator():0;
    }
    @Override protected void onPlace(BlockState s,Level level,BlockPos p,BlockState old,boolean moving) {
        if(!old.is(this))GridTopology.dirty(level);
        super.onPlace(s,level,p,old,moving);
    }
    @Override protected void onRemove(BlockState s, Level level, BlockPos p, BlockState next, boolean moving) {
        if (!next.is(this) && level instanceof ServerLevel world && !level.restoringBlockSnapshots
                && level.getBlockEntity(p) instanceof Frame frame) frame.spill(world);
        if(!next.is(this))GridTopology.dirty(level);
        super.onRemove(s,level,p,next,moving);
        if (!level.isClientSide && !next.is(this) && kind==Kind.HUB) level.updateNeighbourForOutputSignal(p,this);
    }
}
