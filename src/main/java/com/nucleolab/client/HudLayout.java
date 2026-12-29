package com.nucleolab.client;

import com.nucleolab.LabClientConfig.Dock;

/** Logical GUI pixels. Use the same available strip for the three live instruments. */
record HudLayout(int x, int y, int width) {
    static int available(int screen, int toast) {
        return Math.max(0, screen - 12 - toast);
    }

    static HudLayout vehicle(int screen, boolean meter, int toast) {
        int available = available(screen, toast);
        int w = Math.min(available, Math.min(screen / 2 - 10, 161));
        int x = 6 + available - w;
        return new HudLayout(x, meter && x < 214 ? 39 : 6, w);
    }

    static HudLayout card(int screen, int height, Dock dock, int width, int h,
                          boolean meter, boolean rover, int toast) {
        int available = available(screen, toast);
        int y = dock == Dock.TOP ? 7 : Math.max(40, height / 2 - h - 20);
        int right = available;
        if (rover) {
            var dash = vehicle(screen, meter, toast);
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
        if (meter && x < 214) y = Math.max(y, 39);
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
