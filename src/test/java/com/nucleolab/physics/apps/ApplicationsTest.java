package com.nucleolab.physics.apps;

import com.nucleolab.physics.nuclide.DecayEngine;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.nuclide.RadiationType;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ApplicationsTest {
    @Test void daughterPeaksAndRegrowsWithoutRemovingParent() {
        var fresh = Map.of("mo99", 10000.0);
        double peak = GeneratorElutionModel.firstPeakSeconds();
        assertEquals(80, peak, 1e-10);
        var column = GeneratorElutionModel.grow(fresh, peak);
        for (double t : new double[]{0, 10, peak - 1, peak + 1, 150, 300}) {
            assertTrue(GeneratorElutionModel.grow(fresh, t).getOrDefault("tc99m", 0.0) < column.get("tc99m"));
        }
        var part = GeneratorElutionModel.elute(column, 0.75);
        assertEquals(column.get("mo99"), part.column().get("mo99"));
        assertEquals(column.get("tc99m") * 0.75, part.collected(), 1e-10);
        assertEquals(column.get("tc99m") * 0.25, part.column().get("tc99m"), 1e-10);
        var all = GeneratorElutionModel.elute(column, 1);
        assertEquals(10000, all.collected() + all.column().values().stream().mapToDouble(Double::doubleValue).sum(), 1e-8);
        assertFalse(all.column().containsKey("tc99m"));
        assertTrue(GeneratorElutionModel.grow(all.column(), 30).get("tc99m") > 0);
        assertThrows(IllegalArgumentException.class, () -> GeneratorElutionModel.elute(column, 1.1));
    }

    @Test void interlockRetractsAndRetainsOnlyTheLoadDose() {
        for (var product : IrradiatorModel.Product.values()) {
            var cycle = IrradiatorModel.step(0, 10000, true, product, 1);
            assertTrue(cycle.dose() > 0 && cycle.beamRate() > 0 && !cycle.complete());
            assertTrue(cycle.externalGamma() > 0 && cycle.externalGamma() < cycle.beamRate() * 0.02);
            var open = IrradiatorModel.step(cycle.dose(), 10000, false, product, 100);
            assertEquals(0, open.beamRate());
            assertEquals(0, open.externalGamma());
            assertEquals(cycle.dose(), open.dose());
            assertEquals(0, IrradiatorModel.step(0, 0, true, product, 10).dose());
            var finished = IrradiatorModel.step(open.dose(), 10000, true, product, 10);
            assertTrue(finished.complete());
            assertEquals(0, finished.beamRate());
            assertEquals(product.goal, finished.dose());
        }
    }

    @Test void thermoelectricPowerAndCapsuleFieldsDiffer() {
        var pu = RtgModel.atTime("pu238", 0);
        var sr = RtgModel.atTime("sr90", 0);
        assertEquals(12, pu.fePerTick(), 1e-12);
        assertEquals(8, sr.fePerTick(), 1e-12);
        assertTrue(pu.external().gamma() < sr.external().gamma() / 10);
        assertTrue(sr.external().beta() > 0 && pu.external().alpha() == 0);
        for (var id : new String[]{"pu238", "sr90"}) {
            double previous = Double.POSITIVE_INFINITY;
            double life = NuclideRegistry.require(id).gameHalfLifeSeconds();
            for (int i = 0; i <= 50; i++) {
                var output = RtgModel.atTime(id, i * life / 10);
                assertTrue(output.fePerTick() > 0 && output.fePerTick() < previous);
                assertEquals(0.065, output.fePerTick() / output.heat(), 1e-12);
                previous = output.fePerTick();
            }
            assertEquals(RtgModel.atTime(id, 0).fePerTick() / 2, RtgModel.atTime(id, life).fePerTick(), 1e-12);
        }
    }

    @Test void newChainsReachTheirCorrectEndpointsAndProducePositrons() {
        var end = DecayEngine.step(Map.of("pu238", 1.0, "sr90", 2.0, "f18", 3.0, "na22", 4.0, "i135", 5.0), 1e9);
        assertEquals(1, end.get("pb206"), 1e-10);
        assertEquals(2, end.get("zr90"), 1e-10);
        assertEquals(3, end.get("o18"), 1e-10);
        assertEquals(4, end.get("ne22"), 1e-10);
        assertEquals(5, end.get("ba135"), 1e-10);
        var rates = DecayEngine.instantaneousSourceStrength(Map.of("f18", 1000.0));
        assertEquals(0.9673 * DecayEngine.activityBq("f18", 1000), rates.get(RadiationType.BETA_PLUS), 1e-10);
        assertEquals(2 * rates.get(RadiationType.BETA_PLUS), rates.get(RadiationType.GAMMA), 1e-10);
    }
}
