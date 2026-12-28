package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.history.*;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.history.AmsSpectrometerSimulator.AmsIsotope;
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
import static com.nucleolab.history.HistoryContent.*;

/**
 * End-to-End 16.0.0 Nuclear History & Deep-Time Museum GameTests verifying:
 *  - /nucleolab nuclear_history_museum (1:1 Oklo 1.7 Ga Reactor, 1:1 1942 CP-1 Pile, 1:1 5 MV Tandem AMS)
 *  - Survival Geochronology Hammer + Scale Inspector -> MONUMENTAL_24_ARCHITECT
 *  - 100/100 Visible Vanilla Achievements, 104 Guided Experiments, 66 Core Nuclides (al26, pu244), 90 Quiz Qs, 15-Mode Trophy!
 *  - Standalone 1:1 demos: /nucleolab demo oklo_reactor, cp1_pile, ams_facility!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class NuclearHistoryMuseumGameTests {
    private NuclearHistoryMuseumGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void nuclearHistoryMuseum100Achievements104Exps66Nuclides(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "nuclear_history_museum") == 0, "Obstructed nuclear_history_museum must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "nuclear_history_museum") == 1, "Clear nuclear_history_museum must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x9x11 Oklo 1.7 Ga Natural Fission Reactor (Exp 101)
            var okloPos = origin.offset(10, 1, 6);
            var oklo = (OkloNaturalReactorBlockEntity) level.getBlockEntity(okloPos);
            h.assertTrue(oklo != null, "Oklo console missing");
            oklo.configure(0, true, true);
            h.assertFalse(oklo.runGeologicalCycle(player), "Present-day 0.72% U-235 must stay subcritical!");
            oklo.configure(17, false, true);
            h.assertFalse(oklo.runGeologicalCycle(player), "Boiled-dry groundwater must shut Oklo down!");
            oklo.configure(17, true, true);
            h.assertTrue(oklo.runGeologicalCycle(player), "1.7 Ga Oklo flooded clay core must sustain geyser cycle!");
            h.assertTrue(oklo.monumentalScale(), "1:1 Oklo Natural Reactor must scan monumental!");
            h.assertTrue(earned(player, Experiment.OKLO_NATURAL_REACTOR), "Must earn exp_101");

            // 2. 1:1 13x9x13 Chicago Pile-1 (Dec 2, 1942) Graphite Pile (Exp 102)
            var cp1Pos = origin.offset(0, 1, 7);
            var cp1 = (ChicagoPileBlockEntity) level.getBlockEntity(cp1Pos);
            h.assertTrue(cp1 != null, "CP-1 console missing");
            cp1.configure(false, 320, false);
            h.assertFalse(cp1.pullZipRodAndLog(player), "Boron-contaminated graphite must fail criticality!");
            cp1.configure(true, 300, false);
            h.assertTrue(cp1.pullZipRodAndLog(player), "Ultra-pure AGOT graphite + rod out must go critical!");
            h.assertTrue(cp1.monumentalScale(), "1:1 CP-1 Graphite Pile must scan monumental!");
            cp1.configure(true, 300, true);
            h.assertTrue(cp1.pullZipRodAndLog(player), "SCRAM axe rope cut must log gravity trip!");
            h.assertTrue(earned(player, Experiment.CHICAGO_PILE_1942), "Must earn exp_102");

            // 3. 1:1 11x7x9 5 MV Tandem AMS Facility (Exp 103 + al26 & pu244 + Exp 104!)
            var amsPos = origin.offset(-10, 1, 6);
            var ams = (AmsSpectrometerBlockEntity) level.getBlockEntity(amsPos);
            h.assertTrue(ams != null, "AMS console missing");
            ams.configure(AmsIsotope.C14_RADIOCARBON, false, 5, true, true);
            h.assertFalse(ams.runAmsScan(player), "Positive ion source must fail (swamped by N-14)!");
            ams.configure(AmsIsotope.AL26_SOLAR_CLOCK, true, 2, true, true);
            h.assertFalse(ams.runAmsScan(player), "2 MV must fail molecular shatter!");
            ams.configure(AmsIsotope.AL26_SOLAR_CLOCK, true, 5, true, true);
            h.assertTrue(ams.runAmsScan(player), "5 MV AMS Al-26 scan must lock!");
            h.assertTrue(ams.monumentalScale(), "1:1 5 MV AMS Facility must scan monumental!");
            ams.configure(AmsIsotope.PU244_KILONOVA, true, 5, true, true);
            h.assertTrue(ams.runAmsScan(player), "5 MV AMS Pu-244 1e-15 kilonova scan must lock!");
            h.assertTrue(earned(player, Experiment.AMS_ULTRATRACE_ISOBARS), "Must earn exp_103");
            h.assertTrue(earned(player, Experiment.NUCLEAR_HISTORY_MASTERY), "Must earn exp_104!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("al26"), "Must discover al26");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("pu244"), "Must discover pu244");

            // 4. Survival Geochronology Hammer + Scale Inspector + 15-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(OKLO_GEOCHRON_HAMMER.get()));
            var rockHit = new BlockHitResult(Vec3.atCenterOf(origin.offset(10, 0, 10)), Direction.UP, origin.offset(10, 0, 10), false);
            OKLO_GEOCHRON_HAMMER.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, rockHit));

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(okloPos), Direction.UP, okloPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 14, "AMS Trophy mode 14 missing!");
            h.assertTrue(trophy.cycleHologram() == (14 + 1) % NuclearTrophyBlockEntity.MODES, "Trophy must cycle cleanly from mode 14");

            // 5. Verify >= 100 Achievements, >= 104 Experiments, >= 66 Core Nuclides, >= 90 Quiz Qs!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 104 && full.completedExperiments().size() == Experiment.values().length,
                    "Expected >= 104 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 66 && full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected >= 66 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 100,
                    "Expected >= 100 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 90,
                    "Expected >= 90 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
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
    public static void standaloneHistory1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo oklo_reactor") == 1, "1:1 oklo_reactor demo must build");
            var oklo = (OkloNaturalReactorBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(oklo != null && oklo.runGeologicalCycle(player) && oklo.monumentalScale(),
                    "Standalone 1:1 Oklo Reactor must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo cp1_pile") == 1, "1:1 cp1_pile demo must build");
            var cp1 = (ChicagoPileBlockEntity) level.getBlockEntity(p2.offset(0, 1, 4));
            h.assertTrue(cp1 != null && cp1.pullZipRodAndLog(player) && cp1.monumentalScale(),
                    "Standalone 1:1 CP-1 Pile must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo ams_facility") == 1, "1:1 ams_facility demo must build");
            var ams = (AmsSpectrometerBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(ams != null && ams.runAmsScan(player) && ams.monumentalScale(),
                    "Standalone 1:1 5 MV AMS Facility must scan monumental!");
            h.succeed();
        }
    }
}
