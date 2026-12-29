package com.nucleolab.physics.climate;

import static com.nucleolab.physics.climate.TownEvolution.*;
import static com.nucleolab.physics.climate.TownEvolution.Grade.*;
import static com.nucleolab.physics.climate.TownEvolution.Need.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

final class TownEvolutionTest {
    @Test void cleanEnergyCannotSubstituteForPeopleOrCare(){
        assertEquals(RESIDENT,new Services(0,true,0,true,true,true).need());
        assertEquals(HEAT,new Services(1,false,0,true,true,true).need());
        assertEquals(AIR,new Services(1,true,0,false,true,true).need());
        assertEquals(CARE,new Services(1,true,0,true,false,true).need());
        assertEquals(LIGHT,new Services(1,true,0,true,true,false).need());
        assertEquals(READY,new Services(1,true,5,true,true,true).need());
        for(double bad:new double[]{Math.nextUp(5d),-1,Double.NaN,Double.POSITIVE_INFINITY})
            assertEquals(AIR,new Services(1,true,bad,true,true,true).need());
    }

    @Test void gradesTakeSixAndThirtyObservationsEvenIfTheClockJumps(){
        State a=START;
        for(int i=1;i<=40;i++) {
            assertSame(a,a.next(SLEEP));
            a=a.next(READY);
            assertEquals(i<6?VILLAGE:i<30?DEMONSTRATION:SCIENCE,a.grade());
            assertEquals(Math.min(i,30),a.points());
        }
        assertEquals(100,a.percent());
        assertEquals(VILLAGE,a.active(SLEEP));
        assertEquals(SCIENCE,a.active(READY));
    }

    @Test void losingHeatSuspendsBenefitsBeforeTheTownLosesItsGrade(){
        var current=new State(30,SCIENCE);
        for(int i=1;i<=15;i++){
            current=current.next(HEAT);
            assertEquals(VILLAGE,current.active(HEAT));
            assertEquals(i<=5?SCIENCE:i<15?DEMONSTRATION:VILLAGE,current.grade());
            assertEquals(current,new State(current.points(),current.grade()));
        }
        assertEquals(START,current);
        assertEquals(0,cropChance(VILLAGE));
        assertEquals(0,cropChance(VILLAGE,true));
        assertEquals(.17,cropChance(DEMONSTRATION,true),1e-12);
        assertEquals(.30,cropChance(SCIENCE,true),1e-12);
        assertTrue(cropChance(SCIENCE)>cropChance(DEMONSTRATION));
    }
}
