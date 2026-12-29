package com.nucleolab.grid;

import com.mojang.authlib.GameProfile;
import com.nucleolab.server.Operations;
import com.nucleolab.team.Access;
import com.nucleolab.team.ResearchData;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.level.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class AnchorGameTests {
    @GameTest(template="lab",batch="nucleolab_anchor_wake")
    public static void emptyCreditResumesThroughNormalDispatchOnlyOnce(GameTestHelper h){
        var l=h.getLevel();
        var hub=h.absolutePos(new BlockPos(4,3,5));
        var p=hub.east(3).below();
        var owner=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"GridOwner"));
        var book=AnchorBook.get(l.getServer());
        int base=leases(l,p);
        l.setBlockAndUpdate(hub,Grid.HUB.get().defaultBlockState());
        l.setBlockAndUpdate(hub.west(),Grid.RACK.get().defaultBlockState());
        for(int i=0;i<=3;i++)l.setBlockAndUpdate(hub.east(i).above(),Grid.BUS.get().defaultBlockState());
        l.setBlockAndUpdate(p.above(),Grid.TAP.get().defaultBlockState());
        var a=setup(l,p,owner);
        var frame=(Frame)l.getBlockEntity(hub.west());
        var board=(Inverter)l.getBlockEntity(hub);
        var drawer=Grid.PACK.toStack();Pack.set(drawer,20000);
        h.assertTrue(frame.insert(drawer) && book.arm(l,p,owner) && a.reserve()==0,"Empty start");
        a.resume(l);
        int fee=Operations.consumption.getAsInt();
        int batch=fee*com.nucleolab.physics.climate.Dispatch.PERIOD;
        h.assertTrue(leases(l,p)==base+1 && frame.stored()==20000-batch
                && a.reserve()==batch-fee && board.spent()==batch,"Bootstrap not settled exactly");
        board.wake(l);
        board.dispatchIfDue(l);
        a.resume(l);
        h.assertTrue(board.spent()==batch && frame.stored()==20000-batch && a.reserve()==batch-fee,
                "Second wake or queued tick charged twice");
        l.removeBlock(p,false);
        h.assertTrue(leases(l,p)==base,"Wake ticket leaked");
        h.succeed();
    }
    @GameTest(template="lab",batch="drawing_grid",timeoutTicks=120)
    public static void notebookBranchesRunFromPhysicalDrawersInEveryDirection(GameTestHelper h){
        var l=h.getLevel();
        var book=AnchorBook.get(l.getServer());
        var owner=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"DraftKeeper"));
        int offset=0;
        for(var d:Direction.Plane.HORIZONTAL)for(String name:List.of("anchor","furnace")){
            var base=h.absolutePos(new BlockPos(5,2,5)).atY(170+5*offset++);
            var plan=com.nucleolab.guide.ConstructionBook.get(name).layout(d);
            var before=leases(l,base);
            Inverter hub=null;Frame rack=null;AnchorEntity anchor=null;
            com.nucleolab.climate.ClimateUnit load=null;
            try{
                for(var c:plan.cells){
                    var p=base.offset(c.pos());
                    l.getChunkAt(p);
                    l.setBlockAndUpdate(p,c.state());
                    var be=l.getBlockEntity(p);
                    if(be instanceof Inverter box)hub=box;
                    if(be instanceof Frame frame)rack=frame;
                    if(be instanceof AnchorEntity unit)anchor=unit;
                    if(be instanceof com.nucleolab.climate.ClimateUnit unit)load=unit;
                    if(be!=null)Access.placed(be,owner);
                }
                var drawer=Grid.PACK.toStack();
                Pack.set(drawer,24000);
                h.assertTrue(hub!=null&&rack!=null&&rack.insert(drawer),"Missing feeder");
                if(anchor!=null){
                    h.assertTrue(book.arm(l,anchor.getBlockPos(),owner),"No registration");
                    anchor.resume(l);
                    h.assertTrue(anchor.reserve()>0&&hub.spent()>0,"No debit "+d);
                }else{
                    hub.wake(l);
                    h.assertTrue(load!=null&&load.energy()>0&&load.energy()==hub.delivered(),"Disconnected induction load "+d);
                }
                h.assertTrue(24000-rack.stored()==hub.spent(),"Free energy "+d);
            }finally{for(var cell:plan.cells)l.removeBlock(base.offset(cell.pos()),false);}
            h.assertTrue(leases(l,base)==before,"Projection fixture leaked a ticket");
        }
        h.succeed();
    }
    private static int leases(ServerLevel l,BlockPos p){
        var data=l.getDataStorage().get(ForcedChunksSavedData.factory(),ForcedChunksSavedData.FILE_ID);
        if(data==null)return 0;
        int n=0;
        for(var chunks:data.getBlockForcedChunks().getTickingChunks().values())
            if(chunks.contains(ChunkPos.asLong(p)))n++;
        return n;
    }
    private static AnchorEntity setup(ServerLevel l,BlockPos pos,ServerPlayer owner) {
        l.setBlockAndUpdate(pos,Grid.ANCHOR.get().defaultBlockState());
        var be=(AnchorEntity)l.getBlockEntity(pos);
        Access.placed(be,owner);
        return be;
    }
    @GameTest(template="lab",batch="nucleolab_anchor",timeoutTicks=100)
    public static void actualTicketsPowerExpiryAndReconnection(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(6,2,6));
        var book=AnchorBook.get(l.getServer());
        var owner=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"AnchorKeeper"));
        var member=UUID.randomUUID();var id=owner.getUUID();
        var t=ResearchData.get(l).roster;
        t.create(id,"Keeper","Magnet26");t.invite(id,member);t.accept(member,"Crew","Magnet26");
        int base=leases(l,p);
        var a=setup(l,p,owner);
        h.assertTrue(book.arm(l,p,owner),"First registration");
        setup(l,p.east(),owner);
        h.assertTrue(book.arm(l,p.east(),owner),"Second registration");
        setup(l,p.west(),owner);
        h.assertTrue(!book.arm(l,p.west(),owner) && book.registration(l,p.west())==null,"Exceeded personal limit");
        l.removeBlock(p.east(),false);l.removeBlock(p.west(),false);
        var port=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.DOWN);
        int fe=Operations.consumption.getAsInt();
        h.assertTrue(port!=null && port.receiveEnergy(fe,true)==fe && a.reserve()==0,"Simulating FE changed storage");
        h.assertTrue(port.receiveEnergy(fe,false)==fe && !port.canExtract() && port.extractEnergy(fe,false)==0,"Energy access");
        a.tick(l);
        h.assertTrue(leases(l,p)==base+1 && book.tickets(l,p)==1 && a.reserve()==0,"Real ticking ticket not installed");
        long time=System.currentTimeMillis();
        book.update(l.getServer(),x->x.equals(member),time);
        h.assertTrue(leases(l,p)==base+1,"Online member lost lease");
        book.update(l.getServer(),x->false,time+Operations.minutes.getAsInt()*60000L+1);
        h.assertTrue(leases(l,p)==base && !port.canReceive(),"Offline lease retained");
        book.update(l.getServer(),x->x.equals(member),time);
        h.assertTrue(port.receiveEnergy(fe,false)==fe,"Team login did not resume");
        h.runAfterDelay(1,()->{
            a.tick(l);
            h.assertTrue(leases(l,p)==base+1 && a.state()==AnchorPolicy.State.ACTIVE,"Reconnect ticket");
        });
        h.runAfterDelay(2,()->{
            a.tick(l);
            h.assertTrue(leases(l,p)==base && a.state()==AnchorPolicy.State.NO_POWER,"Power loss retained a ticket");
            port.receiveEnergy(fe,false);
        });
        h.runAfterDelay(3,()->{
            a.tick(l);
            h.assertTrue(leases(l,p)==base+1,"Repower");
            l.removeBlock(p,false);
            h.assertTrue(leases(l,p)==base && book.registration(l,p)==null && !port.canReceive(),"Removal or stale energy port");
            t.manage(id,member,false);t.leave(id);
            h.succeed();
        });
    }
}
