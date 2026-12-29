package com.nucleolab.physics.ocean;

import static com.nucleolab.physics.ocean.OceanModel.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class OceanModelTest {
    @Test void finiteHeatBudgetIncludingTheLastPartialCycle(){
        int fuel=BURN,store=0,spent=0;
        for(int i=0;i<12000;i++){
            var s=dispatch(fuel,store,37,i%5!=0);
            assertEquals(fuel+store,s.reserve()+s.stored());
            if(i%5==0 || store==37)assertEquals(0,s.generated());
            int step=Math.min(s.stored(),11);
            store=s.stored()-step;
            spent+=step;
            fuel=s.reserve();
        }
        assertEquals(BURN,spent);
        assertEquals(0,store);
        assertThrows(IllegalArgumentException.class,()->dispatch(-1,0,2,true));
    }
    @Test void speedIsBoundedAndAnUnattendedBoatBrakes(){
        double speed=0;
        for(int i=0;i<400;i++){
            var m=step(speed,1,1,false);
            assertTrue(m.speed()>0 && m.speed()<=.18 && m.cost()<=14 && m.yawChange()<0);
            speed=m.speed();
        }
        assertTrue(speed>.15);
        assertEquals(0,step(speed,1,-1,true).speed());
        for(int i=0;i<50;i++)speed=step(speed,0,0,false).speed();
        assertEquals(0,speed);
        assertEquals(0,step(Double.NaN,0,0,false).speed());
        assertEquals(0,step(0,-2,0,false).speed());
    }
    @Test void shieldingActsOnlyOnBackground(){
        assertEquals(1,background(0));
        for(int i=1;i<=RANGE;i++){
            assertTrue(background(i)<background(i-1) && background(i)>0);
            assertTrue(exposure(i,.125)>=exposure(i-1,.125));
        }
        assertTrue(exposure(34,.125)>exposure(16,.125));
        assertEquals(0,exposure(15,.125));
        assertEquals(0,exposure(60,Math.nextDown(PULSE_LOAD)));
        assertEquals(0,exposure(60,Double.NaN));
        assertTrue(exposure(16,.04)>0);
        assertEquals(40,echoMillis(30));
    }
    @Test void anArrayRequiresSeparatedNonCollinearBaselines(){
        assertTrue(triangle(5,0,0,-5));
        assertTrue(triangle(0,-5,5,0));
        assertFalse(triangle(5,0,10,0));
        assertFalse(triangle(1,0,0,8));
        assertFalse(triangle(13,0,-7,0));
        assertFalse(triangle(Integer.MIN_VALUE,1,5,3));
    }
    @Test void sixteenFiniteSeafloorStationsPerChunkAcrossNegativeCoordinates(){
        int seen=0;
        for(int x=-16;x<0;x+=4)for(int z=-16;z<0;z+=4){
            int bit=sector(x,z);
            assertEquals(0,seen&bit);
            assertEquals(bit,sector(x+3,z+3));
            seen|=bit;
        }
        assertEquals(65535,seen);
        assertEquals(1,sector(0,0));
        assertEquals(32768,sector(-1,-1));
    }
}
