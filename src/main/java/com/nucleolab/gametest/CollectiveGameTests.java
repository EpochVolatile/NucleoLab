package com.nucleolab.gametest;

import com.nucleolab.climate.*;
import com.nucleolab.field.*;
import com.nucleolab.guide.*;
import com.nucleolab.metrology.InstrumentService;
import com.nucleolab.physics.progression.InstrumentCheck;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.team.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.climate.ClimateContent.Kind.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class CollectiveGameTests {
    @GameTest(template="lab",batch="credits")
    public static void twoPersonalFilesAndOneCollective(GameTestHelper h){
        var l=h.getLevel();
        try(var a=new LabTestPlayer(l);var b=new LabTestPlayer(l)){
            var data=ResearchData.get(l);
            var roster=data.roster;
            var x=a.getUUID();var y=b.getUUID();
            ClimateData.get(l).study(x,3);
            School.learn(b,4);
            GuideProgress.award(a,Experiment.BACKGROUND,0);
            GuideProgress.identified(a,SampleContent.sample("co60").get(SampleContent.COMPONENT.get()).identify());
            h.assertTrue(Collective.refresh(a).lessons()==3&&Collective.refresh(b).lessons()==4,"Imported private lessons");
            roster.create(x,"River","Academy");roster.invite(x,y);roster.accept(y,"Sky","Academy");
            Collective.rosterChanged(b,null,null);
            School.learn(a,8);
            var q=com.nucleolab.physics.frontier.NuclearQuizBank.byIndex(0);
            a.setData(GuideContent.QUIZ,new QuizProgress(1,1,java.util.Set.of(q.id()),0,-1));
            var pending=QuizProgress.empty().preferUnsolved(Collective.refresh(a));
            h.assertTrue(pending.question()==1&&pending.streak()==0&&pending.solved().isEmpty(),"Split questions without a shared streak");
            GuideProgress.award(a,Experiment.SHIELDING,0);
            GuideProgress.award(b,Experiment.SHIELDING,1);
            GuideProgress.award(b,Experiment.SHIELDING,2);
            Collective.record(a,"care/patientA");
            var shared=Collective.refresh(b);
            GuideProgress.sync(b,false);
            var packet=b.lastDiscoveryPacket();
            h.assertTrue(packet.data().completedExperiments().contains(Experiment.BACKGROUND.id)
                    &&packet.data().completedExperiments().contains(Experiment.SHIELDING.id)&&packet.shields()==7
                    &&packet.data().discoveredNuclides().contains("co60")&&shared.lessons()==15
                    &&shared.has("care/patientA")&&shared.rank()>=2,"Team projection "+shared.entries());
            com.nucleolab.museum.Archive.observe(a,com.nucleolab.museum.Piece.CLOUD,"cloud",1,1,0);
            h.assertTrue(com.nucleolab.museum.Archive.entry(b,com.nucleolab.museum.Piece.CLOUD)!=null,"Shared catalogue entry");
            int points=shared.points();Collective.record(b,"care/patientA");
            h.assertTrue(points==shared.points(),"Duplicate event");
            School.consult(b);
            h.assertTrue(b.getInventory().countItem(ClimateContent.COMPASS.get())==1,"Team compass");
            var copy=ResearchData.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
            h.assertTrue(copy.roster.together(x,y),"Team load");
            for(String k:new String[]{"show/particle","show/cloud","show/honour","show/oklo","show/healer",
                    "show/movie","beam/heps","beam/ssrf","show/polar","show/abyss","show/burst"})Collective.record(a,k);
            for(int wing=1;wing<=16;wing*=2)h.assertTrue(Collective.benefit(b,wing),"Missing wing "+wing);
            var pos=h.absolutePos(new BlockPos(3,2,4));
            l.setBlockAndUpdate(pos,Field.RADIO.get().defaultBlockState());
            var camera=(ProcessUnit)l.getBlockEntity(pos);
            Access.placed(camera,b);
            var io=camera.automation();
            io.insertItem(0,Field.CASE.toStack(),false);camera.energy.receiveEnergy(160,false);
            for(int i=0;i<15;i++)camera.tick();
            h.assertTrue(io.extractItem(1,1,false).is(Field.OPEN.get()),"Particle wing exposure");
            var f=pos.east(2);
            l.setBlockAndUpdate(f,Field.PGNA.get().defaultBlockState());
            var sorter=(ProcessUnit)l.getBlockEntity(f);Access.placed(sorter,a);
            sorter.energy.receiveEnergy(600,false);
            sorter.automation().insertItem(0,new ItemStack(Items.DEEPSLATE),false);
            for(int i=0;i<20;i++)sorter.tick();
            h.assertTrue(sorter.automation().extractItem(1,64,false).getCount()>=2,"Abyss wing bonus");
            var ore=pos.north(2);
            l.setBlockAndUpdate(ore,Field.TOWER.get().defaultBlockState());
            var tower=(ProcessUnit)l.getBlockEntity(ore);Access.placed(tower,b);
            tower.energy.receiveEnergy(400,false);
            h.assertTrue(tower.automation().insertItem(0,Field.ZIRCON.toStack(),false).isEmpty(),"Zircon recipe");
            for(int i=0;i<10;i++)tower.tick();
            h.assertTrue(tower.automation().extractItem(1,64,false).is(Field.CLAD.get()),"Faster cladding");
            var before=roster.team(y);roster.leave(y);Collective.rosterChanged(b,before,null);
            h.assertTrue(Collective.refresh(b).lessons()==4&&com.nucleolab.museum.Archive.entry(b,com.nucleolab.museum.Piece.CLOUD)==null&&!Collective.benefit(b,1)
                    &&!b.lastDiscoveryPacket().data().completedExperiments().contains(Experiment.BACKGROUND.id),"No carryover");
            io.insertItem(0,Field.CASE.toStack(),false);camera.energy.receiveEnergy(160,false);
            for(int i=0;i<15;i++)camera.tick();
            h.assertTrue(io.extractItem(1,1,true).isEmpty(),"No detached benefit");
            for(int i=0;i<5;i++)camera.tick();
            h.assertTrue(io.extractItem(1,1,false).is(Field.OPEN.get()),"Base exposure");
            roster.invite(x,y);roster.accept(y,"Sky","Academy");Collective.rosterChanged(b,null,null);
            School.consult(b);
            h.assertTrue(b.getInventory().countItem(ClimateContent.COMPASS.get())==1
                    &&b.getInventory().countItem(GuideContent.NOTEBOOK.get())==1,"No double grant");
            for(int i=0;i<32;i++){
                var prior=roster.team(y);
                roster.leave(y);
                Collective.rosterChanged(b,prior,null);
                School.consult(b);
                roster.invite(x,y);
                roster.accept(y,"Sky","Academy");
                Collective.rosterChanged(b,null,null);
                School.consult(b);
                h.assertTrue(roster.together(x,y)&&Collective.benefit(b,1)
                        &&b.getInventory().countItem(ClimateContent.COMPASS.get())==1
                        &&b.getInventory().countItem(GuideContent.NOTEBOOK.get())==1,"Rejoin #"+i);
            }
            roster.leave(y);roster.leave(x);
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="credits")
    public static void traceableCalibrationExpiresAndDoesNotFarmCredit(GameTestHelper h){
        var l=h.getLevel();var q=h.absolutePos(new BlockPos(4,2,4));
        l.setBlockAndUpdate(q,RadiationContent.GAMMA.get().defaultBlockState());
        try(var p=new LabTestPlayer(l)){
            p.setPos(q.south().getBottomCenter());
            var s=ClimateContent.COMPASS.toStack();long now=l.getGameTime();
            h.assertTrue(!InstrumentService.current(s,now)&&InstrumentService.calibrate(p,q,s),"Standard source");
            int points=Collective.refresh(p).points();
            h.assertTrue(InstrumentService.calibrate(p,q,s)&&points>=2&&points==Collective.refresh(p).points(),"One instrument credit");
            var restored=ItemStack.parseOptional(l.registryAccess(),(CompoundTag)s.save(l.registryAccess()));
            h.assertTrue(InstrumentService.current(restored,now)&&!InstrumentService.current(restored,now+InstrumentCheck.TERM)
                    &&InstrumentService.reading(restored,now,q).equals(q),"Calibration survives a save");
            l.setBlockAndUpdate(q,SampleContent.ANALYZER.get().defaultBlockState());
            h.assertTrue(InstrumentService.calibrate(p,q,RadiationContent.GAMMA.toStack())
                    &&InstrumentService.current(l.getBlockEntity(q)),"Installed analyzer");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="industry274",timeoutTicks=100)
    public static void cleanRefiningDoesNotRewardExternalEnergy(GameTestHelper h){
        var l=h.getLevel();var q=h.absolutePos(new BlockPos(4,2,4));
        l.setBlockAndUpdate(q,FURNACE.get().defaultBlockState());
        l.setBlockAndUpdate(q.east(3),FURNACE.get().defaultBlockState());
        l.setBlockAndUpdate(q.north(2),Field.DEMO.get().defaultBlockState());
        var clean=(ClimateUnit)l.getBlockEntity(q);
        var mixed=(ClimateUnit)l.getBlockEntity(q.east(3));
        var fusion=(ProcessUnit)l.getBlockEntity(q.north(2));
        var old=Progression.refining.get();
        Progression.refining.set(1.0);
        try{
            h.assertTrue(clean.connect(fusion.getBlockPos()),"Clean wire");
            var n=fusion.saveWithoutMetadata(l.registryAccess());n.putInt("pending",800000);
            fusion.loadWithComponents(n,l.registryAccess());
            for(var unit:java.util.List.of(clean,mixed))unit.automation().insertItem(0,new ItemStack(Items.RAW_IRON),false);
            mixed.port().receiveEnergy(2048,false);mixed.port().receiveEnergy(2048,false);
            fusion.tick();
        }catch(RuntimeException|Error failure){Progression.refining.set(old);throw failure;}
        h.runAfterDelay(50,()->{
            Progression.refining.set(old);
            h.assertTrue(clean.automation().getStackInSlot(1).getCount()==2&&mixed.automation().getStackInSlot(1).getCount()==1,
                    "One input and at most one certified coproduct");
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="supply274",timeoutTicks=340)
    public static void coldVillagePreservesReplacementAndRestoresHeat(GameTestHelper h){
        var l=h.getLevel();var q=h.absolutePos(new BlockPos(4,2,4));
        for(var p:BlockPos.withinManhattan(q.below(),2,0,2))l.setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(q.west(3),PODIUM.get().defaultBlockState());
        l.setBlockAndUpdate(q,BOILER.get().defaultBlockState());
        l.destroyBlock(q,true);
        h.assertTrue(Community.protest(l,q),"No response to demolition");
        try(var p=new LabTestPlayer(l)){
            var mentor=new Villager(EntityType.VILLAGER,l);
            mentor.setPos(q.getCenter());
            mentor.setVillagerData(mentor.getVillagerData().setProfession(ClimateContent.MENTOR.get()));
            var offers=mentor.getOffers();
            var old=new net.minecraft.world.item.trading.MerchantOffer(new net.minecraft.world.item.trading.ItemCost(Items.EMERALD,20),DAC.block.toStack(),16,50,.04f);
            old.increaseUses();offers.add(old);
            ClimateEvents.marketVisit(mentor,p);ClimateEvents.marketVisit(mentor,p);
            var revised=offers.getLast();
            h.assertTrue(revised.getUses()==1&&revised.getSpecialPriceDiff()==2&&!revised.getResult().is(DAC.get().asItem()),
                    "Legacy stock, price and uses");
        }
        l.setBlockAndUpdate(q,Blocks.BARREL.defaultBlockState());var barrel=l.getBlockEntity(q);
        h.runAfterDelay(250,()->{
            h.assertTrue(l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new net.minecraft.world.phys.AABB(q).inflate(3))
                    .stream().noneMatch(it->it.getItem().is(BOILER.get().asItem())),"Fuel service must not duplicate boilers");
            var boiler=ClimateEvents.nearby(l,q,3).stream().filter(b->b instanceof ClimateUnit u&&u.kind==BOILER)
                    .map(b->(ClimateUnit)b).findFirst().orElseThrow();
            h.assertTrue(l.getBlockEntity(q)==barrel&&Community.protest(l,q)&&!boiler.formal(),"Temporary heat retains protest");
            var source=q.east(3);var grid=q.south(3);
            l.setBlockAndUpdate(grid,GRID.get().defaultBlockState());
            l.setBlockAndUpdate(source,Field.DEMO.get().defaultBlockState());
            var plant=(ProcessUnit)l.getBlockEntity(source);
            var state=plant.saveWithoutMetadata(l.registryAccess());state.putInt("pending",800000);
            plant.loadWithComponents(state,l.registryAccess());
            try(var user=new LabTestPlayer(l)){
                var u=(ClimateUnit)l.getBlockEntity(grid);
                h.assertTrue(!Utility.live(plant)&&u.connect(source),"No receipt before generation");
                u.use(user,ItemStack.EMPTY);
            }
            h.runAfterDelay(40,()->{
                h.assertTrue(Utility.live(plant)&&boiler.formal()&&!Community.protest(l,q),"Official supply");
                l.removeBlock(boiler.getBlockPos(),false);
                h.assertTrue(!Community.protest(l,q),"Orderly decommission");
                h.succeed();
            });
        });
    }

    @GameTest(template="lab",batch="siting274",timeoutTicks=1400)
    public static void setbackAndLocalUnresolvedCare(GameTestHelper h){
        var l=h.getLevel();var q=h.absolutePos(new BlockPos(4,2,4));
        l.setBlockAndUpdate(q,PlantContent.REACTOR_CONTROLLER.get().defaultBlockState());
        h.assertTrue(Community.setback(l,q.east(24))&&!Community.setback(l,q.east(25)),"Setback boundary");
        l.removeBlock(q,false);
        var center=q.above(128);
        var patient=new Villager(EntityType.VILLAGER,l);patient.setPos(center.getCenter());
        Community.patient(patient,true);
        h.assertTrue(!Community.overdue(l,center),"Grace period");
        h.runAfterDelay(1202,()->{
            h.assertTrue(Community.overdue(l,center)&&!Community.overdue(l,center.east(50)),"Affected neighbourhood");
            Community.patient(patient,false);
            h.assertTrue(!Community.overdue(l,center),"Cleared referral");h.succeed();
        });
    }
}
