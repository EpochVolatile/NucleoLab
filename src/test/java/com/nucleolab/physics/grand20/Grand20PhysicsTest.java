package com.nucleolab.physics.grand20;

import com.nucleolab.physics.grand20.DisruptionMitigationSimulator.*;
import com.nucleolab.physics.grand20.DoubleBetaDecaySimulator.*;
import com.nucleolab.physics.grand20.NuclearElectricPropulsionSimulator.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class Grand20PhysicsTest {
    @Test
    void legendDoubleBetaNeedsAllFourSuppressionPillars() {
        var ideal = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(true, true, true, true, true));
        var surface = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(true, false, true, true, true));
        var natGe = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(false, true, true, true, true));
        var noVeto = DoubleBetaDecaySimulator.evaluate(new DoubleBetaInput(true, true, false, true, true));

        assertTrue(ideal.sensitivityWorldClass());
        assertEquals("legend_1e28_locked", ideal.statusCode());
        assertTrue(ideal.halfLifeLimitLog10Yr() >= 28.0);
        assertTrue(ideal.backgroundIndexCtsKeVKgYr() < 1e-4);
        assertTrue(ideal.spectrum20()[16] > 0.90, "2039 keV 0vbb ROI peak must shine in clean spectrum");
        assertFalse(surface.sensitivityWorldClass());
        assertEquals("cosmic_muon_flood", surface.statusCode());
        assertFalse(natGe.sensitivityWorldClass());
        assertFalse(noVeto.sensitivityWorldClass());
    }

    @Test
    void nepIonThrusterBeatsChemicalViaTsiolkovskyAndT4RadiatorTradeoff() {
        var chem = NuclearElectricPropulsionSimulator.evaluate(new NepInput(ThrusterType.CHEMICAL_REF, 900, true, true, true));
        var ion = NuclearElectricPropulsionSimulator.evaluate(new NepInput(ThrusterType.GRIDDED_ION_XE, 900, true, true, true));
        var cold = NuclearElectricPropulsionSimulator.evaluate(new NepInput(ThrusterType.HALL_XENON, 450, true, true, true));
        var hot = NuclearElectricPropulsionSimulator.evaluate(new NepInput(ThrusterType.HALL_XENON, 1350, true, true, true));

        assertTrue(ion.missionQualified());
        assertEquals("nep_jupiter_qualified", ion.statusCode());
        assertTrue(ion.payloadFractionPct() > 50.0);
        assertTrue(chem.payloadFractionPct() < 5.0);
        assertFalse(chem.missionQualified());
        assertFalse(cold.missionQualified());
        assertEquals("radiator_too_massive", cold.statusCode());
        assertTrue(cold.radiatorAreaM2() > ion.radiatorAreaM2() * 10.0, "T^4 law: halving T multiplies radiator area by 16x!");
        assertFalse(hot.missionQualified());
        assertEquals("radiator_alloy_melt", hot.statusCode());
    }

    @Test
    void spiShatteredPelletSuppressesRunawayElectronsAboveRosenbluthDensity() {
        var unmit = DisruptionMitigationSimulator.evaluate(new DisruptionInput(InjectionMethod.UNMITIGATED, true, true, true, true));
        var mgi = DisruptionMitigationSimulator.evaluate(new DisruptionInput(InjectionMethod.MASSIVE_GAS_MGI, true, true, true, true));
        var spi = DisruptionMitigationSimulator.evaluate(new DisruptionInput(InjectionMethod.SHATTERED_PELLET_SPI, true, true, true, true));

        assertTrue(spi.vesselProtected());
        assertEquals("spi_disruption_safe", spi.statusCode());
        assertTrue(spi.rosenbluthRatio() > 1.2);
        assertTrue(spi.runawayCurrentMA() < 0.1);
        assertTrue(unmit.runawayCurrentMA() > 8.0);
        assertFalse(unmit.vesselProtected());
        assertFalse(mgi.vesselProtected());
        assertEquals("mgi_edge_stopped", mgi.statusCode());
    }
}
