package com.nucleolab.machine;

import com.nucleolab.NucleoLab;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import static com.nucleolab.machine.ArcSection.Strip;

/** Local +Z points into the hall. Use the same pixel runs for the baked model and solid volume. */
public final class BeamSections {
    private BeamSections() {}
    private static final String IRON="lab_alloy", BLUE="lab_cobalt", BLACK="lab_carbon",
            COIL="lab_winding", WHITE="lab_ceramic", CYAN="lab_teal", LIGHT="lab_signal", GOLD="lab_brass";
    public static final double ORBIT=7.112;
    private static final Map<BlockPos,String> MAGNETS=new LinkedHashMap<>();

    // Radial extent in pixels from the closed orbit, bottom/top above floor, surface.
    private record Layer(double inner,double outer,int low,int high,String material) {}
    private static final List<Layer> YOKE=List.of(
        new Layer(-10,14,0,3,BLACK),new Layer(-8,12,3,7,IRON),
        new Layer(-11,15,7,12,BLUE),new Layer(-10,10,12,15,COIL),
        new Layer(-8,9,15,17,WHITE),new Layer(10,15,12,27,BLUE),
        new Layer(-6,6,18,19,IRON),new Layer(-6,6,21,22,IRON),
        new Layer(5,6,19,21,BLACK),new Layer(-8,9,23,25,WHITE),
        new Layer(-10,10,25,27,COIL),new Layer(-11,15,27,31,BLUE),
        new Layer(-9,13,31,32,IRON));

    private static void ring(Map<String,List<Strip>> out) {
        for(int x=-9;x<=9;x++)for(int z=-9;z<=9;z++)for(int y=0;y<2;y++) {
            if(Math.abs(Math.hypot(x,z)-ORBIT)>1.7)continue;
            var list=new ArrayList<Strip>();
            for(var layer:YOKE) {
                int bottom=Math.max(0,layer.low-16*y),top=Math.min(16,layer.high-16*y);
                if(top<=bottom)continue;
                for(int v=0;v<16;v+=2) {
                    int start=-1;
                    for(int u=0;u<=16;u+=2) {
                        double dr=Math.hypot(16*x+u-7,16*z+v-7)-16*ORBIT;
                        if(u<16&&dr>=layer.inner&&dr<layer.outer) {
                            if(start<0)start=u;
                        } else if(start>=0) {
                            list.add(new Strip(start,bottom,14-v,u,top,16-v,layer.material));
                            start=-1;
                        }
                    }
                }
            }
            if(!list.isEmpty()) {
                var name="g2_"+(9+x)+"_"+y+"_"+(9+z);
                out.put(name,List.copyOf(list));
                MAGNETS.put(new BlockPos(x,y,z),name);
            }
        }
    }

    // 37 px radius, vacuum-facing dark liner and alternating raised bolted flanges.
    private static void cylinder(Map<String,List<Strip>> out,String design,int radius,int width,int depth) {
        for(int x=-3;x<=3;x++)for(int y=-3;y<=3;y++) {
            var list=new ArrayList<Strip>();
            for(int j=0;j<16;j++) {
                int start=0;
                String last=null;
                for(int i=0;i<=16;i++) {
                    double u=16*x+i-7.5,v=16*y+j-7.5,r=Math.hypot(u,v);
                    boolean flange=design.equals("flange");
                    String paint=i==16||r>radius||r<radius-width?null:
                            design.equals("cap")?(r<12?BLACK:r<14?GOLD:r<31?IRON:BLUE):
                            r<radius-width+1?BLACK:flange?
                                    Math.abs(Math.sin(12*Math.atan2(v,u)))<.24?GOLD:BLUE:
                                    r>radius-1?WHITE:IRON;
                    if(Objects.equals(last,paint))continue;
                    if(last!=null)list.add(new Strip(start,j,16-depth,i,j+1,16,last));
                    start=i;
                    last=paint;
                }
            }
            if(!list.isEmpty())out.put(key(design,x,y),List.copyOf(list));
        }
    }
    private static String key(String name,int x,int y) {return "xe_"+name+"_"+(3+x)+"_"+(3+y);}

    static void register(Map<String,List<Strip>> out) {
        ring(out);
        cylinder(out,"skin",37,4,16);
        cylinder(out,"flange",40,7,16);
        cylinder(out,"cap",37,37,5);
        out.put("g2_readout",List.of(new Strip(1,0,2,15,2,14,BLACK),
                new Strip(3,2,4,13,11,12,WHITE),new Strip(2,4,3,14,9,4,CYAN),
                new Strip(4,5,2,8,8,3,LIGHT),new Strip(9,5,2,12,8,3,GOLD),
                new Strip(5,11,5,11,14,11,IRON)));
        out.put("xe_balance",List.of(new Strip(1,0,1,15,3,15,BLUE),
                new Strip(4,3,4,12,6,12,IRON),new Strip(6,6,6,10,16,10,BLACK),
                new Strip(3,8,8,6,11,11,GOLD),new Strip(10,8,8,13,11,11,GOLD)));
        out.put("xe_head",List.of(new Strip(6,0,6,10,6,10,BLACK),
                new Strip(3,6,3,13,8,12,IRON),new Strip(5,8,4,11,13,9,BLUE),
                new Strip(4,8,9,12,13,11,IRON),new Strip(6,13,9,10,14,11,IRON),
                new Strip(6,9,11,10,13,12,GOLD),new Strip(7,10,12,9,12,13,BLACK),
                new Strip(12,9,5,14,11,13,CYAN),new Strip(3,9,6,4,11,11,GOLD)));
        // Three visible concentric channels on the VF-5 exhibit. Keep xe_head for old saves.
        var nested=new ArrayList<Strip>();
        nested.add(new Strip(6,0,6,10,4,10,BLACK));
        nested.add(new Strip(4,4,10,12,12,14,IRON));
        for(int j=1;j<15;j++)for(int i=1;i<15;i++){
            double radius=Math.hypot(i-7.5,j-7.5);
            if(radius>6.5)continue;
            int band=(int)radius;
            boolean recess=band%2!=0;
            nested.add(new Strip(i,j,recess?4:2,i+1,j+1,11,
                    recess?COIL:band==0?BLACK:band==6?BLUE:WHITE));
        }
        out.put("xe_nested",List.copyOf(nested));
        var foot=new ArrayList<>(out.get(key("skin",0,-2)));
        foot.add(new Strip(4,7,4,12,16,12,IRON));
        foot.add(new Strip(2,13,2,14,16,4,BLUE));
        out.put("xe_support",List.copyOf(foot));
        out.put("xe_spindle",List.of(new Strip(5,0,5,11,16,11,IRON),new Strip(3,3,3,13,5,13,BLUE),
                new Strip(4,13,4,12,16,12,BLACK)));
        out.put("steam_flue",List.of(new Strip(3,0,4,13,3,14,BLACK),
                new Strip(5,3,5,11,8,11,IRON),new Strip(5,5,0,11,10,5,IRON),
                new Strip(4,4,1,12,11,3,GOLD),new Strip(6,3,12,10,7,14,BLUE),
                new Strip(7,4,14,9,6,15,LIGHT)));
    }
    public static BlockState cell(String name,Direction f) {
        return NucleoLab.ARC_SECTION.get().defaultBlockState().setValue(ArcSection.PART,name).setValue(ArcSection.FACE,f);
    }
    public static void magnet(java.util.function.BiConsumer<BlockPos,BlockState> sink) {
        MAGNETS.forEach((p,k)->sink.accept(p.offset(0,1,20),cell(k,Direction.SOUTH)));
    }
    public static BlockState barrel(String design,int x,int y) {
        var name=key(design,x,y);
        return ArcSection.CELLS.containsKey(name)?cell(name,Direction.SOUTH):null;
    }
}
