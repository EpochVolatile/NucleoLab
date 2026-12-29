package com.nucleolab.machine;

import static com.nucleolab.machine.InstrumentPixels.*;

/** Bench instruments at 16 pixels per metre. North is the operator or beam face. */
final class IsotopePixels {
    private IsotopePixels() {}

    static void draw(String id, InstrumentPixels p) {
        switch (id) {
            case "isotope_rabbit" -> {
                // Twin transparent channels and a curved carrier basket on a slim backplate.
                p.box(GRAPHITE,3,0,8,10,15,3);
                p.box(PORCELAIN,3,1,7,10,13,2);
                for (int x : new int[]{5,11}) {
                    p.drum(TEAL,x,0,7,4,2);
                    p.drum(GLASS,x,2,7,2,12);
                    p.drum(STEEL,x,13,7,4,2);
                    p.drum(GRAPHITE,x,15,7,2,1);
                    p.drum(AMBER,x,x==5 ? 4 : 10,7,2,2);
                }
                p.box(GRAPHITE,6,6,5,4,6,2);
                p.box(DISPLAY,6,7,5,4,4,1);
                p.box(COPPER,7,6,5,2,1,1);
                p.box(TEAL,4,1,3,8,1,4);
                p.box(STEEL,4,2,3,1,2,3);
                p.box(STEEL,11,2,3,1,2,3);
                p.barrel(COBALT,5,3,5,2,0,6);
                p.barrel(GOLD,6,3,5,2,0,1);
                p.barrel(GOLD,9,3,5,2,0,1);
            }
            case "source_assay" -> {
                // 7 px high recessed well, separate right-hand electrometer and small sample rest.
                p.plinth(ALLOY,14,9,1);
                p.drum(GRAPHITE,5,1,9,6,1);
                p.drum(STEEL,5,2,9,4,5);
                p.ring(TEAL,5,6,9,6,2,1);
                p.ring(GOLD,5,7,9,4,2,1);
                p.drum(GRAPHITE,5,6,9,2,1);
                p.box(COPPER,4,7,8,1,3,1);
                p.box(COPPER,4,10,8,3,1,1);
                p.box(TEAL,9,1,7,5,1,4);
                p.box(PORCELAIN,9,2,8,5,4,2);
                p.panel(9,2,7,5,4);
                p.box(AMBER,12,2,7,1,1,1);
                p.box(GRAPHITE,9,1,5,5,1,2);
                p.box(TRACE,10,1,5,2,1,1);
                p.drum(COBALT,4,1,5,2,1);
                // The signal conditioner connects the readout to the well.
                // Its broad face sits under the operator's central sightline.
                p.box(GRAPHITE,7,1,7,2,5,4);
                p.box(ALLOY,7,2,6,2,3,1);
                p.box(TRACE,7,4,6,2,1,1);
            }
            case "isotope_cell_press" -> {
                // Open-throat rack press. Leave the daylight between ram and die pick-through.
                p.box(GRAPHITE,4,0,2,7,1,12);
                p.box(COBALT,4,1,2,7,1,12);
                p.drum(ALLOY,7,2,6,6,1);
                p.drum(GRAPHITE,7,2,6,2,1);
                p.box(COBALT,5,2,10,5,8,3);
                p.box(TEAL,5,7,9,5,4,3);
                p.box(COBALT,5,9,5,5,3,6);
                p.box(ALLOY,6,6,5,2,9,2);
                p.box(GOLD,6,6,5,2,1,2);
                p.barrel(GRAPHITE,8,10,7,4,0,3);
                p.barrel(AMBER,11,10,7,2,0,1);
                for (int i=0; i<4; i++) p.box(STEEL,11,10+i,6-i,1,2,2);
                p.box(RED,10,14,2,3,2,3);
                p.box(GRAPHITE,10,1,9,4,4,3);
                p.box(DISPLAY,10,2,9,4,2,1);
            }
            case "isotope_power_dock" -> {
                // Ribbed cylinder in a cradle, eight heat rejecting fins and a detachable plug.
                p.plinth(ALLOY,13,12,2);
                p.drum(GRAPHITE,8,2,9,8,2);
                p.drum(COPPER,8,4,9,6,8);
                for (int x : new int[]{3,10}) {
                    p.box(ALLOY,x,3,8,3,9,2);
                    p.box(STEEL,x,3,5,3,9,1);
                    p.box(STEEL,x,3,12,3,9,1);
                }
                p.box(ALLOY,7,3,4,2,9,3);
                p.box(ALLOY,7,3,11,2,9,3);
                p.ring(GRAPHITE,8,11,9,8,4,1);
                p.drum(AMBER,8,12,9,6,1);
                p.drum(ALLOY,8,13,9,4,1);
                p.drum(GRAPHITE,8,14,9,2,1);
                p.box(GRAPHITE,5,2,2,6,4,2);
                p.panel(5,2,2,6,4);
                p.box(TRACE,6,2,2,2,1,1);
            }
            case "transmission_gauge" -> {
                // Housing on a narrow yoke. The instrument axis is eight pixels above the plinth.
                p.plinth(GRAPHITE,10,10,1);
                p.box(STEEL,6,1,7,4,5,3);
                p.box(AMBER,5,4,5,6,7,7);
                p.portal(GRAPHITE,8,8,4,6,0,3);
                p.portal(AMBER,8,8,3,4,2,2);
                p.portal(COBALT,8,8,4,2,0,1);
                p.box(GRAPHITE,6,11,6,4,1,5);
                p.box(ALLOY,7,12,7,2,1,2);
                p.box(RED,6,13,7,6,1,2);
                p.box(DISPLAY,10,6,7,1,3,3);
                p.box(TRACE,10,5,7,1,1,1);
            }
            case "transmission_receiver" -> {
                p.plinth(TEAL,8,11,1);
                p.box(ALLOY,7,1,8,2,6,2);
                p.box(GRAPHITE,6,5,7,4,2,4);
                p.portal(ALLOY,8,8,4,2,0,8);
                p.portal(TEAL,8,8,3,4,2,2);
                p.portal(GRAPHITE,8,8,3,2,0,1);
                p.portal(COBALT,8,8,9,4,0,4);
                p.box(COPPER,7,8,10,2,4,2);
                p.box(TEAL,6,11,9,4,3,4);
                p.box(DISPLAY,6,11,9,4,3,1);
                p.box(TRACE,9,12,10,1,1,2);
            }
            default -> throw new IllegalArgumentException(id);
        }
    }
}
