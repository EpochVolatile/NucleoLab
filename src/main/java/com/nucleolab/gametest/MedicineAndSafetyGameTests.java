package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.guide.NuclearAchievement;
import com.nucleolab.medicine.*;
import com.nucleolab.physics.medicine.EmergencyDrillSimulator;
import com.nucleolab.physics.medicine.NeutronCrossSectionSimulator.TargetIsotope;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.ImagingModality;
import com.nucleolab.physics.medicine.PetSpectTomographSimulator.PetCrystal;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.medicine.MedicineContent.*;

/**
 * End-to-End 11.0.0 GameTest verifying:
 *  - /nucleolab nuclear_medicine_center (1:1 7x5x9 Clinical PET/CT Suite, SPECT Bay, Cross-Section Lab, Emergency Drill Simulator)
 *  - Stage 13 Experiments (exp_81..exp_84 -> 84/84 total) & 55/55 Core Nuclides (ac225, gd155, be10)
 *  - 45/45 Visible Vanilla Achievements on L key (including ZERO_ERROR_EOP_COMMANDER & GRAND_LAUREATE_84!)
 *  - Standalone /nucleolab demo pet_ct_suite 1:1 structural scanning & client-sync NBT round-trip!
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class MedicineAndSafetyGameTests {
    private MedicineAndSafetyGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void nuclearMedicineCenterCrossSectionDrillsAndExp81To84(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f); // SOUTH: at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            var obs = origin.offset(0, 1, 8);
            level.setBlockAndUpdate(obs, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "nuclear_medicine_center") == 0, "Obstructed nuclear_medicine_center must abort");
            level.setBlockAndUpdate(obs, Blocks.AIR.defaultBlockState());

            h.assertTrue(run(player, "nuclear_medicine_center") == 1, "Clear nuclear_medicine_center must build");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(), "Zero free discoveries");

            // 1. 1:1 7x5x9 Clinical TOF PET/CT Suite + SPECT Gamma Camera (Exp 81)
            var pet = (PetCtScannerBlockEntity) level.getBlockEntity(origin.offset(8, 1, 7));
            var spect = (PetCtScannerBlockEntity) level.getBlockEntity(origin.offset(8, 1, 5));
            h.assertTrue(pet != null && spect != null, "PET/CT and SPECT consoles missing");

            pet.configure(ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, false, true, 4.5);
            h.assertFalse(pet.runScan(player), "PET/CT without CT attenuation μ-map must fail qualification");
            pet.configure(ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, true, 25.0);
            h.assertFalse(pet.runScan(player), "PET/CT with 25 ns random-flooded window must fail");
            pet.configure(ImagingModality.TOF_PET_CT, PetCrystal.LYSO_CE_TOF, true, true, 4.5);
            h.assertTrue(pet.runScan(player), "1:1 LYSO 220 ps TOF PET/CT must pass");
            h.assertTrue(pet.monumentalScale(), "1:1 7x5x9 Clinical PET/CT Suite must be detected by MonumentalScanner!");

            spect.configure(ImagingModality.SPECT_GAMMA_CAMERA, PetCrystal.LYSO_CE_TOF, true, false, 4.5);
            h.assertFalse(spect.runScan(player), "SPECT without lead collimator must wash out!");
            spect.configure(ImagingModality.SPECT_GAMMA_CAMERA, PetCrystal.LYSO_CE_TOF, true, true, 4.5);
            h.assertTrue(spect.runScan(player), "Collimated SPECT Tc-99m scan must succeed");
            h.assertTrue(earned(player, Experiment.PET_CT_AND_SPECT), "Must earn exp_81");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("ac225"), "Must discover ac225");

            // 2. Neutron Cross-Section & Breit-Wigner Doppler Broadening Lab (Exp 82 + gd155 & be10!)
            var xs1 = (NeutronCrossSectionBlockEntity) level.getBlockEntity(origin.offset(0, 1, 8));
            var xs2 = (NeutronCrossSectionBlockEntity) level.getBlockEntity(origin.offset(0, 1, 12));
            h.assertTrue(xs1 != null && xs2 != null, "Cross-Section benches missing");
            xs1.configure(TargetIsotope.U238_CAPTURE, 1200, 1);
            h.assertTrue(xs1.measureSpectrum(player), "U-238 1200 K Doppler broadening must succeed");
            xs2.configure(TargetIsotope.XE135_POISON, 600, 0);
            h.assertTrue(xs2.measureSpectrum(player), "Xe-135 thermal resonance must measure");
            h.assertTrue(earned(player, Experiment.NEUTRON_CROSS_SECTION_DOPPLER), "Must earn exp_82");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("gd155"), "Must discover gd155");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).discoveredNuclides().contains("be10"), "Must discover be10");

            // 3. Control Room Emergency Operating Procedure (EOP) Drill Simulator (All 6/6 -> SRO Badge + Commander!)
            var drill = (EmergencyDrillBlockEntity) level.getBlockEntity(origin.offset(-8, 1, 8));
            h.assertTrue(drill != null, "Emergency Drill console missing");
            int xpBefore = player.totalExperience;
            var sc0 = EmergencyDrillSimulator.byIndex(drill.scenarioIndex());
            h.assertFalse(drill.executeAction(player, (sc0.correctActionIndex() + 1) % 4), "Unsafe action must fail");
            for (int i = 0; i < 6; i++) {
                var sc = EmergencyDrillSimulator.byIndex(drill.scenarioIndex());
                h.assertTrue(drill.executeAction(player, sc.correctActionIndex()), "Safe EOP action must pass");
            }
            h.assertTrue(player.totalExperience > xpBefore, "Emergency drills must award XP");
            h.assertTrue(drill.inventory().getStackInSlot(0).is(OPERATOR_LICENSE_BADGE.get()), "4+ drills must issue SRO License Badge!");
            h.assertTrue(earned(player, Experiment.CONTROL_ROOM_EMERGENCY_DRILLS), "Must earn exp_83");
            h.assertTrue(earned(player, Experiment.CLINICAL_AND_SRO_MASTERY), "Must earn exp_84");

            // Verify ZERO_ERROR_EOP_COMMANDER challenge was earned!
            var cmdHolder = level.getServer().getAdvancements().get(NuclearAchievement.ZERO_ERROR_EOP_COMMANDER.advancementId());
            h.assertTrue(cmdHolder != null && player.getAdvancements().getOrStartProgress(cmdHolder).isDone(),
                    "6/6 EOP drills must award ZERO_ERROR_EOP_COMMANDER achievement!");

            // 4. Verify 45/45 Achievements, 84/84 Experiments, 55/55 Core Nuclides!
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length, "Expected all experiments, got " + full.completedExperiments().size());
            h.assertTrue(full.discoveredNuclides().size() == com.nucleolab.physics.nuclide.NuclideRegistry.core().size(), "Expected all nuclides, got " + full.discoveredNuclides().size());
            h.assertTrue(NuclearAchievement.values().length >= 45, "Expected >=45 achievements");
            for (var ach : NuclearAchievement.values()) {
                var holder = level.getServer().getAdvancements().get(ach.advancementId());
                h.assertTrue(holder != null && player.getAdvancements().getOrStartProgress(holder).isDone(),
                        "Achievement missing or not unlocked: " + ach.id);
            }
            GuideProgress.setAll(player, false);
            h.succeed();
        }
    }

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void standalonePetCtSuiteDemoAndClientSyncVerified(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(12, 1, 4));
        try (var player = new LabTestPlayer(level)) {
            player.setYRot(0f);
            player.setPos(Vec3.atBottomCenterOf(origin));
            h.assertTrue(run(player, "demo pet_ct_suite") == 1, "1:1 pet_ct_suite demo must build");
            var pet = (PetCtScannerBlockEntity) level.getBlockEntity(origin.offset(0, 1, 3));
            h.assertTrue(pet != null && pet.runScan(player), "1:1 PET/CT suite must pass scan");
            h.assertTrue(pet.monumentalScale(), "1:1 PET/CT suite must scan monumental!");
            var tag = pet.getUpdateTag(level.registryAccess());
            pet.handleUpdateTag(tag, level.registryAccess());
            h.assertTrue(pet.monumentalScale() && pet.visualScanning(), "Client sync must preserve PET/CT visual state");
            h.succeed();
        }
    }
}
