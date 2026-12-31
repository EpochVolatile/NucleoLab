package com.nucleolab.physics.engineering;

import org.junit.jupiter.api.Test;
import static com.nucleolab.physics.engineering.SiteWork.*;
import static com.nucleolab.physics.engineering.SiteWork.Shift.*;
import static org.junit.jupiter.api.Assertions.*;

class SiteWorkTest {
    @Test void noExperienceFromDrillsAloneOrRepeatingEasyTasks() {
        Service junior = Service.FIRST;
        assertThrows(IllegalArgumentException.class, () -> junior.accept(2));
        assertEquals(1, junior.safeDrill().safeDrill().safeDrill().grade());
        var engineer = junior.accept(1).accept(1);
        assertEquals(2, engineer.grade());
        var specialist = engineer;
        for (int i=0; i<40; i++) specialist = specialist.accept(0);
        assertEquals(2, specialist.grade());
        assertEquals(2, specialist.accept(2).grade());
        var master = engineer.accept(2).accept(2).accept(1);
        assertEquals(3, master.grade());
        assertEquals(1, master.incident().grade());
        var restored=master.incident().safeRepair().safeRepair().safeRepair();
        assertEquals(3,restored.grade());
        assertEquals(master.points(),restored.points());
        assertEquals(master.projects(),restored.projects());
        assertEquals(master.skilled(),restored.skilled());
        assertEquals(0,restored.drills());
        assertEquals(restored,restored.safeRepair());
        assertEquals(3, master.incident().accept(1).accept(1).safeDrill().grade());
        var cap = new Service(Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, 0);
        assertEquals(cap, cap.accept(3));
    }

    @Test void bufferLoadSkillAndConvalescenceAffectSpeedButNotTheBill() {
        for(int level=1;level<=3;level++){
            int last=0;
            for(int energy:new int[]{-1,0,31,32,1199,1200,11999,12000,BUFFER}){
                var normal=pace(level,energy,CLEAR);
                assertTrue(normal.panels()>=last);
                last=normal.panels();
                assertTrue(last*UNIT_FE<=Math.max(0,energy));
                assertEquals(2*normal.interval(),pace(level,energy,LIGHT).interval());
                assertTrue(pace(level,energy,RECOVERED).panels()>=last);
                assertEquals(0,pace(level,energy,MEDICAL).panels());
                assertEquals(0,pace(level,energy,SHELTER).panels());
            }
        }
        assertTrue(pace(3,BUFFER,CLEAR).panels()>pace(2,BUFFER,CLEAR).panels());
        assertTrue(pace(3,BUFFER,CLEAR).interval()<pace(1,BUFFER,CLEAR).interval());
        assertEquals(0,pace(1,UNIT_FE-1,CLEAR).panels());
        assertEquals(1,pace(1,UNIT_FE,CLEAR).panels());
    }

    @Test void starterSupplyRunsAThirtyPanelJobWithoutEarlyPromotionOrFreeEnergy() {
        Service worker=Service.FIRST;
        int remaining=30, buffer=0, ticks=0, supplied=0, ready=0;
        while(remaining>0 && ticks<600) {
            int add=Math.min(5,30*UNIT_FE-supplied);
            supplied+=add;
            buffer+=add;
            if(ticks<ready){ticks++;continue;}
            var pace=pace(worker.grade(),buffer,CLEAR);
            if(pace.panels()==0) { ticks++; continue; }
            assertEquals(1,pace.panels());
            assertEquals(7,pace.interval());
            remaining-=pace.panels();
            buffer-=UNIT_FE;
            ready=ticks+pace.interval();
            ticks++;
            assertEquals(1,worker.grade());
            assertEquals((30-remaining)*UNIT_FE+buffer,supplied);
        }
        assertEquals(0,remaining);
        assertEquals(0,buffer);
        assertEquals(960,supplied);
        assertEquals(14,pace(1,UNIT_FE,LIGHT).interval());
        assertEquals(6,pace(1,1200,CLEAR).interval());
    }

    @Test void emergencyWithdrawalCannotBeOverriddenByRecovery() {
        assertEquals(RECOVERED,shift(0,true,false));
        assertEquals(LIGHT,shift(1,true,false));
        assertEquals(MEDICAL,shift(2,true,false));
        assertEquals(MEDICAL,shift(3,false,false));
        assertEquals(SHELTER,shift(0,true,true));
        assertEquals(SHELTER,shift(3,false,true));
    }
}
