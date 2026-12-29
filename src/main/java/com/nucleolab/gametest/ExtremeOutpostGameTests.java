package com.nucleolab.gametest;

import com.nucleolab.collider.*;
import com.nucleolab.expedition.*;
import com.nucleolab.expedition.Polar.Gear;
import com.nucleolab.field.*;
import com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity;
import com.nucleolab.physics.fusionlab.McfFacilitySimulator;
import com.nucleolab.radiation.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import com.nucleolab.frontier.FrontierContent;
import com.nucleolab.grid.*;
import com.nucleolab.grid.Pack;
import com.nucleolab.guide.ConstructionBook;
import com.nucleolab.physics.expedition.RadiantBus;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ExtremeOutpostGameTests {
    private static ItemStack pack(int n){
        var pack=Grid.PACK.toStack();
        Pack.set(pack,n);
        return pack;
    }
    private static class Garage implements AutoCloseable {
        final ServerLevel l;
        final LabTestPlayer owner;
        final KiloDock dock;
        final Rover car;
        final Outpost out;
        final BlockPos origin;
        final GameTestHelper h;
        final Direction d;
        Garage(GameTestHelper h,int height,Direction d){
            this.h=h;
            this.d=d;
            l=h.getLevel();
            owner=new LabTestPlayer(l);
            origin=h.absolutePos(new BlockPos(5,2,5)).atY(height);
            owner.setGameMode(GameType.SURVIVAL);
            owner.setPos(origin.getBottomCenter());
            owner.setYRot(d.toYRot());
            for(int x=-20;x<=20;x+=5)for(int z=-20;z<=20;z+=5)l.getChunkAt(origin.offset(x,0,z));
            var root=origin.relative(d,14).above();
            var path=origin.relative(d,10).above(2);
            l.setBlockAndUpdate(path,Blocks.CHEST.defaultBlockState());
            h.assertTrue(EndToEndMvpGameTests.run(owner,"demo extreme_outpost")==0
                    &&l.isEmptyBlock(root)&&l.getBlockState(path).is(Blocks.CHEST),"Obstructed bay "+d);
            l.removeBlock(path,false);
            h.assertTrue(EndToEndMvpGameTests.run(owner,"demo extreme_outpost")==1,"Demo build "+d);
            dock=(KiloDock)l.getBlockEntity(root);
            out=(Outpost)l.getBlockEntity(dock.terminal());
            var cars=l.getEntitiesOfClass(Rover.class,new AABB(dock.garage()).inflate(1));
            h.assertTrue(cars.size()==1,"Rover not deployed "+d);
            car=cars.getFirst();
            owner.setPos(root.relative(d.getOpposite(),2).getBottomCenter());
            h.assertTrue(dock.fuel()==RadiantBus.ROD_FE&&car.charge()==20000&&out.charge()==9000,"Cold start "+d);
        }
        void service(Gear gear){
            var item=gear.item.toStack();
            owner.setItemInHand(MAIN_HAND,item);
            var p=dock.getBlockPos();
            var hit=new BlockHitResult(p.getCenter(),d.getOpposite(),p,false);
            owner.gameMode.useItemOn(owner,l,item,MAIN_HAND,hit);
            h.assertTrue(car.has(gear)&&item.isEmpty(),"Not fitted "+gear);
        }
        void tick(){
            // Same game tick cannot pay twice. Reopen the preceding dispatch window explicitly.
            var data=dock.saveWithFullMetadata(l.registryAccess());
            data.putLong("settled",l.getGameTime()-10);
            dock.loadWithComponents(data,l.registryAccess());
            var p=dock.getBlockPos();
            l.getBlockState(p).tick(l,p,l.random);
            l.getBlockState(p).tick(l,p,l.random);
        }
        @Override public void close(){
            if(car.isVehicle())car.ejectPassengers();
            car.discard();
            for(var p:BlockPos.betweenClosed(origin.offset(-18,0,-18),origin.offset(18,9,18)))
                if(!l.isEmptyBlock(p))l.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            for(var item:l.getEntitiesOfClass(ItemEntity.class,new AABB(origin).inflate(20,8,20)))item.discard();
            owner.close();
        }
    }

    @GameTest(template="lab",batch="polar_demo",timeoutTicks=500)
    public static void fourDocksMatchProjectedDomeAndStopOnMissingOrShadedFins(GameTestHelper h){
        int y=194;
        for(var d:Direction.Plane.HORIZONTAL)try(var g=new Garage(h,y+=12,d)){
            var bay=g.dock;
            var plan=DockPlan.of(d);
            var f=plan.inspect(g.l,bay.getBlockPos());
            h.assertTrue(f.complete()&&f.faces()==40,"View factor "+f);
            var blueprint=ConstructionBook.get("extreme").layout(d);
            var root=blueprint.cells.stream().filter(c->c.state().is(Polar.PLANT.get())).findFirst().orElseThrow();
            var zero=bay.getBlockPos().subtract(root.pos());
            for(var cell:blueprint.cells)h.assertTrue(com.nucleolab.guide.Survey.matches(cell.state(),
                    g.l.getBlockState(zero.offset(cell.pos()))),"Blueprint mismatch "+d+" "+cell.pos());
            g.tick();
            h.assertTrue(bay.output()==10000&&bay.generated()==200&&g.out.charge()==9200,"Dispatch "+d+" "+bay.output()+"/"+bay.generated()+"/"+g.out.charge());
            var fins=blueprint.cells.stream().filter(c->c.state().is(Polar.FIN.get())).toList();
            h.assertTrue(fins.size()==20,"Panel count");
            var p=zero.offset(fins.getFirst().pos());
            var state=g.l.getBlockState(p);
            g.l.setBlockAndUpdate(p,state.setValue(HORIZONTAL_FACING,d));
            g.tick();
            h.assertTrue(bay.output()==0&&bay.generated()==200&&plan.inspect(g.l,bay.getBlockPos()).problem().equals(p),
                    "Incorrect facing should locate wing");
            g.l.removeBlock(p,false);
            g.tick();
            h.assertTrue(bay.generated()==200&&!g.l.getBlockState(bay.getBlockPos()).getValue(LIT),"Missing wing");
            g.l.setBlockAndUpdate(p,state);
            for(var panel:fins)for(int dz:new int[]{-1,1})g.l.setBlockAndUpdate(zero.offset(panel.pos()).relative(d,dz),
                    Blocks.STONE.defaultBlockState());
            g.tick();
            h.assertTrue(bay.faces()==0&&bay.output()==0&&bay.generated()==200,"Heat without sink");
            for(var panel:fins)for(int dz:new int[]{-1,1})g.l.removeBlock(zero.offset(panel.pos()).relative(d,dz),false);
            g.tick();
            h.assertTrue(bay.generated()==400&&bay.fuel()==RadiantBus.ROD_FE-400&&g.out.charge()==9400,"Restart");
            var data=bay.saveWithFullMetadata(g.l.registryAccess());
            data.putInt("reserve",0);
            bay.loadWithComponents(data,g.l.registryAccess());
            g.tick();
            h.assertTrue(g.out.charge()==9400&&bay.output()==0&&bay.generated()==400,"An empty reactor filled the drawer");
            data.putInt("reserve",7);
            bay.loadWithComponents(data,g.l.registryAccess());
            g.tick();
            h.assertTrue(g.out.charge()==9407&&bay.generated()==407&&bay.fuel()==0,"Final partial charge");
            g.tick();
            h.assertTrue(g.out.charge()==9407,"Empty fuel repeated a transfer");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="polar_tools")
    public static void workshopObstructionPrivateRightsTwoSeatsAndNoDoubleSalvage(GameTestHelper h){
        try(var g=new Garage(h,244,Direction.NORTH);var peer=new LabTestPlayer(g.l)){
            var root=g.dock.getBlockPos();
            peer.setPos(root.south().getBottomCenter());
            var kit=Gear.DISH.item.toStack();
            var over=g.dock.garage().north().above().east();
            g.l.setBlockAndUpdate(over,Blocks.STONE.defaultBlockState());
            h.assertFalse(g.dock.service(g.owner,kit)||kit.isEmpty(),"Overhead dish clipped");
            g.l.removeBlock(over,false);
            g.owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(g.owner,root)&&!Access.write(peer,g.dock.terminal())
                    &&!g.dock.service(peer,kit)&&!kit.isEmpty(),"Team perimeter or install bypass");
            g.owner.setShiftKeyDown(false);
            h.assertTrue(!g.out.supply(null).canExtract(),"Private anonymous FE");
            for(var gear:Gear.values())g.service(gear);
            h.assertTrue(g.out.charge()==8600&&g.car.attachmentCount()==4,"Unfunded or missing fit");
            h.assertFalse(g.dock.service(g.owner,kit)||kit.isEmpty(),"Duplicate mount");
            h.assertTrue(g.owner.startRiding(g.car)&&peer.startRiding(g.car),"Two seats");
            for(var user:List.of(g.owner,peer)){
                user.tickCount=20;
                RadiationField.tick(new PlayerTickEvent.Post(user));
                var dose=user.getData(RadiationContent.RADIATION).rate();
                var unshielded=RadiationField.at(g.l,new com.nucleolab.physics.radiation.Vec3d(
                        user.getX(),user.getY()+1,user.getZ()));
                h.assertTrue(Math.abs(dose.total()-RadiantBus.shell(unshielded).total())<1e-8
                        &&dose.total()<unshielded.total(),"Cabin must cover both seats");
            }
            h.assertFalse(g.dock.service(g.owner,ItemStack.EMPTY),"Dismantled occupied vehicle");
            g.car.ejectPassengers();
            g.owner.setPos(root.south().getBottomCenter());
            var tag=g.car.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            g.car.load(tag);
            h.assertTrue(g.car.attachmentCount()==4&&g.dock.service(g.owner,ItemStack.EMPTY)
                    &&!g.car.has(Gear.JET)&&g.car.attachmentCount()==3,"Reverse order after reload");
            g.car.getParts()[2].hurt(g.l.damageSources().generic(),6);
            g.car.kill();
            var items=g.l.getEntitiesOfClass(ItemEntity.class,new AABB(g.dock.garage()).inflate(3));
            for(var gear:Gear.values()){
                int n=g.owner.getInventory().countItem(gear.item.get());
                for(var item:items)if(item.getItem().is(gear.item.get()))n+=item.getItem().getCount();
                h.assertTrue(n==1,"Lost or copied "+gear+" x"+n);
            }
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="polar_plasma",timeoutTicks=250)
    public static void sparcRunsWithAndWithoutCalibratorsAtThePhysicalPanel(GameTestHelper h){
        var l=h.getLevel();
        var origin=h.absolutePos(new BlockPos(24,1,4));
        try(var player=new LabTestPlayer(l)){
            player.setYRot(0);
            player.setPos(origin.getBottomCenter());
            h.assertTrue(EndToEndMvpGameTests.run(player,"demo sparc_tokamak")==1,"SPARC setup");
        }
        var p=origin.offset(0,1,5);
        var reactor=(FusionFacilityControllerBlockEntity)l.getBlockEntity(p);
        var s=l.getBlockState(p);
        var ticker=s.getTicker(l,reactor.getType());
        h.assertTrue(reactor.spec().ready()&&ticker!=null,"Live coils");
        var available=new ArrayList<BlockPos>();
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)if(l.isEmptyBlock(p.offset(x,0,z)))available.add(p.offset(x,0,z));
        h.assertTrue(available.size()>=2,"Exhibits must physically fit");
        for(int step=0;step<3;step++){
            if(step==1){
                l.setBlockAndUpdate(available.getFirst(),Polar.CORE.get().defaultBlockState().setValue(LIT,true));
                l.setBlockAndUpdate(available.get(1),Polar.PLATE.get().defaultBlockState().setValue(LIT,true));
            }
            if(step==2)l.removeBlock(available.getFirst(),false);
            int before=reactor.energy().getEnergyStored();
            tickMachine(l,s,reactor);
            int delta=before-reactor.energy().getEnergyStored();
            int full=McfFacilitySimulator.wallPlugFePerTick(reactor.state());
            h.assertTrue(delta>0&&delta==(step==1?RadiantBus.demand(full):full),"SPARC "+step+" debit "+delta+" / "+full);
        }
        h.succeed();
    }

    @SuppressWarnings("unchecked")
    private static <T extends net.minecraft.world.level.block.entity.BlockEntity> void tickMachine(
            ServerLevel l,BlockState s,T be){
        var type=(net.minecraft.world.level.block.entity.BlockEntityType<T>)be.getType();
        s.getTicker(l,type).tick(l,be.getBlockPos(),s,be);
    }

    @GameTest(template="lab",batch="polar_drive")
    public static void automaticCoreAndDistantSurveySpendOnceAndRepairAfterReload(GameTestHelper h){
        try(var g=new Garage(h,226,Direction.NORTH)){
            g.service(Gear.ARM);
            g.service(Gear.DISH);
            var road=g.origin.south(19).above();
            for(var p:BlockPos.betweenClosed(road.offset(-3,-1,-2),road.offset(3,-1,3)))
                g.l.setBlock(p,Blocks.COBBLED_DEEPSLATE.defaultBlockState(),18);
            g.car.setPos(road.getBottomCenter());
            g.owner.setPos(road.east(2).getBottomCenter());
            h.assertTrue(g.owner.startRiding(g.car),"Boarding");
            var card=Expedition.SLATE.toStack();
            g.owner.setItemInHand(MAIN_HAND,card);
            card.use(g.l,g.owner,MAIN_HAND);
            card.use(g.l,g.owner,MAIN_HAND);
            h.assertTrue(g.dock.lastPoint()!=null&&g.dock.lastPoint().equals(Transect.read(card).points().getFirst())
                    &&g.out.charge()==8760,"Uplink must settle one actual reading");
            Vec3 probe=road.getBottomCenter().add(0,.06,1.68);
            h.assertFalse(java.util.Arrays.stream(g.car.getParts()).anyMatch(part->part.getBoundingBox().contains(probe)),
                    "Stowed auger should leave space below the bit");
            for(int i=0;i<8;i++)g.car.tick();
            h.assertTrue(g.car.drilling()&&java.util.Arrays.stream(g.car.getParts()).anyMatch(part->part.getBoundingBox().contains(probe)),
                    "Lowered auger missing at the rock face");
            for(int i=8;i<120;i++)g.car.tick();
            h.assertFalse(g.car.drilling()||java.util.Arrays.stream(g.car.getParts()).anyMatch(part->part.getBoundingBox().contains(probe)),
                    "Drill must retract after coring");
            h.assertTrue(g.owner.getInventory().countItem(Polar.CHIP.get())==1&&g.car.charge()==20000-24-480,
                    "Drill or duplicate charge "+g.car.charge());
            var data=g.dock.saveWithFullMetadata(g.l.registryAccess());
            g.dock.loadWithComponents(data,g.l.registryAccess());
            h.assertTrue(g.dock.lastPoint().equals(Transect.read(card).points().getFirst()),"Observation lost");
            g.owner.stopRiding();
            for(var p:BlockPos.betweenClosed(road.offset(-3,-1,-2),road.offset(3,-1,3)))g.l.removeBlock(p,false);
        }
        h.succeed();
    }

    private static void paired(ServerLevel l,BlockPos p){
        l.setBlockAndUpdate(p.north().west(),Polar.CORE.get().defaultBlockState().setValue(LIT,true));
        l.setBlockAndUpdate(p.north().east(),Polar.PLATE.get().defaultBlockState().setValue(LIT,true));
    }
    @GameTest(template="lab",batch="polar_lab")
    public static void sealedExhibitsSurviveDropsAndOnlyRealPairsLowerBothHepsLines(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,2,4));
        for(var station:List.of(Field.NANO,Field.CDI)){
            l.setBlockAndUpdate(p,station.get().defaultBlockState());
            var unit=(ProcessUnit)l.getBlockEntity(p);
            var port=unit.automation();
            paired(l,p);
            h.assertTrue(unit.port().receiveEnergy(120,false)==120&&port.insertItem(0,Polar.CHIP.toStack(),false).isEmpty(),"Feed");
            for(int i=0;i<20;i++)unit.tick();
            h.assertTrue(unit.port().getEnergyStored()==0&&port.extractItem(1,1,false).is(Field.TAIL.get()),"HEPS saving");
            var point=p.north().east();
            var loot=Block.getDrops(l.getBlockState(point),l,point,null);
            h.assertTrue(loot.size()==1&&Polar.full(loot.getFirst()),"Lost sealed plate on break");
            l.setBlockAndUpdate(point,Polar.PLATE.get().defaultBlockState());
            h.assertTrue(!Polar.paired(l,p)&&unit.port().receiveEnergy(120,false)==120
                    &&port.insertItem(0,Polar.CHIP.toStack(),false).isEmpty(),"Empty case bypass");
            for(int i=0;i<21;i++)unit.tick();
            h.assertTrue(unit.port().getEnergyStored()==120&&port.getStackInSlot(1).isEmpty(),"Free HEPS cycle");
            unit.port().receiveEnergy(40,false);
            for(int i=0;i<20;i++)unit.tick();
            h.assertTrue(unit.port().getEnergyStored()==0&&port.extractItem(1,1,false).is(Field.TAIL.get()),"Full debit");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="polar_lab")
    public static void handFedCoresUseTheSameMeterAsAutomation(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,2,4));
        try(var player=new LabTestPlayer(l)){
            player.setGameMode(GameType.SURVIVAL);
            player.setPos(p.south(2).getBottomCenter());
            for(var station:List.of(Field.NANO,Field.CDI)){
                l.setBlockAndUpdate(p,station.get().defaultBlockState());
                var unit=(ProcessUnit)l.getBlockEntity(p);
                var sample=Polar.CHIP.toStack();
                int old=player.getInventory().countItem(Field.TAIL.get());
                unit.port().receiveEnergy(120,false);
                unit.use(player,sample,ItemStack.EMPTY);
                h.assertTrue(!sample.isEmpty()&&unit.port().getEnergyStored()==120
                        &&player.getInventory().countItem(Field.TAIL.get())==old,"Hand-fed core bypassed the meter");
                paired(l,p);
                unit.use(player,sample,ItemStack.EMPTY);
                h.assertTrue(sample.isEmpty()&&unit.port().getEnergyStored()==0&&player.getInventory().countItem(Field.TAIL.get())==old+1,
                        "Hand-fed core failed to use installed calibrators");
                l.removeBlock(p.north().east(),false);
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="polar_lab")
    public static void colliderShowsEffectivePriceAndCannotSpendStaleDiscount(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(5,2,5));
        for(var part:ColliderStructure.layer())l.setBlockAndUpdate(ColliderStructure.at(p,Direction.NORTH,part),part.block().defaultBlockState());
        l.setBlockAndUpdate(p,ColliderContent.CONTROLLER.get().defaultBlockState().setValue(HORIZONTAL_FACING,Direction.NORTH));
        var core=(ColliderControllerBlockEntity)l.getBlockEntity(p);
        var supply=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.DOWN);
        try(var p1=new LabTestPlayer(l)){
            var menu=p1.inspect(core);
            paired(l,p);
            h.assertTrue(menu.value(17)==120&&supply.receiveEnergy(120,false)==120,"Price");
            l.removeBlock(p.north().west(),false);
            h.assertTrue(!menu.clickMenuButton(p1,ColliderControllerBlockEntity.FIRE)&&supply.getEnergyStored()==120,"Stale display");
            paired(l,p);
            h.assertTrue(menu.clickMenuButton(p1,ColliderControllerBlockEntity.FIRE)&&supply.getEnergyStored()==0,"Shot");
        }
        h.succeed();
    }
}
