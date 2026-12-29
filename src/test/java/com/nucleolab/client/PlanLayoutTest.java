package com.nucleolab.client;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlanLayoutTest {
    @Test void turningDoesNotReloadIrisOrToggleItsShaderPack(){
        assertNotEquals(org.lwjgl.glfw.GLFW.GLFW_KEY_R,PlanLayout.TURN_KEY);
        assertNotEquals(org.lwjgl.glfw.GLFW.GLFW_KEY_K,PlanLayout.TURN_KEY);
        assertNotEquals(org.lwjgl.glfw.GLFW.GLFW_KEY_O,PlanLayout.TURN_KEY);
    }
    @Test void notebookEntryFitsTheUnwrappedButtonInBothLanguages() throws Exception {
        var lang=java.nio.file.Path.of(System.getProperty("nucleolab.projectRoot","."),
                "src/generated/resources/assets/nucleolab/lang");
        for(String locale:java.util.List.of("zh_cn","en_us")){
            var label=com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(lang.resolve(locale+".json")))
                    .getAsJsonObject().get("draft.nucleolab.button").getAsString();
            // Upper estimate for the short Latin and CJK captions. LabButton reserves six pixels.
            int advance=label.codePoints().map(c->c==' '?4:c<128?6:9).sum();
            assertTrue(advance<=PlanLayout.BOOK_BUTTON-6,label+" needs "+advance);
        }
    }
    @Test void tabsNeverCoverMaterialPagesOrTheFirstControlRow(){
        for(int w=320;w<=1440;w+=11)for(int h=240;h<=900;h+=7){
            var p=PlanLayout.fit(w,h);
            assertTrue(p.left()>=6&&p.top()>=6&&p.left()+p.w()<=w-6&&p.top()+p.h()<=h-6);
            assertTrue(p.divider()-p.left()-12>=84);
            int span=p.left()+p.w()-7-(p.divider()+6);
            assertTrue(span>=176);
            assertTrue(span-2*Math.min(80,(span-43)/3)-44>=43);
            assertTrue(47+19*p.titles()<=p.h()-22);
            assertTrue(108+17*p.materials()<=p.h()-43);
        }
    }
    @Test void progressAndKeysClearTheCrosshairAndHearts(){
        for(int[] screen:new int[][]{{1280,720},{1440,900},{1920,1080},{2560,1440}}){
            for(int s=1;s<=6;s++){
                int w=Math.ceilDiv(screen[0],s),h=Math.ceilDiv(screen[1],s);
                if(w<320||h<240)continue;
                var a=PlanLayout.status(w,h);
                assertTrue(a.x()>=4&&a.x()+a.width()<=w/2-14&&a.y()>100&&a.y()+51<h-63);
            }
        }
    }
    @Test void topAndBottomWrapAndAllLayersIsReachableEvenInOneStorey(){
        for(int height=1;height<385;height++){
            int floor=PlanLayout.slice(-1,1,height),ceiling=PlanLayout.slice(-1,-1,height);
            assertEquals(0,floor);assertEquals(height-1,ceiling);
            for(int i=0;i<height;i++){
                int next=PlanLayout.slice(i,1,height);
                assertEquals((i+1)%height,next);
                assertEquals(i,PlanLayout.slice(next,-1,height));
                assertEquals(-1,PlanLayout.slice(i,0,height));
            }
        }
    }
}
