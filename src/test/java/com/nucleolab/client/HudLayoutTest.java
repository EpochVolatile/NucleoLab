package com.nucleolab.client;

import com.nucleolab.LabClientConfig.Dock;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HudLayoutTest {
    @Test void anEmptySocketNeverReportsAHealthyOrBrokenProbe() {
        for (int testMode : new int[]{0, 2}) {
            assertEquals(ArmMonitorScreen.Probe.EMPTY, ArmMonitorScreen.Probe.from(testMode));
            assertEquals(ArmMonitorScreen.Probe.EMPTY, ArmMonitorScreen.Probe.from(testMode | 1));
            assertEquals(ArmMonitorScreen.Probe.OK, ArmMonitorScreen.Probe.from(testMode | 5));
            assertEquals(ArmMonitorScreen.Probe.DAMAGED, ArmMonitorScreen.Probe.from(testMode | 4));
        }
    }

    @Test void projectionClearsCalibrationAndAccessWhenBossBarsPushTelemetryDown(){
        for(int screen:new int[]{427,480,640,720})for(int top:new int[]{22,41,60,79}){
            int height=screen==427?240:300;
            var telemetry=HudLayout.card(screen,height,Dock.TOP,188,54,true,false,160,top);
            int floor=telemetry.y()+54+6;
            for(int toasts:new int[]{0,35,99,131,163}){
                var plan=PlanLayout.status(screen,height,floor,toasts);
                assertTrue(plan.x()>=6 && plan.x()+plan.width()<=screen-6);
                assertTrue(plan.y()>=floor || plan.x()>=telemetry.x()+telemetry.width()+4);
                assertTrue(plan.x()==6 || plan.y()>=toasts);
                assertTrue(plan.y()+26<=height-48);
            }
        }
    }

    @Test void fieldMeterAndRoverShareOneAbsoluteOffset() {
        for (int scale : new int[]{2, 3}) for (int top : new int[]{6, 22, 41, 79, 6}) {
            int w = 1440 / scale;
            var box = HudLayout.meter(w, 0, top, 190);
            var car = HudLayout.vehicle(w, 900 / scale, true, 0, top);
            assertEquals(new HudLayout(6, top, 202), box);
            assertEquals(box.y(), car.y());
            assertTrue(car.x() > box.x() + box.width());
            var tag = HudLayout.card(w, 900 / scale, Dock.TOP, 155, 54, true, true, 0, top);
            assertTrue(tag.x() > box.x() + box.width() || tag.y() > box.y() + 28);
        }
    }

    @Test void endFlightLeavesTheDragonBarVisible(){
        // Single rendered boss row at scale 3. The 182px bar starts at (149,12).
        int width=480, bottom=22;
        var car=HudLayout.vehicle(width,300,false,0,bottom);
        assertTrue(car.x()>=width/2+95||car.y()>=bottom,car::toString);
        assertTrue(car.y()+70<150);
        for(int rows=1;rows<=4;rows++)for(int w:new int[]{427,480,640,720})
            for(boolean meter:new boolean[]{false,true})for(int toast:new int[]{0,160,230}) {
                int top=22+19*(rows-1),height=w==427?240:300;
                var dash=HudLayout.vehicle(w,height,meter,toast,top);
                assertTrue(dash.y()>=top&&dash.width()>=142&&dash.x()+dash.width()<w-toast);
                assertTrue(dash.y()+70<height/2-8 || dash.x()+dash.width()<w/2-8 || dash.x()>=w/2+8);
                if(meter)assertTrue(dash.x()>=214||dash.y()>=top+33);
                for(var dock:Dock.values())for(int h:new int[]{43,54}){
                    var panel=HudLayout.card(w,height,dock,180,h,meter,true,toast,top);
                    if(rows==1)assertTrue(panel.width()>=140,panel::toString);
                    if(panel.width()==0)continue;
                    assertTrue(panel.y()>=top&&panel.y()+h+2<height-47);
                    assertTrue(panel.x()+panel.width()+2<dash.x()||panel.y()>=dash.y()+74,
                            ()->dash+" "+panel);
                    assertTrue(panel.x()+panel.width()+2<w/2-8||panel.y()+h+2<height/2-8);
                }
            }
    }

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
