package com.nucleolab.physics.xfel;

import org.junit.jupiter.api.Test;
import com.nucleolab.physics.oncology.Theranostics.Response;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.xfel.FreeElectronLaser.*;

class FreeElectronLaserTest {
    @Test void modulesAndResonanceUseGeVNotMeV(){
        assertEquals(4.2,kelvin(0),1e-12);
        assertEquals(2,kelvin(COLD_TICKS),1e-12);
        assertEquals(0,linacGeV(75,4.2));
        assertEquals(.1,linacGeV(0,2));
        assertEquals(8,linacGeV(75,2),1e-12);
        for(int i=1;i<=75;i++)assertTrue(linacGeV(i,2)>linacGeV(i-1,2));
        double reference=resonancePm(8,16,1.9);
        assertEquals(91.55517,reference,.00001);
        assertEquals(reference*4,resonancePm(4,16,1.9),1e-10);
        assertEquals(reference*2,resonancePm(8,32,1.9),1e-10);
        assertEquals(13.5420198,predict(190,30).keV(),1e-6);
        assertEquals(19.184528,predict(140,40).keV(),1e-6);
        assertEquals(10.756918,predict(225,15).keV(),1e-6);
    }

    @Test void powerGrowthAndSmoothSaturation(){
        var line=predict(190,30);
        double last=line.powerAt(0);
        assertEquals(Math.E,line.powerAt(line.gainM())/last,1e-5);
        for(double m=.1;m<=100;m+=.1){
            var current=line.powerAt(m);
            assertTrue(current>=last && current<=line.saturationGW());
            last=current;
        }
        assertEquals(.95,line.powerAt(20*line.gainM())/line.saturationGW(),1e-12);
        assertEquals(line.peakGW(),line.powerAt(SEGMENTS*SEGMENT_M));
        var dim=spectrum(8,1.9,30,350,12);
        assertTrue(dim.gainM()>line.gainM());
        assertFalse(dim.saturated());
        assertFalse(Sample.TARGET.accepts(dim));
    }

    @Test void fluxAndPeakBrillianceHaveExplicitUnits(){
        var line=predict(190,30);
        // In keV per photon, 1 GW times 1 fs is one microjoule.
        assertEquals(1.064467019*line.fs()*line.peakGW(),
                line.photons()*line.keV()*1.602176634e-10,.00001);
        double b=peakBrightness(1e12,50,20,2,.001);
        assertEquals(1e12/(50e-15*1.064467019*4*Math.PI*Math.PI*.02*.02*.002*.002),b,b*1e-8);
        assertEquals(.25*b,peakBrightness(1e12,100,20,2,.002),b*1e-12);
        assertEquals(b,peakBrightness(1e12,50,20,2,.0001),b*1e-12);
        assertEquals(b/4,peakBrightness(1e12,50,20,4,.001),b*1e-12);
        assertTrue(line.brightness()>1e31 && line.brightness()<1e35);
        assertEquals(0,displacement(Sample.TAPE,-10,40));
        assertTrue(displacement(Sample.TAPE,20,10)>displacement(Sample.TAPE,20,80));
        assertTrue(displacement(Sample.TARGET,100,30)<0);
    }

    @Test void everyExperimentHasAnIndependentWindow(){
        for(var s:Sample.values()){
            var beam=predict(s.tune,s.fs);
            assertTrue(s.accepts(beam));
            assertFalse(s.accepts(predict(s.tune,80)));
            for(var other:Sample.values())if(other!=s)assertFalse(other.inBand(beam));
        }
        assertEquals(80,nextDuration(10,-1));
        assertEquals(10,nextDuration(80,1));
        assertThrows(IllegalArgumentException.class,()->resonancePm(Double.NaN,16,1));
        assertThrows(IllegalArgumentException.class,()->spectrum(8,0,30,1000,1));
        assertThrows(IllegalArgumentException.class,()->spectrum(8,2,-1,1000,1));
        assertThrows(IllegalArgumentException.class,()->peakBrightness(12,40,12,0,.0001));
        assertThrows(IllegalArgumentException.class,()->envelope(-1,2,4));
        assertThrows(IllegalArgumentException.class,()->linacGeV(76,2));
    }

    @Test void movieUsesAReciprocalPlaneForEachDelay(){
        for(var sample:Sample.values()){
            var a=Diffraction.atoms(sample,0,20);
            var b=Diffraction.atoms(sample,6,20);
            assertEquals(a,Diffraction.atoms(sample,4,20));
            assertNotEquals(a,b);
            assertEquals(1,Diffraction.intensity(a,0,0),1e-12);
            assertEquals(Diffraction.intensity(a,2,1),Diffraction.intensity(a,-2,-1),1e-12);
            assertNotEquals(Diffraction.intensity(a,2,1),Diffraction.intensity(b,2,1),.0000001);
            for(int i=0;i<Diffraction.FRAMES;i++){
                var shape=Diffraction.atoms(sample,i,20);
                for(int x=-9;x<=9;x++){
                    double spot=Diffraction.intensity(shape,x,1);
                    assertTrue(spot>=0 && spot<=1);
                }
            }
        }
    }
    @Test void screenedMaterialsAndLabelledTargetAreBounded(){
        assertEquals(1,Materials.optimized(1));
        assertEquals(101,Materials.optimized(201));
        assertEquals(700,Materials.coilLoad(800));
        assertEquals(7,Materials.cladWear(10));
        var base=new Response(.8,.15,true);
        assertFalse(base.clears(3));
        assertTrue(Materials.mapped(base).clears(3));
        assertTrue(Materials.mapped(base).normal()<base.normal());
        assertFalse(Materials.mapped(new Response(1,.15,false)).clears(1));
    }

    @Test void finiteDetectorMatchesTheMovieAndRespondsToTuning(){
        for(var kind:Sample.values()){
            var a=Diffraction.atoms(kind,7,kind.fs);
            double e=predict(kind.tune,kind.fs).keV();
            double peak=Diffraction.pixel(a,4,7,e);
            assertEquals(peak,Diffraction.pixel(a,-4,-7,e),1e-13);
            assertEquals(1,Diffraction.pixel(a,0,0,e),1e-13);
            assertNotEquals(peak,Diffraction.pixel(a,4,7,e*.91),1e-6);
            assertThrows(IllegalArgumentException.class,()->Diffraction.pixel(a,0,0,Double.NaN));
        }
    }
}
