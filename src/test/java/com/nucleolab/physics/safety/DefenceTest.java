package com.nucleolab.physics.safety;

import static com.nucleolab.physics.safety.Defence.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

class DefenceTest {
    private static final Snapshot AT_POWER = new Snapshot(970,672,15.4,1);
    private static Trial play(Case scenario, Snapshot start, String choices) {
        Trial t=Defence.start(scenario,start);
        int turn=0;
        while(!t.done()){
            char c=turn<choices.length()?choices.charAt(turn):'.';
            t=next(t,Move.values()["abc.".indexOf(c)]);
            assertTrue(++turn<=scenario.limit());
        }
        return t;
    }

    @Test void everyCaseHasACleanRecoveryAndNoActionFails() {
        var plans=new String[]{"abbb","abc","abc","aaa..bbbc","abbb"};
        for (Case scenario:CASES) {
            for (var sample:new Snapshot[]{AT_POWER,new Snapshot(.1,300,0,1),new Snapshot(7200,2500,40,.80)}) {
                var clear=play(scenario,sample,plans[scenario.ordinal()]);
                assertEquals(Grade.S,clear.grade(),clear.toString());
                assertTrue(clear.restored() && !clear.release() && clear.margin()>=.21);
                assertSame(clear,next(clear,Move.THIRD));
                var ignored=play(scenario,sample,"");
                assertEquals(Grade.B,ignored.grade());
                if(scenario==Case.XENON) assertTrue(ignored.restored() && ignored.error()>.30);
                else assertEquals(scenario.limit(),ignored.turn());
            }
        }
        assertEquals(Grade.A,play(Case.PUMP,AT_POWER,"acc").grade());
        assertTrue(play(Case.PUMP,AT_POWER,"").release());
        assertTrue(play(Case.LEAK,AT_POWER,"").release());
        assertTrue(play(Case.HYDROGEN,AT_POWER,"").release());
    }
    @Test void mechanismsAreDistinctAndPassiveActionsPersist() {
        var pump=start(Case.PUMP,AT_POWER);
        var coast=next(pump,Move.WAIT);
        var flow=next(pump,Move.FIRST);
        assertTrue(flow.reserve()>coast.reserve() && flow.heat()<coast.heat());
        assertTrue(next(flow,Move.WAIT).reserve()>next(coast,Move.WAIT).reserve());
        var leak=start(Case.LEAK,AT_POWER);
        var prhr=next(leak,Move.FIRST);
        var makeup=next(leak,Move.SECOND);
        assertTrue(prhr.heat()<makeup.heat() && prhr.reserve()<makeup.reserve());
        var gas=start(Case.HYDROGEN,AT_POWER);
        var spray=next(gas,Move.SECOND);
        var par=next(gas,Move.FIRST);
        assertEquals(next(gas,Move.WAIT).reserve(),spray.reserve());
        assertTrue(spray.pressure()<par.pressure() && par.reserve()<spray.reserve());
        assertEquals(Grade.A,play(Case.HEAT,new Snapshot(970,672,15.4,0),"bbb").grade());
        var shifted=next(start(Case.HEAT,AT_POWER),Move.FIRST);
        assertTrue(shifted.burden()>0 && shifted.reserve()<AT_POWER.freeSalt());
        assertEquals(1,AT_POWER.freeSalt());
        assertEquals(Grade.A,play(Case.HEAT,AT_POWER,"bbba").grade());
    }
    @Test void xenonHasDelayedPeakAndOvercompensationCanSpoilRecovery() {
        Trial t=start(Case.XENON,AT_POWER);
        double peak=0;int peakTurn=0;
        for(int i=0;i<10;i++){
            t=next(t,Move.WAIT);
            if(t.burden()>peak){peak=t.burden();peakTurn=t.turn();}
        }
        assertTrue(peakTurn>1 && peakTurn<7 && t.burden()<peak*.40);
        assertTrue(play(Case.XENON,AT_POWER,"aaaaaa...").error()>.30);
        assertEquals(Grade.B,play(Case.XENON,AT_POWER,"aaaaaa...").grade());
    }
    @Test void allScoresAccountForHistoryAcrossRandomControlPaths() {
        var r=new SplittableRandom(9);
        for(int i=0;i<3000;i++){
            var t=start(CASES.get(i%5),new Snapshot(1+r.nextDouble()*6000,350+r.nextDouble()*1400,16,r.nextDouble()));
            while(!t.done()){
                var move=Move.values()[r.nextInt(4)];
                var u=next(t,move);
                assertEquals(u,next(t,move));
                assertTrue(u.turn()==t.turn()+1 && u.peak()>=t.peak() && u.pressureSwing()>=t.pressureSwing());
                assertTrue(u.heat()>=.28 && u.heat()<=1.8 && u.reserve()>=0 && u.pressure()>0 && u.load()>0);
                assertFalse(t.release()&&!u.release());
                if(u.release())assertEquals(Grade.B,u.grade());
                t=u;
            }
        }
        assertThrows(IllegalArgumentException.class,()->new Snapshot(0,300,1,1));
        assertThrows(IllegalArgumentException.class,()->new Snapshot(3,Double.NaN,1,.5));
        assertThrows(IllegalArgumentException.class,()->new Snapshot(3,350,Double.POSITIVE_INFINITY,.5));
        assertThrows(IllegalArgumentException.class,()->new Snapshot(3,350,2,1.1));
    }
}
