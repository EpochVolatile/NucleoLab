package com.nucleolab.physics.climate;

import static com.nucleolab.physics.climate.Dispatch.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.api.Test;

class DispatchTest {
    @Test void protectedReserveOnlyServesCriticalLoads() {
        int minimum=reserve(25, STORAGE);
        var s=new Window(80,minimum+140,minimum);
        assertEquals(new Payment(80,20),s.settle(Priority.ESSENTIAL,100));
        assertEquals(120,s.quote(Priority.NORMAL,900));
        assertEquals(0,s.quote(Priority.SURPLUS,50));
        s.settle(Priority.NORMAL,120);
        assertEquals(0,s.quote(Priority.NORMAL,80));
        assertEquals(340,s.quote(Priority.ESSENTIAL,900));
        assertEquals(0,s.topUp(600,0).input());
    }

    @Test void aRejectedOfferIsStillAvailableToTheNextLoad() {
        var s=new Window(150,0,0);
        assertEquals(150,s.quote(Priority.ESSENTIAL,230));
        assertEquals(150,s.quote(Priority.ESSENTIAL,230));
        assertEquals(new Payment(20,0),s.settle(Priority.ESSENTIAL,20));
        assertEquals(130,s.quote(Priority.SURPLUS,420));
        assertThrows(IllegalArgumentException.class,()->s.settle(Priority.NORMAL,131));
        assertThrows(IllegalArgumentException.class,()->s.settle(Priority.SURPLUS,-1));
        assertEquals(130,s.topUp(200,0).input());
    }

    @Test void exactStorageCostAcrossManySmallInputs() {
        int booked=0,lost=0,carry=0;
        for(int i=0;i<1000;i++) {
            var slice=charge(1,STORAGE,carry);
            booked+=slice.saved();
            lost+=slice.dissipated();
            carry=slice.carry();
        }
        assertEquals(900,booked);
        assertEquals(100,lost);
        assertEquals(0,carry);
        assertEquals(new Charge(0,0,0,9),charge(15,0,9));
        assertEquals(new Charge(1,1,0,8),charge(8,1,9));
        assertEquals(0,charge(-30,12,0).input());
    }

    @Test void noBusOverloadOrChargeWhileDischarging() {
        var s=new Window(2*BUS,STORAGE,0);
        assertEquals(BUS,s.quote(Priority.ESSENTIAL,Integer.MAX_VALUE));
        s.settle(Priority.ESSENTIAL,BUS);
        assertEquals(0,s.budget());
        assertEquals(0,s.quote(Priority.NORMAL,1));
        assertEquals(0,s.topUp(200,0).input());
        var blackout=new Window(0,STORAGE,0);
        blackout.settle(Priority.ESSENTIAL,DISCHARGE);
        assertEquals(0,blackout.quote(Priority.ESSENTIAL,1));
        assertEquals(0,blackout.topUp(500,3).input());
    }

    @Test void variableDemandConservesEveryUnitAcrossAFullShift() {
        int stored=0,carry=0;
        long passed=0,loss=0,input=0,unspent=0;
        var random=new Random(7117);
        for(int n=0;n<24000;n++) {
            int supply=n%11<3?0:random.nextInt(LINK+1);
            var s=new Window(supply,stored,reserve(50,STORAGE));
            int delivered=0;
            for(var p:Priority.values()) {
                int want=random.nextInt(610);
                var payment=s.settle(p,random.nextInt(s.quote(p,want)+1));
                delivered+=payment.total();
                if(p==Priority.SURPLUS)assertEquals(0,payment.battery());
            }
            var c=s.topUp(STORAGE-stored,carry);
            int available=supply-delivered+s.discharge()-c.input();
            assertTrue(available>=0 && c.input()+delivered<=BUS && s.discharge()<=DISCHARGE);
            stored+=c.saved()-s.discharge();
            assertTrue(stored>=0 && stored<=STORAGE);
            input+=supply;
            unspent+=available;
            passed+=delivered;
            loss+=c.dissipated();
            carry=c.carry();
            assertEquals(input,unspent+passed+loss+stored);
        }
    }

    @Test void emergencyEstimateUsesEssentialLoadOnly() {
        assertEquals(200,backupSeconds(STORAGE,6));
        assertEquals(-1,backupSeconds(STORAGE,0));
        assertEquals(0,backupSeconds(0,2));
        assertEquals(0,backupSeconds(1,Integer.MAX_VALUE));
        assertEquals(96,testRate(4));
        assertEquals(0,testRate(5));
    }
}
