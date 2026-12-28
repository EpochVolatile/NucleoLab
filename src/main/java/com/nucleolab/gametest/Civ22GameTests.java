package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.civ22.*;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.frontier.NuclearTrophyBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.civ22.AneutronicFrcSimulator.AneutronicFuel;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.IsotopeRoute;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.CogenMode;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

/**
 * 22.0.0 Nuclear Civilization & Extreme Frontier Pavilion GameTests:
 *  - Builds the real 31x11x17 /nucleolab civilization_pavilion on megaplant, exercises all 3 1:1 consoles,
 *    verifies failsafe trips + success paths, WHO Tritium Water Tester, 33-Mode Trophy wrap (32 -> 0),
 *    EXACT 160 Achievements, 128 Experiments (24 Stages), 80 Core Nuclides, 42 True 1:1 Monuments,
 *    ALL 23 /nucleolab campus commands, and all 3 standalone 1:1 /nucleolab demo builds!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class Civ22GameTests {
    private Civ22GameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void civilizationPavilionAndExactMilestonesEndToEnd(GameTestHelper h) {
        var level = h.getLevel();
        var server = level.getServer();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(origin));
            player.setYRot(0f); // Facing SOUTH (+Z), right = WEST (-X)!

            h.assertTrue(run(player, "civilization_pavilion") == 1, "/nucleolab civilization_pavilion must build cleanly");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().isEmpty(),
                    "Building civilization_pavilion must grant ZERO free discoveries!");

            // 1. Left Wing (rx=-10 -> +10 X, rz=6 -> +6 Z): 1:1 Heavy-Water Girdler-Sulfide Tower
            var d2oPos = origin.offset(10, 1, 6);
            var d2o = (HeavyWaterTowerBlockEntity) level.getBlockEntity(d2oPos);
            h.assertTrue(d2o != null, "HeavyWaterTowerBlockEntity missing at " + d2oPos);
            d2o.configure(IsotopeRoute.GIRDLER_SULFIDE, true, true, false, true);
            h.assertFalse(d2o.runSeparationBatch(player), "Open H2S containment must trip failsafe!");
            d2o.configure(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, true);
            h.assertTrue(d2o.runSeparationBatch(player), "Full 1:1 Girdler-Sulfide D2O must succeed!");
            h.assertTrue(d2o.monumentalScale(), "Heavy-Water Tower must recognize 1:1 monumental scale!");
            h.assertTrue(BlueprintScaleInspectorItem.kindFor(d2o) == MonumentalKind.HEAVY_WATER_TOWER_1TO1, "Inspector D2O");

            // 2. Center Wing (rx=0, rz=7): 1:1 Aneutronic D-He3 / p-B11 FRC Direct Converter
            var frcPos = origin.offset(0, 1, 7);
            var frc = (AneutronicFrcBlockEntity) level.getBlockEntity(frcPos);
            h.assertTrue(frc != null, "AneutronicFrcBlockEntity missing at " + frcPos);
            frc.configure(AneutronicFuel.P_B11_FRC, true, true, false);
            h.assertFalse(frc.fireFrcPulse(player), "p-B11 without Ti >> Te must hit Bremsstrahlung wall!");
            frc.configure(AneutronicFuel.D_HE3_FRC, true, true, true);
            h.assertTrue(frc.fireFrcPulse(player), "D-He3 direct conversion must succeed!");
            h.assertTrue(frc.monumentalScale(), "Aneutronic FRC must recognize 1:1 monumental scale!");
            frc.configure(AneutronicFuel.P_B11_FRC, true, true, true);
            h.assertTrue(frc.fireFrcPulse(player), "p-B11 hot-ion aneutronic pulse must succeed!");
            h.assertTrue(BlueprintScaleInspectorItem.kindFor(frc) == MonumentalKind.ANEUTRONIC_FRC_1TO1, "Inspector FRC");

            // 3. Right Wing (rx=+10 -> -10 X, rz=6): 1:1 Nuclear Desalination & District-Heating CHP Plant
            var chpPos = origin.offset(-10, 1, 6);
            var chp = (NuclearCogenerationBlockEntity) level.getBlockEntity(chpPos);
            h.assertTrue(chp != null, "NuclearCogenerationBlockEntity missing at " + chpPos);
            chp.configure(CogenMode.DISTRICT_HEAT_AND_DESAL, true, false, true);
            h.assertFalse(chp.dispatchMunicipalDelivery(player), "Pressure reversal must block municipal supply!");
            chp.configure(CogenMode.MED_DESALINATION, true, true, true);
            h.assertTrue(chp.dispatchMunicipalDelivery(player), "MED Desalination with 3-loop barrier must succeed!");
            h.assertTrue(chp.monumentalScale(), "Nuclear Desalination CHP must recognize 1:1 monumental scale!");
            chp.configure(CogenMode.DISTRICT_HEAT_AND_DESAL, true, true, true);
            h.assertTrue(chp.dispatchMunicipalDelivery(player), "City CHP + MED Desalination must succeed!");
            h.assertTrue(BlueprintScaleInspectorItem.kindFor(chp) == MonumentalKind.NUCLEAR_DESALINATION_1TO1, "Inspector CHP");

            // 4. Center Barrel + Survival WHO Tritium Water Quality Tester + Blueprint Inspector + 33-Mode Trophy!
            var barrel = (BarrelBlockEntity) level.getBlockEntity(origin.offset(2, 1, 5));
            h.assertTrue(barrel != null && barrel.getItem(0).is(Civ22Content.TRITIUM_WATER_TESTER.get()),
                    "Center barrel must hold Tritium Water Quality Tester!");
            player.setPos(Vec3.atBottomCenterOf(chpPos));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Civ22Content.TRITIUM_WATER_TESTER.get()));
            Civ22Content.TRITIUM_WATER_TESTER.get().use(level, player, InteractionHand.MAIN_HAND);

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()));
            var scaleHit = new BlockHitResult(Vec3.atCenterOf(chpPos), Direction.UP, chpPos, false);
            NobelContent.BLUEPRINT_SCALE_INSPECTOR.get().useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, scaleHit));

            var trophy = (NuclearTrophyBlockEntity) level.getBlockEntity(origin.offset(-2, 2, 5));
            h.assertTrue(trophy != null && trophy.hologramMode() == 32, "33-Mode Nuclear CHP Trophy mode 32 missing!");
            h.assertTrue(trophy.cycleHologram() == 0, "33-mode trophy must wrap 32 -> 0!");

            // 5. Verify Stage 24 Progression!
            var data = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(data.discoveredNuclides().contains("h2"), "H-2 Deuterium must be discovered!");
            h.assertTrue(data.discoveredNuclides().contains("he3"), "He-3 must be discovered!");
            h.assertTrue(data.completed(Experiment.HEAVY_WATER_GIRDLER_SULFIDE), "Exp 125 must complete!");
            h.assertTrue(data.completed(Experiment.ANEUTRONIC_FRC_DIRECT_POWER), "Exp 126 must complete!");
            h.assertTrue(data.completed(Experiment.NUCLEAR_DESALINATION_CHP), "Exp 127 must complete!");
            h.assertTrue(data.completed(Experiment.NUCLEAR_CIVILIZATION_CROWN_128), "Exp 128 must complete!");

            // 6. Verify EXACT 160 Achievements, 128 Experiments (24 Stages), 80 Core Nuclides, 42 Monuments, 23 Campuses!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == 128 && Experiment.values().length == 128,
                    "Expected EXACT 128 experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == 80 && NuclideRegistry.core().size() == 80,
                    "Expected EXACT 80 core nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length == 160,
                    "Expected EXACT 160 achievements, got " + NuclearAchievement.values().length);
            h.assertTrue(MonumentalKind.values().length == 42,
                    "Expected EXACT 42 1:1 monuments, got " + MonumentalKind.values().length);
            h.assertTrue(com.nucleolab.physics.frontier.NuclearQuizBank.QUESTIONS.size() == 130,
                    "Expected EXACT 130 bilingual quiz questions, got " + com.nucleolab.physics.frontier.NuclearQuizBank.QUESTIONS.size());
            for (var ach : NuclearAchievement.values()) {
                var holder = server.getAdvancements().get(ach.advancementId());
                h.assertTrue(holder != null && player.getAdvancements().getOrStartProgress(holder).isDone(),
                        "Achievement missing or not unlocked: " + ach.id);
            }

            // Audit ALL 23 /nucleolab campus commands & ALL 42 MonumentalScanner branches!
            var root = server.getCommands().getDispatcher().getRoot().getChild("nucleolab");
            h.assertTrue(root != null, "/nucleolab command root missing!");
            for (String c : new String[]{
                    "classroom", "gif_park", "fusion_park", "detector_park", "ic_campus",
                    "advanced_lab", "metrology_institute", "accelerator_isotope_center", "megascience_park",
                    "nuclear_city", "frontier_spaceport", "nuclear_medicine_center", "nobel_hall",
                    "quantum_nuclear_lab", "applied_nuclear_park", "centennial_pavilion",
                    "nuclear_history_museum", "precision_frontier_wing", "cosmos_antimatter_dome",
                    "engineering_frontier_hall", "grand_20_sanctuary", "quantum_bio_wing", "civilization_pavilion"}) {
                h.assertTrue(root.getChild(c) != null, "Missing /nucleolab " + c + " campus command!");
            }
            for (var kind : MonumentalKind.values()) {
                var scan = MonumentalScanner.scan(level, origin, kind);
                h.assertTrue(scan != null && scan.kind() == kind, "Scanner failed for " + kind);
            }
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void standaloneCiv22OneToOneDemosBuildAndScanLive(GameTestHelper h) {
        var level = h.getLevel();
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);

            var p1 = h.absolutePos(new BlockPos(8, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p1));
            h.assertTrue(run(player, "demo heavy_water_tower") == 1, "1:1 heavy_water_tower demo must build");
            var d2o = (HeavyWaterTowerBlockEntity) level.getBlockEntity(p1.offset(0, 1, 3));
            h.assertTrue(d2o != null && d2o.runSeparationBatch(player) && d2o.monumentalScale(),
                    "Standalone 1:1 heavy_water_tower must run and recognize 1:1 scale!");

            var p2 = h.absolutePos(new BlockPos(23, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p2));
            h.assertTrue(run(player, "demo aneutronic_frc") == 1, "1:1 aneutronic_frc demo must build");
            var frc = (AneutronicFrcBlockEntity) level.getBlockEntity(p2.offset(0, 1, 3));
            h.assertTrue(frc != null && frc.fireFrcPulse(player) && frc.monumentalScale(),
                    "Standalone 1:1 aneutronic_frc must run and recognize 1:1 scale!");

            var p3 = h.absolutePos(new BlockPos(38, 1, 3));
            player.setPos(Vec3.atBottomCenterOf(p3));
            h.assertTrue(run(player, "demo nuclear_desalination") == 1, "1:1 nuclear_desalination demo must build");
            var chp = (NuclearCogenerationBlockEntity) level.getBlockEntity(p3.offset(0, 1, 3));
            h.assertTrue(chp != null && chp.dispatchMunicipalDelivery(player) && chp.monumentalScale(),
                    "Standalone 1:1 nuclear_desalination must run and recognize 1:1 scale!");

            h.succeed();
        }
    }
}
