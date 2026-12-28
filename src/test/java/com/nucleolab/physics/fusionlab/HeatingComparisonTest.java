package com.nucleolab.physics.fusionlab;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeatingComparisonTest {
    @Test void neutralPowerIsNotThePowerDeliveredToThePlasma(){
        var beam=HeatingComparison.beam(1,40,.5);
        assertEquals(40,beam.chargedMW());
        assertEquals(20,beam.neutralMW());
        for(double fraction:new double[]{0,.13,.5,.93,1}){
            var p=HeatingComparison.beam(.87,31,fraction);
            assertEquals(p.chargedMW(),p.neutralMW()+p.rejectedMW(),1e-12);
        }
        assertThrows(IllegalArgumentException.class,()->HeatingComparison.beam(1,40,1.01));
        assertThrows(IllegalArgumentException.class,()->HeatingComparison.beam(1,Double.NaN,.5));
    }
    @Test void coldHeliumThreeFundamental(){
        assertEquals(0,HeatingComparison.heliumThreeMHz(0));
        assertEquals(54,HeatingComparison.heliumThreeMHz(5.3),.04);
        assertEquals(27,HeatingComparison.heliumThreeMHz(2.65),.02);
        assertThrows(IllegalArgumentException.class,()->HeatingComparison.heliumThreeMHz(-1));
    }
}
