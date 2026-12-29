package com.nucleolab.reactor;

import com.nucleolab.physics.reactor.ReactorCellType;
import com.nucleolab.physics.reactor.ReactorGrid;
import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.physics.reactor.ReactorCellType.*;
import static com.nucleolab.reactor.ReactorContent.*;

/** The complete outside dimensions include the sealed floor and the upper rim. */
public record PoolStructure(int size, ReactorGrid grid, Fault fault, BlockPos location) {
    public static final ReactorGrid REFERENCE = ReactorGrid.rows("#G#", "GFG", "#C#");

    public enum Fault {
        NONE, FRONT, UNLOADED, FLOOR, CORE, RIM, MISSING_FUEL, MISSING_ROD, WATER, OPEN_TOP;

        public String key() {
            return "pool.nucleolab.fault." + name().toLowerCase(Locale.ROOT);
        }
    }

    public boolean valid() { return fault == Fault.NONE; }

    public Component diagnosis() {
        return Component.translatable(fault.key(), location.getX(), location.getY(), location.getZ());
    }

    /** y starts at the floor. In a plan with the front rim at the top, x increases to the right. */
    public static BlockPos at(BlockPos controller, Direction front, int n, int x, int y, int z) {
        return controller.relative(front.getClockWise(), x - (n - 1) / 2)
                .relative(front.getOpposite(), z).above(y - n + 1);
    }

    public static PoolStructure inspect(ServerLevel level, BlockPos controller, Direction front) {
        if (GalleryPool.large(level, controller)) return GalleryPool.inspect(level, controller, front);
        var right = front.getClockWise();
        int leftSpan = span(level, controller, right.getOpposite());
        int rightSpan = span(level, controller, right);
        // A truncated rim must not masquerade as a smaller dry reactor.
        if (leftSpan < 0 || rightSpan < 0)
            return fault(3,Fault.UNLOADED,controller.relative(right,leftSpan<0?leftSpan:-rightSpan));
        int n = leftSpan + rightSpan + 1;
        if (n < 3 || n > 5 || leftSpan != (n - 1) / 2) return fault(3, Fault.FRONT, controller);

        var missing=com.nucleolab.server.LoadedArea.missing(level,at(controller,front,n,0,0,0),
                at(controller,front,n,n-1,0,n-1));
        if (missing!=null) return fault(n,Fault.UNLOADED,missing);
        for (int x = 0; x < n; x++) for (int z = 0; z < n; z++) {
            var base = at(controller, front, n, x, 0, z);
            if (!level.isLoaded(base)) return fault(n, Fault.UNLOADED, base);
            if (!level.getBlockState(base).is(GRID.get())) return fault(n, Fault.FLOOR, base);
        }
        var cells = new ArrayList<ReactorCellType>(n * n);
        for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) {
            boolean edge = x == 0 || x == n - 1 || z == 0 || z == n - 1;
            var pos = at(controller, front, n, x, 1, z);
            var cell = cell(level.getBlockState(pos), edge);
            if (cell == EMPTY) return fault(n, Fault.CORE, pos);
            cells.add(cell);
            for (int y = 2; y < n; y++) {
                var upper = at(controller, front, n, x, y, z);
                var state = level.getBlockState(upper);
                if (edge) {
                    if (!state.is(upper.equals(controller) ? CONTROLLER.get() : WALL.get()))
                        return fault(n, Fault.RIM, upper);
                } else if (!water(state)) return fault(n, Fault.WATER, upper);
            }
            var opening = at(controller, front, n, x, n, z);
            if (!edge && !level.getBlockState(opening).isAir()) return fault(n, Fault.OPEN_TOP, opening);
        }
        var grid = new ReactorGrid(n, cells);
        if (grid.count(LEU_FUEL_ROD) == 0) return fault(n, Fault.MISSING_FUEL, controller);
        if (grid.count(CONTROL_ROD) == 0) return fault(n, Fault.MISSING_ROD, controller);
        return new PoolStructure(n, grid, Fault.NONE, controller);
    }

    private static int span(ServerLevel level, BlockPos origin, Direction direction) {
        int length = 0;
        for (int i = 1; i <= 2; i++) {
            BlockPos pos = origin.relative(direction, i);
            if (!level.isLoaded(pos)) return -i;
            if (!level.getBlockState(pos).is(WALL.get())) break;
            length++;
        }
        return length;
    }

    static PoolStructure fault(int n, Fault fault, BlockPos pos) {
        return new PoolStructure(n, new ReactorGrid(n, java.util.Collections.nCopies(n * n, EMPTY)), fault, pos);
    }

    private static boolean water(BlockState state) {
        return state.is(Blocks.WATER) && state.getFluidState().isSource();
    }

    private static ReactorCellType cell(BlockState state, boolean edge) {
        if (state.is(GRAPHITE.get())) return GRAPHITE_MODERATOR;
        if (state.is(CONTROL.get())) return CONTROL_ROD;
        if (edge) return state.is(WALL.get()) ? REFLECTOR : EMPTY;
        if (state.is(FUEL.get())) return LEU_FUEL_ROD;
        if (water(state)) return WATER_COOLANT;
        return EMPTY;
    }
}
