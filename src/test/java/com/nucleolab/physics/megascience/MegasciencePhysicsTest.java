package com.nucleolab.physics.megascience;

import com.nucleolab.physics.megascience.CosmicAndRibSimulator.*;
import com.nucleolab.physics.megascience.DeepUndergroundSimulator.*;
import com.nucleolab.physics.megascience.OnionColliderSimulator.*;
import com.nucleolab.physics.megascience.SpallationSourceSimulator.*;
import com.nucleolab.physics.megascience.SynchrotronLightSimulator.*;
import com.nucleolab.physics.nuclide.NuclideRegistry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MegasciencePhysicsTest {
    @Test
    void fillLifetimeAndVialHalfLifeAreDifferentClocks() {
        assertEquals(300 / Math.E, SynchrotronLightSimulator.storedCurrentMa(24000), 1e-9);
        assertEquals(185, com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.remaining(370,109.77,131724), 1e-9);
    }

    @Test
    void geometrySetsArrivalAndTimingWidth() {
        assertEquals(0, SpallationSourceSimulator.fractionalWidth(0, 0, 0));
        assertEquals(1000, SpallationSourceSimulator.flightUs(3.9560339, 1), 1e-6);
        double shortWidth=SpallationSourceSimulator.fractionalWidth(16,3.85,50);
        double longWidth=SpallationSourceSimulator.fractionalWidth(27,3.85,50);
        assertEquals(27.0/16, shortWidth/longWidth, 1e-10);
        assertFalse(SpallationSourceSimulator.evaluate(new SpallationInput(1.6,500,true,true,14)).tofDiffractionLocked());
    }

    @Test
    void megascienceCoreNuclidesConserveZa() {
        assertTrue(NuclideRegistry.core().size() >= 47);
        assertTrue(NuclideRegistry.require("xe136").stable());
        assertTrue(NuclideRegistry.require("gd157").stable());
        assertEquals("sb132", NuclideRegistry.require("sn132").branches().get(0).daughterId());
    }

    @Test
    void spallationSynchrotronAndOnionColliderBehavePhysically() {
        var csnsFast = SpallationSourceSimulator.evaluate(new SpallationInput(1.6, 500, true, false, 20.0));
        var csnsCold = SpallationSourceSimulator.evaluate(new SpallationInput(1.6, 500, true, true, 20.0));
        assertFalse(csnsFast.tofDiffractionLocked());
        assertTrue(csnsCold.tofDiffractionLocked() && csnsCold.neutronsPerProton() > 25.0 && csnsCold.keffAlwaysZero() == 0.0);

        var ssrfWig = SynchrotronLightSimulator.evaluate(new LightSourceInput(3.5, InsertionDevice.WIGGLER, true, 12.0, true));
        var ssrfUnd = SynchrotronLightSimulator.evaluate(new LightSourceInput(3.5, InsertionDevice.UNDULATOR, true, 12.0, true));
        var xfel = SynchrotronLightSimulator.evaluate(new LightSourceInput(8.0, InsertionDevice.XFEL_SASE, true, 12.0, true));
        assertFalse(ssrfWig.crystalStructureResolved());
        assertTrue(ssrfUnd.crystalStructureResolved() && xfel.brillianceLog10() > ssrfUnd.brillianceLog10() + 10.0);

        var onionNoEcal = OnionColliderSimulator.evaluate(new OnionConfig(true, true, false, true, true, true, PhysicsChannel.HIGGS_DIPHOTON));
        var onionFull = OnionColliderSimulator.evaluate(new OnionConfig(true, true, true, true, true, true, PhysicsChannel.HIGGS_DIPHOTON));
        assertFalse(onionNoEcal.eventReconstructed());
        assertTrue(onionFull.eventReconstructed() && onionFull.installedLayers() == 6);
    }

    @Test
    void deepUndergroundJunoPandaXLhaasoAndHiafBehavePhysically() {
        var junoSurf = DeepUndergroundSimulator.evaluateJuno(new JunoInput(20.0, 53.0, 3.5, true, true));
        var junoDeep = DeepUndergroundSimulator.evaluateJuno(new JunoInput(700.0, 53.0, 3.5, true, true));
        assertFalse(junoSurf.oscillationMeasured());
        assertTrue(junoDeep.oscillationMeasured() && junoDeep.survivalProbabilityPee() < 0.75);

        var pxShallow = DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(100.0, true, true, true));
        var pxNr = DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(2400.0, true, true, true));
        var pxEr = DeepUndergroundSimulator.evaluatePandaX(new PandaXInput(2400.0, true, true, false));
        assertFalse(pxShallow.nuclearRecoilSeparated());
        assertTrue(pxNr.nuclearRecoilSeparated() && pxNr.cosmicMuonRateHzM2() < 0.001);
        assertFalse(pxEr.nuclearRecoilSeparated());
        assertTrue(pxEr.log10S2OverS1() > pxNr.log10S2OverS1() + 0.8);

        var lhProt = CosmicAndRibSimulator.evaluateLhaaso(new LhaasoInput(16, true, 300.0, false));
        var lhGam = CosmicAndRibSimulator.evaluateLhaaso(new LhaasoInput(16, true, 300.0, true));
        assertFalse(lhProt.pevatronIdentified());
        assertTrue(lhGam.pevatronIdentified() && lhGam.protonRejectionFactor() > 1000.0);

        var snReq = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.DOUBLY_MAGIC_SN132, 0.0, false)).requiredBrhoTm();
        var snOk = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.DOUBLY_MAGIC_SN132, snReq, false));
        var ogNoCa = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.SUPERHEAVY_OG294, 0.94, false));
        var ogReq = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.SUPERHEAVY_OG294, 0.0, true)).requiredBrhoTm();
        var ogOk = CosmicAndRibSimulator.evaluateRib(new RibInput(RibTargetMode.SUPERHEAVY_OG294, ogReq, true));
        assertTrue(snOk.isotopeSeparated());
        assertFalse(ogNoCa.isotopeSeparated());
        assertTrue(ogOk.isotopeSeparated());
    }
}
