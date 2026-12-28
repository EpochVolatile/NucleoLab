package com.nucleolab.physics.climate;

import org.junit.jupiter.api.Test;
import static com.nucleolab.physics.climate.Atmosphere.*;
import static org.junit.jupiter.api.Assertions.*;

class AtmosphereTest {
    @Test void forcingAndBands() {
        assertEquals(0,forcing(280));
        assertEquals(3.70834,forcing(560),.0001);
        assertThrows(IllegalArgumentException.class,()->forcing(0));
        for(int i=316;i<=900;i++) assertTrue(warming(i)>warming(i-1));
        assertEquals(.8,warming(380),1e-10);
        assertEquals(1.5,warming(450),1e-10);
        assertEquals(2.5,warming(550),1e-10);
        assertEquals(Stage.CLEAR,stage(379.99));
        assertEquals(Stage.HAZE,stage(380));
        assertEquals(Stage.WARM,stage(450));
        assertEquals(Stage.WARM,stage(550));
        assertEquals(Stage.ALERT,stage(550.01));
    }
    @Test void lifecycleAndCapture(){
        assertEquals(820d/12,grams(4000,false)/grams(4000,true),1e-9);
        assertEquals(10*fuel(1,false),fuel(10,false));
        assertTrue(netCapture(DAC_FE,true)>0);
        assertTrue(netCapture(DAC_FE,false)<0);
        assertTrue(change(450,-netCapture(DAC_FE,true),1)<450);
        assertEquals(80,cleanPercent(80,20));
    }
    @Test void limits(){
        assertEquals(10,rate(30));assertEquals(1,rate(Double.NaN));
        assertEquals(360,change(360,4000,-1));
        assertEquals(MIN,change(360,-1e9,1));assertEquals(MAX,change(360,1e9,1));
        assertEquals(START,ppm(Double.NaN));
        assertTrue(disperse(100,2400)<40);
        assertEquals(0,growthPenalty(Stage.CLEAR));
        assertEquals(160,particles(0,1e8,10));
    }
}
