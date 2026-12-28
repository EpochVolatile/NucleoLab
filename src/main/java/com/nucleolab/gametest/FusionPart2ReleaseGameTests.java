package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.CraftPlatformControllerBlockEntity;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.fusionlab.LaserIcfControllerBlockEntity;
import com.nucleolab.fusionlab.ZPinchControllerBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * WP-30 official 3.0.0 release end-to-end GameTests:
 *   1. /nucleolab demo laser_icf_nif -> earns exp_31_laser_icf_ignition & records LASER_ICF in Atlas.
 *   2. /nucleolab demo z_pinch -> earns exp_32_z_pinch_pressure & records Z_PINCH in Atlas.
 *   3. /nucleolab demo craft_platform -> earns exp_33_craft_engineering & records CRAFT in Atlas.
 *   4. /nucleolab fusion_park -> obstruction rejection, zero free progress, all 6 live park stations
 *      (SPARC, Spherical ST, RFP KTX, NIF Laser Sphere, Sandia Z-Pinch, CRAFT Hall) operational side-by-side!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class FusionPart2ReleaseGameTests {
    private FusionPart2ReleaseGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void laserIcfAndZPinchDemosEarnExp31AndExp32(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            // Left lane: 11x11x11 Laser ICF NIF Sphere
            var o1 = h.absolutePos(new BlockPos(12, 1, 4));
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(o1));
            h.assertTrue(run(player, "demo laser_icf_nif") == 1, "laser_icf_nif demo failed");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().isEmpty(), "No free progress");
            var icfCtrl = o1.offset(0, 1, 5);
            var icf = (LaserIcfControllerBlockEntity) h.getLevel().getBlockEntity(icfCtrl);
            h.assertTrue(icf != null && icf.scanResult().valid() && icf.lastShot().targetIgnitionAchieved(),
                    "NIF demo must achieve target ignition");
            player.setPos(Vec3.atBottomCenterOf(icfCtrl.north(2).below()));
            player.inspect(icf);
            h.assertTrue(earned(player, Experiment.LASER_ICF_IGNITION), "Must earn exp_31_laser_icf_ignition");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().contains(FusionArchetype.LASER_ICF.id),
                    "Missing LASER_ICF in Atlas");

            // Right lane: 13x7x13 Sandia Z-Pinch Deck
            var o2 = h.absolutePos(new BlockPos(34, 1, 4));
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(o2));
            h.assertTrue(run(player, "demo z_pinch") == 1, "z_pinch demo failed");
            var zCtrl = o2.offset(0, 1, 5);
            var zp = (ZPinchControllerBlockEntity) h.getLevel().getBlockEntity(zCtrl);
            h.assertTrue(zp != null && zp.scanResult().valid() && zp.lastShot().pinchPressureMBar() > 90.0,
                    "Z-Pinch demo must fire ~91.7 MBar pulse");
            player.setPos(Vec3.atBottomCenterOf(zCtrl.north(2).below()));
            player.inspect(zp);
            h.assertTrue(earned(player, Experiment.Z_PINCH_PRESSURE), "Must earn exp_32_z_pinch_pressure");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().contains(FusionArchetype.Z_PINCH.id),
                    "Missing Z_PINCH in Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void craftPlatformDemoEarnsExp33AndComplete33ExperimentUnlock(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var o1 = h.absolutePos(new BlockPos(24, 1, 4));
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(o1));
            h.assertTrue(run(player, "demo craft_platform") == 1, "craft_platform demo failed");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().isEmpty(), "No free progress");
            var craftCtrl = o1.offset(0, 1, 5);
            var craft = (CraftPlatformControllerBlockEntity) h.getLevel().getBlockEntity(craftCtrl);
            h.assertTrue(craft != null && craft.result().allQualified(), "CRAFT demo must pass all 3 pillars");
            player.setPos(Vec3.atBottomCenterOf(craftCtrl.north(2).below()));
            player.inspect(craft);
            h.assertTrue(earned(player, Experiment.CRAFT_QUALIFICATION), "Must earn exp_33_craft_engineering");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().contains(FusionArchetype.CRAFT_ENGINEERING.id),
                    "Missing CRAFT in Atlas");

            GuideProgress.setAll(player, true);
            var unlocked = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(unlocked.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + unlocked.completedExperiments().size());
            h.assertTrue(unlocked.fusionArchetypes().size() == 10,
                    "Expected 10/10 Fusion Atlas entries, got " + unlocked.fusionArchetypes().size());
            h.assertTrue(unlocked.reactorArchetypes().size() == 13,
                    "Expected 13/13 Fission Atlas entries, got " + unlocked.reactorArchetypes().size());
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void fusionParkObstructionCheckAndAllSixLiveExhibitionStations(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(23, 1, 2));
            player.setYRot(0f); // Facing SOUTH (+Z) -> right is WEST (-X), left is EAST (+X)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction inside promenade must cleanly abort before placing any blocks
            var obstacle = origin.offset(0, 0, 10);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "fusion_park") == 0, "Obstructed fusion_park must abort cleanly");
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.AIR.defaultBlockState());

            // 2. Clean open clearing -> builds all 6 live MCF/ICF/CRAFT exhibition stations!
            h.assertTrue(run(player, "fusion_park") == 1, "fusion_park must succeed in open clearing");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().isEmpty(),
                    "fusion_park placement must grant zero free discoveries");

            // Facing SOUTH (+Z): right = WEST (-X), so at(rx, ry, rz) = origin.offset(-rx, ry, rz)
            var sparc = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(5, 1, 8));
            var st = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(5, 1, 21));
            var rfp = (FusionFacilityControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(5, 1, 36));
            var icf = (LaserIcfControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-5, 1, 9));
            var zp = (ZPinchControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-5, 1, 22));
            var craft = (CraftPlatformControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-5, 1, 36));

            h.assertTrue(sparc != null && sparc.spec().archetype() == FusionArchetype.TOKAMAK_HTS_COMPACT && sparc.state().qPlasma() >= 2.0,
                    "Park Station 01 SPARC must run live");
            h.assertTrue(st != null && st.spec().archetype() == FusionArchetype.SPHERICAL_TOKAMAK && st.state().betaPercent() > 14.0,
                    "Park Station 02 Spherical ST must run live");
            h.assertTrue(rfp != null && rfp.spec().archetype() == FusionArchetype.REVERSED_FIELD_PINCH && rfp.state().fieldReversalF() < 0.0,
                    "Park Station 03 RFP KTX must show F < 0");
            h.assertTrue(icf != null && icf.scanResult().valid() && icf.lastShot().targetIgnitionAchieved(),
                    "Park Station 04 Laser ICF NIF Sphere must be valid & ignited");
            h.assertTrue(zp != null && zp.scanResult().valid() && zp.lastShot().pinchPressureMBar() > 90.0,
                    "Park Station 05 Sandia Z-Pinch Deck must be valid & fired");
            h.assertTrue(craft != null && craft.result().allQualified(),
                    "Park Station 06 CRAFT Hall must pass all 3 engineering pillars");
            h.succeed();
        }
    }
}
