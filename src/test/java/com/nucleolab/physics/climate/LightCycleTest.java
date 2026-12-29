package com.nucleolab.physics.climate;

import static com.nucleolab.physics.climate.LightCycle.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Random;
import org.junit.jupiter.api.Test;

class LightCycleTest {
    @Test void flameStepsTakeTenMinutesAndEachTransitionIsScheduledOnTime() {
        assertEquals(600,burn(LIFE,0).seconds());
        int[] thresholds = {0,9599,9600,11399,11400,11999,12000,12001};
        int[] levels = {14,14,10,10,5,5,0,0};
        for (int n=0;n<thresholds.length;n++) {
            var b=burn(LIFE,thresholds[n]);
            assertEquals(levels[n],light(b.stage()));
            assertTrue(b.untilNext()<=ACCOUNT && b.untilNext()<=b.left());
            if (b.left()>0) assertTrue(b.untilNext()>0);
        }
        assertEquals(1,burn(LIFE,9599).untilNext());
        assertEquals(1,burn(LIFE,11399).untilNext());
        assertEquals(1,burn(LIFE,11999).untilNext());
        assertEquals(0,burn(LIFE,12000).untilNext());
    }

    @Test void configuredBurnAgreesWithTheAtmosphereAcrossRateChanges() {
        double first=Atmosphere.scaledGrams(burn(LIFE,3_000).grams(),2);
        double last=Atmosphere.scaledGrams(burn(9_000,9_000).grams(),.5);
        assertEquals(21,first+last,1e-10);
        assertEquals(360.0021,Atmosphere.change(Atmosphere.change(360,6,2),18,.5),1e-10);
        assertEquals(0,Atmosphere.scaledGrams(24,0));
        assertEquals(240,Atmosphere.scaledGrams(24,15));
    }

    @Test void cutOrSplitBurnHasTheSameCarbonCost() {
        var random=new Random(2701);
        for (int i=0;i<64;i++) {
            int fuel=LIFE;
            double carbon=0;
            for (int j=0;j<160;j++) {
                var b=burn(fuel,random.nextInt(1,971));
                assertTrue(b.left()>=0 && b.left()<=fuel);
                fuel=b.left();
                carbon+=b.grams();
                assertEquals(24*(LIFE-fuel)/(double)LIFE,carbon,1e-10);
            }
            assertEquals(0,fuel);
            assertEquals(24,carbon,1e-10);
            assertEquals(0,burn(fuel,600).grams());
        }
    }

    @Test void aLongUnloadedIntervalCanOnlyExhaustTheExistingWick() {
        assertEquals(24,burn(Integer.MAX_VALUE,Long.MAX_VALUE).grams());
        assertEquals(0,burn(-3,17).grams());
        assertEquals(10,burn(10,-12000).left());
        assertEquals(.006,burn(3,100).grams(),1e-12);
        assertEquals(0,burn(0,Long.MAX_VALUE).left());
    }

    @Test void twoFeedersNeverBuyTheSamePulseEvenAfterTheGameClockExceedsAnInt() {
        long initial=5_000_000_000L, end=0;
        int paid=0;
        for (long t=initial; t<initial+4000; t+=10) {
            for (int source=0;source<2;source++) if (due(t,end)) {
                end=renew(t,end);
                paid+=Fixture.BAY.pulse();
            }
            assertTrue(end>t && end<=t+SERVICE+CHECK);
            assertEquals(paid,2*(end-initial));
        }
        assertEquals(initial+4040,end);
        assertEquals(40,Fixture.STRIP.pulse());
        assertEquals(120,Fixture.FLOOD.pulse());
        assertEquals(12,Fixture.STRIP.light);
        assertEquals(14,Fixture.BAY.light);
        assertEquals(15,Fixture.FLOOD.light);
    }

    @Test void aShortfallRotatesEvenWhenTheListShrinks() {
        int start=0;
        for (int i=0;i<320;i++) {
            assertEquals(i%32,start);
            start=next(start,32,true);
        }
        assertEquals(1,next(7,3,false));
        assertEquals(0,next(4,0,true));
        assertEquals(0,next(6,1,true));
    }
}
