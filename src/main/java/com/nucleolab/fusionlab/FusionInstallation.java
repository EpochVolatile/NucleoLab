package com.nucleolab.fusionlab;

import com.nucleolab.fusion.FusionContent;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import java.util.LinkedHashMap;
import com.nucleolab.physics.fusionlab.FusionArchetype;
import com.nucleolab.physics.fusionlab.McfFacilitySpec;
import com.nucleolab.power.EnergyBufferBlock;
import com.nucleolab.power.PowerContent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.Blocks.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;
import static com.nucleolab.fusionlab.FusionDesign.Part;
import static com.nucleolab.fusionlab.FusionLabContent.*;

/** The builder and the instruments project the same local drawing into the world. */
public final class FusionInstallation {
    public record Component(BlockPos pos, BlockState state, Part part) {}
    private final List<Component> parts = new ArrayList<>();
    public final FusionDesign design;
    public final Direction front;
    public final BlockPos controller;
    private final int[] present=new int[Part.values().length];
    public int online, installed, total, heating, cold, diagnostics, tools;
    public BlockPos fault;
    public Block expected;
    public int reason;

    public final FusionEnvelope scale;
    public final boolean sectional;
    // A controller can be reinstalled after either its drawing or its inlay is lost.
    // New saves keep the older flags too. Earlier sectional saves omit LayeredHall.
    enum Drawing { CLASSROOM, ENVELOPE, SECTION, LAYERED }
    final Drawing drawing;

    private static boolean hasLayers(FusionDesign d) {
        return d==FusionDesign.EAST||d==FusionDesign.ST||d==FusionDesign.W7X
                ||d==FusionDesign.JTEXT||d==FusionDesign.MIRROR;
    }
    public FusionInstallation(FusionDesign design,BlockPos pos,Direction front) {
        this(design,pos,front,Drawing.CLASSROOM);
    }
    public FusionInstallation(FusionDesign design,BlockPos pos,Direction front,boolean full) {
        this(design,pos,front,!full?Drawing.CLASSROOM:hasLayers(design)?Drawing.LAYERED:Drawing.SECTION);
    }
    FusionInstallation(FusionDesign design,BlockPos pos,Direction front,Drawing drawing) {
        this.drawing=drawing;
        sectional=drawing==Drawing.SECTION||drawing==Drawing.LAYERED;
        boolean full=drawing!=Drawing.CLASSROOM;
        scale=full?FusionEnvelope.of(design):null;
        this.front=front;
        this.controller=pos;
        this.design=design;
        if(sectional){
            drawSections();
            return;
        }
        (full?scale.draw(design):design.draw()).forEach((p,part)->{
            var state=(full && part==Part.KEY?CHISELED_TUFF_BRICKS:material(part,design)).defaultBlockState();
            if(state.hasProperty(HORIZONTAL_FACING)) state=state.setValue(HORIZONTAL_FACING,front);
            parts.add(new Component(at(p.x(),p.y(),p.z()),state,part));
        });
    }
    private void drawSections(){
        var cells=new LinkedHashMap<BlockPos,Component>();
        var axis=front.getOpposite();
        class Rig {
            // Keep the existing teaching heat-exhaust area by assigning the bottom
            // liner sectors first, independently of pixel resolution.
            final java.util.Collection<Part> oldParts=scale.draw(design).values();
            int liners=design==FusionDesign.NIF?0:java.util.Collections.frequency(oldParts,Part.W);
            int blanket=design==FusionDesign.ITER?java.util.Collections.frequency(oldParts,Part.BLANKET):0;
            void put(int x,int y,int z,Part part){
                var p=at(x,y,scale.center()+z);
                var state=material(part,design).defaultBlockState();
                if(state.hasProperty(HORIZONTAL_FACING))state=state.setValue(HORIZONTAL_FACING,front);
                cells.put(p,new Component(p,state,part));
            }
            void stand(int x,int z,Part part){
                put(x,0,z,Part.STRUT);
                put(x,1,z,part);
            }
        }
        var rig=new Rig();
        String id=switch(design){
            case SPARC -> "sparc"; case RFP -> "ktx"; case W7X -> drawing==Drawing.LAYERED?"windingpack":"w7x"; case NIF -> "nif";
            case ITER -> "iter"; case EAST -> drawing==Drawing.LAYERED?"eastshield":"east";
            case JTEXT -> drawing==Drawing.LAYERED?"ironcore":"jtext"; case ST -> drawing==Drawing.LAYERED?"superx":"mast";
            case MIRROR -> drawing==Drawing.LAYERED?"expander":"gdt"; case Z -> "pulse"; case CRAFT -> "craft";
        };
        FieldMeshes.draw(id,axis,(offset,state)->{
            var p=at(offset.getX(),offset.getY(),offset.getZ()+scale.center());
            Part role=switch(design){
                case SPARC -> offset.getX()==0&&offset.getZ()==0?Part.CS:Part.HTS;
                case ITER,EAST -> offset.getX()==0&&offset.getZ()==0?Part.CS:Part.LTS;
                case JTEXT,ST -> offset.getX()==0&&offset.getZ()==0?Part.CS:Part.CU;
                case MIRROR -> Part.LTS;
                case W7X -> Part.TWIST;
                case RFP -> Part.CU;
                default -> Part.HULL;
            };
            if(design==FusionDesign.ITER&&role!=Part.CS&&rig.blanket>0&&offset.getY()>=8
                    &&offset.getY()<=21&&Math.hypot(offset.getX(),offset.getZ())<10){
                rig.blanket--;
                role=Part.BLANKET;
            }else if(role!=Part.CS && rig.liners>0){
                rig.liners--;
                role=Part.W;
            }
            cells.put(p,new Component(p,state,role));
        });
        if(design==FusionDesign.ITER){
            for(int s:new int[]{-1,1}){
                rig.stand(15*s,-4,s<0?Part.HELIUM:Part.BEAM);
                rig.stand(14*s,-9,s<0?Part.TBM:Part.RF);
                rig.stand(9*s,-13,s<0?Part.NEUTRON:Part.OPTICS);
            }
        }else if(design==FusionDesign.EAST){
            for(int s:new int[]{-1,1}){
                rig.stand(s*6,0,s<0?Part.LH:Part.EC);
                rig.stand(s*5,-4,s<0?Part.HELIUM:Part.OPTICS);
                rig.put(s*5,1,0,Part.AQUA);
                rig.put(s*5,0,0,Part.STRUT);
            }
        }else if(design==FusionDesign.JTEXT){
            for(int z=-2;z<=2;z++)rig.put(-4,0,z,Part.BANK);
            rig.stand(-4,3,Part.RF);rig.stand(4,-2,Part.OPTICS);rig.stand(4,2,Part.PROBE);
        }else if(design==FusionDesign.ST){
            for(int s:new int[]{-1,1}){
                rig.stand(s*5,s*2,Part.BEAM);
                rig.stand(s*4,-4,s<0?Part.PROBE:Part.OPTICS);
                for(int j=3;j<=5;j++){
                    rig.put(s*j,2,s*2,Part.BLUE);
                    rig.put(s*j,3,s*2,Part.BRASS);
                }
                rig.put(3*s,3,s,Part.BLUE);
            }
        }else if(design==FusionDesign.MIRROR){
            rig.stand(4,-2,Part.BEAM);rig.stand(4,2,Part.BEAM);
            for(int s:new int[]{-1,1}){
                rig.stand(-3,s*5,s<0?Part.HELIUM:Part.PROBE);
                rig.put(4,2,2*s,Part.WHITE);rig.put(3,2,2*s,Part.BLUE);
                rig.put(3,2,s,Part.BLUE);rig.put(2,2,s,Part.BRASS);
                rig.put(2,0,s,Part.DARK);rig.put(2,1,s,Part.STRUT);
            }
        }else if(design==FusionDesign.Z){
            for(int j=0;j<36;j++){
                double angle=j*Math.PI/18;
                rig.put((int)Math.round(14*Math.cos(angle)),5,(int)Math.round(14*Math.sin(angle)),Part.BANK);
                rig.put((int)Math.round(10*Math.cos(angle)),4,(int)Math.round(10*Math.sin(angle)),Part.LINE);
            }
            for(int i=1;i<=5;i++)rig.put(0,i,0,Part.WIRE);
            rig.stand(-5,-17,Part.PROBE);rig.stand(5,-17,Part.OPTICS);
        }else if(design==FusionDesign.CRAFT){
            // Keep all three real test heads inside the original inspection window.
            for(int x:new int[]{-7,0,7}){
                rig.put(x,0,-4,Part.DARK);
                rig.put(x,1,-4,x<0?Part.MAG:x>0?Part.RIG:Part.DIV);
                rig.put(x,2,-4,x<0?Part.COLD:x>0?Part.REMOTE:Part.EB);
                rig.stand(x,-6,x<0?Part.HELIUM:x>0?Part.PROBE:Part.OPTICS);
            }
            for(int x=-2;x<=2;x++){
                rig.put(x,0,-2,Part.STRUT);
                rig.put(x,1,-2,Part.W);
                rig.put(x,2,-2,Part.W);
            }
            for(int y=0;y<5;y++)for(int z=-2;z<=2;z++)rig.put(7,y,z,Part.BLANKET);
        }else if(design==FusionDesign.NIF){
            // One visible beam-line fitting represents a group of four beams.
            for(int dy:new int[]{-4,-3,3,4}){
                int count=Math.abs(dy)==4?8:16;
                int radius=Math.abs(dy)==4?3:4;
                for(int i=0;i<count;i++){
                    double a=i*2*Math.PI/count;
                    rig.put((int)Math.round(radius*Math.cos(a)),11+dy,
                            (int)Math.round(radius*Math.sin(a)),Part.PORT);
                }
            }
            rig.put(0,11,0,Part.POD);
            for(int x:new int[]{-5,5})for(int z:new int[]{-3,3}){
                rig.put(x,0,z,Part.BANK);
                rig.put(x,1,z,Part.BANK);
            }
            rig.stand(-6,-5,Part.LASER);rig.stand(6,-5,Part.LASER);
            rig.stand(-2,-6,Part.SPECTRUM);rig.stand(2,-6,Part.TARGET);
        }else if(design==FusionDesign.W7X){
            rig.stand(7,-6,Part.EC);rig.stand(-7,-6,Part.HELIUM);rig.stand(4,-8,Part.OPTICS);
        }else{
            int side=design==FusionDesign.RFP?4:5;
            rig.stand(-side,0,Part.RF);rig.stand(side,0,Part.BEAM);
            rig.stand(-side,-3,design==FusionDesign.RFP?Part.PROBE:Part.HELIUM);
            rig.stand(side,-3,Part.OPTICS);
        }
        rig.put(0,0,-scale.center(),Part.BASE);
        var key=at(0,0,1);
        var inlay=drawing==Drawing.LAYERED?CHISELED_DEEPSLATE:CHISELED_TUFF;
        cells.put(key,new Component(key,inlay.defaultBlockState(),Part.KEY));
        parts.addAll(cells.values());
    }

    public List<Component> parts() {return List.copyOf(parts);}
    public BlockPos at(int x,int y,int z) {
        return controller.relative(front.getCounterClockWise(),x).above(y-1).relative(front.getOpposite(),z);
    }
    public static Block control(FusionDesign d) {
        return switch(d) {
            case NIF -> LASER_ICF_CONTROLLER.get();
            case Z -> Z_PINCH_CONTROLLER.get();
            case CRAFT -> CRAFT_CONTROLLER.get();
            default -> CONTROLLER.get();
        };
    }
    private static Block base(FusionDesign d) {
        return switch(d) {
            case ITER -> WHITE_GLAZED_TERRACOTTA;
            case EAST -> CYAN_GLAZED_TERRACOTTA;
            case SPARC -> BLUE_GLAZED_TERRACOTTA;
            case JTEXT -> ORANGE_GLAZED_TERRACOTTA;
            case W7X -> LIGHT_BLUE_GLAZED_TERRACOTTA;
            case ST -> RED_GLAZED_TERRACOTTA;
            case RFP -> YELLOW_GLAZED_TERRACOTTA;
            case MIRROR -> GREEN_GLAZED_TERRACOTTA;
            case NIF -> PURPLE_GLAZED_TERRACOTTA;
            case Z -> BLACK_GLAZED_TERRACOTTA;
            case CRAFT -> LIME_GLAZED_TERRACOTTA;
        };
    }
    private static Block material(Part part,FusionDesign d) {
        return switch(part) {
            case BASE -> base(d);
            case KEY -> WAXED_CHISELED_COPPER;
            case LTS -> TOROIDAL_COIL.get();
            case HTS -> HTS_COIL.get();
            case CU -> COPPER_COIL.get();
            case TWIST -> STELLARATOR_COIL.get();
            case CS -> CENTRAL_SOLENOID.get();
            case W -> TUNGSTEN_DIVERTOR.get();
            case SHELL -> CRYOSTAT_WALL.get();
            case GLASS -> FusionContent.WINDOW.get();
            case BLANKET -> FusionContent.BLANKET.get();
            case BANK -> CAPACITOR_BANK.get();
            case HULL -> TARGET_CHAMBER_HULL.get();
            case PORT -> LASER_BEAMLINE_PORT.get();
            case POD -> HOHLRAUM_PEDESTAL.get();
            case WIRE -> Z_PINCH_WIRE_ARRAY.get();
            case LINE -> MARX_TRANSMISSION_LINE.get();
            case MAG -> MAGNET_QUENCH_BAY.get();
            case COLD -> CRYO_PLANT.get();
            case DIV -> DIVERTOR_HEAT_TESTBED.get();
            case RIG -> BLANKET_BREEDING_RIG.get();
            case STRUT -> POLISHED_ANDESITE;
            case WHITE -> SMOOTH_QUARTZ;
            case BRASS -> WAXED_CUT_COPPER;
            case DARK -> POLISHED_DEEPSLATE;
            case PANEL -> LIGHT_GRAY_CONCRETE;
            case BLUE -> BLUE_TERRACOTTA;
            case AQUA -> CYAN_CONCRETE;
            case RED -> ORANGE_CONCRETE;
            case LIGHT -> SEA_LANTERN;
            case SCREEN -> LIGHT_BLUE_STAINED_GLASS;
            case GRID -> WAXED_EXPOSED_COPPER_GRATE;
            default -> FusionAuxiliary.Port.valueOf(part.name()).block.get();
        };
    }
    static Drawing drawingAt(net.minecraft.world.level.BlockGetter level,BlockPos pos,Direction front) {
        var key=level.getBlockState(pos.below().relative(front.getOpposite()));
        if(key.is(CHISELED_DEEPSLATE))return Drawing.LAYERED;
        if(key.is(CHISELED_TUFF))return Drawing.SECTION;
        if(key.is(CHISELED_TUFF_BRICKS))return Drawing.ENVELOPE;
        return Drawing.CLASSROOM;
    }
    public static boolean scaled(net.minecraft.world.level.BlockGetter level,BlockPos pos,Direction front) {
        return drawingAt(level,pos,front)!=Drawing.CLASSROOM;
    }
    public static boolean sectional(net.minecraft.world.level.BlockGetter level,BlockPos pos,Direction front) {
        var drawing=drawingAt(level,pos,front);
        return drawing==Drawing.SECTION||drawing==Drawing.LAYERED;
    }
    static FusionDesign identify(ServerLevel level, BlockPos pos, Direction front, Block block) {
        var key=pos.below().relative(front.getOpposite());
        if(!level.isLoaded(key)||(!level.getBlockState(key).is(material(Part.KEY,null))&&!scaled(level,pos,front)))return null;
        var state=level.getBlockState(pos.below());
        for(var d:FusionDesign.values())if(state.is(base(d))&&control(d)==block)
            return drawingAt(level,pos,front)==Drawing.LAYERED&&!hasLayers(d)?null:d;
        return null;
    }
    private void problem(BlockPos at,Block block,int code){
        if(fault==null || code==4 && reason!=4){fault=at;expected=block;reason=code;}
    }
    public boolean standby(){return reason==4;}
    public boolean ready(){return reason==0;}
    public int count(Part part){return present[part.ordinal()];}
    public void inspect(ServerLevel level) {
        fault=null;expected=null;reason=0;
        online=installed=total=heating=cold=diagnostics=tools=0;
        java.util.Arrays.fill(present,0);
        var feed=at(0,0,-1);
        boolean power=level.isLoaded(feed)&&level.getBlockEntity(feed) instanceof EnergyBufferBlock.Entity buffer
                &&buffer.storage().getEnergyStored()>0;
        if(!power)problem(feed,PowerContent.BUFFER.get(),level.isLoaded(feed)?3:4);
        for(var part:parts){
            var p=part.pos;
            var block=part.state.getBlock();
            boolean device=block instanceof FusionAuxiliary;
            if(device)total++;
            if(!level.isLoaded(p)){problem(p,block,4);continue;}
            var state=level.getBlockState(p);
            if(!state.is(block) || (block instanceof ArcSection &&
                    !ArcSection.key(state).equals(ArcSection.key(part.state)))){problem(p,block,1);continue;}
            if(device)installed++;
            if(state.hasProperty(HORIZONTAL_FACING)&&state.getValue(HORIZONTAL_FACING)!=part.state.getValue(HORIZONTAL_FACING)){
                problem(p,block,5);continue;
            }
            if(device) {
                if(!state.getValue(ENABLED)){problem(p,block,2);continue;}
                if(!power)continue;
                online++;
                switch(part.part){
                    case BEAM,LH,EC,RF -> heating++;
                    case HELIUM,COOLER -> cold++;
                    case OPTICS,PROBE,NEUTRON,SPECTRUM -> diagnostics++;
                    default -> tools++;
                }
            }
            present[part.part.ordinal()]++;
        }
    }
    public int read(int i) {
        return switch(i){
            case 0 -> design.ordinal()+1;
            case 1 -> online;
            case 2 -> total;
            case 3 -> installed;
            case 4 -> heating;
            case 5 -> cold;
            case 6 -> diagnostics;
            case 7 -> tools;
            case 8 -> reason;
            case 9 -> fault==null?0:fault.getX();
            case 10 -> fault==null?0:fault.getY();
            case 11 -> fault==null?0:fault.getZ();
            case 12 -> expected==null?0:BuiltInRegistries.BLOCK.getId(expected);
            case 13 -> switch(design) {
                case NIF -> count(Part.PORT);
                case Z -> count(Part.BANK);
                case CRAFT -> count(Part.MAG)+count(Part.DIV)+count(Part.RIG);
                default -> count(Part.W);
            };
            default -> front.get2DDataValue();
        };
    }
    public FusionFacilityScanner.ScanResult magnetic(){
        int w=design.width,h=design.height,d=design.depth;
        var a=switch(design){
            case ITER,EAST -> FusionArchetype.TOKAMAK_SUPERCONDUCTING;
            case SPARC -> FusionArchetype.TOKAMAK_HTS_COMPACT;
            case JTEXT -> FusionArchetype.TOKAMAK_COPPER;
            case W7X -> FusionArchetype.STELLARATOR;
            case ST -> FusionArchetype.SPHERICAL_TOKAMAK;
            case RFP -> FusionArchetype.REVERSED_FIELD_PINCH;
            case MIRROR -> FusionArchetype.MAGNETIC_MIRROR;
            default -> throw new IllegalStateException(design.name());
        };
        // Use the same teaching-radius conventions as the original scanner.
        double major=(w-2)*switch(design) {
            case MIRROR -> (d-2)*.45/(w-2);
            case W7X -> .36;
            case ST -> .34;
            case RFP -> .4;
            case SPARC -> .43;
            case JTEXT -> .38;
            default -> .385;
        };
        double minor=switch(design) {
            case MIRROR -> (w-2)*.24;
            case W7X -> (h-2)*.16;
            case ST -> (w-2)*.235;
            case RFP -> (h-2)*.28;
            case SPARC -> (h-2)*.21;
            default -> (h-2)*.2;
        };
        int coils=count(Part.LTS)+count(Part.HTS)+count(Part.TWIST)+count(Part.CU);
        var spec=new McfFacilitySpec(a,a.defaultMagnet,w,h,d,major,minor,coils,count(Part.BLANKET),count(Part.W),
                heating,cold,count(Part.CS)>0,count(Part.TWIST)>0,design==FusionDesign.MIRROR&&ready(),
                ready(),design==FusionDesign.MIRROR?10:1);
        return new FusionFacilityScanner.ScanResult(spec,at(-w/2,0,0),scale==null?at(0,h/2,d/2):at(0,sectional && design==FusionDesign.RFP?1:scale.mid(design),scale.center()),1);
    }
}
