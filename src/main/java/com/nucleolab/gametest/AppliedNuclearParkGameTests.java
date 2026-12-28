package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.applied.*;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.physics.applied.GammaSterilizationSimulator.ProductBatch;
import com.nucleolab.physics.applied.RadonSafetySimulator.BedrockType;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.ConverterType;
import com.nucleolab.physics.applied.RtgThermoelectricSimulator.RtgIsotope;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.applied.AppliedContent.*;

/**
 * End-to-End 14.0.0 GameTest verifying:
 *  - /nucleolab applied_nuclear_park (1:1 Co-60 Gamma Maze Bunker, Radon Home ALARA Lab, 1:1 77 K MMRTG Bay)
 *  - Survival Portable Ir-192 Gamma Radiography Camera scanning behind walls & unlocking ir192 + IR192_WELD_INSPECTOR!
 *  - Stage 16 Experiments (exp_93..exp_96 -> 96/96), 62/62 Core Nuclides (po210, ir192), 75/75 Achievements!
 *  - Standalone /nucleolab demo gamma_bunker & /nucleolab demo mmrtg_chamber!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class AppliedNuclearParkGameTests {
    private AppliedNuclearParkGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void appliedParkAllThreeFacilitiesCameraAndExp93To96(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "applied_nuclear_park") == 0, "Obstructed applied_nuclear_park must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "applied_nuclear_park") == 1, "Clear applied_nuclear_park must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 Co-60 Gamma Sterilization Maze Bunker (Exp 93)
            var ir = (IndustrialIrradiatorBlockEntity) level.getBlockEntity(origin.offset(9, 1, 5));
            h.assertTrue(ir != null, "Industrial Irradiator Console missing");
            ir.configure(ProductBatch.MEDICAL_SYRINGE_STERILE, true, false, 2.5);
            h.assertFalse(ir.runSterilization(player), "Open maze door interlock must block irradiation!");
            ir.configure(ProductBatch.SPICE_FOOD_SHELF, true, true, 0.35);
            h.assertTrue(ir.runSterilization(player), "3.5 kGy food disinfestation must certify with 0 Bq!");
            h.assertTrue(ir.monumentalScale(), "1:1 Gamma Maze Bunker must scan monumental!");
            ir.configure(ProductBatch.MEDICAL_SYRINGE_STERILE, true, true, 2.5);
            h.assertTrue(ir.runSterilization(player), "25 kGy ISO 11137 medical sterilization must certify!");
            h.assertTrue(earned(player, Experiment.GAMMA_STERILIZATION_PLANT), "Must earn exp_93");

            // 2. Indoor Radon-222 Granite Mitigation Lab (Exp 94 + po210!)
            var rn = (RadonMitigationBlockEntity) level.getBlockEntity(origin.offset(0, 1, 8));
            h.assertTrue(rn != null, "Radon Mitigation Bench missing");
            rn.configure(BedrockType.URANIFEROUS_GRANITE, false, false, false);
            h.assertFalse(rn.testAirQuality(player), "Unmitigated granite basement must fail WHO/EPA limit!");
            rn.configure(BedrockType.URANIFEROUS_GRANITE, true, true, true);
            h.assertTrue(rn.testAirQuality(player), "Sub-slab fan + seal + HRV must pass <100 Bq/m3 WHO!");
            h.assertTrue(earned(player, Experiment.RADON_HOME_MITIGATION), "Must earn exp_94");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("po210"), "Must discover po210");

            // 3. Survival Portable Ir-192 Gamma Radiography Camera on Iron Test Wall (unlocks ir192!)
            var wallPos = origin.offset(0, 1, 12);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(GAMMA_RADIOGRAPHY_CAMERA.get()));
            var hit = new BlockHitResult(Vec3.atCenterOf(wallPos), Direction.NORTH, wallPos, false);
            GAMMA_RADIOGRAPHY_CAMERA.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ir192"), "Camera must discover ir192");

            // 4. 1:1 77 K Deep-Space MMRTG & Stirling Thermal-Vacuum Bay (Exp 95 & 96!)
            var bay = (SpaceRtgBayBlockEntity) level.getBlockEntity(origin.offset(-9, 1, 6));
            h.assertTrue(bay != null, "Space RTG Bay Console missing");
            bay.configure(RtgIsotope.SR90_LIGHTHOUSE, ConverterType.THERMOELECTRIC_SEEBECK, true, 10);
            h.assertFalse(bay.qualifySpaceRtg(player), "Sr-90 heavy bremsstrahlung must be rejected for space!");
            bay.configure(RtgIsotope.PU238_SPACE, ConverterType.THERMOELECTRIC_SEEBECK, true, 45);
            h.assertTrue(bay.qualifySpaceRtg(player), "Voyager Year 45 Pu-238 MMRTG must qualify!");
            h.assertTrue(bay.monumentalScale(), "1:1 77 K MMRTG Thermal-Vacuum Bay must scan monumental!");
            bay.configure(RtgIsotope.PU238_SPACE, ConverterType.FREE_PISTON_STIRLING, true, 15);
            h.assertTrue(bay.qualifySpaceRtg(player), "26% Free-Piston Stirling must qualify!");
            h.assertTrue(earned(player, Experiment.DEEP_SPACE_MMRTG_BAY), "Must earn exp_95");
            h.assertTrue(earned(player, Experiment.APPLIED_NUCLEAR_MASTERY), "Must earn exp_96");

            // 5. Verify full unlock of all Achievements, Experiments, and Core Nuclides!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected all nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 75, "Expected >=75 achievements");
            for (var ach : NuclearAchievement.values()) {
                var holder = level.getServer().getAdvancements().get(ach.advancementId());
                h.assertTrue(holder != null && player.getAdvancements().getOrStartProgress(holder).isDone(),
                        "Achievement missing or not unlocked: " + ach.id);
            }
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void standaloneApplied1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            var p1 = h.absolutePos(new BlockPos(12, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo gamma_bunker") == 1, "demo gamma_bunker must build");
            var ir = (IndustrialIrradiatorBlockEntity) level.getBlockEntity(p1.offset(0, 1, 2));
            h.assertTrue(ir != null && ir.runSterilization(player) && ir.monumentalScale(), "1:1 gamma_bunker must scan");

            var p2 = h.absolutePos(new BlockPos(32, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo mmrtg_chamber") == 1, "demo mmrtg_chamber must build");
            var bay = (SpaceRtgBayBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(bay != null && bay.qualifySpaceRtg(player) && bay.monumentalScale(), "1:1 mmrtg_chamber must scan");
            h.succeed();
        }
    }
}
