package com.nucleolab.physics.field;

import com.nucleolab.physics.reactor.XenonPoisonModel.Lesson;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.field.FieldPhysics.*;

class FieldPhysicsTest {
    @Test void coherentLight(){
        assertEquals(6,HEPS.gev());assertEquals(48,HEPS.cells());assertEquals(7,HEPS.bends());
        assertTrue(HEPS.horizontalPm()<60);assertEquals(3.5,SSRF.gev());
        assertEquals(216.51,HEPS.radius(),.1);
        assertTrue(HEPS.brightnessIndex(100)>SSRF.brightnessIndex(100));
        assertTrue(HEPS.coherentIndex(100)>50*SSRF.coherentIndex(100));
    }
    @Test void loggingAndSpectra(){
        var close=Spectrum.BACKGROUND.add(Layer.URANIUM,1,0,0);
        var far=Spectrum.BACKGROUND.add(Layer.URANIUM,4,0,0);
        assertTrue(close.bi()>far.bi());assertEquals(1,close.tl());assertEquals("+X E",close.bearing());
        assertTrue(close.add(Layer.MONAZITE,0,-2,0).tl()>close.tl());
        assertTrue(Layer.WATER.response>Layer.COAL.response);
        assertTrue(Layer.OKLO.bi>Layer.URANIUM.bi);
    }
    @Test void separationAndRodWorth(){
        assertEquals(new Separation(9,3),separate(3));
        assertTrue(insertion(.4,true)>insertion(.4,false));
        assertEquals(1,insertion(1,true));
        assertEquals(5.5,Lesson.EMPTY.advance(1,false,10,true).exposure(),1e-8);
        assertTrue(Lesson.EMPTY.advance(1,false,10).spent());
        int[] counts=new int[5];
        for(int i=0;i<10000;i++)counts[pgna(i/10000d,false).ordinal()]++;
        assertArrayEquals(new int[]{1000,300,800,400,7500},counts);
        assertEquals(Product.GOLD,pgna(.47,true));
    }
    @Test void seedSelection(){
        assertEquals(0,selection(0));assertEquals(0,selection(2));
        assertTrue(selection(1)>selection(.5));assertTrue(selection(1)<1);
    }
    @Test void contrastIsReversed(){
        assertTrue(transmission(true,2,0)>transmission(true,0,2));
        assertTrue(transmission(false,2,0)<transmission(false,0,2));
    }
    @Test void fusionAndChemicalHeat(){
        assertTrue(breedingRatio(1)>1);assertTrue(breedingRatio(.7)<1);
        assertEquals(0,hydrogenEfficiency(900));
        assertTrue(hydrogenEfficiency(1100)>hydrogenEfficiency(960));
        assertTrue(hydrogenEfficiency(1100)<1-300./1100);
    }
    @Test void disposal(){
        assertTrue(leakage(true,9,9)<leakage(true,9,0));
        assertTrue(contained(-20,9,9,true));assertFalse(contained(-19,9,9,true));
        assertFalse(contained(-30,9,9,false));assertFalse(contained(-30,8,9,true));
    }
}
