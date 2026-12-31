package com.nucleolab.gametest;

import com.nucleolab.accelerator.*;
import com.nucleolab.climate.*;
import com.nucleolab.command.FieldSites;
import com.nucleolab.field.*;
import com.nucleolab.fuel.*;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.field.FieldPhysics.Layer;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.Container;
import net.minecraft.world.item.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.field.Field.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public class FieldGameTests {
    @GameTest(template="lab")
    public static void nickelActivationAndLegacyPool(GameTestHelper h){
        var core=PoolFixture.standard(h);
        var reg=h.getLevel().registryAccess();
        var legacy=core.saveWithoutMetadata(reg);
        h.assertTrue(!legacy.contains("clad")&&!legacy.contains("hafnium"),"24.2.0 defaults");
        core.loadWithComponents(legacy.copy(),reg);
        h.assertTrue(legacy.equals(core.saveWithoutMetadata(reg)),"No unsolicited pool migration");
        try(var p=new LabTestPlayer(h.getLevel())){
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,NI62.toStack());
            core.setInsertion(.05);
            for(int i=0;i<150&&!core.state().inTeachingBand();i++)core.advance(.25);
            h.assertTrue(core.activateNickel(p),"Irradiation requires operating core");find(p,NI63);
            core.scram();
            h.assertTrue(core.retrofit(HAF.toStack())&&core.retrofit(REPAIRED.toStack()),"Shutdown retrofit");
            var upgraded=core.saveWithoutMetadata(reg);
            core.loadWithComponents(upgraded,reg);
            h.assertTrue(upgraded.equals(core.saveWithoutMetadata(reg))&&!core.retrofit(HAF.toStack()),"Upgrade persists");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void clinic242ReportAndAttachments(GameTestHelper h){
        var reg=h.getLevel().registryAccess();
        var paper=com.nucleolab.oncology.Clinic.REPORT.toStack();
        var id=new UUID(2,42);
        var report=new com.nucleolab.oncology.Report(id,"Nobel",4,
            com.nucleolab.physics.oncology.Exposure.Lesion.SOLID,2,"pet",17.5,2.25,"");
        paper.set(com.nucleolab.oncology.Clinic.RECORD.get(),report);
        var encoded=paper.save(reg);
        var restored=ItemStack.parseOptional(reg,(net.minecraft.nbt.CompoundTag)encoded);
        h.assertTrue(encoded.equals(restored.save(reg))&&report.equals(restored.get(com.nucleolab.oncology.Clinic.RECORD.get())),
            "24.2 report fields");
        try(var p=new LabTestPlayer(h.getLevel())){
            p.setData(com.nucleolab.oncology.Clinic.HEALTH,new com.nucleolab.physics.oncology.Exposure.Health(
                .31,report.lesion(),4800,true,false,4,0));
            var data=p.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            try(var restoredPlayer=new LabTestPlayer(h.getLevel())){
                restoredPlayer.load(data);
                h.assertTrue(p.getData(com.nucleolab.oncology.Clinic.HEALTH).equals(restoredPlayer.getData(com.nucleolab.oncology.Clinic.HEALTH)),"Health reload");
            }
        }
        h.succeed();
    }

    private static ProcessUnit unit(GameTestHelper h,BlockPos p,Block kind){
        h.setBlock(p,kind);return h.getBlockEntity(p);
    }
    private static ItemStack find(LabTestPlayer p,ItemLike item){
        for(var stack:p.getInventory().items)if(stack.is(item.asItem()))return stack;
        throw new AssertionError("Missing "+item.asItem());
    }
    @GameTest(template="lab",timeoutTicks=1200)
    public static void hepsAndDiscoveryRotations(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l)){
            var base=h.absolutePos(new BlockPos(3,1,3)).atY(210);
            p.setPos(Vec3.atBottomCenterOf(base));
            for(var dir:Direction.Plane.HORIZONTAL){
                p.setYRot(dir.toYRot());
                for(var name:List.of("heps_ring","oklo_ruins","muon_dome","field_dome")){
                    var plan=new FieldSites(base,dir);plan.draw(name);
                    var chunks=new HashSet<Long>();
                    for(var point:plan.blocks.keySet()){
                        int x=point.getX()>>4,z=point.getZ()>>4;
                        if(chunks.add(net.minecraft.world.level.ChunkPos.asLong(x,z)))l.getChunk(x,z);
                    }
                    boolean ring=name.equals("heps_ring");
                    String cmd=(ring?"scale ":"demo ")+name;
                    var last=ring?plan.at(256,1,54):plan.at(-2,1,9);
                    var first=ring?plan.at(-256,1,54):plan.at(0,0,8);
                    if(ring)h.assertTrue(run(p,cmd+" size")==1 && l.isEmptyBlock(last),"Read-only HEPS size");
                    l.setBlock(last,Blocks.CHEST.defaultBlockState(),18);
                    var chest=l.getBlockEntity(last);
                    h.assertTrue(run(p,cmd)==0 && l.isEmptyBlock(first) && l.getBlockEntity(last)==chest,"Obstruction "+dir+name);
                    l.setBlock(last,Blocks.AIR.defaultBlockState(),18);
                    h.assertTrue(run(p,cmd)==1,"Placement "+dir+name);
                    if(ring){
                        h.assertTrue(l.getBlockState(first).is(CDI.get())&&l.getBlockState(last).is(NANO.get()),"Two stations");
                        int bends=0,probes=0,diffraction=0;
                        for(var q:plan.blocks.keySet()){
                            var state=l.getBlockState(q);
                            if(state.is(NANO.get()))probes++;
                            if(state.is(CDI.get()))diffraction++;
                            double distance=Math.hypot(q.getX()-plan.at(0,0,54).getX(),q.getZ()-plan.at(0,0,54).getZ());
                            if(Math.abs(distance-217)<1 && l.getBlockState(q).is(MAGNET.get()))bends++;
                        }
                        h.assertTrue(probes==8 && diffraction==8,"14 end stations plus injector pair "+probes+"/"+diffraction);
                        h.assertTrue(bends==336,"48 seven-bend cells, found "+bends);
                    }else{
                        var box=(Container)l.getBlockEntity(last);
                        h.assertTrue(box!=null && !box.isEmpty(),"Discovery cargo");
                        box.clearContent();
                        if(name.equals("oklo_ruins"))h.assertTrue(l.getBlockState(plan.at(0,1,8)).is(OKLO.get()),"Oklo seam");
                    }
                    for(var q:plan.blocks.keySet()){
                        l.removeBlockEntity(q);l.setBlock(q,Blocks.AIR.defaultBlockState(),18);
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void scanRepairAndOpen(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel())){
            var nano=unit(h,new BlockPos(2,1,2),NANO.get());
            var neutron=unit(h,new BlockPos(3,1,2),RADIO.get());
            nano.use(p,DAMAGED.toStack(),ItemStack.EMPTY);
            var mapped=find(p,SCANNED);
            nano.use(p,mapped,ItemStack.EMPTY);
            h.assertTrue(!mapped.isEmpty(),"Repair requires material");
            nano.use(p,mapped,CLAD.toStack());find(p,REPAIRED);
            for(var scanner:List.of(nano,neutron)){
                p.getInventory().clearContent();scanner.use(p,CASE.toStack(),ItemStack.EMPTY);
                h.assertTrue(!p.getInventory().contains(CORE.toStack()),"No premature loot");
                scanner.use(p,find(p,OPEN),ItemStack.EMPTY);find(p,CORE);find(p,PLAN);find(p,Items.DIAMOND);
            }
            neutron.use(p,BROKEN.toStack(),ItemStack.EMPTY);find(p,com.nucleolab.oncology.Clinic.MONITOR);
            var spent=FuelContent.SPENT.toStack();
            nano.use(p,spent,CLAD.toStack());h.assertTrue(!spent.isEmpty(),"Cannot refresh spent fuel");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void logIsBoundToTheOriginalRigAndViewer(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(3,5,3));
        try(var owner=new LabTestPlayer(level);var guest=new LabTestPlayer(level)){
            level.setBlockAndUpdate(pos,RIG.get().defaultBlockState());
            owner.setPos(pos.north(2).getCenter());
            guest.setPos(owner.position());
            var log=new LogMenu(2,owner.getInventory(),pos);
            h.assertTrue(log.stillValid(owner)&&!log.stillValid(guest),"Viewer identity");
            h.assertTrue(log.layer(Integer.MIN_VALUE)==Layer.ROCK&&log.layer(Integer.MAX_VALUE)==Layer.ROCK,"Outside column");
            owner.setPos(pos.north(30).getCenter());
            h.assertTrue(!log.stillValid(owner),"Distance");
            owner.setPos(guest.position());
            level.removeBlock(pos,false);
            level.setBlockAndUpdate(pos,RIG.get().defaultBlockState());
            h.assertTrue(!log.stillValid(owner),"Rebuilt rig inherited old log");
            var fresh=new LogMenu(3,owner.getInventory(),pos);
            h.assertTrue(fresh.stillValid(owner),"Rebuilt rig cannot reopen");
            owner.setHealth(0);
            h.assertTrue(!fresh.stillValid(owner),"Dead viewer");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=300)
    public static void verticalSurveyRespectsDimensionFloorsAndRoofs(GameTestHelper h){
        var server=h.getLevel().getServer();
        for(var level:List.of(server.overworld(),server.getLevel(net.minecraft.world.level.Level.NETHER),
                server.getLevel(net.minecraft.world.level.Level.END))){
            var chunk=level.getChunk(0,0);
            var base=new BlockPos(5,0,5);
            var saved=level.getBlockState(base.atY(level.getMinBuildHeight()));
            try(var user=new LabTestPlayer(level)){
                for(int y:new int[]{level.getMinBuildHeight(),level.getMinBuildHeight()+4,0,128,
                        level.getMaxBuildHeight()-5,level.getMaxBuildHeight()-1}){
                    var p=base.atY(y);
                    if(!level.isInWorldBounds(p))continue;
                    var log=new LogMenu(4,user.getInventory(),p);
                    h.assertTrue(log.top()==y-1 && log.bottom()==level.getMinBuildHeight(),"Wrong survey bounds");
                    for(int depth=log.top();depth>=log.bottom();depth--)
                        h.assertTrue(log.layer(depth)==Survey.layer(level.getBlockState(p.atY(depth))),"Layer "+depth);
                    var ore=Survey.ore(level,p);
                    h.assertTrue(ore==null || ore.getY()<y && level.isInWorldBounds(ore),"Ore outside world");
                    var spectrum=Survey.scan(level,p);
                    h.assertTrue(Double.isFinite(spectrum.bi()+spectrum.tl()),"Survey response");
                }
                h.assertTrue(Survey.ore(level,base.atY(level.getMaxBuildHeight()))==null,"Above roof");
                h.assertTrue(saved==level.getBlockState(base.atY(level.getMinBuildHeight())),"Survey changed floor");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void verticalLogAndExtraction(GameTestHelper h){
        var pos=new BlockPos(3,6,3);
        var l=h.getLevel();var top=h.absolutePos(pos);
        try(var p=new LabTestPlayer(l)){
            unit(h,pos,RIG.get());
            h.setBlock(pos.below(),MONAZITE.get());h.setBlock(pos.below(2),ZIRCON.get());
            h.setBlock(pos.below(3),RadiationContent.URANINITE.get());h.setBlock(pos.below(4),FLUOR.get());
            var s=Survey.scan(l,top);
            h.assertTrue(s.bi()>2&&s.tl()>1&&s.y()<0,"Both gamma channels gradient");
            var log=new LogMenu(1,p.getInventory(),top);
            h.assertTrue(log.layer(top.getY()-3)==Layer.URANIUM&&log.layer(log.top())==Layer.MONAZITE
                &&log.layer(log.top()-1)==Layer.ZIRCON&&log.layer(log.top()-3)==Layer.FLUORITE,"Depth profile");
            var well=unit(h,pos,ISL.get());var water=new ItemStack(Items.WATER_BUCKET);
            h.setBlock(pos.east(),INJECT.get());
            well.use(p,water,ItemStack.EMPTY);
            h.assertTrue(!water.isEmpty(),"Unpowered ISL");
            well.energy.receiveEnergy(2400,false);well.use(p,water,ItemStack.EMPTY);
            h.assertTrue(water.isEmpty()&&find(p,CAKE).getCount()==3&&well.energy.getEnergyStored()==0,"Finite recovery");
            h.assertBlockPresent(Blocks.DEEPSLATE,pos.below(3));h.assertBlockPresent(MONAZITE.get(),pos.below());
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=180)
    public static void towerSorterAndCascade(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel())){
            var tower=unit(h,new BlockPos(2,1,2),TOWER.get());
            tower.energy.receiveEnergy(1600,false);
            for(var b:List.of(MONAZITE,ZIRCON,FLUOR,BRINE))tower.use(p,b.toStack(),ItemStack.EMPTY);
            find(p,RARE);find(p,CLAD);find(p,HAF);find(p,LI6);find(p,LI7);
            find(p,com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL);
            h.assertTrue("th232".equals(find(p,SampleContent.SAMPLE).get(SampleContent.COMPONENT.get()).primaryNuclideId()),"Thorium route");
            var q=new BlockPos(3,1,2);
            h.setBlock(q,AcceleratorContent.ISOTOPE_TARGET_STATION.get());
            IsotopeTargetBlockEntity target=h.getBlockEntity(q);
            target.configure(TargetRecipe.LU177_YB,0,0,true);
            h.assertTrue(target.automation().insertItem(0,find(p,YB),false).isEmpty(),"Yb target port");
            target.inventory().setStackInSlot(1,new ItemStack(Items.WATER_BUCKET));
            h.assertTrue(target.irradiateTarget(p)&&ClinicalBatch.read(target.inventory().getStackInSlot(2))!=null,"Lu clinical batch");
            var sorter=unit(h,new BlockPos(4,1,2),PGNA.get());sorter.energy.receiveEnergy(600,false);
            h.assertTrue(sorter.automation().insertItem(0,find(p,TAIL).copyWithCount(1),false).isEmpty(),"Tailings input");
            var publicStack=sorter.automation().getStackInSlot(0);
            publicStack.shrink(1);
            h.assertTrue(!sorter.automation().getStackInSlot(0).isEmpty(),"Isolate pipe inventory");
            var point=new BlockPos(2,1,3);h.setBlock(point,FuelContent.CENTRIFUGE.get());
            GasCentrifugeBlockEntity gas=h.getBlockEntity(point);
            h.assertTrue(gas.automation().insertItem(0,GAS.toStack(),false).isEmpty(),"UF6 feed");
            for(int i=0;i<10;i++)gas.input().receiveEnergy(512,false);
            h.runAfterDelay(105,()->{
                h.assertTrue(sorter.energy.getEnergyStored()==0&&!sorter.automation().extractItem(1,64,false).isEmpty(),"PGNA sorting");
                h.assertTrue(gas.automation().extractItem(1,1,false).is(HALEU.get())
                    &&gas.automation().extractItem(2,1,false).is(FuelContent.DEPLETED.get()),"Two cascade streams");
                h.succeed();
            });
        }
    }

    @GameTest(template="lab")
    public static void irradiationAndCell(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel())){
            var breeder=unit(h,new BlockPos(2,1,2),BREED.get());
            breeder.use(p,SampleContent.sample("co60"),ItemStack.EMPTY);
            for(var i:List.of(Items.WHEAT_SEEDS,Items.POTATO,Items.CARROT,Items.OAK_SAPLING)){
                var batch=new ItemStack(i,48);
                for(int k=0;k<48;k++)breeder.use(p,batch,ItemStack.EMPTY);
            }
            find(p,GRAIN);find(p,TUBER);find(p,ROOT);find(p,TREE);
            breeder.use(p,new ItemStack(Items.BREAD),ItemStack.EMPTY);
            h.assertTrue(find(p,RATION).getFoodProperties(p).nutrition()>5,"Preserved ration");
            var pos=new BlockPos(3,1,2);
            h.setBlock(pos,Blocks.DIRT);h.setBlock(pos.above(),GRAIN.get().getStateForAge(7));
            var drops=Block.getDrops(h.getBlockState(pos.above()),h.getLevel(),h.absolutePos(pos.above()),null);
            h.assertTrue(drops.stream().anyMatch(s->s.is(Items.WHEAT)&&s.getCount()>=5),"Dry-soil yield");
            p.getInventory().add(BATTERY.toStack());
            var probe=PROBE.toStack();p.tickCount=100;
            probe.inventoryTick(h.getLevel(),p,0,true);
            h.assertTrue(FieldItem.powered(p)&&probe.getDamageValue()==0,"Ni cell prevents drain");
            var monitor=unit(h,new BlockPos(4,1,2),RELAY.get());
            monitor.use(p,find(p,BATTERY),ItemStack.EMPTY);h.assertTrue(monitor.signal()==1,"Station online");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void gridAndBarriers(GameTestHelper h){
        var l=h.getLevel();var pos=new BlockPos(2,1,2);
        try(var p=new LabTestPlayer(l)){
            var demo=unit(h,pos,DEMO.get());
            h.setBlock(pos.east(),ClimateContent.Kind.DAC.get());ClimateUnit dac=h.getBlockEntity(pos.east());
            h.assertTrue(dac.connect(demo.getBlockPos()),"DAC accepts source");
            demo.use(p,FusionContent.DEUTERIUM.toStack(),ItemStack.EMPTY);demo.tick();
            h.assertTrue(demo.energy.getEnergyStored()==0,"No blanket");
            demo.use(p,FusionContent.DEUTERIUM.toStack(),LI6.toStack());demo.tick();
            h.assertTrue(dac.energy()>0,"Clean grid delivered FE");
            var saved=demo.saveWithoutMetadata(l.registryAccess());
            demo.loadWithComponents(saved,l.registryAccess());
            h.assertTrue(demo.saveWithoutMetadata(l.registryAccess()).equals(saved),"Pending FE survives reload");
            var another=unit(h,pos.offset(0,0,2),DEMO.get());
            var feed=another.automation();
            feed.insertItem(0,FusionContent.DEUTERIUM.toStack(),false);
            another.tick();
            h.assertTrue(another.energy.getEnergyStored()==0,"Missing Li-6 must stall");
            feed.insertItem(1,LI6.toStack(),false);another.tick();
            h.assertTrue(another.energy.getEnergyStored()>0&&feed.getStackInSlot(0).isEmpty()
                &&feed.getStackInSlot(1).isEmpty(),"Automatic refuelling");
            var base=h.absolutePos(pos).atY(-31);
            var before=new LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            for(var q:BlockPos.betweenClosed(base.offset(-1,-2,-1),base.offset(1,0,1)))before.put(q.immutable(),l.getBlockState(q));
            try{
                for(var q:before.keySet())if(q.getY()<base.getY())l.setBlock(q,(q.getY()==-32?CLAY.get():Blocks.GRANITE).defaultBlockState(),18);
                l.setBlock(base,REPO.get().defaultBlockState(),18);
                var repo=(ProcessUnit)l.getBlockEntity(base);
                var can=CAN.toStack();repo.use(p,can,ItemStack.EMPTY);
                h.assertTrue(!can.isEmpty(),"Well required");
                l.setBlock(base.east(),WELL.get().defaultBlockState(),18);repo.use(p,can,ItemStack.EMPTY);
                h.assertTrue(can.isEmpty()&&repo.signal()==15&&repo.emission().isEmpty(),"Intact barriers");
                l.setBlock(base.below(),Blocks.AIR.defaultBlockState(),18);
                h.assertTrue(repo.emission().isPresent(),"Barrier loss restores external field");
            }finally{before.forEach((q,s)->l.setBlock(q,s,18));}
        }
        h.succeed();
    }

    @GameTest(template="megaplant")
    public static void hotHeliumToFuel(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel())){
            var origin=new BlockPos(8,1,40);p.setYRot(180);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(origin)));
            h.assertTrue(run(p,"demo vhtr_plant")==1,"VHTR installation");
            var plant=unit(h,origin.offset(8,2,-3),HYDRO.get());
            plant.use(p,new ItemStack(Items.WATER_BUCKET),ItemStack.EMPTY);
            h.assertTrue(find(p,H2).getBurnTime(net.minecraft.world.item.crafting.RecipeType.SMELTING)>1600,"Hydrogen fuel");
            h.setBlock(origin.offset(8,2,-2),ClimateContent.Kind.GENERATOR.get());
            ClimateUnit engine=h.getBlockEntity(origin.offset(8,2,-2));
            engine.use(p,find(p,H2));
            h.runAfterDelay(12,()->{
                h.assertTrue(!engine.burning()&&engine.energy()>0&&engine.automation().getStackInSlot(1).is(Items.BUCKET),
                    "No coal smoke, bucket returned");h.succeed();
            });
        }
    }
}
