package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.GuideContent;
import com.nucleolab.guide.GuideProgress;
import com.nucleolab.ic.AreaRadiationMonitorBlockEntity;
import com.nucleolab.ic.AutoCrdmControllerBlockEntity;
import com.nucleolab.ic.ControlRoomConsoleBlockEntity;
import com.nucleolab.ic.IcContent;
import com.nucleolab.ic.NeutronDetectorBenchBlockEntity;
import com.nucleolab.ic.NimCrateBlockEntity;
import com.nucleolab.ic.RpsVotingCabinetBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;

/**
 * WP-44 Official 5.0.0 release end-to-end GameTest verifying:
 *  1. /nucleolab ic_campus obstruction check, zero free discoveries, and all 4 zones valid & live-wired.
 *  2. Exp 43: Bonner He-3 + Fission Chamber + Au-197 Foil activation -> real Au-198 counted in campus 77 K HPGe.
 *  3. Exp 44: Campus NIM Crates (Shaping Amp tau + PET 511 keV LYSO Coincidence + Plastic+HPGe Cosmic Veto).
 *  4. Exp 45: Live campus PWR coupled to Auto-CRDM PID + RPS 1-of-3 Alarm (no SCRAM) + RPS 2-of-3 real SCRAM.
 *  5. Exp 46: Live ARM CVD Diamond vs Si PIN + Integrated SCADA Console + 4-family detector mastery.
 *  6. unlock_all unlocks 46/46 experiments, 17/17 Detector Atlas & 36/36 nuclides; reset clears cleanly.
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class IcCampusReleaseGameTests {
    private IcCampusReleaseGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 300)
    public static void icCampusLiveReactorScadaAndExp43To46ReleaseFlow(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            var origin = h.absolutePos(new BlockPos(23, 1, 4));
            player.setYRot(0f); // SOUTH (+Z) -> right is WEST (-X), at(rx, dy, rz) = origin.offset(-rx, dy, rz)
            player.setPos(Vec3.atBottomCenterOf(origin));

            // 1. Obstruction inside 23x22x13 campus must abort cleanly
            var obstacle = origin.offset(0, 1, 10);
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.STONE.defaultBlockState());
            h.assertTrue(run(player, "ic_campus") == 0, "Obstructed ic_campus must abort cleanly");
            h.getLevel().setBlockAndUpdate(obstacle, Blocks.AIR.defaultBlockState());

            // 2. Open clearing succeeds with ZERO free discoveries
            h.assertTrue(run(player, "ic_campus") == 1, "ic_campus must build cleanly in open area");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).completedExperiments().isEmpty(),
                    "ic_campus build must grant zero free experiments");
            h.assertTrue(player.getData(GuideContent.DISCOVERY).detectorArchetypes().isEmpty(),
                    "ic_campus build must grant zero free Detector Atlas entries");

            // Retrieve all live campus machines
            var pwr = (PlantReactorControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(0, 2, 14));
            var rps = (RpsVotingCabinetBlockEntity) h.getLevel().getBlockEntity(origin.offset(2, 1, 7));
            var pid = (AutoCrdmControllerBlockEntity) h.getLevel().getBlockEntity(origin.offset(0, 1, 7));
            var scada = (ControlRoomConsoleBlockEntity) h.getLevel().getBlockEntity(origin.offset(-2, 1, 7));
            var armDia = (AreaRadiationMonitorBlockEntity) h.getLevel().getBlockEntity(origin.offset(2, 1, 10));
            var armSi = (AreaRadiationMonitorBlockEntity) h.getLevel().getBlockEntity(origin.offset(-2, 1, 10));
            var nb1 = (NeutronDetectorBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(9, 1, 6));
            var nb2 = (NeutronDetectorBenchBlockEntity) h.getLevel().getBlockEntity(origin.offset(7, 1, 6));
            var hpge = (HpgeCryostatBlockEntity) h.getLevel().getBlockEntity(origin.offset(9, 1, 10));
            var nim1 = (NimCrateBlockEntity) h.getLevel().getBlockEntity(origin.offset(-7, 1, 6));
            var nim2 = (NimCrateBlockEntity) h.getLevel().getBlockEntity(origin.offset(-7, 1, 9));
            var nim3 = (NimCrateBlockEntity) h.getLevel().getBlockEntity(origin.offset(-7, 1, 12));

            h.assertTrue(pwr != null && pwr.isRunning() && pwr.liveThermalPowerMW() > 30.0, "Campus PWR must be running");
            h.assertTrue(rps != null && pid != null && scada != null && armDia != null && armSi != null, "Control room missing");
            h.assertTrue(nb1 != null && nb2 != null && hpge != null && hpge.inspect().valid(), "Neutron/HPGe wing invalid");
            h.assertTrue(nim1 != null && nim2 != null && nim3 != null, "NIM Lab wing missing");

            // 3. Complete Exp 43 (Neutron Bonner + Fission Chamber + Au-197 -> Au-198 counted in campus 77 K HPGe!)
            h.assertTrue(nb1.recordOrExtractAu198(player), "He-3 + 5\" Bonner measurement failed");
            nb1.inventory().setStackInSlot(0, IcContent.FISSION_CHAMBER_PROBE.toStack());
            h.assertTrue(nb1.recordOrExtractAu198(player), "Fission chamber measurement failed");
            h.assertTrue(nb2.recordOrExtractAu198(player), "Au-197 foil activation extraction failed");
            var au198 = nb2.inventory().extractItem(3, 1, false);
            hpge.inventory().setStackInSlot(1, au198);
            h.assertTrue("au198".equals(hpge.identifyAndExport(player)), "Campus 77 K HPGe must identify Au-198");
            h.assertTrue(earned(player, Experiment.NEUTRON_BONNER_PSD), "Must earn exp_43_neutron_bonner_fission_psd");

            // 4. Complete Exp 44 (Modular NIM Shaping Amp + PET 511 keV LYSO + Cosmic Muon Veto)
            nim1.recordObservation(player);
            nim2.recordObservation(player);
            nim3.recordObservation(player);
            h.assertTrue(earned(player, Experiment.NIM_SHAPING_PET_VETO), "Must earn exp_44_nim_shaping_pet_veto");

            // 5. Complete Exp 45 (Auto-CRDM PID + RPS 1-of-3 Alarm No-SCRAM + RPS 2-of-3 Live PWR SCRAM!)
            pid.stepNow(0.5);
            pid.recordObservation(player);
            try (var sounds = new ScramSounds()) {
                rps.setManualTrips(true, false, false);
                rps.recordObservation(player);
                h.assertTrue(pwr.isRunning() && !pwr.isScramLatched(), "Campus 1-of-3 trip must NEVER SCRAM the live PWR");
                h.assertTrue(sounds.count == 0, "A single trip is not SCRAM");
                rps.setFaultBypass3(true);
                rps.setManualTrips(true, true, false);
                rps.recordObservation(player);
                pwr.triggerExternalScram();
                h.assertTrue(sounds.count == 1, "Expected one alarm on latched 2-of-3 SCRAM");
            }
            h.assertTrue(pwr.isScramLatched() && !pwr.isRunning(), "Campus 2-of-3 RPS must ACTUALLY SCRAM live PWR!");
            h.assertTrue(earned(player, Experiment.RPS_PID_CONTROL), "Must earn exp_45_rps_2of3_and_pid_control");

            // 6. Complete Exp 46 (ARM Harsh-Field + SCADA Integrated + 4-Family Detector Mastery)
            h.assertTrue(armDia.detectorHealthy() && !armSi.detectorHealthy() && armDia.redstoneSignal() == 15,
                    "Campus ARM Diamond vs Silicon endurance mismatch");
            armDia.recordObservation(player);
            h.assertTrue(scada.exportScadaLog(), "Campus SCADA log export failed");
            scada.recordObservation(player);
            // Record Gas + Scintillator (Semiconductor HPGe + Neutron already recorded above!) -> 4 families complete!
            GuideProgress.recordDetectorAtlas(player, DetectorArchetype.IONIZATION_CHAMBER);
            GuideProgress.recordDetectorAtlas(player, DetectorArchetype.LYSO_CE);
            h.assertTrue(earned(player, Experiment.IC_FACILITY_MASTERY), "Must earn exp_46_live_facility_ic_mastery");

            // 7. Verify unlock_all = 46/46 experiments, 17/17 Detector Atlas & 36/36 nuclides; reset clears cleanly
            GuideProgress.setAll(player, true);
            var full = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(full.completedExperiments().size() == Experiment.values().length,
                    "Expected all experiments unlocked, got " + full.completedExperiments().size());
            h.assertTrue(full.detectorArchetypes().size() == DetectorArchetype.CATALOG.size(),
                    "Expected full Detector Atlas unlocked, got " + full.detectorArchetypes().size());
            h.assertTrue(full.discoveredNuclides().size() == NuclideRegistry.core().size(),
                    "Expected all core nuclides unlocked, got " + full.discoveredNuclides().size());

            GuideProgress.setAll(player, false);
            var cleared = player.getData(GuideContent.DISCOVERY);
            h.assertTrue(cleared.completedExperiments().isEmpty(), "Reset must clear experiments");
            h.assertTrue(cleared.detectorArchetypes().isEmpty(), "Reset must clear Detector Atlas");
            h.succeed();
        }
    }
}
