package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * WP-27 end-to-end GameTests exercising all 8 walkable 1:1 MCF demo commands,
 * zero free progress on placement, real player menu inspection earning Stage 5 experiments (28-30),
 * Tab 7 Fusion Atlas recording, unlock_all, and reset.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class FusionPart1EndToEndGameTests {
    private FusionPart1EndToEndGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void iterAndSparcDemosEarnExp28AndFusionAtlas(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            placeAndInspect(h, player, new BlockPos(12, 1, 4), "iter_tokamak", FusionArchetype.TOKAMAK_SUPERCONDUCTING);
            h.assertFalse(earned(player, Experiment.GRAND_TOKAMAK),
                    "Exp 28 requires comparing Superconducting Tokamak with HTS SPARC or Copper J-TEXT");

            placeAndInspect(h, player, new BlockPos(34, 1, 4), "sparc_tokamak", FusionArchetype.TOKAMAK_HTS_COMPACT);
            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(earned(player, Experiment.GRAND_TOKAMAK), "Expected exp_28_grand_tokamak completed");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.TOKAMAK_SUPERCONDUCTING.id), "Missing ITER in Fusion Atlas");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.TOKAMAK_HTS_COMPACT.id), "Missing SPARC in Fusion Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void eastAndJtextDemosWorkCleanly(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var eastCtrl = placeAndInspect(h, player, new BlockPos(12, 1, 4), "east_tokamak", FusionArchetype.TOKAMAK_SUPERCONDUCTING);
            h.assertTrue(eastCtrl.state().pulseElapsedSeconds() >= 1000.0, "EAST demo should showcase >1000 s H-mode pulse");
            h.assertTrue(eastCtrl.state().hMode(), "EAST demo must run in H-mode");

            var jtextCtrl = placeAndInspect(h, player, new BlockPos(34, 1, 4), "jtext_tokamak", FusionArchetype.TOKAMAK_COPPER);
            h.assertTrue(jtextCtrl.spec().cryoSatisfied(), "J-TEXT demo runs without cryogenics");
            h.assertTrue(earned(player, Experiment.GRAND_TOKAMAK),
                    "EAST + J-TEXT should also complete exp_28_grand_tokamak");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void stellaratorAndSphericalDemosEarnExp29(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var w7x = placeAndInspect(h, player, new BlockPos(12, 1, 4), "stellarator_w7x", FusionArchetype.STELLARATOR);
            h.assertTrue(w7x.state().plasmaCurrentMA() == 0.0, "W7-X Stellarator carries zero plasma current");

            var st = placeAndInspect(h, player, new BlockPos(34, 1, 4), "spherical_tokamak", FusionArchetype.SPHERICAL_TOKAMAK);
            h.assertTrue(st.state().betaPercent() > 14.0, "Spherical Tokamak demo must showcase high beta > 14%");

            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(earned(player, Experiment.STELLARATOR_AND_ST), "Expected exp_29_stellarator_and_st completed");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.STELLARATOR.id), "Missing Stellarator in Atlas");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.SPHERICAL_TOKAMAK.id), "Missing ST in Atlas");
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void rfpMirrorDemosEarnExp30AndUnlockResetWork(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var rfp = placeAndInspect(h, player, new BlockPos(12, 1, 4), "rfp_ktx", FusionArchetype.REVERSED_FIELD_PINCH);
            h.assertTrue(rfp.state().fieldReversalF() < 0.0, "RFP KTX demo must show edge field reversal F < 0");

            var mirror = placeAndInspect(h, player, new BlockPos(34, 1, 4), "magnetic_mirror", FusionArchetype.MAGNETIC_MIRROR);
            h.assertTrue(mirror.state().lossConeFraction() > 0.0, "Magnetic Mirror demo must report loss cone");

            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(earned(player, Experiment.RFP_AND_MIRROR), "Expected exp_30_rfp_and_mirror completed");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.REVERSED_FIELD_PINCH.id), "Missing RFP in Atlas");
            h.assertTrue(data.fusionArchetypes().contains(FusionArchetype.MAGNETIC_MIRROR.id), "Missing Mirror in Atlas");

            // Verify /nucleolab discovery unlock_all & reset include all 10/10 Fusion Atlas entries + 30/30 experiments
            GuideProgress.setAll(player, true);
            var unlocked = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(unlocked.fusionArchetypes().size() == 10,
                    "Expected 10/10 Fusion Atlas archetypes unlocked, got " + unlocked.fusionArchetypes().size());
            h.assertTrue(unlocked.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + unlocked.completedExperiments().size());

            GuideProgress.setAll(player, false);
            var cleared = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(cleared.fusionArchetypes().isEmpty(), "Reset must clear Fusion Atlas");
            h.assertTrue(cleared.completedExperiments().isEmpty(), "Reset must clear experiments");
            h.succeed();
        }
    }

    private static FusionFacilityControllerBlockEntity placeAndInspect(
            GameTestHelper h, LabTestPlayer player, BlockPos relOrigin, String demoName, FusionArchetype expected) {
        var origin = h.absolutePos(relOrigin);
        player.setYRot(0f); // Facing SOUTH (+Z)
        player.setPos(Vec3.atBottomCenterOf(origin));
        var before = player.getData(GuideContent.DISCOVERY).fusionArchetypes().size();

        h.assertTrue(run(player, "demo " + demoName) == 1, "Demo command failed: " + demoName);
        h.assertTrue(player.getData(GuideContent.DISCOVERY).fusionArchetypes().size() == before,
                "Demo placement must grant zero free progress: " + demoName);

        BlockPos ctrlPos = origin.offset(0, 1, 5);
        var be = h.getLevel().getBlockEntity(ctrlPos);
        h.assertTrue(be instanceof FusionFacilityControllerBlockEntity,
                "Missing controller at " + ctrlPos + " for " + demoName);
        var ctrl = (FusionFacilityControllerBlockEntity) be;
        h.assertTrue(ctrl.spec().archetype() == expected,
                "Expected " + expected + " for " + demoName + ", got " + ctrl.spec().archetype());
        // Walk up to the console and inspect it natively via MachineMenu
        player.setPos(Vec3.atBottomCenterOf(ctrlPos.north(2).below()));
        player.inspect(ctrl);
        return ctrl;
    }
}
