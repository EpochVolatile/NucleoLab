package com.nucleolab.machine;

import java.util.function.BiFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A single inventory at the operator's feet. Compact is the legacy state,
 * also used by the existing multiblock plans and the inventory icon. */
public class FloorInstrumentBlock extends MachineBlock {
    public enum Mode implements StringRepresentable {
        COMPACT(null), NORTH(Direction.NORTH), EAST(Direction.EAST), SOUTH(Direction.SOUTH), WEST(Direction.WEST);
        public final Direction front;
        Mode(Direction front) { this.front = front; }
        public String getSerializedName() { return front == null ? "compact" : front.getName(); }
        public static Mode facing(Direction direction) {
            return switch (direction) {
                case EAST -> EAST;
                case WEST -> WEST;
                case SOUTH -> SOUTH;
                default -> NORTH;
            };
        }
    }
    public static final EnumProperty<Mode> MODE = EnumProperty.create("installation", Mode.class);

    public FloorInstrumentBlock(BiFunction<BlockPos, BlockState, ? extends LabMachine> factory) {
        super(factory);
        registerDefaultState(defaultBlockState().setValue(MODE,Mode.COMPACT));
    }

    // The stepped rotor/column is not a stair. A path node at the centre
    // of its lower shell can strand a villager against the upper section.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        if (state.getValue(MODE).front == null) return super.getBlockPathType(state, level, pos, mob);
        return net.minecraft.world.level.pathfinder.PathType.FENCE;
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MODE);
    }

    public String equipmentId() { return BuiltInRegistries.BLOCK.getKey(this).getPath(); }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter view, BlockPos pos, CollisionContext ctx) {
        var front = state.getValue(MODE).front;
        if (front == null) return super.getShape(state,view,pos,ctx);
        return InstrumentLayout.of(equipmentId()).get(BlockPos.ZERO).shape(front);
    }

    private boolean fits(Level level, BlockPos origin, Direction front) {
        for (var part : InstrumentLayout.of(equipmentId()).values()) {
            var pos = origin.offset(part.delta(front));
            if (!level.isInWorldBounds(pos) || !level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos))
                return false;
            if (!pos.equals(origin) && (!level.isEmptyBlock(pos)
                    || !level.getBlockState(pos).getCollisionShape(level,pos).isEmpty())) return false;
            if (!level.isUnobstructed(null, part.shape(front).move(pos.getX(),pos.getY(),pos.getZ()))) return false;
        }
        return true;
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var front = context.getHorizontalDirection().getOpposite();
        var user = context.getPlayer();
        if (user == null || context.isSecondaryUseActive() || !fits(context.getLevel(),context.getClickedPos(),front))
            return defaultBlockState();
        for (var cell : InstrumentLayout.of(equipmentId()).values()) {
            if (!context.getLevel().mayInteract(user,context.getClickedPos().offset(cell.delta(front))))
                return defaultBlockState();
        }
        return defaultBlockState().setValue(MODE,Mode.facing(front));
    }

    @Override public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity user, ItemStack stack) {
        super.setPlacedBy(level,pos,state,user,stack);
        var front = state.getValue(MODE).front;
        if (front == null || level.isClientSide || level.getBlockState(pos) != state) return;
        if (!fits(level,pos,front)) {
            fold(level,pos,state);
            return;
        }
        for (var cell : InstrumentLayout.of(equipmentId()).values()) {
            if (cell.offset.equals(BlockPos.ZERO)) continue;
            var p = pos.offset(cell.delta(front));
            if (level.getBlockState(pos) != state || !level.isEmptyBlock(p)
                    || !level.setBlock(p, InstrumentSection.state(cell,front), Block.UPDATE_ALL)) {
                fold(level,pos,state);
                return;
            }
        }
    }

    // A player can dismantle a part while its anchor chunk is asleep.
    // Check only split installations and never force the missing chunk in.
    @Override protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state,level,pos,old,moving);
        var front = state.getValue(MODE).front;
        if (level.isClientSide || front == null) return;
        for (var cell : InstrumentLayout.of(equipmentId()).values()) {
            var p = pos.offset(cell.delta(front));
            if ((pos.getX() >> 4) != (p.getX() >> 4) || (pos.getZ() >> 4) != (p.getZ() >> 4)) {
                level.scheduleTick(pos,this,100);
                break;
            }
        }
    }

    @Override protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        var front = state.getValue(MODE).front;
        if (front == null) return;
        for (var cell : InstrumentLayout.of(equipmentId()).values()) {
            if (cell.offset.equals(BlockPos.ZERO)) continue;
            var p = pos.offset(cell.delta(front));
            if (level.isLoaded(p) && level.getBlockState(p) != InstrumentSection.state(cell,front)) {
                fold(level,pos,state);
                return;
            }
        }
        level.scheduleTick(pos,this,100);
    }

    void fold(Level level, BlockPos pos, BlockState state) {
        if (level.getBlockState(pos) == state) level.setBlockAndUpdate(pos,defaultBlockState());
        clear(level,pos,state.getValue(MODE).front);
    }

    private void clear(Level level, BlockPos pos, Direction front) {
        if (front == null || level.isClientSide) return;
        for (var cell : InstrumentLayout.of(equipmentId()).values()) {
            if (cell.offset.equals(BlockPos.ZERO)) continue;
            var p = pos.offset(cell.delta(front));
            if (level.isLoaded(p) && level.getBlockState(p) == InstrumentSection.state(cell,front))
                level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
        }
    }

    @Override protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!next.is(this) && !level.restoringBlockSnapshots) clear(level,pos,state.getValue(MODE).front);
        super.onRemove(state,level,pos,next,moving);
    }
}
