package com.nucleolab.physics.nuclide;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.nuclide.NuclideRegistry.require;
import static org.junit.jupiter.api.Assertions.*;

class DecayEngineTest {
    @Test
    void terminalGameStatesCanHaveFiniteMeasuredHalfLives() {
        for (String id : List.of("ge76", "xe136", "bi209", "ca48")) {
            assertTrue(require(id).stable());
            assertNotEquals("∞", require(id).realHalfLifeDisplay());
        }
    }

    @Test
    void chartContainsExactlyTheRequestedCore() {
        assertEquals(Set.of("u238", "th234", "pa234", "u234", "th230", "ra226", "rn222", "po218",
                "pb210", "pb206", "u235", "u239", "np239", "pu239", "th232", "k40", "c14", "co60",
                "cs137", "i131", "xe135", "mo99", "tc99m", "tc99", "pu238", "sr90", "f18", "na22", "i135",
                "pa233", "u233", "n16", "h3", "am241", "fe55", "au198", "la138",
                "mn56", "cf252", "eu152", "lu177", "ga68", "c11", "at211",
                "xe136", "sn132", "gd157", "pu240", "sm149", "ni56", "cm244", "kr85",
                "ac225", "gd155", "be10", "co57", "bi209", "ar39", "li11", "fe56", "po210", "ir192", "li6", "he4", "al26", "pu244", "ni58", "b10", "be7", "co56", "li7", "w184", "ge76", "xe131", "ca48", "h1", "h2", "he3", "c12", "th229"),
                NuclideRegistry.core().stream().map(NuclideSpec::id).collect(Collectors.toSet()));
        assertTrue(require("u233").fissile());
        assertEquals("np237", require("am241").branches().get(0).daughterId());
        assertEquals("pa233", require("np237").branches().get(0).daughterId());
        assertEquals("mn55", require("fe55").branches().get(0).daughterId());
        assertEquals("hg198", require("au198").branches().get(0).daughterId());
        assertEquals("ba138", require("la138").branches().get(0).daughterId());
        assertEquals("ce138", require("la138").branches().get(1).daughterId());
        assertTrue(require("tc99m").metastable());
        assertFalse(require("pa234").metastable());
        assertTrue(require("pa234m").metastable());
    }

    @Test
    void allBranchesConserveNucleonNumberAndCharge() {
        for (var parent : NuclideRegistry.all().values()) {
            double ratio = 0;
            for (var branch : parent.branches()) {
                var daughter = require(branch.daughterId());
                int deltaA = daughter.massNumberA() - parent.massNumberA();
                int deltaZ = daughter.atomicNumberZ() - parent.atomicNumberZ();
                int expectedZ = switch (branch.mode()) {
                    case ALPHA -> -2;
                    case BETA_MINUS -> 1;
                    case BETA_PLUS, ELECTRON_CAPTURE -> -1;
                    case STABLE, ISOMERIC_TRANSITION -> 0;
                    case SPONTANEOUS_FISSION -> throw new AssertionError("Fission requires a multi-product model");
                };
                assertEquals(expectedZ, deltaZ, parent.id());
                assertEquals(branch.mode() == DecayMode.ALPHA ? -4 : 0, deltaA, parent.id());
                if (branch.mode() == DecayMode.ISOMERIC_TRANSITION) {
                    assertTrue(parent.metastable());
                    assertFalse(daughter.metastable());
                }
                ratio += branch.branchingRatio();
            }
            assertEquals(1.0, ratio, 1e-14, parent.id());
        }
    }

    @Test
    void eachRadioactiveParentHalvesAndStableAtomsDoNotChange() {
        for (var spec : NuclideRegistry.all().values()) {
            var initial = Map.of(spec.id(), 2048.0);
            if (spec.stable()) {
                assertEquals(initial, DecayEngine.step(initial, 1e12));
                assertEquals(0, DecayEngine.activityBq(initial));
            } else {
                var after = DecayEngine.step(initial, spec.gameHalfLifeSeconds());
                assertEquals(1024, after.get(spec.id()), 1e-10, spec.id());
            }
        }
    }

    @Test
    void molybdenumChainConservesMassAndMatchesBatemanSolution() {
        var inventory = Map.of("mo99", 1000.0);
        double a = require("mo99").decayConstant();
        double b = require("tc99m").decayConstant();
        for (int i = 1; i <= 100; i++) {
            inventory = DecayEngine.step(inventory, 3);
            double t = i * 3.0;
            double expectedIsomer = 1000 * 0.876 * a / (b - a) * (Math.exp(-a * t) - Math.exp(-b * t));
            assertEquals(expectedIsomer, inventory.get("tc99m"), 1e-10);
            assertEquals(99000, inventory.entrySet().stream()
                    .mapToDouble(e -> require(e.getKey()).massNumberA() * e.getValue()).sum(), 1e-8);
            assertTrue(inventory.get("tc99") > 0 && inventory.get("ru99") > 0);
        }
    }

    @Test
    void longAbsenceTerminatesAtTheCorrectLeadIsotopesWithoutPopulationDrift() {
        var result = DecayEngine.step(Map.of("u238", 100.0, "pu239", 200.0, "th232", 300.0), 1e10);
        assertEquals(100, result.get("pb206"), 1e-9);
        assertEquals(200, result.get("pb207"), 1e-9);
        assertEquals(300, result.get("pb208"), 1e-9);
        assertEquals(3, result.size());
    }

    @Test
    void activityAndEmissionYieldsIncludeBranchWeights() {
        var potassium = Map.of("k40", 600.0);
        assertEquals(Math.log(2), DecayEngine.activityBq(potassium), 1e-15);
        var rates = DecayEngine.instantaneousSourceStrength(potassium);
        assertEquals(0.1066 * Math.log(2), rates.get(RadiationType.GAMMA), 1e-15);
        assertEquals(0.8928 * Math.log(2), rates.get(RadiationType.BETA_MINUS), 1e-15);
        assertEquals(0.00001 * Math.log(2), rates.get(RadiationType.BETA_PLUS), 1e-15);
        assertEquals(0, rates.get(RadiationType.NEUTRON));
        var cobalt = Map.of("co60", 160.0);
        assertEquals((0.9985 + 0.999826) * Math.log(2),
                DecayEngine.instantaneousSourceStrength(cobalt).get(RadiationType.GAMMA), 1e-14);
    }

    @Test
    void malformedStateIsRejectedAndInputsAreNeverMutated() {
        var map = Map.of("i131", 1.0);
        assertEquals(map, DecayEngine.step(map, 0));
        assertThrows(IllegalArgumentException.class, () -> DecayEngine.step(Map.of("unknown", 1.0), 20));
        for (double value : List.of(-1.0, Double.NaN, Double.POSITIVE_INFINITY)) {
            assertThrows(IllegalArgumentException.class, () -> DecayEngine.step(map, value));
            assertThrows(IllegalArgumentException.class, () -> DecayEngine.step(Map.of("u235", value), 1));
        }
        assertThrows(UnsupportedOperationException.class, () -> DecayEngine.step(map, 3).clear());
        assertThrows(UnsupportedOperationException.class, () -> require("mo99").branches().clear());
        assertEquals(1.0, map.get("i131"));
    }
}
