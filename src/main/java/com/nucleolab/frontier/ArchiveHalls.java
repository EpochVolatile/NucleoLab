package com.nucleolab.frontier;

import com.nucleolab.applied.AppliedContent;
import com.nucleolab.centennial.CentennialContent;
import com.nucleolab.history.HistoryContent;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;

import static com.nucleolab.frontier.FrontierContent.*;
import static java.lang.Math.*;
import static net.minecraft.world.level.block.Blocks.*;

/** Keep the original operating points and floor footprints. New sections belong to the white plan. */
final class ArchiveHalls extends FacilityLayout {
    private static final Block FRAME=POLISHED_ANDESITE,FOOT=POLISHED_DEEPSLATE,BRASS=WAXED_CUT_COPPER;

    static boolean revised(MonumentalKind k){
        return switch(k){
            case BUBBLE_CHAMBER_1TO1,POUND_REBKA_TOWER_1TO1,PENNING_TRAP_1TO1,WU_CRYOSTAT_1TO1,
                    MMRTG_CHAMBER_1TO1,MUOGRAPHY_TELESCOPE_1TO1,OKLO_REACTOR_1TO1,CP1_PILE_1TO1,
                    NEUTRON_SANS_1TO1,UCN_BOTTLE_1TO1,ALPHA_G_TOWER_1TO1,LIGO_KILONOVA_1TO1,
                    RADIOBIOLOGY_LAB_1TO1,TH229_NUCLEAR_CLOCK_1TO1 -> true;
            default -> false;
        };
    }

    static HumanScaleLayout.Plan draw(MonumentalKind k){
        var old=ClinicalRooms.previous(k);
        var d=new ArchiveHalls();
        d.blocks.putAll(old.blocks());
        d.parts.putAll(old.hardware());
        switch(k){
            case BUBBLE_CHAMBER_1TO1 -> d.bubble();
            case POUND_REBKA_TOWER_1TO1 -> d.redshift();
            case PENNING_TRAP_1TO1 -> d.ion();
            case WU_CRYOSTAT_1TO1 -> d.parity();
            case MMRTG_CHAMBER_1TO1 -> d.chamber();
            case MUOGRAPHY_TELESCOPE_1TO1 -> d.muon();
            case OKLO_REACTOR_1TO1 -> d.outcrop();
            case CP1_PILE_1TO1 -> d.history();
            case NEUTRON_SANS_1TO1 -> d.scattering();
            case UCN_BOTTLE_1TO1 -> d.neutrons();
            case ALPHA_G_TOWER_1TO1 -> d.antimatter();
            case LIGO_KILONOVA_1TO1 -> d.interferometer();
            case RADIOBIOLOGY_LAB_1TO1 -> d.cells();
            case TH229_NUCLEAR_CLOCK_1TO1 -> d.clock();
            default -> throw new IllegalArgumentException(k.id);
        }
        old.hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,WHITE_GLAZED_TERRACOTTA);
            if(b==WAXED_COPPER_BULB){
                // Keep the remote run/stop lamp even when the old pedestal was removed.
                for(var support=p.below();support.getY()>0 && !d.blocks.containsKey(support);support=support.below())
                    d.put(support.getX(),support.getY(),support.getZ(),FOOT);
                d.put(p.getX(),p.getY(),p.getZ(),b);
            }
        });
        return d.plan();
    }

    private void mesh(String name,int x,int y,int z){
        FieldMeshes.draw("ex"+name,Direction.SOUTH,(p,state)->{
            BlockPos at=p.offset(x,y,z);
            blocks.put(at,state);
            parts.put(at,state.getBlock());
        });
    }
    private void clear(int x0,int x1,int z0,int z1,int lo,int hi){
        for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)for(int y=lo;y<=hi;y++){
            var p=new BlockPos(x,y,z);
            blocks.remove(p);
            parts.remove(p);
        }
    }

    private void bubble(){
        // Keep both flash contacts, the event tracks and the feedback strip in their original places.
        clear(-2,2,8,12,2,5);
        clear(-1,1,5,7,1,4);
        for(int i=1;i<=3;i++)box(11,1,5+i,2,i,1,FRAME);
        mesh("vessel",0,2,10);
        for(int s:SIDES){
            int x=5*s;
            clear(x-1,x+1,3,6,1,5);
            box(x-1,1,4,3,2,2,FOOT);
            mesh("camera",x,3,4);
            box(x,3,6,1,3,1,FRAME);
            put(x,6,6,BRASS);
            box(x,6,4,1,1,1,SEA_LANTERN);
            put(2*s,3,8,NobelContent.BUBBLE_CHAMBER_WINDOW.get());
        }
    }

    private void redshift(){
        // ~22.6 m vertical path. Two opposite heads on one uninterrupted sight line.
        clear(-1,1,6,10,1,24);
        for(int y=1;y<=24;y++){
            put(0,y,10,NobelContent.MOSSBAUER_TOWER_COLUMN.get());
            if(y>=3&&y<=23)put(0,y,9,y%5==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
            if(y%5==0)box(-1,y,11,3,1,1,BRASS);
        }
        for(int y=1;y<=25;y+=4){
            for(int s:SIDES)box(s*2,y,7,1,1,5,RED_CONCRETE);
            box(-2,y,11,5,1,1,RED_CONCRETE);
        }
        mesh("lower",0,1,9);
        mesh("upper",0,23,9);
        for(int s:SIDES)box(2*s,23,7,1,1,5,FRAME);
        box(-1,22,9,3,1,1,FRAME);
        put(0,22,9,LIGHT_BLUE_STAINED_GLASS);
        box(-3,1,6,1,2,1,FOOT);

    }

    private void ion(){
        // Expose the small electrode stack below the teaching cutaway and its feed line.
        clear(-3,5,5,7,1,7);
        clear(-1,3,8,11,2,6);
        mesh("trap",1,1,6);
        mesh("guide",-3,1,6);
        for(int y=2;y<=6;y++){
            put(1,y,10,com.nucleolab.quantum.QuantumContent.PENNING_ELECTRODE_RING.get());
            for(int s:SIDES)put(1+2*s,y,10,y%2==0?BRASS:BLUE_CONCRETE);
        }
        put(1,1,10,FOOT);
        box(-5,1,6,1,2,5,FRAME);
        box(-1,1,6,1,2,1,WAXED_COPPER_GRATE);
        put(1,2,7,TINTED_GLASS);
    }
    private void parity(){
        // Cut the jacket open to reveal the light guide, specimen and suspended inserts.
        clear(-1,5,5,11,1,8);
        clear(0,4,12,12,7,7);
        for(int s:SIDES){
            box(2+2*s,1,9,1,5,1,RED_NETHER_BRICKS);
            box(2+2*s,1,8,1,1,3,FOOT);
            put(2+s,4,9,com.nucleolab.quantum.QuantumContent.ADIABATIC_CRYOSTAT_WALL.get());
            put(2+s,5,9,STEEL_LINER_WALL.get());
        }
        mesh("dewar",2,1,9);
        box(0,6,9,5,1,1,BRASS);
        box(2,4,9,1,2,1,CHAIN);
        box(-3,4,10,4,1,1,WAXED_EXPOSED_COPPER);
        mesh("desk",-3,1,6);
    }

    private void chamber(){
        // A 27 ft by 40 ft test volume. Front wall is open from the floor.
        clear(-9,9,5,22,1,17);
        for(int y=1;y<=13;y++)for(int a=-5;a<=5;a++)for(int b=-5;b<=5;b++){
            double radius=hypot(a,b);
            if(radius>5.38)continue;
            if(y==13)put(a,y,14+b,radius<2?TINTED_GLASS:FRAME);
            else if(radius>=4.42&&(b>=0||abs(a)>=3||y>10))
                put(a,y,14+b,y%4==0?CYAN_CONCRETE:AppliedContent.THERMAL_VAC_CHAMBER_WALL.get());
            else if(radius>=3.72&&b>0&&y<11)put(a,y,14+b,
                    y%3==0?STEEL_LINER_WALL.get():SPACE_RADIATOR_PANEL.get());
        }
        for(int s:SIDES){
            box(6*s,1,10,1,13,1,STEEL_LINER_WALL.get());
            box(6*s,1,18,1,13,1,FRAME);
            box(6*s,13,10,1,1,9,BRASS);
            box(s<0?-6:4,12,10,3,1,1,FRAME);
            box(2*s,0,5,1,1,12,YELLOW_CONCRETE);
            box(s<0?-6:3,13,14,4,1,1,FRAME);
            put(3*s,10,10,SEA_LANTERN);
        }
        mesh("generator",0,1,10);
        mesh("desk",-5,1,6);
        box(-1,14,14,3,1,1,FOOT);
        PowerExhibits.chamber(blocks);
    }
    private void muon(){
        clear(-6,6,4,13,1,5);
        mesh("telescope",0,1,8);
        for(int s:SIDES){
            put(2*s,1,8,STEEL_LINER_WALL.get());
            put(2*s,2,8,CentennialContent.MUON_HODOSCOPE_PLANE.get());
            put(2*s,3,8,WAXED_COPPER_GRATE);
            for(int z=5;z<=12;z++)put(3*s,0,z,z%2==0?YELLOW_CONCRETE:FOOT);
        }
        // Reticle behind the inclined three-plane telescope.
        box(-1,4,12,3,1,1,FRAME);
        box(0,1,12,1,3,1,FOOT);
        put(0,4,12,SEA_LANTERN);
        put(0,3,12,CentennialContent.MUON_HODOSCOPE_PLANE.get());
    }

    private void outcrop(){
        clear(-10,10,4,28,1,12);
        for(int z=10;z<=26;z++)for(int x=-8;x<=8;x++){
            double edge=hypot((x+.25*(z-17))/9,(z-18)/9.);
            if(edge>1.08)continue;
            int h=max(1,1+(z-10)/3+(int)(.7*sin(.83*x)+1.2*(1-edge)));
            for(int y=1;y<=h;y++){
                Block stone=y==h&&edge>.76?COARSE_DIRT:y==h&&edge<.6?HistoryContent.OKLO_SANDSTONE_MATRIX.get():
                        y%3==0?TERRACOTTA:y==h-1?BROWN_TERRACOTTA:CUT_SANDSTONE;
                put(x,y,z,stone);
            }
        }
        for(int i=-1;i<=1;i++)mesh("strata",3*i,1,9);
        for(int s:SIDES){
            put(6*s,1,8,WATER_SHIELD_VETO_WALL.get());
            put(6*s,2,8,SEA_LANTERN);
            box(7*s,0,5,1,1,10,CUT_SANDSTONE);
        }
    }

    private void history(){
        // Preserve the historical graphite exhibit. Give the balcony its own access stair.
        for(int s:SIDES){
            box(s*6,1,6,1,8,1,STRIPPED_DARK_OAK_LOG);
            box(s*6,1,13,1,8,1,STRIPPED_DARK_OAK_LOG);
            box(s*6,9,6,1,1,8,SPRUCE_PLANKS);
            box(-6,9,s<0?6:13,13,1,1,DARK_OAK_PLANKS);
        }
        clear(-8,-5,3,13,1,7);
        for(int z=7;z<=13;z++){
            box(-8,3,z,4,1,1,SPRUCE_PLANKS);
            put(-8,4,z,SPRUCE_FENCE);
            if(z%3==1)box(-8,1,z,1,2,1,STRIPPED_SPRUCE_LOG);
            if(z>=8)put(-5,4,z,SPRUCE_FENCE);
        }
        for(int x=-7;x<=-6;x++)for(int y=1;y<=3;y++){
            if(y>1)box(x,1,y+3,1,y-1,1,DARK_OAK_PLANKS);
            put(x,y,y+3,SPRUCE_STAIRS);
            blocks.put(new BlockPos(x,y,y+3),SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING,Direction.SOUTH));
        }
        for(int z:new int[]{6,13})box(-5,1,z,1,8,1,STRIPPED_DARK_OAK_LOG);
        box(-6,8,6,1,1,8,STRIPPED_DARK_OAK_LOG);
        box(-7,0,3,2,1,4,SPRUCE_PLANKS);
        mesh("desk",4,1,4);
    }

    private void scattering(){
        // The moving counter occupies x=4..12 at y=2,z=10. No exhibit enters its travel.
        for(int x:new int[]{-14,-6})box(x,1,12,1,5,1,FRAME);
        mesh("selector",-3,1,5);
        for(int x:new int[]{-12,-9,-6})mesh("guide",x,1,5);
        box(-5,1,5,1,2,1,FRAME);
    }
    private void neutrons(){
        clear(-8,0,7,13,1,6);
        clear(-8,0,5,6,2,2);
        clear(-9,-9,7,13,2,2);
        for(int x:new int[]{-8,0})box(x,1,14,1,4,1,ORANGE_TERRACOTTA);
        clear(-9,-9,10,10,1,6);
        mesh("bowl",-4,1,10);
        for(int s:SIDES){
            box(-4+3*s,1,10,1,2,1,com.nucleolab.precision.PrecisionContent.UCN_MAGNETIC_TRAP_COIL.get());
            put(-4+3*s,3,10,STEEL_LINER_WALL.get());
        }
        mesh("guide",0,1,10);
        mesh("guide",3,1,10);
        box(5,1,9,1,2,2,FRAME);
    }

    private void antimatter(){
        // Two and a half metre detector barrel on the transfer side of the enlarged column.
        clear(-3,-1,6,8,3,12);
        clear(-3,1,6,6,2,2);
        clear(0,1,7,7,2,2);
        mesh("detector",3,1,6);
        box(3,4,6,1,1,3,BRASS);
        box(5,1,6,1,4,1,FOOT);
        box(4,4,6,1,1,1,BRASS);
        for(int y=3;y<=12;y++){
            put(-2,y,8,y==7||y==8?END_ROD:y%2==0?BRASS:WAXED_OXIDIZED_COPPER);
            if(y%3==0)for(int s:SIDES)put(-2+s,y,8,AMETHYST_BLOCK);
        }
    }

    private void interferometer(){
        for(int i=0;i<3;i++){
            int x=i==1?34:-30,z=i==2?74:10;
            clear(x-2,x+2,z-2,z+1,1,4);
            for(int s:SIDES)box(x+s*2,1,z+1,1,4,1,STEEL_LINER_WALL.get());
            for(int s:SIDES)box(x+s*2,1,z-1,1,4,1,FRAME);
            box(x-2,5,z-1,5,1,1,i==0?BRASS:CYAN_CONCRETE);
            if(i==0)mesh("optics",x,1,z);
            else {
                mesh("mirror",x,1,z);
                int side=i==1?1:-1;
                com.nucleolab.machine.FieldMeshes.draw("pendulum",Direction.SOUTH,
                        (p,s)->blocks.putIfAbsent(p.offset(x+side,1,z-1),s));
                for(int u=-2;u<=2;u++)blocks.putIfAbsent(new BlockPos(x+u,5,z+1),
                        (u==0?SEA_LANTERN:WAXED_CUT_COPPER).defaultBlockState());
                for(int a:SIDES)blocks.putIfAbsent(new BlockPos(x+a*2,5,z),POLISHED_DEEPSLATE.defaultBlockState());
            }
            put(x,4,z,SEA_LANTERN);
            if(i!=2)for(int a:SIDES)put(x+a*2,2,z,com.nucleolab.cosmos.CosmosContent.LIGO_VACUUM_BEAM_TUBE.get());
        }
        // A floor trace takes the visitor from the console to the vertex.
        for(int x=-30;x<=-2;x++)put(x,0,7,x%5==0?SEA_LANTERN:CYAN_TERRACOTTA);
    }

    private void cells(){
        clear(0,6,6,11,1,10);
        mesh("microscope",3,1,8);
        box(0,1,9,1,4,1,STEEL_LINER_WALL.get());
        box(0,1,8,1,3,1,DARK_PRISMARINE);
        put(0,4,8,WAXED_EXPOSED_COPPER_BULB);
        box(3,1,9,1,1,3,com.nucleolab.quantumbio.QuantumBioContent.MICROBEAM_CELL_CHAMBER.get());
        box(3,2,11,1,5,1,PRISMARINE_BRICKS);
        box(3,6,8,1,1,3,DARK_PRISMARINE);
        box(3,4,8,1,2,1,LIGHTNING_ROD);
        mesh("desk",6,1,8);
    }
    private void clock(){
        clear(-8,4,6,12,1,7);
        mesh("comb",-3,1,7);
        mesh("optics",1,1,7);
        box(-1,1,7,1,1,1,FOOT);
        for(int x=-7;x<=3;x++){
            if(x%3==0)put(x,1,11,STEEL_LINER_WALL.get());
            put(x,2,11,com.nucleolab.quantumbio.QuantumBioContent.TH229_VUV_CAVITY_WALL.get());
            put(x,3,11,x%3==0?BRASS:TINTED_GLASS);
        }
        box(-7,1,7,1,2,5,BLUE_TERRACOTTA);
        mesh("guide",-5,1,9);
        box(4,1,10,1,3,1,FRAME);
        box(4,3,7,1,1,3,BLUE_STAINED_GLASS);
        box(5,1,6,2,3,1,FOOT);
    }
}
