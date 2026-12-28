package com.nucleolab.physics.plant;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Full 2.0.0 warm single-thread kernel benchmark running ALL ELEVEN real-world nuclear reactor
 * archetypes (PWR, BWR, PHWR, VHTR, RBMK, TMSR, MSFR, SFR, LFR, GFR, SCWR) plus 11 power islands
 * simultaneously per tick with exact deterministic replay verification.
 */
class AllElevenPlantsPerformanceTest {
    private static final int SAMPLES = 3000;

    private record Entry(PlantAssemblySpec spec, ClassifiedReactor classified, ModularReactorControl control) {}

    private static final List<Entry> FLEET = List.of(
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                    FuelRoute.LEU_OXIDE, LoopTopology.DUAL_STEAM_GENERATOR, true, true, true, false, false, false, true, 5, true, false), 0.20),
            entry(new PlantAssemblySpec(5, 13, 5, 4, 0, 1, ModeratorType.LIGHT_WATER, CoolantType.PRESSURIZED_WATER,
                    FuelRoute.LEU_OXIDE, LoopTopology.INTEGRAL_PASSIVE, true, false, true, false, false, false, true, 4, true, false, false, false, false, true), 0.16),
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.BOILING_WATER,
                    FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false, true, 5, true, false), 0.20),
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.HEAVY_WATER, CoolantType.HEAVY_WATER,
                    FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false, true, 5, true, false, true, false, false), 0.22),
            entry(new PlantAssemblySpec(9, 13, 25, 24, 0, 9, ModeratorType.GRAPHITE, CoolantType.CARBON_DIOXIDE,
                    FuelRoute.NATURAL_URANIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false, true, 5, true, false, true, false, false), 0.22),
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.GRAPHITE, CoolantType.HELIUM_GAS,
                    FuelRoute.TRISO_PEBBLE, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false, true, 5, true, false, false, true, false), 0.21),
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.GRAPHITE, CoolantType.BOILING_WATER,
                    FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, false, true, false, false, false, false, true, 5, true, false), 0.24),
            entry(new PlantAssemblySpec(7, 11, 10, 8, 6, 5, ModeratorType.GRAPHITE, CoolantType.MOLTEN_SALT,
                    FuelRoute.THORIUM_MOLTEN_SALT, LoopTopology.SALT_DRAIN_LOOP, false, true, true, false, true, true, true, 5, true, false), 0.20),
            entry(new PlantAssemblySpec(7, 11, 10, 0, 8, 5, ModeratorType.NONE, CoolantType.MOLTEN_SALT,
                    FuelRoute.THORIUM_MOLTEN_SALT, LoopTopology.SALT_DRAIN_LOOP, false, true, true, false, true, true, true, 5, true, false), 0.25),
            entry(new PlantAssemblySpec(7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.LIQUID_SODIUM,
                    FuelRoute.MOX_PLUTONIUM, LoopTopology.TRIPLE_INTERMEDIATE_LOOP, false, true, true, true, false, false, true, 5, true, false), 0.24),
            entry(new PlantAssemblySpec(7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.LEAD_BISMUTH,
                    FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false, true, 5, true, false, false, false, true), 0.24),
            entry(new PlantAssemblySpec(7, 11, 10, 0, 10, 5, ModeratorType.NONE, CoolantType.HELIUM_GAS,
                    FuelRoute.MOX_PLUTONIUM, LoopTopology.DUAL_STEAM_GENERATOR, false, true, true, false, false, false, true, 5, true, false, false, true, false), 0.25),
            entry(new PlantAssemblySpec(7, 11, 12, 12, 0, 5, ModeratorType.LIGHT_WATER, CoolantType.SUPERCRITICAL_WATER,
                    FuelRoute.LEU_OXIDE, LoopTopology.DIRECT_SINGLE, true, true, false, false, false, false, true, 5, true, false), 0.20)
    );

    private static Entry entry(PlantAssemblySpec spec, double rod) {
        return new Entry(spec, ReactorClassifier.classify(spec),
                new ModularReactorControl(rod, 1.0, false, true, false, true, false));
    }

    private record FleetSnap(ModularReactorState[] cores, PowerIslandState[] islands) {
        boolean sameAs(FleetSnap other) {
            return Arrays.equals(cores, other.cores) && Arrays.equals(islands, other.islands);
        }
    }

    private static FleetSnap cold() {
        var cores = new ModularReactorState[FLEET.size()];
        var islands = new PowerIslandState[FLEET.size()];
        Arrays.fill(cores, ModularReactorState.COLD);
        Arrays.fill(islands, PowerIslandState.IDLE);
        return new FleetSnap(cores, islands);
    }

    private static FleetSnap step(FleetSnap prev) {
        var nextCores = new ModularReactorState[FLEET.size()];
        var nextIslands = new PowerIslandState[FLEET.size()];
        for (int i = 0; i < FLEET.size(); i++) {
            var e = FLEET.get(i);
            nextCores[i] = ModularReactorSimulator.step(prev.cores[i], e.spec, e.classified, e.control, 0.25);
            nextIslands[i] = PowerIslandSimulator.step(prev.islands[i], e.spec, e.classified, nextCores[i], 1.0, 0.25);
        }
        return new FleetSnap(nextCores, nextIslands);
    }

    @Test
    void allElevenArchetypesWarmTickAndExactReplay() {
        assertEquals(ReactorArchetype.CATALOG.size(), FLEET.size());
        for (int i = 0; i < FLEET.size(); i++) {
            assertEquals(ReactorArchetype.CATALOG.get(i), FLEET.get(i).classified.archetype(),
                    "Fleet index " + i + " archetype mismatch");
            assertTrue(FLEET.get(i).classified.operable(), "Fleet index " + i + " must be operable");
        }

        var start = cold();
        var warm = start;
        for (int i = 0; i < 2000; i++) warm = step(warm);
        for (int i = 0; i < FLEET.size(); i++) {
            assertTrue(warm.cores[i].thermalPowerMW() > 20.0 && !warm.cores[i].scramLatched(),
                    "Archetype " + FLEET.get(i).classified.archetype() + " failed steady run");
        }

        var snaps = new FleetSnap[SAMPLES];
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
            assertTrue(snaps[i].sameAs(state), "Replay divergence at step " + i);
        }

        Arrays.sort(ns);
        double mean = Arrays.stream(ns).average().orElseThrow() / 1e6;
        double p50 = ns[SAMPLES / 2 - 1] / 1e6;
        double p95 = ns[SAMPLES * 95 / 100 - 1] / 1e6;
        double p99 = ns[SAMPLES * 99 / 100 - 1] / 1e6;
        double max = ns[SAMPLES - 1] / 1e6;
        System.out.printf(Locale.ROOT,
                "NucleoLab 13-plant warm tick (ALL 13 archetypes + 13 turbines) n=%d mean=%.6f ms p50=%.6f ms p95=%.6f ms p99=%.6f ms max=%.6f ms%n",
                SAMPLES, mean, p50, p95, p99, max);
        assertTrue(mean < 5.0 && p95 < 5.0, "13-plant kernel workload exceeded 5 ms budget");
    }
}
