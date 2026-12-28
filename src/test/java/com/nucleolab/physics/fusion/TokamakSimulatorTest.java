package com.nucleolab.physics.fusion;

import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.fusion.FusionFuel.*;
import static com.nucleolab.physics.fusion.TokamakConfig.COMPLETE;
import static com.nucleolab.physics.fusion.TokamakSimulator.*;
import static org.junit.jupiter.api.Assertions.*;

class TokamakSimulatorTest {
    private static final TokamakControlInput NORMAL = new TokamakControlInput(DT, 20, 5, 1, true);

    private static TokamakState run(FusionFuel fuel, double heat, double b) {
        return step(TokamakState.COLD, COMPLETE, new TokamakControlInput(fuel, heat, b, 1, true), 18);
    }

    @Test void gainsAndContoursShareTheSameScale() {
        var dt = run(DT, 20, 5);
        var he = run(D_HE3, 55, 10);
        assertTrue(dt.gainQ() > 5 && dt.ignited() && he.gainQ() > 1);
        assertTrue(dt.temperatureKeV() > 15 && dt.temperatureKeV() < 20);
        assertTrue(he.temperatureKeV() > 50 && he.temperatureKeV() < 70);
        assertTrue(run(D_HE3, 20, 5).gainQ() < 1);
        for (var fuel : FusionFuel.values()) {
            var state = fuel == DT ? dt : he;
            assertEquals(state.density1e20m3() * state.temperatureKeV() * state.confinementTimeS(), state.tripleProduct());
            assertEquals(state.fusionPowerMW() / state.inputPowerMW(), state.gainQ(), 1e-12);
            assertEquals(state.tripleProduct(), lawson(fuel, state.temperatureKeV(), state.gainQ()), 1e-10);
            assertTrue(netFe(state) > 0 && state.betaRatio() < 1);
            double best = lawson(fuel, fuel.optimumKeV, 1);
            assertEquals(fuel.minimumTriple, best, 1e-10);
            assertEquals(5 * best, lawson(fuel, fuel.optimumKeV, 5), 1e-10);
            for (double t = .5; t <= 140; t += .5) {
                if (t != fuel.optimumKeV) assertTrue(lawson(fuel, t, 1) > best);
            }
        }
    }

    @Test void productsAndNeutronsDifferAtEqualFusionPower() {
        assertEquals(17.6, DT.alphaMeV + DT.partnerMeV, 1e-12);
        assertEquals(18.3, D_HE3.alphaMeV + D_HE3.partnerMeV, 1e-12);
        double fast = emission(DT, 100, 19).neutron();
        double side = emission(D_HE3, 100, 19).neutron();
        assertTrue(fast > 200 * side && side > 0 && fast < emission(DT, 100, 0).neutron());
        assertTrue(breedPerSecond(DT, run(DT, 20, 5), 19) > 0);
        assertEquals(0, breedPerSecond(D_HE3, run(D_HE3, 55, 10), 19));
        assertEquals(0, breedPerSecond(DT, TokamakState.COLD, 19));
    }

    @Test void lossOfFieldVacuumOrCryogenDropsPowerAndLatches() {
        var running = run(DT, 20, 5);
        assertEquals(0, confinement(COMPLETE, 0));
        assertEquals(0, run(DT, 20, 0).confinementTimeS());
        for (var fault : new TokamakConfig[]{new TokamakConfig(13, 19, false, true),
                new TokamakConfig(13, 19, true, false), new TokamakConfig(12, 19, true, true)}) {
            var cut = step(running, fault, NORMAL, .05);
            assertEquals(0, cut.confinementTimeS());
            assertEquals(0, netFe(cut));
            assertEquals(0, cut.fusionPowerMW());
            assertTrue(cut.disruptionLatched() && cut.plasmaGlow() > 0 && cut.plasmaGlow() < running.plasmaGlow());
            assertEquals(cut, reset(cut, fault));
            var later = step(cut, COMPLETE, NORMAL, 20);
            assertTrue(later.disruptionLatched());
            assertEquals(0, later.plasmaGlow());
            assertEquals(TokamakState.COLD, reset(later, COMPLETE));
        }
    }

    @Test void pressureLimitIsLatchedAndHeatRampsWithoutFreePower() {
        var start = step(TokamakState.COLD, COMPLETE, NORMAL, .05);
        assertTrue(netFe(start) < 0 && start.plasmaGlow() > 0 && !start.breakeven());
        var overload = run(DT, 65, 4);
        assertEquals("beta", overload.statusCode());
        assertTrue(overload.disruptionLatched());
        assertFalse(step(overload, COMPLETE, NORMAL, 10).breakeven());
        assertTrue(step(reset(overload, COMPLETE), COMPLETE, NORMAL, 10).breakeven());
        var off = step(start, COMPLETE, new TokamakControlInput(DT, 20, 5, 1, false), .05);
        assertFalse(off.disruptionLatched());
        assertEquals(0, off.gainQ());
        assertThrows(IllegalArgumentException.class, () -> step(start, COMPLETE, NORMAL, -1));
        assertThrows(IllegalArgumentException.class, () -> new TokamakControlInput(DT, Double.NaN, 1, 1, true));
    }
}
