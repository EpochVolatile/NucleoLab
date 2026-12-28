package com.nucleolab.physics.plant;

import java.util.Arrays;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Warm single-thread kernel benchmark running all four flagship Part 1 monumental plants
 * (PWR, BWR, Thorium MSR, Fast SFR) + four power islands simultaneously per tick.
 */
class PlantPerformanceTest {
    private static final int SAMPLES = 3000;

    private record PlantSnap(ModularReactorState pwr, PowerIslandState pwrI,
                             ModularReactorState bwr, PowerIslandState bwrI,
                             ModularReactorState msr, PowerIslandState msrI,
                             ModularReactorState sfr, PowerIslandState sfrI) {}

    private static final PlantAssemblySpec PWR_SPEC = new PlantAssemblySpec(
            7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
            FuelRoute.LEU_OXIDE, LoopTopology.DUAL_STEAM_GENERATOR, true, true, true, false, false, false, true, 5, true, false);
    private static final PlantAssemblySpec BWR_SPEC = new PlantAssemblySpec(
            7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.BOILING_WATER,
            FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false, true, 5, true, false);
    private static final PlantAssemblySpec MSR_SPEC = new PlantAssemblySpec(
            7, 11, 10, 8, 6, 5, ModeratorType.GRAPHITE, CoolantType.MOLTEN_SALT,
            FuelRoute.THORIUM_MOLTEN_SALT, LoopTopology.SALT_DRAIN_LOOP, false, true, true, false, true, true, true, 5, true, false);
    private static final PlantAssemblySpec SFR_SPEC = new PlantAssemblySpec(
            7, 11, 12, 0, 10, 5, ModeratorType.NONE, CoolantType.LIQUID_SODIUM,
            FuelRoute.MOX_PLUTONIUM, LoopTopology.TRIPLE_INTERMEDIATE_LOOP, false, true, true, true, false, false, true, 5, true, false);

    private static final ClassifiedReactor PWR_C = ReactorClassifier.classify(PWR_SPEC);
    private static final ClassifiedReactor BWR_C = ReactorClassifier.classify(BWR_SPEC);
    private static final ClassifiedReactor MSR_C = ReactorClassifier.classify(MSR_SPEC);
    private static final ClassifiedReactor SFR_C = ReactorClassifier.classify(SFR_SPEC);

    private static final ModularReactorControl C_PWR = new ModularReactorControl(0.20, 1.0, false, true, false, true);
    private static final ModularReactorControl C_BWR = new ModularReactorControl(0.20, 1.0, false, true, false, true);
    private static final ModularReactorControl C_MSR = new ModularReactorControl(0.22, 1.0, false, true, false, true);
    private static final ModularReactorControl C_SFR = new ModularReactorControl(0.26, 1.0, false, true, false, true);

    private static PlantSnap step(PlantSnap s) {
        var p = ModularReactorSimulator.step(s.pwr, PWR_SPEC, PWR_C, C_PWR, 0.25);
        var pI = PowerIslandSimulator.step(s.pwrI, PWR_SPEC, PWR_C, p, 1.0, 0.25);
        var b = ModularReactorSimulator.step(s.bwr, BWR_SPEC, BWR_C, C_BWR, 0.25);
        var bI = PowerIslandSimulator.step(s.bwrI, BWR_SPEC, BWR_C, b, 1.0, 0.25);
        var m = ModularReactorSimulator.step(s.msr, MSR_SPEC, MSR_C, C_MSR, 0.25);
        var mI = PowerIslandSimulator.step(s.msrI, MSR_SPEC, MSR_C, m, 1.0, 0.25);
        var f = ModularReactorSimulator.step(s.sfr, SFR_SPEC, SFR_C, C_SFR, 0.25);
        var fI = PowerIslandSimulator.step(s.sfrI, SFR_SPEC, SFR_C, f, 1.0, 0.25);
        return new PlantSnap(p, pI, b, bI, m, mI, f, fI);
    }

    @Test
    void fourMonumentalPlantsWarmTickAndExactReplay() {
        var start = new PlantSnap(ModularReactorState.COLD, PowerIslandState.IDLE,
                ModularReactorState.COLD, PowerIslandState.IDLE,
                ModularReactorState.COLD, PowerIslandState.IDLE,
                ModularReactorState.COLD, PowerIslandState.IDLE);
        var warm = start;
        for (int i = 0; i < 2000; i++) warm = step(warm);
        assertTrue(warm.pwrI.electricalFePerTick() > 300.0 && warm.bwrI.bwrTurbineN16Gamma() > 5.0);
        assertTrue(warm.msrI.electricalFePerTick() > 250.0 && warm.sfr.breedingRatio() > 1.05);

        var snaps = new PlantSnap[SAMPLES];
        var ns = new long[SAMPLES];
        var state = start;
        for (int i = 0; i < SAMPLES; i++) {
            long begin = System.nanoTime();
            state = step(state);
            ns[i] = System.nanoTime() - begin;
            snaps[i] = state;
        }
        state = start;
        for (int i = 0; i < SAMPLES; i++) {
            state = step(state);
            assertEquals(snaps[i], state);
        }
        Arrays.sort(ns);
        double mean = Arrays.stream(ns).average().orElseThrow() / 1e6;
        double p50 = ns[SAMPLES / 2 - 1] / 1e6;
        double p95 = ns[SAMPLES * 95 / 100 - 1] / 1e6;
        double p99 = ns[SAMPLES * 99 / 100 - 1] / 1e6;
        double max = ns[SAMPLES - 1] / 1e6;
        System.out.printf(Locale.ROOT,
                "NucleoLab 4-plant warm tick (PWR+BWR+MSR+SFR + 4 turbines) n=%d mean=%.6f ms p50=%.6f ms p95=%.6f ms p99=%.6f ms max=%.6f ms%n",
                SAMPLES, mean, p50, p95, p99, max);
        assertTrue(mean < 5.0 && p95 < 5.0, "4-plant kernel workload exceeded 5 ms budget");
    }
}
