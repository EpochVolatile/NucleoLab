package com.nucleolab.frontier;

import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static net.minecraft.world.level.block.Blocks.*;
import com.nucleolab.machine.BeamSections;

/** The compact exhibits reuse the old control addresses, including the museum's three bays.
 * Original drawings remain available for the notebook, old saves and large hall templates. */
public final class ClassroomLayout {
    private static final Map<MonumentalKind,MonumentalLayout.Plan> PLANS=new ConcurrentHashMap<>();
    public static boolean revised(MonumentalKind k) {
        return switch(k) {
            case UCN_BOTTLE_1TO1,MUOGRAPHY_TELESCOPE_1TO1,CP1_PILE_1TO1,FUEL_CASCADE_1TO1,GAMMA_BUNKER_1TO1,METROLOGY_HALL_1TO1,
                    MSR_CHEMISTRY_LOOP_1TO1,NEUTRON_SANS_1TO1,POUND_REBKA_TOWER_1TO1,TRITIUM_TOWER_1TO1,
                    JUNO_SPHERE_1TO1,SUPER_K_TANK_1TO1,ONION_COLLIDER_1TO1,LINAC_RING_1TO1,SSRF_UNDULATOR_1TO1,ADS_CORE_1TO1,CSNS_SPALLATION_1TO1,
                    AMS_FACILITY_1TO1,MUON_G2_RING_1TO1,CONTAINMENT_DOME_1TO1,ALPHA_G_TOWER_1TO1,LIGO_KILONOVA_1TO1,BUBBLE_CHAMBER_1TO1,PENNING_TRAP_1TO1,WU_CRYOSTAT_1TO1,MMRTG_CHAMBER_1TO1,
                    OKLO_REACTOR_1TO1,SOLAR_CORE_1TO1,MEDICAL_CYCLOTRON_1TO1,DIVERTOR_TESTBED_1TO1,
                    LEGEND_GE76_1TO1,NEP_THRUSTER_BAY_1TO1,SPI_MITIGATOR_1TO1,MRI_3T_SUITE_1TO1,PET_CT_SUITE_1TO1,
                    RADIOBIOLOGY_LAB_1TO1,TH229_NUCLEAR_CLOCK_1TO1,HEAVY_WATER_TOWER_1TO1,
                    ANEUTRONIC_FRC_1TO1,NUCLEAR_DESALINATION_1TO1 -> true;
            default -> false;
        };
    }

    public static MonumentalLayout.Plan of(MonumentalKind k) {
        if(k==MonumentalKind.NTR_ROCKET_STAND_1TO1)
            return PLANS.computeIfAbsent(k,key->PowerExhibits.stand(MonumentalLayout.of(key)));
        if(!revised(k))return MonumentalLayout.of(k);
        return PLANS.computeIfAbsent(k,key->key==MonumentalKind.CONTAINMENT_DOME_1TO1?
                ContainmentWalk.classroom(MonumentalLayout.of(key)):new ClassroomLayout(key).draw(separate(key)));
    }

    /** A comparison piece can be lifted out of a bench without changing the old interlock. */
    public static MonumentalLayout.Plan exhibit(MonumentalKind k) {
        var original=of(k);
        String reference=com.nucleolab.machine.ScaleReference.instrument(k);
        if(reference==null || k==MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1 || k==MonumentalKind.UCN_BOTTLE_1TO1)
            return original;
        var drawing=new LinkedHashMap<>(original.blocks());
        int x=k==MonumentalKind.WU_CRYOSTAT_1TO1 || k==MonumentalKind.TH229_NUCLEAR_CLOCK_1TO1?2:-2;
        int d=k==MonumentalKind.WU_CRYOSTAT_1TO1 || k==MonumentalKind.PENNING_TRAP_1TO1?-2:-3;
        // Local X has yet to rotate. All seven comparisons fit in a single block in plan.
        FieldMeshes.draw("metric"+reference,Direction.SOUTH,(p,state)->{
            var pos=p.offset(x,1,original.centerZ()+d);
            if(drawing.putIfAbsent(pos,state)!=null)throw new IllegalStateException("Obstructed "+k+" at "+pos);
        });
        return new MonumentalLayout.Plan(Collections.unmodifiableMap(drawing),original.centerZ());
    }

    public static boolean separate(MonumentalKind k){
        return switch(k){
            case GAMMA_BUNKER_1TO1,SUPER_K_TANK_1TO1,SOLAR_CORE_1TO1,LEGEND_GE76_1TO1,SPI_MITIGATOR_1TO1,ANEUTRONIC_FRC_1TO1,DIVERTOR_TESTBED_1TO1,
                    MEDICAL_CYCLOTRON_1TO1,LIGO_KILONOVA_1TO1,
                    MMRTG_CHAMBER_1TO1,NEP_THRUSTER_BAY_1TO1,HEAVY_WATER_TOWER_1TO1,NUCLEAR_DESALINATION_1TO1 -> true;
            default -> false;
        };
    }

    static MonumentalLayout.Plan firstEdition(MonumentalKind k) {
        // The old Nobel campus centered its tank two blocks behind the standalone model.
        if(k==MonumentalKind.SUPER_K_TANK_1TO1 || k==MonumentalKind.GAMMA_BUNKER_1TO1)return MonumentalLayout.campus(k);
        return new ClassroomLayout(k).draw(false);
    }

    private final Map<BlockPos,BlockState> cells=new LinkedHashMap<>();
    private final MonumentalKind kind;
    private final int z;
    private final Block[] material=new Block[6];

    private ClassroomLayout(MonumentalKind k){
        kind=k;
        var old=MonumentalLayout.of(k);
        z=k==MonumentalKind.PET_CT_SUITE_1TO1?6:old.centerZ();
        old.blocks().forEach((p,s)->{
            if(p.getY()==0 || s.hasBlockEntity())cells.put(p,s);
            if(s.hasBlockEntity())cells.put(p.below(),LIME_GLAZED_TERRACOTTA.defaultBlockState());
            int bit=MonumentalScanner.matchBit(k,s.getBlock());
            if(bit>=0 && material[bit]==null)material[bit]=s.getBlock();
        });
    }

    private void put(int x,int y,int d,Block b){
        var p=new BlockPos(x,y,z+d);
        if(cells.putIfAbsent(p,b.defaultBlockState())!=null)
            throw new IllegalStateException(kind+" overlapping frame "+p);
    }

    private void mesh(String key,int x,int y,int d){
        FieldMeshes.draw(key,Direction.SOUTH,(p,s)->{
            var at=p.offset(x,y,z+d);
            if(cells.putIfAbsent(at,s)!=null)throw new IllegalStateException(kind+" obstructed "+key+" at "+at);
        });
    }

    private void leg(int x,int d,int h,Block b){
        for(int y=1;y<=h;y++)put(x,y,d,b);
    }
    private void span(int w,int y,int d,Block b){
        for(int x=-w;x<=w;x++)put(x,y,d,b);
    }
    private void jambs(int x,int d,int h,Block b){
        leg(-x,d,h,b);
        leg(x,d,h,b);
    }

    private MonumentalLayout.Plan draw(boolean separate){
        if(separate)cells.replaceAll((p,s)->s.is(LIME_GLAZED_TERRACOTTA)?YELLOW_GLAZED_TERRACOTTA.defaultBlockState():s);
        var main=material[0];
        var shell=material[1];
        switch(kind){
            case CP1_PILE_1TO1 -> {
                for(int h=1;h<=5;h++){
                    double shoulder=switch(h){case 1,5->2.25;case 2,4->2.82;default->3.12;};
                    for(int x=-3;x<=3;x++)for(int d=-3;d<=3;d++){
                        if(Math.hypot(x,d)>shoulder)continue;
                        put(x,h,d,h==1&&Math.abs(x)<=1&&d==0?shell:main);
                    }
                }
                for(int side:new int[]{-1,1}){
                    for(int d:new int[]{-2,2})leg(side*4,d,6,STRIPPED_SPRUCE_LOG);
                    for(int d=-1;d<=1;d++)put(side*4,6,d,DARK_OAK_PLANKS);
                    mesh("staggshoe",side*3,1,-3);
                }
                for(int d:new int[]{-2,2})span(3,6,d,SPRUCE_PLANKS);
                mesh("staggdial",-5,1,-2);
            }
            case FUEL_CASCADE_1TO1 -> {
                // A tutorial slice through a recessed aisle, mezzanine and travelling bridge.
                for(int x:new int[]{-6,-3,3,6}){
                    leg(x,3,Math.abs(x)==3?5:6,x<0?main:shell);
                    for(int d=-1;d<=2;d++)put(x,1,d,x<0?main:shell);
                }
                for(int d=-2;d<=2;d++)for(int x=2;x<=6;x++)put(x,2,d,POLISHED_ANDESITE);
                for(int d=-2;d<=2;d++)put(1,2,d,POLISHED_ANDESITE);
                for(int x=3;x<=6;x++)put(x,3,-2,YELLOW_CONCRETE);
                for(int x=-6;x<=-2;x++)put(x,2,-1,LIGHT_BLUE_STAINED_GLASS);
                span(5,6,3,YELLOW_CONCRETE);
                for(int d=0;d<=2;d++)put(0,6,d,GRAY_CONCRETE);
                for(int y=4;y<=5;y++)put(0,y,0,CHAIN);
                put(0,1,0,POLISHED_DEEPSLATE);
                mesh("parcel",0,2,0);
                // Preserve the front rotor position and its fault address from the original exhibit.
                leg(-5,-3,5,main);
                leg(5,-3,3,shell);
                put(-5,6,-3,WAXED_CUT_COPPER);
                put(5,4,-3,SEA_LANTERN);
                put(5,5,-3,POLISHED_DEEPSLATE);
                put(5,6,-3,WAXED_CUT_COPPER);
                // Twin travelling rails bear on the existing rear frame.
                for(int side:new int[]{-5,5})for(int d=-2;d<=2;d++)
                    put(side,6,d,d==0?YELLOW_CONCRETE:POLISHED_DEEPSLATE);
                for(int x=-4;x<=4;x++)if(x!=0)
                    put(x,6,0,Math.abs(x)==4?BLACK_CONCRETE:YELLOW_CONCRETE);
                for(int x:new int[]{-1,1})put(x,5,0,WAXED_CUT_COPPER);
                for(int x=-5;x<=-4;x++)put(x,4,3,SEA_LANTERN);
                for(int x=3;x<=6;x++)put(x,3,2,x==6?SEA_LANTERN:IRON_BARS);
                mesh("crank",-4,1,-3);
                for(int x:new int[]{1,2})for(int h=1;h<=2;h++){
                    BlockPos p=new BlockPos(x,h,z+h-5);
                    cells.put(p,SMOOTH_QUARTZ_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING,Direction.SOUTH));
                }
            }
            case GAMMA_BUNKER_1TO1 -> {
                // Folded entrance viewed from above. Leave a two-block-high passage around both corners.
                for(int h=1;h<=4;h++){
                    for(int x=-5;x<=5;x++)put(x,h,5,main);
                    for(int d=-2;d<=4;d++)for(int side:new int[]{-5,5})put(side,h,d,main);
                    for(int x=-2;x<=4;x++)put(x,h,-2,h==2&&x>=0&&x<=2?
                            com.nucleolab.radiation.RadiationContent.LEAD_GLASS.get():main);
                    for(int d=-1;d<=2;d++)put(-2,h,d,main);
                    for(int x=-4;x<=0;x++)put(x,h,-4,
                            x==-4||x==0?POLISHED_DEEPSLATE:h==3?YELLOW_CONCRETE:main);
                }
                // A suspended return rail follows the inner dogleg. Two clear blocks below it.
                for(int x=-3;x<=3;x++)put(x,4,3,x==3?WAXED_CUT_COPPER:YELLOW_CONCRETE);
                for(int d=-2;d<=2;d++)put(-3,4,d,(d&1)==0?BLACK_CONCRETE:YELLOW_CONCRETE);
                put(2,3,3,CHAIN);
                for(int x=1;x<=3;x++)leg(x,3,2,shell);
                for(int x=-4;x<=4;x++)put(x,5,5,x%3==0?BLACK_CONCRETE:YELLOW_CONCRETE);
                for(int x=-4;x<=0;x++)put(x,4,-5,x==-4||x==0?SEA_LANTERN:WAXED_CUT_COPPER_SLAB);
                for(int x=1;x<=4;x++){
                    put(x,4,-3,WAXED_CUT_COPPER);
                    put(x,4,-4,x==1||x==4?SEA_LANTERN:WAXED_CUT_COPPER_SLAB);
                    put(x,5,-2,x%2==0?GRAY_CONCRETE:LIGHT_GRAY_CONCRETE);
                }
                for(int x:new int[]{-5,5})for(int d:new int[]{0,4})put(x,5,d,SEA_LANTERN);
                for(int d=0;d<=4;d++)for(int side:new int[]{-5,5})
                    cells.put(new BlockPos(side,3,z+d),((d&1)==0?WAXED_CUT_COPPER:POLISHED_DEEPSLATE).defaultBlockState());
                put(4,1,-4,POLISHED_DEEPSLATE);
                put(4,2,-4,WAXED_CUT_COPPER);
                put(4,3,-4,GRAY_CONCRETE);
                mesh("parcel",2,1,-4);
                mesh("parcelframe",1,1,-4);
                mesh("viewdesk",3,1,-4);
                for(int d=-3;d<=3;d++)cells.put(new BlockPos(-3,0,z+d),YELLOW_TERRACOTTA.defaultBlockState());
                for(int x=-2;x<=0;x++)cells.put(new BlockPos(x,0,z+3),YELLOW_TERRACOTTA.defaultBlockState());
            }
            case METROLOGY_HALL_1TO1 -> {
                // Retain both satellite instruments and open the front wall to expose the moving head.
                MonumentalLayout.of(kind).blocks().forEach((p,s)->{
                    int x=Math.abs(p.getX()), d=p.getZ();
                    if(p.getY()<=0||s.hasBlockEntity()||p.equals(new BlockPos(0,2,z)))return;
                    if(d<=4 || p.getY()>=5&&x<6||x<=1&&d>=10&&p.getY()>=3)return;
                    cells.put(p,s);
                });
                SurveyHalls.rail(cells);
                for(int side:new int[]{-1,1}){
                    for(int d=10;d<=13;d++){
                        cells.put(new BlockPos(side*2,2,d),POLISHED_ANDESITE.defaultBlockState());
                        if(d==10||d==13)cells.put(new BlockPos(side*2,1,d),POLISHED_DEEPSLATE.defaultBlockState());
                    }
                }
            }
            case MSR_CHEMISTRY_LOOP_1TO1 -> {
                mesh("saltpot",-2,1,0);
                mesh("saltcolumn",2,1,0);
                for(int h=1;h<=3;h++)for(int d=2;d<=3;d++)span(3,h,d,h==1?shell:main);
                for(int x=-3;x<=3;x++)put(x,4,2,WAXED_CUT_COPPER);
                mesh("saltread",0,1,-2);
                mesh("sampleview",-3,1,-3);
                mesh("viewdesk",3,1,-3);
            }
            case NEUTRON_SANS_1TO1 -> {
                for(int x=-4;x<=4;x++){
                    put(x,1,0,shell);
                    put(x,2,0,x==0?AMETHYST_BLOCK:main);
                    put(x,1,1,main);
                    put(x,2,1,x<0?main:shell);
                }
                for(int x=-4;x<=-1;x++)mesh("rule",x,1,-1);
                mesh("sanssample",0,1,-2);
                for(int i=1;i<=3;i++)mesh("dock"+(4*i),i,1,-1);
                mesh("sandisc",3,2,-1);
                mesh("sanguard",-3,2,-1);
            }
            case POUND_REBKA_TOWER_1TO1 -> {
                for(int h=1;h<=19;h++){
                    for(int side:new int[]{-1,1}){
                        put(side*2,h,1,main);
                        put(side*2,h,-1,h%4==1?RED_CONCRETE:shell);
                    }
                    if(h%4==1)for(int d=-1;d<=1;d++)put(d,h,1,RED_CONCRETE);
                    if(h>=3&&h<=17)put(0,h,0,h%5==0?SEA_LANTERN:LIGHT_BLUE_STAINED_GLASS);
                }
                mesh("redcounter",0,1,0);
                mesh("reddriver",0,18,0);
                mesh("redlow",1,1,-1);
                mesh("redhigh",1,19,-1);
            }
            case TRITIUM_TOWER_1TO1 -> {
                mesh("jacket",0,1,0);
                for(int side:new int[]{-1,1}){
                    leg(2*side,1,8,main);
                    for(int h=1;h<=8;h++)put(2*side,h,2,shell);
                    leg(3*side,2,7,main);
                }
                for(int h:new int[]{1,4,7})span(1,h,2,shell);
                span(1,8,1,CYAN_CONCRETE);
                mesh("cryoport",3,1,-2);
                mesh("dialstand",-3,1,-2);
            }
            case JUNO_SPHERE_1TO1 -> {
                for(int x=-5;x<=5;x++)for(int h=-5;h<=5;h++)for(int d=-5;d<=5;d++){
                    if(d<0&&Math.abs(x)<=2&&h<=3||x>=3&&Math.abs(h)<=2&&d<2)continue;
                    double r=Math.sqrt(x*x+h*h+d*d);
                    if(r>=3.14&&r<3.91){
                        if(h==0||x==0||d==0||Math.abs(h)==3)put(x,h+6,d,main);
                        else if(d>=0)put(x,h+6,d,LIGHT_BLUE_STAINED_GLASS);
                    }
                    if(r<4.44||r>5.28)continue;
                    if(h%3==0||x==0||d==0)put(x,h+6,d,shell);
                    else cells.put(new BlockPos(x,h+6,z+d),FieldMeshes.eye(0,x,h,d));
                }
                for(int d:new int[]{-2,2}){
                    jambs(4,d,1,POLISHED_DEEPSLATE);
                    for(int x:new int[]{-4,4})
                        cells.putIfAbsent(new BlockPos(x,2,z+d),IRON_BLOCK.defaultBlockState());
                }
            }
            case SUPER_K_TANK_1TO1 -> {
                for(int x=-6;x<=6;x++)for(int d=-6;d<=6;d++){
                    double r=Math.hypot(x,d);
                    if(d<0&&Math.abs(x)<=3)continue;
                    if(r<4.1){
                        cells.put(new BlockPos(x,12,z+d),FieldMeshes.eye(1,0,1,0));
                        put(x,13,d,Math.abs(x)%4==0?IRON_BLOCK:shell);
                    }else if(r<5.22){
                        for(int y=1;y<=12;y++)
                            if(y%4==0||x==0||d==0)put(x,y,d,main);
                            else cells.put(new BlockPos(x,y,z+d),FieldMeshes.eye(1,x,0,d));
                    }else if(r<=6.4){
                        for(int y=1;y<=13;y++)put(x,y,d,y%4==0?POLISHED_ANDESITE:shell);
                    }
                }
                // Lintel over the opening makes the direction of the upper tubes visible.
                for(int x=-3;x<=3;x++){
                    put(x,13,-4,IRON_BLOCK);
                    cells.put(new BlockPos(x,12,z-4),FieldMeshes.eye(1,0,1,0));
                }
            }
            case ONION_COLLIDER_1TO1 -> {
                mesh("layerwheel",0,1,0);
                for(int d:new int[]{-3,0,3}){
                    jambs(6,d,7,POLISHED_DEEPSLATE);
                    jambRow(8,6,d,WAXED_CUT_COPPER);
                    for(int x:new int[]{-5,5})for(int h=1;h<=5;h++)
                        cells.putIfAbsent(new BlockPos(x,h,z+d),IRON_BLOCK.defaultBlockState());
                }
                for(int s:new int[]{-1,1})for(int i=0;i<6;i++){
                    put(s*(i+1),6,5,material[i]);
                    put(s*(i+1),5,5,WAXED_COPPER_GRATE);
                }
                jambs(6,5,4,IRON_BLOCK);
            }
            case ADS_CORE_1TO1 -> {
                mesh("adsmodel",0,1,7);
                for(int s:new int[]{-1,1}){
                    leg(s*3,8,6,shell);
                    for(int d=4;d<=7;d++)put(3*s,1,d,main);
                    for(int y=2;y<=4;y++)put(3*s,y,7,shell);
                    put(3*s,6,7,main);
                    put(2*s,7,7,main);
                }
                for(int d=4;d<=6;d++)mesh("transport"+(d==5?2:3),-3,2,d);
                for(int s:new int[]{-1,1}){
                    put(s*3,7,8,main);
                    put(s*2,7,8,main);
                }
                span(3,7,9,main);
            }
            case AMS_FACILITY_1TO1 -> {
                mesh("amsmodel",0,1,1);
                mesh("scan11",-4,1,1);
                mesh("beamport",4,1,-1);
                for(int i=-3;i<=3;i++)for(int y=1;y<=2;y++)put(i,y,3,shell);
                for(int s:new int[]{-1,1}){
                    leg(4*s,2,3,main);
                    leg(4*s,0,2,main);
                    put(4*s,3,1,main);
                    put(3*s,3,3,main);
                }
            }
            case CSNS_SPALLATION_1TO1 -> {
                mesh("spallmodel",0,1,0);
                for(int s:new int[]{-1,1}){
                    leg(s*3,0,3,main);
                    for(int i=0;i<4;i++)put(s*(4+i),1,0,shell);
                    for(int d=3;d<=5;d++){
                        put(s*d,1,d,material[2]);
                        put(s*d,2,d,shell);
                        if(d<5)put(s*(d+1),2,d,main);
                    }
                    mesh(s<0?"scan7":"scan11",6*s,1,5);
                }
                for(int d=3;d<=5;d++)mesh("transport1",0,1,d);
                mesh("scan10",0,1,6);
                for(int d=-5;d<=-1;d++)mesh(d==-1?"transport5":"transport2",5,1,d);
            }
            case LINAC_RING_1TO1, SSRF_UNDULATOR_1TO1 -> {
                // Retain the bridge, narrow FODO lattice and both existing console locations.
                MonumentalLayout.of(kind).blocks().forEach(cells::putIfAbsent);
                if(kind==MonumentalKind.LINAC_RING_1TO1){
                    mesh("sextant",0,1,3);
                    for(int x=-4;x<=4;x++){
                        // The front aisle at z=3 is exactly one block deep. Put the
                        // wide flanges on the rear straight and keep the SRF feed in front.
                        for(int d=6;d<=8;d++)for(int y=1;y<=3;y++)
                            cells.remove(new BlockPos(x,y,z+d));
                        mesh(x%4==0?"cold2":"cold1",x,1,7);
                    }
                }else{
                    mesh("heps3",3,1,2);
                    mesh("scan5",4,1,0);
                    for(int i=-3;i<=3;i++){
                        for(int d=6;d<=8;d++)for(int y=1;y<4;y++)cells.remove(new BlockPos(i,y,z+d));
                        mesh("insertion",i,1,7);
                    }
                }
            }
            case MUON_G2_RING_1TO1 -> {
                mesh("g2model",0,1,1);
                for(int d=-3;d<=4;d++){
                    put(-5,1,d,main);
                    put(-5,2,d,shell);
                }
                for(int d=-3;d<=4;d++){
                    put(5,1,d,main);
                    put(5,2,d,shell);
                }
                mesh("beamport",-3,1,-3);
            }
            case MUOGRAPHY_TELESCOPE_1TO1 -> {
                mesh("metrictracker",0,1,0);
                // Readout rails frame a clear optical axis. Brass notches are survey stations.
                for(int side:new int[]{-1,1}){
                    for(int d=-2;d<=2;d++){
                        put(2*side,1,d,shell);
                        put(2*side,2,d,d%2==0?main:WAXED_COPPER_GRATE);
                    }
                    for(int d=-2;d<=2;d++)put(3*side,1,d,d%2==0?WAXED_CUT_COPPER:main);
                    put(2*side,3,2,main);
                    put(2*side,4,2,shell);
                }
                for(int x=-1;x<=1;x++)put(x,4,2,x==0?SEA_LANTERN:WAXED_COPPER_GRATE);
            }
            case UCN_BOTTLE_1TO1 -> {
                mesh("metricbasin",0,1,0);
                // U-shaped cryostat, deliberately open at the front for a view over the rim.
                for(int side:new int[]{-1,1}){
                    for(int d=-1;d<=2;d++){
                        put(2*side,1,d,main);
                        put(3*side,1,d,shell);
                        if(d>=1)put(3*side,2,d,main);
                    }
                    for(int h=2;h<=4;h++)put(2*side,h,2,h==3?main:shell);
                }
                for(int x=-2;x<=2;x++){
                    put(x,1,3,shell);
                    put(x,2,3,x%2==0?main:WAXED_CUT_COPPER);
                    if(Math.abs(x)<2)put(x,4,2,main);
                }
                mesh("exguide",0,3,3);
            }
            case BUBBLE_CHAMBER_1TO1 -> {
                mesh("exvessel",0,1,0);
                mesh("excamera",-2,5,-2);
                mesh("excamera",2,5,-2);
                jambs(3,-2,4,main);
                jambRow(4,2,-2,shell);
                for(int d=-1;d<=1;d++)jambs(3,d,4,shell);
                span(2,5,0,shell);
                jambRow(5,3,0,main);
            }
            case PENNING_TRAP_1TO1 -> {
                mesh("extrap",0,1,0);
                for(int y=1;y<=4;y++){
                    jambRow(y,2,2,y%2==0?main:shell);
                    if(y<=3)jambRow(y,2,1,shell);
                }
                span(2,5,2,main);
                span(2,6,2,IRON_BLOCK);
            }
            case WU_CRYOSTAT_1TO1 -> {
                mesh("exdewar",0,1,0);
                mesh("cneck",0,4,0);
                jambs(2,0,5,shell);
                jambs(2,1,4,main);
                span(2,6,0,main);
                span(2,1,2,main);
                span(2,2,2,shell);
            }
            case MMRTG_CHAMBER_1TO1 -> {
                if(separate){
                    mesh("dewarchamber",0,1,1);
                    for(int s:new int[]{-1,1}){
                        leg(s*3,1,4,shell);
                        put(s*2,4,1,main);
                        for(int i=-2;i<=0;i++)put(2*s,1,i,main);
                    }
                }else mesh("ctvac",0,1,1);
                mesh("exgenerator",0,1,-2);
                for(int d=0;d<=2;d++)jambs(4,d,3,main);
                span(3,1,4,shell);
                span(3,2,4,shell);
            }
            case OKLO_REACTOR_1TO1 -> {
                // Keep the original spring, a closed curb and an inclined stratigraphic section.
                put(0,1,0,WATER);
                for(int d=-1;d<=1;d++)for(int x=-1;x<=1;x++)
                    if(d!=0||x!=0)put(x,1,d,shell);
                for(int x=-4;x<=4;x++){
                    int h=2+(x+4)/3;
                    for(int d=2;d<=4;d++){
                        leg(x,d,h+d-3,main);
                        put(x,h+d-2,d,DEEPSLATE_TILES);
                    }
                }
                mesh("exstrata",3,1,-2);
            }
            case ALPHA_G_TOWER_1TO1 -> {
                mesh("antitrap",0,1,0);
                jambs(2,1,6,shell);
                span(1,6,1,main);
                jambs(2,2,3,main);
                for(int x=-1;x<=1;x++)put(x,2,2,main);
            }
            case LIGO_KILONOVA_1TO1 -> {
                mesh("shortarms",0,1,0);
                if(separate){
                    mesh("pendulum",4,1,1);
                    mesh("scan4",-1,1,1);
                }
                // Rear service return sits outside the two exposed beam paths.
                for(int x:new int[]{-1,3})leg(x,3,2,shell);
                for(int x=-1;x<=3;x++)put(x,3,3,main);
            }
            case SOLAR_CORE_1TO1 -> {
                mesh("csphere",0,1,0);
                if(separate){
                    mesh("diameters",0,2,-3);
                    span(1,1,-3,POLISHED_DEEPSLATE);
                }
                for(int d:new int[]{-1,1})jambs(3,d,5,shell);
                for(int d:new int[]{-1,0,1})span(3,6,d,main);
            }
            case MEDICAL_CYCLOTRON_1TO1 -> {
                mesh("pettrace",0,1,0);
                if(separate){
                    mesh("beamport",2,1,-1);
                    mesh("scan6",2,1,1);
                }
                for(int d=0;d<=3;d++)jambs(3,d,d+1,main);
                for(int y=1;y<=3;y++)span(2,y,3,main);
                leg(2,0,2,shell);
                leg(-2,0,2,shell);
                for(int x=-2;x<=2;x++)put(x,4,3,x==0?SEA_LANTERN:shell);
            }
            case DIVERTOR_TESTBED_1TO1 -> {
                for(int d:new int[]{-2,0,2})mesh("cassette",0,1,d);
                if(separate){
                    mesh("returnplate",0,1,-1);
                    mesh("returnplate",0,1,1);
                    mesh("returnplate",0,2,3);
                }
                jambs(3,0,4,shell);
                span(3,5,0,main);
                span(3,1,3,main);
                for(int x:new int[]{-3,3})for(int d:new int[]{-2,2})leg(x,d,2,main);
            }
            case LEGEND_GE76_1TO1 -> {
                mesh("strings",0,2,0);
                if(separate){
                    mesh("gegauge",3,2,-1);
                    leg(3,-1,1,POLISHED_DEEPSLATE);
                    put(3,4,-1,WAXED_CUT_COPPER);
                    put(3,4,0,WAXED_CUT_COPPER);
                }
                for(int d=-1;d<=1;d++)span(1,1,d,shell);
                for(int d=0;d<=2;d++)jambs(2,d,5,main);
                for(int d=0;d<=1;d++)span(2,6,d,shell);
                span(1,5,2,main);
                jambs(1,2,4,shell);
            }
            case NEP_THRUSTER_BAY_1TO1 -> {
                mesh(separate?"ionchamber":"ctvac",0,1,1);
                for(int d=0;d<=3;d++)jambs(4,d,2,shell);
                mesh("balance",0,1,-2);
                cells.put(new BlockPos(0,2,z-2),BeamSections.cell("xe_nested",Direction.SOUTH));
                span(3,1,4,main);
                span(3,2,4,main);
            }
            case SPI_MITIGATOR_1TO1 -> {
                mesh("ctorus",-1,1,0);
                mesh("cgun",2,1,0);
                leg(3,0,3,main);
                for(int d=-1;d<=1;d++){
                    if(separate&&d!=0)mesh("saddle",4,1,d);
                    else leg(4,d,3,main);
                }
                for(int y=1;y<=3;y++)span(2,y,3,shell);
                span(2,4,3,main);
            }
            case PET_CT_SUITE_1TO1 -> {
                mesh("compactpet",0,1,0);
                mesh("petbench",2,1,1);
                put(2,1,-1,shell);
                put(2,1,2,main);
                for(int d=-2;d<=2;d++){
                    put(-3,1,d,SMOOTH_QUARTZ);
                    put(-3,2,d,com.nucleolab.radiation.RadiationContent.LEAD_GLASS.get());
                    put(-3,3,d,d==0?SEA_LANTERN:CYAN_CONCRETE);
                }
            }
            case MRI_3T_SUITE_1TO1 -> {
                mesh("cmri",0,1,0);
                mesh("rfbench",2,1,-2);
                for(int d=0;d<=3;d++)jambs(3,d,d<2?1:3,shell);
                for(int y=1;y<=3;y++)for(int x=-2;x<=2;x++)
                    put(x,y,3,Math.abs(x)<2&&y==2?LIGHT_BLUE_STAINED_GLASS:main);
                leg(2,1,4,main);
                span(3,4,3,main);
                put(2,4,2,IRON_BLOCK);
            }
            case RADIOBIOLOGY_LAB_1TO1 -> {
                mesh("exmicroscope",0,1,0);
                mesh("exguide",0,4,0);
                jambs(2,0,4,shell);
                jambRow(4,1,1,main);
                jambs(1,2,4,shell);
                for(int y=1;y<=5;y++)span(2,y,3,y<=2?main:shell);
                for(int d=0;d<=2;d++)jambs(3,d,2,main);
                for(int d=0;d<=3;d++)put(0,6,d,shell);
            }
            case TH229_NUCLEAR_CLOCK_1TO1 -> {
                mesh("excomb",-2,1,0);
                mesh("exoptics",2,1,0);
                for(int d:new int[]{2,3})for(int y=1;y<=2;y++)span(3,y,d,d==2?shell:main);
                for(int x=-3;x<=-1;x++)for(int y=3;y<=4;y++)put(x,y,3,main);
            }
            case HEAVY_WATER_TOWER_1TO1 -> {
                for(int s:new int[]{-1,1}){
                    mesh(separate?(s<0?"hotcolumn":"coldcolumn"):"ccolumn",s*2,1,0);
                    leg(s*2,2,6,shell);
                    for(int y=1;y<=4;y++)put(3*s,y,2,main);
                }
                span(2,6,0,main);
                jambRow(6,2,1,shell);
                if(separate){
                    for(int x=-2;x<=2;x++)put(x,6,-1,x==0?SEA_LANTERN:WAXED_COPPER_GRATE);
                    for(int s:new int[]{-1,1}){
                        leg(4*s,1,3,POLISHED_ANDESITE);
                        put(4*s,4,1,s<0?WAXED_CUT_COPPER:CYAN_CONCRETE);
                        for(int d=-3;d<=1;d++)cells.put(new BlockPos(4*s,0,z+d),(s<0?WAXED_CUT_COPPER:CYAN_CONCRETE).defaultBlockState());
                    }
                }
            }
            case ANEUTRONIC_FRC_1TO1 -> {
                mesh("cfrc",0,1,0);
                if(separate){
                    for(int side:new int[]{-4,4})mesh("mirrorcap",side,1,0);
                    jambs(4,2,3,main);
                }else for(int d:new int[]{-1,0,1})jambs(4,d,3,main);
                for(int y=1;y<=2;y++)span(3,y,2,shell);
            }
            case NUCLEAR_DESALINATION_1TO1 -> {
                for(int x:new int[]{-2,2})for(int d:new int[]{-2,2}){
                    int offset=x==d?1:0;
                    mesh(separate?(d<0?"effecttube":"effectvessel"):"ccolumn",x,1+offset,d);
                    for(int a=-1;a<=1;a++)if(offset>0)for(int b=-1;b<=1;b++)put(x+a,1,d+b,main);
                }
                for(int d=-2;d<=2;d++)leg(0,d,2,shell);
                span(3,3,0,main);
                if(separate){
                    for(int s:new int[]{-1,1}){
                        for(int i=0;i<7;i++)cells.put(new BlockPos(4*s,0,z-3+i),
                                (i%2==0?WAXED_CUT_COPPER:SEA_LANTERN).defaultBlockState());
                        put(4*s,1,0,QUARTZ_PILLAR);
                        put(4*s,2,0,CYAN_CONCRETE);
                        put(4*s,3,0,SEA_LANTERN);
                    }
                }
            }
            default -> throw new IllegalArgumentException(kind.toString());
        }
        return new MonumentalLayout.Plan(Collections.unmodifiableMap(cells),z);
    }
    private void jambRow(int y,int x,int d,Block b){
        put(x,y,d,b);
        put(-x,y,d,b);
    }
}
