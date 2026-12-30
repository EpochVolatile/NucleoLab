package com.nucleolab.light;

import com.nucleolab.climate.ClimateData;
import com.nucleolab.physics.climate.LightCycle;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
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

import static com.nucleolab.light.Lighting.say;

/** The wick clock never ticks each frame. Loaded torches account for elapsed
 * game time at scheduled pulses, on inspection, on load and when removed. */
public final class HandTorch extends Block implements EntityBlock {
    public static final DirectionProperty OUT = DirectionProperty.create("mount", d -> d != Direction.DOWN);
    public static final IntegerProperty FIRE = IntegerProperty.create("fire", 0, 3);

    public HandTorch() {
        super(Properties.ofFullCopy(Blocks.TORCH).noCollission().noOcclusion()
                .lightLevel(s -> LightCycle.light(s.getValue(FIRE))));
        registerDefaultState(defaultBlockState().setValue(OUT, Direction.UP).setValue(FIRE, 3));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(OUT, FIRE);
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(OUT, r.rotate(s.getValue(OUT))); }
    @Override protected BlockState mirror(BlockState s, Mirror m) { return s.setValue(OUT, m.mirror(s.getValue(OUT))); }
    @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Clock(p, s); }

    private static BlockState vanilla(BlockState state) {
        var mount = state.getValue(OUT);
        return mount == Direction.UP ? Blocks.TORCH.defaultBlockState()
                : Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, mount);
    }

    @Override protected VoxelShape getShape(BlockState s, BlockGetter world, BlockPos p, CollisionContext ctx) {
        return vanilla(s).getShape(world, p, ctx);
    }
    @Override protected boolean canSurvive(BlockState s, LevelReader world, BlockPos p) {
        var out = s.getValue(OUT);
        return out == Direction.UP ? canSupportCenter(world, p.below(), Direction.UP)
                : WallTorchBlock.canSurvive(world, p, out);
    }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState neighbor, LevelAccessor world,
                                               BlockPos p, BlockPos q) {
        return d == s.getValue(OUT).getOpposite() && !s.canSurvive(world, p)
                ? Blocks.AIR.defaultBlockState() : s;
    }
    // A recovered handle is empty even if it was picked up before the wick expired.
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var side = context.getClickedFace();
        if (side == Direction.DOWN) return null;
        var placed = defaultBlockState().setValue(OUT, side).setValue(FIRE, 0);
        return placed.canSurvive(context.getLevel(), context.getClickedPos()) ? placed : null;
    }
    @Override protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState prior, boolean moving) {
        super.onPlace(state, world, pos, prior, moving);
        if (!prior.is(this) && world instanceof ServerLevel server && state.getValue(FIRE) != 0
                && !server.restoringBlockSnapshots) {
            // The first scheduled tick must precede any longer accounting pulse.
            // Minecraft coalesces equal-position ticks, even when the new one is earlier.
            server.scheduleTick(pos, this, 1);
        }
    }
    @Override public void animateTick(BlockState s, Level world, BlockPos p, RandomSource r) {
        if (s.getValue(FIRE) == 0) return;
        var model = vanilla(s);
        model.getBlock().animateTick(model, world, p, r);
    }
    @Override protected void tick(BlockState s, ServerLevel level, BlockPos p, RandomSource r) {
        if (level.getBlockEntity(p) instanceof Clock c) c.account(level, true);
    }
    @Override protected void onRemove(BlockState s, Level world, BlockPos p, BlockState next, boolean moving) {
        if (!next.is(this) && world instanceof ServerLevel level && !level.restoringBlockSnapshots
                && level.getBlockEntity(p) instanceof Clock c) c.account(level, false);
        super.onRemove(s, world, p, next, moving);
    }
    @Override protected ItemInteractionResult useItemOn(ItemStack stack, BlockState s, Level world, BlockPos p,
                                                       Player player, InteractionHand hand, BlockHitResult hit) {
        if (!stack.is(Lighting.WICK.get())) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (world instanceof ServerLevel level && player instanceof ServerPlayer user && user.mayBuild()
                && level.getBlockEntity(p) instanceof Clock clock) {
            clock.account(level, true);
            if (clock.remaining == 0) {
                clock.remaining = LightCycle.LIFE;
                clock.emitted = 0;
                clock.account(level, true);
                clock.setChanged();
                stack.consume(1, user);
                level.playSound(null, p, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, .7f, 1.1f);
                Lighting.award(user, "rekindle");
            }
            clock.read(user);
        }
        return ItemInteractionResult.sidedSuccess(world.isClientSide);
    }
    @Override protected InteractionResult useWithoutItem(BlockState s, Level w, BlockPos p, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || player.getOffhandItem().is(Lighting.WICK.get())) return InteractionResult.PASS;
        if (w instanceof ServerLevel level && player instanceof ServerPlayer user && w.getBlockEntity(p) instanceof Clock c) {
            c.account(level, true);
            c.read(user);
        }
        return InteractionResult.sidedSuccess(w.isClientSide);
    }

    public static final class Clock extends BlockEntity {
        private int remaining;
        private double emitted;
        private long last = -1;
        Clock(BlockPos p, BlockState state) {
            super(Lighting.FLAME.get(), p, state);
            remaining = state.getValue(FIRE) == 0 ? 0 : LightCycle.LIFE;
        }
        void placed(ServerLevel server) {
            if (last < 0) {
                last = server.getGameTime();
                setChanged();
            }
            server.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
        }
        @Override public void onLoad() {
            super.onLoad();
            if (level instanceof ServerLevel server && remaining > 0) {
                if (last < 0) last = server.getGameTime();
                if (server.getBlockEntity(worldPosition) == this && !isRemoved()) account(server, true);
            }
        }
        private void account(ServerLevel server, boolean update) {
            long now = server.getGameTime();
            var pulse = LightCycle.burn(remaining, last < 0 ? 0 : now - last);
            last = now;
            if (pulse.grams() > 0) {
                emitted += ClimateData.get(server).emitMeasured(server, worldPosition, pulse.grams());
                remaining = pulse.left();
                setChanged();
            }
            if (!update || isRemoved()) return;
            var state = getBlockState();
            if (state.getValue(FIRE) != pulse.stage()) {
                server.setBlock(worldPosition, state.setValue(FIRE, pulse.stage()), Block.UPDATE_ALL);
                if (pulse.stage() == 0) server.playSound(null, worldPosition,
                        SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, .6f, .84f);
            }
            if (remaining > 0) server.scheduleTick(worldPosition, state.getBlock(), pulse.untilNext());
        }
        public int secondsLeft() {
            long elapsed = level == null || last < 0 ? 0 : Math.max(0, level.getGameTime() - last);
            return LightCycle.burn(remaining, elapsed).seconds();
        }
        private void read(ServerPlayer user) {
            var pulse = LightCycle.burn(remaining, 0);
            var grams = String.format(java.util.Locale.ROOT, "%.2f", emitted);
            user.displayClientMessage(remaining == 0 ? say("ash", grams) :
                    say("fire", pulse.seconds(), LightCycle.light(pulse.stage()), grams), true);
        }
        @Override protected void loadAdditional(CompoundTag t, HolderLookup.Provider lookup) {
            super.loadAdditional(t, lookup);
            remaining = Math.clamp(t.getInt("fuel"), 0, LightCycle.LIFE);
            emitted = t.getDouble("emitted");
            if (!Double.isFinite(emitted) || emitted < 0) emitted = 0;
            last = t.contains("last") ? t.getLong("last") : -1;
        }
        @Override protected void saveAdditional(CompoundTag t, HolderLookup.Provider lookup) {
            super.saveAdditional(t, lookup);
            t.putInt("fuel", remaining);
            t.putDouble("emitted", emitted);
            t.putLong("last", last);
        }
    }
}
