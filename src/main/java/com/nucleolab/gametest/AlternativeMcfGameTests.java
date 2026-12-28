package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionFacilityControllerBlock;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.fusionlab.FusionFacilityScanner;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * WP-26 in-world monumental GameTests verifying the four non-conventional MCF routes:
 *   1. 15x9x15 Twisted Stellarator (W7-X/LHD): zero plasma current, disruption-free under beta overload,
 *      strictly requires external RF/NBI heating injectors.
 *   2. 11x9x11 Cored-Apple Spherical Tokamak (NSTX-U/MAST-U/EXL-50U): low aspect ratio < 1.8, high beta > 14%.
 *   3. 13x5x13 Slim Reversed-Field Pinch (KTX/RFX/MST): edge toroidal field reversal F < 0 ("field_reversed").
 *   4. 7x7x15 Tandem Magnetic Mirror (GDT/WHAM): open linear bottle where raising mirror ratio R_m
 *      strictly shrinks loss cone and increases confinement time & plasma temperature.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class AlternativeMcfGameTests {
    private AlternativeMcfGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void stellaratorW7xZeroCurrentDisruptionFree(GameTestHelper h) {
        var ctrl = buildStellarator(h, new BlockPos(24, 3, 6), Direction.NORTH, false);
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing Stellarator controller");

        // 1. Without NBI/RF heating injectors, zero-current Stellarator cannot ohmic-heat
        be.configureForOperation(FusionPlasmaFuel.DD, 2.5, 40, 1.2, 1.0, 15.0);
        h.assertTrue(be.spec().archetype() == FusionArchetype.STELLARATOR,
                "Expected STELLARATOR, got " + be.spec().archetype());
        h.assertFalse(be.spec().hasCentralSolenoid(), "Stellarator has no central solenoid");
        h.assertTrue("no_heating".equals(be.state().statusCode()),
                "Stellarator without injectors must report no_heating, got " + be.state().statusCode());

        // 2. Mount NBI/RF injectors and drive extreme beta load -> NEVER disrupts!
        h.getLevel().setBlockAndUpdate(
                FusionFacilityScanner.chamberAt(ctrl, Direction.NORTH, 15, 1, 0, 4, 7),
                NBI_INJECTOR.get().defaultBlockState());
        h.getLevel().setBlockAndUpdate(
                FusionFacilityScanner.chamberAt(ctrl, Direction.NORTH, 15, 1, 14, 4, 7),
                NBI_INJECTOR.get().defaultBlockState());

        be.configureForOperation(FusionPlasmaFuel.DD, 2.2, 110, 2.4, 1.0, 30.0);
        h.assertTrue(be.state().plasmaCurrentMA() == 0.0, "Stellarator must carry zero net plasma current");
        h.assertFalse(be.state().disruptionLatched(), "Stellarator must be immune to current-driven beta disruptions");
        h.assertTrue(be.visualGlow() > 0.3f, "Stellarator remains steadily glowing under soft beta clamp");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void sphericalTokamakHighBetaCoredApple(GameTestHelper h) {
        var ctrl = GrandTokamakGameTests.buildTokamak(h, new BlockPos(24, 3, 6), Direction.NORTH,
                11, 9, COPPER_COIL.get(), false, true, false);
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing ST controller");

        be.configureForOperation(FusionPlasmaFuel.DD, 1.15, 18, 1.1, 1.0, 10.0);
        h.assertTrue(be.spec().archetype() == FusionArchetype.SPHERICAL_TOKAMAK,
                "Expected SPHERICAL_TOKAMAK for 11x9x11 slim-post copper vessel, got " + be.spec().archetype());
        h.assertTrue(be.spec().aspectRatio() < 1.8, "Expected cored-apple R/a < 1.8, got " + be.spec().aspectRatio());
        h.assertFalse(be.state().disruptionLatched(), "ST must hold high beta cleanly, got " + be.state().statusCode());
        h.assertTrue(be.state().betaPercent() > 14.0, "ST should reach >14% beta, got " + be.state().betaPercent());
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void reversedFieldPinchKtxEdgeReversal(GameTestHelper h) {
        var ctrl = buildRfp(h, new BlockPos(24, 3, 6), Direction.NORTH);
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing RFP controller");

        be.configureForOperation(FusionPlasmaFuel.DD, 0.8, 10, 0.5, 1.0, 10.0);
        h.assertTrue(be.spec().archetype() == FusionArchetype.REVERSED_FIELD_PINCH,
                "Expected REVERSED_FIELD_PINCH, got " + be.spec().archetype());
        h.assertFalse(be.spec().hasCentralSolenoid(), "RFP has no central solenoid");
        h.assertFalse(be.state().disruptionLatched(), be.state().statusCode());
        h.assertTrue(be.state().fieldReversalF() < 0.0,
                "RFP must exhibit edge field reversal F < 0, got " + be.state().fieldReversalF());
        h.assertTrue("field_reversed".equals(be.state().statusCode()),
                "Expected field_reversed status, got " + be.state().statusCode());
        h.assertTrue(be.visualFieldReversal() < 0f, "Client visual sync must propagate F < 0");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void tandemMagneticMirrorLossConePhysics(GameTestHelper h) {
        var ctrl = buildMagneticMirror(h, new BlockPos(24, 3, 6), Direction.NORTH);
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing Magnetic Mirror controller");

        be.configureForOperation(FusionPlasmaFuel.DD, 2.0, 15, 0.6, 2.5, 20.0);
        h.assertTrue(be.spec().archetype() == FusionArchetype.MAGNETIC_MIRROR,
                "Expected MAGNETIC_MIRROR for 7x7x15 open linear bottle, got " + be.spec().archetype());
        h.assertTrue(be.state().plasmaCurrentMA() == 0.0, "Magnetic mirror carries zero plasma current");
        double lowLoss = be.state().lossConeFraction();
        double lowTau = be.state().confinementTimeS();
        double lowTemp = be.state().temperatureKeV();

        // Raise mirror ratio R_m from 2.5 to 8.0 -> strictly tighter loss cone, higher tau_E & T!
        be.configureForOperation(FusionPlasmaFuel.DD, 2.0, 15, 0.6, 8.0, 20.0);
        h.assertTrue(be.state().lossConeFraction() < lowLoss, "Raising R_m must shrink loss cone");
        h.assertTrue(be.state().confinementTimeS() > lowTau, "Raising R_m must increase confinement time");
        h.assertTrue(be.state().temperatureKeV() > lowTemp, "Raising R_m must raise plasma temperature");
        h.assertTrue("mirror_trapped".equals(be.state().statusCode()),
                "Expected mirror_trapped status, got " + be.state().statusCode());
        h.succeed();
    }

    public static BlockPos buildStellarator(GameTestHelper h, BlockPos relCtrl, Direction front, boolean includeNbi) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        int width = 15, height = 9, baseY = 1, half = width / 2;
        for (int ly = 0; ly < height; ly++) {
            for (int lz = 0; lz < width; lz++) {
                for (int lx = 0; lx < width; lx++) {
                    BlockPos p = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, lx, ly, lz);
                    boolean onEdge = lx == 0 || lx == width - 1 || lz == 0 || lz == width - 1;
                    boolean onFloor = ly == 0;
                    boolean onRoof = ly == height - 1;
                    if (onFloor || onRoof || onEdge) {
                        Block b = CRYOSTAT_WALL.get();
                        boolean twistedBand = ((lx + ly + lz) % 3 == 0);
                        if (onFloor && !onEdge && Math.hypot(lx - half, lz - half) >= 2.5
                                && Math.hypot(lx - half, lz - half) <= half - 1.2) {
                            b = TUNGSTEN_DIVERTOR.get();
                        } else if (twistedBand && (onEdge || onFloor || onRoof)) {
                            b = STELLARATOR_COIL.get();
                        } else if (onEdge && ly >= 2 && ly <= height - 3) {
                            b = FusionContent.WINDOW.get();
                        }
                        world.setBlockAndUpdate(p, b.defaultBlockState());
                    } else {
                        // NO central solenoid! Open twisted vacuum chamber
                        world.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        world.setBlockAndUpdate(ctrl, CONTROLLER.get().defaultBlockState()
                .setValue(FusionFacilityControllerBlock.FACING, front));
        if (includeNbi) {
            world.setBlockAndUpdate(FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, 0, height / 2, half),
                    NBI_INJECTOR.get().defaultBlockState());
            world.setBlockAndUpdate(FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, width - 1, height / 2, half),
                    NBI_INJECTOR.get().defaultBlockState());
        }
        world.setBlockAndUpdate(ctrl.relative(front).relative(front.getCounterClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
        world.setBlockAndUpdate(ctrl.relative(front).relative(front.getClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
        return ctrl;
    }

    public static BlockPos buildRfp(GameTestHelper h, BlockPos relCtrl, Direction front) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        int width = 13, height = 5, baseY = 1, half = width / 2;
        for (int ly = 0; ly < height; ly++) {
            for (int lz = 0; lz < width; lz++) {
                for (int lx = 0; lx < width; lx++) {
                    BlockPos p = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, lx, ly, lz);
                    boolean onEdge = lx == 0 || lx == width - 1 || lz == 0 || lz == width - 1;
                    boolean onFloor = ly == 0;
                    boolean onRoof = ly == height - 1;
                    if (onFloor || onRoof || onEdge) {
                        Block b = CRYOSTAT_WALL.get();
                        if ((lx == half || lz == half || lx == lz || lx + lz == width - 1) && (onEdge || onFloor || onRoof)) {
                            b = COPPER_COIL.get();
                        } else if (onEdge && ly >= 1 && ly <= height - 2) {
                            b = FusionContent.WINDOW.get();
                        }
                        world.setBlockAndUpdate(p, b.defaultBlockState());
                    } else {
                        world.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        world.setBlockAndUpdate(ctrl, CONTROLLER.get().defaultBlockState()
                .setValue(FusionFacilityControllerBlock.FACING, front));
        return ctrl;
    }

    public static BlockPos buildMagneticMirror(GameTestHelper h, BlockPos relCtrl, Direction front) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        int width = 7, height = 7, depth = 15, baseY = 1;
        for (int ly = 0; ly < height; ly++) {
            for (int lz = 0; lz < depth; lz++) {
                for (int lx = 0; lx < width; lx++) {
                    BlockPos p = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, lx, ly, lz);
                    boolean onEdge = lx == 0 || lx == width - 1 || lz == 0 || lz == depth - 1;
                    boolean onFloor = ly == 0;
                    boolean onRoof = ly == height - 1;
                    if (onFloor || onRoof || onEdge) {
                        Block b = CRYOSTAT_WALL.get();
                        // Heavy high-field end-plug mirror coil collars at lz <= 2 and lz >= depth - 3!
                        if ((lz == 1 || lz == 2 || lz == depth - 3 || lz == depth - 2) && (onEdge || onFloor || onRoof)) {
                            b = TOROIDAL_COIL.get();
                        } else if (onEdge && ly >= 2 && ly <= height - 3 && lz > 2 && lz < depth - 3) {
                            b = FusionContent.WINDOW.get();
                        }
                        world.setBlockAndUpdate(p, b.defaultBlockState());
                    } else {
                        world.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        world.setBlockAndUpdate(ctrl, CONTROLLER.get().defaultBlockState()
                .setValue(FusionFacilityControllerBlock.FACING, front));
        world.setBlockAndUpdate(FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, 0, height / 2, depth / 2),
                NBI_INJECTOR.get().defaultBlockState());
        world.setBlockAndUpdate(FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, width - 1, height / 2, depth / 2),
                NBI_INJECTOR.get().defaultBlockState());
        world.setBlockAndUpdate(ctrl.relative(front).relative(front.getCounterClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
        world.setBlockAndUpdate(ctrl.relative(front).relative(front.getClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
        return ctrl;
    }
}
