package com.nucleolab.physics.radiation;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.radiation.ShieldingProfile.*;
import static org.junit.jupiter.api.Assertions.*;

class DoseCalculatorTest {
    private static final DoseBreakdown UNIT = new DoseBreakdown(1, 1, 1, 1);
    private static final Vec3d START = new Vec3d(0.5, 0.5, 0.5);

    private static DoseBreakdown ray(Vec3d a, Vec3d b, ShieldingLookup lookup) {
        return DoseCalculator.from(new PointRadiationSource(a, UNIT), b, lookup);
    }

    @Test
    void inverseSquareIncludesFiniteOriginAndIsotropy() {
        assertEquals(UNIT, ray(START, START, (x, y, z) -> fail("Zero distance visited a cell")));
        for (var target : List.of(new Vec3d(5.5, 0.5, 0.5), new Vec3d(0.5, -2.5, 4.5))) {
            assertEquals(1.0 / 26, ray(START, target, (x, y, z) -> VACUUM).gamma(), 1e-15);
        }
    }

    @Test
    void partialVoxelsAndNegativeDirectionUseActualLengths() {
        var left = new Vec3d(-1.25, 2, -3);
        var right = new Vec3d(1.5, 2, -3);
        ShieldingLookup layers = (x, y, z) -> switch (x) {
            case -2 -> LEAD;
            case -1 -> AIR;
            case 0 -> WOOD;
            case 1 -> GLASS;
            default -> fail("Unexpected voxel " + x);
        };
        double expected = Math.exp(-(0.25 * 2.6 + 0.005 + 0.05 + 0.5 * 0.18)) / (1 + 2.75 * 2.75);
        assertEquals(expected, ray(left, right, layers).gamma(), 1e-15);
        assertEquals(expected, ray(right, left, layers).gamma(), 1e-15);
    }

    @Test
    void cornerTiesAndStartingOnNegativeBoundarySkipNonTraversedVoxels() {
        var visited = new ArrayList<Integer>();
        var result = ray(new Vec3d(2, 2, 2), new Vec3d(-1, -1, -1), (x, y, z) -> {
            assertEquals(x, y);
            assertEquals(x, z);
            visited.add(x);
            return WATER;
        });
        assertEquals(List.of(1, 0, -1), visited);
        assertEquals(Math.exp(-1.4 * Math.sqrt(27)) / 28, result.neutron(), 1e-15);
    }

    @Test
    void uniformMediaMatchAnalyticSolutionForAllChannels() {
        var end = new Vec3d(4.25, -1.3, 2.5);
        double d = Math.sqrt(START.distanceSquared(end));
        for (var m : List.of(AIR, GLASS, LEAD, LEAD_GLASS, WATER, CONCRETE, WOOD)) {
            var dose = ray(START, end, (x, y, z) -> m);
            assertEquals(Math.exp(-d * m.muAlpha()) / (1 + d * d), dose.alpha(), 1e-15);
            assertEquals(Math.exp(-d * m.muBeta()) / (1 + d * d), dose.beta(), 1e-15);
            assertEquals(Math.exp(-d * m.muGamma()) / (1 + d * d), dose.gamma(), 1e-15);
            assertEquals(Math.exp(-d * m.muNeutron()) / (1 + d * d), dose.neutron(), 1e-15);
        }
    }

    @Test
    void sourcesAddOverBackgroundAndClothingIsNotADeepShield() {
        var source = new PointRadiationSource(START, UNIT);
        var combined = DoseCalculator.total(List.of(source, source), START, (x, y, z) -> AIR);
        assertEquals(8.09, combined.doseForSeconds(3600), 1e-12);
        var clothed = combined.withProtectiveClothing(4);
        assertTrue(clothed.alpha() < combined.alpha() && clothed.beta() < combined.beta());
        assertEquals(combined.gamma(), clothed.gamma());
        assertEquals(combined.neutron(), clothed.neutron());
        assertEquals(DoseBand.BACKGROUND, DoseBreakdown.BACKGROUND.band());
        assertEquals(DoseBand.CRITICAL, DoseBand.at(100));
    }
    @Test
    void badgeProjectsPersonalBudgetWithActualArmor() {
        var rate = new DoseBreakdown(0, 0, 10, 0);
        assertEquals(10, rate.hoursToTarget(0, 100));
        assertEquals(2, rate.hoursToTarget(80, 100));
        assertEquals(0, rate.hoursToTarget(101, 100));
        assertEquals(0, DoseBreakdown.ZERO.hoursToTarget(100, 100));
        assertEquals(Double.POSITIVE_INFINITY, DoseBreakdown.ZERO.hoursToTarget(0, 100));
        assertThrows(IllegalArgumentException.class, () -> rate.hoursToTarget(Double.NaN, 100));
        var armor = UNIT.withAdvancedArmor(0, 3);
        assertEquals(0.3625, armor.gamma(), 1e-9);
        assertEquals(0.4375, armor.neutron(), 1e-9);
        assertEquals(20 / 3.625, rate.withAdvancedArmor(0, 3).hoursToTarget(80, 100), 1e-9);
    }
}
