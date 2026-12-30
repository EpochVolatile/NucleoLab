package com.nucleolab.gametest;

import com.nucleolab.light.*;
import com.nucleolab.light.LightBlock;
import com.nucleolab.physics.climate.LightCycle;
import com.nucleolab.power.PowerContent;
import java.util.*;
import java.util.function.Consumer;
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
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.*;

import static com.nucleolab.light.Lighting.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class LightingGameTests {
    private static final BlockPos P = new BlockPos(6,4,6);

    private static void use(LabTestPlayer player, BlockPos p, Direction d, ItemStack item) {
        player.setItemInHand(InteractionHand.MAIN_HAND,item);
        player.gameMode.useItemOn(player,player.serverLevel(),item,InteractionHand.MAIN_HAND,
                new BlockHitResult(p.getCenter().relative(d,.5),d,p,false));
    }
    private static void settle(ServerLevel level, BlockPos p) {
        level.getBlockState(p).tick(level,p,level.random);
    }
    private static void place(GameTestHelper h, LabTestPlayer user, BlockPos target, Direction d) {
        var support=target.relative(d.getOpposite());
        h.getLevel().setBlockAndUpdate(support,Blocks.STONE.defaultBlockState());
        user.setPos(target.getBottomCenter().relative(d==Direction.UP?Direction.NORTH:d,1.5));
        user.setYRot(d.getOpposite().toYRot());
        user.setXRot(d==Direction.UP?65:20);
        use(user,support,d,new ItemStack(Items.TORCH,2));
    }
    private static void setFuel(ServerLevel world, BlockPos p, int ticks) {
        var be=world.getBlockEntity(p);
        var tag=be.saveWithoutMetadata(world.registryAccess());
        tag.putInt("fuel",ticks);
        tag.putLong("last",world.getGameTime());
        be.loadWithComponents(tag,world.registryAccess());
        settle(world,p);
    }

    @GameTest(template="lab")
    public static void floorAndFourWallTorchesPreserveMountAndRecoverOnlyHandles(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(P);
        try(var user=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            for(var d:Direction.values()) if (d!=Direction.DOWN) {
                place(h,user,p,d);
                var state=level.getBlockState(p);
                h.assertTrue(state.is(TORCH.get()) && state.getValue(HandTorch.OUT)==d
                        && state.getLightEmission(level,p)==14 && user.getMainHandItem().getCount()==1,"Mount "+d+" "+state);
                h.assertTrue(state.getCollisionShape(level,p).isEmpty() && !state.getShape(level,p).isEmpty(),"Torch collision "+d);
                var vanilla=d==Direction.UP?Blocks.TORCH.defaultBlockState():Blocks.WALL_TORCH.defaultBlockState()
                        .setValue(net.minecraft.world.level.block.WallTorchBlock.FACING,d);
                for(int fire=0;fire<=3;fire++){
                    var phase=state.setValue(HandTorch.FIRE,fire);
                    h.assertTrue(phase.getCollisionShape(level,p).isEmpty() &&
                            phase.getShape(level,p).toAabbs().equals(vanilla.getShape(level,p).toAabbs()),
                            "Vanilla torch outline "+d+" phase "+fire);
                }
                var drops=Block.getDrops(state,level,p,level.getBlockEntity(p));
                h.assertTrue(drops.size()==1 && drops.getFirst().is(TORCH.get().asItem()) && drops.getFirst().getCount()==1,"Reusable fuel "+d);
                level.removeBlock(p.relative(d.getOpposite()),false);
                h.assertTrue(level.isEmptyBlock(p) && level.getBlockEntity(p)==null,"Unsupported torch "+d);
            }
            var drops=level.getEntitiesOfClass(ItemEntity.class,new AABB(p).inflate(1));
            h.assertTrue(drops.stream().filter(e->e.getItem().is(TORCH.get().asItem())).mapToInt(e->e.getItem().getCount()).sum()==5,
                    "Detach must drop one empty handle per mounting position");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void worldTorchesCreativeAndRejectedPlacementsStayVanilla(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(P);
        try(var user=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            Consumer<BlockEvent.EntityPlaceEvent> cancel = e->{if(e.getEntity()==user && e.getPos().equals(p)) e.setCanceled(true);};
            NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST,cancel);
            try { place(h,user,p,Direction.UP); }
            finally { NeoForge.EVENT_BUS.unregister(cancel); }
            h.assertTrue(level.isEmptyBlock(p) && level.getBlockEntity(p)==null && user.getMainHandItem().getCount()==2,
                    "Canceled placement spent fuel");
            user.setGameMode(GameType.CREATIVE);
            place(h,user,p,Direction.UP);
            h.assertTrue(level.getBlockState(p).is(Blocks.TORCH) && user.getMainHandItem().getCount()==2,"Creative lighting converted");
            level.removeBlock(p,false);
            user.setGameMode(GameType.SURVIVAL);
            var support=p.below();
            use(user,support,Direction.UP,new ItemStack(Items.SOUL_TORCH));
            h.assertTrue(level.getBlockState(p).is(Blocks.SOUL_TORCH),"Soul torch converted");
            level.removeBlock(p,false);
            use(user,support,Direction.UP,new ItemStack(Items.REDSTONE_TORCH));
            h.assertTrue(level.getBlockState(p).is(Blocks.REDSTONE_TORCH),"Logic circuit converted");
            level.setBlockAndUpdate(p,Blocks.TORCH.defaultBlockState());
            place(h,user,p.east(),Direction.UP);
            h.assertTrue(level.getBlockState(p).is(Blocks.TORCH) && level.getBlockEntity(p)==null,"Existing torch rewritten");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void recoveredHandlesStayDarkAndAllowAnOffhandWick(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(P);
        try(var user=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            for (var d:Direction.values()) if (d!=Direction.DOWN) {
                var support=p.relative(d.getOpposite());
                level.setBlockAndUpdate(support,Blocks.STONE.defaultBlockState());
                user.setPos(p.getBottomCenter().relative(d==Direction.UP?Direction.NORTH:d,1.5));
                var handle=new ItemStack(TORCH.get(),2);
                use(user,support,d,handle);
                var state=level.getBlockState(p);
                h.assertTrue(state.is(TORCH.get()) && state.getValue(HandTorch.FIRE)==0
                        && state.getValue(HandTorch.OUT)==d && handle.getCount()==1,"Empty handle "+d);
                var wick=WICK.toStack(2);
                user.setItemInHand(InteractionHand.OFF_HAND,wick);
                var hit=new BlockHitResult(p.getCenter(),d,p,false);
                user.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
                var result=user.gameMode.useItemOn(user,level,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
                h.assertTrue(!result.consumesAction(),"Empty hand blocked the offhand wick");
                user.gameMode.useItemOn(user,level,wick,InteractionHand.OFF_HAND,hit);
                h.assertTrue(wick.getCount()==1 && level.getBlockState(p).getLightEmission(level,p)==14,"Relight "+d);
                user.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);
                level.removeBlock(p,false);
                level.removeBlock(support,false);
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="wick",timeoutTicks=160)
    public static void lowFuelStopsAndOnlyOneWickCanBeConsumed(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(P);
        try(var user=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            place(h,user,p,Direction.NORTH);
            setFuel(level,p,2400);
            h.assertTrue(level.getBlockState(p).getLightEmission(level,p)==10,"First fade");
            setFuel(level,p,4);
            var item=WICK.toStack(3);
            use(user,p,Direction.NORTH,item);
            h.assertTrue(item.getCount()==3 && level.getBlockState(p).getLightEmission(level,p)==5,"Paid twice or skipped embers");
        }
        h.runAfterDelay(9,()->{
            h.assertTrue(level.getBlockState(p).is(TORCH.get()) && level.getBlockState(p).getLightEmission(level,p)==0,"Failed to go dark");
            var spent=level.getBlockEntity(p).saveWithoutMetadata(level.registryAccess());
            h.assertTrue(Math.abs(spent.getDouble("emitted")-.008)<1e-9, "Partial flame emissions "+spent);
            try(var a=new LabTestPlayer(level);var b=new LabTestPlayer(level)) {
                var s=WICK.toStack(2);var t=WICK.toStack(2);
                for(var user:List.of(a,b)) {
                    user.setGameMode(GameType.SURVIVAL);
                    user.setPos(p.north().getBottomCenter());
                    use(user,p,Direction.NORTH,user==a?s:t);
                }
                var be=level.getBlockEntity(p);
                var tag=be.saveWithoutMetadata(level.registryAccess());
                h.assertTrue(s.getCount()==1 && t.getCount()==2 && tag.getInt("fuel")==LightCycle.LIFE && tag.getDouble("emitted")==0
                        && be.getBlockState().getValue(HandTorch.OUT)==Direction.NORTH
                        && level.getBlockState(p).getLightEmission(level,p)==14,"Double fuel charge or lost wall bracket");
                level.removeBlock(p,false);
            }
            h.succeed();
        });
    }

    private static Feed feed(ServerLevel world, BlockPos p) {
        world.setBlockAndUpdate(p,FEED.get().defaultBlockState().setValue(LightBlock.FACE,Direction.NORTH));
        return (Feed)world.getBlockEntity(p);
    }
    private static net.neoforged.neoforge.energy.IEnergyStorage buffer(ServerLevel world, BlockPos p, int amount) {
        world.setBlockAndUpdate(p,PowerContent.BUFFER.get().defaultBlockState());
        var supply=world.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.UP);
        while(amount>0) {
            int n=supply.receiveEnergy(amount,false);
            if(n<=0) throw new AssertionError("Test supply");
            amount-=n;
        }
        return supply;
    }
    private static void wire(ServerLevel level, BlockPos... path) {
        for(var p:path) level.setBlockAndUpdate(p,WIRE.get().defaultBlockState());
    }

    @GameTest(template="lab",timeoutTicks=180)
    public static void twoFeedersAndACopperLoopCannotDoubleBill(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(P);
        var a=feed(level,p.west(2));var b=feed(level,p.east(2));
        var left=buffer(level,p.west(2).below(),1000);
        var right=buffer(level,p.east(2).below(),1000);
        wire(level,p.west(),p,p.east(),p.west().south(),p.south(),p.east().south());
        var bar=p.below();var bay=p.east().below();var flood=p.south().above();
        level.setBlockAndUpdate(bar,STRIP.get().defaultBlockState());
        level.setBlockAndUpdate(bay,BAY.get().defaultBlockState());
        level.setBlockAndUpdate(flood,FLOOD.get().defaultBlockState());
        settle(level,a.getBlockPos());settle(level,b.getBlockPos());
        h.assertTrue(a.spent()==240 && b.spent()==0 && a.signal()==15 && b.signal()==15 && a.demand()==6,"Duplicate or missing circuit charge");
        h.assertTrue(left.getEnergyStored()==760 && right.getEnergyStored()==1000,"Unnecessary draw from backup");
        h.assertTrue(level.getBlockState(bar).getLightEmission(level,bar)==12 && level.getBlockState(bay).getLightEmission(level,bay)==14
                && level.getBlockState(flood).getLightEmission(level,flood)==15,"Light emission levels");
        h.runAfterDelay(34,()->{
            h.assertTrue(a.spent()+b.spent()==480 && left.getEnergyStored()+right.getEnergyStored()==1520,"Shared timer drift");
            for(var d:List.of(Direction.EAST,Direction.WEST)) level.removeBlock(p.relative(d),false);
        });
        h.runAfterDelay(90,()->{
            for(var q:List.of(bar,bay,flood)) h.assertFalse(level.getBlockState(q).getValue(LIT),"Cable cut did not expire "+q);
            h.assertTrue(a.spent()+b.spent()==480 && a.signal()==0 && b.signal()==0,"Billing after cut");
            wire(level,p.west(),p.east());
        });
        h.runAfterDelay(110,()->{
            h.assertTrue(a.spent()+b.spent()==720 && a.signal()==15 && b.signal()==15,"Loop restoration");
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void onlyMatchingSocketsCanDrawAndRedstoneCutsPayment(GameTestHelper h) {
        var level=h.getLevel();var p=h.absolutePos(P);
        var panel=feed(level,p);
        var power=buffer(level,p.south(),480);
        var q=p.east();
        wire(level,q);
        level.setBlockAndUpdate(q.above(),BAY.get().defaultBlockState());
        level.setBlockAndUpdate(q.below(),FLOOD.get().defaultBlockState());
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.UNWIRED && power.getEnergyStored()==480,"Power crossed the wrong socket");
        level.setBlockAndUpdate(q.above(),FLOOD.get().defaultBlockState());
        level.setBlockAndUpdate(q.below(),STRIP.get().defaultBlockState());
        level.setBlockAndUpdate(p.west(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.SIGNAL && power.getEnergyStored()==480,"Redstone lock ignored");
        level.removeBlock(p.west(),false);
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.ONLINE && panel.spent()==160 && power.getEnergyStored()==320,"Lockout recovery");
        h.assertTrue(panel.lastSupply()==Feed.Supply.GRID,"Buffer origin invented");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void feederMenuRejectsStaleAndRemoteRequestsAndNeverExports(GameTestHelper h) {
        var level=h.getLevel();var p=h.absolutePos(P);
        var panel=feed(level,p);
        level.setBlockAndUpdate(p.below(),BAY.get().defaultBlockState());
        var cap=level.getCapability(Capabilities.EnergyStorage.BLOCK,p,Direction.WEST);
        try (var user=new LabTestPlayer(level);var stranger=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(p.north(2).getBottomCenter());
            stranger.setPos(p.north(2).getBottomCenter());
            panel.open(user);
            var menu=(FeedMenu)user.containerMenu;
            h.assertTrue(!menu.clickMenuButton(stranger,1) && !menu.clickMenuButton(user,77)
                    && !cap.canReceive() && cap.receiveEnergy(100,false)==0,"Unauthorized input mode change");
            h.assertTrue(menu.clickMenuButton(user,1) && cap.canReceive() && cap.receiveEnergy(81,true)==81
                    && cap.getEnergyStored()==0 && cap.receiveEnergy(81,false)==81,"FE input simulation");
            settle(level,p);
            h.assertTrue(!cap.canExtract() && cap.extractEnergy(50,false)==0 && cap.getEnergyStored()==1,"Export or rounding error");
            menu.broadcastChanges();
            h.assertTrue(menu.meter()==80 && menu.v(13)==15 && menu.v(3)==1,"Menu meter");
            user.closeContainer();
            panel.open(user);
            menu=(FeedMenu)user.containerMenu;
            menu.broadcastChanges();
            var progress=level.getServer().getAdvancements();
            var powered=progress.get(com.nucleolab.NucleoLab.id("lighting/powered"));
            var turbine=progress.get(com.nucleolab.NucleoLab.id("lighting/turbine"));
            h.assertTrue(user.getAdvancements().getOrStartProgress(powered).isDone()
                    && !user.getAdvancements().getOrStartProgress(turbine).isDone()
                    && !stranger.getAdvancements().getOrStartProgress(powered).isDone(),
                    "A brief inspection must credit only its reader and keep external FE unclassified");
            level.setBlockAndUpdate(p.east(),Blocks.REDSTONE_BLOCK.defaultBlockState());
            h.assertTrue(!cap.canReceive() && cap.receiveEnergy(5,false)==0 && cap.getEnergyStored()==1,
                    "Redstone cut still accepted a push");
            level.removeBlock(p.east(),false);
            h.assertTrue(cap.canReceive() && cap.receiveEnergy(4,true)==4 && cap.getEnergyStored()==1,
                    "Redstone recovery");
            user.setPos(p.north(13).getBottomCenter());
            h.assertFalse(menu.clickMenuButton(user,0),"Remote control");
            user.setPos(p.north(2).getBottomCenter());
            level.removeBlock(p,false);
            feed(level,p);
            h.assertTrue(!menu.clickMenuButton(user,0) && !cap.canReceive(),"Stale menu after replacement");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void fusionPortIsPreferredToBufferAndNeverCalledATurbine(GameTestHelper h) {
        var level=h.getLevel();var p=h.absolutePos(P);
        var panel=feed(level,p);
        level.setBlockAndUpdate(p.below(),BAY.get().defaultBlockState());
        var store=buffer(level,p.west(),600);
        var q=p.east();
        level.setBlockAndUpdate(q,com.nucleolab.field.Field.DEMO.get().defaultBlockState());
        var demo=(com.nucleolab.field.ProcessUnit)level.getBlockEntity(q);
        var supply=demo.automation();
        h.assertTrue(supply.insertItem(0,com.nucleolab.fusion.FusionContent.DEUTERIUM.toStack(),false).isEmpty()
                && supply.insertItem(1,com.nucleolab.field.Field.LI6.toStack(),false).isEmpty(),"DEMO route");
        demo.tick();
        int start=demo.energy.getEnergyStored();
        settle(level,p);
        h.assertTrue(panel.lastSupply()==Feed.Supply.FUSION && panel.signal()==15
                && demo.energy.getEnergyStored()==start-80 && store.getEnergyStored()==600,
                "Automatic intake lost the origin or priority of a fusion pulse");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void poorSupplySavesPartialCreditAndSeparatesLocalSwitch(GameTestHelper h) {
        var level=h.getLevel();var p=h.absolutePos(P);
        var panel=feed(level,p);
        var store=buffer(level,p.south(),119);
        level.setBlockAndUpdate(p.above(),FLOOD.get().defaultBlockState());
        settle(level,p);
        h.assertTrue(panel.spent()==0 && panel.input(null).getEnergyStored()==119 && panel.signal()==0,"Partial charge lost");
        try (var user=new LabTestPlayer(level)) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(p.north(2).getBottomCenter());
            use(user,p.above(),Direction.NORTH,ItemStack.EMPTY);
            h.assertTrue(store.receiveEnergy(1,false)==1,"Add missing FE");
            settle(level,p);
            h.assertTrue(panel.status()==Feed.Status.SWITCHED && panel.spent()==0 && store.getEnergyStored()==1,"Switched off consumption");
            use(user,p.above(),Direction.NORTH,ItemStack.EMPTY);
            settle(level,p);
            h.assertTrue(panel.spent()==120 && store.getEnergyStored()==0 && panel.signal()==15,"Missing one FE");
            use(user,p.above(),Direction.NORTH,ItemStack.EMPTY);
            h.assertTrue(!level.getBlockState(p.above()).getValue(LIT),"Local disconnect");
            use(user,p.above(),Direction.NORTH,ItemStack.EMPTY);
            settle(level,p);
            h.assertTrue(panel.spent()==120 && level.getBlockState(p.above()).getValue(LIT),"Switch reset the credit");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="lightingLoad")
    public static void oversizedBranchTripsAndRestoresWithoutDrawing(GameTestHelper h) {
        var level=h.getLevel();
        var p=h.absolutePos(new BlockPos(3,5,3));
        var panel=feed(level,p);var charge=buffer(level,p.below(),2000);
        var route=new ArrayList<BlockPos>();
        for(int row=0;row<8;row++)for(int col=1;col<=17;col++)
            route.add(p.east(col).south(row));
        for(var q:route)wire(level,q);
        var lamp=route.getFirst().below();
        level.setBlockAndUpdate(lamp,BAY.get().defaultBlockState());
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.LIMIT && charge.getEnergyStored()==2000,"Wire scan limit");
        for(int i=128;i<route.size();i++)level.removeBlock(route.get(i),false);
        for(int i=1;i<33;i++)level.setBlockAndUpdate(route.get(i).below(),STRIP.get().defaultBlockState());
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.LIMIT && charge.getEnergyStored()==2000,"Lamp branch limit");
        for(int i=1;i<33;i++)level.removeBlock(route.get(i).below(),false);
        settle(level,p);
        h.assertTrue(panel.status()==Feed.Status.ONLINE && panel.spent()==80 && charge.getEnergyStored()==1920,"Limit recovery");
        h.succeed();
    }

    @GameTest(template="megaplant",batch="lightingHall",timeoutTicks=240)
    public static void lightingHallStartsFromWaterAndHeatAndPreservesObstacles(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(23,1,3));
        var p=base.offset(0,3,9);
        try (var user=new LabTestPlayer(level)) {
            user.setPos(base.getBottomCenter());
            user.setYRot(Direction.SOUTH.toYRot());
            var near=base.offset(0,5,6);
            level.setBlockAndUpdate(near,Blocks.BARREL.defaultBlockState());
            var barrel=level.getBlockEntity(near);
            h.assertTrue(EndToEndMvpGameTests.run(user,"demo lighting_hall")==0 && level.getBlockEntity(near)==barrel
                    && level.isEmptyBlock(p),"Obstruction at bay pendant");
            level.removeBlock(near,false);
            h.assertTrue(EndToEndMvpGameTests.run(user,"demo lighting_hall")==1,"Hall placement");
            h.assertTrue(((Feed)level.getBlockEntity(p)).input(null).getEnergyStored()==0,"Prepaid demonstration");
            for(int x:new int[]{1,2,3,4,-4,-5,-6}) for(int z:new int[]{8,9}) {
                var feet=base.offset(x,2,z).getBottomCenter();
                var body=new AABB(feet.x-.3,feet.y,feet.z-.3,feet.x+.3,feet.y+1.8,feet.z+.3);
                h.assertTrue(level.noCollision(body) && !level.noCollision(body.move(0,-.02,0)),
                        "Cable across the inspection aisle at "+feet);
            }
        }
        h.runAfterDelay(145,()->{
            var feed=(Feed)level.getBlockEntity(p);
            h.assertTrue(feed.demand()==6 && feed.signal()==15 && feed.lastSupply()==Feed.Supply.TURBINE
                    && feed.spent()>=240,"Hall not powered from turbine: "+feed.status()+" "+feed.spent());
            h.assertTrue(level.getBlockState(base.offset(4,4,6)).getValue(LIT)
                    && level.getBlockState(base.offset(0,5,6)).getValue(LIT)
                    && level.getBlockState(base.offset(-5,3,6)).getValue(LIT),"Physical pendant illumination");
            h.succeed();
        });
    }
}
