package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.centennial.*;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.centennial.MuographyTomographySimulator.ScanTarget;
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

import static com.nucleolab.centennial.CentennialContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 15.0.0 Centennial Capstone GameTest verifying:
 *  - /nucleolab centennial_pavilion (1:1 Muography Telescope, 12-Mode Golden Crown Trophy, 1:1 24 K Tritium Tower)
 *  - Survival MuonPocketScanner + BlueprintScaleInspector completing Exp 99!
 *  - Stage 17 Experiments (exp_97..exp_100 -> 100/100 EXACT!), 64/64 Core Nuclides (li6, he4), 85/85 Achievements!
 *  - Standalone /nucleolab demo muography_telescope & /nucleolab demo tritium_plant!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class CentennialCapstoneGameTests {
    private CentennialCapstoneGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void centennialPavilion100Experiments64Nuclides85Achievements(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "centennial_pavilion") == 0, "Obstructed centennial_pavilion must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "centennial_pavilion") == 1, "Clear centennial_pavilion must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 9x9x9 Cosmic-Ray Muography Telescope (Exp 97)
            var muPos = origin.offset(9, 1, 6);
            var mu = (MuographyScannerBlockEntity) level.getBlockEntity(muPos);
            h.assertTrue(mu != null, "Muography Telescope missing");
            mu.configure(ScanTarget.KHUFU_PYRAMID_VOID, false, 30);
            h.assertFalse(mu.integrateMuons(player), "Disabling 3-plane coincidence must reject noise!");
            mu.configure(ScanTarget.KHUFU_PYRAMID_VOID, true, 30);
            h.assertTrue(mu.integrateMuons(player), "Khufu Big Void 30 d 3-plane scan must lock >5 sigma!");
            h.assertTrue(mu.monumentalScale(), "1:1 9x9x9 Muography Telescope must scan monumental!");
            mu.configure(ScanTarget.VOLCANO_MAGMA_VENT, true, 30);
            h.assertTrue(mu.integrateMuons(player), "Volcano magma conduit must image!");
            h.assertTrue(earned(player, Experiment.COSMIC_MUOGRAPHY), "Must earn exp_97");

            // 2. 1:1 9x13x9 Cryogenic 24 K Tritium Breeding & Distillation Tower (Exp 98 + li6 & he4!)
            var tp = (TritiumFuelPlantBlockEntity) level.getBlockEntity(origin.offset(-9, 1, 7));
            h.assertTrue(tp != null, "Tritium Fuel Plant missing");
            tp.configure(7, true, 24, true);
            h.assertFalse(tp.runDistillation(player), "Natural 7% Li-6 must fail TBR >= 1.05!");
            tp.configure(80, true, 77, true);
            h.assertFalse(tp.runDistillation(player), "77 K column must fail — needs 24 K!");
            tp.configure(80, true, 24, true);
            h.assertTrue(tp.runDistillation(player), "80% Li-6 + Pd-Ag + 24 K + ZrCo must close D-T cycle!");
            h.assertTrue(tp.monumentalScale(), "1:1 9x13x9 Tritium Distillation Tower must scan monumental!");
            h.assertTrue(earned(player, Experiment.TRITIUM_CRYO_DISTILLATION), "Must earn exp_98");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("li6"), "Must discover li6");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("he4"), "Must discover he4");

            // 3. Survival Portable Muon Pocket Scanner + 1:1 Scale Inspector (Exp 99 & Centennial Exp 100!)
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(MUON_POCKET_SCANNER.get()));
            MUON_POCKET_SCANNER.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var hit = new BlockHitResult(Vec3.atCenterOf(muPos), Direction.UP, muPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            h.assertTrue(earned(player, Experiment.FIELD_INSTRUMENTS_AND_SCALE), "Must earn exp_99");
            h.assertTrue(earned(player, Experiment.CENTENNIAL_NUCLEAR_MASTERY), "Must earn Centennial exp_100!");

            // Verify Centennial Trophy Pedestal mode 11 + clean cycle!
            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(0, 2, 9));
            h.assertTrue(trophy != null && trophy.hologramMode() == 11, "Centennial Golden Crown Trophy mode 11 missing!");
            h.assertTrue(trophy.cycleHologram() == (11 + 1) % NuclearTrophyBlockEntity.MODES, "Trophy must cycle cleanly from mode 11");

            // 4. Verify >= 100 Experiments, >= 64 Core Nuclides, >= 85 Achievements!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 100 && full.completedExperiments().size() == Experiment.values().length,
                    "Expected >= 100 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 64 && full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected >= 64 nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 85, "Expected >= 85 achievements");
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
    public static void standaloneCentennial1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            var p1 = h.absolutePos(new BlockPos(12, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo muography_telescope") == 1, "demo muography_telescope must build");
            var mu = (MuographyScannerBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(mu != null && mu.integrateMuons(player) && mu.monumentalScale(), "1:1 muography_telescope must scan");

            var p2 = h.absolutePos(new BlockPos(32, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo tritium_plant") == 1, "demo tritium_plant must build");
            var tp = (TritiumFuelPlantBlockEntity) level.getBlockEntity(p2.offset(0, 1, 4));
            h.assertTrue(tp != null && tp.runDistillation(player) && tp.monumentalScale(), "1:1 tritium_plant must scan");
            h.succeed();
        }
    }
}
