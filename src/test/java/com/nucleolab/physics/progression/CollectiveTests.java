package com.nucleolab.physics.progression;

import com.nucleolab.physics.engineering.SiteWork.Service;
import com.nucleolab.physics.plant.*;
import com.nucleolab.physics.reactor.HeatCycle;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.plant.ReactorArchetype.*;
import static com.nucleolab.physics.plant.IndustrialRoutes.*;

class CollectiveTests {
    @Test void uniqueContributionsDoNotCarryTeammatesIntoSoloPlay(){
        var a=new Honours();var b=new Honours();var group=new Honours();
        for(String e:new String[]{"lesson/1","lesson/2","exp/1","nuclide/c14","quiz/13","care/a"})a.add(e);
        for(String e:new String[]{"lesson/4","lesson/8","exp/1","quiz/13","drill/s/1","works/1"})b.add(e);
        group.merge(a);group.merge(b);
        assertEquals(15,group.lessons());assertEquals(3,a.lessons());assertEquals(12,b.lessons());
        assertEquals(34,group.points());assertEquals(2,group.rank());
        assertFalse(group.merge(b));assertEquals(1,group.count("quiz"));
    }
    @Test void wingsRequireEvidenceAndCombineInEitherOrder(){
        var a=new Honours();var b=new Honours();
        for(String e:new String[]{"show/particle","show/oklo","show/healer","beam/ssrf","show/polar"})a.add(e);
        for(String e:new String[]{"show/bubble","show/honour","care/1","show/movie","beam/heps","show/abyss","show/burst"})b.add(e);
        assertEquals(0,a.wings());assertEquals(0,b.wings());
        var first=new Honours();var second=new Honours();
        first.merge(a);first.merge(b);second.merge(b);second.merge(a);
        assertEquals(31,first.wings());assertEquals(31,second.wings());
        assertEquals(.896,Honours.recovery(.8,true),1e-9);
        assertEquals(1,Honours.recovery(.96,true),1e-9);
        assertEquals(9,Honours.decaySeconds(200,"lu177",true),1e-9);
        assertEquals(10,Honours.decaySeconds(200,"u238",true),1e-9);
    }
    @Test void industrialTemperatureIsCelsiusNotKelvin(){
        for(var a:ReactorArchetype.values()){
            assertFalse(of(a).industrial(850));
            assertEquals(a==GFR||a==HTGR_VHTR,of(a).industrial(1123.15));
            assertFalse(of(a).industrial(Double.NaN));
        }
        var in=new PowerIslandState(1,1,1,1,.32,100,0,0);
        for(var a:new ReactorArchetype[]{PWR,BWR,SMR_INTEGRAL}){
            assertEquals(135,of(a).dispatch(in,false).electricalFePerTick(),1e-9);
            assertTrue(of(a).dispatch(in,true).electricalFePerTick()>135);
        }
        for(var a:new ReactorArchetype[]{SFR,LFR,MSR_FAST,MSR_THERMAL}){
            assertSame(RECYCLE,of(a));assertEquals(100,of(a).accrue(100,50,true));
            assertEquals(10,of(a).accrue(10,50,false));
        }
        assertSame(MEDICAL,of(PHWR_CANDU));
        assertEquals(0,MEDICAL.accrue(0,0,true));
    }
    @Test void noPromotionFromRepairs(){
        var record=Service.FIRST;
        for(int i=0;i<100;i++)record=record.safeRepair();
        assertEquals(1,record.grade());assertEquals(0,record.points());assertEquals(0,record.projects());
        record=record.accept(1).accept(1);assertEquals(2,record.grade());
        record=record.accept(2).accept(2).accept(2);assertEquals(3,record.grade());
        var demoted=record.incident().safeRepair();
        assertEquals(1,demoted.safeRun());assertEquals(record.points(),demoted.points());
        assertEquals(record, new Service(demoted.projects(),demoted.points(),demoted.skilled(),record.safeRun(),demoted.drills()));
    }
    @Test void moraleAndOpticsNeverOverrideMedicalLeave(){
        var shift=com.nucleolab.physics.engineering.SiteWork.Shift.CLEAR;
        var normal=com.nucleolab.physics.engineering.SiteWork.pace(2,12000,shift);
        var sick=com.nucleolab.physics.engineering.SiteWork.support(normal,true,false,false);
        var fast=com.nucleolab.physics.engineering.SiteWork.support(normal,false,true,true);
        assertTrue(sick.interval()>normal.interval()&&sick.panels()<normal.panels());
        assertTrue(fast.interval()<normal.interval()&&fast.panels()>normal.panels());
        var stop=com.nucleolab.physics.engineering.SiteWork.pace(2,12000,com.nucleolab.physics.engineering.SiteWork.Shift.MEDICAL);
        assertEquals(stop,com.nucleolab.physics.engineering.SiteWork.support(stop,false,true,true));
    }
    @Test void teachingSupplyAndInstrumentLimits(){
        assertEquals(3000,HeatCycle.teaching(80000,.25));assertEquals(90,HeatCycle.teaching(100,.25));
        assertEquals(0,HeatCycle.teaching(12000,0));
        assertTrue(InstrumentCheck.valid(0,71999));assertFalse(InstrumentCheck.valid(0,72000));
        assertFalse(InstrumentCheck.valid(1,0));assertFalse(InstrumentCheck.valid(-1,10));
        assertEquals(100,InstrumentCheck.display(100,true));assertTrue(InstrumentCheck.display(100,false)>100);
        for(int x=-100;x<100;x++)assertTrue(Math.abs(x-InstrumentCheck.coordinate(x,false))<=2);
    }
}
