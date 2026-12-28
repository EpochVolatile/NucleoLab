package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.CraftPlatformControllerBlock;
import com.nucleolab.fusionlab.CraftPlatformControllerBlockEntity;
import com.nucleolab.fusionlab.ZPinchControllerBlock;
import com.nucleolab.fusionlab.ZPinchControllerBlockEntity;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.fusionlab.FusionLabContent.*;

/**
 * WP-29 in-world monumental GameTests verifying:
 *   1. 13x7x13 Sandia Z-Pinch radial Marx pulsed-power deck: exact SI B_theta = 4800 T &
 *      P_B = 91.7 MBar at 24 MA / 1 mm, exact 4x I^2 scaling, radial flashover visual & X-ray burst.
 *   2. 15x9x13 CRAFT (夸父) Fusion Engineering Research Hall: cryo-dependent superconducting magnet
 *      quench qualification, tungsten divertor 15 MW/m^2 thermal qualification, lithium blanket TBR >= 1.05,
 *      and zero fusion plasma radiation emission.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ZPinchAndCraftGameTests {
    private ZPinchAndCraftGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void sandiaZPinchRadialDeckExactPressureScaling(GameTestHelper h) {
        var ctrl = buildZPinchDeck(h, new BlockPos(24, 2, 10), Direction.NORTH);
        var be = (ZPinchControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing ZPinchControllerBlockEntity");

        var scan = be.inspect();
        h.assertTrue(scan.valid(), "Z-Pinch radial deck should scan valid: " + scan.diagnostic());
        h.assertTrue(scan.spokeCount() >= 24 && scan.capacitorCount() >= 12,
                "Expected rich radial Marx spokes & outer capacitor ring");

        // Fire 12 MA vs 24 MA at 1.0 mm stagnation radius -> exact 4.0x magnetic pinch pressure scaling!
        h.assertTrue(be.triggerPulse(12.0, 1.0, FusionPlasmaFuel.DT, true), "12 MA pulse failed");
        double p12 = be.lastShot().pinchPressureMBar();

        h.assertTrue(be.triggerPulse(24.0, 1.0, FusionPlasmaFuel.DT, true), "24 MA pulse failed");
        var shot24 = be.lastShot();
        h.assertTrue(Math.abs(shot24.magneticFieldTesla() - 4800.0) < 2.0,
                "Expected exact SI B_theta=4800 T at 24 MA/1 mm, got " + shot24.magneticFieldTesla());
        h.assertTrue(shot24.pinchPressureMBar() > 90.0 && shot24.pinchPressureMBar() < 95.0,
                "Expected ~91.7 MBar at 24 MA/1 mm, got " + shot24.pinchPressureMBar());
        h.assertTrue(Math.abs((shot24.pinchPressureMBar() / p12) - 4.0) < 0.02,
                "Magnetic pinch pressure must scale strictly as I^2");
        h.assertTrue(be.visualFlash() > 0.8f, "Radial Marx flashover visual should activate");

        var dose = RadiationField.at(h.getLevel(), RadiationField.center(ctrl.north(2)));
        h.assertTrue(dose.gamma() > 0.0, "Z-Pinch pulse should emit intense transient X-ray burst");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void craftEngineeringHallThreePillarQualificationAndZeroPlasmaRadiation(GameTestHelper h) {
        var ctrl = buildCraftHall(h, new BlockPos(24, 2, 10), Direction.NORTH, false);
        var be = (CraftPlatformControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing CraftPlatformControllerBlockEntity");

        // 1. Without 4.2 K cryo plant, magnet quench bay cannot pass qualification
        var noCryo = be.configureAndEvaluate(52, 15, 1.2, true);
        h.assertFalse(noCryo.magnetQualified(), "Magnet quench bay must require 4.2 K cryo plant");
        h.assertTrue(noCryo.divertorQualified(), "Divertor 15 MW/m^2 with 1.2x flow should qualify");
        h.assertTrue(noCryo.blanketQualified(), "12+ lithium blanket modules should qualify TBR >= 1.05");
        h.assertFalse(noCryo.allQualified(), "All-qualified requires cryo-cooled magnet bay");

        // 2. Install 4.2 K cryo plant right behind magnet quench bay -> all 3 engineering pillars PASS!
        h.getLevel().setBlockAndUpdate(ctrl.south(6).east(4), CRYO_PLANT.get().defaultBlockState());
        var pass = be.configureAndEvaluate(52, 15, 1.2, true);
        h.assertTrue(pass.allQualified(), "All 3 CRAFT engineering pillars must pass with cryo installed");
        h.assertTrue(pass.tritiumBreedingRatio() >= 1.05, "Expected TBR >= 1.05, got " + pass.tritiumBreedingRatio());

        // 3. CRAFT is NOT a plasma-burning reactor: implements no RadiationEmitter and adds zero sources in the hall!
        h.assertFalse(((Object) be) instanceof com.nucleolab.radiation.RadiationEmitter,
                "CRAFT engineering controller must NOT be a fusion radiation emitter");
        var localSources = RadiationField.sources(h.getLevel(), RadiationField.center(ctrl.south(5)), 12);
        h.assertTrue(localSources.isEmpty(),
                "CRAFT engineering hall must contain zero radiation emitters, found " + localSources.size());
        h.succeed();
    }

    public static BlockPos buildZPinchDeck(GameTestHelper h, BlockPos relCtrl, Direction front) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        BlockPos center = ZPinchControllerBlockEntity.deckCenter(ctrl, front);
        int R = ZPinchControllerBlockEntity.RADIUS;

        for (int dz = -R; dz <= R; dz++) {
            for (int dx = -R; dx <= R; dx++) {
                double dist = Math.hypot(dx, dz);
                if (dist > R + 0.45) continue;
                BlockPos floor = center.offset(dx, 0, dz);
                if (dist >= R - 1.0) {
                    boolean cap = (Math.abs(dx) + Math.abs(dz)) % 2 == 0;
                    world.setBlockAndUpdate(floor, (cap ? CAPACITOR_BANK.get() : CRYOSTAT_WALL.get()).defaultBlockState());
                    if (cap) world.setBlockAndUpdate(floor.above(), CAPACITOR_BANK.get().defaultBlockState());
                } else if (dx == 0 && dz == 0) {
                    for (int y = 0; y < 5; y++) {
                        world.setBlockAndUpdate(center.above(y), Z_PINCH_WIRE_ARRAY.get().defaultBlockState());
                    }
                } else {
                    boolean spoke = dx == 0 || dz == 0 || Math.abs(dx) == Math.abs(dz);
                    world.setBlockAndUpdate(floor, (spoke ? MARX_TRANSMISSION_LINE.get() : Blocks.SMOOTH_STONE).defaultBlockState());
                }
            }
        }
        world.setBlockAndUpdate(ctrl, Z_PINCH_CONTROLLER.get().defaultBlockState()
                .setValue(ZPinchControllerBlock.FACING, front));
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.relative(front).below());
        return ctrl;
    }

    public static BlockPos buildCraftHall(GameTestHelper h, BlockPos relCtrl, Direction front, boolean includeCryo) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        Direction back = front.getOpposite();
        Direction right = front.getCounterClockWise();

        // 15x13 smooth industrial floor slab
        for (int lz = 0; lz <= 12; lz++) {
            for (int lx = -7; lx <= 7; lx++) {
                world.setBlockAndUpdate(ctrl.relative(right, lx).relative(back, lz).below(),
                        Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        // Pillar 1 (West bay): Superconducting Magnet Quench Test Stand
        BlockPos magBay = ctrl.relative(back, 5).relative(right, -4);
        world.setBlockAndUpdate(magBay, MAGNET_QUENCH_BAY.get().defaultBlockState());
        for (int y = 1; y <= 3; y++) {
            world.setBlockAndUpdate(magBay.relative(right, -1).above(y - 1), TOROIDAL_COIL.get().defaultBlockState());
            world.setBlockAndUpdate(magBay.relative(right, 1).above(y - 1), HTS_COIL.get().defaultBlockState());
        }
        if (includeCryo) {
            world.setBlockAndUpdate(magBay.relative(back, 1), CRYO_PLANT.get().defaultBlockState());
        }

        // Pillar 2 (Center bay): Tungsten Divertor 10-20 MW/m^2 Electron-Beam Stand
        BlockPos divBay = ctrl.relative(back, 8);
        world.setBlockAndUpdate(divBay, DIVERTOR_HEAT_TESTBED.get().defaultBlockState());
        for (int dx = -1; dx <= 1; dx++) {
            world.setBlockAndUpdate(divBay.relative(right, dx).relative(back, 1), TUNGSTEN_DIVERTOR.get().defaultBlockState());
        }
        world.setBlockAndUpdate(divBay.above(3), NBI_INJECTOR.get().defaultBlockState());

        // Pillar 3 (East bay): Lithium Tritium-Breeding Blanket Qualification Rig (12 modules -> TBR >= 1.05)
        BlockPos blkBay = ctrl.relative(back, 5).relative(right, 4);
        world.setBlockAndUpdate(blkBay, BLANKET_BREEDING_RIG.get().defaultBlockState());
        for (int y = 0; y < 3; y++) {
            for (int dz = -1; dz <= 2; dz++) {
                world.setBlockAndUpdate(blkBay.relative(right, 1).relative(back, dz).above(y),
                        FusionContent.BLANKET.get().defaultBlockState());
            }
        }

        world.setBlockAndUpdate(ctrl, CRAFT_CONTROLLER.get().defaultBlockState()
                .setValue(CraftPlatformControllerBlock.FACING, front));
        return ctrl;
    }
}
