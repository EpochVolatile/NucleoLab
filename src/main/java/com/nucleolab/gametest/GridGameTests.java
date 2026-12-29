package com.nucleolab.gametest;

import com.nucleolab.grid.*;
import com.nucleolab.light.Feed;
import com.nucleolab.light.Lighting;
import com.nucleolab.physics.climate.Dispatch;
import com.nucleolab.power.PowerContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.grid.Grid.*;
import static com.nucleolab.grid.GridBlock.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class GridGameTests {
    private static final BlockPos P=new BlockPos(6,4,6);
    private static final class Rig {
        final GameTestHelper h;
        final ServerLevel l;
        final BlockPos p;
        final Inverter board;
        final Frame frame;
        Rig(GameTestHelper h) { this(h,Direction.NORTH); }
        Rig(GameTestHelper h,Direction face) {
            this.h=h;
            l=h.getLevel();
            p=h.absolutePos(P);
            unit(HUB.get(),p,face,0);
            unit(RACK.get(),p.relative(face.getCounterClockWise()),face,0);
            board=(Inverter)l.getBlockEntity(p);
            frame=(Frame)l.getBlockEntity(p.relative(face.getCounterClockWise()));
            wire(p.above());
        }
        void wire(BlockPos... path) {
            for (var b:path) l.setBlockAndUpdate(b,BUS.get().defaultBlockState());
        }
        void unit(GridBlock b,BlockPos pos,Direction face,int mode) {
            l.setBlockAndUpdate(pos,b.defaultBlockState().setValue(FACE,face).setValue(MODE,mode));
        }
        BlockPos tap(int x,int priority) {
            var pos=p.offset(x,0,0);
            for (int i=1;i<=Math.abs(x);i++) wire(p.offset(i*Integer.signum(x),1,0));
            unit(TAP.get(),pos,Direction.NORTH,priority);
            return pos;
        }
        Branch load(int x,int priority,int setting) {
            BlockPos pos=tap(x,priority).below();
            unit(BANK.get(),pos,Direction.NORTH,setting);
            return (Branch)l.getBlockEntity(pos);
        }
        IEnergyStorage buffer(int amount) {
            var pos=p.below();
            l.setBlockAndUpdate(pos,PowerContent.BUFFER.get().defaultBlockState());
            var port=l.getCapability(Capabilities.EnergyStorage.BLOCK,pos,Direction.UP);
            while (amount>0) {
                int n=port.receiveEnergy(amount,false);
                h.assertTrue(n>0,"Failed to prepare test buffer");
                amount-=n;
            }
            return port;
        }
        void add(int n) {
            var stack=PACK.toStack();
            Pack.set(stack,n);
            h.assertTrue(frame.insert(stack) && stack.isEmpty(),"Drawer not transferred");
        }
        void step() { l.getBlockState(p).tick(l,p,l.random); }
        GridMenu open(LabTestPlayer user) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(p.north(2).getBottomCenter());
            board.open(user);
            return (GridMenu)user.containerMenu;
        }
        void use(LabTestPlayer user,BlockPos pos,ItemStack item,boolean sneak) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(pos.north(2).getBottomCenter());
            user.setShiftKeyDown(sneak);
            user.setItemInHand(InteractionHand.MAIN_HAND,item);
            user.gameMode.useItemOn(user,l,item,InteractionHand.MAIN_HAND,
                    new BlockHitResult(pos.getCenter().relative(Direction.NORTH,.5),Direction.NORTH,pos,false));
            user.setShiftKeyDown(false);
        }
    }

    @GameTest(template="lab")
    public static void frameMatchesOnlyItsPhysicalSocketInEveryRotation(GameTestHelper h) {
        for (var face:Direction.Plane.HORIZONTAL) {
            var r=new Rig(h,face);
            r.add(0);
            var source=r.buffer(720);
            var at=r.frame.getBlockPos();
            r.l.setBlockAndUpdate(at,r.frame.getBlockState().setValue(FACE,face.getOpposite()));
            r.step();
            h.assertTrue(r.frame.stored()==0 && source.getEnergyStored()==720,"Mismatched socket "+face);
            r.l.setBlockAndUpdate(at,r.frame.getBlockState().setValue(FACE,face));
            r.step();
            h.assertTrue(r.frame.stored()==324 && r.board.loss()==36 && r.board.signal()==1
                    && source.getEnergyStored()==360,"Mirror error or free storage "+face);
            for (var d:Direction.values()) {
                var cap=r.l.getCapability(Capabilities.EnergyStorage.BLOCK,r.p,d);
                h.assertTrue((cap!=null)==(d==face.getOpposite()||d==face.getClockWise()||d==Direction.DOWN),"Port "+d);
                if (cap!=null) h.assertFalse(cap.canExtract() || cap.canReceive(),"Pull-mode port leaked");
                h.assertTrue(r.l.getCapability(Capabilities.ItemHandler.BLOCK,at,d)==null,"Drawer automation leaked");
            }
            for (var q:List.of(at,r.p,r.p.above(),r.p.below())) r.l.removeBlock(q,false);
        }
        h.succeed();
    }
    @GameTest(template="lab")
    public static void reserveSurplusAndRedstoneAreIndependent(GameTestHelper h) {
        var r=new Rig(h);
        r.add(6150);
        var ordinary=r.load(2,1,2);
        var red=r.load(-3,0,2);
        var amber=r.load(4,2,1);
        var source=r.buffer(5000);
        r.l.setBlockAndUpdate(r.p.south(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        r.step();
        h.assertTrue(red.meter()==120 && ordinary.meter()==30 && amber.meter()==0 &&
                r.frame.stored()==6000 && r.board.state()==Inverter.State.SHORT,"Priority order or reserve");
        r.step();
        h.assertTrue(red.meter()==240 && ordinary.meter()==30 && amber.meter()==0 &&
                r.frame.stored()==5880 && r.board.spent()==270 && source.getEnergyStored()==5000,"Lockout crossed");
        r.l.removeBlock(r.p.south(),false);
        r.step();
        h.assertTrue(amber.meter()==40 && r.frame.stored()>5880 &&
                r.board.delivered()+r.frame.stored()+r.board.loss()+source.getEnergyStored()==11150,"Restoration accounting");
        h.succeed();
    }
    @GameTest(template="lab")
    public static void opposingBoardsHaltAClosedLoopUntilSplit(GameTestHelper h) {
        var r=new Rig(h);
        var load=r.load(2,0,2);
        var q=r.p.east(4);
        r.wire(q.above(),q.above().west(),r.p.south().above(),r.p.south().above().east(),r.p.south().above().east(2));
        r.unit(HUB.get(),q,Direction.NORTH,0);
        var other=(Inverter)r.l.getBlockEntity(q);
        r.add(1200);
        r.step();
        r.l.getBlockState(q).tick(r.l,q,r.l.random);
        h.assertTrue(other.state()==Inverter.State.CONFLICT && r.board.state()==other.state()
                && load.meter()==0 && r.frame.stored()==1200,"Dual supply on shared trunk");
        r.l.removeBlock(q.above().west(),false);
        r.step();
        h.assertTrue(load.meter()==120 && r.frame.stored()==1080 && r.board.delivered()==120,"Loop duplicate");
        h.succeed();
    }
    @GameTest(template="lab")
    public static void equalPriorityAlternatesUnderShortage(GameTestHelper h) {
        var r=new Rig(h);
        var left=r.load(-3,0,4);
        var right=r.load(3,0,4);
        r.add(4000);
        r.step();
        h.assertTrue(left.meter()+right.meter()==480 && left.meter()*right.meter()==0,"Discharge cap");
        var tag=r.board.saveWithoutMetadata(r.l.registryAccess());
        r.l.removeBlock(r.p,false);
        r.unit(HUB.get(),r.p,Direction.NORTH,0);
        var board=(Inverter)r.l.getBlockEntity(r.p);
        board.loadWithComponents(tag,r.l.registryAccess());
        r.step();
        h.assertTrue(left.meter()==480 && right.meter()==480 && r.frame.stored()==3040 && board.delivered()==960,
                "Fairness cursor lost on reload");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void twoHandsOneDrawerAndChargedDrops(GameTestHelper h) {
        var r=new Rig(h);
        var pos=r.frame.getBlockPos();
        try (var a=new LabTestPlayer(r.l); var b=new LabTestPlayer(r.l)) {
            for (int n:List.of(500,1000,1400)) r.add(n);
            var first=PACK.toStack(); Pack.set(first,777);
            var second=PACK.toStack(); Pack.set(second,333);
            r.use(a,pos,first,false);
            r.use(b,pos,second,false);
            h.assertTrue(first.isEmpty() && second.getCount()==1 && Pack.charge(second)==333 && r.frame.stored()==3677
                    && r.frame.count()==4 && r.frame.getBlockState().getValue(MODE)==4,"Two players used one slot");
            var tag=r.frame.saveWithoutMetadata(r.l.registryAccess());
            r.frame.loadWithComponents(tag,r.l.registryAccess());
            h.assertTrue(r.frame.stored()==3677 && r.frame.count()==4,"Drawers lost on reload");
            r.use(a,pos,ItemStack.EMPTY,true);
            h.assertTrue(r.frame.count()==3 && r.frame.stored()==2900 &&
                    a.getInventory().items.stream().mapToInt(Pack::charge).sum()==777,"Incorrect ejection");
            r.l.destroyBlock(pos,true);
            r.l.destroyBlock(pos,true);
            var drops=r.l.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1.2)).stream()
                    .map(ItemEntity::getItem).filter(s->s.is(PACK.get())).toList();
            h.assertTrue(drops.size()==3 && drops.stream().mapToInt(Pack::charge).sum()==2900,"Charged drop duplicated or lost");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void controlsAreIdempotentAndOldViewersCannotOperate(GameTestHelper h) {
        var r=new Rig(h);
        r.add(24000); r.add(24000); r.add(24000); r.add(23001);
        var bank=r.load(2,0,2);
        try (var a=new LabTestPlayer(r.l); var b=new LabTestPlayer(r.l)) {
            var x=r.open(a);
            var y=r.open(b);
            h.assertTrue(x.stored()==95001 && y.stored()==95001 && x.v(1)==4 && bank.meter()==0
                    && r.board.signal()==15,"Freshly fitted drawers absent before first dispatch");
            h.assertTrue(x.clickMenuButton(a,1) && y.clickMenuButton(b,1) &&
                    !x.clickMenuButton(b,0) && !y.clickMenuButton(b,-1),"Remote or conflicting control");
            r.step();
            x.broadcastChanges();y.broadcastChanges();
            h.assertTrue(x.stored()==94881 && x.stored()==y.stored() && x.v(6)==1 && y.v(6)==1 &&
                    x.total(22)==120 && bank.meter()==120 && r.board.signal()==15,"Data truncation or accidental reconnection");
            b.setPos(r.p.north(19).getCenter());
            h.assertFalse(y.clickMenuButton(b,0),"Out-of-range click");
            r.l.removeBlock(r.p,false);
            r.unit(HUB.get(),r.p,Direction.NORTH,0);
            h.assertFalse(x.stillValid(a) || x.clickMenuButton(a,0),"Replaced controller");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void reserveLineIsDisconnectedEvenForACachedCapability(GameTestHelper h) {
        var r=new Rig(h);
        var load=r.load(2,0,2);
        var port=r.l.getCapability(Capabilities.EnergyStorage.BLOCK,r.p,Direction.DOWN);
        try(var a=new LabTestPlayer(r.l)) {
            var x=r.open(a);
            h.assertTrue(x.clickMenuButton(a,9) && port.receiveEnergy(5000,true)==2400 &&
                    port.getEnergyStored()==0 && port.receiveEnergy(500,false)==500,"Input simulation");
            r.l.setBlockAndUpdate(r.p.south(),Blocks.REDSTONE_BLOCK.defaultBlockState());
            r.step();
            h.assertTrue(port.receiveEnergy(1,false)==0 && port.extractEnergy(100,false)==0 &&
                    port.getEnergyStored()==500 && load.meter()==0,"Redstone bypass");
            x.clickMenuButton(a,1);
            r.l.removeBlock(r.p.south(),false);
            r.step();
            h.assertTrue(load.meter()==0 && port.getEnergyStored()==500,"Stored line leaked");
            x.clickMenuButton(a,0);
            r.step();
            h.assertTrue(load.meter()==120 && port.getEnergyStored()==380 && r.board.imported()==500,"Line restore");
            r.l.removeBlock(r.p,false);
            h.assertTrue(port.receiveEnergy(100,false)==0,"Removed controller captured FE");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void branchBreakerStopsDeliveryAndRemembersPriority(GameTestHelper h) {
        var r=new Rig(h);
        var load=r.load(2,0,1);
        var pos=load.getBlockPos().above();
        var branch=(Branch)r.l.getBlockEntity(pos);
        r.add(600);
        try (var user=new LabTestPlayer(r.l)) {
            r.use(user,pos,ItemStack.EMPTY,true);
            r.step();
            h.assertTrue(load.meter()==0 && branch.setting()==3,"Manual disconnect");
            r.use(user,pos,ItemStack.EMPTY,true);
            r.l.setBlockAndUpdate(pos.south(),Blocks.REDSTONE_BLOCK.defaultBlockState());
            r.step();
            h.assertTrue(load.meter()==0 && branch.setting()==4,"Redstone disconnect");
            r.l.removeBlock(pos.south(),false);
            r.step();
            h.assertTrue(load.meter()==40 && branch.meter()==40 && branch.setting()==0,"Branch returned at wrong tier");
            r.use(user,load.getBlockPos(),ItemStack.EMPTY,false);
            r.use(user,pos,ItemStack.EMPTY,false);
            r.step();
            h.assertTrue(load.setting()==2 && branch.setting()==1 && load.meter()==40,"Normal used protected charge");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=160)
    public static void lightingOnlyReservesItsNextPulseAndCutExpires(GameTestHelper h) {
        var r=new Rig(h);
        var p=r.tap(2,0).below();
        r.l.setBlockAndUpdate(p,Lighting.FEED.get().defaultBlockState());
        var feed=(Feed)r.l.getBlockEntity(p);
        feed.receiveFromGrid();
        r.l.setBlockAndUpdate(p.east(),Lighting.WIRE.get().defaultBlockState());
        var strip=p.east().below();
        r.l.setBlockAndUpdate(strip,Lighting.STRIP.get().defaultBlockState());
        r.add(1100);
        h.runAfterDelay(36,()->{
            h.assertTrue(feed.spent()==40 && feed.signal()==15 && r.board.delivered()<=80 &&
                    r.board.delivered()>=40 && r.frame.stored()+r.board.delivered()==1100,"Phantom panel charge");
            r.l.removeBlock(r.p.above(),false);
        });
        h.runAfterDelay(125,()->{
            h.assertTrue(!r.l.getBlockState(strip).getValue(LIT) && !r.l.getBlockState(p.above()).getValue(LIT)
                    && feed.spent()==r.board.delivered() && r.board.delivered()<=80,"Lights kept burning or double billed");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=60)
    public static void noGhostConsumerAfterCutAndRepair(GameTestHelper h) {
        var r=new Rig(h);
        var bank=r.load(2,1,1);
        var buffer=r.buffer(1500);
        h.runAfterDelay(6,()->{
            h.assertTrue(bank.meter()==40 && bank.getBlockState().getValue(LIT),"Unserved load bank");
            r.l.removeBlock(r.p.above().east(),false);
        });
        h.runAfterDelay(22,()->{
            h.assertTrue(bank.meter()==40 && !bank.getBlockState().getValue(LIT) && buffer.getEnergyStored()==1460,"Ghost load");
            r.wire(r.p.above().east());
        });
        h.runAfterDelay(36,()->{
            h.assertTrue(bank.meter()==80 && bank.getBlockState().getValue(LIT) && buffer.getEnergyStored()==1420,"Repair");
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void trunkLimitStopsIntakeAndDelivery(GameTestHelper h) {
        var r=new Rig(h);
        var bank=r.load(3,0,1);
        var buffer=r.buffer(1800);
        for (int x=-4;x<=5;x++) for (int z=-4;z<=5;z++) r.wire(r.p.offset(x,1,z));
        r.step();
        h.assertTrue(r.board.state()==Inverter.State.LIMIT && bank.meter()==0 &&
                buffer.getEnergyStored()==1800 && r.board.imported()==0,"Oversize trunk");
        for (int x=-4;x<=5;x++) r.l.removeBlock(r.p.offset(x,1,5),false);
        r.step();
        h.assertTrue(bank.meter()==40 && r.board.imported()==40,"Shortened trunk failed");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void aLocalBufferCannotBeBothLineAndLoad(GameTestHelper h) {
        var r=new Rig(h);
        var source=r.p.south();
        r.l.setBlockAndUpdate(source,PowerContent.BUFFER.get().defaultBlockState());
        var battery=r.l.getCapability(Capabilities.EnergyStorage.BLOCK,source,Direction.NORTH);
        battery.receiveEnergy(500,false);
        r.wire(r.p.above(2),source.above(2));
        r.unit(TAP.get(),source.above(),Direction.NORTH,0);
        r.step();
        h.assertTrue(r.board.state()==Inverter.State.FEEDBACK && battery.getEnergyStored()==500
                && r.board.delivered()==0 && r.board.imported()==0,"Self-billed FE loop");
        r.l.removeBlock(source.above(),false);
        var bank=r.load(2,0,2);
        r.step();
        h.assertTrue(r.board.state()==Inverter.State.LINE && bank.meter()==120
                && battery.getEnergyStored()==380,"Restored supply remained locked");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void bidirectionalStoreAsRemoteSinkIsPaidOnlyForRoom(GameTestHelper h) {
        var r=new Rig(h);
        r.add(1100);
        var q=r.tap(3,0).below();
        r.l.setBlockAndUpdate(q,PowerContent.BUFFER.get().defaultBlockState());
        var sink=r.l.getCapability(Capabilities.EnergyStorage.BLOCK,q,Direction.UP);
        int n=sink.getMaxEnergyStored()-17;
        while (n>0) {
            int accepted=sink.receiveEnergy(n,false);
            h.assertTrue(accepted>0,"Storage refused setup");
            n-=accepted;
        }
        r.step();r.step();
        h.assertTrue(sink.getEnergyStored()==sink.getMaxEnergyStored() && r.frame.stored()==1083
                && r.board.delivered()==17 && r.board.spent()==17,"Overbill or siphon from remote consumer");
        h.succeed();
    }
}
