package com.nucleolab.machine;

import static com.nucleolab.machine.InstrumentPixels.*;

/** Lectern-height fixtures. Tiny sensitive volumes are enlarged within the mounts. */
final class DetectorPixels {
    private DetectorPixels() {}

    static void fixture(InstrumentPixels p,String name) {
        // 0.625 m deck, rim-mounted indicator and shielded return on the back edge.
        for(int x:new int[]{1,13})for(int z:new int[]{3,12})p.box(ALLOY,x,0,z,2,9,2);
        p.box(GRAPHITE,1,1,11,14,2,2);
        p.box(STEEL,0,9,2,16,1,13);
        p.box(name.endsWith("jig")?COBALT:GRAPHITE,0,7,2,16,2,3);
        p.box(TRACE,12,8,2,2,1,1);
        for(int i=1;i<=6;i+=2)p.box(GRILLE,i,7,2,1,2,1);
        p.box(GRAPHITE,1,10,13,14,1,1);
        switch(name) {
            case "farmer_jig" -> {
                p.box(TEAL,2,10,6,5,1,5);
                p.drum(PORCELAIN,4,11,8,4,2);
                p.drum(GRAPHITE,4,13,8,4,1);
                p.drum(ALLOY,4,14,8,2,2);
                p.box(COPPER,6,10,8,6,1,1);
                p.box(TEAL,10,10,6,5,4,6);
                p.panel(10,11,5,5,3);
                p.box(GOLD,12,14,8,1,1,1);
            }
            case "p10_jig" -> {
                for(int i:new int[]{3,11})p.box(COBALT,i,10,6,2,3,6);
                p.barrel(ALLOY,2,13,9,4,0,12);
                p.box(GRAPHITE,4,12,7,8,2,2);
                p.box(GOLD,3,13,7,10,1,1);
                for(int i:new int[]{1,13}){
                    p.barrel(COPPER,i,13,9,6,0,2);
                    p.box(TEAL,i,10,9,1,1,5);
                }
            }
            case "gm_jig" -> {
                p.drum(GRAPHITE,6,10,8,8,3);
                p.ring(AMBER,6,13,8,8,6,1);
                p.drum(GRILLE,6,13,8,6,1);
                p.barrel(TEAL,9,12,8,4,0,6);
                p.box(RED,12,14,7,2,1,2);
                p.box(GRAPHITE,14,11,9,1,1,5);
            }
            case "sbd_jig" -> {
                p.drum(ALLOY,7,10,8,10,2);
                p.ring(GRAPHITE,7,12,8,10,6,3);
                p.drum(GOLD,7,12,8,6,1);
                p.ring(COPPER,7,14,8,10,8,1);
                p.box(GRAPHITE,11,11,6,4,2,3);
                p.box(COPPER,14,11,9,1,1,5);
            }
            case "pin_jig" -> {
                p.box(TEAL,1,10,4,14,1,9);
                p.box(PORCELAIN,3,11,5,8,1,7);
                p.box(COBALT,5,12,6,4,1,4);
                for(int i=5;i<12;i+=2)for(int x:new int[]{2,11})p.box(GOLD,x,11,i,1,1,1);
                p.box(ALLOY,13,11,5,2,5,6);
                p.box(GRAPHITE,8,15,7,6,1,2);
                p.box(GOLD,8,13,7,1,2,1);
            }
            case "diamond_jig" -> {
                p.box(GRAPHITE,1,10,5,8,1,7);
                for(int i=2;i<9;i+=2)p.box(COPPER,i,11,5,1,2,7);
                p.box(ALLOY,2,13,6,7,1,5);
                p.drum(TEAL,5,14,8,4,1);
                p.drum(GLASS,5,15,8,2,1);
                p.box(RED,10,10,7,5,3,5);
                p.box(COPPER,8,12,8,3,1,1);
                p.box(AMBER,11,11,6,3,1,1);
            }
            default -> throw new IllegalArgumentException(name);
        }
    }

    static void bin(InstrumentPixels p,int mode) {
        // On its own cart. The central bin is 8 x 4 x 5 pixels.
        for(int x:new int[]{2,12})p.box(ALLOY,x,0,4,2,10,8);
        p.box(GRAPHITE,2,1,5,12,1,6);
        p.box(STEEL,1,10,3,14,1,10);
        p.box(TEAL,1,9,3,14,1,1);
        p.box(ALLOY,4,11,5,8,4,5);
        p.box(GRILLE,4,14,6,8,1,3);
        p.box(RED,4,11,5,1,4,1);
        p.box(PORCELAIN,5,11,5,2,4,1);
        p.box(GOLD,5,13,4,1,1,1);
        for(int i=0;i<mode;i++){
            int x=7+2*i;
            p.box(mode==1?AMBER:mode==2?COBALT:TEAL,x,11,5,1,4,1);
            p.box(TRACE,x,12,4,1,1,1);
            p.box(COPPER,x,11,3,1,1,2);
        }
        if(mode==1){
            p.box(GRAPHITE,12,11,6,3,4,5);
            p.box(TRACE,12,12,5,3,2,1);
        }else if(mode==2){
            for(int x:new int[]{1,12})p.barrel(COBALT,x,13,8,4,0,3);
        }else{
            p.box(GRAPHITE,2,11,10,12,4,1);
            p.box(TEAL,2,15,6,12,1,5);
        }
    }

    static void analyzer(InstrumentPixels p,int mode){
        p.mount(16,4);
        p.box(ALLOY,0,1,6,16,13,6);
        p.box(GRAPHITE,1,2,4,14,11,2);
        switch(mode){
            case 1 -> {
                p.panel(2,5,3,10,7);
                p.box(COBALT,2,2,2,12,2,5);
                for(int x:new int[]{12,14})p.box(GOLD,x,6,2,1,4,2);
            }
            case 2 -> {
                p.box(STEEL,1,4,2,6,9,3);
                p.portal(GRAPHITE,4,8,1,6,2,2);
                p.box(AMBER,3,7,1,2,2,1);
                p.box(TEAL,8,3,2,6,9,3);
                for(int y=4;y<12;y+=3)p.box(TRACE,9,y,1,4,1,1);
            }
            case 3 -> {
                p.panel(3,8,3,10,5);
                p.box(PORCELAIN,2,3,2,12,4,3);
                p.box(GRAPHITE,4,4,1,8,1,1);
                for(int x:new int[]{1,13})p.box(TEAL,x,8,2,2,5,3);
            }
            case 4 -> {
                p.box(COBALT,1,2,3,14,3,4);
                for(int x:new int[]{2,7})p.box(PORCELAIN,x,5,3,4,8,2);
                for(int x:new int[]{3,8})for(int y=6;y<13;y+=3)p.box(COPPER,x,y,2,2,1,1);
                p.box(TRACE,12,6,3,2,6,1);
            }
        }
    }
}
