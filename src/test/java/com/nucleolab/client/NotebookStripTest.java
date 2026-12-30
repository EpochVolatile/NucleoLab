package com.nucleolab.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NotebookStripTest {
    @Test void atlasCardsFitTheShortestLegalWindow(){
        for(int height=240;height<=450;height++){
            int body=Math.min(262,height-12-NotebookStrip.reserve(height))-59;
            for(int rows:new int[]{10,11,12,13}){
                int pitch=NotebookStrip.atlasPitch(body,rows);
                assertTrue(pitch>=10);
                assertTrue(31+rows*pitch<=body-2);
            }
        }
    }
    @Test void fourGlyphTabsBorrowSpaceFromTwoGlyphTabs(){
        for(int[] labels:new int[][]{{18,27,18,27,36,36,36,36,18,18},{65,64,70,52,83,66,32,52,36,30}}){
            for(int width:new int[]{292,332,398,442}){
                int[] edges=NotebookStrip.edges(width,labels);
                assertEquals(0,edges[0]);
                assertEquals(width,edges[labels.length]-3);
                for(int i=0;i<labels.length;i++){
                    int room=edges[i+1]-edges[i]-9;
                    assertTrue(room>=10);
                    if(width+3>=java.util.Arrays.stream(labels).sum()+9*labels.length)
                        assertTrue(room>=labels[i],"Clipped tab "+i);
                }
            }
        }
    }
}
