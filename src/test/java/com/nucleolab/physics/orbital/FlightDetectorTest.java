package com.nucleolab.physics.orbital;

import com.nucleolab.physics.detector.*;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.detector.OpticalChainModel.*;

class FlightDetectorTest {
    private AssemblyInput in(DetectorArchetype type,boolean flight,boolean wet){
        return new AssemblyInput(type,1,1,false,false,true,true,true,true,!wet,wet?.99:0,
                true,PhotodetectorType.PMT_BIALKALI,0,0,15,flight);
    }
    @Test void flightGradeImprovesTwoChemistriesButCannotStopDeliquescence(){
        for(var arch:DetectorArchetype.CATALOG){
            var ordinary=evaluate(in(arch,false,false));
            var upgraded=evaluate(in(arch,true,false));
            assertEquals(evaluate(AssemblyInput.ideal(arch,PhotodetectorType.PMT_BIALKALI)),ordinary);
            if(arch==DetectorArchetype.LYSO_CE || arch==DetectorArchetype.NAI_TL){
                assertTrue(upgraded.effectiveLightYieldPhPerMeV()>=ordinary.effectiveLightYieldPhPerMeV()*1.1);
                assertTrue(upgraded.fwhmPercentAt662KeV()<.87*ordinary.fwhmPercentAt662KeV());
            }else assertEquals(ordinary,upgraded);
        }
        assertFalse(evaluate(in(DetectorArchetype.NAI_TL,true,true)).usableForSpectroscopy());
    }
    @Test void lowerNoiseCannotBypassCryogenicsOrTheFanoLimit(){
        var cfg=HpgeDetectorSimulator.HpgeDewarConfig.defaultPType();
        var source=Map.of("ra226",1d,"u235",1d);
        var normal=HpgeDetectorSimulator.simulate(77,true,true,cfg,source);
        var better=HpgeDetectorSimulator.simulate(77,true,true,cfg,source,true);
        assertTrue(better.fwhmKeVAt186()<normal.fwhmKeVAt186()*.8);
        assertTrue(better.fwhmKeVAt662()<normal.fwhmKeVAt662()*.91);
        assertTrue(better.fwhmKeVAt662()>.9);
        assertFalse(HpgeDetectorSimulator.simulate(290,true,true,cfg,source,true).hvBiasEngaged());
        assertFalse(HpgeDetectorSimulator.simulate(77,false,true,cfg,source,true).hvBiasEngaged());
    }
}
