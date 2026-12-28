package com.nucleolab.physics.fusionlab;

import java.util.Arrays;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Warm-JVM benchmark concurrently stepping all 7 live MCF experimental facilities plus
 * Laser ICF, Z-Pinch, and CRAFT engineering evaluations for 3,000 timed ticks with exact replay.
 */
class FusionPerformanceTest {
    private static final int WARMUP = 2_000;
    private static final int SAMPLES = 3_000;

    @Test
    void allTenFusionExperimentalRoutesWarmTickAndExactReplay() {
        var specs = new McfFacilitySpec[]{
                McfFacilitySpec.iterReference(),
                McfFacilitySpec.eastReference(),
                McfFacilitySpec.sparcReference(),
                McfFacilitySpec.jtextReference(),
                McfFacilitySpec.stellaratorReference(),
                McfFacilitySpec.sphericalTokamakReference(),
                McfFacilitySpec.rfpReference(),
                McfFacilitySpec.mirrorReference()
        };
        var inputs = new McfControlInput[]{
                new McfControlInput(FusionPlasmaFuel.DT, 5.3, 50.0, 1.0, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 3.5, 25.0, 0.7, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DT, 11.8, 25.0, 1.8, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 2.0, 10.0, 0.5, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 3.0, 35.0, 1.0, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 1.15, 18.0, 1.1, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 0.8, 10.0, 0.5, 1.0, true),
                new McfControlInput(FusionPlasmaFuel.DD, 2.0, 15.0, 0.6, 6.0, true)
        };

        // Warm up JVM
        var states = initStates(specs, inputs);
        for (int s = 0; s < WARMUP; s++) {
            stepAll(specs, inputs, states, s);
        }

        // Timed run
        states = initStates(specs, inputs);
        long[] nanos = new long[SAMPLES];
        double[] checksums = new double[SAMPLES];
        for (int s = 0; s < SAMPLES; s++) {
            long t0 = System.nanoTime();
            double sum = stepAll(specs, inputs, states, s);
            nanos[s] = System.nanoTime() - t0;
            checksums[s] = sum;
        }

        // Exact deterministic replay outside timer
        var replay = initStates(specs, inputs);
        for (int s = 0; s < SAMPLES; s++) {
            assertEquals(checksums[s], stepAll(specs, inputs, replay, s), 0.0, "Non-deterministic step " + s);
        }

        Arrays.sort(nanos);
        long total = 0;
        for (long n : nanos) total += n;
        double meanMs = (total / (double) SAMPLES) / 1e6;
        double p50Ms = nanos[(int) (SAMPLES * 0.50)] / 1e6;
        double p95Ms = nanos[(int) (SAMPLES * 0.95)] / 1e6;
        double p99Ms = nanos[(int) (SAMPLES * 0.99)] / 1e6;
        double maxMs = nanos[SAMPLES - 1] / 1e6;

        System.out.printf(Locale.ROOT,
                "NucleoLab 10-fusion-facility warm tick (8 MCF + ICF + CRAFT) n=%d mean=%.6f ms p50=%.6f ms p95=%.6f ms p99=%.6f ms max=%.6f ms%n",
                SAMPLES, meanMs, p50Ms, p95Ms, p99Ms, maxMs);
        assertTrue(meanMs < 2.0, "Mean fusion tick must stay far under 50 ms budget, got " + meanMs);
        assertTrue(p95Ms < 5.0, "P95 fusion tick too high: " + p95Ms);
    }

    private static McfFacilityState[] initStates(McfFacilitySpec[] specs, McfControlInput[] inputs) {
        var states = new McfFacilityState[specs.length];
        for (int i = 0; i < specs.length; i++) {
            states[i] = McfFacilitySimulator.step(McfFacilityState.idle(), specs[i], inputs[i], 5.0);
        }
        return states;
    }

    private static double stepAll(McfFacilitySpec[] specs, McfControlInput[] inputs,
                                  McfFacilityState[] states, int tick) {
        double sum = 0.0;
        for (int i = 0; i < specs.length; i++) {
            states[i] = McfFacilitySimulator.step(states[i], specs[i], inputs[i], 0.05);
            sum += states[i].temperatureKeV() + states[i].qPlasma() + states[i].betaPercent();
        }
        if ((tick & 15) == 0) {
            var laser = IcfPulseSimulator.fireLaserShot(2.05, 16, IcfPulseSimulator.LaserDriveMode.INDIRECT_HOHLRAUM, FusionPlasmaFuel.DT);
            var z = IcfPulseSimulator.fireZPinchShot(24.0, 1.0, FusionPlasmaFuel.DT);
            var craft = CraftTestbedSimulator.evaluate(52.0, true, 15.0, 1.2, 12);
            sum += laser.qTarget() + z.pinchPressureMBar() + craft.tritiumBreedingRatio();
        }
        return sum;
    }
}
