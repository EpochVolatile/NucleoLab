package com.nucleolab.physics.detector;

import com.nucleolab.physics.detector.GasDetectorSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GasDetectorPhysicsTest {

    @Test
    void ionizationChamberGuardRingSuppressesDarkCurrentAndHasZeroDeadTime() {
        var idealIon = GasTubeSpec.ideal(DetectorArchetype.IONIZATION_CHAMBER);
        var good = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealIon, WiringScheme.ELECTROMETER_DC, false, true, 180.0, 50_000.0, 120.0, false, false));
        assertTrue(good.calibrationReady());
        assertEquals(GasOperatingRegion.IONIZATION_SATURATION, good.region());
        assertEquals(1.0, good.gasMultiplicationGain(), 1e-9);
        assertTrue(good.darkCurrentFemtoAmps() < 20.0, "Guard ring keeps dark current in low fA: " + good.darkCurrentFemtoAmps());
        assertEquals(0.0, good.deadTimeMicroSeconds(), 1e-12);
        assertTrue(good.signalCurrentPicoAmps() > 40.0);

        // Removing Guard Ring causes >800 fA leakage current -> fails metrology!
        var noGuard = new GasTubeSpec(DetectorArchetype.IONIZATION_CHAMBER, true, 1.0, false, true, true, true,
                GasFillType.DRY_AIR_ARGON, 0.0, 1.0);
        var leaky = GasDetectorSimulator.evaluate(new TestBenchInput(
                noGuard, WiringScheme.ELECTROMETER_DC, false, true, 180.0, 50_000.0, 120.0, false, false));
        assertFalse(leaky.calibrationReady());
        assertTrue(leaky.darkCurrentFemtoAmps() > 500.0);
        assertTrue(leaky.faults().contains(GasFault.MISSING_GUARD_RING));

        // Blocking capacitor on DC electrometer breaks DC readout
        var badCap = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealIon, WiringScheme.ELECTROMETER_DC, true, true, 180.0, 50_000.0, 120.0, false, false));
        assertEquals(0.0, badCap.signalCurrentPicoAmps(), 1e-12);
        assertTrue(badCap.faults().contains(GasFault.WRONG_WIRING));
    }

    @Test
    void proportionalCounterRequiresP10CenteredAnodeBakeoutAndNarrowHvWindow() {
        var idealProp = GasTubeSpec.ideal(DetectorArchetype.PROPORTIONAL_COUNTER);
        var goodA = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealProp, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 620.0, 2_000.0, 5.0, true, true));
        var goodB = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealProp, WiringScheme.SCHEME_B_CATHODE_NEG_HV, false, true, 620.0, 2_000.0, 5.0, true, true));
        assertTrue(goodA.calibrationReady());
        assertTrue(goodB.calibrationReady(), "Scheme B (Cathode -HV) reads near-ground anode without coupling cap");
        assertTrue(goodA.alphaBetaSeparated());
        assertTrue(goodA.gasMultiplicationGain() > 100.0 && goodA.gasMultiplicationGain() < 10_000.0);

        // Scheme A missing coupling capacitor blocks pulse readout!
        var noCap = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealProp, WiringScheme.SCHEME_A_ANODE_POS_HV, false, true, 620.0, 2_000.0, 5.0, true, true));
        assertFalse(noCap.calibrationReady());
        assertTrue(noCap.faults().contains(GasFault.MISSING_COUPLING_CAP));

        // Eccentric anode wire destroys resolution & alpha/beta separation
        var eccentric = new GasTubeSpec(DetectorArchetype.PROPORTIONAL_COUNTER, true, 0.55, false, true, true, true,
                GasFillType.P10_AR_CH4, 10.0, 1.0);
        var eccRes = GasDetectorSimulator.evaluate(new TestBenchInput(
                eccentric, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 620.0, 2_000.0, 5.0, true, true));
        assertFalse(eccRes.calibrationReady());
        assertTrue(eccRes.proportionalFwhmPercent() > goodA.proportionalFwhmPercent() + 20.0);
        assertTrue(eccRes.faults().contains(GasFault.ANODE_ECCENTRIC));

        // Wrong P-10 methane ratio fails
        var badGas = new GasTubeSpec(DetectorArchetype.PROPORTIONAL_COUNTER, true, 1.0, false, true, true, true,
                GasFillType.P10_AR_CH4, 25.0, 1.0);
        var gasRes = GasDetectorSimulator.evaluate(new TestBenchInput(
                badGas, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 620.0, 2_000.0, 5.0, true, true));
        assertTrue(gasRes.faults().contains(GasFault.WRONG_GAS_MIX));
    }

    @Test
    void geigerMullerPlateauQuenchGasAndDeadTimeLossBehavePhysically() {
        var idealGm = GasTubeSpec.ideal(DetectorArchetype.GEIGER_MULLER);
        var good = GasDetectorSimulator.evaluate(new TestBenchInput(
                idealGm, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050.0, 10_000.0, 25.0, false, true));
        assertTrue(good.calibrationReady());
        assertEquals(GasOperatingRegion.GEIGER_MULLER, good.region());
        assertTrue(good.plateauEndV() - good.plateauStartV() >= 200.0);
        assertTrue(good.plateauSlopePercentPer100V() < 5.0);
        // At 10,000 cps with 160 us dead time: m = 10000 / (1 + 1.6) = 3846 cps (~61.5% dead-time loss!)
        assertEquals(3846.15, good.observedCountRateCps(), 5.0);
        assertTrue(good.deadTimeLossPercent() > 55.0);

        // Missing quench gas triggers continuous discharge breakdown!
        var unquenched = new GasTubeSpec(DetectorArchetype.GEIGER_MULLER, true, 1.0, false, true, true, true,
                GasFillType.DRY_AIR_ARGON, 0.0, 1.0);
        var broken = GasDetectorSimulator.evaluate(new TestBenchInput(
                unquenched, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050.0, 1_000.0, 5.0, false, true));
        assertTrue(broken.breakdownDamaged());
        assertTrue(broken.faults().contains(GasFault.NO_QUENCH_GAS));

        // Plateau curve spans 60 steps (0..1475 V) smoothly
        double[] curve = GasDetectorSimulator.samplePlateauCurve(new TestBenchInput(
                idealGm, WiringScheme.SCHEME_A_ANODE_POS_HV, true, true, 1050.0, 1_000.0, 5.0, false, true));
        assertEquals(60, curve.length);
        assertEquals(0.0, curve[10], 1e-6); // 250 V below G-M knee
        assertTrue(curve[42] > 0.55 && curve[42] < 0.80); // 1050 V inside G-M plateau
        assertTrue(curve[58] > 0.90); // 1450 V breakdown discharge
    }
}
