package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.ClassroomLayout;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalLayout;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.FieldMeshes;
import com.nucleolab.machine.ScaleReference;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import com.nucleolab.nobel.NobelContent;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class InstrumentScaleGameTests {
    private InstrumentScaleGameTests() {}

    @GameTest(template="megaplant",batch="scaleExhibits",timeoutTicks=200)
    public static void nobelGalleryIncludesTheInstrumentedFloor(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(23,1,4));
        try(var player=new LabTestPlayer(level)){
            player.setPos(Vec3.atBottomCenterOf(base));
            player.setYRot(Direction.SOUTH.toYRot());
            h.assertTrue(EndToEndMvpGameTests.run(player,"nobel_hall")==1,"Nobel gallery");
            for(var desk:List.of(base.offset(10,1,7),base.offset(0,1,6),base.offset(-10,1,8))){
                var kind=BlueprintScaleInspectorItem.kindFor(level.getBlockEntity(desk));
                h.assertTrue(kind!=null&&MonumentalScanner.locate(level,desk,kind).summary().fullOneToOneScale(),
                        "Missing classroom assembly at "+desk);
            }
            var desk=base.offset(0,1,6);
            var floor=base.offset(0,0,11);
            var intact=level.getBlockState(floor);
            var console=(HallConsole)level.getBlockEntity(desk);
            var menu=player.inspect(console);
            level.setBlock(floor,Blocks.SMOOTH_QUARTZ.defaultBlockState(),18);
            var missing=MonumentalScanner.nextPart(level,desk,MonumentalKind.SUPER_K_TANK_1TO1,Direction.SOUTH);
            h.assertTrue(missing!=null&&missing.pos().equals(floor)&&missing.remaining()==1,"PMT floor location");
            menu.clickMenuButton(player,4);
            h.assertTrue(console.halted()&&!console.running(),"Uninstrumented tank ran");
            level.setBlock(floor,intact,18);
            h.assertTrue(menu.clickMenuButton(player,HallConsole.RESTART)&&!console.running(),"Tank did not reset");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="scaleExhibits",timeoutTicks=300)
    public static void originalFrameAndBottleStillUseTheirOwnRepairDrawing(GameTestHelper h) {
        var level=h.getLevel();
        var origin=h.absolutePos(new BlockPos(23,1,23));
        for(var kind:List.of(MonumentalKind.MUOGRAPHY_TELESCOPE_1TO1,MonumentalKind.UCN_BOTTLE_1TO1)){
            for(var f:Direction.Plane.HORIZONTAL){
                var original=MonumentalLayout.of(kind).blocks();
                var right=f.getClockWise();
                java.util.function.Function<BlockPos,BlockPos> at=p->
                        origin.relative(f,p.getZ()).relative(right,p.getX()).above(p.getY());
                original.forEach((p,state)->level.setBlock(at.apply(p),state,18));
                var panel=at.apply(new BlockPos(0,1,3));
                var scan=MonumentalScanner.locate(level,panel,kind);
                h.assertTrue(scan.forward()==f&&!scan.variant()&&scan.summary().fullOneToOneScale(),"Lost old "+kind+f);
                var key=original.entrySet().stream().filter(e->MonumentalScanner.matchBit(kind,e.getValue().getBlock())==0)
                        .findFirst().orElseThrow().getKey();
                var missing=at.apply(key);
                level.setBlock(missing,Blocks.AIR.defaultBlockState(),18);
                var gap=MonumentalScanner.nextPart(level,panel,kind,f);
                h.assertTrue(gap!=null&&gap.remaining()==1&&gap.pos().equals(missing),"Wrong original repair "+kind+f);
                level.setBlock(missing,original.get(key),18);
                h.assertTrue(MonumentalScanner.scan(level,panel,kind).fullOneToOneScale(),"Original repair "+kind+f);
                original.keySet().forEach(p->{
                    level.removeBlockEntity(at.apply(p));
                    level.setBlock(at.apply(p),Blocks.AIR.defaultBlockState(),18);
                });
            }
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="scaleExhibits",timeoutTicks=200)
    public static void comparisonCanBeReadWithoutReplacingOrConsumingTheInspector(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(23,2,23));
        try(var user=new LabTestPlayer(level)){
            user.setGameMode(GameType.SURVIVAL);
            for(var kind:MonumentalKind.values()){
                String id=ScaleReference.instrument(kind);
                if(id==null)continue;
                var drawing=ClassroomLayout.exhibit(kind);
                h.assertTrue(drawing.blocks().values().stream().anyMatch(s->s.getBlock() instanceof ArcSection.Field
                        &&ArcSection.key(s).startsWith("field_metric"+id+"_")),"No scale detail "+id);
                for(var f:Direction.Plane.HORIZONTAL){
                    var cells=new LinkedHashMap<BlockPos,BlockState>();
                    FieldMeshes.draw("metric"+id,f,cells::put);
                    h.assertTrue(!cells.isEmpty(),"Empty "+id);
                    var state=cells.sequencedValues().getFirst();
                    level.setBlock(base,state,18);
                    user.setPos(Vec3.atBottomCenterOf(base.relative(f,-2)));
                    var hit=new BlockHitResult(base.getCenter(),f.getOpposite(),base,false);
                    for(var tool:List.of(ItemStack.EMPTY,new ItemStack(NobelContent.BLUEPRINT_SCALE_INSPECTOR.get()))){
                        user.setItemInHand(InteractionHand.MAIN_HAND,tool);
                        var result=user.gameMode.useItemOn(user,level,tool,InteractionHand.MAIN_HAND,hit);
                        h.assertTrue(result.consumesAction()&&level.getBlockState(base)==state
                                &&user.getMainHandItem()==tool,"Lost comparison "+id+f);
                    }
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",timeoutTicks=100)
    public static void teachingScannerClearsAcquisitionOnChanges(GameTestHelper h) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,1,2));
        level.setBlock(pos,com.nucleolab.medicine.MedicineContent.PET_CT_SCANNER_CONSOLE.get().defaultBlockState(),18);
        var pet=(com.nucleolab.medicine.PetCtScannerBlockEntity)level.getBlockEntity(pos);
        try(var user=new LabTestPlayer(level)){
            var panel=user.inspect(pet);
            var sample=com.nucleolab.sample.SampleContent.sample("f18");
            pet.inventory().setStackInSlot(0,sample);
            h.assertFalse(pet.visualScanning(),"Model prediction treated as a scan");
            h.assertTrue(panel.clickMenuButton(user,5)&&pet.visualScanning(),"Acquire with a tracer");
            h.assertTrue(panel.clickMenuButton(user,1)&&!pet.visualScanning(),"Old image survived a crystal change");
            h.assertTrue(panel.clickMenuButton(user,5)&&pet.visualScanning(),"New acquisition");
            pet.inventory().extractItem(0,1,false);
            h.assertFalse(pet.visualScanning(),"No vial but acquisition still active");
        }
        h.succeed();
    }

    private static Object material(ItemStack stack){
        var name=stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        return ((net.minecraft.network.chat.contents.TranslatableContents)name.getContents()).getArgs()[0];
    }

    @GameTest(template="lab",batch="classroomWings",timeoutTicks=500)
    public static void wingsRequireInjectorAndAnAssayedVial(GameTestHelper h){
        var level=h.getLevel();
        var anchor=h.absolutePos(new BlockPos(2,1,2)).atY(265);
        // Reproduce the chunk phase where the last two columns of the LINAC
        // fell outside the old test pad, even on an otherwise empty world.
        var base=anchor.offset(7-Math.floorMod(anchor.getX(),16),0,0);
        int reach=102, height=24, depth=55;
        for(var wing:com.nucleolab.command.ScaleSites.halls("classroom")){
            reach=Math.max(reach,Math.max(Math.abs(wing.x()+wing.plan().left()),
                    Math.abs(wing.x()+wing.plan().right())));
            height=Math.max(height,wing.plan().height());
            depth=Math.max(depth,wing.plan().depth());
        }
        // Loading, snapshot and cleanup must cover the same footprint.
        var left=base.offset(-reach,-1,-5);
        var right=base.offset(reach,height,depth);
        for(int x=left.getX()>>4;x<=(right.getX()>>4);x++)for(int z=left.getZ()>>4;z<=(right.getZ()>>4);z++)
            level.getChunk(x,z);
        var occupied=new java.util.HashSet<BlockPos>();
        for(var p:BlockPos.betweenClosed(left,right))if(!level.isEmptyBlock(p))occupied.add(p.immutable());
        try(var user=new LabTestPlayer(level);var peer=new LabTestPlayer(level)){
            user.setPos(Vec3.atBottomCenterOf(base));
            user.setYRot(Direction.SOUTH.toYRot());
            var edge=base.offset(-104,0,1);
            h.assertTrue(level.isLoaded(edge)&&level.isEmptyBlock(edge),"Unloaded or occupied wing at "+edge);
            level.setBlock(edge,Blocks.BARREL.defaultBlockState(),18);
            var barrel=level.getBlockEntity(edge);
            h.assertTrue(barrel!=null&&EndToEndMvpGameTests.run(user,"scale classroom")==0
                    &&level.getBlockEntity(edge)==barrel&&level.isEmptyBlock(base.offset(-6,1,19)),
                    "Protect the outer LINAC column before placing the court");
            level.removeBlockEntity(edge);
            level.setBlock(edge,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(EndToEndMvpGameTests.run(user,"scale classroom")==1,"Two-wing classroom");
            var source=base.offset(-6,1,19);
            var well=(com.nucleolab.metrology.ClinicalCalibratorBlockEntity)level.getBlockEntity(source);
            var heads=com.nucleolab.metrology.ReferenceStation.WELL;
            var probe=com.nucleolab.metrology.StandardsRoom.at(source,Direction.WEST,heads.head);
            var installed=level.getBlockState(probe);
            var pet=(HallConsole)level.getBlockEntity(base.offset(31,1,3));
            var panel=user.inspect(pet);
            pet.inventory().setStackInSlot(0,well.inventory().extractItem(0,1,false));
            h.assertTrue(panel.clickMenuButton(user,5)&&!pet.running()&&panel.hall(0)==HallConsole.INCOMPLETE,"Unverified vial");
            well.inventory().setStackInSlot(0,pet.inventory().extractItem(0,1,false));
            level.setBlock(probe,Blocks.AIR.defaultBlockState(),18);
            h.assertFalse(well.runAndCertify(peer),"Missing measuring head");
            level.setBlock(probe,installed,18);
            h.assertTrue(well.runAndCertify(peer)&&!well.runAndCertify(user),"Issue exactly once");
            var checked=well.inventory().extractItem(0,1,false);
            var batch=com.nucleolab.accelerator.ClinicalBatch.read(checked);
            h.assertTrue(batch!=null&&"F-18".equals(material(checked)),"An assay must not synthesize a drug");
            var produced=com.nucleolab.accelerator.ClinicalBatch.start(
                    com.nucleolab.physics.engfrontier.MedicalCyclotronSimulator.IsotopeTarget.F18_FDG,
                    level.getGameTime(),.37).vial(.8);
            var released=com.nucleolab.accelerator.ClinicalBatch.read(produced).check(produced);
            h.assertTrue("F-18 FDG".equals(material(produced))&&material(produced).equals(material(released)),
                    "Lost the compound along the synthesis route");
            pet.inventory().setStackInSlot(0,checked);
            h.assertTrue(panel.clickMenuButton(user,5)&&pet.running(),"Verified transfer to PET");
            pet.inventory().extractItem(0,1,false);
            h.assertFalse(pet.running(),"A withdrawn sample left the scanner running");
            var injector=(HallConsole)level.getBlockEntity(base.offset(-60,1,6));
            var ring=(HallConsole)level.getBlockEntity(base.offset(-60,1,11));
            var control=user.inspect(ring);
            h.assertTrue(control.clickMenuButton(user,4)&&!ring.running(),"Ring without injection");
            h.assertTrue(peer.inspect(injector).clickMenuButton(peer,4)&&injector.running(),"Injection");
            h.assertTrue(control.clickMenuButton(user,4)&&ring.running(),"Acceleration");
        }finally{
            for(var p:BlockPos.betweenClosed(left,right))if(!level.isEmptyBlock(p)&&!occupied.contains(p)){
                level.removeBlockEntity(p);
                level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
            }
        }
        h.succeed();
    }
}
