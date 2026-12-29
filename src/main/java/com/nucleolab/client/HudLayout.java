package com.nucleolab.client;

import com.nucleolab.LabClientConfig.Dock;

/** Logical GUI pixels. Use the same available strip for the three live instruments. */
record HudLayout(int x, int y, int width) {
    static int available(int screen, int toast) {
        return Math.max(0, screen - 12 - toast);
    }

    static HudLayout meter(int screen, int toast, int top, int text) {
        return new HudLayout(6, top, Math.min(Math.min(202, available(screen, toast)), text + 14));
    }

    static HudLayout vehicle(int screen, boolean meter, int toast) {
        return vehicle(screen, Integer.MAX_VALUE, meter, toast, 6);
    }

    static HudLayout vehicle(int screen, int height, boolean meter, int toast, int top) {
        int available = available(screen, toast);
        int w = Math.min(available, Math.min(screen / 2 - 10, 161));
        int x = 6 + available - w;
        int y=top+(meter && x<214?33:0);
        // A tall boss stack and a toast can push a second row into the crosshair.
        if(y+70>=height/2-8 && x<screen/2+8 && x+w>=screen/2-8){
            w=Math.min(w,screen/2-18);
            x=6;
            if(meter)y=top+33;
        }
        return new HudLayout(x,y,w);
    }

    static HudLayout card(int screen, int height, Dock dock, int width, int h,
                          boolean meter, boolean rover, int toast) {
        return card(screen,height,dock,width,h,meter,rover,toast,6);
    }

    static HudLayout card(int screen, int height, Dock dock, int width, int h,
                          boolean meter, boolean rover, int toast, int top) {
        int available = available(screen, toast);
        int y = dock == Dock.TOP ? top+1 : Math.max(Math.max(40,top), height / 2 - h - 20);
        int right = available;
        if (rover) {
            var dash = vehicle(screen,height,meter,toast,top);
            if (y < dash.y + 74) {
                if (dash.x - 12 >= 142) right = dash.x - 12;
                else {
                    // Narrow viewport with stacked notifications. Keep the reticle clear.
                    y = dash.y + 74;
                    right = Math.min(right, screen / 2 - 22);
                }
            }
        }
        int w = Math.min(right, Math.clamp(width + 22, 142, 224));
        int x = switch (dock) {
            case LEFT -> 6;
            case RIGHT -> 6 + right - w;
            case TOP -> Math.min((screen - w) / 2, 6 + right - w);
        };
        if (meter && x < 214) y = Math.max(y, top+33);
        if(top>6 && y+h+2>=height/2-8 && x<screen/2+8 && x+w>=screen/2-10){
            x=6;
            w=Math.min(w,screen/2-18);
            if(meter)y=Math.max(y,top+33);
        }
        // Never draw an auxiliary tooltip on the health/hotbar strip.
        if(top>6 && y+h+2>=height-47)w=0;
        return new HudLayout(x, y, w);
    }

    static HudLayout notice(int screen,int left,int top,int panelWidth,int textWidth) {
        int span=Math.min(panelWidth-20,textWidth+19);
        int x=left+(panelWidth-span)/2,y=top-16;
        // A compact readout belongs to the free left gutter. The other gutter
        // contains the process lookup control. Tiny windows use a short header.
        if(y<1 && left>=44){
            span=Math.min(span,left-5);
            x=2;
            y=top+3;
        }else if(y<1){
            span=Math.min(screen-104,span);
            x=(screen-span)/2;
            y=0;
        }
        return new HudLayout(x,y,span);
    }
}
