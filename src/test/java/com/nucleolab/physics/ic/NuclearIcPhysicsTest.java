package com.nucleolab.physics.ic;

import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ChannelState;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.ExCoreRange;
import com.nucleolab.physics.ic.NuclearIcControllerSimulator.PidState;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.FuelRoute;
import com.nucleolab.physics.plant.LoopTopology;
import com.nucleolab.physics.plant.ModeratorType;
import com.nucleolab.physics.plant.ModularReactorControl;
import com.nucleolab.physics.plant.ModularReactorSimulator;
import com.nucleolab.physics.plant.ModularReactorState;
import com.nucleolab.physics.plant.PlantAssemblySpec;
import com.nucleolab.physics.plant.ReactorClassifier;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pure-Java verification of Safety-Grade Reactor Protection System (RPS 2-out-of-3 Voting),
 * Closed-Loop Auto-CRDM PID Power Control, 10-Decade Ex-Core NIS, and ARM Harsh-Field Diagnostics.
 */
class NuclearIcPhysicsTest {

    @Test
    void rpsTwoOutOfThreePreventsSingleFalseScramAndEnforcesRealTwoChannelScram() {
        // 3/3 healthy -> normal
        var ok = NuclearIcControllerSimulator.evaluateRps2of3(
                ChannelState.HEALTHY, ChannelState.HEALTHY, ChannelState.HEALTHY);
        assertFalse(ok.scramCommanded());
        assertFalse(ok.singleChannelAlarm());

        // 1/3 tripped -> alarm ONLY (prevents spurious shutdown from one faulty sensor!)
        var oneTrip = NuclearIcControllerSimulator.evaluateRps2of3(
                ChannelState.TRIPPED, ChannelState.HEALTHY, ChannelState.HEALTHY);
        assertFalse(oneTrip.scramCommanded(), "1-of-3 trip MUST NOT trigger spurious SCRAM!");
        assertTrue(oneTrip.singleChannelAlarm());

        // 1/3 faulted/bypassed + 1/3 tripped -> still alarm only
        var oneFaultOneTrip = NuclearIcControllerSimulator.evaluateRps2of3(
                ChannelState.FAULTED_BYPASSED, ChannelState.TRIPPED, ChannelState.HEALTHY);
        assertFalse(oneFaultOneTrip.scramCommanded());

        // 2/3 tripped (even with 3rd channel faulted!) -> IMMEDIATE HARDWIRED SCRAM!
        var twoTrip = NuclearIcControllerSimulator.evaluateRps2of3(
                ChannelState.TRIPPED, ChannelState.TRIPPED, ChannelState.FAULTED_BYPASSED);
        assertTrue(twoTrip.scramCommanded(), "2-of-3 trip MUST actuate hardwired SCRAM even with 3rd channel faulted!");
        assertEquals(2, twoTrip.trippedCount());
    }

    @Test
    void closedLoopAutoCrdmPidSteersGiantPwrSmoothlyToTargetPower() {
        var spec = new PlantAssemblySpec(7, 11, 16, 12, 0, 5,
                ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER, FuelRoute.LEU_OXIDE,
                LoopTopology.DUAL_STEAM_GENERATOR, true, true, true, false, false, false, true, 5, true, false);
        var classified = ReactorClassifier.classify(spec);
        var state = ModularReactorState.COLD;
        double targetMW = 160.0;
        var pid = PidState.initial(0.32);

        // Run closed-loop PID coupled to the real ModularReactorSimulator for 600 s
        for (int i = 0; i < 600; i++) {
            var step = NuclearIcControllerSimulator.stepAutoCrdmPid(
                    pid, targetMW, state.thermalPowerMW(), state.keff(), 1.0);
            pid = step.nextState();
            state = ModularReactorSimulator.step(state, spec, classified,
                    new ModularReactorControl(step.nextRodInsertion(), 1.0, false, true, false, true), 1.0);
        }
        assertFalse(state.scramLatched(), "Closed-loop PID must never trip SCRAM");
        assertTrue(Math.abs(state.thermalPowerMW() - targetMW) < 35.0,
                "Closed-loop PID should steer PWR near " + targetMW + " MWth, got " + state.thermalPowerMW());
        assertTrue(Math.abs(state.keff() - 1.0) < 0.02, "PID must stabilize k_eff near 1.0, got " + state.keff());
    }

    @Test
    void exCoreNisRangesAndHarshFieldDetectorSurvivalMatchRealEngineering() {
        var src = NuclearIcControllerSimulator.evaluateExCoreNis(0.0, false, DetectorArchetype.HE3_PROPORTIONAL);
        var mid = NuclearIcControllerSimulator.evaluateExCoreNis(0.2, true, DetectorArchetype.FISSION_CHAMBER);
        var pwr = NuclearIcControllerSimulator.evaluateExCoreNis(220.0, true, DetectorArchetype.IONIZATION_CHAMBER);
        assertEquals(ExCoreRange.SOURCE_RANGE, src.activeRange());
        assertTrue(src.detectorMatchedToRange());
        assertEquals(ExCoreRange.INTERMEDIATE_RANGE, mid.activeRange());
        assertTrue(mid.detectorMatchedToRange());
        assertEquals(ExCoreRange.POWER_RANGE, pwr.activeRange());
        assertTrue(pwr.detectorMatchedToRange());

        // Harsh radiation field next to operating Tokamak / Cyclotron: CVD Diamond & Fission Chamber survive; Silicon fails!
        assertTrue(NuclearIcControllerSimulator.detectorSurvivesHarshField(DetectorArchetype.CVD_DIAMOND, 400.0, 200.0));
        assertTrue(NuclearIcControllerSimulator.detectorSurvivesHarshField(DetectorArchetype.FISSION_CHAMBER, 400.0, 200.0));
        assertFalse(NuclearIcControllerSimulator.detectorSurvivesHarshField(DetectorArchetype.SI_PIN, 400.0, 200.0));
        assertFalse(NuclearIcControllerSimulator.detectorSurvivesHarshField(DetectorArchetype.SBD_SILICON, 400.0, 200.0));

        assertEquals(0, NuclearIcControllerSimulator.armAlarmRedstoneLevel(0.1, 10.0));
        assertEquals(15, NuclearIcControllerSimulator.armAlarmRedstoneLevel(15.0, 10.0));
    }
}
