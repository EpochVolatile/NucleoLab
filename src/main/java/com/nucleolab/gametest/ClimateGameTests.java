package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.*;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.reactor.ReactorState;
import com.nucleolab.power.*;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.climate.ClimateContent.*;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ClimateGameTests {
    private static ClimateUnit machine(ServerLevel l,BlockPos p,Kind k){
        l.setBlockAndUpdate(p,k.get().defaultBlockState());
        return (ClimateUnit)l.getBlockEntity(p);
    }

    @GameTest(template="campus",batch="surveyForest")
    public static void compassFindsSevenNaturalLayersNotTheSampleShelf(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(10,4,10));
        var shelf=p.east(1);
        var vein=p.east(84);
        // Warm a remote chunk as a player would. The search must never generate chunks.
        l.getChunkAt(vein);
        var prior=l.getBlockState(vein);
        var prop=com.nucleolab.field.DepositBlock.NATURAL;
        var kinds=java.util.List.of(RadiationContent.URANINITE.get(),RadiationContent.GALENA.get(),RadiationContent.BORAX.get(),
                com.nucleolab.field.Field.MONAZITE.get(),com.nucleolab.field.Field.ZIRCON.get(),
                com.nucleolab.field.Field.FLUOR.get(),com.nucleolab.field.Field.BRINE.get());
        try{
            for(int n=0;n<kinds.size();n++){
                var ore=kinds.get(n);
                h.assertTrue(SurveyTool.missingHint(ore).equals(switch(n){
                    case 3 -> "missing_shore"; case 6 -> "missing_salt"; default -> "missing";
                }),"Surface deposits need biome hints "+n);
                h.assertTrue(SurveyTool.target(n)==ore&&SurveyTool.target(n+7)==ore,"Compass order "+n);
                l.setBlockAndUpdate(shelf,ore.defaultBlockState());
                l.setBlockAndUpdate(vein,ore.defaultBlockState().setValue(prop,true));
                h.assertTrue(vein.equals(SurveyTool.findNatural(l,p,ore)),"Natural layer past chunk four: "+ore);
                h.assertTrue(SurveyTool.findNatural(l,p.west(13),ore)==null,"Outside 96 blocks");
            }
        }finally{
            l.setBlockAndUpdate(vein,prior);
            l.removeBlock(shelf,false);
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="campus24")
    public static void schoolAndEnergyCampusCheckEveryOrientation(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(23,2,23));
        try(var p=new LabTestPlayer(l)){
            p.setPos(base.getBottomCenter());
            for(String cmd:new String[]{"village_school","climate_station"})for(Direction f:Direction.Plane.HORIZONTAL){
                p.setYRot(f.toYRot());
                var floor=base.relative(f,4);
                var inside=base.relative(f,10).above();
                l.setBlockAndUpdate(inside,Blocks.BARREL.defaultBlockState());
                var barrel=l.getBlockEntity(inside);
                h.assertTrue(run(p,cmd+" size")==0 && run(p,cmd)==0 && barrel==l.getBlockEntity(inside) && l.isEmptyBlock(floor),"Reject occupied "+cmd+f);
                l.removeBlock(inside,false);
                h.assertTrue(run(p,cmd+" size")==1 && l.isEmptyBlock(floor),"Read-only preview");
                h.assertTrue(run(p,cmd)==1,"Build "+cmd+" "+f);
                var right=f.getClockWise();
                if(cmd.equals("village_school")){
                    h.assertTrue(l.getBlockState(base.relative(f,12).above()).is(Kind.PODIUM.get()),"Missing podium");
                    h.assertTrue(l.getBlockState(floor.relative(right,5).above()).is(Kind.BOILER.get()),"Missing coal boiler");
                    h.assertTrue(l.getBlockState(floor.relative(right,5).above()).getValue(com.nucleolab.climate.ScienceBlock.AXIS)==f,"Boiler facing");
                }else{
                    h.assertTrue(l.getBlockState(base.relative(f,7).relative(right,8).above()).is(Kind.DAC.get()),"Missing DAC");
                    var gen=l.getBlockState(base.relative(f,5).relative(right,-3).above());
                    h.assertTrue(gen.is(Kind.GENERATOR.get()) && gen.getValue(com.nucleolab.climate.ScienceBlock.AXIS)==f,"Generator facing");
                }
                int arcs=0;
                for(var b:BlockPos.betweenClosed(base.offset(-20,0,-20),base.offset(20,15,20))){
                    var state=l.getBlockState(b);
                    if(state.is(NucleoLab.ARC_SECTION.get()))arcs++;
                    if(!state.isAir())l.setBlock(b,Blocks.AIR.defaultBlockState(),18);
                }
                h.assertTrue(arcs>30,"Missing curved architectural members");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="school24")
    public static void curriculumIsPersonalAndCompassFindsOre(GameTestHelper h){
        var l=h.getLevel();var pos=h.absolutePos(new BlockPos(6,2,6));
        l.setBlockAndUpdate(pos.below(),Blocks.STONE.defaultBlockState());
        for(var dir:Direction.Plane.HORIZONTAL)l.setBlockAndUpdate(pos.relative(dir).below(),Blocks.STONE.defaultBlockState());
        var desk=machine(l,pos,Kind.PODIUM);desk.invite();
        h.runAfterDelay(46,()->{
            var list=l.getEntitiesOfClass(Villager.class,new AABB(pos).inflate(6),School::mentor);
            h.assertTrue(!list.isEmpty() && !list.getFirst().getOffers().isEmpty(),"Mentor has a profession and trades");
            try(var a=new LabTestPlayer(l);var b=new LabTestPlayer(l)){
                a.setPos(pos.getCenter());b.setPos(pos.getCenter());
                School.consult(a);
                var mist=machine(l,pos.west(2),Kind.TRACK);
                var meter=machine(l,pos.east(2),Kind.METER);
                var board=machine(l,pos.south(2),Kind.BOARD);
                mist.use(a,ItemStack.EMPTY);mist.use(a,ItemStack.EMPTY);
                meter.use(a,ItemStack.EMPTY);board.use(a,ItemStack.EMPTY);
                a.setShiftKeyDown(true);
                var counter=RadiationContent.GEIGER.toStack();
                h.assertTrue(counter.doesSneakBypassUse(l,pos.east(2),a),
                        "New counter in the selected slot must not intercept the shielding lesson");
                h.assertFalse(counter.doesSneakBypassUse(l,pos.south(2),a),"Only bypass the Geiger desk");
                meter.use(a,ItemStack.EMPTY);
                School.consult(a);
                h.assertTrue(a.getInventory().countItem(COMPASS.get())==1,"Two credits unlock the compass");
                board.use(a,ItemStack.EMPTY);a.setShiftKeyDown(false);
                var bp=pos.north(3);machine(l,bp,Kind.BOILER);
                a.setItemInHand(InteractionHand.MAIN_HAND,SCANNER.toStack());
                SCANNER.get().useOn(new UseOnContext(a,InteractionHand.MAIN_HAND,new BlockHitResult(bp.getCenter(),Direction.UP,bp,false)));
                School.consult(a);School.consult(a);
                h.assertTrue(a.getInventory().countItem(PLAN.get())==1 && a.getInventory().countItem(COMPASS.get())==1,"One-time rank rewards");
                h.assertTrue(ClimateData.get(l).study(b.getUUID())==0,"Separate player records");
                for(var ore:new Block[]{RadiationContent.BORAX.get(),RadiationContent.URANINITE.get(),RadiationContent.GALENA.get()}){
                    l.setBlockAndUpdate(bp,ore.defaultBlockState());
                    h.assertTrue(bp.equals(SurveyTool.find(l,pos,ore)),"Compass matches selected ore");
                }
            }
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="fuel24")
    public static void countBurnsOnlyOnIgnition(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(4,2,4));var d=ClimateData.get(l);
        d.teach(379.9);
        Item[] fuels={Items.COAL,Items.CHARCOAL,Items.COAL_BLOCK};
        Block[] blocks={Blocks.FURNACE,Blocks.BLAST_FURNACE,Blocks.SMOKER};
        for(int i=0;i<3;i++){
            var pos=p.east(i);var state=blocks[i].defaultBlockState();
            l.setBlockAndUpdate(pos,state);
            var be=(AbstractFurnaceBlockEntity)l.getBlockEntity(pos);
            double before=d.ppm();
            be.setItem(1,new ItemStack(fuels[i],2));
            AbstractFurnaceBlockEntity.serverTick(l,pos,state,be);
            h.assertTrue(before==d.ppm(),"Idle fuel must not count");
            be.setItem(0,new ItemStack(i==2?Items.BEEF:Items.RAW_IRON));
            AbstractFurnaceBlockEntity.serverTick(l,pos,state,be);
            AbstractFurnaceBlockEntity.serverTick(l,pos,l.getBlockState(pos),be);
            double expected=Atmosphere.change(before,Atmosphere.fuel(i==2?10:1,i==1),1);
            h.assertTrue(Math.abs(expected-d.ppm())<1e-7,"Count consumed fuel once "+blocks[i]);
        }
        h.assertTrue(d.stage()==Atmosphere.Stage.HAZE && d.pm(l,p)>0,"Cross first threshold");
        var gen=machine(l,p.south(2),Kind.GENERATOR);
        var smelter=machine(l,p.south(3),Kind.FURNACE);
        try(var p1=new LabTestPlayer(l)){
            var coal=new ItemStack(Items.COAL);
            gen.use(p1,coal);
            h.assertTrue(coal.isEmpty() && gen.automation().getStackInSlot(0).is(Items.COAL),"Manual insertion must not clear the transferred stack");
        }
        h.assertTrue(gen.automation().extractItem(0,1,false).isEmpty(),"Input extraction blocked");
        h.assertTrue(!smelter.automation().insertItem(1,new ItemStack(Items.DIAMOND),false).isEmpty(),"Output insertion blocked");
        double prior=d.ppm();
        h.runAfterDelay(15,()->{
            h.assertTrue(smelter.energy()>0 && d.ppm()>prior,"Coal sends FE and emissions");
            d.teach(360);h.succeed();
        });
    }

    @GameTest(template="lab",batch="ecology24",skyAccess=true)
    public static void coveredFarmsAndReversibleHarvest(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(6,2,6));var d=ClimateData.get(l);
        d.teach(580);
        l.setBlockAndUpdate(p.below(),Blocks.FARMLAND.defaultBlockState());
        l.setBlockAndUpdate(p,Blocks.WHEAT.defaultBlockState());
        l.setBlockAndUpdate(p.above(3),Blocks.GLASS.defaultBlockState());
        int stopped=0,boost=0;
        for(int i=0;i<256;i++){
            var e=new net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre(l,p,l.getBlockState(p));
            ClimateEvents.crops(e);if(e.getResult().name().equals("DO_NOT_GROW"))stopped++;
        }
        h.assertTrue(stopped==0,"Greenhouse shield");
        l.removeBlock(p.above(3),false);
        h.assertTrue(l.canSeeSky(p.above()),"Uncovered farm");
        for(int i=0;i<256;i++){
            var e=new net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre(l,p,l.getBlockState(p));
            ClimateEvents.crops(e);if(e.getResult().name().equals("DO_NOT_GROW"))stopped++;
        }
        h.assertTrue(stopped>80 && stopped<230,"Severe crop penalty");
        d.teach(380.2);d.remove(Atmosphere.netCapture(Atmosphere.DAC_FE,true),true);
        for(int i=0;i<256;i++){
            var e=new net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre(l,p,l.getBlockState(p));
            ClimateEvents.crops(e);if(e.getResult().name().equals("GROW"))boost++;
        }
        h.assertTrue(boost>10 && boost<160,"Harvest after recovery");
        d.teach(360);h.succeed();
    }

    @GameTest(template="lab",batch="sharing24")
    public static void splitEachHeatPulseBeforeAdjacentBuffers(GameTestHelper h){
        var l=h.getLevel();var t=h.absolutePos(new BlockPos(5,2,5));
        l.setBlockAndUpdate(t,PowerContent.TURBINE.get().defaultBlockState());
        l.setBlockAndUpdate(t.north(),PowerContent.EXCHANGER.get().defaultBlockState());
        var link=new HeatExchangerBlock.Link((HeatExchangerBlock.Entity)l.getBlockEntity(t.north()),(SteamTurbineBlock.Entity)l.getBlockEntity(t));
        var state=new ReactorState(1,1,1,460,5,1,false,true,"operating");
        var a=machine(l,t.east(2),Kind.DAC);
        var b=machine(l,t.west(2),Kind.KILN);
        var c=machine(l,t.south(2),Kind.FURNACE);
        for(var u:new ClimateUnit[]{a,b,c})h.assertTrue(u.connect(t),"Link");
        int n=link.transfer(state,state,.035,.05);
        h.assertTrue(n>0 && a.energy()+b.energy()+c.energy()==n && Math.abs(a.energy()-c.energy())<=1,"Fair split and FE conservation");
        l.removeBlock(a.getBlockPos(),false);
        int before=a.energy(),sum=b.energy()+c.energy();
        int more=link.transfer(state,state,.035,.05);
        h.assertTrue(before==a.energy() && b.energy()+c.energy()==sum+more,"Disconnect removed load");
        h.succeed();
    }

    @GameTest(template="lab",batch="clean24",timeoutTicks=650)
    public static void nuclearHeatPowersIndustryAndRecoversSky(GameTestHelper h){
        var l=h.getLevel();var pos=h.absolutePos(new BlockPos(5,2,5));
        var d=ClimateData.get(l);d.teach(380.1);
        var t=pos.north(2);
        l.setBlockAndUpdate(t,PowerContent.TURBINE.get().defaultBlockState());
        l.setBlockAndUpdate(t.north(),PowerContent.EXCHANGER.get().defaultBlockState());
        var link=new HeatExchangerBlock.Link((HeatExchangerBlock.Entity)l.getBlockEntity(t.north()),(SteamTurbineBlock.Entity)l.getBlockEntity(t));
        var state=new ReactorState(1,1,1,460,5,1,false,true,"operating");
        h.assertTrue(link.transfer(state,state,.035,10)>100000,"Heat cycle delivers turbine FE");
        var furnace=machine(l,pos,Kind.FURNACE);
        var kiln=machine(l,pos.west(2),Kind.KILN);
        var grid=machine(l,pos.east(2),Kind.GRID);
        var boiler=machine(l,pos.east(3),Kind.BOILER);
        var tower=machine(l,pos.south(2),Kind.DAC);
        h.assertTrue(!tower.connect(pos) && tower.port()==null && kiln.port()==null,"Untagged FE cannot earn nuclear capture");
        for(var unit:new ClimateUnit[]{grid,kiln,furnace,tower})h.assertTrue(unit.connect(t),"Turbine linked");
        furnace.automation().insertItem(0,new ItemStack(Items.RAW_IRON),false);
        kiln.automation().insertItem(0,new ItemStack(Items.CHARCOAL),false);
        try(var p=new LabTestPlayer(l)){
            p.setPos(pos.getCenter());grid.use(p,ItemStack.EMPTY);
            h.assertTrue(boiler.heated(),"District switch");
        }
        h.runAfterDelay(545,()->{
            h.assertTrue(furnace.automation().getStackInSlot(1).is(Items.IRON_INGOT),"Electric recipe");
            h.assertTrue(kiln.automation().getStackInSlot(1).is(GRAPHITE.get()),"Graphitization");
            h.assertTrue(tower.automation().getStackInSlot(1).is(STONE.asItem()),"Solid carbon stored");
            h.assertTrue(boiler.getBlockState().getValue(ScienceBlock.Boiler.CLEAN) && d.harvest() && d.ppm()<380 && boiler.heated(),"Blue harvest");
            var restored=ClimateData.load(d.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
            h.assertTrue(restored.harvest() && restored.ppm()==d.ppm(),"Saved atmosphere");
            d.teach(360);h.succeed();
        });
    }
}
