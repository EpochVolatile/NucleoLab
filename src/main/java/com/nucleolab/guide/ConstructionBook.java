package com.nucleolab.guide;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.ClimateContent;
import com.nucleolab.command.*;
import com.nucleolab.frontier.*;
import com.nucleolab.fusion.TokamakStructure;
import com.nucleolab.fusionlab.*;
import com.nucleolab.grid.Grid;
import com.nucleolab.hv.LineShape;
import com.nucleolab.machine.*;
import com.nucleolab.metrology.StandardsRoom;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.plant.WorkingVessel;
import com.nucleolab.reactor.*;
import java.util.*;
import java.util.function.BiConsumer;
import net.minecraft.core.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

/** Survey drawings are lazy. Never open a command, access a Level or retain a world in this list. */
public final class ConstructionBook {
    private ConstructionBook() {}
    public static Component text(String key,Object... args){return Component.translatable("draft.nucleolab."+key,args);}
    public enum Shelf { BASIC, SITE, PLANT, FUSION, HALL, CLASS, BENCH }
    public record Sheet(String key,Shelf shelf,Component title,String note,
                        BiConsumer<Direction,Map<BlockPos,BlockState>> draw) {
        public Survey layout(Direction forward){
            if(!forward.getAxis().isHorizontal())throw new IllegalArgumentException("Floor bearing");
            Map<BlockPos,BlockState> plan=new LinkedHashMap<>();
            draw.accept(forward,plan);
            EquipmentBlock.orient(plan);
            // A number of older drawings predate automatic two-cell cabinets.
            var caps=new ArrayList<BlockPos>();
            plan.forEach((p,b)->{if(StationTop.needed(b))caps.add(p.above());});
            for(var p:caps)plan.putIfAbsent(p,NucleoLab.STATION_TOP.get().defaultBlockState());
            return new Survey(plan,forward);
        }
    }
    private static Sheet simple(String name,Shelf shelf,String note,BiConsumer<Direction,Map<BlockPos,BlockState>> draw){
        return new Sheet(name,shelf,text("name."+name),note,draw);
    }
    public static final List<Sheet> ALL=catalogue();
    private static List<Sheet> catalogue(){
        var list=new ArrayList<Sheet>();
        list.add(simple("pool",Shelf.BASIC,"pool",(d,out)->pool(d,out,false)));
        list.add(simple("cycle",Shelf.BASIC,"pool",(d,out)->pool(d,out,true)));
        list.add(simple("flash",Shelf.BASIC,"flash",(d,out)->{
            var f=d.getOpposite();
            for(int i=0;i<=18;i++)out.put(FlashSuite.offset(i,f),Clinic.FLASH.get().defaultBlockState()
                    .setValue(FlashSuite.FACE,f).setValue(FlashSuite.PART,i));
        }));
        list.add(simple("anchor",Shelf.BASIC,"anchor",ConstructionBook::anchor));
        list.add(simple("furnace",Shelf.BASIC,"furnace",(d,out)->{
            out.put(BlockPos.ZERO,ClimateContent.Kind.FURNACE.get().defaultBlockState());
            var f=d.getOpposite();
            var hub=BlockPos.ZERO.relative(f.getCounterClockWise()).above();
            out.put(hub,facing(Grid.HUB.get(),f));
            out.put(hub.relative(f.getCounterClockWise()),facing(Grid.RACK.get(),f));
            out.put(hub.above(),Grid.BUS.get().defaultBlockState());
            out.put(BlockPos.ZERO.above(2),Grid.BUS.get().defaultBlockState());
            out.put(BlockPos.ZERO.above(),facing(Grid.TAP.get(),f));
        }));
        list.add(simple("dac",Shelf.BASIC,"dac",(d,out)->{
            VillageSchool.drawing(d,true).forEach((p,s)->{
                int x=p.getX()-8,z=p.getZ()-10;
                if(x*x+z*z<=40 && p.getZ()>=4 && !(x==-6&&p.getY()>0))
                    out.put(at(d,p.offset(-8,0,-4)),s);
            });
        }));
        list.add(simple("mini",Shelf.BASIC,"mini",(d,out)->{
            for(int i=0;i<3;i++)for(var p:TokamakStructure.layer(i))
                out.put(TokamakStructure.at(BlockPos.ZERO,d.getOpposite(),p.x(),p.y(),p.z()),
                        facing(p.block(),d.getOpposite()));
            for(int x=1;x<=3;x++)for(int z=1;z<=3;z++)if(x!=2||z!=2)
                out.put(TokamakStructure.at(BlockPos.ZERO,d.getOpposite(),x,1,z),Blocks.AIR.defaultBlockState());
        }));
        list.add(simple("research",Shelf.SITE,"pool",(d,out)->{
            for(var p:GalleryPool.parts())out.put(GalleryPool.at(BlockPos.ZERO,d.getOpposite(),p.x(),p.y(),p.z()),
                    facing(p.block(),d.getOpposite()));
        }));
        for(boolean climate:new boolean[]{true,false})list.add(simple(climate?"climate":"school",Shelf.SITE,"village",
                (d,out)->VillageSchool.drawing(d,climate).forEach((p,s)->out.put(at(d,p),s))));
        list.add(simple("line",Shelf.SITE,"line",(d,out)->{
            var turn=d;
            LineShape.draw(BlockPos.ZERO,LineShape.Kind.PYLON,d.getOpposite(),out::put);
            LineShape.draw(BlockPos.ZERO.relative(turn,40),LineShape.Kind.PYLON,d.getOpposite(),out::put);
        }));
        for(var k:LineShape.Kind.values())if(k!=LineShape.Kind.PYLON)list.add(new Sheet("hv_"+k.name(),Shelf.SITE,
                com.nucleolab.hv.HighVoltage.block(k).getName(),"foot",
                (d,out)->LineShape.draw(BlockPos.ZERO,k,d.getOpposite(),out::put)));
        for(var type:VesselGallery.Exhibit.values())list.add(new Sheet(type.id,Shelf.PLANT,
                Component.literal(type.name()+" · "+type.displayName()),"plant",(d,out)->{
            var unit=WorkingVessel.of(type);
            unit.construction().keySet().forEach(p->out.put(at(d,p),unit.oriented(p,d)));
        }));
        for(var design:FusionDesign.values())list.add(new Sheet(design.id,Shelf.FUSION,Component.literal(design.label),
                "fusion",(d,out)->FusionHall.draw(design,d,out)));
        for(boolean hall:new boolean[]{true,false})for(var kind:MonumentalKind.values())
            list.add(new Sheet((hall?"hall_":"class_")+kind.id,hall?Shelf.HALL:Shelf.CLASS,
                    Component.translatable("ui2.nucleolab.mono."+kind.id),hall?"hall":"class",(d,out)->{
                var drawing=hall?HumanScaleLayout.of(kind):null;
                boolean wing=hall&&drawing!=HumanScaleLayout.prior(kind);
                var parts=hall?drawing.blocks():MonumentalLayout.of(kind).blocks();
                parts.forEach((p,s)->out.put(at(d,p),wing?ResearchCampus.oriented(s,d)
                        :MonumentalDemoBuilder.oriented(parts,p,s,d,hall)));
            }));
        net.minecraft.core.registries.BuiltInRegistries.BLOCK.stream()
                .filter(b->b instanceof FloorInstrumentBlock).map(b->(FloorInstrumentBlock)b)
                .sorted(Comparator.comparing(FloorInstrumentBlock::equipmentId)).forEach(b->{
            list.add(new Sheet("bench_"+b.equipmentId(),Shelf.BENCH,b.getName(),"bench",(d,out)->{
                var face=d.getOpposite();
                for(var c:InstrumentLayout.of(b.equipmentId()).values())out.put(c.delta(face),
                        c.offset.equals(BlockPos.ZERO)?b.defaultBlockState().setValue(FloorInstrumentBlock.MODE,
                                FloorInstrumentBlock.Mode.facing(face)):InstrumentSection.state(c,face));
            }));
        });
        list.add(simple("extreme",Shelf.SITE,"extreme",com.nucleolab.expedition.DockPlan::blueprint));
        com.nucleolab.engineering.Precision.drawings(list);
        list.add(simple("science_museum",Shelf.SITE,"museum",com.nucleolab.command.ScienceMuseum::draw));
        list.add(simple("xfel_facility",Shelf.SITE,"xfel",com.nucleolab.xfel.PhotonHall::draw));
        list.add(simple("orbital_station",Shelf.SITE,"orbit",com.nucleolab.orbital.FlightPlan::draw));
        return List.copyOf(list);
    }
    public static Sheet get(String key){
        return ALL.stream().filter(s->s.key.equals(key)).findFirst().orElseThrow();
    }
    private static void pool(Direction d,Map<BlockPos,BlockState> out,boolean power){
        for(int layer=0;layer<(power?4:3);layer++)for(var p:PoolBlueprint.layer(layer))
            out.put(PoolStructure.at(BlockPos.ZERO,d.getOpposite(),3,p.x(),p.y(),p.z()),facing(p.block(),d.getOpposite()));
        out.put(PoolStructure.at(BlockPos.ZERO,d.getOpposite(),3,1,3,1),Blocks.AIR.defaultBlockState());
    }
    private static BlockState facing(Block b,Direction f){
        var s=b.defaultBlockState();
        return s.hasProperty(HORIZONTAL_FACING)?s.setValue(HORIZONTAL_FACING,f):s;
    }
    private static BlockPos at(Direction d,BlockPos p){return StandardsRoom.at(BlockPos.ZERO,d,p);}
    private static void anchor(Direction d,Map<BlockPos,BlockState> out){
        var f=d.getOpposite();
        var axis=f.getClockWise();
        var hub=BlockPos.ZERO.above();
        out.put(hub,facing(Grid.HUB.get(),f));
        out.put(hub.relative(axis,-1),facing(Grid.RACK.get(),f));
        for(int i=0;i<=3;i++)out.put(hub.relative(axis,i).above(),Grid.BUS.get().defaultBlockState());
        out.put(hub.relative(axis,3),facing(Grid.TAP.get(),f));
        out.put(hub.relative(axis,3).below(),Grid.ANCHOR.get().defaultBlockState());
    }
}
