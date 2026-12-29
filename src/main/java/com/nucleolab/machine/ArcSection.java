package com.nucleolab.machine;

import com.nucleolab.NucleoLab;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** One cell of a split annulus. Mesh and pick/collision volume are cut from the same
 * radial profile. An open bore is empty space, even on a chunk boundary. */
public sealed class ArcSection extends Block {
    public record Strip(int x,int y,int z,int x2,int y2,int z2,String surface) {}
    public enum Rim {
        SCAN(3,1.49,3.47,"lab_teal",false),
        GANTRY(6,4.05,5.66,"lab_cobalt",false),
        WINDING(4,3.37,4.46,"lab_cobalt",true),
        JACKET(3,2.44,3.25,"lab_cobalt",true),
        CRYO(3,2.15,3.4,"lab_brass",true),
        CROWN(5,4.42,5.48,"lab_teal",true),
        PORT(2,1.06,2.37,"lab_amber",false),
        FLANGE(2,1.05,2.38,"lab_gold",true);
        final int radius;
        final double inner,outer;
        final String color;
        final boolean flat;
        Rim(int radius,double inner,double outer,String color,boolean flat) {
            this.radius=radius;this.inner=inner;this.outer=outer;this.color=color;this.flat=flat;
        }
        private String key(int x,int y){
            return name().toLowerCase(Locale.ROOT)+"_"+(radius+x)+"_"+(radius+y);
        }
        private void cut(int x,int y,List<Strip> strips) {
            int side=flat?8:10;
            for(int v=0;v<16;v+=2) {
                int start=0,previous=-1;
                for(int u=0;u<=16;u+=2) {
                    double a=x+(u-7)/16.,b=y+(v-7)/16.;
                    double r=Math.hypot(a,b);
                    int band=u==16||r<inner||r>outer?-1:
                            r<inner+.15?0:r<inner+.29?1:r>outer-.16?2:
                            Math.abs(Math.sin(12*Math.atan2(b,a)))<.125?3:4;
                    if(band==previous)continue;
                    if(previous>=0) {
                        int h=switch(previous){case 0->side-3;case 1->side-1;case 2->side;case 3->side-2;default->side+1;};
                        String texture=switch(previous) {
                            case 0 -> "lab_carbon";
                            case 1 -> "lab_signal";
                            case 2 -> color;
                            case 3 -> "lab_alloy";
                            default -> "lab_ceramic";
                        };
                        strips.add(flat?new Strip(start,0,14-v,u,h,16-v,texture):
                                new Strip(start,v,0,u,v+2,h,texture));
                    }
                    start=u;previous=band;
                }
            }
        }
        /** Local positive z runs away from the operator. The face points back to the operator. */
        public void place(int cx,int cy,int cz,Direction forward,BiConsumer<BlockPos,BlockState> place) {
            for(int x=-radius;x<=radius;x++)for(int v=-radius;v<=radius;v++) {
                String k=key(x,v);
                if(!CELLS.containsKey(k))continue;
                var p=new BlockPos(cx+x,flat?cy:cy+v,flat?cz+v:cz);
                if(p.getY()<=0||p.getZ()<1)continue;
                place.accept(p,NucleoLab.ARC_SECTION.get().defaultBlockState().setValue(PART,k).setValue(FACE,forward));
            }
        }
    }
    // A shared set of tangent cuts for large roofs and rings. Radius does not
    // enter the block state. The distance field also supplies the collision boxes.
    private static final int ANGLES=8;
    private static String tangent(boolean upright,int step,int offset) {
        return (upright?"truss_":"rail_")+step+"_"+(offset+7);
    }
    private static void profiles(Map<String,List<Strip>> cells) {
        for(boolean up:new boolean[]{true,false}) for(int a=0;a<ANGLES;a++) for(int k=-7;k<=7;k++) {
            double theta=a*Math.PI/ANGLES;
            var parts=new ArrayList<Strip>();
            for(int j=0;j<16;j+=2) {
                int start=0,last=-1;
                for(int i=0;i<=16;i+=2) {
                    double d=Math.abs((i-7)*Math.cos(theta)+(j-7)*Math.sin(theta)+2*k);
                    int band=i==16||d>5.9?-1:d>4.1?0:d<1.35?2:1;
                    if(band==last)continue;
                    if(last>=0) {
                        String texture=switch(last){case 0->"lab_carbon";case 1->"lab_alloy";default->"lab_ceramic";};
                        int t=last==0?3:last==1?2:1;
                        parts.add(up?new Strip(start,j,t,i,j+2,16-t,texture):
                                new Strip(start,t,14-j,i,16-t,16-j,texture));
                    }
                    start=i;last=band;
                }
            }
            if(!parts.isEmpty())cells.put(tangent(up,a,k),List.copyOf(parts));
        }
    }

    /** Coordinates follow the same right / up or forward convention as Rim.place. */
    public static BlockState tangent(Direction forward,boolean upright,double du,double dv,double distance) {
        int step=Math.floorMod((int)Math.round(Math.atan2(dv,du)*ANGLES/Math.PI),2*ANGLES);
        int phase=(int)Math.round(8*distance);
        String key=tangent(upright,step%ANGLES,step>=ANGLES?-phase:phase);
        if(!CELLS.containsKey(key))return null;
        return NucleoLab.ARC_SECTION.get().defaultBlockState().setValue(PART,key).setValue(FACE,forward);
    }
    // The shallow pressure canopy uses quarter-block panes with a continuous
    // overlap at the joints. Thin smoked glass avoids stacking bright edges at the joints.
    private static String canopy(int x,int y,int z) {
        return "canopy_"+(x+7)+"_"+y+"_"+(z+7);
    }
    private static void glass(Map<String,List<Strip>> cells) {
        var pieces=new LinkedHashMap<String,List<Strip>>();
        for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++){
            for(int i=0;i<16;i+=4)for(int k=0;k<16;k+=4){
                double u=x+(i-6)/16.,v=z+(k-6)/16.;
                double r=Math.hypot(u,v);
                if(r>7.05)continue;
                int top=Math.min(64,7+(int)Math.round(60*(1-r*r/50)));
                boolean frame=Math.abs(u-.125)<.1||Math.abs(v-.125)<.1||Math.abs(Math.abs(u)-Math.abs(v))<.1
                        ||r>=1.45&&r<1.7||r>6.86;
                for(int y=(top-6)/16;y<=(top-1)/16;y++){
                    pieces.computeIfAbsent(canopy(x,y,z),key->new ArrayList<>()).add(
                            // North-facing model coordinates: local right is +X, forward is -Z.
                            new Strip(i,Math.max(0,top-6-y*16),12-k,i+4,Math.min(16,top-y*16),16-k,
                                    frame?"lab_navy":"lab_pane"));
                }
            }
        }
        pieces.forEach((name,list)->cells.put(name,List.copyOf(list)));
    }
    public static void dome(Map<BlockPos,BlockState> cells,int spring,int center) {
        for(int x=-7;x<=7;x++)for(int z=-7;z<=7;z++)for(int y=0;y<5;y++){
            var key=canopy(x,y,z);
            if(CELLS.containsKey(key))cells.putIfAbsent(new BlockPos(x,y+spring,z+center),
                    NucleoLab.ARC_SECTION.get().defaultBlockState().setValue(PART,key).setValue(FACE,Direction.SOUTH));
        }
    }

    public static final Map<String,List<Strip>> CELLS;
    static {
        var profiles=new LinkedHashMap<String,List<Strip>>();
        for(var rim:Rim.values())for(int x=-rim.radius;x<=rim.radius;x++)for(int y=-rim.radius;y<=rim.radius;y++){
            var list=new ArrayList<Strip>();
            rim.cut(x,y,list);
            if(!list.isEmpty())profiles.put(rim.key(x,y),List.copyOf(list));
        }
        profiles(profiles);
        glass(profiles);
        ClinicMeshes.register(profiles);
        // Survey mast, grounded centre post and wind cups. Sectors face local north.
        profiles.put("mast_foot",List.of(new Strip(2,0,2,14,4,14,"lab_navy"),
                new Strip(4,4,4,12,8,12,"lab_alloy"),new Strip(6,8,6,10,16,10,"lab_amber")));
        profiles.put("mast_post",List.of(new Strip(6,0,6,10,16,10,"lab_alloy")));
        profiles.put("mast_band",List.of(new Strip(6,0,6,10,16,10,"lab_amber"),
                new Strip(5,6,5,11,9,11,"lab_ceramic")));
        profiles.put("mast_head",List.of(new Strip(7,0,7,9,16,9,"lab_alloy"),
                new Strip(0,5,7,16,7,9,"lab_carbon"),new Strip(7,5,0,9,7,16,"lab_carbon"),
                new Strip(5,4,5,11,9,11,"lab_amber"),new Strip(6,14,6,10,16,10,"lab_signal")));
        profiles.put("mast_cup",List.of(new Strip(7,5,8,9,7,16,"lab_carbon"),
                new Strip(4,3,3,12,10,8,"lab_amber"),new Strip(5,4,2,11,9,3,"lab_ceramic")));
        profiles.put("mast_vane",List.of(new Strip(6,0,6,10,16,10,"lab_alloy"),
                new Strip(0,7,7,16,9,9,"lab_navy"),new Strip(0,3,6,5,13,10,"lab_amber")));
        BeamSections.register(profiles);
        CELLS=Collections.unmodifiableMap(profiles);
    }
    public static final Property<String> PART=new Property<>("sector",String.class){
        @Override public Collection<String> getPossibleValues(){return CELLS.keySet();}
        @Override public String getName(String s){return s;}
        @Override public Optional<String> getValue(String s){return CELLS.containsKey(s)?Optional.of(s):Optional.empty();}
    };
    public static final Property<Direction> FACE=BlockStateProperties.HORIZONTAL_FACING;
    private static final Map<BlockState,VoxelShape> SHAPES=new java.util.concurrent.ConcurrentHashMap<>();
    public ArcSection(){super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion());
        var base=defaultBlockState().setValue(FACE,Direction.NORTH);
        registerDefaultState(base.hasProperty(PART)?base.setValue(PART,"scan_3_6"):base);
    }

    // Vanilla builds a transition table to every other value of each property per state.
    // Keep the legacy sector names intact and index the new drawings in small pages.
    public static final class Field extends ArcSection implements SectionNeighbours.Indexed {
        private static final int WIDTH=16;
        private static final List<String> names=List.copyOf(FieldMeshes.SLOTS);
        public static final IntegerProperty PAGE=IntegerProperty.create("page",0,(names.size()-1)/WIDTH);
        public static final IntegerProperty SLOT=IntegerProperty.create("slot",0,WIDTH-1);
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){
            b.add(PAGE,SLOT,FACE);
        }
        static BlockState cell(int index,Direction forward){
            return NucleoLab.FIELD_SECTION.get().defaultBlockState().setValue(PAGE,index/WIDTH)
                    .setValue(SLOT,index%WIDTH).setValue(FACE,forward);
        }
        @Override protected net.minecraft.world.ItemInteractionResult useItemOn(
                net.minecraft.world.item.ItemStack stack,BlockState state,net.minecraft.world.level.Level level,
                BlockPos pos,net.minecraft.world.entity.player.Player player,net.minecraft.world.InteractionHand hand,
                net.minecraft.world.phys.BlockHitResult hit) {
            String id=profile(state);
            if(id.startsWith("field_metric") && (stack.isEmpty() ||
                    stack.getItem() instanceof com.nucleolab.nobel.BlueprintScaleInspectorItem)) {
                if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && !level.isClientSide)
                    player.displayClientMessage(ScaleReference.label(id.substring("field_metric".length(),id.lastIndexOf('_'))),false);
                return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if(id.startsWith("field_heps")||id.startsWith("field_scan")){
                if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer p)
                    p.displayClientMessage(net.minecraft.network.chat.Component.translatable(
                            "beam.nucleolab."+id.substring(6,id.lastIndexOf('_'))),false);
                return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if(id.startsWith("field_panel")){
                if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer p){
                    int unit=id.charAt("field_panel".length())-'0';
                    var desk=FieldMeshes.panelDesk(level,pos,state.getValue(FACE),unit);
                    if(desk!=null&&!p.isSpectator()&&level.mayInteract(p,desk)
                            &&p.distanceToSqr(desk.getCenter())<=64&&level.getBlockEntity(desk) instanceof LabMachine machine)
                        p.openMenu(machine,desk);
                }
                return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if(id.startsWith("field_mass_")){
                if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer p){
                    var desk=FieldMeshes.massDesk(level,pos,state.getValue(FACE));
                    if(desk!=null&&level.isLoaded(desk)&&level.mayInteract(p,desk)
                            &&level.getBlockEntity(desk) instanceof com.nucleolab.quantum.BindingEnergyBlockEntity bench){
                        var r=bench.evaluate();
                        p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("campus.nucleolab.mass",
                                String.format(java.util.Locale.ROOT,"%+.2f",r.qValueMeV()),
                                String.format(java.util.Locale.ROOT,"%+.3f",r.massDefectMilliU())));
                    }else p.sendSystemMessage(net.minecraft.network.chat.Component.translatable("campus.nucleolab.no_mass"));
                }
                return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if(id.startsWith("field_cart_")){
                if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer p){
                    var f=state.getValue(FACE);
                    var cart=id.endsWith("_1")?pos.below():pos;
                    var dest=cart.relative(f.getClockWise(),3);
                    boolean moved=level.isLoaded(dest)&&level.getBlockEntity(dest) instanceof com.nucleolab.accelerator.HotCellBlockEntity cell
                            &&cell.unloadCart(cart,f,p);
                    p.sendSystemMessage(net.minecraft.network.chat.Component.translatable(moved?"campus.nucleolab.moved":"campus.nucleolab.blocked"));
                }
                return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
            }
            if(!id.startsWith("field_pulsemeter_"))return super.useItemOn(stack,state,level,pos,player,hand,hit);
            if(hand==net.minecraft.world.InteractionHand.MAIN_HAND && player instanceof net.minecraft.server.level.ServerPlayer p)
                com.nucleolab.oncology.ClinicalBay.measure(p,id.endsWith("_1")?pos.below():pos,state.getValue(FACE));
            return net.minecraft.world.ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        private static String profile(BlockState s){
            int index=s.getValue(PAGE)*WIDTH+s.getValue(SLOT);
            return names.get(index<names.size()?index:0);
        }
    }
    public static boolean canonical(BlockState s){
        if(!(s.getBlock() instanceof Field))return s.getBlock() instanceof ArcSection;
        return s.getValue(Field.PAGE)*Field.WIDTH+s.getValue(Field.SLOT)<Field.names.size();
    }
    public static String key(BlockState s){
        return s.getBlock() instanceof Field?Field.profile(s):s.getValue(PART);
    }
    public Map<String,List<Strip>> profiles(){
        return this instanceof Field?FieldMeshes.PROFILES:CELLS;
    }
    @Override protected BlockState rotate(BlockState state,net.minecraft.world.level.block.Rotation rot) {
        return state.setValue(FACE,rot.rotate(state.getValue(FACE)));
    }
    @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext ctx) {
        return com.nucleolab.guide.SectionHint.form(ctx,defaultBlockState().setValue(FACE,ctx.getHorizontalDirection()));
    }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> b){b.add(PART,FACE);}
    private static VoxelShape shape(BlockState state) {
        VoxelShape result=Shapes.empty();
        for(var s:((ArcSection)state.getBlock()).profiles().get(key(state))){
            int x=s.x,z=s.z,x2=s.x2,z2=s.z2;
            var strip=switch(state.getValue(FACE)) {
                case NORTH -> box(x,s.y,z,x2,s.y2,z2);
                case WEST -> box(z,s.y,16-x2,z2,s.y2,16-x);
                case SOUTH -> box(16-x2,s.y,16-z2,16-x,s.y2,16-z);
                default -> box(16-z2,s.y,x,16-z,s.y2,x2);
            };
            result=Shapes.joinUnoptimized(result,strip,net.minecraft.world.phys.shapes.BooleanOp.OR);
        }
        return result.optimize();
    }
    @Override protected VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){
        return SHAPES.computeIfAbsent(s,ArcSection::shape);
    }
}
