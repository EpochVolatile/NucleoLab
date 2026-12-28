package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.advanced.ModernSpectrometerBlockEntity;
import com.nucleolab.command.*;
import com.nucleolab.detector.*;
import com.nucleolab.engfrontier.EngFrontierContent;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.gametest.ResearchCampusGameTests.Plot;
import com.nucleolab.machine.SpectrometerBench;
import com.nucleolab.physics.detector.DetectorArchetype;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class PrecisionCampusGameTests {
    @GameTest(template="lab")
    public static void sixIndependentLaboratories(GameTestHelper h) {
        var rooms=List.of("penning_trap","wu_cryostat","ucn_bottle","alpha_g_tower",
                "radiobiology_lab","th229_nuclear_clock");
        for(int i=0;i<rooms.size();i++)for(int j=i+1;j<rooms.size();j++){
            var a=ScaleSites.halls(rooms.get(i)).getFirst().plan().blocks();
            var b=ScaleSites.halls(rooms.get(j)).getFirst().plan().blocks();
            long identical=a.entrySet().stream().filter(e->e.getKey().getY()>0&&!e.getValue().isAir()
                    &&e.getValue().equals(b.get(e.getKey()))).count();
            long total=Math.min(a.entrySet().stream().filter(e->e.getKey().getY()>0&&!e.getValue().isAir()).count(),
                    b.entrySet().stream().filter(e->e.getKey().getY()>0&&!e.getValue().isAir()).count());
            h.assertTrue(100*identical<30*total,rooms.get(i)+" and "+rooms.get(j)+" "+identical+"/"+total);
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void actualCommandWingsCoverEveryMonument(GameTestHelper h) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        var missing=EnumSet.allOf(MonumentalKind.class);
        var root=h.getLevel().getServer().getCommands().getDispatcher().getRoot().getChild("nucleolab");
        try(var p=new LabTestPlayer(h.getLevel())){
            for(String campus:List.of("gif_park","ic_campus","fusion_park","nuclear_medicine_center",
                    "accelerator_isotope_center","nuclear_city","megascience_park",
                    "quantum_nuclear_lab","precision_frontier_wing","quantum_bio_wing",
                    "nuclear_history_museum","nobel_hall","engineering_frontier_hall",
                    "advanced_lab","detector_park","applied_nuclear_park",
                    "grand_20_sanctuary","centennial_pavilion","civilization_pavilion",
                    "frontier_spaceport","cosmos_antimatter_dome")){
                var entry=root.getChild(campus).getChild("full");
                h.assertTrue(entry!=null&&entry.getCommand()!=null&&root.getChild("scale").getChild(campus).getChild("size")!=null,campus);
                if(Set.of("gif_park","ic_campus","fusion_park").contains(campus)){
                    for(var wing:ScaleSites.halls(campus))missing.remove(wing.kind());
                }else{
                    for(var id:ResearchCampus.exhibits(p,campus))
                        missing.remove(ScaleSites.halls(id).getFirst().kind());
                }
            }
        }
        h.assertTrue(missing.isEmpty(),"Absent wings "+missing);
        h.succeed();
    }

    private static HallConsole console(Plot s,int z){
        return (HallConsole)s.level.getBlockEntity(s.at(0,1,z));
    }
    private static void run(LabTestPlayer p,HallConsole lab,int action){
        p.inspect(lab).clickMenuButton(p,action);
    }
    private static net.minecraft.nbt.CompoundTag measurement(HallConsole lab) {
        var item=lab.inventory().getStackInSlot(0);
        var data=item.get(DataComponents.CUSTOM_DATA);
        return data==null?new net.minecraft.nbt.CompoundTag():data.copyTag().getCompound("NucleoLabMeasurement");
    }

    @GameTest(template="lab")
    public static void clockCrystalAndAmsWheel(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel())){
            for(var key:List.of("th229_nuclear_clock","ams_facility"))try(var s=new Plot(h,p,Direction.NORTH,key)){
                var lab=console(s,3);
                var item=lab.inventory().extractItem(0,64,false);
                run(p,lab,5);
                h.assertTrue(!lab.running()&&measurement(lab).isEmpty()&&lab.hallReading(12)>0,"Dry "+key);
                if(key.startsWith("ams"))run(p,lab,118);
                lab.inventory().setStackInSlot(0,item);
                run(p,lab,5);
                var result=measurement(lab);
                h.assertTrue(lab.running()&&result.hasUUID("Id")&&result.getInt("Value")>0,"Recorded "+key);
                if(key.startsWith("ams")){
                    h.assertTrue(result.getInt("Wheel")==2&&result.getString("Channel").equals("pu244"),"Wrong target");
                    run(p,lab,118);
                    h.assertTrue(lab.hallReading(10)==0,"Stale date at next target");
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void slidingDetectorAndTwoLifetimeMethods(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel())){
            try(var s=new Plot(h,p,Direction.WEST,"neutron_sans")){
                var lab=console(s,3);
                run(p,lab,4);
                int first=lab.hallReading(11);
                var stop=s.at(6,2,10);
                s.level.setBlock(stop,Blocks.BARREL.defaultBlockState(),18);
                run(p,lab,118);
                h.assertTrue(lab.hallReading(9)==4&&s.level.getBlockState(stop).is(Blocks.BARREL),"Blocked slide");
                s.level.setBlock(stop,Blocks.AIR.defaultBlockState(),18);
                run(p,lab,118);
                run(p,lab,4);
                h.assertTrue(lab.running()&&lab.hallReading(11)<first&&lab.hallReading(9)==8
                        &&s.level.getBlockState(s.at(8,2,10)).is(Blocks.AMETHYST_BLOCK),"Slide did not change q");
                lab.inventory().extractItem(1,1,false);
                run(p,lab,4);
                h.assertTrue(!lab.running(),"Mirror alone");
                lab.inventory().setStackInSlot(1,new ItemStack(Items.HONEY_BOTTLE));
                run(p,lab,4);
                h.assertTrue(lab.running()&&((com.nucleolab.precision.NeutronOpticsBlockEntity)lab).holder().name().contains("ENZYME"),"Specimen");
                run(p,lab,118);run(p,lab,118);
            }
            try(var s=new Plot(h,p,Direction.EAST,"ucn_bottle")){
                var lab=console(s,3);
                for(int i:new int[]{1,0}){
                    run(p,(HallConsole)s.level.getBlockEntity(i==1?s.at(9,1,5):s.at(-5,1,4)),4);
                    h.assertTrue(lab.running()&&lab.hallReading(9)==i,"Separate lifetime methods "+i);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void actualBatchCouponSaltAndVeto(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel())){
            for(String key:List.of("gamma_bunker","divertor_testbed","msr_chemistry_loop"))
                try(var s=new Plot(h,p,Direction.SOUTH,key)){
                    var lab=console(s,key.startsWith("gamma")?2:3);
                    run(p,lab,4);
                    var sample=measurement(lab);
                    h.assertTrue(lab.running()&&sample.hasUUID("Id")&&sample.getInt("Value")>0,"Trace "+key);
                    var returned=lab.inventory().extractItem(0,64,false);
                    run(p,lab,4);
                    h.assertTrue(!lab.running()&&returned.has(DataComponents.LORE),"Release "+key);
                    if(key.startsWith("divertor")){
                        lab.inventory().setStackInSlot(0,new ItemStack(EngFrontierContent.TUNGSTEN_MONOBLOCK_TILE.get()));
                        run(p,lab,4);
                        h.assertTrue(measurement(lab).getInt("Before")==0&&!sample.getUUID("Id").equals(measurement(lab).getUUID("Id")),"Fresh W");
                    }else if(key.startsWith("msr")){
                        lab.inventory().setStackInSlot(0,returned);
                        run(p,(HallConsole)s.level.getBlockEntity(s.at(5,1,4)),4);
                        h.assertTrue(lab.running()&&measurement(lab).getString("Reading").contains("Xe")
                                &&lab.hallReading(9)>0&&lab.hallReading(10)>0,"FLiBe assay");
                    }else{
                        lab.inventory().setStackInSlot(0,returned);
                        run(p,lab,4);
                        h.assertTrue(!lab.running()&&lab.hallReading(12)==34,"Cannot report twice");
                    }
                }
            try(var s=new Plot(h,p,Direction.WEST,"legend_ge76")){
                var lab=console(s,3);
                run(p,lab,4);
                h.assertTrue(!lab.running(),"Raw Ge");
                run(p,lab,118);run(p,lab,4);
                h.assertTrue(lab.running()&&lab.hallReading(9)==16,"Online");
                int background=lab.hallReading(10);
                var lead=s.at(1,2,10);
                s.level.setBlock(lead,Blocks.AIR.defaultBlockState(),18);
                p.inspect(lab);
                h.assertTrue(lab.hallReading(9)==12,"Loss of channel");
                var shield=s.at(4,3,8);
                var block=s.level.getBlockState(shield);
                s.level.setBlock(shield,Blocks.AIR.defaultBlockState(),18);
                p.inspect(lab);
                h.assertTrue(lab.halted()&&lab.hallReading(10)>background,"Veto fault");
                s.level.setBlock(shield,block,18);
                s.level.setBlock(lead,Blocks.WAXED_COPPER_GRATE.defaultBlockState(),18);
                run(p,lab,117);run(p,lab,4);
                h.assertTrue(lab.running()&&lab.hallReading(9)==16&&lab.hallReading(10)==background,"Recovery");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void threeSpectrometersOneStandard(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel());var s=new Plot(h,p,Direction.SOUTH,"advanced_lab")){
            int i=0;
            var shapes=new HashSet<Object>();
            for(int x:new int[]{-6,0,6}){
                var pos=s.at(x,1,x==0?22:25);
                var station=(ModernSpectrometerBlockEntity)s.level.getBlockEntity(pos);
                var state=s.level.getBlockState(pos);
                h.assertTrue(station.visualProbeKind()==++i&&state.getValue(SpectrometerBench.HEAD)==i,"Head "+i);
                shapes.add(state.getShape(s.level,pos));
                var id=station.acquireAndExport(null);
                if(i==1)h.assertTrue("cs137".equals(id)&&Math.abs(station.evaluateCzt().fwhmPercent662()-1.45)<.01,"CZT");
                if(i==2)h.assertTrue("cs137".equals(id)&&Math.abs(station.evaluateLaBr3().fwhmPercent662()-2.8)<.01,"LaBr");
                if(i==3){
                    h.assertTrue(!station.evaluateSdd().resolvedCleanly()&&station.inventory().getStackInSlot(3).isEmpty(),"SDD gamma rejection");
                    station.inventory().setStackInSlot(1,SampleContent.sample("fe55"));
                    h.assertTrue(station.evaluateSdd().resolvedCleanly()&&station.evaluateSdd().fwhmEvAt59KeV()==125,"SDD Mn K");
                }
            }
            h.assertTrue(shapes.size()==3,"Separate models");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void sourceSelectsMassAndPolarizerNeedsBothPorts(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel())){
            try(var s=new Plot(h,p,Direction.EAST,"penning_trap")){
                var lab=console(s,3);
                run(p,lab,5);
                int li=lab.hallReading(10);
                run(p,lab,0);
                h.assertTrue(lab.hallReading(10)==li,"Panel overrode the mounted ion");
                lab.inventory().setStackInSlot(0,SampleContent.sample("sn132"));
                run(p,lab,5);
                h.assertTrue(lab.running()&&Math.abs(lab.hallReading(10)-li*10.0*11.04372/131.93906)<2,"Tin resonance");
                lab.inventory().setStackInSlot(0,SampleContent.sample("co60"));
                run(p,lab,5);
                h.assertTrue(!lab.running()&&lab.hallReading(10)==0,"Unknown ion");
            }
            try(var s=new Plot(h,p,Direction.NORTH,"wu_cryostat")){
                var lab=console(s,3);
                for(int slot:new int[]{0,1}){
                    var part=lab.inventory().extractItem(slot,64,false);
                    run(p,lab,3);
                    h.assertTrue(!lab.running()&&lab.hallReading(12)==22,"Missing component "+slot);
                    lab.inventory().setStackInSlot(slot,part);
                }
                run(p,lab,3);
                h.assertTrue(lab.running(),"Both Wu ports");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void targetWheelRejectsWrongMaterialAndFollowsChannel(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel());var s=new Plot(h,p,Direction.SOUTH,"ams_facility")){
            var lab=console(s,3);
            run(p,lab,0);
            run(p,lab,5);
            h.assertTrue(!lab.running()&&measurement(lab).isEmpty(),"A Pu standard cannot stand in for quartz");
            lab.inventory().setStackInSlot(0,new ItemStack(Items.QUARTZ));
            run(p,lab,5);
            h.assertTrue(lab.running()&&measurement(lab).getString("Channel").equals("be10"),"10Be");
            run(p,lab,0);
            lab.inventory().setStackInSlot(0,new ItemStack(Items.CHARCOAL));
            run(p,lab,5);
            h.assertTrue(lab.running()&&measurement(lab).getInt("Value")==5730,"Carbon standard");
            run(p,lab,0);
            lab.inventory().setStackInSlot(0,new ItemStack(Items.QUARTZ));
            run(p,lab,5);
            h.assertTrue(lab.running()&&measurement(lab).getString("Channel").equals("al26"),"26Al");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void microbeamSampleAndFrozenEvent(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel())){
            try(var s=new Plot(h,p,Direction.WEST,"radiobiology_lab")){
                var lab=console(s,3);
                var specimen=lab.inventory().extractItem(0,64,false);
                run(p,lab,4);
                h.assertTrue(!lab.running(),"Dry stage");
                lab.inventory().setStackInSlot(0,specimen);
                run(p,lab,118);run(p,lab,4);
                var data=measurement(lab);
                h.assertTrue(data.hasUUID("Id")&&data.getString("Reading").startsWith("B")
                        &&data.getString("Reading").contains("OER"),"Cell stage B");
            }
            try(var s=new Plot(h,p,Direction.NORTH,"bubble_chamber")){
                var lab=console(s,3);
                run(p,lab,0);run(p,lab,0);run(p,lab,4);
                h.assertTrue(lab.running()&&lab.hallReading(10)==2,"Neutral current");
                run(p,lab,0);run(p,lab,118);
                h.assertTrue(lab.hallReading(8)==3&&lab.hallReading(9)==1,"Replay kept the original channel");
                run(p,lab,4);
                h.assertTrue(lab.running()&&lab.hallReading(10)==3&&lab.hallReading(9)==2,"Charged current");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void preparationToDetectorToMca(GameTestHelper h){
        try(var p=new LabTestPlayer(h.getLevel());var s=new Plot(h,p,Direction.NORTH,"detector_park")){
            var tube=(GasTubeFabricatorBlockEntity)s.level.getBlockEntity(s.at(-22,1,32));
            var gas=(GasDetectorTestBenchBlockEntity)s.level.getBlockEntity(s.at(-22,1,23));
            var counter=(McaSpectrometerBlockEntity)s.level.getBlockEntity(s.at(-26,1,31));
            tube.configure(DetectorArchetype.PROPORTIONAL_COUNTER,true,100,true,true,10);
            h.assertTrue(tube.fabricateNow(p),"P10 assembly");
            gas.inventory().setStackInSlot(0,tube.inventory().extractItem(5,1,false));
            h.assertTrue(gas.calibrateAndExport(p),"P10 plateau");
            counter.inventory().setStackInSlot(0,gas.inventory().extractItem(0,1,false));
            h.assertTrue("u238".equals(counter.identifyAndExport(p))&&!counter.inventory().getStackInSlot(3).isEmpty(),"P10 alpha spectrum");
            var fab=(SemiconductorFabBenchBlockEntity)s.level.getBlockEntity(s.at(22,1,32));
            var silicon=(SemiconductorTestBenchBlockEntity)s.level.getBlockEntity(s.at(17,1,25));
            var charge=(McaSpectrometerBlockEntity)s.level.getBlockEntity(s.at(22,1,28));
            h.assertTrue(fab.fabricateNow(),"SBD fabrication");
            silicon.inventory().setStackInSlot(0,fab.inventory().extractItem(5,1,false));
            h.assertTrue(silicon.calibrateAndExport(p),"SBD leakage");
            charge.inventory().setStackInSlot(0,silicon.inventory().extractItem(0,1,false));
            h.assertTrue("am241".equals(charge.identifyAndExport(p))&&!charge.inventory().getStackInSlot(3).isEmpty(),"SBD spectrum");
            var glove=(GloveboxAssemblyBenchBlockEntity)s.level.getBlockEntity(s.at(3,1,23));
            var mca=(McaSpectrometerBlockEntity)s.level.getBlockEntity(s.at(0,1,30));
            h.assertTrue(glove.assembleNow(),"PMT assembly");
            mca.inventory().setStackInSlot(0,glove.inventory().extractItem(5,1,false));
            mca.inventory().setStackInSlot(1,SampleContent.sample("cs137"));
            h.assertTrue(mca.calibrateCs137(),"Cs standard");
            mca.inventory().setStackInSlot(1,SampleContent.sample("co60"));
            h.assertTrue(mca.calibrateCo60(),"Co standard");
            mca.inventory().setStackInSlot(1,SampleContent.sample("k40"));
            h.assertTrue(!mca.identifyAndExport(p).isEmpty()&&!mca.inventory().getStackInSlot(3).isEmpty(),"PMT spectrum");
        }
        h.succeed();
    }
}
