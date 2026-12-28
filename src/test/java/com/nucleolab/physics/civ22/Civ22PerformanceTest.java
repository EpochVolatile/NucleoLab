package com.nucleolab.physics.civ22;

import com.nucleolab.physics.civ22.AneutronicFrcSimulator.*;
import com.nucleolab.physics.civ22.HeavyWaterSeparationSimulator.*;
import com.nucleolab.physics.civ22.NuclearCogenerationSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Civ22PerformanceTest {
    @Test
    void civ22SimulatorsRunWellBelowOneMillisecond() {
        long t0 = System.nanoTime();
        double acc = 0.0;
        for (int i = 0; i < 400; i++) {
            acc += HeavyWaterSeparationSimulator.evaluate(new SeparationInput(IsotopeRoute.GIRDLER_SULFIDE, true, true, true, true, true)).productPurityPct();
            acc += AneutronicFrcSimulator.evaluate(new FrcInput(AneutronicFuel.D_HE3_FRC, true, true, true, true)).electricEfficiencyPct();
            acc += NuclearCogenerationSimulator.evaluate(new CogenInput(CogenMode.DISTRICT_HEAT_AND_DESAL, true, true, true, true)).totalThermalEffPct();
        }
        double meanMs = (System.nanoTime() - t0) / 1e6 / 400.0;
        System.out.printf("Civ22PerformanceTest (D2O + Aneutronic FRC + Nuclear CHP): mean %.4f ms/tick (acc=%.1f)%n", meanMs, acc);
        assertTrue(meanMs < 1.0, "Civ22 simulators exceeded 1.0 ms/tick: " + meanMs);
    }
}
