package com.nucleolab.physics.reactor;

import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.reactor.ReactorSimulator.*;
import static org.junit.jupiter.api.Assertions.*;

class ReactorSimulatorTest {
    private static final ReactorSimulator POOL = new ReactorSimulator(ReactorGrid.rows("#G#", "GFG", "#C#"));
    private static final ReactorControlInput OPEN = new ReactorControlInput(0, false, true, POOL_COOLING);
    private static final ReactorControlInput TRIP = new ReactorControlInput(0, true, true, POOL_COOLING);

    @Test
    void teachingWindowIncludesBothEndpointsButRequiresLightAndWater() {
        for (double k : new double[]{0.98, 1, 1.02}) {
            assertTrue(new ReactorState(0.5, 0.2, k, 330, 2.5, 0.5, false, true, "critical").inTeachingBand());
            assertFalse(new ReactorState(0.01, 0, k, 300, 0.05, 0, false, true, "critical").inTeachingBand());
            assertFalse(new ReactorState(0.5, 0.2, k, 330, 2.5, 0.5, false, false, "lost_water").inTeachingBand());
            assertFalse(new ReactorState(0.5, 0.2, k, 330, 2.5, 0.5, true, true, "scram").inTeachingBand());
        }
        for (double k : new double[]{Math.nextDown(0.98), Math.nextUp(1.02)}) {
            assertFalse(new ReactorState(0.5, 0.2, k, 330, 2.5, 0.5, false, true, "rising").inTeachingBand());
        }
    }

    @Test
    void bareFuelCannotBeCriticalButWaterAndGraphiteBothModerate() {
        var bare = new ReactorSimulator(ReactorGrid.rows("FFF", "FFF", "FFF"));
        assertTrue(bare.keff(0, 300) < 0.7);
        var wet = new ReactorSimulator(ReactorGrid.rows("#~#", "~F~", "#C#"));
        assertTrue(wet.keff(0, 300) > 1);
        assertTrue(POOL.keff(0, 300) > 1);
        assertEquals(0.0065, BETA_EFF);
    }

    @Test
    void rodWorthIsStrictlyMonotoneAcrossTheStroke() {
        double last = POOL.keff(0, AMBIENT_K);
        for (int i = 1; i <= 100; i++) {
            double next = POOL.keff(i / 100.0, AMBIENT_K);
            assertTrue(next < last, "Rod step " + i);
            last = next;
        }
        assertTrue(last < 0.85);
    }

    @Test
    void negativeFeedbackSettlesWithoutAForcedTripOrACappedTemperature() {
        assertTrue(POOL.keff(0, 350) < POOL.keff(0, 300));
        var state = ReactorState.cold();
        double max = 0;
        for (int i = 0; i < 4800; i++) {
            state = POOL.step(state, OPEN, true, 0.25);
            assertFalse(state.scramActive());
            max = Math.max(max, state.coreTempKelvin());
        }
        var later = POOL.step(state, OPEN, true, 120);
        assertTrue(max > state.coreTempKelvin() && max < 400);
        assertTrue(state.coreTempKelvin() > 320 && state.thermalPowerMW() > 0);
        assertEquals(state.coreTempKelvin(), later.coreTempKelvin(), 0.001);
        assertEquals(1, later.keff(), 0.001);
        assertEquals((later.coreTempKelvin() - AMBIENT_K) * POOL_COOLING, later.thermalPowerMW(), 0.001);
    }

    @Test
    void bothInterlocksTripIndependentlyAndLatch() {
        var hot = new ReactorState(0.5, 0.1, 0.95, 521, 2.5, 0.6, false, true, "subcritical");
        var heatTrip = POOL.step(hot, OPEN, true, 0.25);
        assertTrue(heatTrip.scramActive());
        assertEquals("overheat", heatTrip.statusCode());
        assertTrue(POOL.step(heatTrip, OPEN, true, 100).scramActive());
        var reactive = new ReactorSimulator(ReactorGrid.rows("##G##", "#GFG#", "#GCG#", "#GFG#", "##G##"));
        assertTrue(reactive.keff(0, 300) > 1.015);
        var highTrip = reactive.step(ReactorState.cold(), OPEN, true, 0.25);
        assertTrue(highTrip.scramActive());
        assertEquals("high_k", highTrip.statusCode());
        assertTrue(highTrip.keff() < 0.85);
        var disabled = new ReactorControlInput(0, false, false, POOL_COOLING);
        assertFalse(reactive.step(ReactorState.cold(), disabled, true, 0.25).scramActive());
        assertFalse(POOL.step(hot, disabled, true, 0.25).scramActive());
    }

    @Test
    void blueLightRequiresBothCoverageAndActiveFlux() {
        var idle = POOL.step(ReactorState.cold(), OPEN, true, 0.25);
        assertEquals(0, idle.cherenkovIntensity());
        var active = POOL.step(idle, OPEN, true, 15);
        assertTrue(active.waterCovered() && active.neutronFlux() > GLOW_THRESHOLD && active.cherenkovIntensity() > 0);
        var dry = POOL.step(active, OPEN, false, 0.025);
        assertTrue(dry.neutronFlux() > GLOW_THRESHOLD && dry.scramActive());
        assertFalse(dry.waterCovered());
        assertEquals(0, dry.cherenkovIntensity());
    }

    @Test
    void delayedPrecursorOutlivesPromptFluxAfterScram() {
        var active = POOL.step(ReactorState.cold(), OPEN, true, 25);
        var tripped = POOL.step(active, TRIP, true, 1);
        assertTrue(tripped.scramActive() && tripped.delayedPrecursor() > tripped.neutronFlux());
        assertTrue(tripped.neutronFlux() < 0.1 * active.neutronFlux());
        var cooled = POOL.step(tripped, OPEN, true, 180);
        assertTrue(cooled.thermalPowerMW() < 1e-9 && cooled.coreTempKelvin() < tripped.coreTempKelvin());
        assertFalse(POOL.reset(cooled).scramActive());
        assertTrue(POOL.reset(cooled).keff() < 0.85);
    }
}
