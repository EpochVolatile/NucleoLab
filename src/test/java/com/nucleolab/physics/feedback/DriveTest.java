package com.nucleolab.physics.feedback;

import java.util.Random;
import org.junit.jupiter.api.Test;
import static com.nucleolab.physics.feedback.Drive.Shaft.*;
import static org.junit.jupiter.api.Assertions.*;

final class DriveTest {
    @Test void noInstantJumpOnSpeedChangeMidnightOrSecondPass() {
        var d = new Drive(TURBINE);
        d.sample(23990, 1800);
        double a = d.sample(24000, 1800);
        assertEquals(87, a, 1e-8);
        assertEquals(a, d.sample(24000,3600));
        assertEquals(a, d.sample(24000,3600));
        assertTrue(d.sample(24000.05,3600)-a < 1);
        assertEquals(0,d.sample(24000.05,Double.NaN)-d.sample(24000.05,0));
        assertEquals(0,d.sample(100,0)-d.sample(100.5,0));
        assertEquals(0,d.rpm());
    }
    @Test void integrationIsIndependentOfRenderFrequency() {
        for (var kind : Drive.Shaft.values()) {
            var a = new Drive(kind);
            var b = new Drive(kind);
            double rpm = kind == TURBINE ? 3100 : 1;
            a.sample(0,0); b.sample(0,0);
            for (int i=0; i<200; i++) {
                double target = i < 36 ? rpm : 0;
                double angle = a.sample(i, target);
                assertEquals(angle, b.sample(i, target), 1e-6);
                for (int j=1;j<7;j++) b.sample(i+j/7.0,target);
                if (i==36) assertTrue(a.rpm()>10);
            }
            assertEquals(0,a.rpm(),.001);
        }
    }
    @Test void countingWindowsHavePoissonMeanVarianceAndClusters() {
        var random = new Random(265);
        for(double rate:new double[]{0,1,20,9999}) {
            int n=200000, sum=0, squares=0, doubles=0, adjacent=0, prev=0;
            for(int i=0;i<n;i++) {
                int k=Drive.pulses(rate,random.nextDouble());
                sum+=k; squares+=k*k;
                if (k>1) doubles++;
                if (prev>0 && k>0) adjacent++;
                prev=k;
            }
            double mean=(double)sum/n;
            assertEquals(Drive.expected(rate),mean,.005);
            assertEquals(mean,(double)squares/n-mean*mean,.005);
            assertTrue(adjacent>0 && doubles>0);
        }
        assertEquals(0,Drive.pulses(10,Double.NaN));
        assertEquals(0,Drive.pulses(10,1));
        assertEquals(0,Drive.strength(Double.NaN));
    }
    @Test void outputAndSpeedContributeIndependently() {
        assertEquals(0,Drive.load(0,512));
        assertEquals(0,Drive.load(Double.NaN,128));
        assertEquals(16,Drive.load(1024,512));
        assertTrue(Drive.turbinePitch(1800,12)>Drive.turbinePitch(1800,6));
        assertTrue(Drive.turbinePitch(1800,6)>Drive.turbinePitch(800,6));
        assertTrue(Drive.load(1100,2400)>Drive.load(90,2400));
    }
}
