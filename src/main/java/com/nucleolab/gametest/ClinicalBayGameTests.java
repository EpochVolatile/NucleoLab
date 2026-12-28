package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.RadiotherapyBlockEntity;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.oncology.*;
import com.nucleolab.radiation.RadiationContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ClinicalBayGameTests {
    private ClinicalBayGameTests() {}

    @GameTest(template="lab",batch="fixedClinicalRooms",timeoutTicks=500)
    public static void inspectRotatedClinicalBays(GameTestHelper h){
        var level=h.getLevel();
        try(var player=new LabTestPlayer(level)){
            for(var f:Direction.Plane.HORIZONTAL){
                try(var site=new ResearchCampusGameTests.Plot(h,player,f,"nuclear_medicine_center")){
                    h.assertTrue(level.getBlockState(site.at(-2,1,5)).is(Clinic.DESK.get())
                        &&level.getBlockState(site.at(2,1,10)).is(Clinic.BENCH.get()),"Admission and QC "+f);
                    for(int z=20;z<44;z++)for(int y=1;y<=2;y++){
                        var pos=site.at(0,y,z);
                        h.assertTrue(level.getBlockState(pos).getCollisionShape(level,pos).isEmpty(),"Route "+pos);
                    }
                    var control=site.at(10,1,46);
                    var bnct=(RadiotherapyBlockEntity)level.getBlockEntity(control);
                    var menu=player.inspect(bnct);
                    h.assertTrue((menu.value(0)&9)==9&&!menu.clickMenuButton(player,0)
                            &&bnct.bnctMode(),"Fixed port accepts only capture "+f);
                    h.assertFalse(bnct.deliverPlan(player),"Missing carrier");
                    bnct.inventory().setStackInSlot(0,RadiationContent.BORAX.toStack());
                    h.assertTrue(bnct.deliverPlan(player),"Capture "+f);
                    for(var bay:ClinicalBay.values()){
                        var pos=bay==ClinicalBay.CAPTURE?control:site.at(-8,1,47);
                        h.assertTrue(bay.ready(level,pos,f,player),"Commissioning "+bay);
                        for(var part:bay.draw(pos,f).entrySet()){
                            var p=part.getKey();
                            var state=part.getValue();
                            h.assertTrue(!state.getShape(level,p).isEmpty() &&
                                    !net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(state.getShape(level,p),
                                            state.getCollisionShape(level,p),net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME),
                                    "Selection "+p);
                            level.setBlock(p,state.setValue(ArcSection.FACE,f.getOpposite()),18);
                            h.assertFalse(bay.ready(level,pos,f,null),"Orientation "+p);
                            level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
                            h.assertFalse(bay.ready(level,pos,f,null),"Missing "+p);
                            if(bay==ClinicalBay.CAPTURE)h.assertFalse(bnct.deliverPlan(player),"Broken port "+p);
                            level.setBlock(p,state,18);
                        }
                        h.assertTrue(bay.ready(level,pos,f,null),"Repair "+bay);
                    }
                    h.assertTrue(bnct.deliverPlan(player),"Restore fixed port "+f);
                    var lesion=com.nucleolab.physics.oncology.Exposure.Lesion.GLIOMA;
                    var health=player.getData(Clinic.HEALTH).onset(lesion);
                    player.setData(Clinic.HEALTH,health);
                    var report=Clinic.REPORT.toStack();
                    report.set(Clinic.RECORD.get(),new Report(player.getUUID(),"case",health.episode(),
                            lesion,1,"mri",3,2,""));
                    player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND,report);
                    h.assertFalse(bnct.deliverPlan(player),"Classroom borax cannot replace patient uptake");
                    h.assertTrue(Treatment.medicate(player,Clinic.BPA.toStack())&&bnct.deliverPlan(player)
                            &&player.getData(Clinic.HEALTH).stage()==0&&!bnct.deliverPlan(player),"Capture with no replay");
                    player.getInventory().clearContent();
                    for(int i=0;i<=18;i++){
                        var p=site.at(-12,1,48).offset(FlashSuite.offset(i,f.getOpposite()));
                        var state=level.getBlockState(p);
                        h.assertTrue(state.is(Clinic.FLASH.get())&&state.getValue(FlashSuite.PART)==i
                                &&state.getValue(FlashSuite.FACE)==f.getOpposite(),"FLASH "+f+i);
                    }
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="compactClinic",timeoutTicks=250)
    public static void compactClinicProtectsRearStorage(GameTestHelper h){
        var level=h.getLevel();
        var origin=h.absolutePos(new BlockPos(23,1,4));
        try(var player=new LabTestPlayer(level)){
            player.setYRot(0);
            player.setPos(Vec3.atBottomCenterOf(origin));
            var edge=origin.offset(-7,1,27);
            level.setBlockAndUpdate(edge,Blocks.CHEST.defaultBlockState());
            var chest=(ChestBlockEntity)level.getBlockEntity(edge);
            chest.setItem(0,new ItemStack(Items.GOLD_INGOT,4));
            h.assertTrue(run(player,"nuclear_medicine_center")==0&&level.isEmptyBlock(origin.south(3))
                    &&level.getBlockEntity(edge)==chest&&chest.getItem(0).getCount()==4,"Rear collision");
            level.setBlockAndUpdate(edge,Blocks.AIR.defaultBlockState());
            h.assertTrue(run(player,"nuclear_medicine_center")==1,"Compact site");
            var scanner=(PetCtScannerBlockEntity)level.getBlockEntity(origin.offset(6,1,21));
            var well=(com.nucleolab.metrology.ClinicalCalibratorBlockEntity)level.getBlockEntity(origin.offset(-10,1,24));
            h.assertTrue(well.runAndCertify(player),"Well and carrier");
            scanner.inventory().setStackInSlot(0,well.inventory().extractItem(0,1,false));
            h.assertTrue(scanner!=null&&scanner.runScan(player)&&scanner.monumentalScale(),"Physical camera");
            h.assertTrue(level.getBlockState(edge).is(Clinic.FLASH.get()),"Teaching pulse suite");
            level.removeBlock(edge.above(),false);
            h.assertTrue(level.isEmptyBlock(edge)&&level.isEmptyBlock(edge.north()),"Remove complete ring");
        }
        h.succeed();
    }
}
