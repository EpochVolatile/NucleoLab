package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.fusionlab.LaserIcfControllerBlock;
import com.nucleolab.fusionlab.LaserIcfControllerBlockEntity;
import com.nucleolab.fusionlab.LaserIcfScanner;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.LaserDriveMode;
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
 * WP-28 in-world monumental GameTests verifying the 1:1 11x11x11 spherical Laser ICF Target
 * Chamber (NIF / SG-III / LMJ scale): structural interlocks (center Hohlraum & capacitor bank),
 * scientific target ignition Q_target > 1.2 vs honest wall-plug Q_wall < 0.025, neutron pulse,
 * and Indirect Hohlraum vs Direct Drive symmetry contrast.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class LaserIcfGameTests {
    private LaserIcfGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void nifSphereHohlraumTargetIgnitionVsWallPlugReality(GameTestHelper h) {
        var ctrl = buildLaserIcfSphere(h, new BlockPos(24, 2, 10), Direction.NORTH, false);
        var be = (LaserIcfControllerBlockEntity) h.getLevel().getBlockEntity(ctrl);
        h.assertTrue(be != null, "Missing LaserIcfControllerBlockEntity");

        // 1. Without central Gold Hohlraum pedestal, firing must be rejected cleanly
        var noTarget = be.inspect();
        h.assertFalse(noTarget.valid(), "Chamber must reject operation without central Hohlraum");
        h.assertTrue("hohlraum".equals(noTarget.diagnostic()), "Expected hohlraum fault, got " + noTarget.diagnostic());
        h.assertFalse(be.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM, FusionPlasmaFuel.DT, 2.05, true),
                "Shot must fail without Hohlraum");

        // 2. Install central Gold Hohlraum pedestal -> scan valid with >= 16 beamlines & >= 8 capacitors
        h.getLevel().setBlockAndUpdate(noTarget.center(), HOHLRAUM_PEDESTAL.get().defaultBlockState());
        var ready = be.inspect();
        h.assertTrue(ready.valid(), "Chamber should be valid once Hohlraum is installed: " + ready.diagnostic());
        h.assertTrue(ready.beamlineCount() >= 16, "Expected >=16 converging laser beamlines, got " + ready.beamlineCount());
        h.assertTrue(ready.capacitorBanks() >= 8, "Expected >=8 capacitor banks, got " + ready.capacitorBanks());

        // 3. Fire NIF Dec-2022 style 2.05 MJ Indirect Hohlraum DT shot -> Q_target > 1.2, Q_wall < 0.025!
        h.assertTrue(be.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM, FusionPlasmaFuel.DT, 2.05, true),
                "Indirect Hohlraum DT shot should fire");
        var indirect = be.lastShot();
        h.assertTrue(indirect.targetIgnitionAchieved() && indirect.qTarget() > 1.2,
                "Expected NIF scientific target ignition Q_target > 1.2, got " + indirect.qTarget());
        h.assertTrue(indirect.qWall() < 0.025 && indirect.wallEnergyMJ() > 250.0,
                "Wall-plug Q_wall must stay honestly << 1, got " + indirect.qWall());
        h.assertTrue(be.visualFlash() > 0.8f, "Converging laser beam + implosion flash should activate");

        // Verify transient 14.1 MeV fusion neutron pulse outside sphere immediately after shot
        var dose = RadiationField.at(h.getLevel(), RadiationField.center(ctrl.north(2)));
        h.assertTrue(dose.neutron() > 0.0, "DT ICF shot must emit a transient fast-neutron pulse");

        // 4. Compare Direct Drive -> lower implosion symmetry than Gold Hohlraum indirect drive
        h.assertTrue(be.triggerShot(LaserDriveMode.DIRECT_DRIVE, FusionPlasmaFuel.DT, 2.05, true),
                "Direct drive shot should fire");
        h.assertTrue(be.lastShot().implosionSymmetry() < indirect.implosionSymmetry(),
                "Gold Hohlraum indirect drive must give higher implosion symmetry than direct drive");
        h.succeed();
    }

    /** Builds a 1:1 11x11x11 hollow spherical NIF/SG-III target chamber with 16+ symmetric laser ports. */
    public static BlockPos buildLaserIcfSphere(GameTestHelper h, BlockPos relCtrl, Direction front, boolean placeHohlraum) {
        var world = h.getLevel();
        var ctrl = h.absolutePos(relCtrl);
        BlockPos center = LaserIcfScanner.chamberCenter(ctrl, front);
        int R = LaserIcfScanner.RADIUS;

        for (int dy = -R; dy <= R; dy++) {
            for (int dz = -R; dz <= R; dz++) {
                for (int dx = -R; dx <= R; dx++) {
                    double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    if (dist > R + 0.55) continue;
                    BlockPos p = center.offset(dx, dy, dz);
                    if (dist >= R - 0.85) {
                        Block b = TARGET_CHAMBER_HULL.get();
                        // Symmetrical converging laser beamline ports across upper & lower rings + cardinal axes
                        boolean beamPort = (Math.abs(dy) == 3 && (Math.abs(dx) == 4 || Math.abs(dz) == 4) && Math.abs(dx) != Math.abs(dz))
                                || (dy == 0 && Math.abs(dx) == 4 && Math.abs(dz) == 3)
                                || (dy == 0 && Math.abs(dx) == 3 && Math.abs(dz) == 4)
                                || (Math.abs(dy) == 4 && ((Math.abs(dx) == 3 && dz == 0) || (dx == 0 && Math.abs(dz) == 3)));
                        boolean window = dy == 0 && (Math.abs(dx) == 5 || Math.abs(dz) == 5) && !beamPort;
                        if (beamPort) b = LASER_BEAMLINE_PORT.get();
                        else if (window) b = FusionContent.WINDOW.get();
                        world.setBlockAndUpdate(p, b.defaultBlockState());
                    } else {
                        world.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
        if (placeHohlraum) {
            world.setBlockAndUpdate(center, HOHLRAUM_PEDESTAL.get().defaultBlockState());
        }
        // Surround lower chamber base with High-Voltage Pulsed Capacitor Banks
        for (int sx : new int[]{-6, 6}) {
            for (int sz = -2; sz <= 2; sz++) {
                world.setBlockAndUpdate(center.offset(sx, -R + 1, sz), CAPACITOR_BANK.get().defaultBlockState());
            }
        }
        world.setBlockAndUpdate(ctrl, LASER_ICF_CONTROLLER.get().defaultBlockState()
                .setValue(LaserIcfControllerBlock.FACING, front));
        GrandTokamakGameTests.placeChargedGridBuffer(h, ctrl.relative(front).below());
        return ctrl;
    }
}
