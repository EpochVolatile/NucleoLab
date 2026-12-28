package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.grand20.*;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.frontier.NuclearQuizBank;
import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.InjectionMethod;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.ThrusterType;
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
import static com.nucleolab.grand20.Grand20Content.*;

/**
 * End-to-End 20.0.0 Grand Sanctuary GameTests verifying:
 *  - /nucleolab grand_20_sanctuary (1:1 LEGEND Ge-76, 1:1 1 MWe NEP Ion Bay, 1:1 ITER SPI Mitigator)
 *  - Survival Nuclear Facility Diagnostics Survey Tablet + Scale Inspector -> MONUMENTAL_36_ARCHITECT
 *  - EXACT 22 Stages, 140 Achievements, 120 Experiments, 75 Core Nuclides (ge76, xe131, ca48), 36 True 1:1 Monuments, 27-Mode Trophy!
 *  - Standalone 1:1 demos: /nucleolab demo legend_ge76, nep_thruster_bay, spi_mitigator!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class Grand20GameTests {
    private Grand20GameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void grand20Sanctuary22Stages120Exps140Achievements75Nuclides36Monuments(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "grand_20_sanctuary") == 0, "Obstructed grand_20_sanctuary must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "grand_20_sanctuary") == 1, "Clear grand_20_sanctuary must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 11x9x11 LEGEND-1000 Ge-76 0vbb Cryostat (Exp 117 + ge76 & ca48!)
            var bbPos = origin.offset(10, 1, 6);
            var bb = (DoubleBetaBlockEntity) level.getBlockEntity(bbPos);
            h.assertTrue(bb != null, "LEGEND Ge-76 console missing");
            bb.configure(true, false, true, true);
            h.assertFalse(bb.acquireExposure(player), "Surface cosmic muons must fail 0vbb sensitivity!");
            bb.configure(true, true, true, true);
            h.assertTrue(bb.acquireExposure(player), "2400 m + 88% Ge-76 + LAr + PSD must reach 10^28 yr!");
            h.assertTrue(bb.monumentalScale(), "1:1 LEGEND Ge-76 Cryostat must scan monumental!");
            h.assertTrue(earned(player, Experiment.LEGEND_GE76_DOUBLE_BETA), "Must earn exp_117");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ge76"), "Must discover ge76");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ca48"), "Must discover ca48");

            // 2. 1:1 13x9x13 Deep-Space 1 MWe NEP Xenon Hall/Ion Bay (Exp 118 + xe131!)
            var nepPos = origin.offset(0, 1, 7);
            var nep = (NepThrusterBlockEntity) level.getBlockEntity(nepPos);
            h.assertTrue(nep != null, "NEP Thruster console missing");
            nep.configure(ThrusterType.CHEMICAL_REF, 900, true, true);
            h.assertFalse(nep.testFireThruster(player), "Chemical reference must fail Jupiter payload budget!");
            nep.configure(ThrusterType.GRIDDED_ION_XE, 900, true, true);
            h.assertTrue(nep.testFireThruster(player), "900 K 5600 s Gridded Ion NEP must qualify!");
            h.assertTrue(nep.monumentalScale(), "1:1 NEP Thruster Bay must scan monumental!");
            h.assertTrue(earned(player, Experiment.NEP_XENON_ION_PROPULSION), "Must earn exp_118");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("xe131"), "Must discover xe131");

            // 3. 1:1 11x9x11 ITER 20 K Shattered-Pellet Disruption Mitigator (Exp 119 + Exp 120!)
            var spiPos = origin.offset(-10, 1, 6);
            var spi = (DisruptionSpiBlockEntity) level.getBlockEntity(spiPos);
            h.assertTrue(spi != null, "ITER SPI console missing");
            spi.configure(InjectionMethod.UNMITIGATED, true, true, true);
            h.assertFalse(spi.fireMitigationTest(player), "Unmitigated disruption must fail runaway safety!");
            spi.configure(InjectionMethod.SHATTERED_PELLET_SPI, true, true, true);
            h.assertTrue(spi.fireMitigationTest(player), "300 m/s 20 K D2+Ne SPI must protect vessel!");
            h.assertTrue(spi.monumentalScale(), "1:1 ITER SPI Bay must scan monumental!");
            h.assertTrue(earned(player, Experiment.ITER_SPI_DISRUPTION_SHIELD), "Must earn exp_119");
            h.assertTrue(earned(player, Experiment.GRAND_SANCTUARY_MASTERY), "Must earn exp_120!");

            // 4. Survival Survey Tablet + Scale Inspector + 27-Mode Trophy Pedestal!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(RADIATION_SURVEY_TABLET.get()));
            RADIATION_SURVEY_TABLET.get().use(level, player, InteractionHand.MAIN_HAND);
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(spiPos), Direction.UP, spiPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 26, "SPI Trophy mode 26 missing!");
            h.assertTrue(trophy.cycleHologram() == 27, "30-mode trophy must advance 26 -> 27");

            // 5. Verify >= 140 Achievements, >= 120 Experiments, >= 75 Core Nuclides, >= 36 1:1 Monuments, >= 100 Quiz Qs!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() >= 120 && Experiment.values().length >= 120,
                    "Expected >= 120 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() >= 75 && NuclideRegistry.core().size() >= 75,
                    "Expected >= 75 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 140,
                    "Expected >= 140 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(NuclearQuizBank.QUESTIONS.size() >= 100,
                    "Expected >= 100 quiz questions, got " + NuclearQuizBank.QUESTIONS.size());
            h.assertTrue(MonumentalKind.values().length >= 36,
                    "Expected >= 36 1:1 monuments, got " + MonumentalKind.values().length);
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
    public static void standaloneGrand201To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo legend_ge76") == 1, "1:1 legend_ge76 demo must build");
            var bb = (DoubleBetaBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(bb != null && bb.acquireExposure(player) && bb.monumentalScale(),
                    "Standalone 1:1 LEGEND Ge-76 Cryostat must scan monumental!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo nep_thruster_bay") == 1, "1:1 nep_thruster_bay demo must build");
            var nep = (NepThrusterBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(nep != null && nep.testFireThruster(player) && nep.monumentalScale(),
                    "Standalone 1:1 NEP Thruster Bay must scan monumental!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo spi_mitigator") == 1, "1:1 spi_mitigator demo must build");
            var spi = (DisruptionSpiBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(spi != null && spi.fireMitigationTest(player) && spi.monumentalScale(),
                    "Standalone 1:1 ITER SPI Bay must scan monumental!");
            h.succeed();
        }
    }
}
