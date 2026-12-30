package com.nucleolab.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GhostFaceTest {
    @Test void trimSharedCubeFacesButNeverInstrumentPanels(){
        for(int axis=0;axis<3;axis++)for(int sign:new int[]{-1,1}){
            int[] v=new int[32];
            for(int i=0;i<4;i++){
                v[i*8+axis]=Float.floatToIntBits(sign>0?1:0);
                v[i*8+(axis+1)%3]=Float.floatToIntBits(i>>1);
                v[i*8+(axis+2)%3]=Float.floatToIntBits(i&1);
            }
            assertTrue(GhostFace.unit(v,axis,sign));
            assertFalse(GhostFace.unit(v,axis,-sign));
            v[(axis+2)%3]=Float.floatToIntBits(1);
            assertFalse(GhostFace.unit(v,axis,sign));
            v[(axis+2)%3]=Float.floatToIntBits(.125f);
            assertFalse(GhostFace.unit(v,axis,sign));
        }
    }
}
