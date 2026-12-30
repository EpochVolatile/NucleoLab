package com.nucleolab.orbital;

import com.nucleolab.light.LightMesh.Build;

/** Front at -Z. The same sixteenths drive rendering, collisions and selection. */
final class OrbitalModels {
    private OrbitalModels(){}
    private static void axial(Build b,double z,double depth,double r,String material){
        double k=r*.45;
        b.box(8-r,8-k,z,8+r,8+k,z+depth,material);
        for(int side:new int[]{-1,1})for(int i=0;i<3;i++){
            double a=i==0?k:i==1?r*.68:r*.86;
            double edge=i==0?r*.68:i==1?r*.86:r;
            double w=i==0?r*.86:i==1?r*.68:k;
            b.box(8-w,8+(side<0?-edge:a),z,8+w,8+(side<0?-a:edge),z+depth,material);
        }
    }

    /** Low saddle, glass flight board and two independent throttles. */
    static Build helm(){
        var b=new Build();
        b.disc(0,.8,7.7,"carbon");
        b.disc(.8,1,6.9,"titanium");
        for(int x:new int[]{2,11}){
            b.box(x,1.8,6,x+3,9,12,"midnight");
            for(int i=0;i<4;i++)b.box(x+.25,2.5+i,5.7,x+2.75,2.9+i,6,"foil");
        }
        b.box(2,8,2,14,9,14,"titanium");
        b.box(.25,9,1,15.75,10.25,13,"carbon");
        b.box(3,10.25,6,13,12,12,"titanium");
        b.box(2,11,6.5,14,15.75,9.5,"midnight");
        b.box(2.5,11.45,6.18,13.5,15.38,6.5,"scope");
        b.box(4.5,10.25,2,11.5,10.55,5.8,"sky");
        for(int x:new int[]{1,12}){
            b.box(x,10.25,2,x+3,10.75,5,"titanium");
            b.box(x+1,10.75,3,x+1.6,11.7,3.6,"metal");
            b.box(x+.3,11.7,2.8,x+2.4,12.4,3.8,x==1?"pole":"lens");
            b.box(x-.3,10.25,8,x+3,11.3,11,"blanket");
            b.box(x,11.3,8.5,x+2.75,11.7,10.5,"readout");
        }
        b.box(4,4,12,12,9,15,"foil");
        b.box(4.75,5,15,11.25,8,15.54,"scope");
        // A raised rear terminal rail routes both data looms above the hoses.
        b.box(5,12,10,11,13.5,12,"titanium");
        b.box(5.5,13.5,9.5,10.5,15.6,15.88,"midnight");
        for(int x:new int[]{6,9})b.box(x,13.85,15.88,x+1,15.22,16,"foil");
        b.box(7.25,14,15.88,8.75,15,16,"readout");
        return b;
    }
    /** Double-sided cold plate. Clear volume above and below is surveyed. */
    static Build panel(){
        var b=new Build();
        b.box(0,7,0,16,9,16,"titanium");
        b.box(.38,6.75,.24,15.62,7,15.76,"radiant");
        b.box(.38,9,.24,15.62,9.25,15.76,"radiant");
        for(double x:new double[]{.6,15}){
            b.box(x,9.25,0,x+.4,9.6,16,"foil");
            b.box(x,6.4,0,x+.4,6.75,16,"midnight");
        }
        b.box(7.65,9.25,0,8.35,9.74,16,"titanium");
        return b;
    }
    /** Open Warren truss with distinct supply and return headers. */
    static Build spar(){
        var b=new Build();
        for(int y:new int[]{2,12})for(int x:new int[]{1,13})
            b.box(x,y,0,x+2,y+2,16,"titanium");
        for(int i=0;i<5;i++){
            int y=4+2*i;
            b.box(1.4,y,i*3,2.6,y+2,i*3+4,"midnight");
            b.box(13.4,y,12-3*i,14.6,y+2,16-3*i,"midnight");
        }
        for(int z:new int[]{1,13})b.box(3,2,z,13,4,z+2,"foil");
        b.box(4,4,0,6,6,16,"blanket");
        b.box(10,4,0,12,6,16,"sky");
        return b;
    }
    static Build pipe(){
        var b=new Build();
        b.disc(0,1.5,7.6,"titanium");
        b.disc(1.5,1,6.9,"midnight");
        b.disc(2.5,11,4.6,"foil");
        for(int i=0;i<8;i++){
            double a=Math.PI*i/4,x=8+6*StrictMath.cos(a),z=8+6*StrictMath.sin(a);
            b.box(x-.8,2.5,z-.8,x+.8,13.5,z+.8,i%2==0?"blanket":"titanium");
        }
        for(int y:new int[]{4,10})b.disc(y,.6,5,"carbon");
        b.disc(13.5,.9,7.4,"midnight");
        b.disc(14.4,1.6,7.6,"titanium");
        return b;
    }
    /** Gold swivel between two flow paths, with an integrated navigation lamp. */
    static Build manifold(){
        var b=new Build();
        b.box(.75,0,.25,15.25,1.5,15.75,"midnight");
        for(int x:new int[]{1,12}){
            b.box(x,1.5,.7,x+3,6.75,15.3,"titanium");
            for(int z:new int[]{1,12})b.box(x+.5,6.75,z,x+2.5,7.25,z+3,"carbon");
        }
        for(int z:new int[]{1,11}){
            b.box(4,2,z,12,7,z+4,"foil");
            b.box(4,7,z+.55,12,9,z+3.45,"blanket");
        }
        b.disc(4,4,3.7,"carbon");
        b.disc(8,1.9,6.3,"foil");
        b.disc(9.9,1,5.6,"midnight");
        b.disc(10.9,1.3,4.7,"titanium");
        b.disc(12.2,2.3,3.85,"sky");
        b.disc(14.5,.55,2.75,"lens");
        return b;
    }
    static Build bearing(){
        var b=new Build();
        b.box(.5,0,.5,15.5,2,15.5,"midnight");
        b.disc(2,1,7,"titanium");
        b.disc(3,5,5,"foil");
        for(int i=0;i<10;i++){
            double a=Math.PI*i/5,x=8+6*StrictMath.cos(a),z=8+6*StrictMath.sin(a);
            b.box(x-.8,3,z-.8,x+.8,8,z+.8,"metal");
        }
        b.disc(8,1.65,7.12,"titanium");
        b.disc(9.65,.85,6.4,"blanket");
        b.disc(10.5,1.5,5.95,"midnight");
        b.disc(12,1,4.5,"sky");
        return b;
    }
    static Build hpge(){
        var b=new Build();
        b.disc(0,1.25,6.3,"midnight");
        b.disc(1.25,2,4.2,"foil");
        b.disc(3.25,2.5,2.4,"titanium");
        b.disc(5.75,.7,5,"carbon");
        b.disc(6.45,1.4,5.7,"blanket");
        b.disc(7.85,6.65,4.8,"titanium");
        for(int y:new int[]{9,13})b.disc(y,.55,5.1,"midnight");
        b.disc(14.5,.45,4.75,"foil");
        b.disc(14.95,.32,4.25,"carbon");
        b.box(7,8,2.65,9,8.83,3.2,"sky");
        return b;
    }
    /** Open longitudinal cut. The seed can rotate in the clear central column. */
    static Build grower(){
        var b=new Build();
        b.disc(0,1,7.9,"titanium");
        b.disc(1,1.7,7.5,"midnight");
        b.disc(2.7,1.35,6,"blanket");
        b.disc(4.05,.4,5,"pole");
        for(int x:new int[]{1,13}){
            b.box(x,2.7,6,x+2,14,10,"titanium");
            for(int i=0;i<5;i++)b.box(x-.2,4+i*1.6,5,x+2.2,4.65+i*1.6,11,"foil");
        }
        b.box(5,2.7,12,11,14,14,"carbon");
        b.disc(14,1.1,7.65,"midnight");
        b.disc(15.1,.9,5.5,"titanium");
        b.disc(12.2,1.8,1.25,"foil");
        b.box(5.25,1.35,.25,10.75,2.25,1.25,"readout");
        return b;
    }
    /** Segmented phoswich with a collimator flange and independent tracker planes. */
    static Build sensor(){
        var b=new Build();
        b.disc(0,1,7.5,"titanium");
        b.disc(1,3.5,5.5,"blanket");
        for(int i=0;i<3;i++)b.box(1.5,4.5+1.15*i,2,14.5,5.04+1.15*i,14,i==1?"sky":"midnight");
        b.disc(5.04,2.3,3.2,"carbon");
        b.disc(7.34,3.7,6.78,"foil");
        b.disc(11.04,1.46,7.3,"titanium");
        b.disc(12.5,1,6.9,"midnight");
        for(int i=0;i<4;i++)for(int j=0;j<4;j++){
            if((i==0||i==3) && (j==0||j==3))continue;
            b.box(2.5+i*2.8,13.5,2.5+j*2.8,5.1+i*2.8,14.3,5.1+j*2.8,"sky");
        }
        return b;
    }
    static Build drive(){
        var b=new Build();
        axial(b,12,4,5,"foil");
        axial(b,4.2,7.8,6.7,"titanium");
        axial(b,3.3,.9,7.7,"midnight");
        axial(b,2.3,1,7,"blanket");
        axial(b,1.6,.7,6.45,"carbon");
        axial(b,1.45,.15,5.95,"lens");
        for(int i=-5;i<=5;i++){
            double reach=Math.sqrt(34-i*i);
            b.box(7.91+i,8-reach,1.32,8.09+i,8+reach,1.45,"midnight");
            b.box(8-reach,7.91+i,1.2,8+reach,8.09+i,1.32,"midnight");
        }
        b.box(13,11.5,.45,14.2,13,7,"metal");
        b.box(13.2,11.8,0,14,12.7,.45,"readout");
        return b;
    }
    static Build dock(){
        var b=new Build();
        b.box(0,0,3,16,1.5,14,"titanium");
        b.box(1,1.5,5,15,6,13,"midnight");
        b.box(2,6,6,14,9,12,"blanket");
        b.box(1,9,5,15,15,13,"titanium");
        b.box(2,10,4.6,14,14,5,"scope");
        for(int x:new int[]{2,10}){
            b.box(x,2,2,x+4,5.5,5,"foil");
            b.box(x+.5,2.5,1.55,x+3.5,5,2,"carbon");
        }
        return b;
    }
    static Build hub(){
        var b=new Build();
        b.disc(0,1.2,7.7,"titanium");
        b.disc(1.2,1.5,6.8,"midnight");
        b.disc(2.7,.5,5.4,"sky");
        b.disc(3.2,2.6,4,"blanket");
        b.disc(5.8,3,2.9,"titanium");
        b.disc(8.8,1.6,6.4,"midnight");
        b.disc(10.4,.8,5,"readout");
        b.disc(11.2,1,3,"lens");
        return b;
    }
}
