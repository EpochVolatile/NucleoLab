package com.nucleolab.machine;

import com.nucleolab.machine.ArcSection.Strip;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import static java.lang.Math.*;

/** Pixel sections, in metres relative to the magnetic axis or sphere centre.
 * The magnet drawings are cutaways. Widths of individual windings are exaggerated. */
public final class FieldMeshes {
    private FieldMeshes() {}
    private static final String SHELL="lab_alloy", COIL="lab_winding", AZURE="lab_cobalt",
            INK="lab_carbon", COLD="lab_teal", RIM="lab_brass", LAMP="lab_signal",
            TILE="lab_ceramic", NAVY="lab_navy";
    private static final Map<String,Map<BlockPos,Integer>> CELLS=new LinkedHashMap<>();
    static final Map<String,List<Strip>> PROFILES;
    static {
        var out=new LinkedHashMap<String,List<Strip>>();
        register(out);
        PROFILES=Collections.unmodifiableMap(out);
    }
    public static void draw(String id,Direction forward,java.util.function.BiConsumer<BlockPos,BlockState> out) {
        CELLS.get(id).forEach((pos,name)->out.accept(pos,ArcSection.Field.cell(name,forward)));
    }
    private interface Paint {String at(double x,double y,double z);}
    private static void register(Map<String,List<Strip>> out) {
        raster(out,"sparc",4,4,0,8,FieldMeshes::sparc);
        raster(out,"ktx",2,3,0,3,FieldMeshes::ktx);
        raster(out,"w7x",4,8,2,7,FieldMeshes::w7);
        raster(out,"nif",4,5,6,17,FieldMeshes::sphere);
        raster(out,"pettrace",1,1,0,2,FieldMeshes::cyclotron);
    }
    // Greedily merge adjacent voxels of like material. The resulting boxes feed both
    // model baking and collision, with the depth axis reflected into the north model.
    private static void raster(Map<String,List<Strip>> out,String id,int pitch,int radius,int lo,int hi,Paint paint) {
        int n=16/pitch;
        var cells=new LinkedHashMap<BlockPos,Integer>();
        var names=new HashMap<List<Strip>,Integer>();
        for(int y=lo;y<hi;y++)for(int z=-radius;z<=radius;z++)for(int x=-radius;x<=radius;x++){
            var grid=new String[n][n][n];
            for(int j=0;j<n;j++)for(int k=0;k<n;k++)for(int i=0;i<n;i++)
                grid[j][k][i]=paint.at(x+(i+.5)/n-.5,y+(j+.5)/n,z+(k+.5)/n-.5);
            var pieces=new ArrayList<Strip>();
            for(int j=0;j<n;j++)for(int k=0;k<n;k++)for(int i=0;i<n;i++){
                var face=grid[j][k][i];
                if(face==null)continue;
                int u=i+1,v=k+1,h=j+1;
                while(u<n && face.equals(grid[j][k][u]))u++;
                depth:while(v<n){
                    for(int a=i;a<u;a++)if(!face.equals(grid[j][v][a]))break depth;
                    v++;
                }
                height:while(h<n){
                    for(int b=k;b<v;b++)for(int a=i;a<u;a++)if(!face.equals(grid[h][b][a]))break height;
                    h++;
                }
                for(int c=j;c<h;c++)for(int b=k;b<v;b++)Arrays.fill(grid[c][b],i,u,null);
                pieces.add(new Strip(i*pitch,j*pitch,16-v*pitch,u*pitch,h*pitch,16-k*pitch,face));
            }
            if(!pieces.isEmpty()){
                var strips=List.copyOf(pieces);
                int index=names.computeIfAbsent(strips,s->{
                    int next=out.size();
                    out.put("field_"+id+"_"+names.size(),s);
                    return next;
                });
                cells.put(new BlockPos(x,y,z),index);
            }
        }
        CELLS.put(id,Collections.unmodifiableMap(cells));
    }
    private static String sparc(double x,double y,double z){
        double r=hypot(x,z),a=atan2(z,x),h=y-4;
        if(z< -1.48&&abs(x)<.97&&abs(h)<1.19)return null;
        if(r<.68)return abs(h)>3.45?INK:abs(h%1)<.22?RIM:COIL;
        // 18 tall return legs, keyed into the upper and lower compression rings.
        double shell=hypot((r-1.85+.37*pow(h/3.35,2))/1.75,h/3.35);
        double leg=abs(IEEEremainder(a,PI/9))*r;
        if(abs(h)>3.25 && r<=2.3 && abs(h)<3.8)return abs(h)>3.55?SHELL:INK;
        if(abs(h)>3.7 && r<=1.1)return RIM;
        if(shell<=1.04 && (shell>.76 || r<1.1) && leg<.40)
            return leg>.25?SHELL:abs(h)<.3?RIM:abs(h)>2.65?NAVY:AZURE;
        if(abs(abs(h)-2.45)<.2 && r>2.5 && r<3.2)return COIL;
        if(abs(h)<.38&&r>2.6&&r<3.72&&abs(IEEEremainder(a+PI/18,PI/9))*r<.32)
            return r>3.34?COLD:INK;
        double vessel=hypot((r-1.85+.18*h*h)/.94,h/1.65);
        if(vessel>.8&&vessel<1.15 && !(z<0&&abs(x)<1.7&&abs(h)<1.35))
            return abs(h)>1.3?INK:TILE;
        if(y<1.25&&r<2.6&&r>1.3)return y<.35?INK:SHELL;
        return null;
    }
    private static String ktx(double x,double y,double z){
        double r=hypot(x,z),h=y-1.5,a=atan2(z,x),q=hypot(r-1.4,h);
        if(y<.25&&r>1.2&&r<1.8)return INK;
        if(y<1 && abs(r-1.5)<.17 && abs(IEEEremainder(a,PI/3))<.11)return SHELL;
        if(q>.42&&q<.62 && !(z<0&&abs(x)<.45&&abs(h)<.3))return q<.5?SHELL:COIL;
        if(q>=.58&&q<.83&&abs(IEEEremainder(a,PI/12))*r<.102)return q<.72?INK:RIM;
        if(abs(abs(h)-.48)<.1&&r>1.94&&r<2.16)return COLD;
        if(abs(h)<.16&&r>1.97&&r<2.39&&abs(IEEEremainder(a+PI/24,PI/4))<.063)
            return r>2.2?LAMP:NAVY;
        return null;
    }
    private static String w7(double x,double y,double z){
        double a=atan2(z,x),r=hypot(x,z);
        double dr=r-5.5-.38*cos(5*a),h=y-4.5-.24*sin(5*a);
        double t=atan2(h,dr),q=hypot(dr,h);
        // Five repeating modules. Each has ten warped bands and four planar straps.
        double twist=.085*sin(t+5*a)+.028*sin(2*t-5*a);
        double band=abs(IEEEremainder(a-twist,PI/25))*r;
        if(q>1.14&&q<1.78+.12*cos(2*t+5*a)&&band<.23)
            return q>1.57?COLD:band<.10?COIL:INK;
        if(q>1.64&&q<2.08&&abs(IEEEremainder(a+PI/20,PI/10))*r<.23)
            return abs(h)<.28?LAMP:AZURE;
        if(abs(q-1.13)<.19 && !(z<0&&abs(h)<.5))return abs(h)<.19?RIM:SHELL;
        if(q<1.16&&q>.8&&abs(IEEEremainder(a,2*PI/5))*r<.32)return TILE;
        // Retain five equatorial shell sections and ten support/handling shoes.
        if(abs(y-4.5)<.25&&r>=7.25&&r<=8&&abs(IEEEremainder(a,2*PI/5))<.14)
            return r>7.75?TILE:NAVY;
        double rise=abs(y-4.5);
        if(abs(IEEEremainder(a,PI/5))*r<.5){
            if(r>4.75&&r<6.25&&rise>=1.25)return rise>2.25?SHELL:NAVY;
            if(r>4.6&&r<6.7&&rise>1.75&&rise<2.25)return RIM;
        }
        return null;
    }
    private static String sphere(double x,double y,double z){
        double h=y-11.5,r=hypot(h,hypot(x,z));
        if(r<4.76||r>5.25 || z<0 && abs(x)<2 && abs(h)<1.5)return null;
        if(abs(h)<.24)return RIM;
        if(abs(abs(h)-2.5)<.16 || abs(IEEEremainder(atan2(x,z),PI/6))*hypot(x,z)<.14)return SHELL;
        return r<5?NAVY:AZURE;
    }
    private static String cyclotron(double x,double y,double z){
        // PETtrace-type upright magnet. 19 x 21 x 31 pixels, including skid.
        int i=(int)floor(16*x),j=(int)floor(16*y),k=(int)floor(16*z);
        // The side adapter runs from the return yoke into the external target skid.
        if(i>8&&j>=17&&j<22&&abs(k)<=2)return i==11||i==19?RIM:SHELL;
        if(i< -9||i>9||k< -10||k>10||j>=31)return null;
        if(j<3)return j==2?SHELL:INK;
        if(j<7&&abs(i)<8&&abs(k)<8)return NAVY;
        if(j==30&&abs(i)<=4&&abs(k)<7)return SHELL;
        double r=hypot(i,(j-17)*.78);
        if(k>=-7&&k<=9&&r<=10.6){
            if(k==-1||k==0)return r<9?INK:RIM;
            if(r>9.4)return abs(k)==6?COLD:TILE;
            return k==-7?SHELL:NAVY;
        }
        if(k< -7 && r<=8.8){
            if(r>7.1)return k==-10?COLD:INK;
            if(r<2.8)return r<1.4?LAMP:RIM;
            if(abs(hypot(i,(j-17))-5.3)<1.35&&abs(sin(3*atan2(j-17,i)))<.54)return INK;
            return TILE;
        }
        if(abs(i)>7&&abs(k)<4&&j>7&&j<26)return j%6==0?RIM:SHELL;
        return null;
    }
}
