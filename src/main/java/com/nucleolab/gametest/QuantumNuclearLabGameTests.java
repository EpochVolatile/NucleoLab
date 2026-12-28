package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.quantum.BindingEnergySimulator.ReactionChannel;
import com.nucleolab.physics.quantum.PenningTrapSimulator.TrappedIon;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.quantum.*;
import com.nucleolab.radiation.PlayerRadiation;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.quantum.QuantumContent.*;

/**
 * End-to-End 13.0.0 GameTest verifying:
 *  - /nucleolab quantum_nuclear_lab (SEMF Binding Curve & Iron Wall, 1:1 7 T Penning Trap, 1:1 1957 Wu 10 mK Cryostat)
 *  - Survival ALARA Nuclear Emergency Kit halving PlayerRadiation.cumulative() & awarding ALARA_EMERGENCY_MEDIC!
 *  - Stage 15 Experiments (exp_89..exp_92 -> 92/92 total), 60/60 Core Nuclides (li11, fe56), 65/65 Achievements!
 *  - Standalone /nucleolab demo penning_trap & /nucleolab demo wu_cryostat!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class QuantumNuclearLabGameTests {
    private QuantumNuclearLabGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void quantumInstituteAllThreeSystemsAlaraKitAndExp89To92(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "quantum_nuclear_lab") == 0, "Obstructed quantum_nuclear_lab must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "quantum_nuclear_lab") == 1, "Clear quantum_nuclear_lab must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. Bethe-Weizsacker SEMF Binding Energy & Supernova Iron Wall (Exp 89 + fe56!)
            var be = (BindingEnergyBlockEntity) level.getBlockEntity(origin.offset(9, 1, 7));
            h.assertTrue(be != null, "Binding Energy Bench missing");
            be.configure(ReactionChannel.DT_FUSION);
            h.assertTrue(be.runAnalysis(player), "D-T fusion must analyze");
            be.configure(ReactionChannel.IRON_WALL_FUSION);
            h.assertTrue(be.runAnalysis(player), "Endothermic Fe-56 Iron Wall must analyze");
            h.assertTrue(earned(player, Experiment.SEMF_BINDING_CURVE), "Must earn exp_89");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("fe56"), "Must discover fe56");

            // 2. 1:1 7-Tesla Cryogenic Penning Trap Spectrometer (Exp 90 + li11!)
            var pt = (PenningTrapBlockEntity) level.getBlockEntity(origin.offset(0, 1, 6));
            h.assertTrue(pt != null, "Penning Trap Spectrometer missing");
            pt.configure(TrappedIon.LI11_HALO, 7.0, false, true, 0);
            h.assertFalse(pt.weighIon(player), "Quadrupole OFF must let ion escape");
            pt.configure(TrappedIon.LI11_HALO, 7.0, true, true, 0);
            h.assertTrue(pt.weighIon(player), "7 T UHV Li-11 halo must lock");
            h.assertTrue(pt.monumentalScale(), "1:1 7x7x7 Penning Trap must scan monumental!");
            pt.configure(TrappedIon.ANTIPROTON_CPT, 7.0, true, true, 0);
            h.assertTrue(pt.weighIon(player), "BASE antiproton CPT symmetry must lock");
            h.assertTrue(earned(player, Experiment.PENNING_TRAP_WEIGHING), "Must earn exp_90");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("li11"), "Must discover li11");

            // 3. 1:1 1957 Chien-Shiung Wu 10 mK Co-60 Parity Violation Cryostat (Exp 91 & 92!)
            var wu = (WuParityBlockEntity) level.getBlockEntity(origin.offset(-9, 1, 6));
            h.assertTrue(wu != null, "Wu Parity Cryostat missing");
            wu.configure(4200, 1);
            h.assertFalse(wu.measureAsymmetry(player), "4.2 K thermal noise must prevent spin polarization!");
            wu.configure(10, 1);
            h.assertTrue(wu.measureAsymmetry(player), "10 mK B Up must lock beta asymmetry!");
            h.assertTrue(wu.monumentalScale(), "1:1 7x7x7 Wu Adiabatic Cryostat must scan monumental!");
            wu.configure(10, -1);
            h.assertTrue(wu.measureAsymmetry(player), "10 mK B Down must flip asymmetry & prove Parity Violation!");
            h.assertTrue(earned(player, Experiment.WU_PARITY_VIOLATION), "Must earn exp_91");
            h.assertTrue(earned(player, Experiment.QUANTUM_NUCLEAR_MASTERY), "Must earn exp_92");

            // 4. Survival ALARA Nuclear Emergency Kit test!
            player.setData(RadiationContent.RADIATION, new PlayerRadiation(DoseBreakdown.BACKGROUND, 100.0));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NUCLEAR_EMERGENCY_KIT.get(), 2));
            NUCLEAR_EMERGENCY_KIT.get().use(level, player, InteractionHand.MAIN_HAND);
            h.assertTrue(Math.abs(player.getData(RadiationContent.RADIATION).cumulative() - 50.0) < 0.01,
                    "ALARA Emergency Kit must halve cumulative radiation dose!");
            var medHolder = level.getServer().getAdvancements().get(NuclearAchievement.ALARA_EMERGENCY_MEDIC.advancementId());
            h.assertTrue(medHolder != null && player.getAdvancements().getOrStartProgress(medHolder).isDone(),
                    "ALARA Emergency Kit must award ALARA_EMERGENCY_MEDIC!");

            // 5. Verify full unlock of all Achievements, Experiments, and Core Nuclides!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected all nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 65, "Expected >=65 achievements");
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
    public static void standaloneQuantum1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            var p1 = h.absolutePos(new BlockPos(12, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo penning_trap") == 1, "demo penning_trap must build");
            var pt = (PenningTrapBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(pt != null && pt.weighIon(player) && pt.monumentalScale(), "1:1 penning_trap must scan");

            var p2 = h.absolutePos(new BlockPos(30, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo wu_cryostat") == 1, "demo wu_cryostat must build");
            var wu = (WuParityBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(wu != null && wu.measureAsymmetry(player) && wu.monumentalScale(), "1:1 wu_cryostat must scan");
            h.succeed();
        }
    }
}
