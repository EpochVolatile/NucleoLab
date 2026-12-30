package com.nucleolab.physics.orbital;

import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.physics.expedition.RadiantBus;
import org.junit.jupiter.api.Test;
import static com.nucleolab.physics.orbital.HeatLoop.*;
import static com.nucleolab.physics.orbital.StationKeeping.*;
import static org.junit.jupiter.api.Assertions.*;

class OrbitTest {
    @Test void shortPulsesBalanceWhileCumulativeImpulseAndExhaustAreCharged(){
        int paid=0;
        for(int i=0;i<PERIOD;i++){
            assertEquals(i<BURN,propellant(i)>0);
            assertTrue(trimMS(i)>=0);
            paid+=propellant(i);
        }
        assertEquals(flowKgS()*1e9*BURN/TICKS,paid,.5);
        assertEquals(manoeuvreMS(BURN)*VEHICLE_KG,paid*1e-9*ISP_S*G0,3e-5);
        assertTrue(beamWatts()/(WATTS*ENGINES)>.70 && beamWatts()/(WATTS*ENGINES)<.72);
        assertEquals(0,trimMS(PERIOD));
        assertTrue(trimMS(BURN)>trimMS(BURN+SETTLE));
        assertThrows(IllegalArgumentException.class,()->propellant(-1));
    }
    @Test void vacuumIsSignedAndConvectionBelongsToAir(){
        assertEquals(0,cooling(Site.DEEP,55,FACES).total());
        assertTrue(cooling(Site.ORBIT,190,FACES).total()<0);
        assertEquals(0,cooling(Site.ORBIT,400,FACES).convectionW());
        assertEquals(9*FACES*110,cooling(Site.AIR,400,FACES).convectionW());
        assertEquals(RadiantBus.exchange(370,235,FACES,.88),cooling(Site.ORBIT,370,FACES).total(),1e-8);
        assertEquals(cooling(Site.DEEP,430,FACES).total()/2,cooling(Site.DEEP,430,PANELS).total());
        assertThrows(IllegalArgumentException.class,()->cooling(Site.AIR,400,-1));
    }
    @Test void drawerAndFuelCloseTheFirstLawInEveryDispatch(){
        for(Site site:Site.values())for(int supply:new int[]{0,15,102,1000}){
            for(int charge:new int[]{0,24,24000,23999})for(boolean thrust:new boolean[]{true,false}){
                var f=step(site,390,FACES,charge,supply,true,thrust,175);
                assertTrue(f.stored()>=0 && f.stored()<=Dispatch.STORAGE && f.fuelUsed()<=supply);
                assertEquals(f.fuelUsed()-f.load(),f.stored()-charge);
                assertEquals(f.thermalW()*RadiantBus.EFFICIENCY,f.generatedW());
                double work=(f.stored()-charge)*WE_PER_FE_T;
                double exhaust=thrust && f.powered()?beamWatts():0;
                assertEquals(f.thermalW(),work+exhaust+f.heatW(),1e-7);
                assertEquals(f.heatW(),(f.nextK()-390)*C_J_K*TICKS+f.sink().total(),1e-6);
                if(!f.powered()){
                    assertEquals(charge,f.stored());
                    assertEquals(0,f.fuelUsed());
                }
            }
        }
    }
    @Test void fullLoadStabilisesAndAClosedApertureHeatsUp(){
        double k=300,blocked=k;
        for(int i=0;i<6000;i++){
            var a=step(Site.ORBIT,k,FACES,24000,500,true,false,CAPACITY-HOTEL_FE);
            assertEquals(1_000_000,a.thermalW());
            assertFalse(a.hot());
            k=a.nextK();
            if(blocked<TRIP_K)blocked=step(Site.ORBIT,blocked,PANELS,24000,500,true,false,CAPACITY-HOTEL_FE).nextK();
        }
        assertTrue(blocked>=TRIP_K);
        assertEquals(1_000_000,cooling(Site.ORBIT,k,FACES).total(),.001);
        assertThrows(IllegalArgumentException.class,()->step(Site.AIR,Double.NaN,1,0,0,false,false,0));
    }
    @Test void openBreakersExchangeOnlyHeatEvenWithinStandbyTolerance(){
        for(Site site:Site.values()){
            for(double start:new double[]{400,site.sink-.0007,site.sink+.00075,site.sink/2.}){
                var coast=step(site,start,FACES,5000,240000,false,false,0);
                assertEquals(0,coast.thermalW());
                assertEquals(0,coast.generatedW());
                assertEquals(0,coast.load());
                assertEquals(0,coast.fuelUsed());
                assertEquals(5000,coast.stored());
                assertEquals(-coast.sink().total(),(coast.nextK()-start)*C_J_K*TICKS,1e-6);
                assertTrue(Math.abs(coast.nextK()-site.sink)<Math.abs(start-site.sink));
                assertEquals(Math.abs(start-site.sink)<.001,equilibrated(site,start));
                assertEquals(start,step(site,start,0,5000,240000,false,false,0).nextK());
            }
        }
    }
    @Test void noGrowthDuringBoostOrInTheRing(){
        assertEquals(.0895,ringG(20,2),.001);
        assertFalse(FlightCrystal.qualified(FlightCrystal.defectsPerMillion(ringG(20,2),0)));
        for(var mode:Phase.values())for(boolean isolated:new boolean[]{true,false}){
            double ppm=FlightCrystal.defects(mode,isolated);
            assertEquals(mode==Phase.COAST,FlightCrystal.qualified(ppm));
            assertTrue(ppm>0);
        }
        assertFalse(FlightCrystal.qualified(Double.NaN));
        assertTrue(FlightCrystal.defectsPerMillion(1,0)>500*FlightCrystal.defects(Phase.COAST,true));
    }
    @Test void directionDurationAndTrackUseIndependentMeasurements(){
        for(int i=0;i<94;i++)for(boolean deep:new boolean[]{true,false}){
            var shot=new SkySurvey.Watch(i,deep);
            assertTrue(shot.t90()>0 && shot.t90()<SkySurvey.BINS*shot.binSeconds());
            assertEquals(shot.fast(),shot.t90()<2);
            assertTrue(shot.hardness()>0);
            int ok=0;
            for(int k=0;k<4;k++)if(shot.track(k).positron())ok++;
            assertEquals(1,ok);
            assertTrue(shot.track(shot.selected()).positron());
            double ra=Math.toRadians(shot.point().raDeg()), dec=Math.toRadians(shot.point().decDeg());
            double x=shot.head(0)-shot.head(1),y=shot.head(2)-shot.head(3),z=shot.head(4)-shot.head(5);
            double n=Math.sqrt(x*x+y*y+z*z);
            assertEquals(x/n,Math.cos(dec)*Math.cos(ra),1e-12);
            assertEquals(y/n,Math.cos(dec)*Math.sin(ra),1e-12);
            assertEquals(z/n,Math.sin(dec),1e-12);
        }
        assertThrows(IllegalArgumentException.class,()->new SkySurvey.Watch(1,false).timeAt(Double.NaN));
    }
    @Test void displayedHitsFollowSignedRigidityAndFitTheTracker(){
        for(int n=0;n<47;n++){
            var watch=new SkySurvey.Watch(n,true);
            for(int i=0;i<4;i++){
                var track=watch.track(i);
                double r=track.bendRadiusM();
                for(int sample=0;sample<=7;sample++){
                    double x=.2*sample, offset=track.offsetM(x);
                    assertEquals(r,Math.hypot(r-Math.abs(offset),x),1e-9);
                    if(x>0)assertEquals(Math.signum(track.rigidityGV()),Math.signum(offset));
                    assertTrue(Math.abs(offset)*1500<22);
                }
                assertThrows(IllegalArgumentException.class,()->track.offsetM(r+1));
            }
        }
    }
    @Test void practiceIsInterruptibleAndCannotBypassRepair(){
        for(var cause:java.util.List.of(Recovery.Cause.POWER,Recovery.Cause.WING)){
            var real=Recovery.trip(cause,false);
            for(var action:Recovery.Action.values())assertEquals(real,real.press(action,false));
            var drill=Recovery.trip(cause,true);
            assertEquals("A",drill.press(Recovery.Action.RESET,true).grade());
            for(int n=0;n<3;n++){
                assertEquals(n,drill.step());
                drill=drill.press(drill.recommended(),true);
            }
            assertEquals(drill,drill.press(Recovery.Action.RESET,false));
            assertEquals("S",drill.grade());
            assertFalse(drill.press(Recovery.Action.RESET,true).active());
        }
    }
}
