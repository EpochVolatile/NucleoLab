package com.nucleolab.physics.megascience;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FlashSpectrumTest {
    @Test void fixedGapResonanceIsInNanometresAndElectronvolts(){
        var low=FlashSpectrum.at(350);
        var high=FlashSpectrum.at(1250);
        assertEquals(51.10606,low.wavelengthNm(),.00001);
        assertEquals(4.006715,high.wavelengthNm(),.000001);
        assertEquals(198.04226,FlashSpectrum.at(1000).photonEv(),.00001);
        assertEquals(4,FlashSpectrum.at(1000).photonEv()/FlashSpectrum.at(500).photonEv(),1e-10);
        for(int mev=350;mev<=1250;mev+=50){
            var spectrum=FlashSpectrum.at(mev);
            assertEquals(1239.841984,spectrum.photonEv()*spectrum.wavelengthNm(),.000001);
        }
    }

    @Test void rejectsInputsOutsideTheModel(){
        for(double value:new double[]{Double.NaN,Double.POSITIVE_INFINITY,-1,0,349.99,1250.1,8000})
            assertThrows(IllegalArgumentException.class,()->FlashSpectrum.at(value));
    }
}
