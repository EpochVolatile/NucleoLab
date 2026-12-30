package com.nucleolab.client;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RenderReachTest {
    @Test void farPylonOwnsASpanInsideTheViewDistance(){
        AABB box=new AABB(-5,0,-5,6,18,54);
        Vec3 camera=new Vec3(150,12,159);
        assertTrue(camera.distanceTo(Vec3.ZERO)>192);
        assertTrue(RenderReach.visible(box,camera,192));
        assertFalse(RenderReach.visible(box,camera.add(50,0,0),192));
        assertTrue(RenderReach.visible(box,new Vec3(1,210,1),192));
        assertFalse(RenderReach.visible(box,new Vec3(1,211,1),192));
    }

    @Test void independentRotationsDoNotJumpAtSixMinutesOrAfterLongUptime(){
        for(long tick:new long[]{140,7200,14400,2_400_000,4_000_000_000L}){
            var a=OrbitMotion.time(tick-1,.75f);
            var b=OrbitMotion.time(tick,.25f);
            assertEquals(.5,b-a);
            assertEquals(Math.PI/140, Math.IEEEremainder(OrbitMotion.crystal(b)-OrbitMotion.crystal(a),2*Math.PI),1e-6);
            assertEquals(.0075, Math.IEEEremainder(OrbitMotion.sky(b)-OrbitMotion.sky(a),2*Math.PI),1e-6);
        }
    }
}
