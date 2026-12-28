package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.detector.CvdReactorControllerBlock;
import com.nucleolab.detector.HpgeCryostatBlock;
import com.nucleolab.detector.HpgeCryostatBlockEntity;
import com.nucleolab.detector.SemiconductorDetectorComponent;
import com.nucleolab.detector.SemiconductorDetectorItem;
import com.nucleolab.detector.SemiconductorFabBenchBlockEntity;
import com.nucleolab.detector.SemiconductorTestBenchBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.HpgeDetectorSimulator.HpgeCryoMode;
import com.nucleolab.physics.detector.HpgeDetectorSimulator.HpgeCrystalType;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.EnvironmentMode;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.ReadoutFrontend;
import com.nucleolab.physics.detector.SemiconductorDetectorSimulator.SemiconductorFault;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * WP-39 end-to-end in-world GameTests verifying the full 4-tier Semiconductor Detector Tech Tree:
 *  1. 3x3x3 Microwave Plasma CVD Diamond Reactor (scCVD single-crystal vs pCVD polycrystalline)
 *  2. Semiconductor Cleanroom Fab Bench (SBD, Si PIN, CVD Diamond + realistic failure modes)
 *  3. Bias, I-V Leakage & CSPA Test Bench (Am-241 alpha, Fe-55 5.9 keV X-ray, 450 K & 120x beam hardness!)
 *  4. Upgraded 3x3x4 HPGe Cryostat (Dewar vacuum loss interlock, N-Type thin-window Fe-55, 95 K Electrocooler)
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class SemiconductorDetectorGameTests {
    private SemiconductorDetectorGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 240)
    public static void cvdReactorFabBenchIvStressTestAndHpgeVacuumUpgradeWorkEndToEnd(GameTestHelper h) {
        var lvl = h.getLevel();

        // 1. Build 3x3x3 Microwave Plasma CVD Diamond Reactor (center at 10, 2, 10; controller front NORTH at 10, 2, 9)
        BlockPos cvdCtrl = h.absolutePos(new BlockPos(10, 2, 9));
        for (int dy = 0; dy <= 2; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = 0; dz <= 2; dz++) {
                    BlockPos p = cvdCtrl.offset(dx, dy, dz);
                    if (dy == 0 && dx == 0 && dz == 0) {
                        lvl.setBlockAndUpdate(p, CVD_REACTOR_CONTROLLER.get().defaultBlockState()
                                .setValue(CvdReactorControllerBlock.FACING, Direction.NORTH));
                    } else if (dy == 1 && dx == 0 && dz == 1) {
                        lvl.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                    } else if (dy == 1 && dx == 0 && dz == 0) {
                        lvl.setBlockAndUpdate(p, Blocks.GLASS.defaultBlockState());
                    } else {
                        lvl.setBlockAndUpdate(p, CVD_CHAMBER_CASING.get().defaultBlockState());
                    }
                }
            }
        }
        var cvd = (CvdReactorBlockEntity) lvl.getBlockEntity(cvdCtrl);
        h.assertTrue(cvd != null && cvd.inspect().valid(), "3x3x3 MPCVD reactor must scan valid");

        // Grow single-crystal scCVD wafer (with seed + 2% CH4 + 860 C)
        cvd.configure(2, 860);
        cvd.inventory().setStackInSlot(0, METHANE_HYDROGEN_GAS.toStack(2));
        cvd.inventory().setStackInSlot(1, DIAMOND_SEED_SUBSTRATE.toStack());
        h.assertTrue(cvd.finishImmediately(), "MPCVD scCVD deposition failed");
        var scWafer = cvd.inventory().extractItem(2, 1, false);
        h.assertTrue(scWafer.is(SC_CVD_DIAMOND_WAFER.get()), "Expected sc_cvd_diamond_wafer");

        // Grow polycrystalline pCVD wafer without seed -> grain-boundary traps
        cvd.inventory().setStackInSlot(0, METHANE_HYDROGEN_GAS.toStack());
        h.assertTrue(cvd.finishImmediately(), "MPCVD pCVD deposition failed");
        var polyWafer = cvd.inventory().extractItem(2, 1, false);
        h.assertTrue(polyWafer.is(POLY_CVD_DIAMOND_WAFER.get()), "No seed must yield poly_cvd_diamond_wafer");

        // 2. Cleanroom Fabrication Bench: fabricate SBD, Si PIN, scCVD Diamond, and faulty variants
        BlockPos fabPos = h.absolutePos(new BlockPos(15, 2, 10));
        BlockPos benchPos = h.absolutePos(new BlockPos(17, 2, 10));
        lvl.setBlockAndUpdate(fabPos, SEMICONDUCTOR_FAB_BENCH.get().defaultBlockState());
        lvl.setBlockAndUpdate(benchPos, SEMICONDUCTOR_TEST_BENCH.get().defaultBlockState());
        var fab = (SemiconductorFabBenchBlockEntity) lvl.getBlockEntity(fabPos);
        var bench = (SemiconductorTestBenchBlockEntity) lvl.getBlockEntity(benchPos);
        h.assertTrue(fab != null && bench != null, "Missing semiconductor fab or test bench");

        // Ideal SBD
        fab.configure(true, 30, true, true);
        fab.inventory().setStackInSlot(0, N_TYPE_SILICON_WAFER.toStack());
        fab.inventory().setStackInSlot(1, GOLD_EVAPORATION_TARGET.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        h.assertTrue(fab.fabricateNow(), "SBD fabrication failed");
        var sbdGood = fab.inventory().extractItem(5, 1, false);

        // Ideal Si PIN
        fab.inventory().setStackInSlot(0, HIGH_RESISTIVITY_SILICON_WAFER.toStack());
        fab.inventory().setStackInSlot(1, DOPANT_IMPLANT_KIT.toStack());
        fab.inventory().setStackInSlot(2, SIO2_PASSIVATION_FILM.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        h.assertTrue(fab.fabricateNow(), "Si PIN fabrication failed");
        var pinGood = fab.inventory().extractItem(5, 1, false);

        // Unpassivated Si PIN (missing SiO2!)
        fab.inventory().setStackInSlot(0, HIGH_RESISTIVITY_SILICON_WAFER.toStack());
        fab.inventory().setStackInSlot(1, DOPANT_IMPLANT_KIT.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        h.assertTrue(fab.fabricateNow(), "Unpassivated PIN fab failed");
        var pinNoPass = fab.inventory().extractItem(5, 1, false);

        // Ideal scCVD Diamond + Polycrystalline pCVD Diamond
        fab.inventory().setStackInSlot(0, scWafer);
        fab.inventory().setStackInSlot(1, GOLD_EVAPORATION_TARGET.toStack());
        fab.inventory().setStackInSlot(2, SIO2_PASSIVATION_FILM.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        h.assertTrue(fab.fabricateNow(), "scCVD Diamond fab failed");
        var diaGood = fab.inventory().extractItem(5, 1, false);

        fab.inventory().setStackInSlot(0, polyWafer);
        fab.inventory().setStackInSlot(1, GOLD_EVAPORATION_TARGET.toStack());
        fab.inventory().setStackInSlot(2, SIO2_PASSIVATION_FILM.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, CERAMIC_FEEDTHROUGH.toStack());
        h.assertTrue(fab.fabricateNow(), "pCVD Diamond fab failed");
        var diaPoly = fab.inventory().extractItem(5, 1, false);

        // 3. Test Bench: verify SBD (Am-241), Si PIN (Fe-55), CVD Diamond (450 K & 120x Beam!), and failures
        try (var player = new LabTestPlayer(lvl)) {
            // SBD on Am-241 @ -60 V CSPA
            bench.inventory().setStackInSlot(0, sbdGood);
            bench.inventory().setStackInSlot(1, SampleContent.sample("am241"));
            bench.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
            bench.configure(60, ReadoutFrontend.DC_ELECTROMETER, true, true, EnvironmentMode.ROOM_295K);
            h.assertTrue(!bench.calibrateAndExport(player), "Wrong DC Electrometer must fail SBD CSPA check");
            bench.configure(60, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K);
            h.assertTrue(bench.calibrateAndExport(player), "Ideal SBD @ -60 V CSPA must calibrate on Am-241");
            h.assertTrue(bench.inventory().getStackInSlot(3).is(SPECTRUM_DATA_CARD.get()), "SBD must export report card");

            // Si PIN on Fe-55 @ -160 V CSPA vs unpassivated failure
            bench.inventory().setStackInSlot(0, pinNoPass);
            bench.inventory().setStackInSlot(1, SampleContent.sample("fe55"));
            bench.configure(160, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K);
            var badPinM = bench.measureNow();
            h.assertTrue(badPinM != null && badPinM.faults().contains(SemiconductorFault.PASSIVATION_DAMAGED),
                    "Missing SiO2 must report PASSIVATION_DAMAGED");
            bench.inventory().setStackInSlot(0, pinGood);
            h.assertTrue(bench.calibrateAndExport(player), "Ideal Si PIN must calibrate on Fe-55 5.9 keV");

            // Si PIN thermally collapses at 450 K while scCVD Diamond survives BOTH 450 K and 120x Beam!
            bench.configure(160, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K);
            h.assertTrue(!bench.calibrateAndExport(player), "Si PIN must thermally collapse at 450 K");

            bench.inventory().setStackInSlot(0, diaPoly);
            bench.inventory().setStackInSlot(1, SampleContent.sample("am241"));
            bench.configure(250, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.ROOM_295K);
            var polyM = bench.measureNow();
            h.assertTrue(polyM != null && polyM.faults().contains(SemiconductorFault.CVD_CRYSTAL_DEFECTS),
                    "Polycrystalline diamond must fail with CVD_CRYSTAL_DEFECTS");

            bench.inventory().setStackInSlot(0, diaGood);
            bench.configure(250, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_TEMP_450K);
            h.assertTrue(bench.calibrateAndExport(player), "scCVD Diamond must pass at 450 K without cryogenics!");
            bench.configure(250, ReadoutFrontend.CHARGE_SENSITIVE_PREAMP, true, true, EnvironmentMode.HIGH_FLUENCE_BEAM);
            h.assertTrue(bench.calibrateAndExport(player), "scCVD Diamond must remain radiation-hard in 120x beam!");

            // 4. Upgraded 3x3x4 HPGe Cryostat: Dewar vacuum breach + N-Type Fe-55 + Electrocooler
            BlockPos hpgeCtrl = h.absolutePos(new BlockPos(22, 2, 9));
            for (int dy = 0; dy <= 3; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = 0; dz <= 2; dz++) {
                        BlockPos p = hpgeCtrl.offset(dx, dy, dz);
                        if (dy == 0 && dx == 0 && dz == 0) {
                            lvl.setBlockAndUpdate(p, HPGE_CRYOSTAT.get().defaultBlockState()
                                    .setValue(HpgeCryostatBlock.FACING, Direction.NORTH));
                        } else if (dx == 0 && dz == 1 && dy == 0) {
                            lvl.setBlockAndUpdate(p, LN2_DEWAR_TANK.get().defaultBlockState());
                        } else if (dx == 0 && dz == 1 && dy == 1) {
                            lvl.setBlockAndUpdate(p, HPGE_DETECTOR_HEAD.get().defaultBlockState());
                        } else if (dx == 0 && dz == 1 && dy == 2) {
                            lvl.setBlockAndUpdate(p, Blocks.AIR.defaultBlockState());
                        } else if ((dy == 1 || dy == 2) && dx == 0 && dz == 0) {
                            lvl.setBlockAndUpdate(p, RadiationContent.LEAD_GLASS.get().defaultBlockState());
                        } else {
                            lvl.setBlockAndUpdate(p, MCA_LEAD_CASTLE.get().defaultBlockState());
                        }
                    }
                }
            }
            var hpge = (HpgeCryostatBlockEntity) lvl.getBlockEntity(hpgeCtrl);
            h.assertTrue(hpge != null && hpge.inspect().valid(), "HPGe cryostat must scan valid");
            hpge.primeCryo77K(3000, true);
            hpge.inventory().setStackInSlot(1, SampleContent.sample("fe55"));

            // P-Type blocks 5.9 keV Fe-55; N-Type thin window resolves Fe-55!
            h.assertTrue("".equals(hpge.identifyAndExport(player)), "P-Type coaxial must attenuate Fe-55 5.9 keV");
            hpge.configureCryostat(HpgeCrystalType.N_TYPE_THIN_WINDOW, HpgeCryoMode.LN2_DEWAR_77K, true);
            h.assertTrue("fe55".equals(hpge.identifyAndExport(player)), "N-Type thin-window HPGe must resolve Fe-55!");

            // Dewar vacuum loss immediately trips HV interlock!
            hpge.setVacuumIntact(false);
            h.assertTrue(!hpge.hvBiasEnabled() && "".equals(hpge.identifyAndExport(player)),
                    "Dewar vacuum breach must trip HV interlock immediately");

            // Restore vacuum + test 95 K Mechanical Electrocooler
            hpge.configureCryostat(HpgeCrystalType.P_TYPE_COAXIAL, HpgeCryoMode.ELECTROCOOLER_95K, true);
            hpge.primeCryo77K(0, true);
            hpge.inventory().setStackInSlot(1, SampleContent.sample("u235"));
            // Re-prime cold at 95 K electrocooler without LN2
            hpge.primeCryo77K(100, true);
            h.assertTrue("u235".equals(hpge.identifyAndExport(player)), "Restored vacuum HPGe must resolve U-235!");
            h.succeed();
        }
    }
}
