package com.nucleolab.frontier;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;

import static net.minecraft.world.level.block.Blocks.*;

/** New installations use an orange survey tile. Keep every earlier drawing intact for repairs. */
final class SurveyHalls extends FacilityLayout {
    private static final Block FOOT=POLISHED_DEEPSLATE, TRIM=WAXED_CUT_COPPER, STEEL=POLISHED_ANDESITE;
    static boolean revised(MonumentalKind kind) {
        return switch(kind) {
            case METROLOGY_HALL_1TO1, CP1_PILE_1TO1, POUND_REBKA_TOWER_1TO1, NEUTRON_SANS_1TO1, FUEL_CASCADE_1TO1,
                    GAMMA_BUNKER_1TO1, MSR_CHEMISTRY_LOOP_1TO1, HEAVY_WATER_TOWER_1TO1,
                    NUCLEAR_DESALINATION_1TO1, TRITIUM_TOWER_1TO1, BUBBLE_CHAMBER_1TO1,
                    PENNING_TRAP_1TO1, WU_CRYOSTAT_1TO1, MUOGRAPHY_TELESCOPE_1TO1, OKLO_REACTOR_1TO1,
                    UCN_BOTTLE_1TO1, ALPHA_G_TOWER_1TO1, RADIOBIOLOGY_LAB_1TO1, TH229_NUCLEAR_CLOCK_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind kind, HumanScaleLayout.Plan earlier) {
        var d=new SurveyHalls();
        d.blocks.putAll(earlier.blocks());
        d.parts.putAll(earlier.hardware());
        switch(kind){
            case BUBBLE_CHAMBER_1TO1, PENNING_TRAP_1TO1, WU_CRYOSTAT_1TO1, MUOGRAPHY_TELESCOPE_1TO1,
                    OKLO_REACTOR_1TO1, UCN_BOTTLE_1TO1, ALPHA_G_TOWER_1TO1, RADIOBIOLOGY_LAB_1TO1,
                    TH229_NUCLEAR_CLOCK_1TO1 -> d.scaleDetail(kind);
            case METROLOGY_HALL_1TO1 -> d.neutron();
            case CP1_PILE_1TO1 -> d.staggField();
            case POUND_REBKA_TOWER_1TO1 -> d.redshift();
            case NEUTRON_SANS_1TO1 -> d.scattering();
            case FUEL_CASCADE_1TO1 -> d.canyon();
            case GAMMA_BUNKER_1TO1 -> d.maze();
            case MSR_CHEMISTRY_LOOP_1TO1 -> d.chemistry();
            case HEAVY_WATER_TOWER_1TO1 -> d.trays();
            case NUCLEAR_DESALINATION_1TO1 -> d.pumpDeck();
            case TRITIUM_TOWER_1TO1 -> d.coldBox();
            default -> throw new IllegalArgumentException(kind.id);
        }
        earlier.hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,ORANGE_GLAZED_TERRACOTTA);
            if(b==WAXED_COPPER_BULB)d.put(p.getX(),p.getY(),p.getZ(),b);
        });
        return d.plan();
    }

    private void scaleDetail(MonumentalKind kind){
        String piece="metric"+com.nucleolab.machine.ScaleReference.instrument(kind);
        if(kind==MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1){
            clear(-1,1,1,3,7,9);
            field(piece,0,1,8);
            for(int x:new int[]{-1,1})for(int z=6;z<=10;z++)
                put(x,0,z,z%2==0?WAXED_CUT_COPPER:FOOT);
            return;
        }
        // The comparison is a separate, removable object. The experiment interlock
        // checks the apparatus, not the explanatory model next to the entrance.
        int x=switch(kind){
            case ALPHA_G_TOWER_1TO1, TH229_NUCLEAR_CLOCK_1TO1, WU_CRYOSTAT_1TO1, RADIOBIOLOGY_LAB_1TO1 -> 2;
            // The asymmetric bowl spans three cells. Keep the x=-3 entrance aisle clear.
            case UCN_BOTTLE_1TO1 -> 3;
            default -> -2;
        };
        FieldMeshes.draw(piece,Direction.SOUTH,(p,s)->{
            var pos=p.offset(x,1,4);
            if(blocks.putIfAbsent(pos,s)!=null)throw new IllegalStateException(kind+" comparison at "+pos);
        });
        put(x,0,4,WAXED_CUT_COPPER);
    }

    private void field(String key,int x,int y,int z) {
        FieldMeshes.draw(key,Direction.SOUTH,(p,s)->{
            var site=p.offset(x,y,z);
            if(blocks.putIfAbsent(site,s)!=null)throw new IllegalStateException(key+" at "+site+" overlaps "+blocks.get(site));
            parts.put(site,s.getBlock());
        });
    }

    private void clear(int x0,int x1,int y0,int y1,int z0,int z1){
        for(int x=x0;x<=x1;x++)for(int y=y0;y<=y1;y++)for(int z=z0;z<=z1;z++){
            var p=new BlockPos(x,y,z);
            parts.remove(p);
            blocks.remove(p);
        }
    }

    // Gallery silhouette only. The upper courses end in a flat surface below the timber roof.
    private void staggField(){
        var brick=com.nucleolab.history.HistoryContent.CP1_GRAPHITE_BRICK.get();
        var rib=blocks.get(new BlockPos(0,2,9)).getBlock();
        clear(-4,5,1,7,6,13);
        double[] shoulder={2.65,3.55,3.98,3.98,3.58,2.95};
        for(int y=1;y<=6;y++)for(int x=-4;x<=3;x++)for(int z=6;z<=13;z++){
            double r=Math.hypot(x+.5,z-9.5);
            if(r>shoulder[y-1])continue;
            put(x,y,z,y==1&&r<1.9?rib:brick);
        }
        for(int x:new int[]{-4,3}){
            for(int z:new int[]{7,12})box(x,1,z,1,7,1,STRIPPED_SPRUCE_LOG);
            box(x,7,7,1,1,6,SPRUCE_PLANKS);
            box(x,1,8,1,1,4,DARK_OAK_PLANKS);
        }
        for(int z:new int[]{7,12})box(-4,7,z,8,1,1,STRIPPED_DARK_OAK_LOG);
        for(int x:new int[]{-3,2}){
            box(x,1,6,1,2,1,STRIPPED_SPRUCE_LOG);
            field("staggshoe",x,3,6);
        }
        for(int x:new int[]{-2,1})field("staggdial",x,1,5);
        for(int x=-4;x<=3;x++)put(x,0,5,x==-4||x==3?TRIM:SPRUCE_PLANKS);
        put(4,8,5,SEA_LANTERN);
        box(4,9,5,1,1,2,DARK_OAK_PLANKS);
        // No step or rail projects into the retained two-wide balcony stair.
    }

    // Target centres at y=1+11/16 and 24+5/16. Their separation is 22.625 m.
    private void redshift(){
        for(int h:new int[]{1,23}){
            clear(-1,1,h,h+1,9,9);
            field(h==1?"redcounter":"reddriver",0,h,9);
            for(int s:SIDES)put(2*s,h,7,h==1?CYAN_CONCRETE:YELLOW_CONCRETE);
        }
        for(int h=2;h<24;h++){
            put(2,h,6,h%5==1?SEA_LANTERN:h%2==0?SMOOTH_QUARTZ:GRAY_CONCRETE);
        }
        clear(2,2,1,1,6,6);
        clear(2,2,24,24,6,6);
        field("redlow",2,1,6);
        field("redhigh",2,24,6);
    }

    private void scattering(){
        // All markers are on the observer side. Preserve the dynamic carriage at z=10.
        for(int x=4;x<=12;x++){
            put(x,0,8,x%4==0?YELLOW_CONCRETE:CYAN_CONCRETE);
            if(x%4==0)field("dock"+x,x,1,8);
            else if(x%2!=0)field("rule",x,1,8);
        }
        field("sanssample",0,1,7);
    }

    private void canyon(){
        // At local y=12 the red course represents grade, not the crane runway.
        for(int bay=-6;bay<=6;bay++){
            int x=24*bay;
            if(bay==0)continue;
            for(int i=-3;i<=3;i++)put(x+i,12,7,i==0?SEA_LANTERN:SMOOTH_QUARTZ);
            field("dock12",x,12,6);
            for(int y=1;y<12;y++)put(x,y,7,y%3==0?SMOOTH_QUARTZ:LIGHT_GRAY_CONCRETE);
        }
        // Expose a walk-up elevation key and two cut faces at the operating end.
        for(int x:new int[]{-9,9}){
            box(x,1,5,1,12,1,FOOT);
            for(int y=1;y<=12;y++)put(x,y,4,y%3==0?TRIM:STEEL);
            field("dock12",x,12,3);
            for(int y=3;y<=9;y+=3)field("dock"+y,x,y,3);
        }
        field("crank",-3,1,4);
        for(int s:SIDES)box(s*8,0,2,1,1,5,YELLOW_CONCRETE);
    }

    private void maze(){
        // The real signal still traverses the dogleg along the overhead carrier.
        field("parcel",-5,1,4);
        field("parcelframe",-4,1,4);
        field("viewdesk",3,1,4);
        for(int z=6;z<=12;z++)put(4,0,z,z%2==0?YELLOW_CONCRETE:FOOT);
        for(int x=-4;x<=3;x++)put(x,0,6,x%2==0?YELLOW_CONCRETE:FOOT);
        for(int z=8;z<=12;z++)put(-4,0,z,CYAN_TERRACOTTA);
        box(5,1,4,1,4,1,STEEL);
        box(1,5,4,5,1,1,WAXED_CUT_COPPER);
        box(1,4,4,4,1,1,SMOOTH_QUARTZ_SLAB);
        put(4,3,4,SEA_LANTERN);
    }

    private void chemistry(){
        // Clear the former rectangular observation window. Sight lines pass between
        // the two new stands. The old pilot lamps and the dual sampling ports stay live.
        clear(-4,5,1,6,8,11);
        clear(0,0,1,2,6,6);
        for(int s:SIDES){
            int x=s<0?-2:3;
            field(s<0?"saltpot":"saltcolumn",x,1,10);
            if(s<0)put(-4,3,10,WAXED_COPPER_GRATE);
            put(s*5,3,10,WAXED_COPPER_GRATE);
            box(s*5,4,8,1,1,4,QUARTZ_PILLAR);
            box(s*5,3,8,1,1,2,s<0?TRIM:WAXED_OXIDIZED_COPPER);
            field(s<0?"sampleview":"viewdesk",s*3,1,6);
        }
        box(0,1,10,2,2,1,com.nucleolab.frontier.FrontierContent.STEEL_LINER_WALL.get());
        box(0,3,10,2,1,1,TRIM);
        for(int x=-3;x<=4;x++)put(x,0,8,x<1?YELLOW_TERRACOTTA:CYAN_TERRACOTTA);
        field("saltread",0,1,6);
    }

    private void trays(){
        for(int s:SIDES){
            int x=4*s;
            // Only the inspection band changes. Retain the heads, bridge and ladder.
            for(int y=4;y<=14;y++)for(int i=-2;i<=2;i++)for(int j=-2;j<=2;j++){
                var p=new BlockPos(x+i,y,11+j);
                if(parts.get(p) instanceof com.nucleolab.machine.ArcSection.Field){
                    blocks.remove(p);
                    parts.remove(p);
                }
            }
            field(s<0?"columnblue":"columnbrass",x,4,11);
            field("dialstand",s*5,1,7);
            box(6*s,0,4,1,1,4,s<0?CYAN_CONCRETE:TRIM);
            for(int y=5;y<=35;y+=5)put(7*s,y,11,SMOOTH_QUARTZ);
        }
    }

    private void pumpDeck(){
        for(int s:SIDES)for(int z:new int[]{15,28}){
            int x=7*s;
            field("medpump",x,1,z);
            for(int i=-1;i<=1;i++)put(x+i,0,z,FOOT);
            box(x,3,z,1,2,1,s<0?WAXED_OXIDIZED_COPPER:TRIM);
            box(x,3,z==15?13:27,1,1,z==15?2:1,WAXED_COPPER_GRATE);
            put(x+2*s,4,z,SEA_LANTERN);
        }
        field("medplan",-4,1,5);
        field("dialstand",4,1,5);
        for(int n=1;n<=7;n++){
            int y=7+(n-1)*5;
            field("dock"+n,-13,y,11);
            put(-13,y,12,FOOT);
        }
    }

    private void coldBox(){
        // Open-sided industrial bay around the seven-metre jacket. Keep ladder and landing.
        for(int s:SIDES){
            for(int z:new int[]{6,14}){
                box(6*s,1,z,1,9,1,STEEL);
                put(6*s,3,z,SEA_LANTERN);
                put(6*s,7,z,SEA_LANTERN);
            }
            box(6*s,9,6,1,1,9,FOOT);
            for(int z=7;z<=13;z++){
                box(6*s,1,z,1,2,1,SMOOTH_STONE);
                box(6*s,3,z,1,4,1,LIGHT_BLUE_STAINED_GLASS);
                put(6*s,7,z,WAXED_CUT_COPPER);
            }
        }
        box(-5,9,14,11,1,1,STEEL);
        box(-5,9,6,11,1,1,CYAN_CONCRETE);
        for(int x=-5;x<=5;x++)box(x,1,14,1,8,1,x%3==0?STEEL:WHITE_CONCRETE);
        for(int y=1;y<=7;y++)put(2,y,9,y%2==1?STEEL:SMOOTH_QUARTZ);
        field("dock7",2,7,8);
        field("cryoport",4,1,9);
    }

    private void neutron(){
        clear(-1,1,3,4,10,13);
        rail(blocks);
        for(int z=10;z<=13;z++)for(int x=-1;x<=1;x++)for(int y=2;y<=3;y++){
            var p=new BlockPos(x,y,z);
            if(blocks.containsKey(p))parts.put(p,blocks.get(p).getBlock());
        }
        for(int s:SIDES){
            box(s*2,2,10,1,1,5,STEEL);
            for(int z:new int[]{10,14})put(s*2,1,z,FOOT);
            put(s*2,2,14,SEA_LANTERN);
        }
    }

    // The clear cover is the physical click/collision surface of the moving detector.
    static void rail(java.util.Map<BlockPos,net.minecraft.world.level.block.state.BlockState> out){
        for(int z=10;z<=13;z++){
            for(int x=-1;x<=1;x++){
                out.put(new BlockPos(x,2,z),(x==0?FOOT:STEEL).defaultBlockState());
                out.remove(new BlockPos(x,3,z));
            }
            if(z==10)FieldMeshes.draw("nzero",Direction.SOUTH,(p,s)->out.put(p.offset(0,3,10),s));
            else out.put(new BlockPos(0,3,z),GLASS.defaultBlockState());
            int stop=z-10;
            FieldMeshes.draw("ntick"+stop,Direction.SOUTH,(p,s)->out.put(p.offset(1,3,stop+10),s));
            FieldMeshes.draw("rule",Direction.SOUTH,(p,s)->out.put(p.offset(-1,3,stop+10),s));
        }
    }
}
