package com.nucleolab.detector;

import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * Scans the optional 3x3x3 Low-Background Lead Castle behind the MCA Spectrometer Controller.
 * Center cell (0,1,0) behind the controller is the shielded measurement cavity; surrounding
 * walls/floor/roof of lead_block, mca_lead_castle, or heavy_concrete suppress ambient background by 94%.
 * A front lead_glass window at (0,1,-1) permits visual inspection of the glowing scintillator inside.
 */
public final class McaCastleScanner {
    private McaCastleScanner() {}

    public record ScanResult(boolean leadShielded, int shieldBlocks, BlockPos cavityCenter) {}

    public static ScanResult scan(ServerLevel level, BlockPos controllerPos, Direction front) {
        Direction back = front.getOpposite();
        Direction right = front.getClockWise();
        BlockPos center = controllerPos.relative(back);
        BlockPos cavity = center.above();
        if (!level.isLoaded(cavity) || !level.getBlockState(cavity).isAir()) {
            return new ScanResult(false, 0, cavity);
        }

        int shieldCount = 0;
        boolean complete = true;
        for (int dy = 0; dy <= 2; dy++) {
            for (int rx = -1; rx <= 1; rx++) {
                for (int rz = -1; rz <= 1; rz++) {
                    BlockPos p = center.relative(right, rx).relative(back, rz).above(dy);
                    if (p.equals(controllerPos) || p.equals(cavity)) continue;
                    if (!level.isLoaded(p)) return new ScanResult(false, shieldCount, cavity);
                    BlockState st = level.getBlockState(p);
                    boolean frontWindow = dy == 1 && rx == 0 && rz == -1 && st.is(RadiationContent.LEAD_GLASS.get());
                    if (isLeadShield(st) || frontWindow) {
                        shieldCount++;
                    } else {
                        complete = false;
                    }
                }
            }
        }
        return new ScanResult(complete && shieldCount >= 24, shieldCount, cavity);
    }

    private static boolean isLeadShield(BlockState state) {
        return state.is(MCA_LEAD_CASTLE.get())
                || state.is(RadiationContent.LEAD.get())
                || state.is(RadiationContent.CONCRETE.get());
    }
}
