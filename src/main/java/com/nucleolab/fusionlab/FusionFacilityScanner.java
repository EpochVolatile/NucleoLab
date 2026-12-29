package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.MagnetTechnology;
import com.nucleolab.physics.fusionlab.McfFacilitySpec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * Geometry-driven physical scanner for 1:1 monumental Magnetic Confinement Fusion experimental
 * facilities. Classifies all 7 MCF routes purely from their real blocks and spatial proportions:
 *   - 15x11x15 LTS Superconducting Tokamak (ITER / BEST / HL-3 / EAST / KSTAR)
 *   - 9x7x9 Compact HTS High-Field Tokamak (SPARC 12 T REBCO)
 *   - 11x7x11 Copper-Coil Pulsed Tokamak (J-TEXT)
 *   - 15x9x15 Non-Planar Twisted Stellarator (W7-X / LHD, zero central solenoid)
 *   - 11x9x11 Cored-Apple High-Beta Spherical Tokamak (NSTX-U / MAST-U / EXL-50U)
 *   - 13x5x13 Slim Copper Reversed-Field Pinch (KTX / RFX / MST, zero central solenoid)
 *   - 7x7x15 Open Linear Tandem Magnetic Mirror (GDT / WHAM, end-plug mirror coils)
 */
public final class FusionFacilityScanner {
    private FusionFacilityScanner() {}

    public record ScanResult(
            McfFacilitySpec spec,
            BlockPos minCorner,
            BlockPos center,
            int baseYOffset,
            boolean standby
    ) {
        public ScanResult(McfFacilitySpec spec,BlockPos minCorner,BlockPos center,int baseYOffset){
            this(spec,minCorner,center,baseYOffset,false);
        }
        static ScanResult waiting(BlockPos controller,int down){
            return new ScanResult(invalid(controller,down).spec(),controller,controller,down,true);
        }
    }

    public static BlockPos chamberAt(BlockPos controller, Direction front, int width, int baseYOffset,
                                     int lx, int ly, int lz) {
        Direction back = front.getOpposite();
        Direction right = front.getCounterClockWise();
        int half = width / 2;
        return controller.relative(right, lx - half).relative(back, lz).above(ly - baseYOffset);
    }

    public static boolean isShellBlock(BlockState state) {
        return state.is(CONTROLLER.get())
                || state.is(CRYOSTAT_WALL.get())
                || state.is(TOROIDAL_COIL.get())
                || state.is(HTS_COIL.get())
                || state.is(COPPER_COIL.get())
                || state.is(STELLARATOR_COIL.get())
                || state.is(CENTRAL_SOLENOID.get())
                || state.is(TUNGSTEN_DIVERTOR.get())
                || state.is(NBI_INJECTOR.get())
                || state.is(FusionContent.BLANKET.get())
                || state.is(FusionContent.WINDOW.get())
                || state.is(FusionContent.COIL.get());
    }

    private static boolean isLoadedShell(ServerLevel level, BlockPos pos) {
        return level.isLoaded(pos) && isShellBlock(level.getBlockState(pos));
    }

    public static ScanResult scan(ServerLevel level, BlockPos controller, Direction front) {
        var site = FusionConsole.inspectSite(level, controller);
        if (site != null) return site.magnetic();
        Direction back = front.getOpposite();
        Direction right = front.getCounterClockWise();
        Direction left = front.getClockWise();

        // Find base yOffset below controller (0..4 blocks below) — strictly chunk-load safe!
        int down = 0;
        while (down < 4 && isLoadedShell(level, controller.below(down + 1))) {
            down++;
        }
        int up = 0;
        while (up < 14 && isLoadedShell(level, controller.above(up + 1))) {
            up++;
        }
        int height = down + 1 + up;

        int leftSpan = 0;
        while (leftSpan < 10 && isLoadedShell(level, controller.relative(left, leftSpan + 1))) {
            leftSpan++;
        }
        int rightSpan = 0;
        while (rightSpan < 10 && isLoadedShell(level, controller.relative(right, rightSpan + 1))) {
            rightSpan++;
        }
        if (leftSpan<10 && !level.isLoaded(controller.relative(left,leftSpan+1))
                || rightSpan<10 && !level.isLoaded(controller.relative(right,rightSpan+1)))
            return ScanResult.waiting(controller,down);
        int width = leftSpan + 1 + rightSpan;
        if (leftSpan != rightSpan || width < 5 || width > 19 || (width & 1) == 0 || height < 5 || height > 15) {
            return invalid(controller, down);
        }

        // Measure depth along back axis at base floor center (controller.below(down))
        BlockPos frontFloor = controller.below(down);
        int depth = 1;
        while (depth < 21 && isLoadedShell(level, frontFloor.relative(back, depth))) {
            depth++;
        }
        if (depth<21 && !level.isLoaded(frontFloor.relative(back,depth)))return ScanResult.waiting(controller,down);
        if (depth < 5 || depth > 21 || (depth & 1) == 0) {
            return invalid(controller, down);
        }

        // Validate loaded chunks & sealed outer vacuum shell, and tally functional engineering components
        int ltsCoils = 0, htsCoils = 0, copperCoils = 0, stellaratorCoils = 0;
        int blankets = 0, divertors = 0, injectors = 0, solenoidBlocks = 0, endPlugCoils = 0;
        int interiorAir = 0;
        boolean sealed = true;
        int halfW = width / 2;
        int halfD = depth / 2;

        for (int ly = 0; ly < height; ly++) {
            for (int lz = 0; lz < depth; lz++) {
                for (int lx = 0; lx < width; lx++) {
                    BlockPos pos = chamberAt(controller, front, width, down, lx, ly, lz);
                    if (!level.isLoaded(pos)) return ScanResult.waiting(controller, down);
                    BlockState st = level.getBlockState(pos);
                    boolean onBoundary = lx == 0 || lx == width - 1 || lz == 0 || lz == depth - 1
                            || ly == 0 || ly == height - 1;
                    if (onBoundary) {
                        if (!isShellBlock(st)) sealed = false;
                    } else if (st.isAir()) {
                        interiorAir++;
                    }
                    if (st.is(TOROIDAL_COIL.get()) || st.is(FusionContent.COIL.get())) {
                        ltsCoils++;
                        if (lz <= 2 || lz >= depth - 3) endPlugCoils++;
                    } else if (st.is(HTS_COIL.get())) {
                        htsCoils++;
                        if (lz <= 2 || lz >= depth - 3) endPlugCoils++;
                    } else if (st.is(COPPER_COIL.get())) {
                        copperCoils++;
                        if (lz <= 2 || lz >= depth - 3) endPlugCoils++;
                    } else if (st.is(STELLARATOR_COIL.get())) {
                        stellaratorCoils++;
                    } else if (st.is(FusionContent.BLANKET.get())) {
                        blankets++;
                    } else if (st.is(TUNGSTEN_DIVERTOR.get())) {
                        divertors++;
                    } else if (st.is(NBI_INJECTOR.get())) {
                        injectors++;
                    } else if (st.is(CENTRAL_SOLENOID.get())) {
                        solenoidBlocks++;
                    }
                }
            }
        }

        // Scan 2-block halo around the outer cryostat for external Cryo-Plant Units and NBI injectors
        int cryoUnits = 0;
        for (int ly = -1; ly <= height; ly++) {
            for (int lz = -2; lz <= depth + 1; lz++) {
                for (int lx = -2; lx <= width + 1; lx++) {
                    boolean inside = lx >= 0 && lx < width && lz >= 0 && lz < depth && ly >= 0 && ly < height;
                    if (inside) continue;
                    boolean near = lx >= -2 && lx <= width + 1 && lz >= -2 && lz <= depth + 1;
                    if (!near) continue;
                    // Only inspect rim halo (within 2 blocks of footprint)
                    if ((lx < 0 || lx >= width) && (lz < 0 || lz >= depth)) continue;
                    BlockPos pos = chamberAt(controller, front, width, down, lx, ly, lz);
                    if (!level.isLoaded(pos)) return ScanResult.waiting(controller,down);
                    BlockState st = level.getBlockState(pos);
                    if (st.is(CRYO_PLANT.get())) cryoUnits++;
                    else if (st.is(NBI_INJECTOR.get())) injectors++;
                }
            }
        }

        int totalCoils = ltsCoils + htsCoils + copperCoils + stellaratorCoils;
        if (interiorAir < 12) sealed = false;

        boolean hasCentralSolenoid = solenoidBlocks >= Math.max(3, height - 2);
        boolean hasTwistedCoils = stellaratorCoils >= 8;
        boolean linearMirror = depth >= width + 4 && !hasCentralSolenoid && !hasTwistedCoils;

        // Classify magnet technology from dominant coil blocks
        MagnetTechnology magnetTech;
        if (htsCoils >= ltsCoils && htsCoils >= copperCoils && htsCoils >= stellaratorCoils && htsCoils >= 4) {
            magnetTech = MagnetTechnology.HTS_HIGH_FIELD;
        } else if (copperCoils > ltsCoils && copperCoils > htsCoils && copperCoils > stellaratorCoils) {
            magnetTech = MagnetTechnology.COPPER_PULSE;
        } else {
            magnetTech = MagnetTechnology.LTS_SUPERCONDUCTING;
        }

        // Geometry-driven archetype classification
        FusionArchetype archetype;
        double majorR, minorA;
        double mirrorRatio = 1.0;

        if (linearMirror) {
            archetype = FusionArchetype.MAGNETIC_MIRROR;
            majorR = (depth - 2.0) * 0.45;
            minorA = (width - 2.0) * 0.24;
            mirrorRatio = Math.min(10.0, Math.max(2.5, 2.0 + endPlugCoils * 0.25));
        } else if (hasTwistedCoils && !hasCentralSolenoid) {
            archetype = FusionArchetype.STELLARATOR;
            majorR = (width - 2.0) * 0.36;
            minorA = Math.max(0.8, (height - 2.0) * 0.16);
        } else if (!hasCentralSolenoid && height <= 5 && width >= 11 && copperCoils >= 4) {
            archetype = FusionArchetype.REVERSED_FIELD_PINCH;
            majorR = (width - 2.0) * 0.40;
            minorA = Math.max(0.75, (height - 2.0) * 0.28);
        } else if (hasCentralSolenoid && magnetTech != MagnetTechnology.HTS_HIGH_FIELD
                && width >= 11 && width <= 13 && height >= width - 2
                && isSlimCenterPost(level, controller, front, width, height, down)) {
            archetype = FusionArchetype.SPHERICAL_TOKAMAK;
            majorR = (width - 2.0) * 0.34;
            minorA = Math.max(1.5, (width - 2.0) * 0.235); // R/a ~ 1.45 cored apple!
        } else if (magnetTech == MagnetTechnology.HTS_HIGH_FIELD) {
            archetype = FusionArchetype.TOKAMAK_HTS_COMPACT;
            majorR = (width - 2.0) * 0.43;
            minorA = Math.max(1.0, (height - 2.0) * 0.21);
        } else if (magnetTech == MagnetTechnology.COPPER_PULSE) {
            archetype = FusionArchetype.TOKAMAK_COPPER;
            majorR = (width - 2.0) * 0.38;
            minorA = Math.max(0.9, (height - 2.0) * 0.21);
        } else {
            archetype = FusionArchetype.TOKAMAK_SUPERCONDUCTING;
            majorR = (width - 2.0) * 0.385;
            minorA = Math.max(1.1, (height - 2.0) * 0.20);
        }

        BlockPos center = chamberAt(controller, front, width, down, halfW, height / 2, halfD);
        BlockPos minCorner = chamberAt(controller, front, width, down, 0, 0, 0);
        var spec = new McfFacilitySpec(
                archetype, magnetTech, width, height, depth, majorR, minorA,
                totalCoils, blankets, divertors, injectors, cryoUnits,
                hasCentralSolenoid, hasTwistedCoils, linearMirror && endPlugCoils >= 8,
                sealed, mirrorRatio
        );
        return new ScanResult(spec, minCorner, center, down);
    }

    /** True when the central column is slender (radius 0 — 1x1 center post, cored-apple ST geometry). */
    private static boolean isSlimCenterPost(ServerLevel level, BlockPos controller, Direction front,
                                            int width, int height, int down) {
        int c = width / 2;
        int midY = height / 2;
        BlockPos mid = chamberAt(controller, front, width, down, c, midY, c);
        if (!level.isLoaded(mid) || !level.getBlockState(mid).is(CENTRAL_SOLENOID.get())) return false;
        // If immediate cardinal neighbors of center column are air (not a thick 3x3 solenoid), it's a slim ST post!
        int thickNeighbors = 0;
        for (int dx : new int[]{-1, 1}) {
            BlockPos np = chamberAt(controller, front, width, down, c + dx, midY, c);
            if (level.isLoaded(np) && level.getBlockState(np).is(CENTRAL_SOLENOID.get())) {
                thickNeighbors++;
            }
        }
        return thickNeighbors == 0;
    }

    private static ScanResult invalid(BlockPos controller, int down) {
        var spec = new McfFacilitySpec(FusionArchetype.TOKAMAK_SUPERCONDUCTING,
                MagnetTechnology.LTS_SUPERCONDUCTING, 0, 0, 0, 0, 0,
                0, 0, 0, 0, 0, false, false, false, false, 1.0);
        return new ScanResult(spec, controller, controller, down);
    }
}
