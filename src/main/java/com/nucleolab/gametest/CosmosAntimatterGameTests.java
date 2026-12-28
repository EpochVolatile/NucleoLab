package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.cosmos.*;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.cosmos.AntimatterFactorySimulator.ExperimentMode;
import com.nucleolab.physics.cosmos.KilonovaMultimessengerSimulator.CosmicEvent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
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

import static com.nucleolab.cosmos.CosmosContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 18.0.0 Cosmos, Antimatter & Multimessenger GameTests verifying:
 *  - /nucleolab cosmos_antimatter_dome (1:1 ALPHA-g Tower, 1:1 LIGO GW170817, 1:1 Borexino Solar Core)
 *  - Survival Magnetic Antimatter Flask + Scale Inspector -> MONUMENTAL_30_ARCHITECT
 *  - 20 Complete Stages, 120 Achievements, 112 Experiments, 70 Core Nuclides (be7, co56), 30 True 1:1 Monuments, 21-Mode Trophy!
 *  - Standalone 1:1 demos: /nucleolab demo alpha_g_tower, ligo_kilonova, solar_core_lab!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class CosmosAntimatterGameTests {
    private CosmosAntimatterGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void cosmosAntimatterDome20Stages120Achievements70Nuclides30Monuments(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "cosmos_antimatter_dome") == 0, "Obstructed cosmos_antimatter_dome must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "cosmos_antimatter_dome") == 1, "Clear cosmos_antimatter_dome must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x9x11 CERN ALPHA-g Antihydrogen Gravity Drop Tower (Exp 109)
            var alphaPos = origin.offset(10, 1, 6);
            var alpha = (AntimatterTrapBlockEntity) level.getBlockEntity(alphaPos);
            h.assertTrue(alpha != null, "ALPHA-g console missing");
            alpha.configure(ExperimentMode.ALPHA_G_GRAVITY_DROP, false, true, true);
            h.assertFalse(alpha.releaseAntihydrogen(player), "Missing ELENA 100 keV must fail antihydrogen capture!");
            alpha.configure(ExperimentMode.ALPHA_G_GRAVITY_DROP, true, true, true);
            h.assertTrue(alpha.releaseAntihydrogen(player), "ALPHA-g gravity drop must confirm antimatter falls DOWN!");
            h.assertTrue(alpha.monumentalScale(), "1:1 ALPHA-g Tower must scan monumental!");
            alpha.configure(ExperimentMode.LASER_1S2S_CPT, true, true, true);
            h.assertTrue(alpha.releaseAntihydrogen(player), "243 nm 1S-2S CPT test must match Hydrogen to 2e-12!");
            h.assertTrue(earned(player, Experiment.ALPHA_G_ANTIMATTER_GRAVITY), "Must earn exp_109");

            // 2. 1:1 13x7x13 LIGO GW170817 Kilonova & SN 1987A Co-56 Observatory (Exp 110 + co56!)
            var gwPos = origin.offset(0, 1, 7);
            var gw = (GwKilonovaBlockEntity) level.getBlockEntity(gwPos);
            h.assertTrue(gw != null, "LIGO Kilonova console missing");
            gw.configure(CosmicEvent.GW170817_KILONOVA, false, true, true);
            h.assertFalse(gw.lockMultimessenger(player), "Seismic noise without quad suspension must fail!");
            gw.configure(CosmicEvent.GW170817_KILONOVA, true, true, true);
            h.assertTrue(gw.lockMultimessenger(player), "GW170817 kilonova r-process gold must lock!");
            h.assertTrue(gw.monumentalScale(), "1:1 LIGO Interferometer must scan monumental!");
            gw.configure(CosmicEvent.SN1987A_CORE_COLLAPSE, true, true, true);
            h.assertTrue(gw.lockMultimessenger(player), "SN 1987A Co-56 77.2-day light curve must lock!");
            h.assertTrue(earned(player, Experiment.GW170817_KILONOVA_RPROCESS), "Must earn exp_110");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("co56"), "Must discover co56");

            // 3. 1:1 11x9x11 Borexino Solar Core pp-Chain & CNO Fusion Observatory (Exp 111 + be7 + Exp 112!)
            var solPos = origin.offset(-10, 1, 6);
            var sol = (SolarCoreBlockEntity) level.getBlockEntity(solPos);
            h.assertTrue(sol != null, "Solar Core console missing");
            sol.configure(16, false, true);
            h.assertFalse(sol.measureSolarNeutrinos(player), "Dirty scintillator must drown solar neutrinos!");
            sol.configure(16, true, true);
            h.assertTrue(sol.measureSolarNeutrinos(player), "16 MK Sun pp-chain & Be-7 neutrinos must lock!");
            h.assertTrue(sol.monumentalScale(), "1:1 Borexino Solar Dome must scan monumental!");
            sol.configure(24, true, true);
            h.assertTrue(sol.measureSolarNeutrinos(player), "24 MK Massive Star CNO T^17 dominance must lock!");
            h.assertTrue(earned(player, Experiment.SOLAR_CORE_PP_AND_CNO), "Must earn exp_111");
            h.assertTrue(earned(player, Experiment.COSMOS_SUPREME_MASTERY), "Must earn exp_112!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("be7"), "Must discover be7");

            // 4. Survival Antimatter Flask + Scale Inspector + 21-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ANTIMATTER_CONTAINMENT_FLASK.get()));
            ANTIMATTER_CONTAINMENT_FLASK.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(solPos), Direction.UP, solPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 20, "Solar Core Trophy mode 20 missing!");
            h.assertTrue(trophy.cycleHologram() == 21, "24-mode trophy must advance 20 -> 21");

            // 5. Verify >= 120 Achievements, >= 112 Experiments, >= 70 Core Nuclides, >= 30 1:1 Monuments, 100 Quiz Qs!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 112 && Experiment.values().length >= 112,
                    "Expected >= 112 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 70 && NuclideRegistry.core().size() >= 70,
                    "Expected >= 70 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 120,
                    "Expected >= 120 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 100,
                    "Expected >= 100 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
            h.assertTrue(MonumentalKind.values().length >= 30,
                    "Expected >= 30 1:1 monuments, got " + MonumentalKind.values().length);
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
    public static void standaloneCosmos1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo alpha_g_tower") == 1, "1:1 alpha_g_tower demo must build");
            var alpha = (AntimatterTrapBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(alpha != null && alpha.releaseAntihydrogen(player) && alpha.monumentalScale(),
                    "Standalone 1:1 ALPHA-g Tower must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo ligo_kilonova") == 1, "1:1 ligo_kilonova demo must build");
            var gw = (GwKilonovaBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(gw != null && gw.lockMultimessenger(player) && gw.monumentalScale(),
                    "Standalone 1:1 LIGO Kilonova must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo solar_core_lab") == 1, "1:1 solar_core_lab demo must build");
            var sol = (SolarCoreBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(sol != null && sol.measureSolarNeutrinos(player) && sol.monumentalScale(),
                    "Standalone 1:1 Borexino Solar Dome must scan monumental!");
            h.succeed();
        }
    }
}
