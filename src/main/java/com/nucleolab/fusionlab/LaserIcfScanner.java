package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * Scans a monumental 1:1 Steve-scale 11x11x11 spherical Laser ICF Target Chamber (10 m NIF /
 * SG-III / LMJ scale) directly behind the controller, locating all converging Laser Beamline
 * Ports, the central Gold Hohlraum Target Pedestal, and surrounding High-Voltage Capacitor Banks.
 */
public final class LaserIcfScanner {
    public static final int DIAMETER = 11;
    public static final int RADIUS = 5;

    private LaserIcfScanner() {}

    public record ScanResult(
            boolean valid,
            String diagnostic,
            BlockPos center,
            int hullBlocks,
            int beamlineCount,
            int capacitorBanks,
            boolean hasHohlraumPedestal,
            List<BlockPos> beamPorts
    ) {}

    public static BlockPos chamberCenter(BlockPos controller, Direction front) {
        // Controller sits at the outer equator of the 11x11x11 sphere (y = center.y - 4, z = center.z - 5)
        // Wait: placing controller at ground-accessible equator/lower rim: center is 5 blocks back and 4 blocks up!
        return controller.relative(front.getOpposite(), RADIUS).above(RADIUS - 1);
    }

    public static boolean isChamberBlock(BlockState st) {
        return st.is(TARGET_CHAMBER_HULL.get())
                || st.is(LASER_BEAMLINE_PORT.get())
                || st.is(LASER_ICF_CONTROLLER.get())
                || st.is(FusionContent.WINDOW.get())
                || st.is(CRYOSTAT_WALL.get());
    }

    public static ScanResult scan(ServerLevel level, BlockPos controller, Direction front) {
        var site = FusionConsole.inspectSite(level, controller);
        BlockPos center = site!=null && site.scale!=null ? site.at(0,11,site.scale.center()) : chamberCenter(controller, front);
        int hullBlocks = 0;
        int interiorAir = 0;
        int capacitors = 0;
        boolean hasHohlraum = false;
        var ports = new ArrayList<BlockPos>();

        for (int dy = -RADIUS; dy <= RADIUS; dy++) {
            for (int dz = -RADIUS; dz <= RADIUS; dz++) {
                for (int dx = -RADIUS; dx <= RADIUS; dx++) {
                    double r = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (r > RADIUS + 0.55) continue;
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.isLoaded(pos)) {
                        return new ScanResult(false, "unloaded", center, 0, 0, 0, false, List.of());
                    }
                    BlockState st = level.getBlockState(pos);
                    if (dx == 0 && dy == 0 && dz == 0) {
                        if (st.is(HOHLRAUM_PEDESTAL.get())) hasHohlraum = true;
                        continue;
                    }
                    if (r >= RADIUS - 0.85 && r <= RADIUS + 0.55) {
                        if (isChamberBlock(st) || (site!=null && site.sectional
                                && st.getBlock() instanceof com.nucleolab.machine.ArcSection
                                && st.getValue(com.nucleolab.machine.ArcSection.PART).startsWith("field_nif_"))) {
                            hullBlocks++;
                            if (st.is(LASER_BEAMLINE_PORT.get())) ports.add(pos.immutable());
                        }
                    } else if (r < RADIUS - 1.2) {
                        if (st.isAir()) interiorAir++;
                        else if (st.is(HOHLRAUM_PEDESTAL.get())) hasHohlraum = true;
                    }
                }
            }
        }

        // Scan surrounding capacitor bay halo around the lower hemisphere / floor (within 8 blocks horizontally)
        if (site != null) capacitors = site.count(FusionDesign.Part.BANK);
        else for (int dy = -RADIUS - 1; dy <= -RADIUS + 3; dy++) {
            for (int dz = -RADIUS - 3; dz <= RADIUS + 3; dz++) {
                for (int dx = -RADIUS - 3; dx <= RADIUS + 3; dx++) {
                    BlockPos pos = center.offset(dx, dy, dz);
                    if (!level.isLoaded(pos)) continue;
                    if (level.getBlockState(pos).is(CAPACITOR_BANK.get())) capacitors++;
                }
            }
        }

        if (hullBlocks < 120 || interiorAir < 80) {
            return new ScanResult(false, "sphere", center, hullBlocks, ports.size(), capacitors, hasHohlraum, List.copyOf(ports));
        }
        if (!hasHohlraum) {
            return new ScanResult(false, "hohlraum", center, hullBlocks, ports.size(), capacitors, false, List.copyOf(ports));
        }
        if (ports.size() < 4) {
            return new ScanResult(false, "beams", center, hullBlocks, ports.size(), capacitors, true, List.copyOf(ports));
        }
        if (capacitors < 4) {
            return new ScanResult(false, "capacitors", center, hullBlocks, ports.size(), capacitors, true, List.copyOf(ports));
        }
        if (site != null && !site.ready()) {
            return new ScanResult(false, "interlock", center, hullBlocks, ports.size(), capacitors, true, List.copyOf(ports));
        }
        return new ScanResult(true, "ready", center, hullBlocks, ports.size(), capacitors, true, List.copyOf(ports));
    }
}
