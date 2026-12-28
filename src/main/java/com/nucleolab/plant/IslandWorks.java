package com.nucleolab.plant;

import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.physics.plant.PlantCycle;
import com.nucleolab.power.PowerContent;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

import static com.nucleolab.plant.PlantContent.*;
import static net.minecraft.world.level.block.Blocks.*;

/** The same local drawings drive placement, fault coordinates and the power bridge. */
final class IslandWorks {
    private final Map<BlockPos,Block> train=new LinkedHashMap<>(), cooler=new LinkedHashMap<>();
    private final Exhibit type;
    private final PlantCycle route;
    private final int length;
    private final boolean extended;
    private int height, stages;
    private final BlockPos outlet;
    private static final Block STEEL=POLISHED_ANDESITE, GRATE=WAXED_EXPOSED_COPPER_GRATE,
            DARK=POLISHED_DEEPSLATE, COPPER=WAXED_CUT_COPPER, WATER=LIGHT_BLUE_STAINED_GLASS;

    IslandWorks(WorkingVessel unit,Map<BlockPos,BlockState> blocks) {
        type=unit.type;
        route=unit.cycle;
        extended=unit.extended;
        length=unit.shaftLength;
        outlet=new BlockPos(4-length,0,-2);
        int tx=unit.inletX, z=type.axis(), sx=unit.turbineX-11;
        // Service aprons are replaceable. Leave the inspection inlays, buried
        // return lines and the air gap above each pad unobstructed.
        for(int x=-8;x<=8;x++)for(int a=-7;a<=7;a++) {
            if(Math.abs(x)+Math.abs(a)>13)continue;
            var tile=Math.abs(x)==8||Math.abs(a)==7?DARK:x%4==0 && a%4==0?SEA_LANTERN:SMOOTH_STONE;
            blocks.putIfAbsent(new BlockPos(sx+x,0,z+a),tile.defaultBlockState());
        }
        for(int x=sx+6;x<=unit.turbineX+2;x++)for(int a=-4;a<=1;a++)
            blocks.putIfAbsent(new BlockPos(x,0,z+a),(a==-4?STEEL:SMOOTH_STONE).defaultBlockState());
        if(route.generates()) {
            for(int i=Math.max(-3,tx-type.radius());i<=length+1;i++)for(int a=-4;a<=2;a++) {
                var b=a==-4 || a==2 ? i%4==0?SEA_LANTERN:DARK:i%4==0?STEEL:SMOOTH_STONE;
                blocks.putIfAbsent(new BlockPos(tx-i,0,unit.supplyZ+a),b.defaultBlockState());
            }
            for(int x=unit.turbineX-3;x<=unit.turbineX+3;x++)for(int a=0;a<=unit.supplyZ-z-4;a++)
                blocks.putIfAbsent(new BlockPos(x,0,z+a),(x==unit.turbineX?STEEL:SMOOTH_STONE).defaultBlockState());
            for(int x=sx-1;x<=sx+1;x++)for(int a=6;a<=10;a++)
                blocks.putIfAbsent(new BlockPos(x,0,z+a),STEEL.defaultBlockState());
            blocks.put(new BlockPos(tx-length,1,unit.supplyZ),DARK.defaultBlockState());
            rotor();
            if(extended&&type==Exhibit.SFR)secondTrain();
            var base=new BlockPos(tx,2,unit.supplyZ);
            train.forEach((p,b)->blocks.put(base.offset(p),b.defaultBlockState()));
            int ex=tx+outlet.getX();
            for(int a=-3;a>=-5;a--) pipe(blocks,ex,2,unit.supplyZ+a);
            for(int a=z+9;a<unit.supplyZ-5;a++)pipe(blocks,ex,2,a);
            for(int y=0;y<=1;y++)pipe(blocks,ex,y,z+9);
            for(int x=Math.min(ex,sx);x<=Math.max(ex,sx);x++)pipe(blocks,x,0,z+9);
            for(int a=1;a<9;a++) pipe(blocks,sx,0,z+a);
            blocks.put(new BlockPos(tx-length,2,unit.supplyZ),PowerContent.BUFFER.get().defaultBlockState());
        }
        switch(route.sink) {
            case NATURAL -> tower();
            case FANS -> cells();
            case DRY -> fins();
            case RADIATOR -> radiator();
            default -> intake();
        }
        sink(0,0,0,CONDENSER_BASIN.get());
        sink(0,1,0,WorkingVessel.marker(type));
        sink(0,2,0,extended?CHISELED_TUFF:CHISELED_TUFF_BRICKS);
        var basin=new BlockPos(sx,0,z);
        cooler.forEach((p,b)->blocks.put(basin.offset(p),b.defaultBlockState()));
    }

    private static void pipe(Map<BlockPos,BlockState> blocks,int x,int y,int z) {
        blocks.put(new BlockPos(x,y,z),COOLANT_PIPE.get().defaultBlockState());
    }
    private void part(int i,int y,int a,Block b) { train.put(new BlockPos(-i,y-2,a),b); }
    private void sink(int x,int y,int z,Block b) {
        height=Math.max(height,y);
        cooler.put(new BlockPos(x,y,z),b);
    }

    private void rotor() {
        Block stripe=switch(type) {
            case PWR, SMR -> BLUE_CONCRETE;
            case BWR, PHWR -> CYAN_CONCRETE;
            case GFR, LFR -> PURPLE_TERRACOTTA;
            case SFR, SCWR -> ORANGE_CONCRETE;
            case MAGNOX, NAVAL -> COPPER;
            default -> RED_TERRACOTTA;
        };
        for(int i=0;i<length;i++) {
            boolean generator=i>=length-4;
            int radius=generator || i==0 || i<length/3 && type!=Exhibit.GFR ? 1:2;
            if(extended&&!generator&&i>0&&i>=length/3){
                int section=(i-length/3)*3/(length-4-length/3);
                if(i==length/3+section*(length-4-length/3)/3)radius=1;
            }
            for(int a=-2;a<=2;a++) part(i,1,a,i%4==0?DARK:STEEL);
            for(int y=-radius;y<=radius;y++)for(int a=-radius;a<=radius;a++) {
                double d=Math.hypot(a,y);
                if(Math.abs(d-radius)>.45)continue;
                part(i,3+y,a,i%4==0?stripe:generator?COPPER:
                        y==0?TURBINE_WINDOW.get():TURBINE_CASING.get());
            }
            if(i>0 && i<length-1) {
                if(generator)part(i,3,0,GENERATOR_COIL.get());
                else if(i%2==0) { part(i,3,0,TURBINE_BLADE.get()); stages++; }
                else part(i,3,0,TURBINE_SHAFT.get());
            } else part(i,3,0,STEEL);
            if(i==length-1)part(i,2,0,TURBINE_CASING.get());
        }
        for(int i=1;i<=length/2;i++)part(i,6,0,type==Exhibit.GFR?GRATE:COPPER);
        for(int i:new int[]{0,length-1})for(int a:new int[]{-2,2}) {
            part(i,2,a,DARK);
            part(i,3,a,SEA_LANTERN);
        }
        if(type==Exhibit.SCWR || type==Exhibit.SFR || type==Exhibit.PHWR)
            for(int a:new int[]{-1,1})for(int i=3;i<=length-6;i++)part(i,5,a,i%3==0?stripe:STEEL);
        if(type==Exhibit.BWR || type==Exhibit.RBMK)
            for(int i:new int[]{3,length/2})for(int a=-2;a<=2;a++)
                part(i,6,a,Math.abs(a)==2?DARK:stripe);
        if(type==Exhibit.VHTR || type==Exhibit.MAGNOX)
            for(int i=1;i<=4;i++)for(int a:new int[]{1,-1})part(i,4,a,GRATE);
        for(int i:new int[]{1,length/2})for(int y=4;y<=5;y++)part(i,y,0,stripe);
        if(type==Exhibit.NAVAL)for(int i=4;i<=8;i++)part(i,3,2,i%2==0?COPPER:DARK);
        if(type==Exhibit.GFR)for(int i=1;i<=4;i++)for(int a=-1;a<=1;a++)
            part(i,5,a,i%2==0?GRATE:STEEL);
        part(0,0,0,WorkingVessel.marker(type));
        part(0,1,0,extended?CHISELED_TUFF:CHISELED_TUFF_BRICKS);
        part(0,2,0,TURBINE_CONTROLLER.get());
        train.put(outlet,COOLANT_PORT.get());
    }

    // A second mechanical train shares the station controller, cooling model
    // and electrical bus. Never clone a controller, capability or source.
    private void secondTrain() {
        int shift=WorkingVessel.SECOND_LINE;
        var first=new LinkedHashMap<>(train);
        first.forEach((p,b)->{
            if(p.getY()< -1)return;
            if(b==TURBINE_CONTROLLER.get()||b==COOLANT_PORT.get())b=STEEL;
            if(p.equals(new BlockPos(0,-1,0)))b=ORANGE_CONCRETE;
            train.put(p.offset(0,0,shift),b);
        });
        for(int i:new int[]{2,length/2}){
            for(int side:new int[]{0,shift})for(int y=6;y<=10;y++)part(i,y,side,COPPER);
            for(int j=1;j<shift;j++)part(i,10,j,j%4==0?STEEL:COPPER);
        }
    }

    static boolean paired(ServerLevel level,BlockPos controller){
        return level.getBlockState(controller.below()).is(CHISELED_TUFF)
                && level.getBlockState(controller.below(2)).is(WorkingVessel.marker(Exhibit.SFR));
    }

    private void tower() {
        int h=type==Exhibit.MAGNOX?15:type==Exhibit.PWR?19:22;
        for(int y=1;y<=h;y++) {
            double radius=3.4+Math.pow((y-h*.68)/(h*.41),2);
            for(int x=-7;x<=7;x++)for(int a=-7;a<=7;a++)
                if(Math.abs(Math.hypot(x,a)-radius)<.61 && (y>2 || (x+a)%2==0))
                    sink(x,y,a,y==h?RED_TERRACOTTA:y<3?STEEL:COOLING_TOWER_SHELL.get());
        }
    }
    private void cells() {
        int count=type==Exhibit.SMR?1:type==Exhibit.LFR?2:3;
        for(int i=0;i<count;i++) {
            int cx=5*i-(count-1)*5/2;
            for(int x=-2;x<=2;x++)for(int a=-2;a<=2;a++) {
                if(Math.max(Math.abs(x),Math.abs(a))==2)
                    for(int y=1;y<6;y++)sink(cx+x,y,a,y==1||y==5?STEEL:GRATE);
                if(Math.hypot(x,a)<2.4)sink(cx+x,6,a,Math.hypot(x,a)>1.5?DARK:
                        x*a==0?COPPER:GRAY_STAINED_GLASS);
            }
        }
    }
    private void fins() {
        for(int x=-6;x<=6;x++) {
            int y0=type==Exhibit.SCWR?4:2;
            for(int s:new int[]{-1,1}) {
                if(x%3==0)for(int y=1;y<y0;y++)sink(x,y,s*3,STEEL);
                for(int a=0;a<=3;a++)sink(x,y0+3-a,s*a,x%3==0?DARK:a==0?COPPER:GRATE);
                sink(x,y0,s*2,GRAY_STAINED_GLASS);
            }
        }
    }
    private void radiator() {
        for(int x=-4;x<=4;x++)for(int y=1;y<=6;y++)
            sink(x,y,0,y%2==0?COPPER:GRATE);
        for(int cx:new int[]{-2,2})for(int x=-2;x<=2;x++)for(int y=-2;y<=2;y++)
            if(Math.hypot(x,y)<2.4)sink(cx+x,4+y,-1,Math.hypot(x,y)>1.5?DARK:
                    x*y==0?STEEL:GRAY_STAINED_GLASS);
        for(int x:new int[]{-3,3})for(int y=1;y<=9;y++)sink(x,y,2,y==9?DARK:BRICKS);
    }
    private void intake() {
        boolean sea=route.sink==PlantCycle.Sink.MARINE;
        int w=sea?4:7, d=route.sink==PlantCycle.Sink.POND?6:sea?2:4;
        for(int x=-w;x<=w;x++)for(int a=-d;a<=d;a++) {
            boolean edge=Math.abs(x)==w||Math.abs(a)==d;
            sink(x,1,a,edge?STEEL:WATER);
            if(edge && x%3==0)sink(x,2,a,SEA_LANTERN);
        }
        for(int s:new int[]{-1,1}) {
            for(int a=-d;a<=1;a++)sink(2*s,2,a,sea?COPPER:DARK);
            for(int y=2;y<=(sea?4:5);y++)sink(2*s,y,1,sea?GRATE:SMOOTH_QUARTZ);
            if(!sea)for(int a=-1;a<=2;a++)for(int x=-4;x<=4;x++)
                sink(x,6,a,route.sink==PlantCycle.Sink.RIVER?BRICKS:CYAN_TERRACOTTA);
        }
        if(route.sink==PlantCycle.Sink.RIVER)for(int x=-6;x<=6;x++)sink(x,2,-3,GRATE);
    }

    private static IslandWorks identify(ServerLevel level,BlockPos marker) {
        var state=level.getBlockState(marker);
        var inlay=level.getBlockState(marker.above());
        if(inlay.is(CHISELED_TUFF_BRICKS)||inlay.is(CHISELED_TUFF))
            for(var t:Exhibit.values())if(state.is(WorkingVessel.marker(t)))
                return (inlay.is(CHISELED_TUFF)?WorkingVessel.of(t):WorkingVessel.shortTrain(t)).island;
        return null;
    }
    private static BlockPos world(BlockPos base,Direction front,BlockPos p) {
        return base.relative(front.getCounterClockWise(),p.getX()).above(p.getY()).relative(front.getOpposite(),p.getZ());
    }
    private static boolean valid(ServerLevel level,BlockPos base,Direction front,Map<BlockPos,Block> map) {
        for(var e:map.entrySet()) {
            var p=world(base,front,e.getKey());
            if(!level.isLoaded(p)||!level.getBlockState(p).is(e.getValue()))return false;
        }
        return true;
    }
    static GiantTurbineStructure.Layout turbine(ServerLevel level,BlockPos pos,Direction facing) {
        var island=identify(level,pos.below(2));
        if(island==null||!island.route.generates())return null;
        var front=facing.getClockWise();
        return new GiantTurbineStructure.Layout(valid(level,pos,front,island.train),5,island.length,
                island.stages,3,List.of(world(pos,front,island.outlet)),
                pos.relative(facing.getOpposite(),island.length/2).above());
    }
    static CoolingTowerStructure.TowerStatus basin(ServerLevel level,BlockPos pos) {
        var island=identify(level,pos.above());
        if(island==null)return null;
        var front=level.getBlockState(pos.above()).getValue(HorizontalDirectionalBlock.FACING);
        boolean ok=false;
        for(int i=0;i<4 && !ok;i++,front=front.getClockWise())ok=valid(level,pos,front,island.cooler);
        return new CoolingTowerStructure.TowerStatus(ok,island.height,island.cooler.size(),4);
    }
}
