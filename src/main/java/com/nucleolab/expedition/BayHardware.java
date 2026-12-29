package com.nucleolab.expedition;

import com.nucleolab.light.LightMesh;

/** One shape source for held models, all bearings, picks and collisions. */
final class BayHardware {
    private BayHardware(){}
    static LightMesh draw(BayBlock.Form shape,int turn,boolean lit){
        var b=new LightMesh.Build();
        switch(shape){
            case PLANT->{
                b.disc(0,1,7,"carbon");
                b.disc(1,2,6,"metal");
                b.disc(3,8,4,"ceramic");
                for(int x:new int[]{2,12})for(int z:new int[]{3,11}){
                    b.box(x-.5,2,z-.5,x+2.5,4,z+2.5,"carbon");
                    b.box(x,4,z,x+2,10,z+2,"metal");
                    b.box(x-.25,8,z-.25,x+2.25,9,z+2.25,"strap");
                    b.box(x+.5,10,z+.5,x+1.5,12,z+1.5,"patina");
                }
                b.disc(11,1,6,"strap");
                b.disc(12,1,6,"ceramic");
                b.disc(13,1,5,"ceramic");
                b.disc(14,1,3.5,"ceramic");
                b.disc(15,1,2,"patina");
                b.box(3,5,.2,13,11,3,"carbon");
                b.box(4,6,.05,10,10,.2,"readout");
                b.box(11,8,0,12,10,.2,"lens");
                b.box(11,6,0,12,7,.2,"handle");
                for(int x:new int[]{0,14})b.box(x,6,7,x+2,8,9,"strap");
            }
            case FIN->{
                for(int x:new int[]{0,14})b.box(x,0,6.5,x+2,16,9.5,"metal");
                b.box(2,0,7.25,14,16,8.75,"wing");
                for(int z:new int[]{6,9})for(int x:new int[]{3,6,9,12})
                    b.box(x,0,z,x+1,16,z+1,"carbon");
                for(int y:new int[]{1,14})b.box(0,y,5.75,16,y+1,10.25,"strap");
                b.box(6.75,0,5,9.25,16,6,"patina");
                b.box(6.75,0,10,9.25,16,11,"patina");
            }
            case TRUSS->{
                b.box(0,1,6,16,3,10,"metal");
                b.box(0,13,5,16,16,11,"patina");
                for(int x:new int[]{0,14})b.box(x,3,6,x+2,13,10,"metal");
                for(int i=0;i<6;i++){
                    double y=3+i*1.57;
                    b.box(1+2*i,y,7,4+2*i,y+2.5,9,"carbon");
                    b.box(12-2*i,y,6,15-2*i,y+2.5,7,"strap");
                }
                b.box(0,12,5.5,16,13,6.5,"strap");
                b.box(0,12,9.5,16,13,10.5,"strap");
            }
            case RELAY->{
                b.disc(0,1,6,"metal");
                b.disc(1,1,4,"patina");
                b.box(7,2,7,9,8,9,"carbon");
                b.box(6,6,7,10,8,10,"strap");
                for(int i=-3;i<=3;i++){
                    int y=10+i;
                    double h=7-Math.abs(i)*.8;
                    double z=8+i*.72;
                    b.box(8-h,y,z,8+h,y+1,z+1.5,"ceramic");
                    b.box(8-h,y,z-1,9-h,y+1,z,"patina");
                    b.box(7+h,y,z-1,8+h,y+1,z,"patina");
                }
                for(int i=0;i<5;i++)b.box(7.5,10+i,7-i,8.5,11+i,8-i,"carbon");
                b.box(7,14,2,9,16,4,"handle");
            }
            case CORE->{
                b.disc(0,1,7,"carbon");b.disc(1,1,6,"strap");b.disc(2,1,5,"metal");
                b.disc(3,1,4,"carbon");
                for(int x:new int[]{3,12}){
                    b.box(x,2,6,x+1,12,10,"metal");
                    b.box(x,11,6,x+1,12,10,"strap");
                }
                if(lit){
                    b.disc(4,2,3,"handle");b.disc(6,6,3,"alloy");
                    b.disc(12,1,3,"strap");b.disc(13,1,2,"alloy");
                    b.box(6,1,.75,10,2,1.25,"lens");
                }
            }
            case PLATE->{
                b.box(1,0,3,15,1,13,"carbon");b.box(2,1,4,14,2,12,"patina");
                for(int x:new int[]{1,13}){
                    b.box(x,2,7,x+2,14,10,"metal");
                    b.box(x,6,6,x+2,9,7,"strap");
                }
                b.box(3,2,7,13,3,10,"carbon");
                b.box(2,14,7,14,15,10,"ceramic");
                if(lit){
                    b.box(3,3,7.5,13,14,8.5,"trail");
                    b.box(4,4,9,12,13,9.5,"patina");
                    b.box(7,1,3.5,9,2,4,"lens");
                }
            }
        }
        return b.draw(turn);
    }
}
