package com.nucleolab.machine;

import com.nucleolab.NucleoLab;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/** Integer pixels. x is across the table, h above the finished floor, d into the scanner.
 * Split at cell edges before baking so neither selection nor collision crosses a block boundary. */
public final class ClinicMeshes {
    public enum Unit { MRI, PET, SPECT, PROTON }
    private static final Map<Unit,List<Map<BlockPos,String>>> POSES=new EnumMap<>(Unit.class);
    private static final String WHITE="lab_ceramic", DARK="lab_carbon", STEEL="lab_alloy",
            BLUE="lab_cobalt", AQUA="lab_teal", LED="lab_signal", GOLD="lab_amber", NAVY="lab_navy";
    private final Map<BlockPos,String[]> grid=new LinkedHashMap<>();
    private void box(int x,int h,int d,int width,int height,int depth,String material) {
        for(int u=x+8;u<x+8+width;u++)for(int j=h;j<h+height;j++)for(int k=d;k<d+depth;k++) {
            var cell=new BlockPos(u>>4,j>>4,k>>4);
            grid.computeIfAbsent(cell,key->new String[4096])[(j&15)*256+(15-(k&15))*16+(u&15)]=material;
        }
    }

    private void erase(int u,int y,int d) {
        var row=grid.get(new BlockPos((u+8)>>4,y>>4,d>>4));
        if(row!=null)row[(y&15)*256+(15-(d&15))*16+((u+8)&15)]=null;
    }

    private void tunnel(boolean pet) {
        int length=pet?22:30, radius=pet?17:18;
        // Recessed liner, stepped outer fairing, and the joint between detector banks.
        for(int u=-radius;u<radius;u++)for(int h=0;h<19+radius;h++) {
            double r=Math.hypot(pet?u+.5:u,h-18.5);
            double bore=pet?6.25:5.5;
            if(r<bore||r>radius||pet&&Math.abs(u+.5)>15)continue;
            int lip=r>radius-1?3:r>radius-3?1:0;
            String rim=r<bore+1?DARK:r<bore+2?LED:r<bore+4?(pet?GOLD:AQUA):WHITE;
            box(u,h,lip,1,1,length-2*lip,rim);
            if(pet&&r>13) {
                // Separate slim CT face and rear PET crystal enclosure with a recessed joint.
                for(int k=9;k<=12;k++)erase(u,h,k);
            } else if(r>=bore+1) {
                box(u,h,4,1,1,length-8,pet?WHITE:BLUE);
                box(u,h,pet?10:6,1,1,pet?2:1,pet?NAVY:STEEL);
                if(pet)box(u,h,13,1,1,4,AQUA);
                else box(u,h,8,1,1,16,WHITE);
            }
        }
        for(int s:new int[]{-1,1}) {
            int x=s<0?-14:7;
            box(x,0,3,7,9,length-6,pet?NAVY:BLUE);
            box(x,1,2,7,5,length-4,WHITE);
            box(x,1,1,7,1,1,pet?GOLD:AQUA);
            int screen=s<0?-14:10;
            box(screen,16,-1,4,6,3,NAVY);
            box(screen+1,19,-1,2,2,1,LED);
            box(screen+1,17,-1,1,1,1,GOLD);
        }
        box(-4,31,-1,8,2,2,NAVY);
        box(-2,32,-1,4,1,1,LED);
        if(!pet) {
            box(-5,34,15,10,4,9,STEEL);
            box(-3,38,18,6,10,6,STEEL);
            box(-4,41,17,8,2,8,BLUE);
        } else {
            for(int side:new int[]{-1,1}) {
                int x=side<0?-17:13;
                box(x,0,1,4,13,19,NAVY);
                box(x,3,0,4,10,10,WHITE);
                box(x,4,-1,4,2,1,GOLD);
                box(x,12,13,4,13,7,AQUA);
            }
            box(-6,30,-1,12,4,3,NAVY);
            box(-4,31,-1,5,2,1,LED);
            box(3,31,-1,2,2,1,GOLD);
        }
    }

    private void camera(boolean raised) {
        for(int s:new int[]{-1,1}) {
            int x=s<0?-18:12;
            box(x,0,1,6,5,16,NAVY);
            box(x,4,6,6,19,10,WHITE);
            box(x+1,5,5,4,16,1,BLUE);
            box(x+1,18,4,4,2,1,LED);
        }
        for(int u=-18;u<18;u++)for(int h=18;h<37;h++) {
            double rho=Math.hypot(u+.5,h-18);
            if(rho>=13&&rho<18)box(u,h,7,1,1,9,rho<14?STEEL:rho>16?BLUE:WHITE);
        }
        for(int side:new int[]{-1,1}) {
            if(side==1&&raised) {
                box(-3,27,-8,6,7,19,STEEL);
                box(-6,24,-10,12,6,10,WHITE);
                box(-5,24,-10,10,1,1,GOLD);
                box(-4,23,-8,8,1,6,DARK);
            } else {
                box(side<0?-16:11,16,-8,5,6,18,STEEL);
                box(side<0?-13:7,13,-10,6,12,10,WHITE);
                box(side<0?-8:7,14,-10,1,10,1,GOLD);
                box(side<0?-7:6,15,-8,1,8,6,DARK);
            }
        }
    }

    private void nozzle() {
        // Local floor five metres above the pit. Beam axis meets the headrest at d=8.
        for(int x=-16;x<16;x++)for(int d=-8;d<24;d++) {
            double r=Math.hypot(x+.5,d-7.5);
            if(r<16)box(x,56,d,1,8,1,r>14?BLUE:WHITE);
            if(r<13)box(x,46,d,1,10,1,r>11?STEEL:NAVY);
            if(r<11)box(x,38,d,1,8,1,r>9?AQUA:WHITE);
            if(r<8)box(x,32,d,1,6,1,r>6?GOLD:DARK);
            if(r<4)box(x,31,d,1,1,1,LED);
        }
        for(int side:new int[]{-1,1}) {
            int x=side<0?-22:18;
            box(x,4,3,4,18,10,WHITE);
            box(side<0?-18:13,16,3,5,6,10,NAVY);
            box(side<0?-13:12,17,5,1,4,6,LED);
            box(x,0,1,4,4,14,BLUE);
        }
    }

    private void couch(Unit unit,boolean in) {
        boolean therapy=unit==Unit.PROTON;
        int delta=in?14:0;
        box(-6,0,-28,12,2,24,NAVY);
        box(-5,2,-25,10,2,18,STEEL);
        box(-4,4,-23,8,6,12,therapy?GOLD:WHITE);
        box(-3,5,-21,6,5,15,STEEL);
        box(-5,9,-29,10,2,28,therapy?BLUE:AQUA);
        box(-5,11,-32+delta,10,1,46,therapy?DARK:WHITE);
        box(-4,12,-31+delta,8,1,44,therapy?NAVY:unit==Unit.PET?AQUA:BLUE);
        box(-3,13,4+delta,6,1,8,therapy?GOLD:WHITE);
        for(int i=-1;i<=1;i+=2)box(i<0?-4:3,13,5+delta,1,2,6,therapy?GOLD:AQUA);
    }

    // Merge uniform runs into non-overlapping cuboids. Later paint replaces earlier paint.
    private static List<ArcSection.Strip> cut(String[] cell) {
        var result=new ArrayList<ArcSection.Strip>();
        for(int i=0;i<4096;i++) {
            String mat=cell[i];
            if(mat==null)continue;
            int x=i&15,z=i>>4&15,y=i>>8,w=1,d=1,h=1;
            while(x+w<16&&mat.equals(cell[i+w]))w++;
            rows: while(z+d<16) {
                for(int a=0;a<w;a++)if(!mat.equals(cell[i+d*16+a]))break rows;
                d++;
            }
            layers: while(y+h<16) {
                for(int b=0;b<d;b++)for(int a=0;a<w;a++)if(!mat.equals(cell[i+h*256+b*16+a]))break layers;
                h++;
            }
            for(int c=0;c<h;c++)for(int b=0;b<d;b++)
                Arrays.fill(cell,i+c*256+b*16,i+c*256+b*16+w,null);
            result.add(new ArcSection.Strip(x,y,z,x+w,y+h,z+d,mat));
        }
        return List.copyOf(result);
    }

    static void register(Map<String,List<ArcSection.Strip>> profiles) {
        for(Unit unit:Unit.values()) {
            var poses=new ArrayList<Map<BlockPos,String>>();
            for(int mode=0;mode<=(unit==Unit.PET||unit==Unit.SPECT?1:0);mode++) {
                var m=new ClinicMeshes();
                switch(unit) {
                    case PET,MRI -> m.tunnel(unit==Unit.PET);
                    case SPECT -> m.camera(mode==1);
                    case PROTON -> m.nozzle();
                }
                m.couch(unit,unit==Unit.PET&&mode==1);
                var pose=new LinkedHashMap<BlockPos,String>();
                for(var e:m.grid.entrySet()) {
                    var p=e.getKey();
                    var strips=cut(e.getValue());
                    if(strips.isEmpty())continue;
                    var prior=mode==0?null:poses.getFirst().get(p);
                    String key="clinic_"+unit.name().toLowerCase(Locale.ROOT)+"_"+mode+"_"+pose.size();
                    if(prior!=null&&profiles.get(prior).equals(strips))key=prior;
                    else profiles.put(key,strips);
                    pose.put(p,key);
                }
                poses.add(pose);
            }
            POSES.put(unit,poses);
        }
    }

    public static Map<BlockPos,BlockState> draw(Unit unit,int mode,BlockPos origin) {
        var result=new LinkedHashMap<BlockPos,BlockState>();
        var state=NucleoLab.ARC_SECTION.get().defaultBlockState().setValue(ArcSection.FACE,Direction.SOUTH);
        POSES.get(unit).get(mode).forEach((p,k)->result.put(origin.offset(p),state.setValue(ArcSection.PART,k)));
        return result;
    }
}
