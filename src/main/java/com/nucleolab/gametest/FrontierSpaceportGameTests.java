package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advancedeng.ContainmentSafetyBlockEntity;
import com.nucleolab.frontier.*;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.megascience.OnionColliderBlockEntity;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.frontier.SpaceNuclearSimulator.PropellantGas;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.frontier.FrontierContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 10.0.0 GameTest verifying:
 *  - /nucleolab frontier_spaceport (1:1 NERVA Rocket Stand, 1:1 ADS Subcritical Core, Kilopower, 30-Q Quiz, Trophies)
 *  - Stage 12 Experiments (exp_77..exp_80 -> 80/80 total) & 52/52 Core Nuclides (cm244, kr85)
 *  - Visible Vanilla Achievements (30/30 on L key) + Real XP Rewards + Exosuit Achievement
 *  - Standalone 1:1 Monumental Onion Collider & Double Containment Dome real structural scanning!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class FrontierSpaceportGameTests {
    private FrontierSpaceportGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void frontierSpaceportMonumentalsQuizAndExp77To80(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 10);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "frontier_spaceport") == 0, "Obstructed frontier_spaceport must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "frontier_spaceport") == 1, "Clear frontier_spaceport must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 NERVA Nuclear Thermal Rocket Test Stand (Exp 77 + Monumental 1:1!)
            var ntr = (NuclearRocketBlockEntity) level.getBlockEntity(origin.offset(10, 1, 8));
            h.assertTrue(ntr != null, "NERVA Rocket Stand missing");
            ntr.configure(PropellantGas.METHANE, 2700, true);
            h.assertFalse(ntr.fireStaticTest(player), "Methane CH4 Isp must fail high-Isp check");
            ntr.configure(PropellantGas.LIQUID_HYDROGEN, 2700, true);
            h.assertTrue(ntr.fireStaticTest(player), "LH2 2700 K 1:1 NERVA stand must pass");
            h.assertTrue(ntr.monumentalScale(), "1:1 NERVA thrust stand must be detected by MonumentalScanner!");
            h.assertTrue(earned(player, Experiment.NERVA_NUCLEAR_ROCKET), "Must earn exp_77");

            // 2. Lunar Kilopower Micro-Reactor (Exp 78)
            var kp = (KilopowerBlockEntity) level.getBlockEntity(origin.offset(0, 1, 6));
            h.assertTrue(kp != null, "Kilopower missing");
            kp.configure(false, true, 820);
            h.assertFalse(kp.deployAndStart(player), "Folded radiators in lunar vacuum must trip!");
            kp.configure(true, true, 820);
            h.assertTrue(kp.deployAndStart(player), "Deployed T^4 umbrella radiator must sustain lunar night");
            h.assertTrue(earned(player, Experiment.KILOPOWER_SPACE_REACTOR), "Must earn exp_78");

            // 3. 1:1 ADS Subcritical Minor-Actinide Transmuter (Exp 79 + Cm-244 & Kr-85!)
            var ads = (AdsTransmutationBlockEntity) level.getBlockEntity(origin.offset(0, 1, 10));
            h.assertTrue(ads != null, "ADS console missing");
            ads.configure(5.0, 0.995, false);
            h.assertFalse(ads.runTransmutation(player), "Near-critical k=0.995 must be rejected!");
            ads.configure(5.0, 0.97, true);
            h.assertFalse(ads.runTransmutation(player), "Beam trip must drop ADS to zero immediately");
            ads.configure(5.0, 0.97, false);
            h.assertTrue(ads.runTransmutation(player), "Subcritical k=0.97 ADS must transmute minor actinides");
            h.assertTrue(ads.monumentalScale(), "1:1 ADS vault must be detected by MonumentalScanner!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("cm244"), "Must discover cm244");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("kr85"), "Must discover kr85");
            h.assertTrue(earned(player, Experiment.ADS_SUBCRITICAL_TRANSMUTATION), "Must earn exp_79");

            // 4. Interactive Nuclear Physics Quiz Terminal (Exp 80 + XP + Medallion!)
            var quiz = (NuclearQuizBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 8));
            h.assertTrue(quiz != null, "Quiz terminal missing");
            int xpBefore = player.totalExperience;
            int wrong = (NuclearQuizBank.byIndex(quiz.currentQuestionIndex(player)).correctIndex() + 1) % 4;
            h.assertFalse(quiz.answer(player, wrong), "Wrong choice must fail");
            for (int k = 0; k < 5; k++) {
                int rightAns = NuclearQuizBank.byIndex(quiz.currentQuestionIndex(player)).correctIndex();
                h.assertTrue(quiz.answer(player, rightAns), "Correct physics answer must pass");
            }
            h.assertTrue(player.totalExperience > xpBefore, "Correct quiz streak must award real XP!");
            h.assertTrue(quiz.inventory().getStackInSlot(0).is(ACADEMICIAN_MEDALLION.get()), "5-streak must award Medallion!");
            h.assertTrue(earned(player, Experiment.MONUMENTAL_AND_QUIZ_MASTERY), "Must earn exp_80!");

            // 5. 3D Hologram Trophy Pedestal cycling & Exosuit Armor
            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-7, 1, 13));
            h.assertTrue(trophy != null, "Trophy pedestal missing");
            int m0 = trophy.hologramMode();
            h.assertTrue(trophy.cycleHologram() == (m0 + 1) % NuclearTrophyBlockEntity.MODES, "Trophy must cycle");
            player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(EXOSUIT_HELMET.get()));
            player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(EXOSUIT_CHESTPLATE.get()));
            player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(EXOSUIT_LEGGINGS.get()));
            player.setItemSlot(EquipmentSlot.FEET, new ItemStack(EXOSUIT_BOOTS.get()));

            // 6. Verify 30 Visible Achievements, 80/80 Experiments, 52/52 Nuclides unlock & reset
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(), "Expected all nuclides, got " + full.discoveredNuclides().size());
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
    public static void monumental1To1OnionColliderAndContainmentDomeScanLive(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(12, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(origin));
            h.assertTrue(run(player, "demo onion_collider") == 1, "1:1 onion_collider demo must build");
            var onion = (OnionColliderBlockEntity) level.getBlockEntity(origin.offset(0, 1, 3));
            h.assertTrue(onion != null && onion.collideAndReconstruct(player), "1:1 onion collider must reconstruct");
            h.assertTrue(onion.monumentalScale(), "1:1 11x11x13 Onion Collider multiblock must be verified!");

            // Build 15x17x15 Gen-III+ Double Concrete Containment Dome beside it!
            var p2 = h.absolutePos(new BlockPos(34, 1, 4));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo containment_dome") == 1, "1:1 containment_dome demo must build");
            var cs = (ContainmentSafetyBlockEntity) level.getBlockEntity(p2.offset(0, 1, 5));
            h.assertTrue(cs != null && cs.runDrill(player), "1:1 Double Containment SBO drill must pass");
            h.assertTrue(cs.monumentalScale(), "1:1 15x17x15 Double Containment Dome must be verified!");
            h.succeed();
        }
    }
}
