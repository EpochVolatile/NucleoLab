package com.nucleolab.xfel;

import com.nucleolab.light.LightMesh.Build;

/** Cutaway of a string, a planar magnetic gap, optomechanics and the end station.
 * The beam travels along local Z at 0.5 m above the support course. */
final class BeamModels {
    private BeamModels(){}
    static Build console(){
        var b=new Build();
        b.box(1,0,3,15,1,14,"carbon");
        b.box(2,1,4,14,2,13,"strap");
        for(int x:new int[]{2,11}){
            b.box(x,2,6,x+3,9,11,"sapphire");
            b.box(x+.5,2.5,5.75,x+2.5,8.5,6,"wave");
        }
        b.box(.5,8.5,2,15.5,10,14,"platinum");
        b.box(0,9.5,1,16,10.5,14.5,"carbon");
        for(int i=0;i<3;i++){
            int x=1+i*5;
            b.box(x,10.5,7,x+4,15,10.5,"sapphire");
            b.box(x-.25,11,6.5,x+4.25,15.75,9,"metal");
            b.box(x,11.25,6.25,x+4,15.5,6.5,i==1?"readout":"wave");
        }
        for(int x=2;x<11;x+=2)b.box(x,10.5,2,x+1.5,11,4,"pearl");
        b.box(12,10.5,2,14,11.25,5,"strap");
        b.box(12.25,11.25,2.25,13.75,12,3.75,"pole");
        b.box(3,5,10,13,8.5,13,"rf");
        // Raised service spine braces the monitor and ends at the rear cable sockets.
        b.box(5,10.5,10,11,13,15,"sapphire");
        b.box(6,13,9,10,15.25,15.75,"rf");
        b.box(6.25,13.25,15.75,9.75,15.75,16,"carbon");
        b.box(6.25,15.25,11,9.75,15.75,15.75,"strap");
        return b;
    }
    private static void drum(Build b,double start,double end,double r,String finish){
        b.box(8-r,8-r*.55,start,8+r,8+r*.55,end,finish);
        b.box(8-r*.55,8-r,start,8+r*.55,8-r*.55,end,finish);
        b.box(8-r*.55,8+r*.55,start,8+r*.55,8+r,end,finish);
        for(int i:new int[]{-1,1})for(int j:new int[]{-1,1}){
            double a=8+(i<0?-.8:.55)*r,h=8+(j<0?-.8:.55)*r;
            b.box(a,h,start,a+.25*r,h+.25*r,end,finish);
        }
    }
    static Build cavity(){
        var b=new Build();
        b.box(1,0,1,15,.75,15,"carbon");
        for(int z:new int[]{0,14}){
            drum(b,z,z+2,7.25,"rf");
            b.box(3,.75,z,13,3,z+2,"metal");
        }
        drum(b,2,14,2.5,"metal");
        // Both aisles see nine cells with a narrowed iris between adjacent crowns.
        for(int i=0;i<9;i++){
            double z=2.125+i*1.3125;
            drum(b,z+.14,z+.89,4.75,"platinum");
            b.box(2.75,6.25,z+.27,3.25,9.75,z+.76,"pearl");
            b.box(12.75,6.25,z+.27,13.25,9.75,z+.76,"pearl");
        }
        for(double x:new double[]{1.75,13.5}){
            b.box(x,3,2,x+.75,3.625,14,"strap");
            b.box(x,11.875,2,x+.75,13,14,"rf");
            for(int z:new int[]{2,13})b.box(x,3,z,x+.75,12,z+.75,"sapphire");
        }
        b.box(2,13,2,14,14.25,14,"rf");
        b.box(1.875,1.25,2,14,3,14,"rf");
        b.box(2,14.25,0,5,15.75,16,"metal");
        b.box(10,14.25,0,12,15.25,16,"strap");
        return b;
    }
    static Build pump(){
        var b=new Build();
        b.box(1,0,2,15,1.5,14,"carbon");
        b.disc(1.5,1,5.75,"strap");
        b.box(5,2.5,5,11,5.5,11,"metal");
        drum(b,4,12,3.5,"sapphire");
        drum(b,2.5,4,3,"strap");
        drum(b,2,2.5,2.25,"phase");
        drum(b,1.875,2,1,"pole");
        drum(b,12,14,2.75,"rf");
        b.box(5,11.5,6,11,12.5,10,"platinum");
        b.box(3,2.5,5,5,8,10,"rf");
        return b;
    }
    static Build sensor(){
        var b=new Build();
        b.box(0,0,6,16,16,10,"sapphire");
        b.box(.5,.5,5.5,15.5,15.5,6,"metal");
        for(int x:new int[]{1,8})for(int y:new int[]{1,8}){
            b.box(x,y,4.75,x+6.75,y+6.75,5.5,"carbon");
            b.box(x+.25,y+.25,4.5,x+6.5,y+6.5,4.75,"rf");
            b.box(x+.25,y+6,4.375,x+6.5,y+6.5,4.5,"phase");
        }
        for(int x:new int[]{1,12})b.box(x,1,10,x+3,15,12,"platinum");
        b.box(5,2,10,11,14,13,"carbon");
        b.box(6,5,13,10,11,14,"strap");
        return b;
    }
    static Build period(){
        var b=new Build();
        b.box(.5,0,0,15.5,1.5,16,"carbon");
        for(int x:new int[]{1,13}){
            for(int z:new int[]{0,14}){
                b.box(x,1.5,z,x+2,15,z+2,"platinum");
                b.box(x-.25,12,z,x+2.25,13.25,z+2,"strap");
            }
        }
        b.box(1.5,14,0,14.5,15.75,16,"sapphire");
        b.box(2.75,1.5,0,13.25,3,16,"sapphire");
        b.box(3.5,3,0,12.5,4,16,"metal");
        b.box(3.5,12,0,12.5,14,16,"metal");
        // Four enlarged pairs per metre. The numerical period is 16 mm, not one voxel.
        for(int i=0;i<8;i++){
            double z=.125+i*2;
            b.box(3,4,z,13,6.875,z+1.75,i%2==0?"pole":"phase");
            b.box(3,9.125,z,13,12,z+1.75,i%2==1?"pole":"phase");
        }
        b.box(7.25,7.375,0,8.75,8.625,16,"strap");
        b.box(1.25,2,2,2.25,3,14,"wave");
        b.box(13.75,2,2,14.75,3,14,"wave");
        return b;
    }
    static Build bellows(){
        var b=new Build();
        b.box(2,0,3,14,1,13,"metal");
        b.box(6.5,1,4,9.5,6,12,"carbon");
        b.box(7,1.5,3.875,9,5,4,"strap");
        drum(b,0,16,2,"metal");
        for(int z=1;z<16;z+=2)drum(b,z,z+.5,z==1||z==15?3.75:2.375,z==1||z==15?"strap":"carbon");
        return b;
    }
    static Build lens(){
        var b=new Build();
        b.box(1,0,1,15,1,15,"carbon");
        for(int x:new int[]{2,12})b.box(x,1,7,x+2,8,10,"metal");
        for(int z:new int[]{3,11}){
            drum(b,z,z+1.5,6.875,"rf");
            drum(b,z-.25,z+1.75,5.75,"strap");
            drum(b,z-.375,z+1.875,4.75,"phase");
            drum(b,z-.5,z+2,1.25,"carbon");
        }
        b.box(6,13,7,10,15,10,"sapphire");
        b.box(7,15,7.25,9,16,9.75,"pearl");
        return b;
    }
    static Build stage(){
        var b=new Build();
        b.disc(0,1.5,7.5,"carbon");
        b.disc(1.5,.75,7.25,"strap");
        b.disc(2.25,1,6.25,"platinum");
        b.box(4,3.25,4,12,4.5,12,"rf");
        b.box(6,4.5,6,10,5.25,10,"sapphire");
        b.box(7.5,5.25,7.5,8.5,8.25,8.5,"pearl");
        for(int q:new int[]{1,13})b.box(q,2,7,q+2,11,9,"metal");
        for(int x=1;x<15;x++){
            int h=x<3||x>=13?11:x<5||x>=11?13:14;
            b.box(x,h,6.625,x+1,h+1,9.375,"rf");
            b.box(x,h-.25,7,x+1,h,9,"phase");
        }
        return b;
    }
}
