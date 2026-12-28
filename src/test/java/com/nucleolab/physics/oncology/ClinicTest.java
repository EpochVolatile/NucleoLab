package com.nucleolab.physics.oncology;

import com.nucleolab.physics.accelerator.RadiotherapySimulator.*;
import com.nucleolab.physics.oncology.Exposure.*;
import com.nucleolab.physics.oncology.Theranostics.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.oncology.Exposure.*;
import static com.nucleolab.physics.oncology.Theranostics.*;

class ClinicTest {
    @Test void airMassBalanceAndVentilation(){
        double a=room(10,true,20,4,false,false,70);
        assertTrue(a>500);
        assertEquals(a,room(room(10,true,20,4,false,false,45),true,20,4,false,false,25),1e-9);
        double b=room(a,true,20,4,false,true,5);
        assertTrue(b<a && b>30);
        assertTrue(room(b,true,20,4,false,true,10)<100);
        assertTrue(room(10,false,0,0,false,false,120)>100);
        assertTrue(room(10,true,20,4,true,false,120)<100);
    }
    @Test void alaraAndClimate(){
        assertEquals(5,lnt(10,1800,0,0),1e-10);
        assertEquals(2*lnt(10,900,1,1),lnt(10,1800,1,1),1e-10);
        assertTrue(lnt(10,900,1,1)<lnt(10,900,1,0));
        assertTrue(lnt(10,900,2,1)<lnt(10,900,1,1));
        assertTrue(new Air(10,150,.09).load()>new Air(10,80,.09).load());
        assertTrue(new Air(10,0,50).load()>new Air(10,0,.09).load());
    }
    @Test void noDamageClockAndTuning(){
        var mine=new Air(500,120,10);
        var clean=new Air(10,0,.09);
        var normal=new Rules(true,false,1,1);
        assertEquals(Health.CLEAR,Health.CLEAR.advance(mine,new Rules(false,true,1,1),36000,0,1));
        var half=Health.CLEAR.advance(mine,normal,1800,0,1);
        assertEquals(50,half.score(),1e-8);
        assertEquals(0,half.advance(clean,normal,1800,0,1).score());
        assertEquals(0,half.advance(mine,new Rules(true,false,0,1),36000,0,1).stage());
        var onset=half.advance(mine,normal,1800,0,1);
        assertEquals(1,onset.stage());
        assertEquals(1,onset.advance(mine,new Rules(true,true,2,0),36000,0,1).stage());
        assertEquals(2,onset.advance(mine,normal,3600,0,1).stage());
        assertEquals(3,onset.advance(mine,normal,360000,0,1).stage());
        assertEquals(0,onset.recover().advance(mine,normal,5,0,0).stage());
        assertEquals(1,Health.CLEAR.advance(clean,new Rules(true,true,1,1),5,0,3).stage());
        assertEquals(0,Health.CLEAR.advance(clean,normal,5,0,3).stage());
    }
    @Test void extracellularAndInternalHalfLives(){
        for(var i:Isotope.values()){
            assertEquals(.5,Isotope.vial(1,i.minutes,Math.round(i.minutes*1200)),1e-6);
            assertEquals(i.minutes/2,i.effective(i.minutes),1e-8);
            assertTrue(i.effective(i.biologicalExample)<Math.min(i.minutes,i.biologicalExample));
            assertEquals(.5,i.retained(i.effective(i.biologicalExample)),1e-8);
        }
        assertTrue(uptake(Isotope.AC225,1).target()>uptake(Isotope.LU177,1).target());
        assertFalse(uptake(Isotope.I131,.1).clears(1));
        assertFalse(uptake(Isotope.TC99M,1).clears(1));
    }
    @Test void selectivityAndPulse(){
        for(var mod:new BeamModality[]{BeamModality.PROTON_BRAGG,BeamModality.CARBON12_BRAGG}){
            var curve=bragg(new BraggInput(mod,15,mod==BeamModality.PROTON_BRAGG?147:303,true));
            assertTrue(beam(curve,15).clears(3),mod+" "+curve);
            assertTrue(curve.tumorPeakDosePct()>curve.entranceDosePct()*2);
            assertTrue(curve.exitDoseBehindTumorPct()<5);
            assertFalse(beam(curve,8).clears(1));
        }
        assertFalse(capture(false,true,1).clears(1));
        assertFalse(capture(true,false,1).clears(1));
        assertFalse(capture(true,true,0).clears(1));
        assertTrue(capture(true,true,1).clears(3));
        assertFalse(pulse(4,100).qualified());
        assertFalse(pulse(10,0).qualified());
        assertTrue(pulse(10,80).normal()<pulse(10,250).normal());
        assertTrue(pulse(10,80).clears(3));
        assertFalse(Route.I131.indicated(Lesion.SOLID));
    }
}
