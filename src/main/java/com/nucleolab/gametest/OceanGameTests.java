package com.nucleolab.gametest;

import com.nucleolab.museum.Archive;
import com.nucleolab.museum.Piece;

import com.nucleolab.accelerator.*;
import com.nucleolab.detector.DetectorContent;
import com.nucleolab.expedition.DriveInput;
import com.nucleolab.field.Field;
import com.nucleolab.field.ProcessUnit;
import com.nucleolab.grid.*;
import com.nucleolab.isotope.*;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.ocean.*;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.ocean.OceanModel;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.team.Access;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.ocean.SeaLab.*;
import static net.minecraft.world.InteractionHand.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class OceanGameTests {
    private static final class Sea implements AutoCloseable {
        final GameTestHelper h;
        final ServerLevel l;
        final BlockPos surface,base;
        final LabTestPlayer captain,mate;
        Sea(GameTestHelper h){
            this.h=h;l=h.getLevel();surface=h.absolutePos(new BlockPos(9,21,9));base=surface.below(17);
            for(var p:BlockPos.betweenClosed(surface.offset(-7,-1,-7),surface.offset(7,0,7)))water(p);
            captain=new LabTestPlayer(l);mate=new LabTestPlayer(l);
            for(var p:List.of(captain,mate)){
                p.setGameMode(GameType.SURVIVAL);
                p.setPos(surface.west(3).above().getBottomCenter());
            }
        }
        void water(BlockPos p){l.setBlock(p,Blocks.WATER.defaultBlockState(),18);}
        void column(BlockPos p){
            l.setBlock(p.below(),Blocks.GRAVEL.defaultBlockState(),18);
            l.setBlock(p.below(2),Blocks.STONE.defaultBlockState(),18);
            for(int i=0;i<18;i++)water(p.above(i));
        }
        ItemStack battery(){return Isotopes.cell(SourceLot.create(Isotope.NICKEL,l.getGameTime(),1));}
        Icebreaker launch(Direction direction,int energy){
            var kit=HULL.toStack();
            var boat=Icebreaker.launch(captain,surface,direction.toYRot(),kit);
            h.assertTrue(boat!=null&&kit.isEmpty(),"Launch "+direction);
            var item=Grid.PACK.toStack();Pack.set(item,energy);
            captain.setItemInHand(MAIN_HAND,item);
            boat.interact(captain,MAIN_HAND);
            h.assertTrue(item.isEmpty()&&boat.equipped()&&boat.charge()==energy,"Drawer balance");
            captain.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            return boat;
        }
        OpticalLine deploy(BlockPos p){
            column(p);
            var kit=LINE.toStack();var cell=battery();
            var lot=SourceLot.read(cell);
            h.assertTrue(Mooring.install(captain,p,kit,cell)&&kit.isEmpty()&&cell.isEmpty(),"Deploy from the winch");
            var sensor=(OpticalLine)l.getBlockEntity(p);
            h.assertTrue(lot.equals(sensor.lot()),"Battery ID and date changed");
            return sensor;
        }
        @Override public void close(){
            captain.stopRiding();mate.stopRiding();captain.close();mate.close();
        }
    }

    @GameTest(template="ocean")
    public static void fourHeadingsConsumeOneHullAndPreserveStoredEnergy(GameTestHelper h){
        try(var s=new Sea(h)){
            for(var d:Direction.Plane.HORIZONTAL){
                var ship=s.launch(d,506);
                var obstruction=HULL.toStack();
                h.assertTrue(Icebreaker.launch(s.captain,s.surface,d.toYRot(),obstruction)==null&&!obstruction.isEmpty(),"Ship overlap");
                s.captain.setItemInHand(MAIN_HAND,PlantContent.FUEL_NAVAL_COMPACT.toStack());
                ship.interact(s.captain,MAIN_HAND);
                for(int j=0;j<17;j++)ship.tick();
                h.assertTrue(ship.reserve()+ship.charge()==OceanModel.BURN+506 && ship.charge()==778,"Power book");
                s.captain.setItemInHand(MAIN_HAND,ItemStack.EMPTY);s.captain.setShiftKeyDown(true);
                int before=s.captain.getInventory().countItem(HULL.get());
                ship.interact(s.captain,MAIN_HAND);
                h.assertTrue(!ship.equipped()&&!ship.isRemoved(),"Remove drawer before packing");
                s.captain.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
                ship.interact(s.captain,MAIN_HAND);ship.interact(s.captain,MAIN_HAND);
                h.assertTrue(ship.isRemoved()&&s.captain.getInventory().countItem(HULL.get())==before+1,"Exactly one recovered hull");
                s.captain.setShiftKeyDown(false);
                s.captain.getInventory().clearContent();
            }
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void crewCannotInjectAHelmOrderAndLossOfRightsStopsIt(GameTestHelper h){
        try(var s=new Sea(h);var third=new LabTestPlayer(s.l)){
            var b=s.launch(Direction.SOUTH,1000);
            h.assertTrue(s.captain.startRiding(b)&&s.mate.startRiding(b)&&!third.startRiding(b),"Exactly two seats");
            var ahead=new DriveInput(b.getId(),1,0,false);
            h.assertFalse(ahead.apply(s.mate)||new DriveInput(b.getId(),2,0,false).apply(s.captain)
                    ||new DriveInput(b.getId()+1,1,0,false).apply(s.captain),"Forged control");
            h.assertTrue(ahead.apply(s.captain),"Captain");
            var origin=b.position();b.tick();
            h.assertTrue(b.getZ()>origin.z&&b.charge()<1000,"Thrust");
            s.captain.stopRiding();
            b.tick();
            h.assertTrue(b.speed()==0&&!ahead.apply(s.captain)&&ahead.apply(s.mate),"Helm did not transfer");
            s.captain.setShiftKeyDown(true);Access.key(s.captain,b);s.captain.setShiftKeyDown(false);
            b.tick();
            h.assertTrue(!s.mate.isPassenger()&&b.speed()==0&&!ahead.apply(s.mate),"Access revoked while seated");
            b.discard();
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void protectedIceAndCancelledBreakSurviveACutButAnOpenFloeDoesNot(GameTestHelper h){
        h.setBiome(net.minecraft.world.level.biome.Biomes.FROZEN_OCEAN);
        try(var s=new Sea(h)){
            var ship=s.launch(Direction.SOUTH,4000);
            h.assertTrue(s.captain.startRiding(ship),"Helm");
            var bow=s.surface.south(4);
            var cut=new DriveInput(ship.getId(),1,0,true);
            Runnable push=()->{
                ship.moveTo(s.surface.getBottomCenter(),0,0);
                new DriveInput(ship.getId(),0,0,true).apply(s.captain);ship.tick();
                for(int i=0;i<4;i++){cut.apply(s.captain);ship.tick();}
            };
            s.l.setBlock(bow,Blocks.PACKED_ICE.defaultBlockState(),18);push.run();
            h.assertTrue(ship.opened()==0&&s.l.getBlockState(bow).is(Blocks.PACKED_ICE),"Packed ice");
            s.l.setBlock(bow,Blocks.ICE.defaultBlockState(),18);
            s.l.setBlock(bow.above(),Blocks.LANTERN.defaultBlockState(),18);push.run();
            h.assertTrue(ship.opened()==0&&s.l.getBlockState(bow).is(Blocks.ICE),"Supported lantern");
            s.l.setBlock(bow.above(),Blocks.AIR.defaultBlockState(),18);
            java.util.function.Consumer<BlockEvent.BreakEvent> cancel=e->{
                if(e.getLevel()==s.l&&e.getPos().equals(bow))e.setCanceled(true);
            };
            NeoForge.EVENT_BUS.addListener(cancel);
            try{push.run();}
            finally{NeoForge.EVENT_BUS.unregister(cancel);}
            h.assertTrue(ship.opened()==0&&s.l.getBlockState(bow).is(Blocks.ICE),"Cancelled ice");
            push.run();
            h.assertTrue(ship.opened()==1 && s.l.getBlockState(bow).is(Blocks.WATER)
                    &&s.l.getEntitiesOfClass(ItemEntity.class,new AABB(bow).inflate(1)).isEmpty(),"Open floe did not clear cleanly");
            var snapshot=net.neoforged.neoforge.common.util.BlockSnapshot.create(s.l.dimension(),s.l,bow);
            s.l.setBlock(bow,Blocks.ICE.defaultBlockState(),18);
            NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot,Blocks.WATER.defaultBlockState(),s.mate));
            push.run();
            h.assertTrue(ship.opened()==1&&s.l.getBlockState(bow).is(Blocks.ICE),"Player ice pier");
            ship.discard();
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void steppingOffPrefersThePierOverWaterAndNeverChoosesLava(GameTestHelper h){
        try(var s=new Sea(h)){
            var ship=s.launch(Direction.SOUTH,200);
            h.assertTrue(s.captain.startRiding(ship),"Board to disembark");
            var deck=s.surface.west(2);
            var other=s.surface.east(2);
            s.l.setBlock(deck,Blocks.SPRUCE_PLANKS.defaultBlockState(),18);
            for(int step=0;step<2;step++){
                if(step==1){
                    // Isolate the test fluid. Adjacent seawater turns lava into a safe obsidian pier on placement.
                    for(var d:Direction.values())s.l.setBlock(other.relative(d),Blocks.AIR.defaultBlockState(),18);
                    s.l.setBlock(other,Blocks.LAVA.defaultBlockState(),18);
                }
                h.assertTrue(s.l.getBlockState(other).is(step==0?Blocks.WATER:Blocks.LAVA),"Dismount fixture changed");
                var feet=BlockPos.containing(ship.getDismountLocationForPassenger(s.captain));
                h.assertTrue(feet.equals(deck.above()),"Chose "+feet+" instead of the safe pier "+deck+" step="+step);
            }
            s.water(deck);
            var wetFeet=BlockPos.containing(ship.getDismountLocationForPassenger(s.captain));
            h.assertTrue(s.l.getBlockState(wetFeet.below()).is(Blocks.WATER),"Dismounted over lava");
            ship.discard();
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void surveySeatCanIlluminateButTwoSoundersDoNotDoubleTheLoad(GameTestHelper h){
        try(var s=new Sea(h)){
            s.column(s.base);
            var ship=s.launch(Direction.SOUTH,500);
            h.assertTrue(s.captain.startRiding(ship)&&s.mate.startRiding(ship),"Crew seats");
            s.mate.setItemInHand(MAIN_HAND,PING.toStack());
            for(int i=0;i<10;i++)s.l.tickNonPassenger(ship);
            h.assertTrue(ship.lamp()&&ship.charge()==500-OceanModel.LAMP-2,"Observer searchlight FE="+ship.charge()+" depth="+ship.depth());
            s.captain.setItemInHand(MAIN_HAND,PING.toStack());
            for(int i=0;i<10;i++)s.l.tickNonPassenger(ship);
            h.assertTrue(ship.lamp()&&ship.charge()==500-OceanModel.LAMP-4,"Two searchlights charged twice");
            ship.discard();
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void coveredHullAndAnOverhangingMastPreventLaunch(GameTestHelper h){
        try(var s=new Sea(h)){
            var kit=HULL.toStack();
            for(var d:Direction.Plane.HORIZONTAL){
                var hazard=s.surface.relative(d.getOpposite(),2).above(3);
                s.l.setBlock(hazard,Blocks.OAK_PLANKS.defaultBlockState(),18);
                h.assertTrue(Icebreaker.launch(s.captain,s.surface,d.toYRot(),kit)==null&&!kit.isEmpty(),"Mast clear "+d);
                s.l.removeBlock(hazard,false);
            }
            s.l.setBlock(s.surface.below(),Blocks.STONE.defaultBlockState(),18);
            h.assertTrue(Icebreaker.launch(s.captain,s.surface,0,kit)==null&&!kit.isEmpty(),"A one-deep puddle cannot float it");
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void winchRefusesIntrusionsSpentCellsAndInvalidProducts(GameTestHelper h){
        try(var s=new Sea(h)){
            s.column(s.base);
            var kit=LINE.toStack();var cell=s.battery();
            var old=Isotopes.cell(SourceLot.create(Isotope.NICKEL,0,.01));
            var thermal=Isotopes.cell(SourceLot.create(Isotope.PLUTONIUM,0,1));
            for(var item:List.of(old,thermal,Grid.PACK.toStack(),Field.NI63.toStack())){
                h.assertFalse(Mooring.install(s.captain,s.base,kit,item),"Illegal cell");
                h.assertTrue(!item.isEmpty()&&!kit.isEmpty(),"Input lost");
            }
            for(int j=0;j<=OceanModel.CABLE;j++){
                var at=s.base.above(j);s.l.setBlock(at,Blocks.GLASS.defaultBlockState(),18);
                h.assertFalse(Mooring.install(s.captain,s.base,kit,cell),"Overwrote obstruction "+j);
                h.assertTrue(!kit.isEmpty()&&!cell.isEmpty()&&s.l.getBlockState(at).is(Blocks.GLASS),"Failed transaction");
                s.water(at);
            }
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void cuttingARiserRespectsTheFootLockAndDropsOneOriginalCell(GameTestHelper h){
        try(var s=new Sea(h)){
            var a=s.deploy(s.base);var lot=a.lot();
            s.captain.setShiftKeyDown(true);
            h.assertTrue(Access.key(s.captain,s.base),"Lock anchor");
            var point=s.base.above(4);
            var ev=new BlockEvent.BreakEvent(s.l,point,s.l.getBlockState(point),s.mate);
            h.assertTrue(NeoForge.EVENT_BUS.post(ev).isCanceled(),"Unlocked riser");
            a.service(s.mate,new ItemStack(Items.SHEARS));h.assertTrue(lot.equals(a.lot()),"Stolen module");
            s.l.destroyBlock(point,true);
            var drops=s.l.getEntitiesOfClass(ItemEntity.class,new AABB(s.base).inflate(2));
            h.assertTrue(drops.size()==2 && drops.stream().filter(e->e.getItem().is(LINE.get())).count()==1 &&
                    drops.stream().filter(e->lot.equals(SourceLot.read(e.getItem()))).count()==1,"Lost or duplicated module "+drops);
            for(int i=0;i<=OceanModel.CABLE;i++)h.assertTrue(s.l.getBlockState(s.base.above(i)).is(Blocks.WATER),"Dry gap "+i);
        }
        h.succeed();
    }

    @GameTest(template="ocean")
    public static void strandedShipStopsItsWinchLampAndHelm(GameTestHelper h){
        try(var s=new Sea(h)){
            s.column(s.base);
            var ship=s.launch(Direction.SOUTH,1000);
            h.assertTrue(s.captain.startRiding(ship),"Board dry interlock test");
            s.captain.setItemInHand(MAIN_HAND,PING.toStack());
            for(int i=0;i<10;i++)s.l.tickNonPassenger(ship);
            h.assertTrue(ship.lamp() && ship.depth()==18,"Initial wet reading");
            int fe=ship.charge();
            s.l.setBlock(s.surface.north(2).below(),Blocks.STONE.defaultBlockState(),18);
            for(int i=0;i<10;i++)s.l.tickNonPassenger(ship);
            h.assertTrue(ship.state()==Icebreaker.State.DRY && !ship.lamp() && ship.depth()==0
                    && ship.charge()==fe,"A grounded vessel must drop the echo and save its charge");
            var line=LINE.toStack();
            s.captain.setItemInHand(MAIN_HAND,line);
            s.captain.setItemInHand(OFF_HAND,s.battery());
            ship.winch(s.captain,true);
            h.assertTrue(ship.charge()==fe && !line.isEmpty() && s.l.getBlockState(s.base).is(Blocks.WATER),
                    "A grounded vessel deployed a line");
            ship.discard();
        }
        h.succeed();
    }

    @GameTest(template="ocean",timeoutTicks=100)
    public static void aPoweredLineHasLegibleStatusUntilItsCellIsRecovered(GameTestHelper h){
        var s=new Sea(h);
        var main=s.deploy(s.base);
        h.runAfterDelay(25,()->{
            try(s){
                for(int i:new int[]{2,4,6,8}){
                    var p=s.base.above(i);
                    h.assertTrue(s.l.getBlockState(p).getLightEmission(s.l,p)>0,"No powered marker at span "+i);
                }
                main.service(s.captain,new ItemStack(Items.SHEARS));
                for(int i=0;i<=8;i++){
                    var p=s.base.above(i);
                    h.assertTrue(s.l.getBlockState(p).getLightEmission(s.l,p)==0,"Marker remained without power at "+i);
                }
            }
            h.succeed();
        });
    }

    @GameTest(template="ocean",timeoutTicks=900)
    public static void pressureDepthAndTriangleGateOnePhysicalPrint(GameTestHelper h){
        var s=new Sea(h);
        var main=s.deploy(s.base);
        var east=s.deploy(s.base.east(5));
        s.l.setBlock(s.base.above(12),Blocks.STONE.defaultBlockState(),18);
        h.runAfterDelay(27,()->{
            h.assertTrue(main.mode()==OpticalLine.Mode.SHALLOW && east.exposure()==0,"Dry gap does not count for shielding");
            s.water(s.base.above(12));
        });
        h.runAfterDelay(56,()->{
            h.assertTrue(main.mode()==OpticalLine.Mode.PAIR&&main.exposure()==0,"A pair is not an array");
            s.deploy(s.base.south(5));
        });
        h.runAfterDelay(113,()->{
            h.assertTrue(main.exposure()>0&&main.mode()==OpticalLine.Mode.COINCIDENCE,"Coincidence gate");
            var n=main.saveWithoutMetadata(s.l.registryAccess());
            var copy=new OpticalLine(s.base,main.getBlockState());
            copy.loadWithComponents(n,s.l.registryAccess());
            h.assertTrue(copy.exposure()==main.exposure()&&copy.lot().equals(main.lot()),"Reload line");
        });
        h.runAfterDelay(780,()->{
            try(s){
                h.assertTrue(main.exposure()==OceanModel.RECORD&&main.signal()==15,"No readout "+main.mode());
                var a=new ItemStack(Items.PAPER);var b=new ItemStack(Items.PAPER);
                main.service(s.captain,a);main.service(s.mate,b);
                h.assertTrue(a.isEmpty()&&!b.isEmpty()&&main.exposure()==0 &&
                        s.captain.getInventory().countItem(TRACE.get())==1&&s.mate.getInventory().countItem(TRACE.get())==0,
                        "Two prints from one exposure");
                var record=Archive.entry(s.captain,Piece.ABYSS);
                h.assertTrue(record!=null && record.primary()>0 && record.secondary()==OceanModel.RECORD
                        && Archive.entry(s.captain,Piece.MUON_NEUTRINO).source().equals("sea")
                        && Archive.entry(s.mate,Piece.ABYSS)==null && Archive.entry(s.mate,Piece.MUON_NEUTRINO)==null,
                        "Exposure missing, double assigned or attributed to the wrong printer");
            }
            h.succeed();
        });
    }
    @GameTest(template="ocean",timeoutTicks=120)
    public static void underwaterSearchlightRevertsToSourceAndNeverReplacesAKeeper(GameTestHelper h){
        var s=new Sea(h);s.column(s.base);
        var b=s.launch(Direction.SOUTH,1000);
        h.assertTrue(s.captain.startRiding(b),"Board for lamp");
        s.captain.setItemInHand(MAIN_HAND,PING.toStack());
        var spot=s.surface.below(5);
        h.runAfterDelay(15,()->{
            h.assertTrue(s.l.getBlockState(spot).is(LIGHT.get()) && b.lamp() && b.depth()==18
                    && s.l.getFluidState(spot).isSource(),"Searchlight preserves underwater source");
            s.l.setBlock(spot,Blocks.SEA_LANTERN.defaultBlockState(),3);
        });
        h.runAfterDelay(58,()->{
            h.assertTrue(s.l.getBlockState(spot).is(Blocks.SEA_LANTERN),"Stale light timer replaced construction");
            s.water(spot);
        });
        h.runAfterDelay(69,()->{
            h.assertTrue(s.l.getBlockState(spot).is(LIGHT.get()),"Lamp relights");s.captain.stopRiding();
        });
        h.runAfterDelay(114,()->{
            try(s){
                h.assertTrue(s.l.getBlockState(spot).is(Blocks.WATER)&&s.l.getFluidState(spot).isSource(),"Lamp expires");
                b.discard();
            }h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=360)
    public static void twoMarineProcessesPayInFullAndEnterTheMedicalChain(GameTestHelper h){
        var l=h.getLevel();
        var first=new BlockPos(5,3,4);var second=first.east(3);
        h.setBlock(first,Field.TOWER.get());h.setBlock(second,Field.TOWER.get());
        ProcessUnit tower=h.getBlockEntity(first), water=h.getBlockEntity(second);
        var raw=tower.automation();var brine=water.automation();
        h.assertTrue(raw.insertItem(0,NODULE.toStack(),false).isEmpty() && brine.insertItem(0,BRINE.toStack(),false).isEmpty()
                &&brine.insertItem(5,new ItemStack(Items.IRON_INGOT),false).isEmpty(),"Sea process ports");
        h.assertTrue(raw.extractItem(0,1,false).isEmpty() && !brine.insertItem(1,BRINE.toStack(),false).isEmpty(),"Pipe directions");
        tower.energy.receiveEnergy(799,false);water.energy.receiveEnergy(3199,false);
        h.runAfterDelay(164,()->{
            h.assertTrue(raw.getStackInSlot(1).isEmpty()&&brine.getStackInSlot(1).isEmpty(),"Underfunded product");
            tower.energy.receiveEnergy(1,false);water.energy.receiveEnergy(1,false);
        });
        h.runAfterDelay(334,()->{
            h.assertTrue(raw.extractItem(1,1,false).is(Field.RARE.get())&&raw.extractItem(2,1,false).is(DetectorContent.RARE_EARTH_OXIDE.get())
                    &&raw.extractItem(4,1,false).is(Field.TAIL.get())&&tower.energy.getEnergyStored()==0,"Nodule products");
            h.assertTrue(brine.extractItem(1,1,false).is(NobelContent.HEAVY_WATER_D2O_DRUM.get())
                    &&brine.extractItem(2,1,false).is(Items.GLASS_BOTTLE)&&water.energy.getEnergyStored()==0,"Marine water products");
            var q=second.south(2);
            h.setBlock(q,AcceleratorContent.ISOTOPE_TARGET_STATION.get());
            IsotopeTargetBlockEntity target=h.getBlockEntity(q);
            target.configure(TargetRecipe.LU177_YB,0,0,true);
            h.assertTrue(target.automation().insertItem(0,raw.extractItem(3,1,false),false).isEmpty(),"Yb cartridge");
            target.inventory().setStackInSlot(1,new ItemStack(Items.WATER_BUCKET));
            try(var p=new LabTestPlayer(l)){
                h.assertTrue(target.irradiateTarget(p)&&ClinicalBatch.read(target.inventory().getStackInSlot(2))!=null,"Clinical batch");
            }
            h.succeed();
        });
    }
}
