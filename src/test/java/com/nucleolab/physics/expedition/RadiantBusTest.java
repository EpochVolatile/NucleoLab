package com.nucleolab.physics.expedition;

import com.nucleolab.physics.radiation.DoseBreakdown;
import static com.nucleolab.physics.expedition.RadiantBus.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class RadiantBusTest {
    @Test void blackbodyAndReversedExchange(){
        assertEquals(459.30032794,exchange(300,0,1,1),1e-7);
        assertEquals(16*exchange(300,0,1,1),exchange(600,0,1,1),1e-9);
        assertEquals(0,exchange(450,450,40,.88));
        assertEquals(-exchange(300,440,6,.8),exchange(440,300,6,.8));
        for(double x:new double[]{-1,Double.NaN,Double.POSITIVE_INFINITY})
            assertThrows(IllegalArgumentException.class,()->exchange(x,0,10,.9));
        assertThrows(IllegalArgumentException.class,()->exchange(10,0,10,1.1));
    }
    @Test void dispatchBoundedAndClosedAtAllObstructions(){
        for(var site:Site.values()){
            int prev=0;
            for(int n=0;n<=FACES;n++){
                var flow=settle(site,n,ROD_FE,1000);
                assertTrue(flow.fe()>=prev && flow.fe()<=200);
                prev=flow.fe();
                assertTrue(flow.temperature()<=LIMIT_K+1e-8);
                assertEquals(flow.rejected(),exchange(flow.temperature(),site.sink,n,EMISSIVITY),1e-7);
                assertEquals(flow.watts()/EFFICIENCY,flow.watts()+flow.rejected(),1e-8);
                assertEquals(flow.fe()*500,flow.watts()*INTERVAL);
                assertEquals(Math.min(3,prev),settle(site,n,3,900).fe());
                assertEquals(Math.min(4,prev),settle(site,n,200,4).fe());
            }
            assertEquals(200,prev);
        }
        assertTrue(settle(Site.HOT,12,200,200).fe()<settle(Site.DARK,12,200,200).fe());
        assertThrows(IllegalArgumentException.class,()->settle(Site.DARK,41,200,200));
    }
    @Test void roverEnvelopeAndUpgrades(){
        assertEquals(.48,shell(new DoseBreakdown(0,0,1,0)).total());
        assertTrue(coolingLoad(Site.HOT,false)>coolingLoad(Site.HOT,true));
        double lift=0,distance=0;
        for(int i=0;i<AIR_TICKS;i++){var f=glide(i,1);lift+=f.lift();distance+=f.forward();assertTrue(f.turn()<0);}
        assertEquals(1.68,lift,1e-8);
        assertEquals(16.32,distance,1e-8);
        assertThrows(IllegalArgumentException.class,()->glide(AIR_TICKS,1));
        assertEquals(75,demand(100));
        assertEquals(1,demand(1));
        assertEquals(0,demand(0));
    }
}
