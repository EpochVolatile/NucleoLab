package com.nucleolab.detector;

import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Validates the 1:1 3x5x3 vertical single-crystal growth furnace behind the controller:
 * - Layer 0 (base): 3x3 crystal_furnace_casing with controller at front-center.
 * - Layers 1..3 (heated thermal gradient column): hollow center air shaft surrounded by casing
 *   (side centers may be glass or lead_glass viewports so players watch the glowing crucible/boule).
 * - Layer 4 (top cap): 3x3 casing with optional crystal_puller_head at center (required for Czochralski!).
 */
public final class CrystalFurnaceScanner {
    private CrystalFurnaceScanner() {}

    public record ScanResult(
            boolean valid,
            boolean hasPullerHead,
            String fault,
            BlockPos centerBase,
            BlockPos faultPos
    ) {}

    public static ScanResult scan(ServerLevel level, BlockPos controllerPos, Direction front) {
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = controllerPos.relative(back);

        for (int dy = 0; dy <= 4; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (!level.isLoaded(p)) {
                        return new ScanResult(false, false, "unloaded", center, p);
                    }
                    if (p.equals(controllerPos)) continue;
                    BlockState st = level.getBlockState(p);

                    if (dy == 0) {
                        if (!st.is(CRYSTAL_FURNACE_CASING.get())) {
                            return new ScanResult(false, false, "casing", center, p);
                        }
                    } else if (dy <= 3) {
                        if (rx == 0 && rz == 0) {
                            if (!st.isAir()) {
                                return new ScanResult(false, false, "hollow", center, p);
                            }
                        } else {
                            boolean corner = Math.abs(rx) == 1 && Math.abs(rz) == 1;
                            if (corner) {
                                if (!st.is(CRYSTAL_FURNACE_CASING.get())) {
                                    return new ScanResult(false, false, "casing", center, p);
                                }
                            } else if (!isWallOrWindow(st)) {
                                return new ScanResult(false, false, "casing", center, p);
                            }
                        }
                    } else {
                        if (rx == 0 && rz == 0) {
                            if (!st.is(CRYSTAL_FURNACE_CASING.get()) && !st.is(CRYSTAL_PULLER_HEAD.get())) {
                                return new ScanResult(false, false, "cap", center, p);
                            }
                        } else if (!st.is(CRYSTAL_FURNACE_CASING.get())) {
                            return new ScanResult(false, false, "casing", center, p);
                        }
                    }
                }
            }
        }
        boolean hasPuller = level.getBlockState(center.above(4)).is(CRYSTAL_PULLER_HEAD.get());
        return new ScanResult(true, hasPuller, "ready", center, BlockPos.ZERO);
    }

    private static boolean isWallOrWindow(BlockState state) {
        return state.is(CRYSTAL_FURNACE_CASING.get())
                || state.is(RadiationContent.LEAD_GLASS.get())
                || state.is(Blocks.GLASS)
                || state.is(Blocks.TINTED_GLASS);
    }
}
