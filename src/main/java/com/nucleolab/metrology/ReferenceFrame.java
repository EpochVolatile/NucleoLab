package com.nucleolab.metrology;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Millimetres. X right, Z down the room, Y up from the tabletop. Both mesh and hit areas use these parts. */
public final class ReferenceFrame {
    public record Piece(int x,int y,int z,int width,int height,int depth,String material) {
        public float x0() { return 8+(x-width*.5f)*.016f; }
        public float x1() { return 8+(x+width*.5f)*.016f; }
        public float y0() { return y*.016f; }
        public float y1() { return (y+height)*.016f; }
        public float z0() { return 8-(z+depth*.5f)*.016f; }
        public float z1() { return 8-(z-depth*.5f)*.016f; }

        VoxelShape shape(Direction f) {
            int a=f.getClockWise().getStepX()*x+f.getStepX()*z;
            int b=f.getClockWise().getStepZ()*x+f.getStepZ()*z;
            double w=(f.getAxis()==Direction.Axis.Z?width:depth)/2.0;
            double d=(f.getAxis()==Direction.Axis.Z?depth:width)/2.0;
            return Shapes.box((500+a-w)/1000,y/1000.0,(500+b-d)/1000,
                    (500+a+w)/1000,(y+height)/1000.0,(500+b+d)/1000);
        }
    }
    private final List<Piece> pieces=new ArrayList<>();

    public List<Piece> pieces() { return List.copyOf(pieces); }

    VoxelShape shape(Direction f) {
        var result=Shapes.empty();
        for (var p:pieces) result=Shapes.joinUnoptimized(result,p.shape(f),net.minecraft.world.phys.shapes.BooleanOp.OR);
        return result.optimize();
    }

    private void part(int x,int y,int z,int w,int h,int d,String material) {
        pieces.add(new Piece(x,y,z,w,h,d,material));
    }
    private void round(int x,int y,int z,int dia,int height,String material) {
        int middle=dia/2;
        part(x,y,z,dia,height,middle,material);
        for (int s:new int[]{-1,1}) part(x,y,z+s*(dia+middle)/4,middle+dia/5,height,(dia-middle)/2,material);
    }

    // Moving parts use the same measured offsets as StandardsScene. A withdrawn
    // detector must not leave a solid cuboid spanning its entire stroke.
    VoxelShape instrument(VoxelShape base,Direction dir,ReferenceStation station,int display){
        if((display&4)!=0)return base;
        boolean loaded=(display&1)!=0;
        var all=new ArrayList<Piece>();
        switch(station){
            case FREE_AIR -> {
                int dz=loaded?0:-220;
                for(int s:new int[]{-1,1}){
                    all.add(new Piece(0,200,dz+104*s,480,268,8,""));
                    for(int i=0;i<4;i++)all.add(new Piece(225*s,200+76*i,dz,18,16,200,""));
                }
                all.add(new Piece(0,205,dz-114,101,258,12,""));
            }
            case GRAPHITE -> {
                int reach=loaded?170:18;
                all.add(new Piece(0,323,-reach,54,54,54,""));
                all.add(new Piece(0,345,-reach/2,10,10,reach,""));
            }
            case WATER -> all.add(new Piece(0,172,0,300,300,300,""));
            case BATH -> {
                for(int i=0;i<20;i++){
                    double v=(i-9.5)/10;
                    int diameter=(int)Math.round(980*Math.sqrt(1-v*v));
                    all.add(new Piece(0,10+i*49,0,diameter,49,diameter*3/5,""));
                    for(int sign:new int[]{-1,1})
                        all.add(new Piece(0,10+i*49,sign*diameter*2/5,diameter*7/10,49,diameter/5,""));
                }
                all.add(new Piece(0,260,-466,290,410,64,""));
            }
            case COINCIDENCE -> {
                int lift=(display&8)!=0?0:loaded?45:150;
                all.add(new Piece(0,190,0,76,127,76,""));
                all.add(new Piece(0,319,0,148,33,148,""));
                all.add(new Piece(0,357+lift,0,76,127,76,""));
                all.add(new Piece(0,484+lift,0,146,74,146,""));
                all.add(new Piece(0,558+lift,0,54,164,54,""));
            }
            case TDCR -> {
                if(loaded)all.add(new Piece(0,140,0,28,61,28,""));
                all.add(new Piece(0,137,147,68,71,200,""));
                for(int s:new int[]{-1,1})for(int i=0;i<4;i++)
                    all.add(new Piece(s*(57+43*i),137,-33-25*i,61,71,65,""));
            }
            case WELL -> {
                all.add(new Piece(-210,204,0,61,254,61,""));
                if(loaded)all.add(new Piece(-210,458,-25,57,51,57,""));
            }
            case HPGE -> {
                all.add(new Piece(0,115,0,94,145,94,""));
                int y=260+10*((display>>4)&255);
                all.add(new Piece(0,y,-14,264,9,190,""));
                if(loaded)all.add(new Piece(0,y+9,0,43,23,43,""));
            }
        }
        var shape=Shapes.empty();
        for(var part:all)shape=Shapes.joinUnoptimized(shape,part.shape(dir),net.minecraft.world.phys.shapes.BooleanOp.OR);
        return Shapes.or(base,shape.optimize());
    }

    public ReferenceFrame(ReferenceStation station) {
        switch (station) {
            case FREE_AIR -> {
                part(0,0,0,930,55,640,"carbon");
                for(int s:new int[]{-1,1}) {
                    part(0,55,215*s,880,42,45,"alloy");
                    part(s*366,97,0,68,504,514,"iron");
                    part(s*366,210,-265,40,225,18,"brass");
                    part(s*265,112,0,10,268,420,"oxide");
                }
                part(0,560,0,680,41,523,"ceramic");
                part(-206,601,110,55,61,56,"amber");
                part(0,94,0,568,18,374,"teal");
                // Guard strips on the fixed ends flank the moving pair; the beam is along X.
                for(int side:new int[]{-1,1}){
                    for(int j=0;j<5;j++)part(side*295,149+75*j,0,37,15,332,"brass");
                    part(side*321,112,214,34,441,31,"carbon");
                    part(side*370,115,-236,44,434,29,"cobalt");
                }
                part(0,55,-278,811,27,58,"iron");
                for(int j=-4;j<=4;j++)part(j*89,82,-280,15,11,41,"ceramic");
                part(118,601,22,130,28,116,"navy");
                part(118,629,22,64,80,64,"oxide");
            }
            case GRAPHITE -> {
                part(0,0,0,708,55,822,"carbon");
                for(int s:new int[]{-1,1}) {
                    part(s*246,55,0,34,44,780,"alloy");
                    part(s*229,99,120,36,295,34,"iron");
                }
                part(0,92,120,594,38,147,"teal");
                part(0,127,120,64,189,56,"carbon");
                part(0,316,120,156,68,164,"iron");
                part(0,328,12,52,44,108,"brass");
                part(-240,99,-294,88,94,88,"amber");
                part(0,84,-242,537,27,53,"alloy");
                for(int s:new int[]{-1,1}){
                    part(s*219,111,-242,51,135,46,"carbon");
                    part(s*219,246,-242,30,21,33,"brass");
                }
                // A split alignment ring leaves the 53.4 mm chamber and its stem visible.
                part(0,316,34,106,68,27,"navy");
                for(int dx:new int[]{-47,47})part(dx,317,11,12,67,29,"oxide");
            }
            case WATER -> {
                part(0,0,0,688,78,644,"cobalt");
                part(0,78,0,574,89,521,"ceramic");
                part(0,167,220,561,346,70,"teal");
                for(int s:new int[]{-1,1}) {
                    part(235*s,167,0,81,346,369,"iron");
                    part(196*s,167,-203,25,348,23,"cobalt");
                    part(102*s,514,30,27,98,27,"brass");
                }
                part(0,513,0,560,32,539,"ceramic");
                part(0,545,0,102,55,84,"carbon");
                for(int side:new int[]{-1,1}){
                    part(174*side,164,-38,29,27,353,"alloy");
                    part(163*side,191,-169,21,298,36,"brass");
                    part(side*84,480,-162,180,22,21,"alloy");
                    part(side*64,545,113,36,126,32,"cobalt");
                    part(side*64,671,113,48,25,45,"oxide");
                }
                part(0,29,-253,441,26,62,"navy");
            }
            case BATH -> {
                // The bath is cut away on the visitor side. Its spherical skin is rendered with the fluid.
                for (int i=0;i<14;i++) {
                    int r=(int)Math.round(Math.sqrt(490*490-Math.pow((i-6.5)*70,2)));
                    part(0,10+i*70,r/4,2*r,70,r/2,"teal");
                    part(0,10+i*70,5*r/8,17*r/10,70,r/4,"oxide");
                    part(0,10+i*70,7*r/8,r,70,r/4,"teal");
                }
                round(0,946,0,183,47,"carbon");
                part(-415,351,231,48,363,43,"alloy");
                part(-349,695,231,151,26,43,"brass");
                for (int s:new int[]{-1,1}) {
                    part(s*425,0,0,75,500,93,"iron");
                    part(s*425,500,0,112,72,130,"brass");
                }
                part(0,0,0,830,48,570,"carbon");
            }
            case COINCIDENCE -> {
                part(0,0,0,712,70,597,"iron");
                round(0,70,0,301,120,"carbon");
                for(int s:new int[]{-1,1}) {
                    part(s*245,70,68,61,760,84,"alloy");
                    part(s*187,169,68,36,384,48,"oxide");
                }
                part(0,801,68,591,58,212,"carbon");
                round(0,859,68,178,86,"brass");
                part(0,660,68,52,145,52,"iron");
                part(0,310,0,420,18,290,"ceramic");
                for(int i=0;i<8;i++)part(-245,176+i*71,18,i%2==0?49:26,10,17,"amber");
                part(-181,70,-193,224,153,156,"navy");
                part(-181,104,-276,163,82,12,"teal");
                for(int x:new int[]{77,166,255}){
                    part(x,70,-207,50,39,50,"carbon");
                    part(x,109,-207,48,15,48,x==77?"signal":"amber");
                }
            }
            case TDCR -> {
                round(0,0,0,762,90,"carbon");
                round(0,90,0,613,45,"alloy");
                part(0,135,298,248,101,107,"vent");
                part(0,240,316,56,178,49,"iron");
                part(0,383,325,556,44,42,"brass");
                part(0,401,327,528,365,38,"carbon");
                part(0,449,298,438,270,20,"teal");
                // The two front cradles are 120 degrees from the rear one.
                for(int i=0;i<3;i++){
                    double a=i*2*Math.PI/3;
                    int x=(int)Math.round(218*Math.sin(a)), z=(int)Math.round(218*Math.cos(a));
                    part(x,135,z,101,37,102,"cobalt");
                    part(x,172,z,84,41,73,"alloy");
                }
                part(0,90,-335,287,63,83,"navy");
                for(int j=-1;j<=1;j++)round(j*79,153,-335,51,31,"brass");
            }
            case WELL -> {
                part(-210,0,0,276,39,297,"iron");
                // 712MX body and readout. The front of the upper cylinder is open for the well section.
                round(-210,39,0,172,165,"ceramic");
                part(-210,204,43,172,254,86,"ceramic");
                for (int s:new int[]{-1,1}) part(-210+s*59,204,-27,54,254,54,"iron");
                part(147,0,-20,320,150,460,"carbon");
                part(147,21,-253,264,104,6,"alloy");
                part(147,150,145,194,10,35,"vent");
                for(int j=-2;j<=2;j++)part(147+44*j,150,-111,27,17,39,j==2?"signal":"ceramic");
                part(-212,42,143,184,35,23,"navy");
                part(-76,42,149,99,28,23,"brass");
                for(int j=0;j<5;j++)part(-269,214+j*50,-60,39,9,14,"brass");
            }
            case HPGE -> {
                // Mirion 747 section. 508 mm body, 635 mm high, 279 x 406 mm cavity.
                round(0,0,0,508,115,"iron");
                part(0,115,197,361,406,114,"alloy");
                for(int s:new int[]{-1,1}) {
                    part(197*s,115,0,114,406,285,"iron");
                    part(145*s,115,0,10,406,288,"oxide");
                }
                round(0,521,0,508,114,"iron");
                part(-278,38,0,51,615,54,"brass");
                part(-352,371,0,209,48,55,"carbon");
                part(0,636,0,176,61,38,"alloy");
                // LN2 service vessel shown beside the cut shield to keep the specimen shelf accessible.
                round(368,0,89,219,54,"carbon");
                round(368,54,89,227,331,"alloy");
                round(368,385,89,169,57,"cobalt");
                round(368,442,89,79,156,"iron");
                part(306,549,89,165,39,43,"brass");
                part(184,164,-158,52,292,19,"carbon");
                for(int j=0;j<=4;j++)part(184,260+43*j,-172,47,9,12,"amber");
            }
        }
    }
}
