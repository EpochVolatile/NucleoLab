package com.nucleolab.physics.precision;

import static com.nucleolab.physics.precision.SpecimenReadings.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SpecimenReadingsTest {
    @Test void detectorAngleAndSampleHaveIndependentEffects() {
        assertEquals(4*Math.PI*Math.sin(Math.PI/8)/6,q(6,1,1),1e-12);
        assertTrue(q(6,12,.035)<q(6,4,.035));
        assertFalse(Arrays.equals(scattering(0,6,4),scattering(1,6,4)));
        assertFalse(Arrays.equals(scattering(1,6,4),scattering(1,6,12)));
        assertEquals(0,q(6,0,.035));
    }
    @Test void knownStandardsAndInvalidFractions() {
        assertEquals(5730,ageYears(5730,.5));
        assertEquals(2774000,ageYears(1387000,.25));
        assertThrows(IllegalArgumentException.class,()->ageYears(5730,0));
    }
    @Test void tungstenExposureIsMonotonicAndBounded() {
        assertTrue(pulseDamage(1350,14)>pulseDamage(390,4));
        assertEquals(100,pulseDamage(10000,450));
    }
    @Test void beamMeasurementIsIndependentOfBottleMagnets() {
        var beam=UltracoldNeutronSimulator.MeasurementMethod.COLD_BEAM_PROTON_TRAP;
        var bottle=UltracoldNeutronSimulator.MeasurementMethod.MAGNETIC_BOTTLE_UCNTAU;
        var a=UltracoldNeutronSimulator.evaluate(new UltracoldNeutronSimulator.UcnInput(beam,150,false,true,true));
        var b=UltracoldNeutronSimulator.evaluate(new UltracoldNeutronSimulator.UcnInput(bottle,150,false,true,true));
        assertTrue(a.puzzleDiscrepancyMeasured());
        assertFalse(b.puzzleDiscrepancyMeasured());
        assertEquals(887.70,a.measuredTauSeconds(),1e-6);
    }
}
