package com.nucleolab.physics.collider;

import com.nucleolab.physics.collider.DetectorEvent.Layer;
import com.nucleolab.physics.collider.StandardModelParticle.Family;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.collider.StandardModelParticle.*;
import static org.junit.jupiter.api.Assertions.*;

class ColliderSimulatorTest {
    @Test void pdg2024PropertiesIncludeFlavourMixingAndChargeConventions() {
        assertEquals(Set.of("up","down","charm","strange","top","bottom","electron","muon","tau",
                "electron_neutrino","muon_neutrino","tau_neutrino","photon","gluon","w_boson","z_boson","higgs_boson"),
                Set.copyOf(IDS));
        assertEquals(17, ALL.size());
        for (var p : ALL) {
            assertTrue(p.discoveryYear >= 1897 && p.discoveryYear <= 2012);
            assertEquals(p.family == Family.SCALAR ? 0 : p.family == Family.GAUGE ? 1 : .5, p.spin());
            assertEquals(p.neutrino(), p.massGeV().isEmpty());
            if (!p.neutrino()) assertEquals(p == PHOTON || p == GLUON, p.massGeV().orElseThrow() == 0);
            if (p.family == Family.QUARK) assertEquals(Set.of(UP, CHARM, TOP).contains(p) ? 2 : -1, p.chargeThirds);
            if (p.family == Family.LEPTON) assertEquals(p.neutrino() ? 0 : -3, p.chargeThirds);
        }
        assertEquals("±1", W_BOSON.chargeText());
        assertEquals("125.20 GeV", HIGGS_BOSON.massText());
        assertEquals(172.57, TOP.massGeV().orElseThrow());
        assertEquals("0.51099895000 MeV", ELECTRON.massText());
        assertEquals("4.70 MeV", DOWN.massText());
    }

    @Test void allSixTiersHaveReachableDistinctAndFairCandidates() {
        for (var tier : EnergyTier.ALL) {
            assertEquals(tier.sqrtSGeV >= 100, tier.allows(W_BOSON));
            assertEquals(tier.sqrtSGeV >= 100, tier.allows(Z_BOSON));
            assertEquals(tier.sqrtSGeV >= 250, tier.allows(HIGGS_BOSON));
            assertEquals(tier.sqrtSGeV >= 500, tier.allows(TOP));
            for (int seed = -5; seed < 12; seed++) {
                var seen = EnumSet.noneOf(StandardModelParticle.class);
                for (int i = 0; i < tier.available().size(); i++) {
                    var event = ColliderSimulator.collide(tier, seed, i);
                    assertTrue(seen.add(event.target()));
                    assertEquals(3, new HashSet<>(event.choices()).size());
                    assertTrue(event.choices().stream().allMatch(tier::allows));
                    assertTrue(event.invariantMassGeV() <= tier.sqrtSGeV);
                }
                assertEquals(Set.copyOf(tier.available()), seen);
            }
        }
        assertEquals(ALL, EnergyTier.TOP.available());
    }

    @Test void onlyOneCorrectSlotAndNoDependenceOnOtherShots() {
        var positions = new HashSet<Integer>();
        for (int i = 0; i < 120; i++) {
            var e = ColliderSimulator.collide(EnergyTier.TOP, 1337, i);
            int right = e.choices().indexOf(e.target());
            positions.add(right);
            assertTrue(e.correct(right));
            assertFalse(e.correct((right + 1) % 3));
            assertFalse(e.correct((right + 2) % 3));
            assertFalse(e.correct(-1) || e.correct(3));
            assertEquals(e, ColliderSimulator.collide(EnergyTier.TOP, 1337, i));
            assertEquals(e.observation().geometry(), ColliderSimulator.collide(EnergyTier.TOP, 1337, i).observation().geometry());
        }
        assertEquals(Set.of(0,1,2), positions);
    }

    @Test void projectedTrackerCalorimetersMuonsAndMissingMomentum() {
        for (int i = 0; i < 170; i++) {
            var e = ColliderSimulator.collide(EnergyTier.TOP, 984, i);
            var o = e.observation();
            var g = o.geometry();
            assertTrue(o.energyGeV() > 0 && o.missingEtGeV() >= 0);
            for (var tower : g.towers()) assertTrue(tower.energyGeV() > 0);
            if (e.target().neutrino()) {
                assertTrue(e.missingEtGeV() > 0 && g.tracks().isEmpty());
                assertEquals(-1, Math.cos(g.missingPhi() - g.towers().getFirst().phi()), 1e-10);
            }
            if (e.target().signature == Signature.JET)
                assertTrue(g.towers().stream().anyMatch(t -> t.layer() == Layer.HCAL));
            switch (e.target()) {
                case PHOTON, ELECTRON, HIGGS_BOSON -> {
                    assertEquals(e.target() == ELECTRON ? 2 : 0, g.tracks().size());
                    assertEquals(2, g.towers().size());
                    assertTrue(g.towers().stream().allMatch(t -> t.layer() == Layer.ECAL));
                    if (e.target() == HIGGS_BOSON) assertEquals(125.1, o.invariantMassGeV(), 1e-9);
                }
                case MUON, Z_BOSON -> assertEquals(2, g.tracks().stream().filter(DetectorEvent.Track::muon).count());
                case W_BOSON -> assertTrue(e.missingEtGeV() > 0 && o.invariantMassGeV() == 0
                        && o.transverseMassGeV() > 0 && o.transverseMassGeV() <= W_BOSON.massGeV().orElseThrow());
                default -> {}
            }
        }
    }
}
