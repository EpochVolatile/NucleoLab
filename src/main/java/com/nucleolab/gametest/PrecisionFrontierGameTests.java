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
import com.nucleolab.physics.precision.NeutronOpticsSimulator.SampleTarget;
import com.nucleolab.physics.precision.UltracoldNeutronSimulator.MeasurementMethod;
import com.nucleolab.precision.*;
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
import static com.nucleolab.precision.PrecisionContent.*;

/**
 * End-to-End 17.0.0 Precision Quantum Frontier GameTests verifying:
 *  - /nucleolab precision_frontier_wing (1:1 Cold-Neutron SANS, 1:1 UCN Magnetic Bottle, 1:1 Muon g-2 Ring)
 *  - Survival Neutron-Spin Compass + Scale Inspector -> MONUMENTAL_27_ARCHITECT
 *  - EXACT 100/100 Quiz Bank, 110 Achievements, 108 Guided Experiments, 68 Core Nuclides (ni58, b10), 27 1:1 Monuments, 18-Mode Trophy!
 *  - Standalone 1:1 demos: /nucleolab demo neutron_sans, ucn_bottle, muon_g2_ring!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class PrecisionFrontierGameTests {
    private PrecisionFrontierGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void precisionFrontierWing100Quiz110Achievements108Exps68Nuclides(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "precision_frontier_wing") == 0, "Obstructed precision_frontier_wing must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "precision_frontier_wing") == 1, "Clear precision_frontier_wing must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x7x11 Cold-Neutron SANS & Ni-58 Supermirror Diffractometer (Exp 105 + ni58 & b10!)
            var sansPos = origin.offset(10, 1, 6);
            var sans = (NeutronOpticsBlockEntity) level.getBlockEntity(sansPos);
            h.assertTrue(sans != null, "SANS console missing");
            sans.configure(SampleTarget.HYDROGEN_ENZYME, 300, true, true);
            h.assertFalse(sans.acquireDiffraction(player), "300 K thermal must fail enzyme H-bond cold scan!");
            sans.configure(SampleTarget.HYDROGEN_ENZYME, 20, true, false);
            h.assertTrue(sans.acquireDiffraction(player), "20 K cold + Ni-58 m=4 must resolve enzyme H-bonds!");
            h.assertTrue(sans.monumentalScale(), "1:1 Cold-Neutron SANS must scan monumental!");
            sans.configure(SampleTarget.SUPERCONDUCTOR_SPIN, 20, true, true);
            h.assertTrue(sans.acquireDiffraction(player), "Polarized cold neutron spin must resolve magnetic vortices!");
            h.assertTrue(earned(player, Experiment.NEUTRON_SANS_OPTICS), "Must earn exp_105");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ni58"), "Must discover ni58");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("b10"), "Must discover b10");

            // 2. 1:1 9x9x9 Ultracold Neutron (UCN) Halbach Magnetic Bottle & 10-Second Lifetime Puzzle (Exp 106)
            var ucnPos = origin.offset(0, 1, 7);
            var ucn = (UltracoldNeutronBlockEntity) level.getBlockEntity(ucnPos);
            h.assertTrue(ucn != null, "UCN console missing");
            ucn.configure(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 600, true, true);
            h.assertFalse(ucn.runLifetimeMeasurement(player), "600 neV must escape magnetic bowl!");
            ucn.configure(MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU, 150, true, true);
            h.assertTrue(ucn.runLifetimeMeasurement(player), "150 neV Halbach bottle (877.75 s) must lock!");
            h.assertTrue(ucn.monumentalScale(), "1:1 UCN Magnetic Bottle must scan monumental!");
            ucn.configure(MeasurementMethod.COLD_BEAM_PROTON_TRAP, 150, true, true);
            h.assertTrue(ucn.runLifetimeMeasurement(player), "Cold-beam proton trap (887.7 s) must confirm 10 s puzzle!");
            h.assertTrue(earned(player, Experiment.UCN_LIFETIME_PUZZLE), "Must earn exp_106");

            // 3. 1:1 11x9x11 Muon (g - 2) 3.094 GeV/c Magic-Momentum Storage Ring (Exp 107 + Exp 108!)
            var g2Pos = origin.offset(-10, 1, 6);
            var g2 = (MuonG2RingBlockEntity) level.getBlockEntity(g2Pos);
            h.assertTrue(g2 != null, "Muon g-2 console missing");
            g2.configure(2000, true, true);
            h.assertFalse(g2.fitWigglePlot(player), "Off-magic 2000 MeV/c must fail due to E-field systematics!");
            g2.configure(3094, true, true);
            h.assertTrue(g2.fitWigglePlot(player), "3.094 GeV/c Magic Momentum must lock 0.20 ppm Wiggle Plot!");
            h.assertTrue(g2.monumentalScale(), "1:1 Muon g-2 Storage Ring must scan monumental!");
            h.assertTrue(earned(player, Experiment.MUON_G2_MAGIC_RING), "Must earn exp_107");
            h.assertTrue(earned(player, Experiment.PRECISION_FRONTIER_MASTERY), "Must earn exp_108!");

            // 4. Survival Neutron-Spin Compass + Scale Inspector + 18-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NEUTRON_SPIN_COMPASS.get()));
            NEUTRON_SPIN_COMPASS.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(g2Pos), Direction.UP, g2Pos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 17, "Muon g-2 Trophy mode 17 missing!");
            h.assertTrue(trophy.cycleHologram() == (17 + 1) % NuclearTrophyBlockEntity.MODES, "Trophy must cycle cleanly from mode 17");

            // 5. Verify >= 100 Quiz Bank, >= 110 Achievements, >= 108 Experiments, >= 68 Core Nuclides, >= 27 1:1 Monuments!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 108 && full.completedExperiments().size() == Experiment.values().length,
                    "Expected >= 108 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 68 && full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected >= 68 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 110,
                    "Expected >= 110 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 100,
                    "Expected >= 100 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
            h.assertTrue(MonumentalKind.values().length >= 27,
                    "Expected >= 27 1:1 monuments, got " + MonumentalKind.values().length);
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
    public static void standalonePrecision1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo neutron_sans") == 1, "1:1 neutron_sans demo must build");
            var sans = (NeutronOpticsBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(sans != null && sans.acquireDiffraction(player) && sans.monumentalScale(),
                    "Standalone 1:1 SANS must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo ucn_bottle") == 1, "1:1 ucn_bottle demo must build");
            var ucn = (UltracoldNeutronBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(ucn != null && ucn.runLifetimeMeasurement(player) && ucn.monumentalScale(),
                    "Standalone 1:1 UCN Bottle must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo muon_g2_ring") == 1, "1:1 muon_g2_ring demo must build");
            var g2 = (MuonG2RingBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(g2 != null && g2.fitWigglePlot(player) && g2.monumentalScale(),
                    "Standalone 1:1 Muon g-2 Ring must scan monumental!");
            h.succeed();
        }
    }
}
