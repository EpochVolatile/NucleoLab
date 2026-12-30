package com.nucleolab.gametest;

import com.nucleolab.hv.*;
import com.nucleolab.hv.LineShape.Kind;
import com.nucleolab.physics.hvgrid.*;
import com.nucleolab.team.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class TransmissionGameTests {
    private static BlockPos root(GameTestHelper h,int y){
        return h.absolutePos(new BlockPos(4,2,4)).atY(y);
    }
    private static void land(ServerLevel l,BlockPos p,int r){
        for(int x=p.getX()-r>>4;x<=p.getX()+r>>4;x++)
            for(int z=p.getZ()-r>>4;z<=p.getZ()+r>>4;z++)l.getChunk(x,z);
    }
    private static LineEntity build(ServerLevel l,BlockPos p,Kind k,Direction f){
        LineShape.draw(p,k,f,(q,s)->l.setBlock(q,s,18));
        var u=(LineEntity)l.getBlockEntity(p);
        u.commission();return u;
    }
    private static boolean click(LabTestPlayer user,BlockPos p){
        user.setPos(Vec3.atBottomCenterOf(p).add(0,0,-2));
        return user.getMainHandItem().useOn(new UseOnContext(user,MAIN_HAND,
                new BlockHitResult(p.getCenter().add(0,.5,0),Direction.UP,p,false))).consumesAction();
    }
    private static int collect(ServerLevel l,BlockPos p,Item item){
        int n=0;
        for(var e:l.getEntitiesOfClass(ItemEntity.class,new AABB(p).inflate(4))){
            if(e.getItem().is(item)){n+=e.getItem().getCount();e.discard();}
        }
        return n;
    }
    @GameTest(template="lab",batch="line_work",timeoutTicks=300)
    public static void allFourRotationsUseTheSameDrawingForPlacementAndRecovery(GameTestHelper h){
        var l=h.getLevel();var p=root(h,230);land(l,p,8);
        try(var rules = new PlacementRules(false); var user=new LabTestPlayer(l)){
            l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),18);
            for(var kind:Kind.values())for(var f:Direction.Plane.HORIZONTAL){
                var block=HighVoltage.block(kind);
                user.setYRot(f.getOpposite().toYRot());
                var last=LineShape.cells(kind).stream().max(Comparator.comparingInt(a->a.offset.getY())).orElseThrow();
                var point=p.offset(last.delta(f));
                l.setBlock(point,Blocks.BARREL.defaultBlockState(),18);
                var barrel=l.getBlockEntity(point);
                user.setItemInHand(MAIN_HAND,new ItemStack(block));
                h.assertTrue(!click(user,p.below())&&l.isEmptyBlock(p)&&l.getBlockEntity(point)==barrel
                        &&user.getMainHandItem().getCount()==1,"Protected volume "+kind+" "+f);
                l.removeBlock(point,false);
                h.assertTrue(click(user,p.below())&&user.getMainHandItem().isEmpty(),"Real item placement "+kind+" "+f);
                h.assertTrue(l.getBlockEntity(p) instanceof LineEntity unit &&unit.front()==f&&unit.intact(l),"Structure "+kind+" "+f);
                int count=0;
                for(var cell:LineShape.cells(kind)){
                    count++;
                    var q=p.offset(cell.delta(f));
                    var s=l.getBlockState(q);
                    var a=s.getShape(l,q);var b=s.getCollisionShape(l,q);
                    h.assertTrue(!a.isEmpty()&&a==b&&a==cell.shape(f)&&Access.base(l,q).equals(p),"Crosshair "+q);
                    for(var part:cell.mesh(f).parts()){
                        h.assertTrue(part.x()>=0&&part.y()>=0&&part.z()>=0&&part.x2()<=16&&part.y2()<=16&&part.z2()<=16
                                &&part.x2()>part.x()&&part.y2()>part.y()&&part.z2()>part.z(),"Clipped volume "+cell.key);
                    }
                }
                h.assertTrue(count>1,"Missing satellite cells");
                l.destroyBlock(point,true);
                h.assertTrue(collect(l,p,block.asItem())==1,"One drop for the whole installation "+kind);
                for(var c:LineShape.cells(kind))h.assertTrue(l.isEmptyBlock(p.offset(c.delta(f))),"Ghost cell "+c.key);
            }
            l.removeBlock(p.below(),false);
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="line_work",timeoutTicks=300)
    public static void reelRequiresTwoAuthorizedEndsAndRefundsExactlyOnce(GameTestHelper h){
        var l=h.getLevel();var p=root(h,264);var q=p.south(32);
        land(l,p,6);land(l,q,6);land(l,p.south(16),6);
        var data=LineLedger.get(l);
        try(var owner=new LabTestPlayer(l);var guest=new LabTestPlayer(l)){
            var a=build(l,p,Kind.PYLON,Direction.NORTH);
            var b=build(l,q,Kind.PYLON,Direction.SOUTH);
            Access.placed(a,owner);Access.placed(b,owner);
            var spool=HighVoltage.SPOOL.toStack(2);
            owner.setItemInHand(MAIN_HAND,spool);
            h.assertTrue(click(owner,p)&&spool.has(HighVoltage.END)&&spool.getCount()==2,"First end not billed");
            var arc=new Span(p,q,a.front(),b.front(),true);
            var obstacle=BlockPos.containing(arc.point(LineShape.PINS.getFirst(),.5));
            l.setBlock(obstacle,Blocks.STONE.defaultBlockState(),18);
            click(owner,q);
            h.assertTrue(data.links(p).isEmpty()&&spool.has(HighVoltage.END)&&spool.getCount()==2,"Wire obstruction");
            l.removeBlock(obstacle,false);
            guest.setItemInHand(MAIN_HAND,spool.copy());
            owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(owner,p),"Lock selected mast");
            owner.setShiftKeyDown(false);
            click(guest,q);
            h.assertTrue(data.links(q).isEmpty()&&guest.getMainHandItem().getCount()==2,"Old selection ignored new owner lock");
            h.assertTrue(Access.right(guest,p.above())!=AccessPolicy.Right.WRITE,"Section must respect lock");
            h.assertTrue(click(owner,q)&&spool.getCount()==1&&!spool.has(HighVoltage.END),"Billed reel");
            h.assertTrue(data.links(p).size()==1&&data.links(q).size()==1,"Single span");
            h.assertTrue(data.connect(l,p,q,owner,true).equals("loop"),"Rejected a second circuit");
            l.destroyBlock(p.above(),true);
            h.assertTrue(data.links(q).isEmpty()&&collect(l,p,HighVoltage.SPOOL.get())==1,"Billed cut");
            l.destroyBlock(q,true);
            h.assertTrue(collect(l,q,HighVoltage.SPOOL.get())==0,"No second refund");
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="line_work")
    public static void lockedOrRemovedTerminalRejectsCachedPorts(GameTestHelper h){
        var l=h.getLevel();var p=root(h,201);land(l,p,5);
        try(var user=new LabTestPlayer(l)){
            var u=build(l,p,Kind.BOOST,Direction.NORTH);
            var in=l.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.DOWN);
            h.assertTrue(in!=null&&in.receiveEnergy(Integer.MIN_VALUE,false)==0&&in.extractEnergy(1,false)==0,"Only input");
            int n=in.receiveEnergy(Integer.MAX_VALUE,true);
            h.assertTrue(n==Transmission.BATCH&&u.energy()==0&&in.receiveEnergy(n,false)==n,"Simulate exact FE");
            h.assertTrue(!u.clean(),"Anonymous electricity certified");
            user.setShiftKeyDown(true);Access.placed(u,user);
            h.assertTrue(Access.key(user,p)&&!in.canReceive()&&in.getEnergyStored()==0,"Anonymous port escaped lock");
            l.destroyBlock(p,false);
            var out=build(l,p,Kind.DROP,Direction.NORTH);
            h.assertTrue(in.receiveEnergy(120,false)==0&&out.energy()==0,"Cached handle survived removal");
            h.assertTrue(out.port(null).receiveEnergy(120,false)==0,"Output accepted FE");
            l.destroyBlock(p,false);
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="line_work")
    public static void liveFeedRecoversOverResidualGenerationButCannotWashPoolEnergy(GameTestHelper h){
        var l=h.getLevel();var p=root(h,158);land(l,p,8);
        var generator=p.west(5);
        l.setBlockAndUpdate(generator,com.nucleolab.field.Field.DEMO.get().defaultBlockState());
        var source=(com.nucleolab.field.ProcessUnit)l.getBlockEntity(generator);
        var pool=generator.south(3);
        l.setBlockAndUpdate(pool,com.nucleolab.power.PowerContent.TURBINE.get().defaultBlockState());
        var unit=build(l,p,Kind.BOOST,Direction.NORTH);
        source.utilityUntil=l.getGameTime()+45;
        h.assertTrue(unit.generation(source,4000)==4000&&unit.utilityUntil>=l.getGameTime(),"Initial live feed");
        unit.utilityUntil=l.getGameTime()-1;
        h.assertTrue(unit.generation(source,0)==0&&unit.utilityUntil<l.getGameTime(),"Idle receipt renewed");
        h.assertTrue(unit.generation(source,120)==120&&unit.energy()==4120
                &&unit.utilityUntil>=l.getGameTime(),"Grid stuck after restart over certified remainder");
        var state=unit.saveWithoutMetadata(l.registryAccess());
        unit.loadWithComponents(state,l.registryAccess());
        h.assertTrue(unit.energy()==4120&&unit.utilityUntil<l.getGameTime(),"Load was certified as live generation");
        h.assertTrue(unit.generation(source,30)==30&&unit.utilityUntil>=l.getGameTime(),"Lost verified remainder");
        state.remove("utilityReserve");
        unit.loadWithComponents(state,l.registryAccess());
        h.assertTrue(unit.energy()==4120&&unit.generation(source,1)==1
                &&unit.utilityUntil<l.getGameTime(),"Unknown legacy FE laundered");
        l.destroyBlock(p,false);
        unit=build(l,p,Kind.BOOST,Direction.NORTH);
        h.assertTrue(unit.generation(source,500)==500&&unit.utilityUntil>=l.getGameTime(),"Empty station start");
        h.assertTrue(unit.generation(l.getBlockEntity(pool),80)==80&&unit.utilityUntil<l.getGameTime(),"Pool renewed receipt");
        h.assertTrue(unit.generation(source,20)==20&&unit.utilityUntil<l.getGameTime(),"Pool remainder washed");
        h.assertTrue(unit.port(null).receiveEnergy(20,false)==20&&unit.generation(source,100)==100
                &&!unit.clean()&&unit.utilityUntil<l.getGameTime(),"External storage washed");
        l.destroyBlock(p,false);l.removeBlock(generator,false);l.removeBlock(pool,false);h.succeed();
    }

    @GameTest(template="lab",batch="line_settlement",timeoutTicks=200)
    public static void oneBillPerPeriodAndNoImplicitChunkRequests(GameTestHelper h){
        settle(h);
    }
    private static void settle(GameTestHelper h){
        var l=h.getLevel();
        if(l.getGameTime()%Transmission.PERIOD!=0){h.runAfterDelay(1,()->settle(h));return;}
        var a=root(h,241);var b=a.south(32);
        land(l,a,6);land(l,b,9);land(l,a.south(16),7);
        var ledger=LineLedger.get(l);
        build(l,a,Kind.PYLON,Direction.NORTH);
        build(l,b,Kind.PYLON,Direction.NORTH);
        var up=build(l,a.north(),Kind.BOOST,Direction.NORTH);
        var down=build(l,b.north(),Kind.DROP,Direction.NORTH);
        var q=b.north().east(7);
        var salt=build(l,q,Kind.STORE,Direction.NORTH);
        for(int n=1;n<=6;n++)l.setBlock(b.north().east(n),com.nucleolab.grid.Grid.BUS.get().defaultBlockState(),18);
        h.assertTrue(ledger.connect(l,a,b,null,false).equals("ok"),"Wire");
        int sent=up.port(null).receiveEnergy(Transmission.BATCH,false);
        var expect=Transmission.dispatch(sent,Transmission.BATCH,ledger.links(a).getFirst().length,true);
        up.service(l);
        h.assertTrue(down.energy()==expect.delivered()&&up.energy()==sent-expect.spent()
                &&down.cleanOutput()==null&&salt.joules()==0,"Pay terminals before storage. No green credit for external FE");
        int paid=down.port(null).extractEnergy(Integer.MAX_VALUE,false);
        up.port(null).receiveEnergy(sent,false);
        long previousDay=l.getDayTime();
        l.setDayTime(previousDay+240000L);
        up.service(l);
        l.setDayTime(previousDay);
        h.assertTrue(paid>0&&up.energy()==sent&&down.energy()==0,"Solar time must not reopen a batch");
        l.destroyBlock(a,false);l.destroyBlock(b,false);
        l.destroyBlock(a.north(),false);l.destroyBlock(b.north(),false);l.destroyBlock(q,false);
        for(int n=1;n<=6;n++)l.removeBlock(b.north().east(n),false);
        h.assertTrue(ledger.links(a).isEmpty()&&collect(l,a,HighVoltage.SPOOL.get())==0,"Free line produced a reel");

        int z=(a.getZ()>>4)*16+15;
        while(l.isLoaded(new BlockPos(a.getX(),a.getY(),z+1)))z+=16;
        var edge=new BlockPos((a.getX()>>4)*16+7,a.getY(),z);
        LineShape.draw(edge,Kind.STORE,Direction.NORTH,(p,s)->{if(l.isLoaded(p))l.setBlock(p,s,18);});
        var reservoir=(LineEntity)l.getBlockEntity(edge);
        reservoir.commission();
        var state=reservoir.saveWithoutMetadata(l.registryAccess());
        state.putLong("heat",SensibleHeat.CAPACITY-1000);
        reservoir.loadWithComponents(state,l.registryAccess());
        h.assertTrue(!reservoir.intact(l)&&!l.isLoaded(edge.south()),"Structure check loaded a missing tank");
        h.runAfterDelay(3,()->{
            h.assertTrue(!l.isLoaded(edge.south())&&l.getBlockEntity(edge)==reservoir
                    &&reservoir.joules()==SensibleHeat.CAPACITY-1000,"No heat loss or demolition on partial load");
            l.destroyBlock(edge,false);
            h.succeed();
        });
    }
    @GameTest(template="lab",batch="line_corridor",timeoutTicks=600)
    public static void fourDirectionsCommissionLiveCorridorsAndRejectObstructions(GameTestHelper h){
        var l=h.getLevel();var origin=root(h,177);
        try(var user=new LabTestPlayer(l)){
            for(var f:Direction.Plane.HORIZONTAL){
                var base=origin.relative(f,18);
                for(int dz=0;dz<=96;dz+=12)land(l,base.relative(f,dz),16);
                user.setYRot(f.toYRot());user.setPos(Vec3.atBottomCenterOf(base));
                var first=base.relative(f,10).above(2);var last=first.relative(f,72);
                var tank=last.relative(f.getOpposite()).relative(f.getCounterClockWise(),7);
                l.setBlock(tank.above(),Blocks.BARREL.defaultBlockState(),18);
                var barrel=l.getBlockEntity(tank.above());
                h.assertTrue(run(user,"demo hv_corridor")==0&&l.getBlockEntity(tank.above())==barrel
                        &&l.isEmptyBlock(first),"No partial placement "+f);
                l.removeBlock(tank.above(),false);
                h.assertTrue(run(user,"demo hv_corridor")==1,"Commission "+f);
                for(var pos:List.of(first,first.relative(f,36),last,tank,first.relative(f.getOpposite()),last.relative(f.getOpposite()))){
                    h.assertTrue(l.getBlockEntity(pos) instanceof LineEntity u&&u.intact(l),"Live yard "+pos);
                }
                var ledger=LineLedger.get(l);
                h.assertTrue(ledger.links(first.relative(f,36)).size()==2,"Middle span");
                for(var arc:ledger.links(first.relative(f,36)))h.assertTrue(arc.inspect(l).equals("ok")&&!arc.paid,"Occupied path "+f);
                for(var pt:BlockPos.betweenClosed(base.relative(f.getCounterClockWise(),14),
                        base.relative(f,92).relative(f.getClockWise(),14).above(19)))
                    if(!l.isEmptyBlock(pt))l.setBlock(pt,Blocks.AIR.defaultBlockState(),18);
                h.assertTrue(ledger.links(first).isEmpty()&&ledger.links(last).isEmpty(),"Cleanup "+f);
            }
        }
        h.succeed();
    }
}
