package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.engfrontier.*;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.engfrontier.DivertorHeatFluxSimulator.ImpurityGas;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.IsotopeTarget;
import com.nucleolab.physics.engfrontier.MsrChemistrySimulator.RedoxMode;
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

import static com.nucleolab.engfrontier.EngFrontierContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * End-to-End 19.0.0 Nuclear Engineering Frontier Hall GameTests verifying:
 *  - /nucleolab engineering_frontier_hall (1:1 H- Medical Cyclotron Vault, 1:1 FLiBe MSR Loop, 1:1 W-184 Divertor)
 *  - Survival Digital ALARA Wristwatch Dosimeter + Scale Inspector -> MONUMENTAL_33_ARCHITECT
 *  - 21 Complete Stages, 130 Achievements, 116 Experiments, 72 Core Nuclides (li7, w184), 33 True 1:1 Monuments, 24-Mode Trophy!
 *  - Standalone 1:1 demos: /nucleolab demo medical_cyclotron, msr_chemistry_loop, divertor_testbed!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class EngFrontierGameTests {
    private EngFrontierGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void engFrontierHall21Stages130Achievements72Nuclides33Monuments(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "engineering_frontier_hall") == 0, "Obstructed engineering_frontier_hall must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "engineering_frontier_hall") == 1, "Clear engineering_frontier_hall must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x9x11 18 MeV H- Medical Cyclotron Vault (Exp 113)
            var cycPos = origin.offset(10, 1, 6);
            var cyc = (MedicalCyclotronBlockEntity) level.getBlockEntity(cycPos);
            h.assertTrue(cyc != null, "Medical Cyclotron console missing");
            cyc.configure(IsotopeTarget.F18_FDG, true, false, true, 80);
            h.assertFalse(cyc.startProductionRun(player), "Dry target without cooling must burn out!");
            cyc.configure(IsotopeTarget.F18_FDG, true, true, true, 80);
            h.assertTrue(cyc.startProductionRun(player), "Shielded H- F-18 clinical run must succeed!");
            h.assertTrue(cyc.monumentalScale(), "1:1 Medical Cyclotron Vault must scan monumental!");
            cyc.configure(IsotopeTarget.AC225_ALPHA, true, true, true, 70);
            h.assertTrue(cyc.startProductionRun(player), "Shielded H- Ac-225 alpha run must succeed!");
            h.assertTrue(earned(player, Experiment.MEDICAL_CYCLOTRON_HMINUS), "Must earn exp_113");

            // 2. 1:1 11x9x11 Thorium FLiBe Redox & Online Xe-135 He-Sparging Loop (Exp 114 + li7!)
            var msrPos = origin.offset(0, 1, 7);
            var msr = (MsrChemistryBlockEntity) level.getBlockEntity(msrPos);
            h.assertTrue(msr != null, "MSR Chemistry console missing");
            msr.configure(true, RedoxMode.OXIDIZING, true, true);
            h.assertFalse(msr.runSaltChemistry(player), "Oxidizing salt Te corrosion must reject!");
            msr.configure(true, RedoxMode.BALANCED_BE, true, true);
            h.assertTrue(msr.runSaltChemistry(player), "Optimal 7Li FLiBe + He sparging + Pa-233 holdup must pass!");
            h.assertTrue(msr.monumentalScale(), "1:1 MSR FLiBe Chemistry Loop must scan monumental!");
            h.assertTrue(earned(player, Experiment.MSR_FLIBE_REDOX_SPARGING), "Must earn exp_114");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("li7"), "Must discover li7");

            // 3. 1:1 11x9x11 Tokamak W-184 Divertor Detachment & RMP ELM Testbed (Exp 115 + w184 + Exp 116!)
            var divPos = origin.offset(-10, 1, 6);
            var div = (DivertorPlasmaBlockEntity) level.getBlockEntity(divPos);
            h.assertTrue(div != null, "Divertor console missing");
            div.configure(ImpurityGas.NONE, true, true, true);
            h.assertFalse(div.runDivertorPulse(player), "Attached 20 MW/m^2 plasma must reject!");
            div.configure(ImpurityGas.NEON_NE, true, true, true);
            h.assertTrue(div.runDivertorPulse(player), "Ne detached + RMP ELM-free W-184 pulse must succeed!");
            h.assertTrue(div.monumentalScale(), "1:1 W-184 Divertor Testbed must scan monumental!");
            h.assertTrue(earned(player, Experiment.DIVERTOR_DETACHMENT_ELM), "Must earn exp_115");
            h.assertTrue(earned(player, Experiment.ENGINEERING_FRONTIER_MASTERY), "Must earn exp_116!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("w184"), "Must discover w184");

            // 4. Survival ALARA Wristwatch + Scale Inspector + 24-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RAD_DOSIMETER_WATCH.get()));
            RAD_DOSIMETER_WATCH.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(divPos), Direction.UP, divPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 23, "Divertor Trophy mode 23 missing!");
            h.assertTrue(trophy.cycleHologram() == 24, "27-mode trophy must advance 23 -> 24");

            // 5. Verify >= 130 Achievements, >= 116 Experiments, >= 72 Core Nuclides, >= 33 1:1 Monuments, 100 Quiz Qs!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 116 && Experiment.values().length >= 116,
                    "Expected >= 116 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 72 && NuclideRegistry.core().size() >= 72,
                    "Expected >= 72 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 130,
                    "Expected >= 130 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 100,
                    "Expected >= 100 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
            h.assertTrue(MonumentalKind.values().length >= 33,
                    "Expected >= 33 1:1 monuments, got " + MonumentalKind.values().length);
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
    public static void standaloneEngFrontier1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo medical_cyclotron") == 1, "1:1 medical_cyclotron demo must build");
            var cyc = (MedicalCyclotronBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(cyc != null && cyc.startProductionRun(player) && cyc.monumentalScale(),
                    "Standalone 1:1 Medical Cyclotron Vault must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo msr_chemistry_loop") == 1, "1:1 msr_chemistry_loop demo must build");
            var msr = (MsrChemistryBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(msr != null && msr.runSaltChemistry(player) && msr.monumentalScale(),
                    "Standalone 1:1 MSR FLiBe Loop must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo divertor_testbed") == 1, "1:1 divertor_testbed demo must build");
            var div = (DivertorPlasmaBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(div != null && div.runDivertorPulse(player) && div.monumentalScale(),
                    "Standalone 1:1 W-184 Divertor Testbed must scan monumental!");
            h.succeed();
        }
    }
}
