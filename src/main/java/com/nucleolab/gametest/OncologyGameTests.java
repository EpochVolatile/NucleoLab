package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.*;
import com.nucleolab.climate.ClimateData;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.metrology.*;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.BeamModality;
import com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.IsotopeTarget;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.physics.oncology.Exposure.*;
import com.nucleolab.physics.oncology.Theranostics.Route;
import com.nucleolab.quantumbio.NuclearMriBlockEntity;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.oncology.Clinic.*;
import static com.nucleolab.gametest.ResearchCampusGameTests.Plot;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public class OncologyGameTests {
    @GameTest(template="lab")
    public static void climate241WithoutHealthHistory(GameTestHelper h){
        // Values from the 24.1.0 village save before the first simulation tick.
        var l=h.getLevel();
        var old=new net.minecraft.nbt.CompoundTag();
        old.putDouble("ppm",479.125);old.putBoolean("dirtySky",true);old.putBoolean("restored",false);
        old.putLong("coal",0);old.putLong("nuclear",42);old.put("chunks",new net.minecraft.nbt.CompoundTag());
        var pupils=new net.minecraft.nbt.CompoundTag();
        pupils.putInt(new java.util.UUID(1,2).toString(),13);old.put("pupils",pupils);
        var climate=ClimateData.load(old,l.registryAccess());
        var after=climate.save(new net.minecraft.nbt.CompoundTag(),l.registryAccess());
        h.assertTrue(after.equals(old),"Preserve all pre-clinic climate keys and values");
        try(var p=new LabTestPlayer(l)){
            h.assertTrue(!p.hasData(HEALTH)&&p.getData(HEALTH).equals(Health.CLEAR),"Absent health starts clear");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="clinicAir")
    public static void litMineDuctDoesNotSealTheExhaust(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(12,4,12));
        var sim=new RoomAir();
        for(var q:BlockPos.betweenClosed(p.offset(-1,-1,-1),p.offset(3,1,1)))
            l.setBlock(q,Blocks.DEEPSLATE.defaultBlockState(),18);
        l.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
        l.setBlockAndUpdate(p.east(2),FAN.get().defaultBlockState().setValue(Station.FACE,Direction.WEST));
        l.setBlockAndUpdate(p.east(3),Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.assertFalse(sim.sample(l,p,0).exhaust(),"Solid divider");
        for(var block:java.util.List.of(Blocks.AIR,Blocks.TORCH,com.nucleolab.light.Lighting.TORCH.get(),Blocks.REDSTONE_WIRE)){
            l.setBlockAndUpdate(p.east(),block.defaultBlockState());
            h.assertTrue(sim.sample(l,p,20).exhaust(),"Duct should pass air through "+block);
        }
        l.setBlockAndUpdate(p.east(),Blocks.WATER.defaultBlockState());
        h.assertFalse(sim.sample(l,p,40).exhaust(),"Flooded duct");
        h.succeed();
    }

    @GameTest(template="megaplant",batch="clinicAir")
    public static void sealedBasementOreAndPoweredVentilation(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(15,4,15));
        var sim=new RoomAir();
        for(int i=0;i<2;i++){
            var center=p.east(i*10);
            for(var q:BlockPos.betweenClosed(center.offset(-3,-2,-3),center.offset(3,2,3))){
                boolean wall=Math.abs(q.getX()-center.getX())==3||Math.abs(q.getZ()-center.getZ())==3
                        ||Math.abs(q.getY()-center.getY())==2;
                l.setBlock(q,(wall?(i==0?Blocks.STONE:Blocks.DEEPSLATE):Blocks.AIR).defaultBlockState(),18);
            }
            if(i==1)l.setBlockAndUpdate(center.west(3),RadiationContent.URANINITE.get().defaultBlockState());
            h.assertTrue(sim.sample(l,center,0).concentration()<100,"Initial air");
            var dirty=sim.sample(l,center,3000);
            h.assertTrue(dirty.concentration()>(i==0?100:400),"Enclosed buildup "+dirty);
            var inlet=center.east(2);
            l.setBlockAndUpdate(inlet,FAN.get().defaultBlockState().setValue(Station.FACE,Direction.WEST));
            h.assertFalse(sim.sample(l,center,3000).exhaust(),"No power");
            l.setBlockAndUpdate(center.east(3),Blocks.REDSTONE_BLOCK.defaultBlockState());
            var clean=sim.sample(l,center,3300);
            h.assertTrue(clean.mitigated() && clean.exhaust() && clean.concentration()<100,"Active exhaust "+clean);
            l.setBlockAndUpdate(center.east(3),Blocks.STONE.defaultBlockState());
            var port=l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,inlet,Direction.EAST);
            h.assertTrue(port!=null && port.receiveEnergy(50,false)==50,"FE input");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="clinicSchool")
    public static void schoolScreeningPersistenceAndPrevention(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(20,2,23));
        try(var p=new LabTestPlayer(l)){
            p.setPos(base.getBottomCenter());p.setYRot(180);
            h.assertTrue(EndToEndMvpGameTests.run(p,"village_school")==1,"Dome");
            var desk=base.north(12).east(4).above();
            h.assertTrue(l.getBlockState(desk).is(DESK.get())&&Screening.invite(l,desk),"Clinical corner");
            var doctor=l.getEntitiesOfClass(Villager.class,new AABB(desk).inflate(5),Screening::doctor).getFirst();
            var v=h.spawn(EntityType.VILLAGER,new BlockPos(20,3,14));
            v.setNoAi(true);
            var a=new Air(700,90,120);
            Screening.advance(v,a,3600,0,3);
            Screening.advance(p,a,3600,0,1);
            h.assertTrue(v.getData(HEALTH).stage()==1 && p.getMaxHealth()==18 && p.isAlive(),"No lethal onset");
            Screening.consult(p,desk);
            h.assertTrue(v.getData(HEALTH).screened()&&p.getData(HEALTH).screened(),"Physician rounds");
            var board=(com.nucleolab.climate.ClimateUnit)l.getBlockEntity(base.north(14).above());
            board.updateBoard(l);
            h.assertTrue(v.getStringUUID().startsWith(board.referral())&&!board.referral().isBlank()
                &&board.requestedScan().equals("mri"),"Personalized imaging referral");
            var tag=new net.minecraft.nbt.CompoundTag();
            v.saveWithoutId(tag);
            var copy=EntityType.VILLAGER.create(l);
            copy.load(tag);
            h.assertTrue(copy.getData(HEALTH).equals(v.getData(HEALTH)),"Clinical history reload");
            ClimateData.get(l).emit(l,p.blockPosition(),24000);
            h.assertTrue(Screening.measure(p,false).pm()>60,"Coal plume");
            Screening.advance(p,a,10800,0,2);
            h.assertTrue(p.isAlive()&&p.getMaxHealth()==14,"Late cap");
            doctor.discard();v.discard();
        }
        h.succeed();
    }

    private static ItemStack find(LabTestPlayer p,Item type){
        for(int i=0;i<p.getInventory().getContainerSize();i++){
            var s=p.getInventory().getItem(i);
            if(s.is(type))return s;
        }
        throw new AssertionError("Missing "+type);
    }

    private static ItemStack verify(GameTestHelper h,LabTestPlayer p,ClinicalCalibratorBlockEntity well,
            ItemStack sample,ClinicalNuclide isotope){
        well.inventory().setStackInSlot(0,sample);
        well.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
        well.inventory().setStackInSlot(2,ItemStack.EMPTY);
        well.configureWell(ClinicalNuclide.CO60,true,true);
        h.assertFalse(well.runAndCertify(p),"Reject wrong dial");
        well.configureWell(isotope,true,true);
        h.assertTrue(well.runAndCertify(p),"Confirm "+isotope);
        var vial=well.inventory().extractItem(0,1,false);
        h.assertTrue(ClinicalBatch.read(vial).stage()==ClinicalBatch.CHECKED,"Well-checked");
        return vial;
    }

    @GameTest(template="lab",batch="clinicLine",timeoutTicks=600)
    public static void clinicalBatchesFromProductionToRecovery(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var site=new Plot(h,p,Direction.EAST,"accelerator_isotope_center")){
            var vault=(MedicalCyclotronBlockEntity)l.getBlockEntity(site.at(-16,1,3));
            var hot=(HotCellBlockEntity)l.getBlockEntity(site.at(-3,1,10));
            var well=(ClinicalCalibratorBlockEntity)l.getBlockEntity(site.at(5,1,10));
            var pos=site.at(0,32,0);
            l.setBlock(pos,AcceleratorContent.ISOTOPE_TARGET_STATION.get().defaultBlockState(),18);
            var target=(IsotopeTargetBlockEntity)l.getBlockEntity(pos);
            try{
                for(var dial:new ClinicalNuclide[]{ClinicalNuclide.I131,ClinicalNuclide.LU177,ClinicalNuclide.AC225}){
                    if(dial==ClinicalNuclide.AC225){
                        vault.configure(IsotopeTarget.AC225_ALPHA,true,true,true,80);
                        vault.inventory().setStackInSlot(0,SampleContent.sample("ra226"));
                        h.assertTrue(vault.startProductionRun(p),"Ac-225 target");
                    }else{
                        target.configure(dial==ClinicalNuclide.I131?TargetRecipe.I131_TE:TargetRecipe.LU177_YB,0,0,true);
                        target.inventory().setStackInSlot(0,new ItemStack(Items.IRON_INGOT));
                        target.inventory().setStackInSlot(1,new ItemStack(Items.WATER_BUCKET));
                        h.assertTrue(target.irradiateTarget(p),"Reactor target "+dial);
                        hot.inventory().setStackInSlot(0,target.inventory().extractItem(2,1,false));
                    }
                    var lot=ClinicalBatch.read(hot.inventory().getStackInSlot(0));
                    h.assertTrue(hot.processAndRelease(p),"Hot cell "+dial);
                    var sample=hot.inventory().extractItem(3,1,false);
                    h.assertFalse(Treatment.synthesize(p,sample),"Unchecked vial");
                    var checked=verify(h,p,well,sample,dial);
                    h.assertTrue(Treatment.synthesize(p,checked)&&checked.isEmpty(),"GMP "+dial);
                    var drug=find(p,(dial==ClinicalNuclide.I131?IODINE:dial==ClinicalNuclide.LU177?LUTETIUM:ACTINIUM).get());
                    h.assertTrue(ClinicalBatch.read(drug).id().equals(lot.id()),"Batch UUID continuity");
                }
            }finally{l.removeBlock(pos,false);}
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="mobileFlash")
    public static void mobilePulseFromBothCells(GameTestHelper h){
        var l=h.getLevel();
        try(var player=new LabTestPlayer(l);var site=new Plot(h,player,Direction.EAST,"nuclear_medicine_center")){
            var meter=site.at(-8,1,47);
            var part=site.at(-5,3,50);
            var original=l.getBlockState(part);
            h.assertFalse(original.isAir(),"Mobile head");
            for(var pos:java.util.List.of(meter,meter.above())){
                var state=player.getData(HEALTH).onset(Lesion.SOLID);
                player.setData(HEALTH,state);
                var paper=REPORT.toStack();
                paper.set(RECORD.get(),new Report(player.getUUID(),"case",state.episode(),Lesion.SOLID,1,"pet",3,2,""));
                player.setItemInHand(InteractionHand.MAIN_HAND,paper);
                var hit=new BlockHitResult(pos.getCenter(),Direction.WEST,pos,false);
                l.setBlock(part,Blocks.AIR.defaultBlockState(),18);
                l.getBlockState(pos).useItemOn(paper,l,player,InteractionHand.MAIN_HAND,hit);
                h.assertTrue(player.getData(HEALTH).stage()>0,"Head must be present");
                l.setBlock(part,original,18);
                l.getBlockState(pos).useItemOn(paper,l,player,InteractionHand.MAIN_HAND,hit);
                h.assertTrue(player.getData(HEALTH).stage()==0&&find(player,FOLLOWUP.get()).has(RECORD.get()),"Pulse "+pos);
                player.getInventory().clearContent();
            }
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="clinicFlash")
    public static void flashAssemblyAndClinicalPulse(GameTestHelper h){
        var l=h.getLevel();var root=h.absolutePos(new BlockPos(18,3,18));
        try(var rules = new PlacementRules(false); var p=new LabTestPlayer(l)){
            p.setPos(root.south(4).getBottomCenter());p.setYRot(180);
            var support=root.below();
            l.setBlockAndUpdate(support,Blocks.STONE.defaultBlockState());
            p.setItemInHand(InteractionHand.MAIN_HAND,FLASH.toStack());
            var click=new BlockHitResult(support.getCenter(),Direction.UP,support,false);
            var context=new net.minecraft.world.item.context.UseOnContext(p,InteractionHand.MAIN_HAND,click);
            l.setBlockAndUpdate(root.above(2),Blocks.BARREL.defaultBlockState());
            h.assertFalse(p.getMainHandItem().useOn(context).consumesAction(),"Preserve occupied voxel");
            l.removeBlock(root.above(2),false);
            h.assertTrue(p.getMainHandItem().useOn(context).consumesAction(),"Place suite");
            for(int i=0;i<=18;i++){
                var q=root.offset(FlashSuite.offset(i,Direction.SOUTH));
                h.assertTrue(l.getBlockState(q).is(FLASH.get())&&!l.getBlockState(q).getShape(l,q).isEmpty(),"Segment "+i);
            }
            var state=p.getData(HEALTH).onset(Lesion.SOLID);
            p.setData(HEALTH,state);
            var paper=REPORT.toStack();
            paper.set(RECORD.get(),new Report(p.getUUID(),p.getName().getString(),state.episode(),Lesion.SOLID,1,"pet",3,2,""));
            p.setItemInHand(InteractionHand.MAIN_HAND,paper);
            var use=new BlockHitResult(root.getCenter(),Direction.SOUTH,root,false);
            l.getBlockState(root).useItemOn(paper,l,p,InteractionHand.MAIN_HAND,use);
            h.assertTrue(p.getData(HEALTH).stage()==0 && find(p,FOLLOWUP.get()).has(RECORD.get()),"FLASH delivered");
            l.destroyBlock(root.above(2),false);
            h.assertTrue(l.isEmptyBlock(root)&&l.isEmptyBlock(root.south()),"No orphan couch");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="clinicCourse",timeoutTicks=900)
    public static void sixScansAndSevenCourses(GameTestHelper h){
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var site=new Plot(h,p,Direction.SOUTH,"nuclear_medicine_center")){
            var pet=(PetCtScannerBlockEntity)l.getBlockEntity(site.at(-22,1,3));
            var spect=(PetCtScannerBlockEntity)l.getBlockEntity(site.at(-11,1,23));
            var mri=(NuclearMriBlockEntity)l.getBlockEntity(site.at(21,1,3));
            var gantry=(RadiotherapyBlockEntity)l.getBlockEntity(site.at(12,1,23));
            var well=(ClinicalCalibratorBlockEntity)l.getBlockEntity(site.at(5,1,10));
            var villager=EntityType.VILLAGER.create(l);
            villager.setPos(p.position());villager.setNoAi(true);l.addFreshEntity(villager);
            try{
                for(boolean self:new boolean[]{true,false})for(Route route:Route.values()){
                    p.getInventory().clearContent();
                    LivingEntity e=self?p:villager;
                    var lesion=switch(route){
                        case I131 -> Lesion.THYROID;
                        case LU177,AC225 -> Lesion.METASTATIC;
                        case BNCT -> Lesion.GLIOMA;
                        default -> Lesion.SOLID;
                    };
                    var state=e.getData(HEALTH).onset(lesion);
                    if(route==Route.FLASH)state=state.advance(new Air(0,0,0),rules(),12000,1,0);
                    e.setData(HEALTH,state);
                    Screening.symptoms(e,state.stage());
                    var tool=MONITOR.toStack();
                    if(!self)tool.set(PATIENT.get(),e.getUUID());
                    p.setItemInHand(InteractionHand.MAIN_HAND,tool);
                    villager.setPos(p.position());
                    if(lesion==Lesion.GLIOMA)h.assertTrue(mri.acquireMriScan(p),"MRI");
                    else{
                        boolean thyroid=lesion==Lesion.THYROID;
                        var scanner=thyroid?spect:pet;
                        var sample=SampleContent.sample(thyroid?"tc99m":"f18");
                        scanner.inventory().setStackInSlot(0,sample);
                        h.assertFalse(scanner.runScan(p),"No tracer shortcut");
                        var tracer=verify(h,p,well,scanner.inventory().extractItem(0,1,false),
                            thyroid?ClinicalNuclide.TC99M:ClinicalNuclide.F18);
                        scanner.inventory().setStackInSlot(0,tracer);
                        h.assertTrue(scanner.runScan(p)&&scanner.inventory().getStackInSlot(0).isEmpty(),"Consume tracer "+route);
                    }
                    var report=find(p,REPORT.get()).copy();
                    var record=report.get(RECORD.get());
                    h.assertTrue(record.current(e)&&record.modality().equals(lesion.imaging())&&record.reading()>0,"Typed report");
                    p.getInventory().clearContent();
                    p.setItemInHand(InteractionHand.OFF_HAND,report);
                    var wrong=IODINE.toStack();
                    h.assertFalse(Treatment.medicate(p,wrong)||wrong.isEmpty(),"Wrong or unverified drug");
                    switch(route){
                        case I131,LU177,AC225 -> {
                            var dial=ClinicalNuclide.valueOf(route.name());
                            var lot=new ClinicalBatch(java.util.UUID.randomUUID(),dial.id,l.getGameTime(),100,360,1);
                            var vial=verify(h,p,well,lot.vial(.82),dial);
                            h.assertTrue(Treatment.synthesize(p,vial),"Clinical label");
                            var drug=find(p,(route==Route.I131?IODINE:route==Route.LU177?LUTETIUM:ACTINIUM).get());
                            h.assertTrue(Treatment.medicate(p,drug),"Internal therapy "+route);
                        }
                        case PROTON,CARBON,BNCT -> {
                            var menu=p.inspect(gantry);
                            villager.setPos(p.position());
                            if(route==Route.BNCT)gantry.configureBnct(true);
                            else gantry.configureBragg(route==Route.PROTON?BeamModality.PROTON_BRAGG:BeamModality.CARBON12_BRAGG,
                                    15,route==Route.PROTON?147:303,true);
                            h.assertFalse(gantry.deliverPlan(p),"No unconfirmed plan");
                            menu.clickMenuButton(p,118);menu.clickMenuButton(p,118);
                            if(route==Route.BNCT){
                                h.assertFalse(gantry.deliverPlan(p),"No BPA");
                                p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.SUGAR));
                                h.assertTrue(Treatment.synthesize(p,RadiationContent.BORAX.toStack()),"Carrier");
                                p.setItemInHand(InteractionHand.OFF_HAND,report);
                                h.assertTrue(Treatment.medicate(p,find(p,BPA.get())),"Boron uptake");
                                h.assertTrue((menu.value(0)&4)!=0,"Report-specific uptake on the gantry display");
                            }
                            h.assertTrue(gantry.deliverPlan(p),"Confirmed plan "+route);
                        }
                        case FLASH -> {
                            h.assertTrue(state.stage()==3,"Late stage");
                            h.assertTrue(Treatment.flash(p),"Pulse");
                        }
                    }
                    h.assertTrue(e.getData(HEALTH).stage()==0 && e.getData(HEALTH).protection()>0
                        && e.getMaxHealth()==20 && !record.current(e) && !Treatment.flash(p),"Recovery without replay");
                    h.assertTrue(find(p,FOLLOWUP.get()).get(RECORD.get()).treatment().equals(route.name()),"Certificate");
                    if(!self)h.assertTrue(!find(p,PENNANT.asItem()).isEmpty()&&villager.getPlayerReputation(p)>0,"Village thanks");
                }
            }finally{villager.discard();}
        }
        h.succeed();
    }
}
