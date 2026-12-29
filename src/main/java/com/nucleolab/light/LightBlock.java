package com.nucleolab.light;

import com.nucleolab.physics.climate.LightCycle.Fixture;
import java.util.List;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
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

/** Overhead sockets for the task light and round high bay. The flood plugs in below. */
public final class LightBlock extends Block implements EntityBlock {
    public static final DirectionProperty FACE = BlockStateProperties.HORIZONTAL_FACING;
    public final Fixture fixture;
    public final boolean street;

    LightBlock() { this(null); }
    LightBlock(Fixture fixture) { this(fixture,false); }
    LightBlock(Fixture fixture,boolean street) {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().forceSolidOn().strength(1.25f)
                .lightLevel(s -> s.getValue(LIT) ? (fixture == null ? 3 : fixture.light) : 0));
        this.fixture = fixture;
        this.street=street;
        registerDefaultState(defaultBlockState().setValue(FACE, Direction.NORTH).setValue(LIT, false));
    }
    public LightMesh mesh(Direction front) {
        return street?com.nucleolab.town.Memorial.lantern(front):LightMesh.unit(fixture,front);
    }
    boolean socket(BlockState s, Direction d) {
        return fixture == null ? d != s.getValue(FACE) : d == (fixture == Fixture.FLOOD || street ? Direction.DOWN : Direction.UP);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACE, LIT); }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos p, CollisionContext ctx) {
        return mesh(s.getValue(FACE)).shape();
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACE, context.getHorizontalDirection().getOpposite());
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACE, r.rotate(s.getValue(FACE))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.setValue(FACE, m.mirror(s.getValue(FACE))); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) {
        return fixture == null ? new Feed(p, s) : new LightPoint(p, s);
    }
    @Override protected void tick(BlockState s, ServerLevel level, BlockPos p, RandomSource random) {
        if (level.getBlockEntity(p) instanceof Feed feed) feed.check(level);
        else if (level.getBlockEntity(p) instanceof LightPoint lamp) lamp.expire(level);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (player instanceof ServerPlayer user) {
            if (world.getBlockEntity(pos) instanceof Feed feed) feed.open(user);
            if (world.getBlockEntity(pos) instanceof LightPoint lamp) lamp.tap(user);
        }
        return InteractionResult.sidedSuccess(world.isClientSide);
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        if (fixture == null) tips.add(Lighting.say("tip.feed"));
        else tips.add(Lighting.say(fixture == Fixture.FLOOD ? "tip.bottom" : "tip.top", fixture.rate, fixture.light));
    }
    @Override protected boolean hasAnalogOutputSignal(BlockState s) { return fixture == null; }
    @Override protected int getAnalogOutputSignal(BlockState s, Level world, BlockPos p) {
        return world.getBlockEntity(p) instanceof Feed f ? f.signal() : 0;
    }
    @Override protected void onRemove(BlockState s, Level world, BlockPos p, BlockState next, boolean moving) {
        super.onRemove(s, world, p, next, moving);
        if (!world.isClientSide && !next.is(this) && fixture == null) world.updateNeighbourForOutputSignal(p, this);
    }
}
