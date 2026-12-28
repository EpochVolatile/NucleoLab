package com.nucleolab.physics.particle;

import com.nucleolab.physics.nuclide.NuclideRegistry;
import com.nucleolab.physics.particle.CyclotronModel.Ion;
import com.nucleolab.physics.particle.CyclotronModel.Target;
import com.nucleolab.physics.particle.RutherfordScatteringModel.Foil;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.particle.CyclotronModel.*;
import static com.nucleolab.physics.particle.RutherfordScatteringModel.*;
import static org.junit.jupiter.api.Assertions.*;

class AcceleratorTest {
    @Test void resonanceAtTheCyclotronFrequencyAndHalfWidth() {
        assertEquals(15.245, frequencyMHz(Ion.PROTON, 1), 0.002);
        assertEquals(7.626, frequencyMHz(Ion.DEUTERON, 1), 0.002);
        for (var ion : Ion.values()) {
            double fc = frequencyMHz(ion, 1.1);
            var peak = beam(ion, 1.1, fc);
            assertEquals(1, peak.efficiency());
            assertEquals(maximumEnergyMeV(ion, 1.1, RADIUS_METRES), peak.energyMeV());
            assertEquals(4 * peak.energyMeV(), maximumEnergyMeV(ion, 1.1, 2 * RADIUS_METRES), 1e-10);
            for (double d : new double[]{-.36, .36, -1.3, 2.0, .001, -.001}) {
                var off = beam(ion, 1.1, fc + d);
                assertTrue(off.energyMeV() < peak.energyMeV());
                assertEquals(1 / (1 + Math.pow(d / WIDTH_MHZ, 2)), off.efficiency(), 1e-12);
            }
            for (var pt : orbit(peak)) assertTrue(Math.abs(pt.x()) <= 1 && Math.abs(pt.z()) <= 1);
        }
    }

    @Test void onlyMatchingIonsAboveTheGameMinimumSynthesizeRegisteredProducts() {
        for (var target : Target.values()) {
            var ion = target.ion;
            var peak = beam(ion, 1, frequencyMHz(ion, 1));
            assertEquals(target.output, peak.product(target).orElseThrow());
            assertTrue(NuclideRegistry.core().contains(NuclideRegistry.require(target.output)));
            assertTrue(beam(ion, .1, frequencyMHz(ion, .1)).product(target).isEmpty());
            assertTrue(beam(ion, 1, 1).product(target).isEmpty());
            assertTrue(beam(Ion.ALPHA, 1, frequencyMHz(Ion.ALPHA, 1)).product(target).isEmpty());
            assertTrue(new Beam(ion, 1, 1, Math.nextDown(target.gameMinimumMeV)).product(target).isEmpty());
            assertTrue(new Beam(ion, 1, 1, target.gameMinimumMeV).product(target).isPresent());
            assertTrue(target.gameMinimumMeV >= target.thresholdMeV);
        }
        assertEquals(0, beam(Ion.PROTON, 0, 0).energyMeV());
    }

    @Test void exactAngularLawAndIntegratedBackscatterScaleWithZSquared() {
        double previous = -1;
        double gold = backProbability(Foil.GOLD);
        for (var foil : Foil.values()) {
            double[] p = probabilities(foil, ALPHA_MEV);
            assertEquals(1, Arrays.stream(p).sum(), 1e-12);
            assertTrue(p[0] >= .8);
            double back = backProbability(foil);
            assertTrue(back > previous);
            assertEquals(gold * Math.pow(foil.z / 79.0, 2), back, 1e-14);
            previous = back;
            if (foil == Foil.NONE) continue;
            double last = Double.POSITIVE_INFINITY;
            for (int theta = 10; theta <= 170; theta += 10) {
                double w = weight(foil, ALPHA_MEV, theta);
                assertTrue(w < last);
                assertEquals(Math.pow(foil.z / ALPHA_MEV, 2),
                        w * Math.pow(Math.sin(Math.toRadians(theta) / 2), 4), 1e-10);
                assertEquals(w / 4, weight(foil, ALPHA_MEV * 2, theta), 1e-10);
                last = w;
            }
        }
    }

    private static double backProbability(Foil foil) {
        return Arrays.stream(probabilities(foil, ALPHA_MEV), 10, BINS).sum();
    }

    @Test void reproducibleIncidentPulsesIncludeRareLargeAngles() {
        int n = 400000;
        var gold = sample(Foil.GOLD, ALPHA_MEV, n, 1911);
        var iron = sample(Foil.IRON, ALPHA_MEV, n, 1911);
        var none = sample(Foil.NONE, ALPHA_MEV, n, 1911);
        assertEquals(gold, sample(Foil.GOLD, ALPHA_MEV, n, 1911));
        assertEquals(n, gold.total());
        assertEquals(n, none.forward());
        assertEquals(0, none.backscatter());
        assertTrue(gold.forward() > n * .8 && gold.backscatter() < n * .002);
        assertTrue(gold.backscatter() > iron.backscatter() && iron.backscatter() > 0);
        assertTrue(sample(Foil.GOLD, ALPHA_MEV, PULSE_SIZE, 1911).backscatter() > 0);
    }
}
