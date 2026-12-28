package com.nucleolab.physics.particle;

import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.particle.CloudChamberTrackSolver.*;
import static com.nucleolab.physics.particle.ParticleSpecies.*;
import static org.junit.jupiter.api.Assertions.*;

class CloudChamberTrackSolverTest {
    @Test void chargeAndFieldReverseWithExactlyEqualCurvatureMagnitude() {
        for (double energy : new double[]{0.1, 0.5, 1.0, 3.0, 20.0}) {
            for (double b : new double[]{-2, -0.5, 0.25, 1.5}) {
                double k = curvature(ELECTRON, energy, b);
                assertEquals(-0.3 * b / Math.sqrt(energy * energy + 2 * energy * ELECTRON.massMeV), k, 1e-14);
                assertEquals(-k, curvature(POSITRON, energy, b));
                assertEquals(-k, curvature(ELECTRON, energy, -b));
                assertTrue(Math.abs(curvature(ALPHA, energy, b)) < Math.abs(k) * 0.12);
            }
        }
        for (var s : ParticleSpecies.values()) assertEquals(0, trace(s, 0, 5L).signedCurvature());
        assertEquals(0, field(0));
        assertEquals(0.5, field(1));
        assertEquals(2, field(9));
        assertEquals(-2, field(-9));
        assertThrows(IllegalArgumentException.class, () -> trace(ELECTRON, 0, 1, 1));
    }

    @Test void boundsReproducibilityAndThroughGoingMuons() {
        for (var s : ParticleSpecies.values()) for (int coil = -4; coil <= 4; coil++) {
            for (long seed = 1; seed < 40; seed++) {
                var track = trace(s, field(coil), seed);
                assertEquals(track, trace(s, field(coil), seed));
                assertTrue(track.points().size() > 8);
                for (var p : track.points()) assertTrue(Math.abs(p.x()) <= 1 && Math.abs(p.z()) <= 1);
                if (s == COSMIC_MUON) {
                    assertEquals(-1, track.points().getFirst().x());
                    assertEquals(1, track.points().getLast().x(), 1e-10);
                }
            }
        }
        assertEquals(-trace(COSMIC_MUON, 0.5, 1).signedCurvature(), trace(COSMIC_MUON, 0.5, 2).signedCurvature());
    }

    @Test void distinctWidthsRangesAndGeometricalBends() {
        assertTrue(ALPHA.width > 2 * ELECTRON.width && ELECTRON.jitter > ALPHA.jitter);
        assertTrue(ALPHA.range < ELECTRON.range / 2);
        assertTrue(Math.abs(trace(ALPHA, .5, 6).signedCurvature())
                < Math.abs(trace(ELECTRON, .5, 6).signedCurvature()) / 50);
        for (int seed = 0; seed < 50; seed++) {
            assertTrue(turn(trace(ELECTRON, .5, seed)) < 0);
            assertTrue(turn(trace(POSITRON, .5, seed)) > 0);
            assertTrue(turn(trace(POSITRON, -.5, seed)) < 0);
        }
    }

    private static double turn(ParticleTrack track) {
        var pts = track.points();
        double turn = 0;
        for (int i = 2; i < pts.size(); i++) {
            var a = pts.get(i - 2);
            var b = pts.get(i - 1);
            var c = pts.get(i);
            turn += (b.x() - a.x()) * (c.z() - b.z()) - (b.z() - a.z()) * (c.x() - b.x());
        }
        return turn;
    }
}
