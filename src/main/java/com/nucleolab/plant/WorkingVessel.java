package com.nucleolab.plant;

import com.nucleolab.command.VesselGallery;
import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.physics.plant.CoolantType;
import com.nucleolab.physics.plant.PlantCycle;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import com.nucleolab.physics.plant.FuelRoute;
import com.nucleolab.physics.plant.ModeratorType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.plant.PlantContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/**
 * World geometry and visual section of a reference plant. The section is a Minecraft
 * schematic. Material icons are aggregated gameplay components, not engineering plans.
 * The existing classroom solver continues to operate in equivalent game units.
 */
public final class WorkingVessel {
    public static final BlockPos CONSOLE = new BlockPos(0,1,4);
    private static final List<BlockPos> TOWER = CoolingTowerStructure.flagshipOffsets();
    private static final Map<Exhibit,WorkingVessel> PLANS = new EnumMap<>(Exhibit.class);
    private static final Map<Exhibit,WorkingVessel> ORIGINAL = new EnumMap<>(Exhibit.class);
    private static final Map<Exhibit,WorkingVessel> SHORT = new EnumMap<>(Exhibit.class);
    public final PlantCycle cycle;
    public final boolean extended;
    public final int shaftLength, inletX, vesselHeight;
    public static final int SECOND_LINE=12;

    // The discharge, electrical bus and cold end retain their original coordinates.
    // Only the inlet moves. Lengths below describe the available classroom plots.
    public int depth() {
        return Math.max(Math.max(z*2-2,supplyZ+2)+6,
                extended&&type==Exhibit.SFR?supplyZ+SECOND_LINE+4:0);
    }
    static synchronized WorkingVessel shortTrain(Exhibit type) {
        return SHORT.computeIfAbsent(type,t->new WorkingVessel(t,true,false));
    }
    final IslandWorks island;
    public final Exhibit type;
    public final CoolantType coolant;
    public final int turbineX, supplyZ;
    private final int r, z;
    private final Map<BlockPos,BlockState> blocks = new LinkedHashMap<>();
    private final List<BlockPos> ports = new ArrayList<>(), drives = new ArrayList<>(),
            plugs = new ArrayList<>(), loaders = new ArrayList<>();
    private final List<BlockPos> modules = new ArrayList<>();
    private final Block fuel, medium;
    private final FuelRoute route;
    private final ModeratorType moderator;

    public static synchronized WorkingVessel of(Exhibit type) {
        return PLANS.computeIfAbsent(type, t->new WorkingVessel(t,true,t!=Exhibit.MSR&&t!=Exhibit.PRODUCTION&&t!=Exhibit.NAVAL));
    }

    static synchronized WorkingVessel original(Exhibit type) {
        return ORIGINAL.computeIfAbsent(type,t->new WorkingVessel(t,false,false));
    }

    private final Map<BlockPos,BlockState> construction;
    public Map<BlockPos,BlockState> construction(){return construction;}
    public BlockState oriented(BlockPos key, Direction forward) {
        var state=construction.get(key);
        if(state.getBlock() instanceof com.nucleolab.machine.ArcSection){
            var face=com.nucleolab.machine.ArcSection.FACE;
            return state.setValue(face,state.getValue(face)==Direction.SOUTH?forward:forward.getCounterClockWise());
        }
        if(state.getBlock() instanceof StairBlock)return state.setValue(StairBlock.FACING,
                key.getZ()>Math.max(z*2-2,supplyZ+2)?forward.getCounterClockWise():forward);
        if(key.equals(CONSOLE))return state.setValue(PlantReactorControllerBlock.FACING,forward.getOpposite());
        if(state.is(TURBINE_CONTROLLER.get()))return state.setValue(GiantTurbineControllerBlock.FACING,forward.getClockWise());
        if(state.is(marker(type)))return state.setValue(HorizontalDirectionalBlock.FACING,forward.getOpposite());
        return state;
    }

    public Map<BlockPos,BlockState> layout() { return Collections.unmodifiableMap(blocks); }
    public List<BlockPos> modules() { return List.copyOf(modules); }
    public boolean heatOnly() { return cycle==null ? type==Exhibit.PRODUCTION : !cycle.generates(); }

    // A paired inlay lets a replacement controller find the same vessel without
    // depending on command-created entities or changing ordinary 23.5 controllers.
    static Block marker(Exhibit e) {
        return switch(e) {
            case PWR -> BLUE_GLAZED_TERRACOTTA;
            case BWR -> LIGHT_BLUE_GLAZED_TERRACOTTA;
            case PHWR -> CYAN_GLAZED_TERRACOTTA;
            case MSR -> ORANGE_GLAZED_TERRACOTTA;
            case SFR -> YELLOW_GLAZED_TERRACOTTA;
            case LFR -> PURPLE_GLAZED_TERRACOTTA;
            case VHTR -> RED_GLAZED_TERRACOTTA;
            case GFR -> WHITE_GLAZED_TERRACOTTA;
            case SCWR -> LIME_GLAZED_TERRACOTTA;
            case SMR -> PINK_GLAZED_TERRACOTTA;
            case NAVAL -> GRAY_GLAZED_TERRACOTTA;
            case MAGNOX -> BROWN_GLAZED_TERRACOTTA;
            case RBMK -> BLACK_GLAZED_TERRACOTTA;
            case PRODUCTION -> LIGHT_GRAY_GLAZED_TERRACOTTA;
        };
    }

    static Exhibit identify(ServerLevel level, BlockPos control, Direction front) {
        var key = control.below().relative(front.getOpposite());
        if (!level.isLoaded(key) || !(modernAt(level,control,front) || level.getBlockState(key).is(WAXED_CHISELED_COPPER))) return null;
        var state = level.getBlockState(control.below());
        for (var t : Exhibit.values()) if (state.is(marker(t))) return t;
        return null;
    }

    static boolean modernAt(ServerLevel level,BlockPos panel,Direction front) {
        var p=panel.below().relative(front.getOpposite());
        return level.isLoaded(p) && (level.getBlockState(p).is(CHISELED_TUFF_BRICKS)
                ||level.getBlockState(p).is(CHISELED_TUFF));
    }

    static boolean longAt(ServerLevel level,BlockPos panel,Direction front) {
        var p=panel.below().relative(front.getOpposite());
        return level.isLoaded(p)&&level.getBlockState(p).is(CHISELED_TUFF);
    }

    private WorkingVessel(Exhibit t,boolean modern,boolean extended) {
        cycle=modern?PlantCycle.valueOf(t.name()):null;
        type=t;
        r=t.radius();
        z=t.axis();
        turbineX=-r-10;
        this.extended=extended;
        vesselHeight=extended&&t==Exhibit.GFR?12:t.height;
        int extra=extended?switch(t){
            case SFR -> 36;
            case VHTR -> 28;
            case PWR,BWR -> 22;
            case RBMK,PHWR,MAGNOX -> 21;
            case SCWR -> 20;
            case LFR -> 16;
            case SMR -> 10;
            case GFR -> 8;
            default -> 0;
        }:0;
        inletX=turbineX+extra;
        shaftLength=cycle==null?15:cycle.shaft+extra;
        supplyZ=z+(extended&&type==Exhibit.SFR?17:14);
        coolant = switch(t) {
            case BWR, RBMK, PRODUCTION -> CoolantType.BOILING_WATER;
            case MSR -> CoolantType.MOLTEN_SALT;
            case SFR -> CoolantType.LIQUID_SODIUM;
            case PHWR -> CoolantType.HEAVY_WATER;
            case VHTR, GFR -> CoolantType.HELIUM_GAS;
            case LFR -> CoolantType.LEAD_BISMUTH;
            case SCWR -> CoolantType.SUPERCRITICAL_WATER;
            case MAGNOX -> CoolantType.CARBON_DIOXIDE;
            default -> CoolantType.PRESSURIZED_WATER;
        };
        route = switch(t) {
            case MSR -> FuelRoute.THORIUM_MOLTEN_SALT;
            case SFR, LFR, GFR -> FuelRoute.MOX_PLUTONIUM;
            case PHWR, MAGNOX, PRODUCTION -> FuelRoute.NATURAL_URANIUM;
            case VHTR -> FuelRoute.TRISO_PEBBLE;
            case NAVAL -> FuelRoute.HEU_COMPACT;
            default -> FuelRoute.LEU_OXIDE;
        };
        fuel = switch(route) {
            case THORIUM_MOLTEN_SALT -> FUEL_THORIUM_SALT.get();
            case MOX_PLUTONIUM -> FUEL_MOX.get();
            case NATURAL_URANIUM -> FUEL_NATURAL_U.get();
            case TRISO_PEBBLE -> FUEL_TRISO.get();
            case HEU_COMPACT -> FUEL_NAVAL_COMPACT.get();
            default -> FUEL_LEU.get();
        };
        moderator = switch(t) {
            case MSR, RBMK, VHTR, MAGNOX, PRODUCTION -> ModeratorType.GRAPHITE;
            case PHWR -> ModeratorType.HEAVY_WATER;
            case SFR, LFR, GFR -> ModeratorType.NONE;
            default -> ModeratorType.LIGHT_WATER;
        };
        medium = switch(moderator) {
            case GRAPHITE -> MOD_GRAPHITE.get();
            case HEAVY_WATER -> MOD_HEAVY_WATER.get();
            case NONE -> FERTILE_BLANKET.get();
            default -> MOD_WATER.get();
        };
        blocks.putAll(VesselGallery.layout(t));
        blocks.keySet().removeIf(p -> p.getX()>r);
        if(modern)new PlantSilhouette(blocks,t);
        put(0,0,4,marker(t));
        if(extended&&type==Exhibit.GFR){
            // Separate the vessel head from the exchanger frames above it.
            blocks.keySet().removeIf(p->p.getY()>12&&Math.abs(p.getX())<=1&&Math.abs(p.getZ()-z)<=1);
            for(int y=1;y<=12;y++)for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++)
                if(Math.abs(dx)+Math.abs(dz)<=1)put(dx,y,z+dz,y==12?POLISHED_ANDESITE:VESSEL_HULL.get());
        }
        put(0,0,5,extended?CHISELED_TUFF:modern?CHISELED_TUFF_BRICKS:WAXED_CHISELED_COPPER);
        put(0,1,4,REACTOR_CONTROLLER.get());
        section();
        supply();
        island=modern?new IslandWorks(this,blocks):null;
        construction=modern?StationRoof.build(this):layout();
        for (var e:blocks.entrySet()) {
            var b=e.getValue();
            if (b.is(COOLANT_PORT.get()) && e.getKey().getX()>turbineX) ports.add(e.getKey());
            if (b.is(CRDM_DRIVE.get())) drives.add(e.getKey());
            if (b.is(ONLINE_REFUEL_MACHINE.get())) loaders.add(e.getKey());
            if (b.is(FREEZE_PLUG.get())) plugs.add(e.getKey());
            if (b.is(fuel)) modules.add(e.getKey());
        }
    }

    private void put(int x,int y,int a,Block b) {
        blocks.put(new BlockPos(x,y,a),b.defaultBlockState());
    }

    private void section() {
        int d=type.diameter, h=vesselHeight;
        if (type==Exhibit.PHWR || type==Exhibit.PRODUCTION) {
            // Cut through the face of a horizontal channel bank. Keep its end ring.
            int nose=type==Exhibit.PRODUCTION?4:3;
            for(int x=-2;x<=2;x++) for(int y=4;y<=7;y++) {
                put(x,y,z-nose,Math.abs(x)==2?VESSEL_WINDOW.get():GLASS);
                for(int a=1;a<2*nose;a++)
                    put(x,y,z-nose+a,(x+y)%2==0?fuel:medium);
                put(x,y,z+nose-1,POLISHED_ANDESITE);
            }
            if (type!=Exhibit.PRODUCTION) put(3,5,z-nose,ONLINE_REFUEL_MACHINE.get());
            for(int x : new int[]{-2,0,2}) put(x,h+2,z,CRDM_DRIVE.get());
        } else {
            if (type==Exhibit.VHTR) {
                vertical(-6);
                vertical(6);
            } else vertical(0);
        }
        switch(type) {
            case MSR -> {
                put(0,1,z,FREEZE_PLUG.get());
                for(int a=0;a<3;a++) for(int x=-3;x<=-2;x++) put(x,1,z+a,SALT_DRAIN_TANK.get());
                put(-1,1,z,COOLANT_PIPE.get());
            }
            case BWR -> {
                for(int y : new int[]{12,14,16}) for(int x=-1;x<=1;x++)
                    put(x,y,z,CHISELED_QUARTZ_BLOCK);
            }
            case MAGNOX -> put(3,4,z-4,ONLINE_REFUEL_MACHINE.get());
            case SFR, LFR -> {
                int offset=d/3;
                for(int s:new int[]{-1,1}) for(int y=3;y<h;y++)
                    put(s*offset,y,z+1,y%4==0?WAXED_CUT_COPPER:POLISHED_ANDESITE);
            }
            case SMR -> {
                put(0,19,z,PRESSURIZER.get());
                for(int y=10;y<=17;y++) put(y%2==0?-1:1,y,z,STEAM_GENERATOR.get());
            }
            case RBMK -> {
                for(int x=-4;x<=4;x+=2) for(int a=-2;a<=2;a+=2)
                    put(x,8,z+a,x==0?POLISHED_ANDESITE:WAXED_CUT_COPPER);
            }
            default -> { }
        }
    }

    private void vertical(int axis) {
        int d=type.diameter, h=vesselHeight;
        int span=Math.min(4,(d-1)/2);
        int coreRadius=Math.max(0,Math.min(3,(d-3)/2));
        int low=h<=4?2:Math.max(2,h/5);
        int high=Math.max(low,Math.min(h-1,low+Math.max(2,h/3)));
        // A transparent cutaway preserves the outer contour and exposes module icons.
        for(int x=-span;x<=span;x++) for(int y=Math.max(1,low-1);y<=h-1;y++) {
            for(int a=z-d/2-1;a<z;a++) {
                var p=new BlockPos(axis+x,y,a);
                if (blocks.containsKey(p)) {
                    boolean edge = Math.abs(x)==span || y==h-1;
                    put(axis+x,y,a,edge?VESSEL_WINDOW.get():GLASS);
                }
            }
        }
        for(int x=-coreRadius;x<=coreRadius;x++) for(int y=low;y<=high;y++) {
            put(axis+x,y,z,x%2==0?fuel:medium);
            if (d>=4) put(axis+x,y,z+1,x%2==0?medium:fuel);
        }
        if(d<4) put(axis-1,low,z,medium);
        int cap=type==Exhibit.SFR||type==Exhibit.LFR?h+3:h+1;
        for(int x=-coreRadius;x<=coreRadius;x+=2) {
            for(int y=high+1;y<cap;y++)
                put(axis+x,y,z,y%4==0?WAXED_CUT_COPPER:IRON_BLOCK);
            put(axis+x,cap,z,CRDM_DRIVE.get());
        }
        if (d>=5) for(int x=-coreRadius;x<=coreRadius;x++) {
            put(axis+x,low-1,z,SEA_LANTERN);
            if (Math.abs(x)==coreRadius && high+1<h) put(axis+x,high+1,z,SEA_LANTERN);
        }
    }

    private void supply() {
        int branch=-r-8;
        int start=type==Exhibit.VHTR?-10:Math.min(-2,-type.diameter/2);
        // Header, service supports and actual pump/exchanger blocks. The other
        // end of this path meets the turbine inlet or the museum heat sink.
        for(int x=branch;x<start;x++) {
            put(x,2,z,COOLANT_PIPE.get());
            if(x%4==0)put(x,1,z,POLISHED_ANDESITE);
        }
        put(start,2,z,COOLANT_PORT.get());
        if(type!=Exhibit.SMR)put(-r,2,z,COOLANT_PUMP.get());
        switch(type) {
            case PWR, NAVAL, SCWR -> put(-r-1,2,z,PRESSURIZER.get());
            case SFR -> put(-r-1,2,z,INTERMEDIATE_HX.get());
            case LFR -> put(-r-1,2,z,COOLANT_HEATER.get());
            case VHTR, GFR -> put(-r-1,2,z,PROCESS_HEAT_REFORMER.get());
            default -> { }
        }
        if(cycle!=null) {
            switch(type) {
                case SCWR -> {
                    put(-r-1,2,z,COOLANT_PUMP.get());
                    for(int x=-r-6;x<=-r-2;x++)for(int y=3;y<=5;y++)
                        put(x,y,z,y==4?WAXED_CUT_COPPER:x%2==0?POLISHED_ANDESITE:ORANGE_CONCRETE);
                }
                case GFR, MSR -> {
                    put(-r-1,2,z,INTERMEDIATE_HX.get());
                    for(int y=3;y<=7;y++)for(int a=-1;a<=1;a++)
                        put(-r-1,y,z+a,y%2==0?WAXED_CUT_COPPER:POLISHED_ANDESITE);
                }
                case BWR, RBMK -> {
                    for(int x=branch;x<=-r;x++)put(x,3,z,x%2==0?CYAN_TERRACOTTA:SMOOTH_QUARTZ);
                }
                default -> { }
            }
        }
        if(heatOnly()){
            put(branch,1,z,COOLANT_PIPE.get());
            for(int x=branch;x>turbineX-11;x--) put(x,0,z,COOLANT_PIPE.get());
        } else {
            if(!(cycle!=null && type==Exhibit.GFR) && type!=Exhibit.BWR && type!=Exhibit.RBMK && type!=Exhibit.SCWR && type!=Exhibit.SMR) {
                int top=cycle==null?7:switch(type) {
                    case PWR,NAVAL -> 3;
                    case VHTR,MAGNOX -> 13;
                    case SFR,LFR -> 9;
                    default -> 7;
                };
                int hx=cycle!=null && (type==Exhibit.PWR || type==Exhibit.NAVAL)?-r-2:-r-5;
                for(int y=1;y<=top;y++) for(int a=z-1;a<=z+1;a++) {
                    if(y==2 && a==z) continue;
                    put(hx,y,a,y==1||y==top?POLISHED_DEEPSLATE:y%3==0?WAXED_CUT_COPPER:SMOOTH_QUARTZ);
                }
                put(hx,2,z,STEAM_GENERATOR.get());
                put(hx,top+1,z,SEA_LANTERN);
            }
            int turn=extended?supplyZ-4:supplyZ;
            for (int a=z;a<=turn;a++) {
                put(branch,2,a,COOLANT_PIPE.get());
                if((a-z)%4==0) put(branch,1,a,POLISHED_ANDESITE);
            }
            for(int x=Math.min(branch,inletX+1);x<=Math.max(branch,inletX+1);x++)
                put(x,2,turn,COOLANT_PIPE.get());
            for(int a=turn+1;a<=supplyZ;a++)put(inletX+1,2,a,COOLANT_PIPE.get());
        }
        for(int x=branch;x<-r;x++) for(int a=z-3;a<=z+1;a++)
            if(!(heatOnly() && x==branch && a==z)) put(x,0,a,a==z-3?POLISHED_DEEPSLATE:SMOOTH_STONE);
        for(int x=branch-1;x<=-r;x++) put(x,0,z-4,x%4==0?SEA_LANTERN:POLISHED_ANDESITE);
    }

    public record Fault(BlockPos pos, Block expected, boolean unloaded) {}
    public record Inspection(PlantTopologyScanner.ScanResult scan, Fault fault) {}

    public BlockPos at(BlockPos panel, Direction front, BlockPos local) {
        return panel.relative(front.getCounterClockWise(),local.getX())
                .above(local.getY()-1).relative(front.getOpposite(),local.getZ()-4);
    }

    private List<BlockPos> positions(List<BlockPos> keys,BlockPos panel,Direction front) {
        return keys.stream().map(p->at(panel,front,p)).toList();
    }

    private Inspection fault(BlockPos panel, BlockPos p, Block block, boolean unavailable) {
        return new Inspection(PlantTopologyScanner.invalid(panel,coolant),new Fault(p,block,unavailable));
    }

    public Inspection inspect(ServerLevel level, BlockPos panel, Direction front) {
        var turbine=at(panel,front,new BlockPos(inletX,2,supplyZ));
        var sink=at(panel,front,new BlockPos(turbineX-11,0,z));
        // A partially loaded site must not request chunks or latch a false
        // structural failure when the player's save is being opened.
        var lo=at(panel,front,new BlockPos(turbineX-19,0,1));
        var hi=at(panel,front,new BlockPos(r,0,extended&&type==Exhibit.SFR?depth():Math.max(z*2-2,supplyZ+2)));
        for(int x=Math.min(lo.getX(),hi.getX())>>4;x<=(Math.max(lo.getX(),hi.getX())>>4);x++)
            for(int a=Math.min(lo.getZ(),hi.getZ())>>4;a<=(Math.max(lo.getZ(),hi.getZ())>>4);a++) {
                var p = new BlockPos(x<<4,panel.getY(),a<<4);
                if (!level.isLoaded(p)) return fault(panel,p,null,true);
            }
        for (var e:blocks.entrySet()) {
            var key=e.getKey();
            // Paving can be renovated. The identification inlay is structural.
            if (key.getY()==0 && !(key.getX()==0 && (key.getZ()==4 || key.getZ()==5))
                    && !e.getValue().is(COOLANT_PIPE.get()) && !e.getValue().is(CONDENSER_BASIN.get())
                    && !e.getValue().is(marker(type))) continue;
            var at=at(panel,front,key);
            if(!level.isLoaded(at))return fault(panel,at,null,true);
            var expected=e.getValue().getBlock();
            var state=level.getBlockState(at);
            if (!state.is(expected) || (state.hasBlockEntity() && level.getBlockEntity(at)==null)
                    || (state.hasProperty(net.minecraft.world.level.block.SlabBlock.TYPE)
                    && state.getValue(net.minecraft.world.level.block.SlabBlock.TYPE)
                    !=e.getValue().getValue(net.minecraft.world.level.block.SlabBlock.TYPE)))
                return fault(panel,at,expected,false);
        }

        if(cycle==null && !heatOnly()) {
            for(int a=1;a<14;a++) {
                var shaft=turbine.relative(front.getClockWise(),a).above();
                var expected=a>=11?GENERATOR_COIL.get():a%2==0?TURBINE_BLADE.get():TURBINE_SHAFT.get();
                if(!level.getBlockState(shaft).is(expected))return fault(panel,shaft,expected,false);
            }
            for(int a=3;a<14;a++) {
                var pipe=sink.relative(front.getOpposite(),14-a).above(a<5?2:0);
                if(!level.getBlockState(pipe).is(COOLANT_PIPE.get()))return fault(panel,pipe,COOLANT_PIPE.get(),false);
            }
            for(int y=0;y<=1;y++) {
                var pipe=sink.relative(front.getOpposite(),10).above(y);
                if(!level.getBlockState(pipe).is(COOLANT_PIPE.get()))return fault(panel,pipe,COOLANT_PIPE.get(),false);
            }
        }
        if(cycle==null)for(var delta:TOWER) {
            var at=sink.offset(delta);
            if(!level.getBlockState(at).is(COOLING_TOWER_SHELL.get()))
                return fault(panel,at,COOLING_TOWER_SHELL.get(),false);
        }
        // Preserve the existing game balance. Geometry is checked above, while
        // the physics API receives classroom-equivalent columns and dimensions.
        boolean small=type==Exhibit.NAVAL||type==Exhibit.SMR;
        int w=small?5:type==Exhibit.MAGNOX?9:7;
        int h=type==Exhibit.NAVAL?7:type==Exhibit.SMR||type==Exhibit.MAGNOX?13:11;
        int groups=small||moderator==ModeratorType.NONE||type==Exhibit.MSR?5:type==Exhibit.MAGNOX?25:13;
        var center=at(panel,front,new BlockPos(0,Math.max(2,vesselHeight/3),z));
        var survey=new PlantTopologyScanner();
        var result=survey.loops(level,center,w,h,true,coolant,groups,
                moderator==ModeratorType.NONE?0:groups-1,moderator==ModeratorType.NONE?16:0,
                moderator,route,positions(ports,panel,front),positions(drives,panel,front),
                positions(plugs,panel,front),positions(loaders,panel,front),!plugs.isEmpty(),type==Exhibit.SMR,true);
        if(survey.waiting()!=null)return fault(panel,survey.waiting(),null,true);
        if (!heatOnly() && !turbine.equals(result.turbineController()))
            return fault(panel,turbine,TURBINE_CONTROLLER.get(),false);
        if (!sink.equals(result.coolingTowerBasin())) return fault(panel,sink,CONDENSER_BASIN.get(),false);
        if(cycle!=null && !cycle.connected(result.spec()))return fault(panel,panel,REACTOR_CONTROLLER.get(),false);
        return new Inspection(new PlantTopologyScanner.ScanResult(result.spec(),center,type.diameter,vesselHeight,
                result.crdms(),result.primaryPipes(),result.secondaryPipes(),result.pumps(),result.pressurizers(),
                result.freezePlugs(),result.turbineController(),result.coolingTowerBasin(),result.reformers(),
                result.refuelers()),null);
    }
}
