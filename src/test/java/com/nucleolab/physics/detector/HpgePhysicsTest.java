package com.nucleolab.physics.detector;

import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HpgePhysicsTest {

    @Test
    void hpgeRequires77KCoolingAndSplitsU235VsRa226DoubletCleanly() {
        // Warm 295 K germanium suffers massive thermal leakage and trips HV interlock!
        double warmLeak = HpgeDetectorSimulator.thermalLeakageNanoAmps(295.0);
        double coldLeak = HpgeDetectorSimulator.thermalLeakageNanoAmps(77.4);
        assertTrue(warmLeak > 10_000.0 && coldLeak < 0.1, "Warm vs 77 K leakage: " + warmLeak + " vs " + coldLeak);

        var warmRes = HpgeDetectorSimulator.simulate(295.0, true, true, Map.of("u235", 10000.0));
        assertFalse(warmRes.cryoInterlockOk());
        assertFalse(warmRes.hvBiasEngaged());
        assertEquals("", warmRes.identifiedNuclideId());

        // At 77.4 K: FWHM @ 662 keV ~ 0.18-0.22% (~1.3 keV) — 35x sharper than NaI(Tl)!
        var u235Res = HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("u235", 10000.0));
        var ra226Res = HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("ra226", 10000.0));
        var mixRes = HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("u235", 5000.0, "ra226", 5000.0));

        assertTrue(u235Res.hvBiasEngaged());
        assertTrue(u235Res.fwhmPercentAt662() > 0.15 && u235Res.fwhmPercentAt662() < 0.25,
                "HPGe 662 keV FWHM%: " + u235Res.fwhmPercentAt662());
        assertTrue(u235Res.doubletResolved());
        assertEquals("u235", u235Res.identifiedNuclideId());
        assertEquals("ra226", ra226Res.identifiedNuclideId());
        assertEquals("u235+ra226", mixRes.identifiedNuclideId());

        // Also cleanly identifies Cs-137, Co-60, K-40
        assertEquals("cs137", HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("cs137", 10000.0)).identifiedNuclideId());
        assertEquals("co60", HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("co60", 10000.0)).identifiedNuclideId());
        assertEquals("k40", HpgeDetectorSimulator.simulate(77.4, true, true, Map.of("k40", 10000.0)).identifiedNuclideId());
    }

    @Test
    void hpgeDewarVacuumLossNTypeThinWindowAndElectrocoolerPhysicsWork() {
        // 1. Dewar vacuum breach collapses insulation & trips HV interlock even if LN2 was present
        var vacLost = new HpgeDetectorSimulator.HpgeDewarConfig(
                HpgeDetectorSimulator.HpgeCrystalType.P_TYPE_COAXIAL,
                HpgeDetectorSimulator.HpgeCryoMode.LN2_DEWAR_77K, false, true, true);
        var vacRes = HpgeDetectorSimulator.simulate(77.4, true, true, vacLost, Map.of("u235", 10000.0));
        assertFalse(vacRes.cryoInterlockOk(), "Dewar vacuum failure must trip cryo interlock");
        assertFalse(vacRes.hvBiasEngaged());
        assertTrue(vacRes.thermalLeakageNanoAmps() > 5000.0);

        // 2. P-Type thick outer dead layer blocks Fe-55 5.9 keV X-rays; N-Type thin window resolves Fe-55 & Am-241!
        var pType = HpgeDetectorSimulator.HpgeDewarConfig.defaultPType();
        var nType = new HpgeDetectorSimulator.HpgeDewarConfig(
                HpgeDetectorSimulator.HpgeCrystalType.N_TYPE_THIN_WINDOW,
                HpgeDetectorSimulator.HpgeCryoMode.LN2_DEWAR_77K, true, true, true);
        assertEquals("", HpgeDetectorSimulator.simulate(77.4, true, true, pType, Map.of("fe55", 10000.0)).identifiedNuclideId(),
                "P-Type coaxial dead layer should attenuate 5.9 keV Fe-55 X-rays");
        assertEquals("fe55", HpgeDetectorSimulator.simulate(77.4, true, true, nType, Map.of("fe55", 10000.0)).identifiedNuclideId(),
                "N-Type thin window HPGe must resolve 5.9 keV Fe-55 X-rays");
        assertEquals("am241", HpgeDetectorSimulator.simulate(77.4, true, true, nType, Map.of("am241", 10000.0)).identifiedNuclideId());

        // 3. Mechanical Electrocooler (~95 K) works without LN2 but exhibits slightly higher microphonic FWHM than 77 K LN2
        var electro = new HpgeDetectorSimulator.HpgeDewarConfig(
                HpgeDetectorSimulator.HpgeCrystalType.P_TYPE_COAXIAL,
                HpgeDetectorSimulator.HpgeCryoMode.ELECTROCOOLER_95K, true, true, true);
        var ln2Res = HpgeDetectorSimulator.simulate(77.4, true, true, pType, Map.of("u235", 10000.0));
        var elRes = HpgeDetectorSimulator.simulate(95.0, true, true, electro, Map.of("u235", 10000.0));
        assertTrue(elRes.hvBiasEngaged() && elRes.doubletResolved());
        assertTrue(elRes.fwhmKeVAt662() > ln2Res.fwhmKeVAt662(),
                "Electrocooler microphonic/95 K FWHM should exceed quiet 77 K LN2");
    }
}
