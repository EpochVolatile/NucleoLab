package com.nucleolab.physics.expedition;

import com.nucleolab.physics.apps.SourceModel.Isotope;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.nucleolab.physics.expedition.FieldPower.*;

class FieldPowerTest {
    @Test void fiftyDaysOfRecorderReserveReachTheLastTick() {
        long total = 50L * DAY;
        var live = advance(null, 0, CAPACITY, true, true, total);
        assertEquals(total, live.active());
        assertEquals(0.0, live.stored(), 1e-9);
        assertEquals(total, lifetime(null, 0, CAPACITY, true));
        assertEquals(total, advance(null, 0, CAPACITY, true, true, total+3000).active());
        assertEquals(0, advance(null, 0, 0, false, true, Long.MAX_VALUE).active());
    }

    @Test void repeatedDrawerAccountingKeepsTheLastPaidTick() {
        for (int stride : new int[]{1,7,10,33,600}) {
            double stored=CAPACITY;
            long served=0;
            for (long t=0;t<=50L*DAY+stride;t+=stride) {
                var balance=advance(null,0,stored,true,true,stride);
                stored=balance.whole()+Math.max(0,balance.stored()-balance.whole());
                served+=balance.active();
            }
            assertEquals(50L*DAY,served,"stride "+stride);
            assertEquals(0,stored);
        }
    }

    @Test void oneLongAbsenceAgreesWithDirectTickByTickAccounting() {
        for (var cell : Isotope.values()) {
            double activity = .73;
            int n = 176_123;
            double stored = 1234.5, total = 0;
            long served = 0;
            for (int t=0;t<n;t++) {
                double power = cell.fe(cell.remaining(activity, 0, t));
                total += power;
                double energy = stored + power - RECORDER;
                if (energy >= -1e-9) served++;
                stored = Math.clamp(energy, 0, CAPACITY);
            }
            var after = advance(cell, activity, 1234.5, true, true, n);
            assertEquals(served, after.active(), cell.id);
            assertEquals(total, after.generation(), 1e-6, cell.id);
            assertEquals(stored, after.stored(), 1e-6, cell.id);
        }
    }

    @Test void theBatteryCanFillAndDrainDuringASingleAbsence() {
        var cell = Isotope.NICKEL;
        long start = 42_000, half = (long)(20 * cell.gameSeconds());
        double initial = 5000, end = initial;
        // Starting with just 1 FE cannot reach capacity on this nickel lot.
        assertEquals(21299, advance(cell, 1, 1, true, true, 571_070).whole());
        long served = 0, last = start;
        int limit = 2_400_000;
        double peak = 0;
        for (long t=73; t<=limit; t+=73) {
            var step = advance(cell, cell.remaining(1, start, last), end, true, true, 73);
            last += 73;
            end = step.stored();
            peak = Math.max(peak, end);
            served += step.active();
        }
        var entire = advance(cell, 1, initial, true, true, last-start);
        assertEquals(CAPACITY, peak, 1e-6);
        assertTrue(served > half * 3 && served < last-start);
        assertEquals(served, entire.active());
        assertEquals(end, entire.stored(), 1e-5);
        assertEquals(0, entire.whole());
    }

    @Test void noDrawerNoStoredEnergyAndNoLendingFromTheFuture() {
        var cell = Isotope.TRITIUM;
        var now = advance(cell, 1, 0, false, true, 120);
        assertEquals(120, now.active());
        assertEquals(0, now.stored());
        assertEquals(0, advance(cell,.01,0,false,true,120).active());
        assertEquals(0, advance(cell,1,0,true,false,120).active());
        assertEquals(24, advance(Isotope.PLUTONIUM, 1, 12, true, false, 1).whole());
        assertThrows(IllegalArgumentException.class, () -> advance(null, 0, 3, false, true, 1));
        assertThrows(IllegalArgumentException.class, () -> advance(null, Double.NaN, 0, true, true, 1));
        assertThrows(IllegalArgumentException.class, () -> advance(null, 0, 0, true, true, -1));
    }

    @Test void doseStationsAreSpacedInTheHorizontalPlane() {
        assertTrue(separated(-100, -2, -88, -2));
        assertFalse(separated(-100, -2, -92, 6));
        assertTrue(separated(0, 0, -9, -9));
        assertTrue(separated(Integer.MIN_VALUE, 0, Integer.MAX_VALUE, 0));
    }

    @Test void twoSeatsAndSteeringChangeMotorLoad() {
        var alone = Traverse.command(0,1,0,false,1,100);
        var crew = Traverse.command(0,1,1,false,2,100);
        assertTrue(crew.energy()>alone.energy());
        assertTrue(crew.speed()>0 && crew.yaw()<0);
        assertTrue(Traverse.command(0,-1,1,false,1,100).yaw()>0);
        assertEquals(0, Traverse.command(0,0,1,false,2,100).yaw());
        assertEquals(crew.energy()+Traverse.CLIMB, crew.cost(1));
        assertEquals(crew.energy(), crew.cost(-.5));
        assertEquals(360, Traverse.wheelDegrees(Math.PI*Traverse.WHEEL), 1e-9);
        assertEquals(21.6, Traverse.kph(Traverse.TOP), 1e-8);
    }

    @Test void noPowerAndLostControlsStopTheVehicle() {
        var stopped = Traverse.command(.25,1,0,false,1,0);
        assertTrue(stopped.stalled());
        assertEquals(0, stopped.speed());
        assertEquals(0, stopped.energy());
        double speed = 0;
        for (int i=0;i<91;i++) speed=Traverse.command(speed,1,0,false,1,200).speed();
        assertEquals(Traverse.TOP, speed);
        for (int i=0;i<8;i++) speed=Traverse.command(speed,1,1,true,1,0).speed();
        assertEquals(0, speed, 0);
        assertThrows(IllegalArgumentException.class, () -> Traverse.command(0, 2, 0, false, 1, 100));
    }
}
