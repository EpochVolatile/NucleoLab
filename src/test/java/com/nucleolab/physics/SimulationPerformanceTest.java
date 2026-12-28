package com.nucleolab.physics;

import com.nucleolab.physics.fusion.FusionFuel;
import com.nucleolab.physics.fusion.TokamakConfig;
import com.nucleolab.physics.fusion.TokamakControlInput;
import com.nucleolab.physics.fusion.TokamakSimulator;
import com.nucleolab.physics.fusion.TokamakState;
import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.physics.radiation.PointRadiationSource;
import com.nucleolab.physics.radiation.ShieldingProfile;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.physics.reactor.ReactorControlInput;
import com.nucleolab.physics.reactor.ReactorGrid;
import com.nucleolab.physics.reactor.ReactorSimulator;
import com.nucleolab.physics.reactor.ReactorState;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** Warm single-thread workload. Rendering, networking, world access and chunk ticking are outside this timing. */
class SimulationPerformanceTest {
    private static final int SAMPLES = 3000;
    private final ReactorSimulator pool = new ReactorSimulator(ReactorGrid.rows("#G#", "GFG", "#C#"));
    private final ReactorControlInput control = new ReactorControlInput(.05, false, true, ReactorSimulator.POOL_COOLING);
    private final TokamakControlInput pulse = new TokamakControlInput(FusionFuel.DT, 20, 5, 1, true);
    private final List<PointRadiationSource> sources = sources();

    private record Tick(DoseBreakdown dose, ReactorState reactor, TokamakState plasma) {}

    private static List<PointRadiationSource> sources() {
        var points = new ArrayList<PointRadiationSource>();
        var random = new Random(7003);
        for (int i = 0; i < 100; i++) {
            double a = random.nextDouble() * 2 * Math.PI;
            double r = 10 + 10 * random.nextDouble();
            var pos = new Vec3d(r*Math.cos(a), random.nextDouble(-8, 8), r*Math.sin(a));
            points.add(new PointRadiationSource(pos, new DoseBreakdown(25, 60, 90 + i, 20)));
        }
        return List.copyOf(points);
    }

    private static ShieldingProfile material(int x, int y, int z) {
        if (Math.abs(y) == 3) return ShieldingProfile.CONCRETE;
        if (Math.abs(x) == 5) return ShieldingProfile.WATER;
        if (Math.abs(z) == 6) return x > 0 ? ShieldingProfile.LEAD : ShieldingProfile.GLASS;
        return ShieldingProfile.AIR;
    }

    private Tick advance(Tick old, int i) {
        var detector = new Vec3d(.125 + i % 17 / 16., .8 + i % 5 * .1, .45 - i % 7 * .15);
        var dose = DoseCalculator.total(sources, detector, SimulationPerformanceTest::material);
        return new Tick(dose, pool.step(old.reactor, control, true, .05),
                TokamakSimulator.step(old.plasma, TokamakConfig.COMPLETE, pulse, .05));
    }

    @Test void combinedWarmTickAndExactReplay() {
        var start = new Tick(DoseBreakdown.ZERO, pool.step(ReactorState.cold(), control, true, 260), TokamakState.COLD);
        var warm = start;
        for (int i = 0; i < 2000; i++) warm = advance(warm, i);
        assertTrue(warm.reactor.inTeachingBand() && warm.plasma.breakeven());
        assertTrue(warm.dose.neutron() > DoseBreakdown.BACKGROUND.neutron());
        var ticks = new Tick[SAMPLES];
        var ns = new long[SAMPLES];
        var state = start;
        for (int i = 0; i < SAMPLES; i++) {
            long begin = System.nanoTime();
            state = advance(state, i);
            ns[i] = System.nanoTime() - begin;
            ticks[i] = state;
        }
        // Compare every field outside the timing loop, including changing detector positions and the startup transient.
        state = start;
        for (int i = 0; i < SAMPLES; i++) {
            state = advance(state, i);
            assertEquals(ticks[i], state);
        }
        assertNotEquals(ticks[0].dose, ticks[1].dose);
        Arrays.sort(ns);
        double mean = Arrays.stream(ns).average().orElseThrow() / 1e6;
        double p50 = ns[SAMPLES/2 - 1] / 1e6, p95 = ns[SAMPLES*95/100 - 1] / 1e6;
        System.out.printf(Locale.ROOT, "NucleoLab warm tick (100 sources + reactor + tokamak) n=%d mean=%.6f ms "
                        + "p50=%.6f ms p95=%.6f ms p99=%.6f ms max=%.6f ms, p95=%.3f%% of 50 ms%n",
                SAMPLES, mean, p50, p95, ns[SAMPLES*99/100 - 1]/1e6, ns[SAMPLES-1]/1e6, p95 * 2);
        // Budget the workload at a tenth of a tick. A JVM pause is visible in max but does not define throughput.
        assertTrue(mean < 5 && p95 < 5, "Combined kernel workload exceeded 5 ms of the 50 ms tick budget");
    }
}
