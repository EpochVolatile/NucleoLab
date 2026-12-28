package com.nucleolab.frontier;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.StairBlock;

import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Reuse the surveyed centre lines, aisles and live equipment of the magenta / light blue plans. */
final class BeamlineHalls extends FacilityLayout {
    static boolean revised(MonumentalKind kind) {
        return switch(kind) {
            case LINAC_RING_1TO1, CSNS_SPALLATION_1TO1, SSRF_UNDULATOR_1TO1, ADS_CORE_1TO1, AMS_FACILITY_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind kind) {
        var old=FacilityLayout.upgrade(kind,HumanScaleLayout.prior(kind));
        var d=new BeamlineHalls();
        d.blocks.putAll(old.blocks());
        d.parts.putAll(old.hardware());
        switch(kind) {
            case LINAC_RING_1TO1 -> d.research();
            case CSNS_SPALLATION_1TO1 -> d.neutrons();
            case SSRF_UNDULATOR_1TO1 -> d.light();
            case ADS_CORE_1TO1 -> d.driven();
            case AMS_FACILITY_1TO1 -> d.spectrometer();
            default -> throw new IllegalArgumentException(kind.id);
        }
        old.hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,WHITE_GLAZED_TERRACOTTA);
        });
        return d.plan();
    }

    private void clear(int x0,int x1,int z0,int z1,int top) {
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=1;y<=top;y++){
            var p=new BlockPos(x,y,z);
            blocks.remove(p);
            parts.remove(p);
        }
    }

    private void mesh(String name,int x,int y,int z) {
        FieldMeshes.draw(name,Direction.SOUTH,(cell,state)->{
            var p=cell.offset(x,y,z);
            blocks.put(p,state);
            parts.put(p,state.getBlock());
        });
    }

    // The original staircase ended one block below the deck. Finish the last rise on
    // both edges, leaving the beam itself and the two guardrails in place.
    private void crossing(int center) {
        for(int side:SIDES)for(int lane=-1;lane<=1;lane++)for(int step=1;step<=4;step++){
            var p=new BlockPos(lane,step,center+side*(7-step));
            parts.remove(p);
            blocks.put(p,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(StairBlock.FACING,
                    side<0?Direction.SOUTH:Direction.NORTH));
        }
    }

    private void research() {
        crossing(21);
        clear(-35,-18,6,24,12);
        mesh("src",-26,1,15);
        // The SRF axis, extraction straight and return elbow are visible from the front walk.
        display("ruler",-36,15);
        display("turn",-13,15);
        display("beamport",-13,12);
        display("scan11",-16,12);
        put(-17,5,15,WAXED_CUT_COPPER);
        // Two strings separated by the storage-ring tangent.
        for(int x=-18;x<=17;x++)if(abs(x)>5){
            clear(x,x,36,38,4);
            mesh(abs(x)%6==0?"cold2":x<0?"cold1":"insertion",x,1,37);
        }
        for(int dx:new int[]{-1,1})for(int z=27;z<=31;z++){
            int x=dx*8;
            clear(x-1,x+1,z,z,3);
            mesh("insertion_z",x,1,z);
        }
    }

    private void driven() {
        // Retain complete coupling blocks at the two ends. 32 distinct cold masses.
        clear(-108,101,14,16,3);
        for(int x=-108;x<=-97;x++)mesh("cold0",x,1,15);
        for(int i=0;i<32;i++){
            int start=i*198/32, end=(i+1)*198/32;
            for(int n=start;n<end;n++)
                mesh(n==start||n==end-1?"cold2":i<16?"cold1":"cold3",n-96,1,15);
        }
        clear(103,111,10,19,13);
        for(int x:new int[]{102,112}){
            for(int y:new int[]{5,10})for(int z=12;z<=18;z++){
                var p=new BlockPos(x,y,z);
                blocks.remove(p);
                parts.remove(p);
            }
        }
        mesh("shield",107,1,15);
        display("ruler",103,9);
        display("beamport",111,9);
        // Glazed cheeks frame the existing cutaway. Leave its centre open for the sight line.
        for(int side:SIDES){
            int x=107+side*3;
            for(int h=1;h<=8;h++){
                blocks.putIfAbsent(new BlockPos(x,h,10),(h==1||h==8?WAXED_CUT_COPPER:LIGHT_BLUE_STAINED_GLASS)
                        .defaultBlockState());
                blocks.putIfAbsent(new BlockPos(x+side,h,10),POLISHED_DEEPSLATE.defaultBlockState());
            }
        }
        for(int x=104;x<=110;x++)blocks.putIfAbsent(new BlockPos(x,8,10),
                (x%3==0?SEA_LANTERN:SMOOTH_QUARTZ).defaultBlockState());
        box(105,1,20,2,3,1,FrontierContent.STEEL_LINER_WALL.get());
    }

    private void spectrometer() {
        clear(-7,7,7,12,5);
        for(int end:SIDES)clear(8*end,8*end,7,9,5);
        mesh("tandem",0,1,11);
        // The original eight individually controlled lamps remain in the aperture.
        clear(-17,-13,7,7,5);
        mesh("wheel",-15,1,7);
        clear(10,16,6,12,3);
        clear(14,16,5,5,3);
        mesh("turn",11,1,10);
        box(11,2,8,1,1,1,WAXED_CUT_COPPER);
        box(11,2,6,1,1,2,IRON_BLOCK);
        box(12,2,6,2,1,1,WAXED_CUT_COPPER);
        mesh("station3",15,1,6);
        display("beamport",-12,7);
        display("scan7",17,6);
        display("scan2",16,8);
        display("scan11",-16,10);
    }

    private void display(String id,int x,int z) {
        FieldMeshes.draw(id,Direction.SOUTH,(p,s)->blocks.putIfAbsent(p.offset(x,1,z),s));
    }

    private void neutrons() {
        crossing(15);
        for(int x=-2;x<=2;x++){
            var p=new BlockPos(x,3,8);
            var beam=parts.get(p);
            if(abs(x)<2){
                blocks.remove(p);
                parts.remove(p);
            }
            put(x,4,8,beam);
        }
        clear(-120,-79,7,9,4);
        for(int x=-120;x<=-79;x++){
            mesh(x%6==0?"cold2":"cold1",x,2,8);
            if(x%6==0)put(x,1,8,POLISHED_ANDESITE);
        }
        // Visual bands follow the outside diameter. The rear ports still open onto the guides.
        for(int x=-6;x<=6;x++)for(int v=-6;v<=6;v++){
            double radius=hypot(x,v);
            if(radius>=5.65 && radius<6.5){
                put(x,8,51+v,SMOOTH_QUARTZ);
                put(x,7,51+v,abs(x)%3==0?SEA_LANTERN:CYAN_CONCRETE);
                put(x,4,51+v,WAXED_CUT_COPPER);
            }
        }
        rim(com.nucleolab.machine.ArcSection.Rim.CRYO,0,11,51);
        // Expose the service level from the front. Do not touch either live flight path.
        for(int x=-3;x<=3;x++)for(int z=45;z<=49;z++)
            if(hypot(x,51-z)<6.7)clear(x,x,z,z,z<49?6:3);
        for(int side:SIDES){
            box(side*3,1,46,1,6,1,WAXED_CUT_COPPER);
            put(side*3,6,46,SEA_LANTERN);
            box(side*2,1,49,1,3,1,POLISHED_DEEPSLATE);
        }
        mesh("station3",0,1,49);
        for(int i=-3;i<=3;i++){
            double a=i*PI/7;
            int x=(int)round(sin(a)*27),z=51+(int)round(cos(a)*27);
            if(i==0){
                // Preserve the sliding stop above the centre line.
                for(int s:SIDES){
                    mesh("station2",x+s*4,1,z);
                    display("scan10",x+s*4,z-2);
                }
                continue;
            }
            clear(x-2,x+2,z-2,z+2,5);
            mesh(i<0?abs(i)==2?"station2":"station1":i==2?"station0":"station3",x,1,z);
            for(int side:SIDES){
                box(x+side*2,1,z+2,1,4,1,i<0?CYAN_CONCRETE:ORANGE_TERRACOTTA);
                box(x+side*2,4,z-1,1,1,4,POLISHED_ANDESITE);
            }
            box(x-1,4,z+2,3,1,1,SEA_LANTERN);
            int u=(int)round(sin(a)*25),v=51+(int)round(cos(a)*25);
            put(u,2,v,WAXED_CUT_COPPER);
            if(abs(v-z)>1)put(u,2,v-1,TINTED_GLASS);
            display("scan"+(i+10),x+(i<0?-2:2),z);
        }
    }

    private void light() {
        clear(-10,9,89,91,3);
        for(int x=-10;x<=9;x++)mesh(x%5==0?"cold2":"cold0",x,1,90);
        // Four long straights. Keep the raised crossing in the north and the two live tangents.
        for(int s:SIDES)for(int t=-6;t<6;t++){
            if(s>0||abs(t)>2){
                clear(t,t,89+s*69,91+s*69,3);
                mesh(s>0?"insertion":"cold1",t,1,90+s*69);
            }
            clear(69*s-1,69*s+1,90+t,90+t,3);
            mesh("insertion_z",69*s,1,90+t);
        }
        // Paired bends between short straights, on the original circular centre line.
        for(int i=1;i<20;i++)if(i%5!=0){
            double a=i*PI/10;
            for(int t=-3;t<=3;t++){
                int x=(int)round(69*sin(a)+t*cos(a)),z=90+(int)round(69*cos(a)-t*sin(a));
                if(abs(x)>=68 && z<=90)continue;
                if(abs(cos(a))>abs(sin(a)))mesh("insertion",x,1,z);
                else mesh("insertion_z",x,1,z);
            }
        }
        for(int i=0;i<7;i++){
            double a=i*2*PI/7;
            int x=(int)round(68*sin(a)+29*cos(a)),z=90+(int)round(68*cos(a)-29*sin(a));
            clear(x-2,x+2,z-2,z+2,4);
            // The third western tangent originally occupied the right stair lane.
            // Stop at the preceding optical table and keep the approach three blocks wide.
            if(i==3){
                x=(int)round(68*sin(a)+25*cos(a));
                z=90+(int)round(68*cos(a)-25*sin(a));
                clear(x-2,x+2,z-2,z+2,4);
            }
            mesh("station"+(i%4),x,1,z);
            box(x-2,1,z+2,5,1,1,i%2==0?CYAN_TERRACOTTA:ORANGE_CONCRETE);
            for(int s:SIDES)box(x+s*2,2,z+2,1,2,1,GLASS);
            box(x-2,4,z+2,5,1,1,SMOOTH_QUARTZ);
            display("scan"+i,x+(cos(a)>0?2:-2),z);
            int end=i==3?25:29;
            for(int j=end-2;j<end;j++){
                int u=(int)round(68*sin(a)+j*cos(a)),v=90+(int)round(68*cos(a)-j*sin(a));
                if(abs(u-x)>1||abs(v-z)>1)put(u,2,v,WAXED_CUT_COPPER);
            }
        }
        crossing(21);
        for(int s:SIDES)mesh(s<0?"station0":"station1",s*69,1,52);
    }
}
