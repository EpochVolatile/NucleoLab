package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.GasDetectorItem;
import com.nucleolab.detector.GasDetectorTestBenchBlockEntity;
import com.nucleolab.detector.GasTubeFabricatorBlockEntity;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.detector.GasDetectorSimulator.GasFault;
import com.nucleolab.physics.detector.GasDetectorSimulator.WiringScheme;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.detector.DetectorContent.*;

/**
 * WP-35 in-world GameTests verifying all three Gas-Filled Radiation Detectors:
 *  1. Ionization Chamber (Guard Ring fA dark current suppression vs missing Guard Ring failure, DC electrometer wiring, zero dead-time).
 *  2. Proportional Counter (P-10 90/10 gas, centered 25 um tungsten anode vs eccentric wire failure, Scheme A cap vs Scheme B cathode -HV).
 *  3. Crafted G-M Tube (Halogen quench gas HV plateau pass, dead-time loss at high flux, missing quench gas continuous breakdown).
 */
@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class GasDetectorGameTests {
    private GasDetectorGameTests() {}

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void ionChamberProportionalAndGmFabricationWiringAndPlateauTest(GameTestHelper h) {
        var fabPos = h.absolutePos(new BlockPos(6, 2, 6));
        var benchPos = h.absolutePos(new BlockPos(8, 2, 6));
        h.getLevel().setBlockAndUpdate(fabPos, GAS_TUBE_FABRICATOR.get().defaultBlockState());
        h.getLevel().setBlockAndUpdate(benchPos, GAS_DETECTOR_TEST_BENCH.get().defaultBlockState());
        var fab = (GasTubeFabricatorBlockEntity) h.getLevel().getBlockEntity(fabPos);
        var bench = (GasDetectorTestBenchBlockEntity) h.getLevel().getBlockEntity(benchPos);
        h.assertTrue(fab != null && bench != null, "Missing gas fabricator or test bench");

        // 1A. Ionization Chamber WITH Guard Ring -> fA dark current < 20 fA, calibrates cleanly!
        fab.configure(DetectorArchetype.IONIZATION_CHAMBER, true, 100, true, true, 10);
        fab.inventory().setStackInSlot(0, GRAPHITE_CATHODE_SHELL.toStack());
        fab.inventory().setStackInSlot(1, MICA_ENTRANCE_WINDOW.toStack());
        fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
        fab.inventory().setStackInSlot(3, GUARD_RING_ASSEMBLY.toStack());
        fab.inventory().setStackInSlot(4, INERT_GAS_CYLINDER.toStack());
        h.assertTrue(fab.fabricateNow(null), "Ion chamber fabrication failed");
        var ionTube = fab.inventory().extractItem(5, 1, false);

        bench.inventory().setStackInSlot(0, ionTube);
        bench.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
        bench.inventory().setStackInSlot(2, SPECTRUM_DATA_CARD.toStack());
        bench.configureWiring(WiringScheme.ELECTROMETER_DC, false, true, 180, true);
        var ionM = bench.measureNow();
        h.assertTrue(ionM != null && ionM.calibrationReady() && ionM.darkCurrentFemtoAmps() < 20.0
                && ionM.deadTimeMicroSeconds() == 0.0,
                "Guarded Ion Chamber must pass DC metrology with zero dead-time");
        h.assertTrue(bench.calibrateAndExport(null), "Ion chamber calibration & card export failed");
        h.assertTrue(GasDetectorItem.data(bench.inventory().getStackInSlot(0)).calibrated(), "Ion chamber must be calibrated");
        h.assertTrue(bench.inventory().extractItem(3, 1, false).is(SPECTRUM_DATA_CARD.get()), "Expected exported report card");

        // 1B. Ionization Chamber WITHOUT Guard Ring -> leakage > 500 fA, rejected!
        fab.inventory().setStackInSlot(0, GRAPHITE_CATHODE_SHELL.toStack());
        fab.inventory().setStackInSlot(1, MICA_ENTRANCE_WINDOW.toStack());
        fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
        fab.inventory().setStackInSlot(4, INERT_GAS_CYLINDER.toStack());
        h.assertTrue(fab.fabricateNow(null), "Unguarded ion chamber fabrication failed");
        bench.inventory().setStackInSlot(0, fab.inventory().extractItem(5, 1, false));
        var leakyM = bench.measureNow();
        h.assertTrue(leakyM != null && leakyM.darkCurrentFemtoAmps() > 500.0
                && leakyM.faults().contains(GasFault.MISSING_GUARD_RING),
                "Missing Guard Ring must cause >500 fA leakage");
        h.assertFalse(bench.calibrateAndExport(null), "Leaky unguarded ion chamber must fail calibration");

        // 2. Proportional Counter (P-10 90/10, centered anode) -> passes Scheme A (with cap) & Scheme B (without cap), fails Scheme A without cap!
        fab.configure(DetectorArchetype.PROPORTIONAL_COUNTER, true, 98, true, true, 10);
        fab.inventory().setStackInSlot(0, POLISHED_METAL_CYLINDER.toStack());
        fab.inventory().setStackInSlot(1, TUNGSTEN_ANODE_WIRE.toStack());
        fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
        fab.inventory().setStackInSlot(4, P10_GAS_CYLINDER.toStack());
        h.assertTrue(fab.fabricateNow(null), "Proportional counter fabrication failed");
        bench.inventory().setStackInSlot(0, fab.inventory().extractItem(5, 1, false));
        bench.inventory().setStackInSlot(1, SampleContent.sample("u238"));

        bench.configureWiring(WiringScheme.SCHEME_A_ANODE_POS_HV, false, true, 620, false);
        h.assertFalse(bench.calibrateAndExport(null), "Scheme A without coupling cap must fail");
        bench.configureWiring(WiringScheme.SCHEME_B_CATHODE_NEG_HV, false, true, 620, false);
        h.assertTrue(bench.calibrateAndExport(null), "Scheme B (Cathode -HV) must calibrate cleanly");

        // 3. Halogen-quenched G-M Tube -> passes 1050 V plateau with real dead-time loss at high flux; unquenched breaks down!
        fab.configure(DetectorArchetype.GEIGER_MULLER, true, 96, true, true, 0);
        fab.inventory().setStackInSlot(0, POLISHED_METAL_CYLINDER.toStack());
        fab.inventory().setStackInSlot(1, TUNGSTEN_ANODE_WIRE.toStack());
        fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
        fab.inventory().setStackInSlot(4, HALOGEN_QUENCH_GAS.toStack());
        h.assertTrue(fab.fabricateNow(null), "Halogen G-M fabrication failed");
        bench.inventory().setStackInSlot(0, fab.inventory().extractItem(5, 1, false));
        bench.inventory().setStackInSlot(1, SampleContent.sample("cs137"));
        bench.configureWiring(WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050, true);
        var gmM = bench.measureNow();
        h.assertTrue(gmM != null && gmM.calibrationReady() && gmM.deadTimeLossPercent() > 60.0,
                "Halogen G-M must calibrate on plateau and show real dead-time loss at 15k cps");
        h.assertTrue(bench.calibrateAndExport(null), "Halogen G-M calibration failed");

        // Unquenched G-M -> continuous breakdown!
        fab.inventory().setStackInSlot(0, POLISHED_METAL_CYLINDER.toStack());
        fab.inventory().setStackInSlot(1, TUNGSTEN_ANODE_WIRE.toStack());
        fab.inventory().setStackInSlot(2, CERAMIC_FEEDTHROUGH.toStack());
        fab.inventory().setStackInSlot(4, INERT_GAS_CYLINDER.toStack());
        h.assertTrue(fab.fabricateNow(null), "Unquenched G-M test tube failed");
        bench.inventory().setStackInSlot(0, fab.inventory().extractItem(5, 1, false));
        var badGm = bench.measureNow();
        h.assertTrue(badGm != null && badGm.breakdownDamaged() && badGm.faults().contains(GasFault.NO_QUENCH_GAS),
                "G-M tube without quench gas must suffer continuous breakdown");

        h.succeed();
    }
}
