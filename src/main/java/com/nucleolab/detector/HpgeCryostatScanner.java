package com.nucleolab.detector;

import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Validates the 1:1 3x3x4 Liquid-Nitrogen Cooled HPGe Cryostat & Shielded Vault behind the controller:
 *  - Layer 0 (dy=0): LN2 Dewar Tank at center (0,0,0), controller at front-center, lead shield perimeter.
 *  - Layer 1 (dy=1): HPGe Detector Head at center (0,1,0), lead shield perimeter (optional lead_glass front window).
 *  - Layer 2 (dy=2): Open air sample cavity at center (0,2,0), lead shield perimeter (optional lead_glass front window).
 *  - Layer 3 (dy=3): 3x3 lead shield top cap.
 */
public final class HpgeCryostatScanner {
    private HpgeCryostatScanner() {}

    public record ScanResult(boolean valid, boolean leadShielded, String fault, BlockPos dewarPos) {}

    static boolean headPresent(ServerLevel level, BlockPos pos) {
        if (!level.isLoaded(pos)) return false;
        var head = level.getBlockState(pos);
        return head.is(HPGE_DETECTOR_HEAD.get()) || head.is(com.nucleolab.orbital.Orbit.HEAD.get());
    }

    public static ScanResult scan(ServerLevel level, BlockPos controllerPos, Direction front) {
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = controllerPos.relative(back);

        if (!level.isLoaded(center) || !level.isLoaded(center.above(3))) {
            return new ScanResult(false, false, "unloaded", center);
        }
        if (!level.getBlockState(center).is(LN2_DEWAR_TANK.get())) {
            return new ScanResult(false, false, "need_dewar", center);
        }
        if (!headPresent(level, center.above())) {
            return new ScanResult(false, false, "need_head", center);
        }
        if (!level.getBlockState(center.above(2)).isAir()) {
            return new ScanResult(false, false, "cavity_blocked", center);
        }

        boolean shielded = true;
        for (int dy = 0; dy <= 3; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (p.equals(controllerPos)) continue;
                    if (rx == 0 && rz == 0 && dy <= 2) continue;
                    if (!level.isLoaded(p)) return new ScanResult(false, false, "unloaded", center);
                    BlockState st = level.getBlockState(p);
                    boolean frontWindow = (dy == 1 || dy == 2) && rx == 0 && rz == -1
                            && st.is(RadiationContent.LEAD_GLASS.get());
                    if (!isLeadShield(st) && !frontWindow) {
                        shielded = false;
                    }
                }
            }
        }
        return new ScanResult(true, shielded, "ready", center);
    }

    private static boolean isLeadShield(BlockState st) {
        return st.is(MCA_LEAD_CASTLE.get())
                || st.is(RadiationContent.LEAD.get())
                || st.is(RadiationContent.CONCRETE.get());
    }
}
