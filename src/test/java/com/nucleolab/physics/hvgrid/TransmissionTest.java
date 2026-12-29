package com.nucleolab.physics.hvgrid;

import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.hvgrid.Transmission.*;
import static com.nucleolab.physics.hvgrid.SensibleHeat.*;

final class TransmissionTest {
    @Test void sagAndWireLengthAreIndependentOfClickOrder(){
        for(int d=32;d<=48;d++)for(int y=-12;y<=12;y++){
            assertEquals(2+y*.5-sag(d),height(2,2+y,d,.5),1e-10);
            assertEquals(length(d,y),length(d,-y),1e-10);
            assertTrue(length(d,y)>Math.hypot(d,y));
            for(int k=0;k<=16;k++)assertEquals(height(2,2+y,d,k/16.),height(2+y,2,d,1-k/16.),1e-10);
        }
        assertThrows(IllegalArgumentException.class,()->height(0,1,32,Double.NaN));
    }
    @Test void voltageAndPowerObeySquareLawBeforeTransformerLosses(){
        assertEquals(400,resistiveLoss(4000,4,400));
        assertEquals(1600,resistiveLoss(8000,4,400));
        assertEquals(1,resistiveLoss(4000,4,8000));
        assertThrows(IllegalArgumentException.class,()->resistiveLoss(500,1,0));
        var hv=dispatch(BATCH,BATCH,300,true);
        assertTrue(hv.meter().efficiency()>.95 && hv.meter().efficiency()<.99);
        assertTrue(hv.delivered()>dispatch(BATCH,BATCH,300,false).delivered()*30);
    }
    @Test void raisedVoltageStaysEfficientAcrossEveryPermittedDistanceAtRating(){
        for(int count=1;count<MAX_TOWERS;count++){
            for(int metres=MIN_SPAN;metres<=MAX_SPAN;metres++){
                var b=dispatch(BATCH,BATCH,count*length(metres,MAX_RISE),true);
                assertTrue(b.delivered()>=BATCH*.95 && b.delivered()<=BATCH*.99,
                        ()->"Outside design range "+b);
            }
        }
    }
    @Test void noFeeForNoDemandAndIntegralPaymentsCannotOverfill(){
        for(int d:new int[]{0,32,48,180,300,720})for(boolean hv:new boolean[]{true,false}){
            var none=dispatch(Integer.MAX_VALUE,-1,d,hv);
            assertEquals(0,none.spent());
            assertEquals(0,dispatch(-1,800,d,hv).spent());
            for(int n=0;n<=BATCH;n+=7) {
                var b=dispatch(Integer.MAX_VALUE,n,d,hv);
                assertTrue(b.spent()<=BATCH && b.delivered()<=n && b.lost()>=0);
                assertEquals(b.delivered(),(int)Math.floor(b.meter().efficiency()*b.spent()));
                if(b.spent()>0)assertTrue((b.spent()-1)*read(b.spent()-1,d,hv).efficiency()<b.delivered());
            }
        }
        assertThrows(IllegalArgumentException.class,()->dispatch(1,1,Double.NaN,true));
    }
    @Test void tapsReuseUnusedCapacityAndRotateScarceBatches(){
        assertArrayEquals(new int[]{1,5,4},divide(10,new int[]{1,20,20},0));
        assertArrayEquals(new int[]{0,0,1},divide(1,new int[]{4,4,4},2));
        var r=new Random(261);
        for(int i=1;i<=15;i++)for(int n=0;n<500;n++){
            int[] needs=r.ints(i,0,2000).toArray();
            int supply=r.nextInt(BATCH);
            var split=divide(supply,needs,n);
            assertEquals(Math.min(supply,Arrays.stream(needs).sum()),Arrays.stream(split).sum());
            for(int m=0;m<i;m++)assertTrue(split[m]>=0 && split[m]<=needs[m]);
        }
    }
    @Test void chargingCoolingAndWithdrawalAreConservative(){
        assertEquals(4_950_000_000L,CAPACITY);
        assertEquals(427.5,meanCelsius(CAPACITY/2),1e-8);
        long q=charge(0,5000);
        assertEquals(4_800_000,q);
        assertEquals(1920,reserve(q));
        assertTrue(hold(q,1)<q);
        assertEquals(0,release(q,9999));
        assertEquals(0,room(CAPACITY));
        assertEquals(0,reserve(-1));
        assertEquals(0,hold(q,Long.MAX_VALUE));
        assertEquals(hold(q,100),hold(hold(q,40),60),1);
        assertTrue(charge(CAPACITY-1,Integer.MAX_VALUE)<CAPACITY);
        assertThrows(IllegalArgumentException.class,()->energy(1,-1,1));
        assertThrows(IllegalArgumentException.class,()->hold(7,-1));
    }
}
