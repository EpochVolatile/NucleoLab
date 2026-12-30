package com.nucleolab.gametest;

import com.nucleolab.museum.Archive;
import com.nucleolab.museum.Piece;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.*;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.ObservatoryMode;
import com.nucleolab.physics.nobel.SolarNeutrinoSimulator.RingChannel;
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
import static com.nucleolab.nobel.NobelContent.*;

/**
 * End-to-End 12.0.0 GameTest verifying:
 *  - /nucleolab nobel_hall (1:1 Bubble Chamber, 1:1 Super-K/SNO Vault, 1:1 19 m Pound–Rebka Gravity Tower)
 *  - Stage 14 Experiments (exp_85..exp_88 -> 88/88 total), 58/58 Core Nuclides (co57, bi209, ar39), 55/55 Achievements!
 *  - BlueprintScaleInspectorItem verifying full 1:1 scale & awarding ARCHITECT_SCALE_INSPECTOR!
 *  - Standalone /nucleolab demo bubble_chamber, super_k_tank & pound_rebka_tower!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class NobelHallGameTests {
    private NobelHallGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void nobelHallAllThreeMonumentsInspectorAndExp85To88(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 10);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "nobel_hall") == 0, "Obstructed nobel_hall must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "nobel_hall") == 1, "Clear nobel_hall must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 7x7x7 Superconducting Liquid-H2 Bubble Chamber (Exp 85)
            var bcPos = origin.offset(10, 1, 7);
            var bc = (BubbleChamberBlockEntity) level.getBlockEntity(bcPos);
            h.assertTrue(bc != null, "Bubble Chamber missing");
            bc.configure(BubbleEventKind.PAIR_PRODUCTION_EE, 27, true, 0.0);
            h.assertFalse(bc.triggerExpansion(player), "Zero B-field must fail charge identification");
            h.assertTrue(Archive.entry(player,Piece.BUBBLE)==null,"A failed identification produced a plate");
            bc.configure(BubbleEventKind.PAIR_PRODUCTION_EE, 27, true, 2.5);
            h.assertTrue(bc.triggerExpansion(player), "27 K / 2.5 T Pair Production must lock");
            h.assertTrue(bc.monumentalScale(), "1:1 7x7x7 Bubble Chamber must scan monumental!");
            bc.configure(BubbleEventKind.GARGAMELLE_NEUTRAL_CURRENT, 27, true, 2.5);
            h.assertTrue(bc.triggerExpansion(player), "Gargamelle Weak Neutral Current must lock");
            h.assertTrue(Archive.entry(player,Piece.BUBBLE).mode()==BubbleEventKind.PAIR_PRODUCTION_EE.ordinal(),
                    "A later expansion overwrote the first plate");
            h.assertTrue(earned(player, Experiment.BUBBLE_CHAMBER_TRACKS), "Must earn exp_85");

            // Test Survival BlueprintScaleInspectorItem on the verified 1:1 Bubble Chamber!
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(BLUEPRINT_SCALE_INSPECTOR.get()));
            var hit = new BlockHitResult(Vec3.atCenterOf(bcPos), Direction.UP, bcPos, false);
            BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
            var inspHolder = level.getServer().getAdvancements().get(NuclearAchievement.ARCHITECT_SCALE_INSPECTOR.advancementId());
            h.assertTrue(inspHolder != null && player.getAdvancements().getOrStartProgress(inspHolder).isDone(),
                    "Scale Inspector on 1:1 facility must award ARCHITECT_SCALE_INSPECTOR!");

            // 2. 1:1 Super-Kamiokande & SNO Heavy-Water Cherenkov Vault (Exp 86 + ar39)
            var sn = (SolarNeutrinoBlockEntity) level.getBlockEntity(origin.offset(0, 1, 6));
            h.assertTrue(sn != null, "Super-K/SNO Observatory missing");
            sn.configure(ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, false, 180);
            h.assertFalse(sn.observeCherenkov(player), "Surface muon flood must block Super-K");
            h.assertTrue(Archive.entry(player,Piece.MUON_NEUTRINO)==null,"Noisy record");
            sn.configure(ObservatoryMode.SUPER_KAMIOKANDE_H2O, RingChannel.MUON_SHARP_RING, true, 180);
            h.assertTrue(sn.observeCherenkov(player), "Super-K 180 deg upward oscillation must lock");
            h.assertTrue(sn.monumentalScale(), "1:1 Super-K Golden PMT Vault must scan monumental!");
            sn.configure(ObservatoryMode.SNO_HEAVY_WATER_D2O, RingChannel.SNO_NC_ALL_FLAVORS, true, 90);
            h.assertTrue(sn.observeCherenkov(player), "SNO D2O 100% Neutral Current must lock");
            h.assertTrue(Archive.entry(player,Piece.MUON_NEUTRINO).source().equals("water")
                    && Archive.entry(player,Piece.ELECTRON_NEUTRINO)==null,"Neutral current tagged one flavour");
            sn.configure(ObservatoryMode.SNO_HEAVY_WATER_D2O, RingChannel.SNO_CC_VE_ONLY, true, 90);
            h.assertTrue(sn.observeCherenkov(player) && Archive.entry(player,Piece.ELECTRON_NEUTRINO).source().equals("sno"),
                    "Missing SNO electron flavour");
            h.assertTrue(earned(player, Experiment.SUPER_K_AND_SNO), "Must earn exp_86");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ar39"), "Must discover ar39");

            // 3. 1:1 19-Meter Pound–Rebka Mössbauer Gravitational Redshift Tower (Exp 87 & 88 + co57 & bi209!)
            var mt = (MossbauerTowerBlockEntity) level.getBlockEntity(origin.offset(-10, 1, 8));
            h.assertTrue(mt != null, "Pound-Rebka Mössbauer Tower missing");
            mt.configure(false, 19, 0.62, false);
            h.assertFalse(mt.measureRedshift(player), "Free-atom gas recoil must destroy resonance!");
            mt.configure(true, 19, 0.0, false);
            h.assertFalse(mt.measureRedshift(player), "Uncompensated 0 um/s piezo must miss gravity dip");
            mt.configure(true, 19, 0.62, false);
            h.assertTrue(mt.measureRedshift(player), "19 m Solid-Lattice 0.62 um/s Pound-Rebka must prove GR!");
            h.assertTrue(mt.monumentalScale(), "1:1 19-Meter Pound-Rebka Tower must scan monumental!");
            h.assertTrue(earned(player, Experiment.POUND_REBKA_MOSSBAUER), "Must earn exp_87");
            h.assertTrue(earned(player, Experiment.NOBEL_HALL_MASTERY), "Must earn exp_88");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("co57"), "Must discover co57");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("bi209"), "Must discover bi209");

            // 4. Verify full unlock of all Achievements, Experiments, and Core Nuclides!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected all nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 55, "Expected >=55 achievements");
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
    public static void standaloneNobel1To1DemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo bubble_chamber") == 1, "demo bubble_chamber must build");
            var bc = (BubbleChamberBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(bc != null && bc.triggerExpansion(player) && bc.monumentalScale(), "1:1 bubble_chamber must scan");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo super_k_tank") == 1, "demo super_k_tank must build");
            var sn = (SolarNeutrinoBlockEntity) level.getBlockEntity(p2.offset(0, 1, 4));
            h.assertTrue(sn != null && sn.observeCherenkov(player) && sn.monumentalScale(), "1:1 super_k_tank must scan");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo pound_rebka_tower") == 1, "demo pound_rebka_tower must build");
            var mt = (MossbauerTowerBlockEntity) level.getBlockEntity(p3.offset(0, 1, 4));
            h.assertTrue(mt != null && mt.measureRedshift(player) && mt.monumentalScale(), "1:1 pound_rebka_tower must scan");
            h.succeed();
        }
    }
}
