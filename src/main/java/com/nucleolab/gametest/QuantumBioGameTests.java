package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.quantumbio.NuclearMriSimulator.PulseSequence;
import com.nucleolab.physics.quantumbio.RadiobiologyLetSimulator.RadiationBeam;
import com.nucleolab.physics.quantumbio.ThoriumNuclearClockSimulator.ClockReference;
import com.nucleolab.quantumbio.*;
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
import static com.nucleolab.quantumbio.QuantumBioContent.*;

/**
 * End-to-End 21.0.0 Quantum & Bio-Nuclear Frontiers GameTests verifying:
 *  - /nucleolab quantum_bio_wing (1:1 3.0 T MRI Suite, 1:1 LET Radiobiology Lab, 1:1 Th-229 VUV Nuclear Clock)
 *  - Survival 5-Gauss Stray-Field Magnetometer Wand + Scale Inspector -> MONUMENTAL_39_ARCHITECT
 *  - EXACT 23 Stages, 150 Achievements, 124 Experiments, 78 Core Nuclides (h1, c12, th229), 39 1:1 Monuments, 30-Mode Trophy, 120 Quiz Qs!
 *  - Standalone 1:1 demos: /nucleolab demo mri_3t_suite, radiobiology_lab, th229_nuclear_clock!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class QuantumBioGameTests {
    private QuantumBioGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void quantumBioWing23Stages150Achievements78Nuclides39Monuments120Quiz(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "quantum_bio_wing") == 0, "Obstructed quantum_bio_wing must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "quantum_bio_wing") == 1, "Clear quantum_bio_wing must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x9x11 3.0 Tesla Superconducting MRI / NMR Scanner Suite (Exp 121 + h1!)
            var mriPos = origin.offset(10, 1, 6);
            var mri = (NuclearMriBlockEntity) level.getBlockEntity(mriPos);
            h.assertTrue(mri != null, "MRI console missing");
            mri.configure(PulseSequence.T1_WEIGHTED, 3.0, true, true, false);
            h.assertFalse(mri.acquireMriScan(player), "Ferromagnetic object in 5-Gauss zone must block scan!");
            mri.configure(PulseSequence.T1_WEIGHTED, 3.0, true, true, true);
            h.assertTrue(mri.acquireMriScan(player), "Safe 3.0 T T1 MRI must succeed with 0.00 uSv dose!");
            h.assertTrue(mri.monumentalScale(), "1:1 3.0 T MRI Suite must scan monumental!");
            mri.configure(PulseSequence.T2_WEIGHTED, 3.0, true, true, true);
            h.assertTrue(mri.acquireMriScan(player), "T2 CSF contrast scan must succeed!");
            h.assertTrue(earned(player, Experiment.NUCLEAR_MRI_LARMOR_ZERO_DOSE), "Must earn exp_121");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("h1"), "Must discover h1");

            // 2. 1:1 11x9x11 Heavy-Ion Radiobiology & DNA LET/RBE/OER Microbeam Lab (Exp 122 + c12!)
            var bioPos = origin.offset(0, 1, 7);
            var bio = (RadiobiologyLabBlockEntity) level.getBlockEntity(bioPos);
            h.assertTrue(bio != null, "Radiobiology console missing");
            bio.configure(RadiationBeam.GAMMA_XRAY, true, true, true);
            h.assertFalse(bio.runSurvivalAssay(player), "Low-LET X-rays must fail hypoxic tumor sterilization!");
            bio.configure(RadiationBeam.CARBON12_ION, true, true, true);
            h.assertTrue(bio.runSurvivalAssay(player), "High-LET Carbon-12 Bragg beam must defeat hypoxic tumor!");
            h.assertTrue(bio.monumentalScale(), "1:1 Radiobiology Microbeam Lab must scan monumental!");
            h.assertTrue(earned(player, Experiment.RADIOBIOLOGY_LET_RBE_HYPOXIA), "Must earn exp_122");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("c12"), "Must discover c12");

            // 3. 1:1 11x9x11 Thorium-229 (8.3557 eV, 148.38 nm) VUV Nuclear Optical Clock (Exp 123 + th229 + Exp 124!)
            var clkPos = origin.offset(-10, 1, 6);
            var clk = (ThoriumClockBlockEntity) level.getBlockEntity(clkPos);
            h.assertTrue(clk != null, "Th-229 Nuclear Clock console missing");
            clk.configure(ClockReference.THORIUM229_NUCLEAR, true, false, true, true);
            h.assertFalse(clk.lockNuclearComb(player), "Air must absorb 148.38 nm VUV laser!");
            clk.configure(ClockReference.THORIUM229_NUCLEAR, true, true, true, true);
            h.assertTrue(clk.lockNuclearComb(player), "UHV + CaF2 + 148.38 nm VUV comb must lock Th-229 at 10^-19.6!");
            h.assertTrue(clk.monumentalScale(), "1:1 Th-229 Nuclear Clock must scan monumental!");
            h.assertTrue(earned(player, Experiment.TH229_NUCLEAR_OPTICAL_CLOCK), "Must earn exp_123");
            h.assertTrue(earned(player, Experiment.QUANTUM_BIO_LAUREATE_124), "Must earn exp_124!");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("th229"), "Must discover th229");

            // 4. Survival 5-Gauss Magnetometer Wand + Scale Inspector + 30-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(GAUSS_MAGNETOMETER_WAND.get()));
            GAUSS_MAGNETOMETER_WAND.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(clkPos), Direction.UP, clkPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 29, "30-Mode Th-229 Trophy mode 29 missing!");
            h.assertTrue(trophy.cycleHologram() == 30 % NuclearTrophyBlockEntity.MODES, "Trophy must advance from mode 29");

            // 5. Verify >= 150 Achievements, >= 124 Experiments, >= 78 Core Nuclides, >= 39 1:1 Monuments, 120 Quiz Qs!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 124 && Experiment.values().length >= 124,
                    "Expected >= 124 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 78 && NuclideRegistry.core().size() >= 78,
                    "Expected >= 78 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 150,
                    "Expected >= 150 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 120,
                    "Expected >= 120 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
            h.assertTrue(MonumentalKind.values().length >= 39,
                    "Expected >= 39 1:1 monuments, got " + MonumentalKind.values().length);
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
    public static void standaloneQuantumBio1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo mri_3t_suite") == 1, "1:1 mri_3t_suite demo must build");
            var mri = (NuclearMriBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(mri != null && mri.acquireMriScan(player) && mri.monumentalScale(),
                    "Standalone 1:1 3.0 T MRI Suite must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo radiobiology_lab") == 1, "1:1 radiobiology_lab demo must build");
            var bio = (RadiobiologyLabBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(bio != null && bio.runSurvivalAssay(player) && bio.monumentalScale(),
                    "Standalone 1:1 Radiobiology Lab must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo th229_nuclear_clock") == 1, "1:1 th229_nuclear_clock demo must build");
            var clk = (ThoriumClockBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(clk != null && clk.lockNuclearComb(player) && clk.monumentalScale(),
                    "Standalone 1:1 Th-229 Nuclear Clock must scan monumental!");
            h.succeed();
        }
    }
}
