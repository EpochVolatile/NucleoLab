package com.nucleolab.physics;

import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.engineering.SiteWork;
import com.nucleolab.physics.expedition.Traverse;
import com.nucleolab.physics.hvgrid.SensibleHeat;
import com.nucleolab.physics.hvgrid.Transmission;
import com.nucleolab.physics.oncology.Exposure;
import com.nucleolab.physics.orbital.StationKeeping;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LongRunTest {
    @Test void hundredDaysOfLoadedEquipment() {
        long heat=0, supplied=0, delivered=0, losses=0, xe=0, admitted=0, drawn=0;
        double ppm=Atmosphere.START, air=Exposure.OUTDOOR;
        var health=Exposure.Health.CLEAR;
        var rules=new Exposure.Rules(true,false,1,1);
        var crew=SiteWork.Service.FIRST;
        for(int tick=0;tick<2_400_000;tick++){
            int phase=tick%StationKeeping.PERIOD;
            xe+=StationKeeping.propellant(phase);
            var parked=Traverse.command(0,0,0,false,0,1024);
            if(parked.energy()!=0 || parked.speed()!=0)fail("Parked motion at "+tick);
            if(tick%Transmission.PERIOD==0){
                var batch=Transmission.dispatch(Transmission.BATCH,Transmission.BATCH,240,true);
                supplied+=batch.spent();
                losses+=batch.lost();
                delivered+=batch.delivered();
                int in=Math.min(SensibleHeat.room(heat),batch.delivered());
                heat=SensibleHeat.charge(heat,in);
                admitted+=in;
                int out=SensibleHeat.reserve(heat);
                heat=SensibleHeat.release(heat,out);
                drawn+=out;
                if(heat<0 || heat>SensibleHeat.CAPACITY || losses<0 || delivered+losses!=supplied)
                    fail("Energy ledger at "+tick);
            }
            if(tick%20==0){
                air=Exposure.room(air,true,9,1,false,tick%24000>=12000,1);
                ppm=Atmosphere.change(ppm,tick%24000<12000?25:-25,1);
                health=health.advance(new Exposure.Air(air,0,0),rules,1,.5,0);
                if(!Double.isFinite(air+ppm+health.score()+health.elapsed()) || ppm<Atmosphere.MIN || ppm>Atmosphere.MAX)
                    fail("Non-finite environment at "+tick);
            }
            if(tick%600==0)crew=crew.accept(crew.grade());
        }
        assertTrue(supplied>Integer.MAX_VALUE);
        assertEquals(admitted*SensibleHeat.IN_J-drawn*SensibleHeat.OUT_J,heat);
        assertEquals(4000,crew.projects());
        assertEquals(3,crew.grade());
        assertTrue(xe>0);
        assertEquals(Atmosphere.START,ppm,1e-6);
        System.out.printf("ticks=2400000 supplied=%d delivered=%d losses=%d heat=%d xe=%d projects=%d%n",
                supplied,delivered,losses,heat,xe,crew.projects());
    }
}
