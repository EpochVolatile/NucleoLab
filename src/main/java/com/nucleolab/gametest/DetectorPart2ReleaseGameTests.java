package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.detector.GasDetectorTestBenchBlockEntity;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.detector.McaSpectrometerBlockEntity;
import com.nucleolab.detector.SemiconductorTestBenchBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.sample.SampleContent;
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
 * WP-37 Official 4.0.0 release end-to-end GameTests verifying:
 *  1. /nucleolab detector_park obstruction check, zero free discoveries, and all 3 wings valid.
 *  2. Exp 38 (all 3 gas detectors calibrated across Ion Saturation, Proportional, G-M HV regions).
 *  3. Side-by-side resolution showdown: Lead Castle NaI(Tl) returns "u235_or_ra226" while adjacent
 *     77 K LN2 HPGe Cryostat cleanly resolves U-235 (185.7 keV) and Ra-226 (186.2 keV), earning Exp 39.
 *  4. Exp 40 (Three-Generation Detector Mastery) auto-awarded once Gas + Scintillator + HPGe are recorded.
 *  5. unlock_all unlocks 40/40 experiments & 10/10 Detector Atlas; reset clears all cleanly.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class DetectorPart2ReleaseGameTests {
    private DetectorPart2ReleaseGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void detectorParkThreeGenerationShowdownAndExp38To40ReleaseFlow(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(23, 1, 4));
            player.setYRot(0f); // Facing SOUTH (+Z) -> right is WEST (-X), at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction inside 25x20 park must abort cleanly without placing blocks
            var obstacle = origin.offset(0, 1, 10);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "detector_park") == 0, "Obstructed detector_park must abort cleanly");
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.AIR.defaultBlockState());

            // 2. Open clearing succeeds with ZERO free discoveries
            h.assertTrue(run(player, "detector_park") == 1, "detector_park must build cleanly in open area");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).detectorArchetypes().isEmpty(),
                    "detector_park placement must grant zero free discoveries");

            // Wing 1 (Gas Hall): at(-8,1,8), at(-6,1,8), at(-4,1,8) -> origin.offset(+8/+6/+4, 1, 8)
            var bIon = (GasDetectorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(8, 1, 8));
            var bProp = (GasDetectorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(6, 1, 8));
            var bGm = (GasDetectorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(4, 1, 8));
            // Wing 2 (Back Furnaces): at(-8,1,17), at(-4,1,17) -> origin.offset(+8/+4, 1, 17)
            var bridgman = (CrystalFurnaceControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(8, 1, 17));
            var czoch = (CrystalFurnaceControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(4, 1, 17));
            // Wing 3 (NaI MCA vs 77 K HPGe): at(5,1,7), at(9,1,7) -> origin.offset(-5/-9, 1, 7)
            var naiMca = (McaSpectrometerBlockEntity) h.getLevel().getBlockEntity(origin.offset(-5, 1, 7));
            var hpge = (HpgeCryostatBlockEntity) h.getLevel().getBlockEntity(origin.offset(-9, 1, 7));

            h.assertTrue(bIon != null && bProp != null && bGm != null, "Missing Gas Hall test benches");
            h.assertTrue(bridgman != null && bridgman.inspect().valid(), "Bridgman furnace in park invalid");
            h.assertTrue(czoch != null && czoch.inspect().valid() && czoch.inspect().hasPullerHead(),
                    "Czochralski furnace in park invalid");
            h.assertTrue(naiMca != null && naiMca.inspect().leadShielded(), "Lead Castle NaI MCA in park must be shielded");
            h.assertTrue(hpge != null && hpge.inspect().valid() && hpge.inspect().leadShielded(),
                    "77 K HPGe Cryostat in park must scan valid and shielded");

            // 3. Complete Exp 38: calibrate all three gas-filled detector classes
            h.assertTrue(bIon.calibrateAndExport(player), "Ion Chamber calibration in park failed");
            h.assertTrue(bProp.calibrateAndExport(player), "Proportional Counter calibration in park failed");
            h.assertTrue(bGm.calibrateAndExport(player), "Halogen G-M calibration in park failed");
            h.assertTrue(earned(player, Experiment.GAS_DETECTORS_PLATEAU), "Must earn exp_38_gas_detectors_and_plateau");

            // 4. Side-by-side U-235 vs Ra-226 showdown: NaI(Tl) cannot separate 185.7 vs 186.2 keV!
            naiMca.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
            h.assertTrue(naiMca.calibrateCs137(), "NaI Cs-137 calibration failed");
            naiMca.inventory().setStackInSlot(1, SampleContent.sample("co60"));
            h.assertTrue(naiMca.calibrateCo60(), "NaI Co-60 calibration failed");
            naiMca.inventory().setStackInSlot(1, SampleContent.sample("u235"));
            String naiId = naiMca.identifyAndExport(player);
            h.assertTrue("u235_or_ra226".equals(naiId),
                    "NaI(Tl) MUST report unresolved u235_or_ra226 doublet, got " + naiId);

            // Adjacent 77 K HPGe Cryostat cleanly splits U-235 (185.7 keV) AND Ra-226 (186.2 keV) -> earns Exp 39!
            String hpgeU235 = hpge.identifyAndExport(player);
            h.assertTrue("u235".equals(hpgeU235), "77 K HPGe must resolve u235, got " + hpgeU235);
            hpge.inventory().setStackInSlot(1, SampleContent.sample("ra226"));
            String hpgeRa226 = hpge.identifyAndExport(player);
            h.assertTrue("ra226".equals(hpgeRa226), "77 K HPGe must resolve ra226, got " + hpgeRa226);
            h.assertTrue(earned(player, Experiment.HPGE_CRYO_DOUBLET), "Must earn exp_39_hpge_cryo_resolution");

            // 5. All three generations (Gas + Scintillator + HPGe) now recorded -> Exp 40 auto-awarded!
            h.assertTrue(earned(player, Experiment.THREE_GEN_MASTERY), "Must auto-earn exp_40_three_gen_detector_mastery");
            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.IONIZATION_CHAMBER.id), "Missing ion_chamber");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.PROPORTIONAL_COUNTER.id), "Missing proportional");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.GEIGER_MULLER.id), "Missing geiger_muller");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.NAI_TL.id), "Missing nai_tl");
            h.assertTrue(data.detectorArchetypes().contains(DetectorArchetype.HPGE_SEMICONDUCTOR.id), "Missing hpge");

            // 5b. Wing 4 (Semiconductor Cleanroom & CVD Diamond): verify MPCVD reactor + calibrate SBD, Si PIN & 450 K CVD Diamond!
            var cvd = (CvdReactorBlockEntity) h.getLevel().getBlockEntity(origin.offset(-9, 1, 17));
            var bSbd = (SemiconductorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(-6, 1, 13));
            var bPin = (SemiconductorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(-8, 1, 13));
            var bDia = (SemiconductorTestBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(-10, 1, 13));
            h.assertTrue(cvd != null && cvd.inspect().valid(), "3x3x3 MPCVD reactor in park must scan valid");
            h.assertTrue(bSbd != null && bPin != null && bDia != null, "Missing semiconductor test benches in park");
            h.assertTrue(bSbd.calibrateAndExport(player), "SBD calibration in park failed");
            h.assertTrue(bPin.calibrateAndExport(player), "Si PIN calibration in park failed");
            h.assertTrue(bDia.calibrateAndExport(player), "450 K CVD Diamond calibration in park failed");
            h.assertTrue(earned(player, Experiment.SEMICONDUCTOR_TRIAD), "Must earn exp_41_semiconductor_sbd_pin_diamond");
            h.assertTrue(earned(player, Experiment.SEMICONDUCTOR_MASTERY), "Must auto-earn exp_42_full_semiconductor_and_hpge");

            // 6. Verify unlock_all = 42/42 experiments & 13/13 Detector Atlas, and reset clears cleanly
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + full.completedExperiments().size());
            h.assertTrue(full.detectorArchetypes().size() == DetectorArchetype.CATALOG.size(),
                    "Expected all Detector Atlas entries, got " + full.detectorArchetypes().size());

            GuideProgress.setAll(player, false);
            var cleared = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(cleared.completedExperiments().isEmpty(), "Reset must clear experiments");
            h.assertTrue(cleared.detectorArchetypes().isEmpty(), "Reset must clear Detector Atlas");
            h.succeed();
        }
    }
}
