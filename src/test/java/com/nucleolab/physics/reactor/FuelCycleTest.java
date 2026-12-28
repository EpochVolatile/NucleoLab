package com.nucleolab.physics.reactor;

import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.reactor.XenonPoisonModel.*;
import static org.junit.jupiter.api.Assertions.*;

class FuelCycleTest {
    private static final ReactorGrid GRID = ReactorGrid.rows("#G#", "GFG", "#C#");
    private static final ReactorControlInput RUN = new ReactorControlInput(.05, false, true, .07);
    private static final ReactorControlInput STOP = new ReactorControlInput(1, true, true, .07);

    @Test void batchBalancesBothIsotopesAndTotalMass() {
        for (double mass : new double[]{0, .001, 1, 425, 10000}) {
            var batch = CentrifugeCascadeModel.split(mass);
            var product = batch.enriched();
            var tails = batch.depleted();
            assertEquals(.0072, batch.feed().fraction235());
            assertEquals(.045, product.fraction235());
            assertEquals(.0025, tails.fraction235());
            assertEquals(mass, product.mass() + tails.mass(), 2 * Math.ulp(mass));
            assertEquals(batch.feed().uranium235(), product.uranium235() + tails.uranium235(),
                    3 * Math.ulp(batch.feed().uranium235()));
            assertEquals(batch.feed().uranium238(), product.uranium238() + tails.uranium238(), 2 * Math.ulp(mass));
        }
        assertEquals(47, CentrifugeCascadeModel.split(425).enriched().mass(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> CentrifugeCascadeModel.split(-1));
        assertThrows(IllegalArgumentException.class, () -> CentrifugeCascadeModel.split(Double.NaN));
    }

    @Test void analyticCouplingSurvivesCoincidentRatesAndVerySmallSteps() {
        double equal = (NuclideRegistry.require("i135").decayConstant()
                - NuclideRegistry.require("xe135").decayConstant()) / .058;
        for (double flux : new double[]{0, equal, equal + 1e-12, 1, 5}) {
            var old = new State(.32, .1);
            var once = step(old, flux, 60);
            var repeated = old;
            for (int i = 0; i < 240; i++) repeated = step(repeated, flux, .25);
            assertEquals(once.iodine(), repeated.iodine(), 1e-12);
            assertEquals(once.xenon(), repeated.xenon(), 1e-12);
            assertTrue(once.deltaK() < 0);
            var steady = equilibrium(flux);
            assertEquals(steady.xenon(), step(steady, flux, 120).xenon(), 1e-12);
            assertEquals(steady.iodine(), step(steady, flux, 120).iodine(), 1e-12);
            assertEquals(old, step(old, flux, 0));
        }
        assertEquals(.5, step(new State(1, 0), 0, 36).iodine(), 1e-12);
        assertEquals(.5, step(new State(0, 1), 0, 50).xenon(), 1e-12);
        assertThrows(IllegalArgumentException.class, () -> step(State.EMPTY, -1, 1));
        assertThrows(IllegalArgumentException.class, () -> step(State.EMPTY, 1, -1));
    }

    @Test void steadyOperationThenShutdownProducesAnIodinePit() {
        var steady = step(State.EMPTY, 1, 2500);
        assertEquals(equilibrium(1).xenon(), steady.xenon(), 1e-12);
        var current = steady;
        var peak = current;
        int peakTick = 0;
        for (int i = 1; i <= 2400; i++) {
            current = step(current, 0, .25);
            assertTrue(current.iodine() < steady.iodine() && current.deltaK() <= 0);
            if (current.xenon() > peak.xenon()) {
                peak = current;
                peakTick = i;
            }
        }
        assertTrue(peakTick > 0 && peakTick < 2400);
        assertTrue(peak.xenon() > 1.5 * steady.xenon() && peak.deltaK() < steady.deltaK());
        assertTrue(current.xenon() < steady.xenon() * .01 && current.deltaK() > steady.deltaK());
    }

    @Test void feedbackChangesKineticsAndPeakRequiresARealTransient() {
        var sim = new ReactorSimulator(GRID);
        var start = ReactorState.cold();
        assertEquals(sim.step(start, RUN, true, 40), sim.step(start, RUN, true, 40, 0));
        var loaded = sim.stepWithXenon(start, RUN, true, 40, Lesson.EMPTY);
        var core = loaded.reactor();
        assertTrue(loaded.lesson().spent() && !core.scramActive());
        assertTrue(core.neutronFlux() < sim.step(start, RUN, true, 40).neutronFlux());
        assertEquals(sim.keff(.05, core.coreTempKelvin()) + loaded.lesson().state().deltaK(), core.keff(), 1e-12);
        var stopped = sim.stepWithXenon(core, STOP, true, 15, loaded.lesson());
        assertTrue(stopped.reactor().scramActive());
        assertEquals(Phase.TRANSIENT, stopped.lesson().phase());
        var later = sim.stepWithXenon(stopped.reactor(), STOP, true, 90, stopped.lesson());
        assertEquals(Phase.PAST_PEAK, later.lesson().phase());
        assertTrue(later.lesson().peak() > loaded.lesson().state().xenon());
        assertTrue(later.lesson().peak() > later.lesson().state().xenon());
        assertEquals(Phase.BUILDING, sim.stepWithXenon(start, STOP, true, 120, Lesson.EMPTY).lesson().phase());
        assertTrue(sim.stepWithXenon(core, RUN, false, .25, loaded.lesson()).reactor().scramActive());
        assertThrows(IllegalArgumentException.class, () -> sim.step(core, RUN, true, .25, .01));
    }

    @Test void powerReductionAlsoShowsAPeakButConstantFluxDoesNot() {
        var lesson = Lesson.EMPTY.advance(1, false, 1200);
        assertEquals(Phase.BUILDING, lesson.advance(1, false, 60).phase());
        for (int t = 0; t < 120; t++) lesson = lesson.advance(.15, false, 1);
        assertEquals(Phase.PAST_PEAK, lesson.phase());
        assertTrue(lesson.peak() > lesson.atDrop());
        assertEquals(Phase.BUILDING, lesson.advance(1, false, 1).phase());
    }

    @Test void enablingAfterShutdownCannotUseResidualFluxAsACompletedRun() {
        var fresh = Lesson.EMPTY.advance(.5, true, .25);
        for (int i = 0; i < 120; i++) fresh = fresh.advance(0, true, 1);
        assertEquals(Phase.BUILDING, fresh.phase());
        assertEquals(0, fresh.exposure());
        var partial = Lesson.EMPTY.advance(.5, false, 5);
        assertEquals(2.5, partial.exposure());
        assertEquals(partial.exposure(), partial.advance(.5, true, 100).exposure());
    }

    @Test void heatAndGammaDependOnSubmersionAndStage() {
        double heat = DecayHeatModel.INITIAL;
        assertEquals(DecayHeatModel.Stage.HOT, DecayHeatModel.stage(heat));
        assertEquals(heat, DecayHeatModel.step(heat, false, 50000));
        double dry = DecayHeatModel.field(heat, false).gamma();
        assertTrue(DecayHeatModel.field(heat, true).gamma() < dry / 50);
        for (int i = 1; i <= 400; i++) {
            double next = DecayHeatModel.step(heat, true, .05);
            assertTrue(next < heat);
            assertEquals(i / 20.0, DecayHeatModel.wetSeconds(next), 1e-10);
            if (i == 130) assertEquals(DecayHeatModel.Stage.COOLING, DecayHeatModel.stage(next));
            heat = next;
        }
        assertEquals(DecayHeatModel.Stage.COOLED, DecayHeatModel.stage(heat));
        assertEquals(heat, DecayHeatModel.step(1, true, 20), 1e-12);
        assertTrue(DecayHeatModel.field(heat, false).gamma() < dry);
        assertTrue(DecayHeatModel.field(heat, true).gamma() > DecayHeatModel.SEALED_WASTE.gamma());
        assertTrue(DecayHeatModel.SEALED_WASTE.gamma() > 0);
        assertThrows(IllegalArgumentException.class, () -> DecayHeatModel.step(1, true, -1));
    }
}
