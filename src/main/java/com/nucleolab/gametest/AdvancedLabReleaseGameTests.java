package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advanced.BeamProfiler2DBlockEntity;
import com.nucleolab.advanced.DosimetryReaderBlockEntity;
import com.nucleolab.advanced.MetrologyBenchBlockEntity;
import com.nucleolab.advanced.ModernSpectrometerBlockEntity;
import com.nucleolab.advanced.OptoelectronicsFabBlockEntity;
import com.nucleolab.advanced.ZoneRefiningBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.nuclide.NuclideRegistry;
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
 * WP-49 Official 5.1.0 release end-to-end GameTest verifying:
 *  1. /nucleolab advanced_lab obstruction check, zero free discoveries, and all 3 wings valid.
 *  2. Exp 47: 12N Ge Zone Refining + UHV 10-Stage PMT Fab + C-V Full-Depletion QA on FZ silicon.
 *  3. Exp 48: Room-Temp Frisch CZT + LaBr3(Ce) La-138 Self-BG (unlocking nuclide #37!) + -30 C SDD Copper XRF.
 *  4. Exp 49: Worn TLD Glow-Curve Readout + 350 C Clean Thermal Anneal Zeroing.
 *  5. Exp 50: Cyclotron-linked 2D Triple-GEM MHz Beam Profile + 5-Family 22/22 Detector Atlas Mastery!
 *  6. unlock_all = 50/50 experiments, 22/22 Detector Atlas & 37/37 core nuclides; reset clears cleanly.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class AdvancedLabReleaseGameTests {
    private AdvancedLabReleaseGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void advancedLabExp47To50AndFiftyExperimentReleaseFlow(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(23, 1, 4));
            player.setYRot(0f); // SOUTH (+Z) -> at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction check must abort cleanly
            var obstacle = origin.offset(0, 1, 9);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "advanced_lab") == 0, "Obstructed advanced_lab must abort cleanly");
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.AIR.defaultBlockState());

            // 2. Open clearing builds with ZERO free discoveries
            h.assertTrue(run(player, "advanced_lab") == 1, "advanced_lab must build cleanly in open area");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(),
                    "advanced_lab build must grant zero free experiments");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).detectorArchetypes().isEmpty(),
                    "advanced_lab build must grant zero free Detector Atlas entries");

            // Retrieve all wing stations
            var zGe = (ZoneRefiningBlockEntity) h.getLevel().getBlockEntity(origin.offset(8, 1, 6));
            var opto = (OptoelectronicsFabBlockEntity) h.getLevel().getBlockEntity(origin.offset(8, 1, 12));
            var qa = (MetrologyBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(8, 1, 15));
            var mCzt = (ModernSpectrometerBlockEntity) h.getLevel().getBlockEntity(origin.offset(2, 1, 9));
            var mLabr = (ModernSpectrometerBlockEntity) h.getLevel().getBlockEntity(origin.offset(0, 1, 9));
            var mSdd = (ModernSpectrometerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-2, 1, 9));
            var dos = (DosimetryReaderBlockEntity) h.getLevel().getBlockEntity(origin.offset(-7, 1, 7));
            var beam = (BeamProfiler2DBlockEntity) h.getLevel().getBlockEntity(origin.offset(-7, 1, 12));
            h.assertTrue(zGe != null && opto != null && qa != null && mCzt != null && mLabr != null
                    && mSdd != null && dos != null && beam != null, "Missing advanced_lab stations");
            h.assertTrue(beam.linkedCyclotron() != null, "2D Beam Profiler must be linked to adjacent Cyclotron");

            // 3. Complete Exp 47 (12N Ge Zone Refining + UHV PMT + FZ C-V QA)
            h.assertTrue(zGe.runProcess(player), "12N Ge Zone Refining failed");
            h.assertTrue(opto.fabricate(player), "UHV 10-stage PMT fabrication failed");
            h.assertTrue(qa.exportQaReport(player), "FZ C-V full depletion QA failed");
            h.assertTrue(earned(player, Experiment.UPSTREAM_REFINING_QA), "Must earn exp_47_upstream_refining_metrology");

            // 4. Complete Exp 48 (Frisch CZT + LaBr3 La-138 + -30 C SDD XRF)
            h.assertTrue("cs137".equals(mCzt.acquireAndExport(player)), "Frisch CZT Cs-137 failed");
            h.assertTrue("la138".equals(mLabr.acquireAndExport(player)), "LaBr3 La-138 self-BG failed");
            h.assertTrue("copper_cu".equals(mSdd.acquireAndExport(player)), "SDD Copper XRF failed");
            h.assertTrue(earned(player, Experiment.MODERN_SPECS_CZT_SDD), "Must earn exp_48_czt_labr3_sdd_modern_specs");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("la138"),
                    "LaBr3 self-BG must discover core nuclide la138!");

            // 5. Complete Exp 49 (Wearable TLD Glow Curve + 350 C Clean Anneal)
            h.assertTrue(dos.readAndExport(player), "Worn TLD Glow Curve readout failed");
            h.assertTrue(dos.runAnneal(player).cleanZero(), "350 C clean anneal failed");
            h.assertTrue(earned(player, Experiment.TLD_OSL_DOSIMETRY), "Must earn exp_49_tld_osl_personal_dosimetry");

            // 6. Complete Exp 50 (2D Triple-GEM Profile + 5-Family 22/22 Mastery)
            h.assertTrue(beam.acquireProfile(player), "Triple-GEM 2D profile lock failed");
            // Gas (MWPC_GEM), Scint (LaBr3), Semi (CZT/SDD), Dosimetry (TLD) already recorded -> add 1 Neutron -> 5/5 families!
            GuideProgress.recordDetectorAtlas(player, DetectorArchetype.HE3_PROPORTIONAL);
            h.assertTrue(earned(player, Experiment.MWPC_GEM_MASTERY), "Must earn exp_50_mwpc_gem_and_22_mastery");

            // 7. Verify unlock_all = 50/50 experiments, 22/22 Detector Atlas & 37/37 core nuclides; reset clears cleanly
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + full.completedExperiments().size());
            h.assertTrue(full.detectorArchetypes().size() == DetectorArchetype.CATALOG.size(),
                    "Expected all Detector Atlas unlocked, got " + full.detectorArchetypes().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected all core nuclides unlocked, got " + full.discoveredNuclides().size());

            GuideProgress.setAll(player, false);
            var cleared = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(cleared.completedExperiments().isEmpty(), "Reset must clear experiments");
            h.assertTrue(cleared.detectorArchetypes().isEmpty(), "Reset must clear Detector Atlas");
            h.succeed();
        }
    }
}
