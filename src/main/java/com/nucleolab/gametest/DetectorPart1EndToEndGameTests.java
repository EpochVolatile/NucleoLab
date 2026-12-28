package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.DetectorProbeComponent;
import com.nucleolab.detector.DetectorProbeItem;
import com.nucleolab.detector.GloveboxAssemblyBenchBlockEntity;
import com.nucleolab.detector.LscVialItem;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import com.nucleolab.detector.ScintillatorCrystalComponent;
import com.nucleolab.detector.ScintillatorIngotItem;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.PhotodetectorType;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.detector.DetectorContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * WP-34 Part 1 release end-to-end GameTests verifying:
 *  1. /nucleolab demo detector_lab obstruction protection, zero free progress, and all cleanroom stations valid.
 *  2. Full Stage 6 progression (exp_34 through exp_37), Tab 8 Detector Atlas recording, unlock_all and reset.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class DetectorPart1EndToEndGameTests {
    private DetectorPart1EndToEndGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void detectorLabDemoObstructionCheckZeroFreeProgressAndFullStage6Progression(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(23, 1, 4));
            player.setYRot(0f); // Facing SOUTH (+Z) -> right is WEST (-X), at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction inside cleanroom must cleanly abort before placing any blocks
            var obstacle = origin.offset(0, 1, 5);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "demo detector_lab") == 0, "Obstructed detector_lab must abort cleanly");
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.AIR.defaultBlockState());

            // 2. Open clearing succeeds with zero free discoveries!
            h.assertTrue(run(player, "demo detector_lab") == 1, "detector_lab must succeed in open clearing");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).detectorArchetypes().isEmpty(),
                    "detector_lab placement must grant zero free discoveries");

            // Verify both 3x5x3 crystal furnaces & 3x3x3 Lead Castle MCA scan valid!
            var bridgman = (CrystalFurnaceControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(6, 1, 7));
            var czoch = (CrystalFurnaceControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(2, 1, 7));
            var glove = (GloveboxAssemblyBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(-3, 1, 8));
            var mca = (McaSpectrometerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-6, 1, 7));

            h.assertTrue(bridgman != null && bridgman.inspect().valid() && !bridgman.inspect().hasPullerHead(),
                    "Bridgman furnace in detector_lab must scan valid");
            h.assertTrue(czoch != null && czoch.inspect().valid() && czoch.inspect().hasPullerHead(),
                    "Czochralski furnace in detector_lab must scan valid with puller head");
            h.assertTrue(glove != null, "Missing Glovebox in detector_lab");
            h.assertTrue(mca != null && mca.inspect().leadShielded(),
                    "3x3x3 Lead Castle MCA in detector_lab must scan shielded");

            // 3. Complete Exp 35: grown inorganic crystal + glovebox probe assembly
            bridgman.inventory().setStackInSlot(3, ScintillatorIngotItem.of(
                    ScintillatorCrystalComponent.ideal(DetectorArchetype.NAI_TL)));
            player.setPos(Vec3.atBottomCenterOf(origin.offset(6, 1, 5)));
            player.inspect(bridgman);
            h.assertTrue(glove.assembleNow(), "Glovebox assembly in detector_lab failed");
            player.setPos(Vec3.atBottomCenterOf(origin.offset(-3, 1, 6)));
            player.inspect(glove);
            h.assertTrue(earned(player, Experiment.CRYSTAL_AND_OPTICS), "Must earn exp_35_crystal_growth_and_optics");

            // 4. Complete Exp 36: 2-point Cs-137 + Co-60 calibration & unknown K-40 identification
            player.setPos(Vec3.atBottomCenterOf(origin.offset(-6, 1, 5)));
            h.assertTrue(mca.calibrateCs137(), "MCA Cs-137 calibration failed");
            mca.inventory().setStackInSlot(1, SampleContent.sample("co60"));
            h.assertTrue(mca.calibrateCo60(), "MCA Co-60 calibration failed");
            mca.inventory().setStackInSlot(1, SampleContent.sample("k40"));
            h.assertTrue("k40".equals(mca.identifyAndExport(player)), "MCA K-40 identification failed");
            h.assertTrue(earned(player, Experiment.MCA_CALIBRATION_ID), "Must earn exp_36_mca_calibration_and_id");

            // 5. Complete Exp 34: Plastic EJ-200 + LSC H-3
            mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.PLASTIC_SCINTILLATOR, PhotodetectorType.PMT_BIALKALI, true)));
            mca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            player.inspect(mca);
            mca.inventory().setStackInSlot(0, LscVialItem.of(ScintillatorCrystalComponent.ideal(
                    DetectorArchetype.LIQUID_SCINTILLATOR)));
            mca.inventory().setStackInSlot(1, SampleContent.sample("h3"));
            h.assertTrue("h3".equals(mca.identifyAndExport(player)), "LSC H-3 identification failed");
            h.assertTrue(earned(player, Experiment.PLASTIC_AND_LSC), "Must earn exp_34_plastic_and_lsc");

            // 6. Complete Exp 37: Czochralski LYSO(Ce) high-Z probe
            mca.inventory().setStackInSlot(0, DetectorProbeItem.of(DetectorProbeComponent.ideal(
                    DetectorArchetype.LYSO_CE, PhotodetectorType.SIPM_ARRAY, true)));
            mca.inventory().setStackInSlot(1, net.minecraft.world.item.ItemStack.EMPTY);
            player.inspect(mca);
            h.assertTrue(earned(player, Experiment.HIGH_Z_LYSO_BGO), "Must earn exp_37_high_z_lyso_bgo");

            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.NAI_TL.id), "Missing NaI in Detector Atlas");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.PLASTIC_SCINTILLATOR.id), "Missing Plastic in Detector Atlas");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.LIQUID_SCINTILLATOR.id), "Missing LSC in Detector Atlas");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.LYSO_CE.id), "Missing LYSO in Detector Atlas");

            // 7. Verify unlock_all & reset include all 10 Detector Atlas entries & all experiments
            GuideProgress.setAll(player, true);
            var unlocked = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(unlocked.detectorArchetypes().size() == DetectorArchetype.CATALOG.size(),
                    "Expected all Detector Atlas entries, got " + unlocked.detectorArchetypes().size());
            h.assertTrue(unlocked.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + unlocked.completedExperiments().size());

            GuideProgress.setAll(player, false);
            var cleared = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(cleared.detectorArchetypes().isEmpty(), "Reset must clear Detector Atlas");
            h.assertTrue(cleared.completedExperiments().isEmpty(), "Reset must clear experiments");
            h.succeed();
        }
    }
}
