package com.nucleolab.client;

import com.nucleolab.LabClientConfig.Dock;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudLayoutTest {
    @Test void joinWarningCannotHideTheGridAnchor() {
        // 1440 x 900 at scale 3. The multiline vanilla warning uses 230 GUI pixels.
        var card = HudLayout.card(480,300,Dock.TOP,124,54,false,false,230);
        assertTrue(card.x()+card.width()+2 <= 480-230, card::toString);
        var clear = HudLayout.card(480,300,Dock.TOP,124,54,false,false,0);
        assertEquals(167,clear.x());
        assertEquals(7,clear.y());
    }

    @Test void rightDockDoesNotCoverDrivingInstruments() {
        var card = HudLayout.card(427,240,Dock.RIGHT,180,54,true,true,0);
        assertTrue(card.x()+card.width()+2 <= 427-167 || card.y() >= 78, card::toString);
    }

    @Test void bothResolutionsAndScalesLeaveTheReticleAndTheHotbarFree() {
        for (int sw : new int[]{1280,1440}) for (int scale : new int[]{2,3}) {
            int screen = Math.ceilDiv(sw,scale), height = (sw == 1280 ? 720 : 900)/scale;
            for (Dock dock : Dock.values()) for (int toast : new int[]{0,160,230})
                for (int size : new int[]{86,210,316}) for (int h : new int[]{43,54})
                    for (int toggles=0; toggles<4; ++toggles) {
                        boolean meter = (toggles&1)>0, rover = (toggles&2)>0;
                        var a = HudLayout.card(screen,height,dock,size,h,meter,rover,toast);
                        var b = HudLayout.vehicle(screen,meter,toast);
                        assertTrue(a.width()>=140 && a.x()>=6 && a.x()+a.width()+2<screen-toast);
                        assertTrue(a.y()+h+2 < height-47);
                        assertTrue(a.x()+a.width()+2<screen/2-8 || a.y()+h+2<height/2-8);
                        if (meter) {
                            assertTrue(a.x()>=214 || a.y()>=39);
                            assertTrue(b.x()>=214 || b.y()>=39);
                        }
                        if (rover) {
                            assertTrue(b.width()>=142 && b.x()+b.width()<screen-toast);
                            assertTrue(a.x()+a.width()+2<b.x() || a.y()>=b.y()+74, a::toString);
                        }
                    }
        }
    }

    @Test void aGuestAlwaysSeesTheLockEvenAtMinimumHeight() {
        for(int panel:new int[]{302,304,318}) for(int content:new int[]{55,92,224}) {
            int left=(427-panel)/2;
            var notice=HudLayout.notice(427,left,panel==302?4:7,panel,content);
            assertNotNull(notice,"Read-only/standby notice disappears at 1280 x 720, scale 3");
            assertTrue(notice.x()>=0 && notice.width()>=42 && notice.x()+notice.width()<left);
        }
    }
}
