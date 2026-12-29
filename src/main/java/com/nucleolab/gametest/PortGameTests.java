package com.nucleolab.gametest;

import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.climate.*;
import com.nucleolab.field.ProcessUnit;
import com.nucleolab.fuel.*;
import com.nucleolab.grid.*;
import com.nucleolab.team.Access;
import com.nucleolab.power.PowerContent;
import com.nucleolab.fusionlab.*;
import com.nucleolab.physics.fusionlab.FusionPlasmaFuel;
import com.nucleolab.physics.fusionlab.IcfPulseSimulator.LaserDriveMode;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.process.*;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.items.IItemHandler;
import static com.nucleolab.field.Field.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class PortGameTests {
    @GameTest(template="megaplant")
    public static void pulseReservoirsPayTheWholeShotAndRejectExternalDrain(GameTestHelper h){
        var l=h.getLevel();
        var laserPos=LaserIcfGameTests.buildLaserIcfSphere(h,new BlockPos(12,2,10),Direction.NORTH,true);
        var zPos=ZPinchAndCraftGameTests.buildZPinchDeck(h,new BlockPos(32,2,10),Direction.NORTH);
        var laser=(LaserIcfControllerBlockEntity)l.getBlockEntity(laserPos);
        var pinch=(ZPinchControllerBlockEntity)l.getBlockEntity(zPos);
        h.assertTrue(laser.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM,FusionPlasmaFuel.DT,2.05,true)
                && pinch.triggerPulse(24,1,FusionPlasmaFuel.DT,true),"Missing pulsed-power installation");
        int laserCost=LaserIcfControllerBlockEntity.SHOT_FE_COST, pinchCost=ZPinchControllerBlockEntity.SHOT_FE_COST;
        int laserPaid=laser.energy().getMaxEnergyStored()-laser.energy().getEnergyStored();
        int pinchPaid=pinch.energy().getMaxEnergyStored()-pinch.energy().getEnergyStored();
        h.assertTrue(laserPaid==laserCost && pinchPaid==pinchCost,
                "Partial shot debit: laser "+laserPaid+" / "+laserCost+", pinch "+pinchPaid+" / "+pinchCost);
        for(var p:List.of(laserPos,zPos)){
            var fe=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.WEST);
            h.assertTrue(fe!=null && fe.canReceive() && !fe.canExtract() && fe.extractEnergy(512,false)==0,
                    "Pulse reservoir exported charge");
        }
        h.assertTrue(laser.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM,FusionPlasmaFuel.DT,2.05,false)
                && pinch.triggerPulse(24,1,FusionPlasmaFuel.DT,false)
                && laser.energy().getEnergyStored()==0 && pinch.energy().getEnergyStored()==0,
                "Second shot debit");
        h.assertTrue(!laser.triggerShot(LaserDriveMode.INDIRECT_HOHLRAUM,FusionPlasmaFuel.DT,2.05,false)
                && !pinch.triggerPulse(24,1,FusionPlasmaFuel.DT,false),"Unpaid shot");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void cachedWaterAndBufferPortsHonorLockAndRemoval(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,3,4));
        l.setBlockAndUpdate(p,PowerContent.EXCHANGER.get().defaultBlockState());
        l.setBlockAndUpdate(p.east(),PowerContent.BUFFER.get().defaultBlockState());
        var tank=l.getCapability(Capabilities.FluidHandler.BLOCK,p,null);
        var fe=l.getCapability(Capabilities.EnergyStorage.BLOCK,p.east(),null);
        var water=new FluidStack(Fluids.WATER,500);
        h.assertTrue(tank!=null && fe!=null && tank.fill(water,EXECUTE)==500 && fe.receiveEnergy(400,false)==400,"Setup");
        try(var owner=new LabTestPlayer(l)){
            owner.setGameMode(GameType.SURVIVAL);owner.setShiftKeyDown(true);
            for(var target:List.of(p,p.east())){
                Access.placed(l.getBlockEntity(target),owner);
                h.assertTrue(Access.key(owner,target),"Claim "+target);
            }
            h.assertTrue(tank.fill(water,EXECUTE)==0 && tank.drain(500,EXECUTE).isEmpty()
                    && fe.extractEnergy(400,false)==0 && !fe.canExtract(),"Cached port bypassed a lock");
            for(var target:List.of(p,p.east()))
                h.assertTrue(Access.key(owner,target) && Access.key(owner,target),"Public");
            var fluid=tank.getFluidInTank(0);fluid.shrink(200);
            h.assertTrue(tank.drain(500,SIMULATE).getAmount()==500 && fe.extractEnergy(400,true)==400,"Mutable view");
            l.removeBlock(p,false);l.removeBlock(p.east(),false);
            h.assertTrue(tank.drain(500,EXECUTE).isEmpty() && fe.extractEnergy(400,false)==0
                    && fe.receiveEnergy(512,false)==0,"Retired capability used after removal");
        }
        h.succeed();
    }

    private record Line(GameTestHelper h,BlockPos p,IItemHandler io,IEnergyStorage power) {
        static Line at(GameTestHelper h,int x,int z,Block block){
            var pos=new BlockPos(x,3,z);h.setBlock(pos,block);
            return get(h,h.absolutePos(pos));
        }
        static Line get(GameTestHelper h,BlockPos p){
            var l=h.getLevel();
            var io=l.getCapability(Capabilities.ItemHandler.BLOCK,p,Direction.UP);
            var fe=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.DOWN);
            h.assertTrue(io!=null && !io.isItemValid(1,new ItemStack(Items.DIAMOND))
                    && !io.insertItem(1,new ItemStack(Items.DIAMOND),false).isEmpty(),"Output accepted pipe "+p);
            return new Line(h,p,io,fe);
        }
        void insert(int index,ItemStack s){
            int before=io.getStackInSlot(index).getCount(),n=s.getCount();
            h.assertTrue(io.isItemValid(index,s) && io.insertItem(index,s,true).isEmpty()
                    && io.getStackInSlot(index).getCount()==before,"Simulation mutated input "+p+" "+s);
            h.assertTrue(io.insertItem(index,s,false).isEmpty() && io.extractItem(index,64,false).isEmpty(),"Input access "+p);
            io.getStackInSlot(index).setCount(0);
            h.assertTrue(s.getCount()==n && io.getStackInSlot(index).getCount()==before+n,"Mutable input reference");
        }
        void energize(int n){
            h.assertTrue(power!=null && power.canReceive() && !power.canExtract() && power.extractEnergy(500,false)==0,
                    "FE role "+p);
            int before=power.getEnergyStored();
            for(int remaining=n;remaining>0;){
                int simulation=power.receiveEnergy(remaining,true);
                int value=power.receiveEnergy(remaining,false);
                h.assertTrue(value>0 && value==simulation,"Power transfer "+p);
                remaining-=value;
            }
            h.assertTrue(power.getEnergyStored()==before+n,"Simulation spent FE");
        }
        void expect(int i,ItemLike item,int count){
            var sample=io.extractItem(i,64,true);
            h.assertTrue(sample.is(item.asItem()) && sample.getCount()==count,"Product "+p+" slot "+i+" found "+sample);
            var taken=io.extractItem(i,64,false);
            h.assertTrue(ItemStack.matches(sample,taken) && io.extractItem(i,64,false).isEmpty(),"Ghost output "+p);
        }
        IFluidHandler water(int amount){
            var tank=h.getLevel().getCapability(Capabilities.FluidHandler.BLOCK,p,Direction.UP);
            var stack=new FluidStack(Fluids.WATER,amount);
            h.assertTrue(tank!=null && tank.fill(new FluidStack(Fluids.LAVA,1000),EXECUTE)==0
                    && tank.fill(stack,SIMULATE)==amount && tank.getFluidInTank(0).isEmpty()
                    && tank.fill(stack,EXECUTE)==amount && tank.drain(amount,EXECUTE).isEmpty(),"Water inlet "+p);
            return tank;
        }
    }

    @GameTest(template="lab")
    public static void processNetworkCodecAndRealCommonTags(GameTestHelper h){
        var l=h.getLevel();
        var list=l.getRecipeManager().getAllRecipesFor(ProcessRecipe.TYPE);
        h.assertTrue(list.size()>=55,"Missing process recipes "+list.size());
        for(var holder:list){
            var recipe=holder.value();
            h.assertTrue(!recipe.isIncomplete() && recipe.specification().error()==null,"Incomplete "+holder.id());
            var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),l.registryAccess());
            try{
                Recipe.STREAM_CODEC.encode(buf,recipe);
                var copy=(ProcessRecipe)Recipe.STREAM_CODEC.decode(buf);
                h.assertTrue(buf.readableBytes()==0 && copy.specification().equals(recipe.specification())
                        && ItemStack.matches(copy.products().getFirst(),recipe.products().getFirst()),"Recipe synchronization");
            }finally{buf.release();}
        }
        for(var name:Materials.MINERALS){
            var tag=Materials.common("ores/"+name);
            var ore=Materials.ore(name);
            h.assertTrue(ore.asItem().getDefaultInstance().is(tag)
                    && ore.defaultBlockState().is(BlockTags.create(tag.location())),name+" ore item/block");
        }
        for(var path:Materials.paths())
            h.assertTrue(new ItemStack(Materials.item(path)).is(Materials.common(path)),path);
        h.assertFalse(RadiationContent.BORAX.toStack().is(Materials.common("dusts/borax")),"Ore masqueraded as dust");
        h.assertFalse(com.nucleolab.detector.DetectorContent.MCA_LEAD_CASTLE.toStack()
                .is(Materials.common("storage_blocks/lead")),"Instrument accepted as bulk metal");
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=180)
    public static void feedAndDrainEveryByproductWithoutErasingInput(GameTestHelper h){
        var line=Line.at(h,3,4,TOWER.get());
        line.insert(0,MONAZITE.toStack());
        line.energize(800);
        var sort=Line.at(h,6,4,PGNA.get());
        sort.insert(0,TAIL.toStack(2));sort.energize(1200);
        h.runAfterDelay(30,()->{
            line.expect(1,SampleContent.SAMPLE,1);
            line.expect(2,RARE,2);
            line.insert(0,ZIRCON.toStack());
            h.assertTrue(!sort.io.extractItem(1,64,false).isEmpty(),"First PGNA batch");
        });
        h.runAfterDelay(62,()->{
            h.assertTrue(line.io.getStackInSlot(0).getCount()==1 && line.power.getEnergyStored()==400,
                    "Blocked side stream consumed material");
            h.assertTrue(h.getLevel().getBlockState(line.p).getAnalogOutputSignal(h.getLevel(),line.p)==15,"Comparator");
            line.expect(3,YB,1);line.expect(4,TAIL,1);
            h.assertTrue(!sort.io.extractItem(1,64,false).isEmpty() && sort.power.getEnergyStored()==0,
                    "PGNA stalled or paid twice");
        });
        h.runAfterDelay(91,()->{
            line.expect(1,CLAD,3);
            line.expect(2,HAF,1);line.expect(3,TAIL,1);
            h.assertTrue(line.power.getEnergyStored()==0 && line.io.getStackInSlot(0).isEmpty(),"Tower conservation");
            line.insert(0,ZIRCON.toStack());
            var l=h.getLevel();l.removeBlock(line.p,false);
            h.assertTrue(line.io.getStackInSlot(0).isEmpty() && line.power.receiveEnergy(500,false)==0,"Removed machine still exposed");
            var drops=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(line.p).inflate(1),e->e.getItem().is(ZIRCON.asItem()));
            h.assertTrue(drops.stream().mapToInt(e->e.getItem().getCount()).sum()==1,"Broken feed did not drop once");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=130)
    public static void workcellWaterAndLaboratoryCustody(GameTestHelper h){
        var l=h.getLevel();
        var well=Line.at(h,2,2,ISL.get());
        l.setBlockAndUpdate(well.p.east(),INJECT.get().defaultBlockState());
        var ore=well.p.below(2);
        l.setBlockAndUpdate(ore,RadiationContent.URANINITE.get().defaultBlockState());
        var water=well.water(1000);well.energize(2400);
        var breed=Line.at(h,6,2,BREED.get());
        breed.insert(0,new ItemStack(Items.BREAD,2));breed.energize(160);
        var gmp=Line.at(h,10,2,Clinic.BENCH.get());
        var unchecked=SampleContent.sample("i131");
        h.assertTrue(!gmp.io.isItemValid(0,unchecked),"Unchecked medical sample accepted");
        var lot=new ClinicalBatch(UUID.randomUUID(),"i131",l.getGameTime(),1000,500,ClinicalBatch.VIAL);
        gmp.insert(0,lot.check(unchecked));gmp.energize(400);
        var radio=Line.at(h,2,6,RADIO.get());
        radio.insert(0,CASE.toStack());radio.energize(160);
        var nano=Line.at(h,6,6,NANO.get());nano.insert(0,DAMAGED.toStack());nano.energize(160);
        var cdi=Line.at(h,10,6,CDI.get());cdi.insert(0,SCANNED.toStack());cdi.insert(5,CLAD.toStack());cdi.energize(160);
        h.runAfterDelay(35,()->{
            h.assertTrue(water.getFluidInTank(0).isEmpty() && l.getBlockState(ore).is(Blocks.DEEPSLATE)
                    && well.power.getEnergyStored()==0,"Wrong well mass balance");
            well.expect(1,CAKE,3);
            h.assertTrue(breed.io.getStackInSlot(1).isEmpty() && breed.power.getEnergyStored()==160,"No source required");
            try(var user=new LabTestPlayer(l)){
                ((ProcessUnit)l.getBlockEntity(breed.p)).use(user,SampleContent.sample("co60"),ItemStack.EMPTY);
            }
            var drug=gmp.io.extractItem(1,1,false);
            h.assertTrue(drug.is(Clinic.IODINE.get()) && ClinicalBatch.read(drug).id().equals(lot.id()),"Batch provenance lost");
            gmp.insert(0,RadiationContent.BORAX.toStack());gmp.insert(2,new ItemStack(Items.SUGAR));
            radio.expect(1,OPEN,1);nano.expect(1,SCANNED,1);cdi.expect(1,REPAIRED,1);
        });
        h.runAfterDelay(88,()->{
            breed.expect(1,RATION,2);gmp.expect(1,Clinic.BPA,1);
            h.assertTrue(breed.power.getEnergyStored()==0 && gmp.power.getEnergyStored()==0,"Repeated sample handling");
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="process_energy",timeoutTicks=260)
    public static void unverifiedPowerRunsMachinesWithoutCleanSkyCredit(GameTestHelper h){
        var l=h.getLevel();var climate=ClimateData.get(l);
        climate.teach(390);
        var furnace=Line.at(h,2,5,ClimateContent.Kind.FURNACE.get());
        furnace.insert(0,new ItemStack(Materials.item("dusts/zirconium"),2));
        furnace.energize(3200);
        var dac=Line.at(h,10,4,ClimateContent.Kind.DAC.get());dac.energize(32000);
        var kiln=Line.at(h,6,4,ClimateContent.Kind.KILN.get());
        kiln.insert(0,new ItemStack(Items.COAL,2));kiln.energize(12800);
        var location=h.absolutePos(new BlockPos(6,2,9));
        l.setBlockAndUpdate(location,Grid.RACK.get().defaultBlockState());
        var frame=(Frame)l.getBlockEntity(location);
        frame.insert(Grid.PACK.toStack());
        var charger=l.getCapability(Capabilities.EnergyStorage.BLOCK,location,Direction.DOWN);
        h.assertTrue(charger!=null && charger.receiveEnergy(100,true)==100 && frame.stored()==0
                && charger.receiveEnergy(100,false)==100 && frame.stored()==90 && !charger.canExtract()
                && charger.extractEnergy(10,false)==0 && l.getCapability(Capabilities.ItemHandler.BLOCK,
                location,Direction.WEST)==null,"Lost conversion or extracted drawer");
        double before=climate.ppm();
        h.runAfterDelay(193,()->{
            furnace.expect(1,Materials.item("ingots/zirconium"),2);
            kiln.expect(1,ClimateContent.GRAPHITE,2);dac.expect(1,ClimateContent.STONE,1);
            h.assertTrue(climate.ppm()>=before && !climate.harvest(),"Anonymous FE claimed nuclear credit");
            h.assertTrue(dac.power.getEnergyStored()==0 && kiln.power.getEnergyStored()==0
                    && furnace.power.getEnergyStored()==0,"Batch debit mismatch");
            climate.teach(360);
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=150)
    public static void vanillaHoppersCanCycleAndCannotPullRawFeed(GameTestHelper h){
        var l=h.getLevel();var cell=Line.at(h,6,6,RADIO.get());
        var feed=cell.p.west();
        var drain=cell.p.below();
        l.setBlockAndUpdate(feed,Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING,Direction.EAST));
        l.setBlockAndUpdate(drain,Blocks.HOPPER.defaultBlockState());
        var from=(net.minecraft.world.Container)l.getBlockEntity(feed);
        var to=(net.minecraft.world.Container)l.getBlockEntity(drain);
        from.setItem(0,CASE.toStack(2));
        h.runAfterDelay(30,()->{
            h.assertTrue(from.isEmpty() && cell.io.getStackInSlot(0).getCount()==2 && to.isEmpty(),"Ejected unprocessed feed");
            cell.energize(320);
        });
        h.runAfterDelay(112,()->{
            h.assertTrue(to.countItem(OPEN.get())==2 && from.isEmpty() && cell.io.getStackInSlot(0).isEmpty()
                    && cell.io.getStackInSlot(1).isEmpty() && cell.power.getEnergyStored()==0,"Conveyor stalled or duplicated");
            h.succeed();
        });
    }

    @GameTest(template="megaplant",timeoutTicks=290,batch="helium_batch")
    public static void waterInletRequiresOperatingHeliumAndReturnsFilledVessel(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l)){
            var origin=new BlockPos(8,1,40);p.setYRot(180);
            p.setPos(Vec3.atBottomCenterOf(h.absolutePos(origin)));
            h.assertTrue(run(p,"demo vhtr_plant")==1,"Helium site");
            h.setBlock(origin.offset(8,2,-3),HYDRO.get());
            var line=Line.get(h,h.absolutePos(origin.offset(8,2,-3)));
            var fluid=line.water(1000);
            h.assertTrue(line.power!=null && !line.power.canReceive() && line.power.receiveEnergy(999,false)==0,
                    "Thermal recipe accepted unused electricity");
            line.insert(0,new ItemStack(Items.BUCKET));
            h.runAfterDelay(224,()->{
                line.expect(1,H2,1);
                h.assertTrue(fluid.getFluidInTank(0).isEmpty() && line.io.getStackInSlot(0).isEmpty(),"Free vessel or water");
                h.succeed();
            });
        }
    }

    @GameTest(template="lab",timeoutTicks=130)
    public static void runningSeparationTowerResistsPistonsAndWaterAndDropsOneFeed(GameTestHelper h) {
        var l=h.getLevel();
        var line=Line.at(h,5,5,TOWER.get());
        var upper=line.p.above();
        h.assertTrue(l.getBlockState(upper).is(com.nucleolab.NucleoLab.STATION_TOP.get()),"Two-cell tower required");
        line.insert(0,MONAZITE.toStack());
        line.energize(400);
        for(var at:List.of(line.p,upper)){
            for(var d:Direction.values())
                h.assertTrue(!net.minecraft.world.level.block.piston.PistonBaseBlock.isPushable(l.getBlockState(at),
                        l,at,d,true,d),"Piston can split a running tower "+at+" "+d);
            h.assertTrue(!l.getBlockState(at).canBeReplaced(Fluids.WATER),"Water can replace "+at);
        }
        l.setBlockAndUpdate(upper.above(),Blocks.WATER.defaultBlockState());
        h.runAfterDelay(10,()->{
            var be=l.getBlockEntity(line.p);
            h.assertTrue(be!=null && l.getBlockState(upper).is(com.nucleolab.NucleoLab.STATION_TOP.get())
                    && be.saveWithoutMetadata(l.registryAccess()).getCompound("BatchLine").getInt("Ticks")>0,
                    "Water destroyed a working tower");
            h.assertTrue(l.destroyBlock(upper,true) && !l.destroyBlock(line.p,true),"Double dismantle");
            var stacks=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
                    new net.minecraft.world.phys.AABB(line.p).inflate(2)).stream()
                    .map(net.minecraft.world.entity.item.ItemEntity::getItem).toList();
            h.assertTrue(stacks.stream().filter(x->x.is(MONAZITE.asItem())).mapToInt(ItemStack::getCount).sum()==1
                    && stacks.stream().filter(x->x.is(TOWER.asItem())).mapToInt(ItemStack::getCount).sum()==1
                    && stacks.stream().noneMatch(x->x.is(RARE.asItem())),"Lost or duplicated interrupted batch "+stacks);
            h.assertTrue(line.power.receiveEnergy(1,false)==0 &&
                    !line.io.insertItem(0,MONAZITE.toStack(),false).isEmpty(),"Cached port still active");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=130)
    public static void halfwaySaveAndCompetingHoppersCommitTheLotOnlyOnce(GameTestHelper h) {
        var l=h.getLevel();
        var start=Line.at(h,4,5,TOWER.get());
        var pos=start.p;
        start.insert(0,MONAZITE.toStack());start.energize(400);
        h.runAfterDelay(10,()->{
            var registry=l.registryAccess();
            var state=l.getBlockState(pos);
            var tag=l.getBlockEntity(pos).saveWithFullMetadata(registry);
            int done=tag.getCompound("BatchLine").getInt("Ticks");
            h.assertTrue(done>=9 && done<=11,"Not a halfway batch "+done);
            l.removeBlockEntity(pos);
            var restored=net.minecraft.world.level.block.entity.BlockEntity.loadStatic(pos,state,tag,registry);
            h.assertTrue(restored!=null,"No restored batch");
            l.setBlockEntity(restored);
            var live=Line.get(h,pos);
            h.assertTrue(start.io.getStackInSlot(0).isEmpty() && live.power.getEnergyStored()==400
                    && live.io.getStackInSlot(0).getCount()==1,"Detached batch reference");
        });
        h.runAfterDelay(24,()->{
            var first=Line.get(h,pos);
            var second=l.getCapability(Capabilities.ItemHandler.BLOCK,pos,Direction.NORTH);
            h.assertTrue(first.io.getStackInSlot(0).isEmpty() && first.power.getEnergyStored()==0,
                    "Batch restarted or charged twice");
            var promised=second.extractItem(2,64,true);
            first.expect(1,SampleContent.SAMPLE,1);first.expect(2,RARE,2);
            h.assertTrue(promised.getCount()==2 && second.extractItem(2,64,false).isEmpty(),"Second hopper duplicated a quoted product");
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="station_top")
    public static void waterFlowCannotStripTheUpperFitting(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,4,4));
        l.setBlockAndUpdate(p,TOWER.get().defaultBlockState());
        var cap=l.getBlockState(p.above());
        h.assertTrue(cap.is(com.nucleolab.NucleoLab.STATION_TOP.get()),"No cap");
        l.setBlockAndUpdate(p.above(2),Blocks.WATER.defaultBlockState());
        h.runAfterDelay(12,()->{
            h.assertTrue(l.getBlockState(p.above())==cap && l.getBlockState(p).is(TOWER.get()),
                    "Natural flow took a machine fitting");
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="station_top")
    public static void bucketsCannotWashOutRegisteredInstruments(GameTestHelper h) {
        var fragile=new java.util.TreeSet<String>();
        var l=h.getLevel();
        var probe=h.absolutePos(new BlockPos(5,5,5));
        int shapes=0;
        for(var block:net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
            var key=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
            if(!key.getNamespace().equals("nucleolab") || block instanceof com.nucleolab.light.HandTorch)continue;
            if(!block.defaultBlockState().hasBlockEntity() && !(block instanceof com.nucleolab.oncology.StationTop)
                    && !(block instanceof com.nucleolab.oncology.Station)
                    && !(block instanceof com.nucleolab.machine.InstrumentBlock)
                    && !(block instanceof com.nucleolab.machine.EquipmentBlock)
                    && !(block instanceof com.nucleolab.light.Wire))continue;
            for(var s:block.getStateDefinition().getPossibleStates()){
                if(!s.isCollisionShapeFullBlock(l,probe)){
                    shapes++;
                    h.assertTrue(!s.isSuffocating(l,probe) && !s.isViewBlocking(l,probe) && !s.isSolidRender(l,probe),
                            "Partial instrument became an opaque or suffocating cube "+s);
                }
                if(s.canBeReplaced(Fluids.WATER) || s.canBeReplaced(Fluids.LAVA)){
                    fragile.add(key.getPath());break;
                }
            }
        }
        System.out.println("NucleoLab non-cubic dry equipment states="+shapes);
        h.assertTrue(shapes>0 && fragile.isEmpty(),"Washable equipment "+fragile);
        h.succeed();
    }
}
