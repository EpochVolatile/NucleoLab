package com.nucleolab.detector;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Validates the 3x3x3 Microwave Plasma CVD Diamond Reactor:
 *  - Controller centered on front bottom edge facing outward (y = 0)
 *  - Center block (cx, y+1, cz) MUST be hollow air for the H2/CH4 microwave plasma dome
 *  - Front mid viewport (cx, y+1, front) accepts glass or casing
 *  - All remaining outer shell blocks must be cvd_chamber_casing
 */
public final class CvdReactorScanner {
    private CvdReactorScanner() {}

    public record ScanResult(boolean valid, String fault, BlockPos center) {}

    public static ScanResult scan(ServerLevel level, BlockPos controllerPos, Direction front) {
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos centerBase = controllerPos.relative(back);

        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = centerBase.relative(right, dx).relative(back, dz).above(dy);
                    if (!level.isLoaded(p)) return new ScanResult(false, "unloaded", centerBase);
                    if (p.equals(controllerPos)) continue;
                    var state = level.getBlockState(p);
                    if (dy == 1 && dx == 0 && dz == 0) {
                        if (!state.isAir()) return new ScanResult(false, "cavity_blocked", centerBase);
                        continue;
                    }
                    if (dy == 1 && dx == 0 && dz == -1) {
                        if (!(state.is(CVD_CHAMBER_CASING.get()) || state.is(Blocks.GLASS) || state.is(Blocks.TINTED_GLASS))) {
                            return new ScanResult(false, "casing", centerBase);
                        }
                        continue;
                    }
                    if (!state.is(CVD_CHAMBER_CASING.get())) {
                        return new ScanResult(false, "casing", centerBase);
                    }
                }
            }
        }
        return new ScanResult(true, "ready", centerBase);
    }
}
