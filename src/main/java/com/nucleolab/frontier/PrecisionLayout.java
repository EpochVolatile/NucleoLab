package com.nucleolab.frontier;

import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import static net.minecraft.world.level.block.Blocks.*;
import static com.nucleolab.machine.ArcSection.Rim.*;
import static com.nucleolab.quantum.QuantumContent.*;
import static com.nucleolab.quantumbio.QuantumBioContent.*;
import static com.nucleolab.precision.PrecisionContent.*;
import static com.nucleolab.engfrontier.EngFrontierContent.*;
import static com.nucleolab.grand20.Grand20Content.ENRICHED_GE76_CRYOSTAT;

/** The console datum stays fixed. Each room has its own working envelope and beam axis. */
final class PrecisionLayout extends FacilityLayout {
    static HumanScaleLayout.Plan draw(MonumentalKind k,HumanScaleLayout.Plan old) {
        if(k==MonumentalKind.MUON_G2_RING_1TO1)return BeamHalls.storageRing();
        if(k==MonumentalKind.NEP_THRUSTER_BAY_1TO1)return BeamHalls.propulsion();
        var d=new PrecisionLayout();
        switch (k) {
            case PENNING_TRAP_1TO1 -> d.penning();
            case WU_CRYOSTAT_1TO1 -> d.wu();
            case UCN_BOTTLE_1TO1 -> d.bottle();
            case ALPHA_G_TOWER_1TO1 -> d.alpha();
            case RADIOBIOLOGY_LAB_1TO1 -> d.microbeam();
            case TH229_NUCLEAR_CLOCK_1TO1 -> d.clock();
            default -> {
                d.blocks.putAll(old.blocks());
                d.parts.putAll(old.hardware());
                switch(k) {
                    case AMS_FACILITY_1TO1 -> d.wheel();
                    case NEUTRON_SANS_1TO1 -> d.sans();
                    case GAMMA_BUNKER_1TO1 -> d.rail();
                    case LEGEND_GE76_1TO1 -> d.array();
                    case BUBBLE_CHAMBER_1TO1 -> d.stereo();
                    case DIVERTOR_TESTBED_1TO1 -> d.tiles();
                    case MSR_CHEMISTRY_LOOP_1TO1 -> d.salt();
                    default -> {return old;}
                }
            }
        }
        old.hardware().forEach((p,b)->{
            if(b instanceof InstrumentBlock)d.console(p,b,MAGENTA_GLAZED_TERRACOTTA);
        });
        switch(k){
            case PENNING_TRAP_1TO1 -> {
                for(int y:new int[]{1,4,7,9})d.rim(WINDING,1,y,10);
                d.rim(CRYO,1,9,10);
                d.gallery(1,10,6,6,BLUE_CONCRETE,LIGHT_BLUE_STAINED_GLASS);
            }
            case WU_CRYOSTAT_1TO1 -> {
                for(int y:new int[]{3,5,7})d.rim(y==7?CRYO:FLANGE,2,y,9);
                d.gallery(2,9,6,5,RED_TERRACOTTA,WHITE_STAINED_GLASS);
            }
            case UCN_BOTTLE_1TO1 -> {
                d.rim(CRYO,-4,4,10);d.rim(CROWN,-4,2,10);
                d.gallery(-4,10,7,5,ORANGE_TERRACOTTA,GRAY_STAINED_GLASS);
                for(int x:new int[]{5,10})d.transverse(x,3,8,false);
            }
            case ALPHA_G_TOWER_1TO1 -> {
                for(int y:new int[]{2,5,10,14})d.rim(JACKET,-2,y,9);
                d.rim(CRYO,-2,15,9);
                d.gallery(-2,9,6,8,PURPLE_CONCRETE,MAGENTA_STAINED_GLASS);
            }
            case RADIOBIOLOGY_LAB_1TO1 -> {
                d.rim(FLANGE,3,5,9);d.rim(FLANGE,3,8,9);
                d.gallery(3,9,6,6,DARK_PRISMARINE,LIME_STAINED_GLASS);
            }
            case TH229_NUCLEAR_CLOCK_1TO1 -> {
                d.rim(FLANGE,-4,5,9);d.rim(PORT,2,5,9);
                d.gallery(-1,6,8,6,BLUE_TERRACOTTA,BLUE_STAINED_GLASS);
            }
            case AMS_FACILITY_1TO1 -> {
                d.rim(PORT,-15,3,7);
                for(int x:new int[]{-8,-3,2,8})d.transverse(x,3,9,false);
                d.gallery(10,10,7,5,WAXED_CUT_COPPER,ORANGE_STAINED_GLASS);
            }
            case NEUTRON_SANS_1TO1 -> {
                for(int x:new int[]{-11,-6,3,6,10,14})d.transverse(x,3,9,true);
                d.gallery(-10,8,7,6,CYAN_CONCRETE,LIGHT_BLUE_STAINED_GLASS);
            }
            case GAMMA_BUNKER_1TO1 -> {
                d.rim(CROWN,0,6,10);
                d.gallery(0,8,8,7,YELLOW_TERRACOTTA,GRAY_STAINED_GLASS);
            }
            case BUBBLE_CHAMBER_1TO1 -> {
                d.rim(CROWN,0,8,10);d.rim(CROWN,0,2,10);
                d.gallery(0,9,7,6,PRISMARINE_BRICKS,CYAN_STAINED_GLASS);
            }
            case LEGEND_GE76_1TO1 -> {
                d.rim(CROWN,0,9,12);d.rim(CROWN,0,6,12);
                d.gallery(0,12,9,8,POLISHED_DEEPSLATE,LIGHT_BLUE_STAINED_GLASS);
            }
            case DIVERTOR_TESTBED_1TO1 -> {
                d.posts(0,11,3,1,5,QUARTZ_PILLAR);
                d.rim(PORT,0,5,7);d.rim(CRYO,0,6,11);
                d.gallery(0,8,8,7,ORANGE_CONCRETE,GRAY_STAINED_GLASS);
            }
            case MSR_CHEMISTRY_LOOP_1TO1 -> {
                d.posts(-2,10,1,1,3,POLISHED_ANDESITE);
                d.posts(3,10,1,1,4,WAXED_COPPER_BLOCK);
                d.rim(FLANGE,-2,4,10);d.rim(FLANGE,3,5,10);
                d.gallery(0,8,7,7,WAXED_OXIDIZED_COPPER,CYAN_STAINED_GLASS);
            }
            default -> {}
        }
        return d.plan();
    }

    // Open arcs leave a sight line to the active centre.
    private void arc(int x,int y,int z,int r,int gap,Block b) {
        for(int i=-r;i<=r;i++)for(int j=-r;j<=r;j++)
            if(Math.abs(Math.hypot(i,j)-r)<.48 && !(j<0 && Math.abs(i)<=gap))put(x+i,y,z+j,b);
    }
    private void pilot(int x,int y,int z) {put(x,y,z,WAXED_COPPER_BULB);}
    private void meter(int x,int y,int z) {put(x,y,z,WAXED_EXPOSED_COPPER_BULB);}

    private void penning() {
        apron(-9,7,16,BLUE_TERRACOTTA);
        // 7 T cryostat: cutaway winding and three coaxial electrode sections.
        for(int y=1;y<=8;y++) {
            arc(1,y,10,3,y==1||y==8?-1:1,y%3==2?FrontierContent.SOLENOID_CRYOSTAT_RING.get():SMOOTH_QUARTZ);
            arc(1,y,10,2,1,y%2==0?WAXED_CUT_COPPER:LAPIS_BLOCK);
        }
        for(int y=3;y<=6;y++)arc(1,y,10,1,y==4?0:-1,y==4?PENNING_ELECTRODE_RING.get():GOLD_BLOCK);
        box(0,9,10,3,1,1,IRON_BLOCK);
        box(2,9,11,1,2,1,LIGHT_BLUE_STAINED_GLASS);
        box(-8,2,10,9,1,1,TINTED_GLASS);
        for(int x=-8;x<=-2;x+=2) {
            put(x,1,10,DEEPSLATE_TILES);put(x,2,10,x==-8?GLOWSTONE:WAXED_COPPER_GRATE);
        }
        box(4,4,10,3,1,1,GOLD_BLOCK);
        box(6,1,9,1,5,2,BLACK_CONCRETE);
        put(6,3,8,CYAN_STAINED_GLASS);pilot(6,4,8);
        box(-6,1,5,3,1,1,SMOOTH_STONE_SLAB);
    }
    private void wu() {
        apron(-6,8,15,RED_TERRACOTTA);
        // ADR support, paramagnetic salt pill and the two beta counters.
        for(int s: SIDES) {
            box(2+3*s,1,9,1,8,1,IRON_BARS);
            box(2+3*s,1,8,1,1,3,RED_NETHER_BRICKS);
            box(2+s*2,1,8,1,5,1,POLISHED_BLACKSTONE);
            put(2+s*2,4,7,RED_STAINED_GLASS);
        }
        box(-1,8,9,7,1,1,RED_NETHER_BRICKS);
        for(int y=3;y<=7;y++)arc(2,y,9,y>=6?2:1,0,
                y==6?ADIABATIC_CRYOSTAT_WALL.get():y==5?FrontierContent.STEEL_LINER_WALL.get():POLISHED_DIORITE);
        box(2,6,9,1,3,1,CHAIN);put(2,5,9,AMETHYST_BLOCK);
        put(2,4,9,LAPIS_BLOCK);put(2,3,9,BLUE_ICE);
        box(2,1,9,1,2,1,REDSTONE_LAMP);
        box(2,1,6,1,2,1,DEEPSLATE_BRICKS);
        box(2,3,6,1,2,1,LIGHT_BLUE_STAINED_GLASS);
        box(-5,1,10,2,4,2,GRAY_CONCRETE);box(-5,4,10,6,1,1,WAXED_EXPOSED_COPPER);
        pilot(-4,3,9);
    }

    private void bottle() {
        apron(-11,12,17,ORANGE_TERRACOTTA);
        // Asymmetric, open, magnet-lined storage bowl. The beam monitor is on a separate rail.
        for(int x=-8;x<=0;x++)for(int z=7;z<=13;z++) {
            double u=Math.hypot((x+4)/4.3,(z-10)/3.4);
            if(u>1.08)continue;
            int y=u<.45?1:u<.81?2:3;
            put(x,y,z,(x+z)%2==0?UCN_MAGNETIC_TRAP_COIL.get():ORANGE_CONCRETE);
            if(y>1)box(x,1,z,1,y-1,1,POLISHED_BLACKSTONE);
        }
        box(-9,1,10,1,6,1,GRAY_CONCRETE);box(-9,6,10,6,1,1,FrontierContent.STEEL_LINER_WALL.get());
        box(-4,5,10,1,2,1,PISTON);put(-4,4,10,GOLD_BLOCK);
        box(-7,1,5,2,2,1,BLACK_CONCRETE);meter(-6,3,5);pilot(-7,3,5);
        for(int x=3;x<=11;x++) {
            if(x%3==2)put(x,1,8,STONE_BRICKS);
            put(x,2,8,x%3==0?LIME_TERRACOTTA:NEUTRON_SUPERMIRROR_GUIDE.get());
        }
        box(8,3,8,1,2,1,GREEN_STAINED_GLASS);meter(8,5,8);
        box(11,1,7,1,3,1,OBSIDIAN);
        for(int z=3;z<16;z++)put(1,0,z,YELLOW_CONCRETE);
    }

    private void alpha() {
        apron(-8,7,15,PURPLE_CONCRETE);
        // Axial release column. Independent silicon barrels bracket the two mirror coils.
        for(int y=1;y<=14;y++) {
            arc(-2,y,9,2,0,y==4||y==11?FrontierContent.SOLENOID_CRYOSTAT_RING.get():y<4||y>11?PURPLE_STAINED_GLASS:y%3==0?POLISHED_BLACKSTONE:LIGHT_BLUE_STAINED_GLASS);
            arc(-2,y,9,1,0,y%2==0?WAXED_OXIDIZED_COPPER:WAXED_WEATHERED_COPPER);
            put(-2,y,9,y==7||y==8?END_ROD:LIGHT_BLUE_STAINED_GLASS);
        }
        for(int x:new int[]{-5,1}) {
            box(x,1,9,1,14,1,POLISHED_DEEPSLATE);
            box(x,2,9,1,1,3,QUARTZ_BRICKS);
        }
        box(-3,15,9,3,1,1,QUARTZ_PILLAR);
        meter(-2,13,7);meter(-2,2,7);pilot(1,6,8);
        for(int i=0;i<5;i++) {
            put(1+i,4,9,com.nucleolab.cosmos.CosmosContent.ANTIPROTON_DECELERATOR_RING.get());
            put(1+i,7,9,i%2==0?MAGENTA_CONCRETE:END_ROD);
        }
        box(5,1,9,1,7,1,PURPUR_PILLAR);
        put(5,4,8,BLUE_ICE);put(5,7,8,PINK_STAINED_GLASS);
    }

    private void microbeam() {
        apron(-7,9,15,GREEN_TERRACOTTA);
        box(-5,1,12,11,1,1,PRISMARINE_BRICKS);
        box(-5,2,12,8,1,1,OXIDIZED_COPPER);
        for(int y=1;y<=10;y++) {
            put(3,y,11,y%3==0?SEA_LANTERN:PRISMARINE_BRICKS);
            if(y>=6)put(3,y,9,y%2==0?DARK_PRISMARINE:LIGHT_GRAY_CONCRETE);
        }
        box(3,10,9,1,1,3,DARK_PRISMARINE);
        put(3,5,9,LIGHTNING_ROD);
        box(0,3,7,7,1,5,FrontierContent.STEEL_LINER_WALL.get());
        for(int x:new int[]{0,6})box(x,1,8,1,2,2,QUARTZ_PILLAR);
        for(int x=2;x<=4;x++)for(int z=8;z<=10;z++)
            put(x,4,z,x==3&&z==9?MICROBEAM_CELL_CHAMBER.get():LIME_STAINED_GLASS);
        put(3,3,9,GLASS);put(3,2,9,TINTED_GLASS);box(3,1,6,1,1,4,BLACK_CONCRETE);
        put(3,2,6,END_ROD);meter(0,4,8);pilot(6,4,8);
        box(-5,1,6,3,3,1,WHITE_TERRACOTTA);box(-5,2,5,3,2,1,BLACK_STAINED_GLASS);
    }
    private void clock() {
        apron(-10,9,14,LIGHT_BLUE_CONCRETE);
        for(int x:new int[]{-7,-1,6})for(int z:new int[]{7,11}) {
            put(x,1,z,CHISELED_POLISHED_BLACKSTONE);
            put(x,2,z,FrontierContent.STEEL_LINER_WALL.get());
        }
        box(-8,3,6,16,1,7,POLISHED_ANDESITE);
        for(int z:new int[]{7,11})for(int x=-7;x<=6;x++)
            put(x,4,z,x==-7||x==6?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
        for(int z=8;z<=10;z++){put(-7,4,z,WAXED_WEATHERED_COPPER);put(6,4,z,LIGHT_BLUE_STAINED_GLASS);}
        for(int x=-6;x<=-2;x++)box(x,4,10,1,1+x%2+1,1,x%2==0?PURPLE_STAINED_GLASS:END_ROD);
        box(0,4,10,5,1,3,TH229_VUV_CAVITY_WALL.get());
        box(1,5,11,3,1,1,TINTED_GLASS);
        put(0,4,7,GOLD_BLOCK);put(0,5,7,AMETHYST_BLOCK);
        box(5,4,6,2,2,1,OBSIDIAN);meter(5,5,6);pilot(6,5,6);
        box(-9,1,7,1,5,3,GRAY_TERRACOTTA);box(-9,3,6,1,2,1,CYAN_STAINED_GLASS);
    }

    private void wheel() {
        // Eight indexed positions immediately in front of the source housing.
        box(-16,1,8,3,1,1,POLISHED_BLACKSTONE);
        for(int i=0;i<8;i++)meter(-15+ExperimentStation.DX[i],3+ExperimentStation.DY[i],8);
        put(-15,3,8,CHISELED_COPPER);
        box(-15,3,9,1,1,2,IRON_BLOCK);
        box(-12,1,8,1,4,1,BLUE_TERRACOTTA);
        put(-12,3,7,TINTED_GLASS);
    }
    private void sans() {
        // Cut the existing downstream cylinder open along the near side. The sliding
        // detector is validated at its live position, not at the shipping position.
        for(int x=3;x<=15;x++) {
            for(int y=1;y<=4;y++)for(int z=8;z<=10;z++) {
                var p=new BlockPos(x,y,z);
                blocks.remove(p);parts.remove(p);
            }
            put(x,1,10,x%4==0?YELLOW_CONCRETE:POLISHED_DEEPSLATE);
            put(x,3,11,x%4==0?CYAN_CONCRETE:LIGHT_BLUE_STAINED_GLASS);
        }
        for(int x:new int[]{4,8,12})meter(x,1,9);
        put(0,2,10,AMETHYST_BLOCK);pilot(13,2,7);
        ExperimentStation.carriage(4).forEach((p,b)->blocks.put(p,b.defaultBlockState()));
    }
    private void rail() {
        // Viewing panel in the outer return. Leave the inner labyrinth intact.
        for(int x=0;x<=4;x++)for(int y=2;y<=4;y++)put(x,y,5,com.nucleolab.radiation.RadiationContent.LEAD_GLASS.get());
        posts(0,10,4,3,5,POLISHED_ANDESITE);
        box(-6,5,6,9,1,1,POLISHED_BLACKSTONE);
        box(-6,1,6,1,4,1,IRON_BLOCK);
        box(2,5,7,1,1,5,POLISHED_BLACKSTONE);
        for(int x=-5;x<=2;x++)meter(x,5,6);
        for(int z=7;z<=11;z++)meter(2,5,z);
        for(int x:new int[]{-5,2}) {
            int z=x<0?6:11;
            box(x,3,z,1,2,1,CHAIN);box(x,2,z,1,1,1,WAXED_COPPER_GRATE);meter(x,1,z);
        }
    }
    private void stereo() {
        posts(0,10,4,3,7,IRON_BLOCK);
        // The vessel retains its rear mass. A cut front exposes the expansion chamber.
        for(int y=2;y<=6;y++)for(int z=8;z<=11;z++)for(int x=-2;x<=2;x++){
            var key=new BlockPos(x,y,z);
            if(y==6&&x==0&&z==10)continue;
            if(z==8||Math.abs(x)==2)put(x,y,z,LIGHT_BLUE_STAINED_GLASS);
            else {blocks.remove(key);parts.remove(key);}
        }
        for(int s:SIDES) {
            box(5*s,1,4,1,5,1,DEEPSLATE_BRICKS);
            box(5*s,5,4,1,2,2,BLACK_CONCRETE);
            put(5*s,5,6,TINTED_GLASS);meter(5*s,6,5);
            blocks.put(new BlockPos(5*s,5,3),com.nucleolab.fusionlab.FusionLabContent.LASER_BEAMLINE_PORT.get().defaultBlockState());
            blocks.put(new BlockPos(5*s,6,3),com.nucleolab.collider.ColliderContent.DETECTOR.get().defaultBlockState());
        }
        box(-2,8,8,5,1,1,POLISHED_ANDESITE);
        put(0,9,8,IRON_BLOCK);put(0,10,8,PISTON);meter(0,9,7);
        rim(FLANGE,0,7,10);
        box(-3,1,2,1,4,1,IRON_BLOCK);
        for(int i=0;i<4;i++)meter(-3,2+i,1);
    }
    private void tiles() {
        for(int i=-1;i<=1;i++) {
            box(i*4-1,2,9,3,1,1,TUNGSTEN_MONOBLOCK_TILE.get());
            box(i*4,3,11,1,2,1,WAXED_EXPOSED_COPPER);
            meter(i*4,2,8);
        }
        box(5,1,5,2,1,2,POLISHED_BLACKSTONE);put(5,2,5,TUNGSTEN_MONOBLOCK_TILE.get());
    }
    private void salt() {
        for(int s:SIDES) {
            box(s*5,1,6,1,s<0?4:6,1,HASTELLOY_SALT_VESSEL.get());
            box(s*5,3,7,1,1,4,s<0?WAXED_CUT_COPPER:OXIDIZED_COPPER);
            box(s<0?-5:2,3,10,4,1,1,WAXED_COPPER_GRATE);
            put(s*5,2,5,s<0?YELLOW_STAINED_GLASS:CYAN_STAINED_GLASS);meter(s*5,3,5);
        }
        box(0,1,6,1,2,1,TINTED_GLASS);
    }
    private void array() {
        // Split front window exposes four segmented Ge strings behind the active veto.
        for(int y=2;y<=7;y++) {
            for(int z=4;z<=13;z++)for(int x=-3;x<=3;x++){
                var p=new BlockPos(x,y,z);
                if(parts.get(p)==WAXED_COPPER_BULB)continue;
                blocks.remove(p);parts.remove(p);
            }
            for(int x:new int[]{-4,4})put(x,y,9,y%2==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
        }
        box(-4,8,10,9,1,1,ENRICHED_GE76_CRYOSTAT.get());
        for(int x:new int[]{-3,-1,1,3}) {
            put(x,7,10,CHAIN);
            for(int y=3;y<=6;y++)put(x,y,10,y%2==0?GOLD_BLOCK:RAW_GOLD_BLOCK);
            // Slot at y=2 is a removable channel connector, not a required structural member.
            blocks.put(new BlockPos(x,2,10),WAXED_COPPER_GRATE.defaultBlockState());
            meter(x,8,9);
        }
        box(-3,1,6,7,1,1,BLUE_ICE);put(4,3,8,ENRICHED_GE76_CRYOSTAT.get());
        box(-6,1,6,3,1,1,IRON_BLOCK);put(-6,2,6,RAW_GOLD_BLOCK);
    }
}
