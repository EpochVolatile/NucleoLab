package com.nucleolab.physics.field;

import org.junit.jupiter.api.Test;

import static com.nucleolab.physics.field.FieldPhysics.Layer.*;
import static com.nucleolab.physics.field.FieldPhysics.Spectrum.BACKGROUND;
import static org.junit.jupiter.api.Assertions.*;

final class ProbeGradientTest {
    @Test void opposingOreBodiesRaiseCountsButCancelDirection(){
        var east=BACKGROUND.add(URANIUM,3,0,0);
        var pair=east.add(URANIUM,-3,0,0);
        assertTrue(east.x()>0 && pair.bi()>east.bi());
        assertEquals(0,pair.x(),1e-10);
        assertEquals(BACKGROUND.bearing(),pair.bearing());
        assertEquals(BACKGROUND.tl(),pair.tl());
    }

    @Test void fieldGradientDistinguishesAxesAndDoesNotInventGammaLines(){
        var top=BACKGROUND.add(MONAZITE,0,2,0);
        assertTrue(top.y()>0 && top.tl()>BACKGROUND.tl());
        assertEquals(0,top.x());
        assertEquals(0,top.z());
        assertEquals(BACKGROUND.bi(),top.bi());
        assertEquals(BACKGROUND,BACKGROUND.add(ZIRCON,1,0,0));
    }
}
