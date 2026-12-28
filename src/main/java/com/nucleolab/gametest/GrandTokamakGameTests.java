package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.FusionFacilityControllerBlock;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.fusionlab.FusionFacilityScanner;
import com.nucleolab.fusionlab.FusionLabContent;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.MagnetTechnology;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.power.PowerContent;
import com.nucleolab.radiation.RadiationField;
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
 * WP-25 in-world monumental GameTests verifying 1:1 Steve-scale Tokamaks:
 *   1. 15x11x15 LTS Superconducting Tokamak (ITER/EAST/HL-3/BEST): cryo interlock, burning D-T Q>=5,
 *      honest Q_wall < Q_plasma, H-mode, blanket-attenuated 14.1 MeV neutron field.
 *   2. 9x7x9 Compact HTS High-Field 12 T Tokamak (SPARC): REBCO high-B scaling Q>=2 in compact volume.
 *   3. 11x7x11 Conventional Copper-Coil Tokamak (J-TEXT): runs without cryo, draws grid FE,
 *      cleanly hits copper_overheat pulse limit.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class GrandTokamakGameTests {
    private GrandTokamakGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void iterSuperconductingTokamakCryoAndBurningPlasma(GameTestHelper h) {
        var ctrl = buildTokamak(h, new BlockPos(24, 3, 6), Direction.NORTH, 15, 11,
                TOROIDAL_COIL.get(), true, true, false);
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing FusionFacilityControllerBlockEntity");

        // 1. Without cryo plant, LTS superconducting Tokamak must refuse startup
        var specNoCryo = be.inspect();
        h.assertTrue(specNoCryo.archetype() == FusionArchetype.TOKAMAK_SUPERCONDUCTING,
                "Expected Superconducting Tokamak, got " + specNoCryo.archetype());
        h.assertTrue(specNoCryo.width() == 15 && specNoCryo.height() == 11,
                "Expected 15x11x15 monumental ITER scale");
        h.assertFalse(specNoCryo.cryoSatisfied(), "LTS Tokamak must require 4.2 K cryo plant");

        // 2. Attach external 4.2 K cryo plant units outside the front hull + charged grid energy buffer
        h.getLevel().setBlockAndUpdate(ctrl.north().west(2), CRYO_PLANT.get().defaultBlockState());
        h.getLevel().setBlockAndUpdate(ctrl.north().east(2), CRYO_PLANT.get().defaultBlockState());
        placeChargedGridBuffer(h, ctrl.north().below());

        be.configureForOperation(FusionPlasmaFuel.DT, 5.3, 50, 1.0, 1.0, 40.0);
        h.assertTrue(be.spec().cryoSatisfied(), "Cryo plant should satisfy LTS cooling");
        h.assertTrue(be.state().hMode(), "ITER 15x11x15 should operate in H-mode");
        h.assertTrue(be.state().qPlasma() >= 5.0,
                "ITER D-T burning plasma should reach Q_plasma >= 5, got " + be.state().qPlasma());
        h.assertTrue(be.state().qWall() < be.state().qPlasma(),
                "Wall-plug gain must remain strictly below plasma gain");
        h.assertTrue(be.visualGlow() > 0.5f, "3D D-shaped plasma glow should be active");

        // Verify live 14.1 MeV D-T neutron field outside the cryostat
        var dose = RadiationField.at(h.getLevel(), RadiationField.center(ctrl.north(2)));
        h.assertTrue(dose.neutron() > 0.0, "D-T burning plasma must emit measurable neutron flux");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void sparcCompactHtsHighFieldTokamak(GameTestHelper h) {
        var ctrl = buildTokamak(h, new BlockPos(24, 3, 6), Direction.NORTH, 9, 7,
                HTS_COIL.get(), true, true, true);
        placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing SPARC controller");

        be.configureForOperation(FusionPlasmaFuel.DT, 11.8, 25, 1.8, 1.0, 35.0);
        h.assertTrue(be.spec().archetype() == FusionArchetype.TOKAMAK_HTS_COMPACT,
                "Expected SPARC HTS Compact Tokamak, got " + be.spec().archetype());
        h.assertTrue(be.spec().magnetTech() == MagnetTechnology.HTS_HIGH_FIELD, "Expected REBCO HTS magnet tech");
        h.assertFalse(be.state().disruptionLatched(), be.state().statusCode());
        h.assertTrue(be.state().qPlasma() >= 2.0,
                "Compact 9x7x9 SPARC at 11.8 T should reach Q_plasma >= 2, got " + be.state().qPlasma());
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void jtextCopperCoilPulsedTokamakThermalLimit(GameTestHelper h) {
        // Notice: cryo=false — Copper coils must run WITHOUT liquid-helium cryogenics!
        var ctrl = buildTokamak(h, new BlockPos(24, 3, 6), Direction.NORTH, 11, 7,
                COPPER_COIL.get(), false, false, false);
        placeChargedGridBuffer(h, ctrl.north().below());
        var be = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing J-TEXT controller");

        var spec = be.inspect();
        h.assertTrue(spec.archetype() == FusionArchetype.TOKAMAK_COPPER,
                "Expected Copper-Coil J-TEXT Tokamak, got " + spec.archetype());
        h.assertTrue(spec.cryoSatisfied(), "Copper-coil tokamak must run without cryogenics");

        // Mid-pulse D-D experimental operation
        be.configureForOperation(FusionPlasmaFuel.DD, 3.0, 12, 0.5, 1.0, 8.0);
        h.assertTrue(be.isRunning(), "J-TEXT should run mid-pulse");
        h.assertTrue(be.state().coilThermalFraction() > 0.15, "Copper coils must heat up during pulse");
        h.assertTrue(be.state().qPlasma() < 0.5, "Experimental D-D J-TEXT has Q_plasma << 1");

        // Extended pulse cleanly hits Joule thermal limit (not a current disruption!)
        be.configureForOperation(FusionPlasmaFuel.DD, 3.0, 12, 0.5, 1.0, 60.0);
        h.assertFalse(be.isRunning(), "Copper coils should stop cleanly at thermal pulse limit");
        h.assertTrue("copper_overheat".equals(be.state().statusCode()),
                "Expected copper_overheat, got " + be.state().statusCode());
        h.assertFalse(be.state().disruptionLatched(), "Thermal pulse end is not a plasma disruption");
        h.succeed();
    }

    /** Shared helper constructing a true 1:1 monumental D-shaped Tokamak shell. */
    public static BlockPos buildTokamak(GameTestHelper h, BlockPos relCtrl, Direction front,
                                        int width, int height, Block coilBlock,
                                        boolean includeBlankets, boolean includeNbi, boolean includeCryo) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        int baseY = 1;
        int half = width / 2;

        for (int ly = 0; ly < height; ly++) {
            for (int lz = 0; lz < width; lz++) {
                for (int lx = 0; lx < width; lx++) {
                    BlockPos p = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, lx, ly, lz);
                    boolean onEdge = lx == 0 || lx == width - 1 || lz == 0 || lz == width - 1;
                    boolean onFloor = ly == 0;
                    boolean onRoof = ly == height - 1;
                    if (onFloor || onRoof || onEdge) {
                        Block b = CRYOSTAT_WALL.get();
                        boolean coilStripe = lx == half || lz == half || lx == lz || lx + lz == width - 1;
                        if (onFloor && !onEdge && Math.hypot(lx - half, lz - half) >= 1.5
                                && Math.hypot(lx - half, lz - half) <= half - 1.2) {
                            b = TUNGSTEN_DIVERTOR.get();
                        } else if (coilStripe && (onEdge || onFloor || onRoof)) {
                            b = coilBlock;
                        } else if (onEdge && ly >= 2 && ly <= height - 3 && !coilStripe) {
                            b = FusionContent.WINDOW.get();
                        } else if (includeBlankets && (onRoof || onFloor) && !onEdge) {
                            b = FusionContent.BLANKET.get();
                        }
                        world.setBlockAndUpdate(p, b.defaultBlockState());
                    } else if (lx == half && lz == half) {
                        world.setBlockAndUpdate(p, CENTRAL_SOLENOID.get().defaultBlockState());
                    } else {
                        world.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        // Place controller at front rim (lx = half, ly = baseY, lz = 0)
        world.setBlockAndUpdate(ctrl, CONTROLLER.get().defaultBlockState()
                .setValue(FusionFacilityControllerBlock.FACING, front));
        if (includeNbi) {
            BlockPos nbi1 = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, 0, height / 2, half);
            BlockPos nbi2 = FusionFacilityScanner.chamberAt(ctrl, front, width, baseY, width - 1, height / 2, half);
            world.setBlockAndUpdate(nbi1, NBI_INJECTOR.get().defaultBlockState());
            world.setBlockAndUpdate(nbi2, NBI_INJECTOR.get().defaultBlockState());
        }
        if (includeCryo) {
            world.setBlockAndUpdate(ctrl.relative(front).relative(front.getCounterClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
            world.setBlockAndUpdate(ctrl.relative(front).relative(front.getClockWise(), 2), CRYO_PLANT.get().defaultBlockState());
        }
        return ctrl;
    }

    public static void placeChargedGridBuffer(GameTestHelper h, BlockPos pos) {
        h.getLevel().setBlockAndUpdate(pos, PowerContent.BUFFER.get().defaultBlockState());
        if (h.getLevel().getBlockEntity(pos) instanceof EnergyBufferBlock.Entity buf) {
            buf.storage().receiveEnergy(1_000_000, false);
        }
    }
}
