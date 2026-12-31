package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.metrology.*;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.team.Access;
import com.nucleolab.team.AccessPolicy.Right;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import static com.nucleolab.metrology.MetrologyContent.*;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ReferenceStationGameTests {
    private ReferenceStationGameTests() {}

    private static StandardsBench place(GameTestHelper h,ReferenceStation ref,Direction f) {
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(21,2,19));
        var lab=StandardsRoom.valueOf(ref.name());
        ref.plan().forEach((p,b)->level.setBlock(StandardsRoom.at(pos,f,p),
                b instanceof ReferenceHeadBlock head ? head.facing(f) : b.defaultBlockState(),18));
        level.setBlockAndUpdate(pos,lab.console().defaultBlockState());
        var c=(StandardsBench)level.getBlockEntity(pos);
        c.installReference(lab,f);
        c.inventory().setStackInSlot(c.inventory().getSlots()-2,new ItemStack(CALIBRATION_CERTIFICATE.get(),2));
        return c;
    }

    @GameTest(template="megaplant")
    public static void twoVisitorsShareOnlyOneWellSample(GameTestHelper h) {
        var level=h.getLevel();
        var desk=place(h,ReferenceStation.WELL,Direction.EAST);
        var head=desk.part(ReferenceStation.WELL.head);
        var inv=desk.inventory();
        inv.setStackInSlot(0,SampleContent.sample("tc99m"));
        try(var owner=new LabTestPlayer(level);var peer=new LabTestPlayer(level)){
            Access.placed(desk,owner);
            owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(owner,desk.getBlockPos()) && Access.right(peer,head)==Right.READ,"Head must inherit read-only access");
            h.assertTrue(Access.key(owner,desk.getBlockPos()) && Access.right(peer,head)==Right.HIDDEN,"Private head");
            owner.setShiftKeyDown(false);
            var hit=new net.minecraft.world.phys.BlockHitResult(head.getCenter(),Direction.UP,head,false);
            for(var who:java.util.List.of(peer,owner,peer)){
                who.setPos(head.getCenter().add(0,0,-1.4));
                who.gameMode.useItemOn(who,level,ItemStack.EMPTY,net.minecraft.world.InteractionHand.MAIN_HAND,hit);
                h.assertTrue(peer.getMainHandItem().isEmpty() && inv.getStackInSlot(0).getCount()
                        +owner.getMainHandItem().getCount()==1,"Sample conservation");
            }
            h.assertTrue(inv.getStackInSlot(0).isEmpty() && !owner.getMainHandItem().isEmpty(),"Owner can collect the sample");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",timeoutTicks=100)
    public static void wellRejectsInFlightSampleExchange(GameTestHelper h) {
        var level=h.getLevel();
        var desk=place(h,ReferenceStation.WELL,Direction.EAST);
        var inv=desk.inventory();
        inv.setStackInSlot(0,SampleContent.sample("tc99m"));
        var a=new LabTestPlayer(level);
        var menu=a.inspect(desk);
        h.assertTrue(menu.clickMenuButton(a,3) && desk.acquiring(),"Start acquisition");
        try (var b=new LabTestPlayer(level)) {
            h.assertFalse(b.inspect(desk).clickMenuButton(b,3),"Only one active operator");
        }
        h.runAfterDelay(6,()->{
            var saved=inv.extractItem(0,1,false);
            h.assertFalse(desk.acquiring(),"Extraction must cancel the reading immediately");
            inv.setStackInSlot(0,SampleContent.sample("h3"));
            h.assertFalse(menu.clickMenuButton(a,3),"Incompatible sample must not start");
            inv.setStackInSlot(0,saved);
        });
        h.runAfterDelay(38,()->{
            h.assertTrue(inv.getStackInSlot(2).isEmpty() && inv.getStackInSlot(1).getCount()==2,"A cancelled run cannot issue later");
            h.assertTrue(menu.clickMenuButton(a,3),"Restart after restoring sample");
        });
        h.runAfterDelay(78,()->{
            h.assertTrue(inv.getStackInSlot(2).has(CERT_DATA.get()) && inv.getStackInSlot(1).getCount()==1,"Consume precisely one blank");
            h.assertFalse(menu.clickMenuButton(a,3),"Never overwrite a signed certificate");
            a.close();
            h.succeed();
        });
    }

    @GameTest(template="megaplant",timeoutTicks=90)
    public static void bathChecksProbeOrientationAndCirculation(GameTestHelper h) {
        var ref=ReferenceStation.BATH;
        var c=(ManganeseBathBlockEntity)place(h,ref,Direction.WEST);
        c.inventory().setStackInSlot(0,SampleContent.sample("cf252"));
        c.inventory().setStackInSlot(1,new ItemStack(MNSO4_BATH_SOLUTION.get()));
        var a=new LabTestPlayer(h.getLevel());
        var m=a.inspect(c);
        h.assertTrue(m.value(2)==49 && m.clickMenuButton(a,3),"Use a 98 cm bath");
        var head=c.part(ref.head);
        h.runAfterDelay(5,()->h.getLevel().setBlockAndUpdate(head,ref.block.get().facing(Direction.NORTH)));
        h.runAfterDelay(9,()->{
            h.assertTrue(!c.acquiring() && head.equals(c.problem()) && m.value(5)==2,"Rotated head must break the measurement");
            h.assertFalse(m.clickMenuButton(a,3),"Reversed housing");
            h.getLevel().setBlockAndUpdate(head,ref.block.get().facing(Direction.WEST));
            m.clickMenuButton(a,0);
            h.assertFalse(c.activateAndCertify(null),"No certificate while pump is off");
            m.clickMenuButton(a,0);
            h.assertTrue(m.clickMenuButton(a,3),"Repaired head");
        });
        h.runAfterDelay(51,()->{
            h.assertTrue(c.inventory().getStackInSlot(3).has(CERT_DATA.get()),"Restored bath");
            a.close();
            h.succeed();
        });
    }

    @GameTest(template="megaplant",timeoutTicks=80)
    public static void graphiteDockIndependentOfPaper(GameTestHelper h) {
        var level=h.getLevel();
        var c=place(h,ReferenceStation.GRAPHITE,Direction.NORTH);
        var head=c.part(c.station().head);
        try(var p=new LabTestPlayer(level)) {
            var menu=p.inspect(c);
            var paper=c.inventory().extractItem(0,2,false);
            h.assertTrue(menu.value(5)==4 && c.docked(),"Paper is not the probe");
            h.assertFalse(menu.clickMenuButton(p,5),"Blank required");
            c.inventory().setStackInSlot(0,paper);
            p.setPos(head.getBottomCenter().add(0,-1,1.5));
            var hit=new net.minecraft.world.phys.BlockHitResult(head.getCenter(),Direction.SOUTH,head,false);
            p.gameMode.useItemOn(p,level,p.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,hit);
            h.assertTrue(!c.docked() && menu.value(5)==5,"Local lever must withdraw the chamber");
            h.assertFalse(menu.clickMenuButton(p,5),"No reading with probe retracted");
            var tag=c.saveWithFullMetadata(level.registryAccess());
            c.loadWithComponents(tag,level.registryAccess());
            h.assertTrue(!c.docked() && c.station()==ReferenceStation.GRAPHITE,"Persist carriage position");
        }
        h.succeed();
    }

    private static boolean touches(net.minecraft.world.phys.shapes.VoxelShape shape,Direction f,
                                   double x,double y,double z){
        var sample=new net.minecraft.world.phys.Vec3(.5,y,.5)
                .relative(f,z).relative(f.getClockWise(),x);
        return shape.toAabbs().stream().anyMatch(box->box.contains(sample));
    }

    @GameTest(template="megaplant",timeoutTicks=160)
    public static void instrumentContactFollowsTheMovingPart(GameTestHelper h){
        var level=h.getLevel();
        try(var player=new LabTestPlayer(level)){
            for(var f:Direction.Plane.HORIZONTAL){
                var c=place(h,ReferenceStation.GRAPHITE,f);
                var pos=c.part(c.station().head);
                var state=level.getBlockState(pos);
                h.assertTrue(touches(state.getShape(level,pos),f,0,.35,-.170)
                        && touches(state.getCollisionShape(level,pos),f,0,.35,-.170),"Docked cavity "+f);
                player.setPos(pos.getCenter().relative(f,-1.6).add(0,-1.5,0));
                var hit=new net.minecraft.world.phys.BlockHitResult(pos.getCenter(),f.getOpposite(),pos,false);
                player.gameMode.useItemOn(player,level,player.getMainHandItem(),net.minecraft.world.InteractionHand.MAIN_HAND,hit);
                h.assertTrue(!c.docked()&&touches(state.getShape(level,pos),f,0,.35,-.018),"Withdrawn cavity "+f);
                h.assertFalse(touches(state.getShape(level,pos),f,0,.35,-.17)
                        ||touches(state.getCollisionShape(level,pos),f,0,.35,-.17),"Stale probe contact "+f);
                for(var part:c.station().plan().keySet()){
                    var target=c.part(part);
                    level.removeBlockEntity(target);
                    level.setBlock(target,net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),18);
                }
                level.removeBlockEntity(c.getBlockPos());
                level.setBlock(c.getBlockPos(),net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),18);
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=100)
    public static void eightReferenceHeadsStayInsideTheirOwnCells(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        for(var ref:ReferenceStation.values()){
            var head=ref.block.get();
            for(var piece:head.frame.pieces()){
                h.assertTrue(piece.x0()>=0&&piece.x1()<=16.001&&piece.y0()>=0&&piece.y1()<=16.001
                        &&piece.z0()>=0&&piece.z1()<=16.001,"Oversized housing "+ref+" "+piece);
            }
            for(var f:Direction.Plane.HORIZONTAL){
                var state=head.facing(f);
                var pick=state.getShape(level,pos);
                var body=state.getCollisionShape(level,pos);
                h.assertTrue(!pick.isEmpty()&&!body.isEmpty(),"Missing contact "+ref+" "+f);
                for(var piece:head.frame.pieces()){
                    double y=(piece.y()+piece.height()*.5)/1000;
                    h.assertTrue(touches(pick,f,piece.x()*.001,y,piece.z()*.001)
                            &&touches(body,f,piece.x()*.001,y,piece.z()*.001),"Missed "+ref+" "+piece+" "+f);
                }
            }
        }
        h.succeed();
    }
}
