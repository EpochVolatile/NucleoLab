package com.nucleolab.physics.feedback;

import com.nucleolab.physics.megascience.OnionColliderSimulator.PhysicsChannel;
import com.nucleolab.physics.nobel.BubbleChamberSimulator.BubbleEventKind;
import org.junit.jupiter.api.Test;
import static com.nucleolab.physics.feedback.EventTrace.*;
import static org.junit.jupiter.api.Assertions.*;

class EventTraceTest {
    private static void inside(Point p) {
        assertTrue(Math.abs(p.x())<=1 && Math.abs(p.y())<=1 && Math.abs(p.z())<=.32);
    }
    @Test void allDisplayBranchesMeetAtOriginAndStayInInstrument() {
        for (var c:PhysicsChannel.values()) for(int n=0;n<tracks(c);n++)
            for(int i=0;i<=100;i++) {
                var p=collision(c,n,i*.01);
                inside(p);
                if(i==0) assertEquals(0,Math.abs(p.x())+Math.abs(p.y())+Math.abs(p.z()));
            }
        for (var k:BubbleEventKind.values()) for(int n=0;n<tracks(k);n++)
            for(int i=0;i<=100;i++) {
                var p=bubble(k,n,2.5,i*.01);
                inside(p);
                if(i==0) assertEquals(0,Math.abs(p.x())+Math.abs(p.y())+Math.abs(p.z()));
            }
    }
    @Test void distinctTopologyAndDepthForSevenChannels() {
        assertEquals(1,tracks(BubbleEventKind.GARGAMELLE_NEUTRAL_CURRENT));
        assertEquals(7,tracks(PhysicsChannel.TOP_JETS_MET));
        var photons=PhysicsChannel.HIGGS_DIPHOTON;
        for (double t:new double[]{.1,.25,.55,.95}) {
            var a=collision(photons,0,t);
            var b=collision(photons,1,t);
            assertEquals(-a.x(),b.x()); assertEquals(-a.y(),b.y()); assertEquals(-a.z(),b.z());
            var k=BubbleEventKind.PAIR_PRODUCTION_EE;
            assertEquals(-bubble(k,0,2.5,t).x(),bubble(k,1,2.5,t).x());
            assertNotEquals(bubble(k,0,2.5,t).z(),bubble(k,1,2.5,t).z());
        }
        assertNotEquals(bubble(BubbleEventKind.LAMBDA_NEUTRAL_VEE,1,2,1),bubble(BubbleEventKind.LAMBDA_NEUTRAL_VEE,1,3,1));
    }
}
