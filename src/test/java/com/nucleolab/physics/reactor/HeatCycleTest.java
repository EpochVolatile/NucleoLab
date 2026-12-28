package com.nucleolab.physics.reactor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HeatCycleTest {
    @Test
    void heatRemovalAndGenerationRequireAWorkingCircuit() {
        var simulator = new ReactorSimulator(ReactorGrid.rows("#G#", "GFG", "#C#"));
        var control = new ReactorControlInput(0.1, false, true, ReactorSimulator.POOL_COOLING);
        var warm = simulator.step(ReactorState.cold(), control, true, 100);
        assertEquals(0, HeatCycle.cooling(warm, 999, 500));
        assertEquals(0, HeatCycle.cooling(warm, 1000, 0));
        assertEquals(0, HeatCycle.cooling(ReactorState.cold(), 1000, 500));
        double sink = HeatCycle.cooling(warm, 1000, 500);
        assertTrue(sink > 0);
        var loop = new ReactorControlInput(0.1, false, true, ReactorSimulator.POOL_COOLING + sink);
        var cooled = simulator.step(warm, loop, true, 0.25);
        assertTrue(cooled.coreTempKelvin() < simulator.step(warm, control, true, 0.25).coreTempKelvin());
        assertEquals(17, HeatCycle.generated(warm, cooled, sink, 0.25, 17));
        assertEquals(0, HeatCycle.generated(warm, cooled, 0, 0.25, 500));
        assertEquals(0, HeatCycle.generated(warm, cooled, sink, 0, 500));
    }
}
