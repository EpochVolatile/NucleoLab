package com.nucleolab.grid;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;

/** No ticking entities or energy buffers along a cable. The connector mask
 * describes the mesh. Traversal always checks the present neighbour. */
public final class Bus extends Block {
    private static final BooleanProperty[] ARMS = {BlockStateProperties.DOWN, BlockStateProperties.UP,
            BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST};

    // A suspended frame or conductor can intersect a villager at head height.
    @Override public net.minecraft.world.level.pathfinder.PathType getBlockPathType(
            BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob) {
        return net.minecraft.world.level.pathfinder.PathType.BLOCKED;
    }

    Bus() {
        super(Properties.ofFullCopy(Blocks.COPPER_BLOCK).noOcclusion().strength(.65f));
        var initial = defaultBlockState();
        for (var property : ARMS) initial = initial.setValue(property, false);
        registerDefaultState(initial);
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ARMS); }
    public static int mask(BlockState s) {
        int result = 0;
        for (int i=0;i<6;i++) if (s.getValue(ARMS[i])) result |= 1 << i;
        return result;
    }
    @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos p, CollisionContext c) {
        return GridMesh.trunk(mask(s)).shape();
    }
    public static boolean joins(BlockState neighbor, Direction toNeighbor) {
        return neighbor.getBlock() instanceof Bus || toNeighbor.getAxis().isHorizontal()
                && (neighbor.getBlock() instanceof com.nucleolab.hv.LineBlock
                    || neighbor.is(com.nucleolab.plant.PlantContent.TURBINE_CASING.get()))
                || toNeighbor == Direction.DOWN
                && (neighbor.is(Grid.HUB.get()) || neighbor.is(Grid.TAP.get()));
    }
    public static BlockState align(BlockState s, BlockPos p, java.util.Map<BlockPos,BlockState> plan) {
        for (var d : Direction.values()) {
            var near=plan.get(p.relative(d));
            s = s.setValue(ARMS[d.ordinal()], near != null && joins(near,d));
        }
        return s;
    }
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        var state = defaultBlockState();
        var level = context.getLevel();
        for (var d : Direction.values()) {
            var near = context.getClickedPos().relative(d);
            if (level.isLoaded(near)) state = state.setValue(ARMS[d.ordinal()], joins(level.getBlockState(near), d));
        }
        return state;
    }
    @Override protected void onPlace(BlockState s,net.minecraft.world.level.Level l,BlockPos p,BlockState old,boolean moving) {
        if(!old.is(this) || mask(old)!=mask(s))GridTopology.dirty(l);
        super.onPlace(s,l,p,old,moving);
    }
    @Override protected void onRemove(BlockState s,net.minecraft.world.level.Level l,BlockPos p,BlockState next,boolean moving) {
        if(!next.is(this))GridTopology.dirty(l);
        super.onRemove(s,l,p,next,moving);
    }
    @Override protected BlockState updateShape(BlockState s, Direction d, BlockState next, LevelAccessor world,
                                                BlockPos p, BlockPos q) {
        return s.setValue(ARMS[d.ordinal()], joins(next,d));
    }
    @Override protected BlockState rotate(BlockState s, Rotation r) {
        var out = s;
        for (var d : Direction.Plane.HORIZONTAL)
            out = out.setValue(ARMS[r.rotate(d).ordinal()], s.getValue(ARMS[d.ordinal()]));
        return out;
    }
    @Override protected BlockState mirror(BlockState s, Mirror m) {
        var out = s;
        for (var d : Direction.Plane.HORIZONTAL)
            out = out.setValue(ARMS[m.mirror(d).ordinal()], s.getValue(ARMS[d.ordinal()]));
        return out;
    }
    @Override public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tips, TooltipFlag flag) {
        tips.add(Grid.say("tip.bus"));
    }
}
