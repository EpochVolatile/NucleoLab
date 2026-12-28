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
    private final List<Piece> activeVolume=new ArrayList<>();

    public List<Piece> pieces() { return List.copyOf(pieces); }

    VoxelShape shape(Direction f) {
        var result=Shapes.empty();
        for (var p:pieces) result=Shapes.joinUnoptimized(result,p.shape(f),net.minecraft.world.phys.shapes.BooleanOp.OR);
        for (var p:activeVolume) result=Shapes.joinUnoptimized(result,p.shape(f),net.minecraft.world.phys.shapes.BooleanOp.OR);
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

    public ReferenceFrame(ReferenceStation station) {
        // Small active parts move within the carrier. Allow clicking the mounted part itself.
        switch (station) {
            case FREE_AIR -> activeVolume.add(new Piece(0,200,0,480,268,218,""));
            case GRAPHITE -> activeVolume.add(new Piece(0,321,-90,55,56,223,""));
            case WATER -> activeVolume.add(new Piece(0,172,0,300,300,300,""));
            case COINCIDENCE -> activeVolume.add(new Piece(0,190,0,80,475,80,""));
            case TDCR -> activeVolume.add(new Piece(0,135,0,400,76,391,""));
            case WELL -> activeVolume.add(new Piece(-210,204,0,61,254,61,""));
            case HPGE -> activeVolume.add(new Piece(0,115,0,94,145,94,""));
            default -> { }
        }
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
            }
            case BATH -> {
                // The bath is cut away on the visitor side. Its spherical skin is rendered with the fluid.
                for (int i=0;i<7;i++) {
                    int r=(int)Math.round(Math.sqrt(490*490-Math.pow((i-3)*140,2)));
                    part(0,10+140*i,r/2,2*r,140,r,"teal");
                }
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
            }
            case TDCR -> {
                round(0,0,0,762,90,"carbon");
                round(0,90,0,613,45,"alloy");
                part(0,135,298,248,101,107,"vent");
                part(0,240,316,56,178,49,"iron");
                part(0,383,325,556,44,42,"brass");
                part(0,401,327,528,365,38,"carbon");
                part(0,449,298,438,270,20,"teal");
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
            }
        }
    }
}
