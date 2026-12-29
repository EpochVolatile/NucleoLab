package com.nucleolab.plant;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.plant.PlantContent.*;

/**
 * Validates a monumental horizontal multi-stage kinetic turbine-generator:
 * cross-section 5x5 or 7x7, length 11 to 21 blocks (flagship 5x5x15 = 5m tall x 15m long!).
 * Controller sits on the front face at y=1 center; centerline holds turbine shafts, blade rotors,
 * and rear copper generator coils; exhaust coolant_ports feed into the hyperbolic cooling tower.
 */
public final class GiantTurbineStructure {
    public record Layout(boolean valid, int width, int length, int stages, int coils,
                         List<BlockPos> exhaustPorts, BlockPos centerPos) {}

    private GiantTurbineStructure() {}

    public static BlockPos at(BlockPos controller, Direction front, int width, int x, int y, int z) {
        int half = width / 2;
        return controller.relative(front.getCounterClockWise(), x - half)
                .above(y - 1)
                .relative(front.getOpposite(), z);
    }

    static BlockPos unavailable(ServerLevel level,BlockPos panel,Direction front) {
        var span=front.getClockWise();
        var missing=com.nucleolab.server.LoadedArea.missing(level,panel.relative(span,-3),panel.relative(span,3));
        if(missing!=null)return missing;
        int width=detectWidth(level,panel,front);
        if(width<5)return null;
        int length=detectLength(level,panel,front,width);
        return com.nucleolab.server.LoadedArea.missing(level,at(panel,front,width,0,0,0),
                at(panel,front,width,width-1,0,Math.min(20,length)));
    }

    public static Layout inspect(ServerLevel level, BlockPos controller, Direction front) {
        var island=IslandWorks.turbine(level,controller,front);
        if(island!=null)return island;
        int width = detectWidth(level, controller, front);
        int length = width > 0 ? detectLength(level, controller, front, width) : 0;
        if (width < 5 || length < 11) {
            return new Layout(false, 0, 0, 0, 0, List.of(), controller);
        }

        int half = width / 2;
        boolean sealed = true;
        int stages = 0, coils = 0, shaftBlocks = 0;
        var ports = new ArrayList<BlockPos>();

        for (int z = 0; z < length; z++) {
            for (int y = 0; y < width; y++) {
                for (int x = 0; x < width; x++) {
                    var pos = at(controller, front, width, x, y, z);
                    if (!level.isLoaded(pos)) return new Layout(false, 0, 0, 0, 0, List.of(), controller);
                    var st = level.getBlockState(pos);
                    boolean onShell = x == 0 || x == width - 1 || y == 0 || y == width - 1 || z == 0 || z == length - 1;
                    if (onShell) {
                        if (pos.equals(controller)) continue;
                        if (st.is(COOLANT_PORT.get())) {
                            if (z > 0) ports.add(pos);
                        } else if (!isShell(st)) {
                            sealed = false;
                        }
                    } else if (x == half && y == half) {
                        if (st.is(TURBINE_BLADE.get())) { stages++; shaftBlocks++; }
                        else if (st.is(GENERATOR_COIL.get())) { coils++; shaftBlocks++; }
                        else if (st.is(TURBINE_SHAFT.get())) shaftBlocks++;
                    }
                }
            }
        }
        boolean valid = sealed && stages >= 3 && coils >= 1 && shaftBlocks >= length - 2;
        var center = at(controller, front, width, half, half, length / 2);
        return new Layout(valid, width, length, stages, coils, List.copyOf(ports), center);
    }

    private static int detectWidth(ServerLevel level, BlockPos controller, Direction front) {
        var right = front.getCounterClockWise();
        int left = 0, r = 0;
        for (int i = 1; i <= 3; i++) {
            if (isWallOrPort(level, controller.relative(right.getOpposite(), i))) left = i; else break;
        }
        for (int i = 1; i <= 3; i++) {
            if (isWallOrPort(level, controller.relative(right, i))) r = i; else break;
        }
        int half = Math.min(left, r);
        int w = half * 2 + 1;
        return (w == 5 || w == 7) ? w : 0;
    }

    private static int detectLength(ServerLevel level, BlockPos controller, Direction front, int width) {
        var corner = at(controller, front, width, 0, 0, 0);
        var back = front.getOpposite();
        int len = 0;
        for (int z = 0; z < 21; z++) {
            var p = corner.relative(back, z);
            if (level.isLoaded(p) && isShell(level.getBlockState(p))) len = z + 1; else break;
        }
        return len;
    }

    private static boolean isWallOrPort(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return false;
        var st = level.getBlockState(pos);
        return isShell(st) || st.is(COOLANT_PORT.get());
    }

    private static boolean isShell(BlockState st) {
        return st.is(TURBINE_CASING.get()) || st.is(TURBINE_WINDOW.get()) || st.is(TURBINE_CONTROLLER.get());
    }
}
