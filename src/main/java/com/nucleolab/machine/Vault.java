package com.nucleolab.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static java.lang.Math.*;

/** Drawing primitives in the builder's local coordinates. Callers own the
 * clearance mask, hardware exclusions and the final PlannedPlacement write. */
public record Vault(Direction forward, Pen pen) {
    @FunctionalInterface public interface Pen { void put(int x,int y,int z,BlockState state); }
    public record Finish(Block frame,Block band,Block glass) {}
    public static final Finish IVORY=new Finish(SMOOTH_QUARTZ,WAXED_CUT_COPPER,WHITE_STAINED_GLASS);
    public static final Finish STEEL=new Finish(POLISHED_ANDESITE,BLUE_TERRACOTTA,LIGHT_BLUE_STAINED_GLASS);
    public static final Finish MAGNET=new Finish(POLISHED_DEEPSLATE,WAXED_CUT_COPPER,CYAN_STAINED_GLASS);
    public static final Finish AMBER=new Finish(IRON_BLOCK,YELLOW_TERRACOTTA,ORANGE_STAINED_GLASS);
    public static final Finish CLINIC=new Finish(WHITE_CONCRETE,CYAN_CONCRETE,LIGHT_BLUE_STAINED_GLASS);
    public static final Finish IRIS=new Finish(QUARTZ_PILLAR,PURPLE_TERRACOTTA,PURPLE_STAINED_GLASS);

    public void set(int x,int y,int z,Block b) {pen.put(x,y,z,b.defaultBlockState());}

    // The same eight normals serve horizontal raceways, vertical bows and ellipses.
    private void contour(int x,int y,int z,double u,double v,double a,double b,boolean upright,boolean alongZ){
        double du=u/(a*a),dv=v/(b*b),n=hypot(du,dv);
        if(n==0)return;
        double d=(hypot(u/a,v/b)-1)*hypot(u/a,v/b)/n;
        if(abs(d)>.93)return;
        var s=ArcSection.tangent(alongZ?forward.getCounterClockWise():forward,upright,du,dv,d);
        if(s!=null)pen.put(x,y,z,s);
    }
    public void ring(int x,int y,int z,double a,double b){
        int rx=(int)ceil(a+.9),rz=(int)ceil(b+.9);
        for(int u=-rx;u<=rx;u++)for(int v=-rz;v<=rz;v++)
            contour(x+u,y,z+v,u,v,a,b,false,false);
    }
    public void bow(int x,int y,int z,double a,double b,boolean alongZ,boolean full){
        int rx=(int)ceil(a+.9),ry=(int)ceil(b+.9);
        for(int u=-rx;u<=rx;u++)for(int v=full?-ry:0;v<=ry;v++)
            contour(x+(alongZ?0:u),y+v,z+(alongZ?u:0),u,v,a,b,true,alongZ);
    }
    public void rim(ArcSection.Rim rim,int x,int y,int z){
        rim.place(0,16,16,forward,(p,s)->pen.put(x+p.getX(),y+p.getY()-16,z+p.getZ()-16,s));
    }
    public void column(int x,int z,int lo,int hi,Finish f){
        for(int y=lo;y<=hi;y++)set(x,y,z,y==hi-1?SEA_LANTERN:y==lo||y==hi?f.band:f.frame);
    }
    /** Ribbed lantern with open lightwell. Meridians are located by arc length,
     * so the ribs stay one block wide all the way up to the inner drum. */
    public void lantern(int x,int y,int z,int a,int b,int rise,int hole,int ribs,double turn,Finish f){
        int min=min(a,b);
        for(int u=-a;u<=a;u++)for(int v=-b;v<=b;v++){
            double t=hypot((double)u/a,(double)v/b);
            double r=t*min;
            if(t>1+.49/min||r<hole-.45)continue;
            double phase=atan2((double)v/b,(double)u/a)+turn;
            boolean beam=abs(IEEEremainder(phase,2*PI/ribs))*r<=.53;
            int h=(int)round(rise*sqrt(max(0,1-t*t)));
            Block material=r<hole+.49||r>min-.62?f.band:beam?f.frame:f.glass;
            int lower=(int)round(rise*sqrt(max(0,1-pow(t+.85/min,2))));
            for(int q=h;q>=min(h,lower+1);q--)set(x+u,y+q,z+v,material);
        }
        // The lightwell meets the shell below its theoretical apex. Use
        // both semi-axes so elliptical roof lanterns cannot float off centre.
        int lip=(int)round(rise*sqrt(1.-pow((double)hole/min,2)));
        ring(x,y+lip+1,z,(hole+.22)*a/min,(hole+.22)*b/min);
    }
    /** Glazed barrel vault open at both ends. The springing line stays above
     * the circulation space and the terminal ribs use the fine tangent mesh. */
    public void barrel(int x,int y,int z,int a,int rise,int length,int pitch,boolean alongZ,Finish f){
        for(int w=0;w<=length;w++){
            int cx=x+(alongZ?w:0),cz=z+(alongZ?0:w);
            if(w==0||w==length){bow(cx,y,cz,a,rise,alongZ,false);continue;}
            for(int u=-a;u<=a;u++){
                int h=(int)round(rise*sqrt(1.-(double)u*u/(a*a)));
                int low=(int)round(rise*sqrt(max(0,1.-pow((abs(u)+1.)/a,2))));
                boolean rib=w==1||w==length-1||w%pitch==0;
                for(int j=h;j>=min(h,low+1);j--)
                    set(cx+(alongZ?0:u),y+j,cz+(alongZ?u:0),
                            abs(u)==a||u==0?f.band:rib?f.frame:f.glass);
            }
        }
    }
    /** A continuous line sampled on the dominant axis. */
    public void strut(double x,double y,double z,double a,double b,double c,Block material){
        int n=max(1,(int)ceil(2*max(abs(a-x),max(abs(b-y),abs(c-z)))));
        for(int i=0;i<=n;i++){
            double t=(double)i/n;
            set((int)round(x+(a-x)*t),(int)round(y+(b-y)*t),(int)round(z+(c-z)*t),material);
        }
    }
}
