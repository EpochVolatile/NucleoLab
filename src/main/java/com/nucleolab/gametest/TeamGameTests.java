package com.nucleolab.gametest;

import com.mojang.authlib.GameProfile;
import com.nucleolab.expedition.*;
import com.nucleolab.grid.*;
import com.nucleolab.reactor.*;
import com.nucleolab.team.*;
import com.nucleolab.server.Telemetry;
import io.netty.buffer.Unpooled;
import net.minecraft.network.RegistryFriendlyByteBuf;
import java.util.UUID;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.*;
import net.minecraft.world.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.team.AccessPolicy.Right.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class TeamGameTests {
    private static void point(ServerPlayer p,BlockPos pos){
        p.setGameMode(GameType.SURVIVAL);
        p.setPos(pos.north(2).getBottomCenter());
    }
    private static boolean use(ServerPlayer p,BlockPos pos){
        var hit=new BlockHitResult(pos.getCenter(),Direction.NORTH,pos,false);
        return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p,InteractionHand.MAIN_HAND,pos,hit)).isCanceled();
    }
    private static boolean denied(ServerPlayer p,BlockPos pos){
        var l=p.serverLevel();
        return NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(l,pos,l.getBlockState(pos),p)).isCanceled();
    }
    private static boolean install(ServerPlayer player,BlockPos pos,net.minecraft.world.level.block.Block block){
        var l=player.serverLevel();
        var snap=net.neoforged.neoforge.common.util.BlockSnapshot.create(l.dimension(),l,pos);
        var old=l.getBlockState(pos);
        l.setBlockAndUpdate(pos,block.defaultBlockState());
        var placed=new BlockEvent.EntityPlaceEvent(snap,l.getBlockState(pos.above()),player);
        if(!NeoForge.EVENT_BUS.post(placed).isCanceled())return true;
        l.setBlockAndUpdate(pos,old);
        return false;
    }
    @GameTest(template="lab")
    public static void gridExtensionsAndIndependentDrawerObeyLocks(GameTestHelper h){
        var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,3,6));
        var cable=pos.above();
        var tap=pos.east(2);
        try(var owner=new LabTestPlayer(l);var guest=new LabTestPlayer(l)){
            point(owner,pos);point(guest,pos);
            h.assertTrue(install(owner,pos,Grid.HUB.get()) && install(owner,cable,Grid.BUS.get()),"Board installation");
            cycle(h,owner,pos);
            h.assertTrue(!install(guest,cable.east(),Grid.BUS.get()),"Visitor extended a protected trunk");
            h.assertTrue(install(owner,cable.east(),Grid.BUS.get()) && install(owner,tap.above(),Grid.BUS.get()),
                    "Owner extension failed");
            h.assertTrue(denied(guest,tap.above()) && !install(guest,tap,Grid.TAP.get()),"Extension did not inherit operator policy");
            h.assertTrue(install(owner,tap,Grid.TAP.get()) && denied(guest,tap),"Unprotected tap");
            h.assertTrue(!install(guest,tap.below(),Grid.BANK.get()) && install(owner,tap.below(),Grid.BANK.get()),
                    "Unauthorized sink or operator rejected");
            cycle(h,owner,pos);cycle(h,owner,pos);
            h.assertTrue(!denied(guest,tap.above()),"Extension lock persisted after public access");
            var rack=pos.south(4);
            h.assertTrue(install(owner,rack,Grid.RACK.get()),"Rack installation");
            var frame=(Frame)l.getBlockEntity(rack);
            var pack=Grid.PACK.toStack();Pack.set(pack,15000);frame.insert(pack);
            point(owner,rack);cycle(h,owner,rack);
            var socket=rack.east();
            h.assertTrue(!install(guest,socket,Grid.HUB.get()),"Foreign board installed at locked rack socket");
            // Simulate a world editor that does not post a placement event.
            l.setBlockAndUpdate(socket,Grid.HUB.get().defaultBlockState());
            var board=(Inverter)l.getBlockEntity(socket);
            Access.placed(board,guest);
            l.getBlockState(socket).tick(l,socket,l.random);
            h.assertTrue(board.bankCapacity()==0 && frame.stored()==15000,"Foreign board used private storage");
            cycle(h,owner,rack);cycle(h,owner,rack);
            l.getBlockState(socket).tick(l,socket,l.random);
            h.assertTrue(board.bankCharge()==15000,"Public storage did not reconnect");
        }
        h.succeed();
    }
    private static void cycle(GameTestHelper h,ServerPlayer owner,BlockPos p){
        owner.setItemInHand(InteractionHand.MAIN_HAND,Access.CARD.toStack());
        owner.setShiftKeyDown(true);
        h.assertTrue(use(owner,p),"Key use was not consumed");
        owner.setShiftKeyDown(false);
        owner.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);
    }
    @GameTest(template="lab")
    public static void readingsExpireAndCannotFollowReplacementInstruments(GameTestHelper h) {
        var l=h.getLevel();
        var pos=h.absolutePos(new BlockPos(4,3,4));
        var analyzer=com.nucleolab.sample.SampleContent.ANALYZER.get();
        l.setBlockAndUpdate(pos,analyzer.defaultBlockState());
        var display=new Telemetry.Display();
        var empty=net.minecraft.network.chat.Component.empty();
        var card=new Telemetry.Card(pos,0,READ,analyzer.getName(),empty,empty,empty);
        int start=Integer.MAX_VALUE-1;
        display.receive(l,start,card);
        h.assertTrue(display.at(l,pos,start+15)==card && display.at(l,pos,start+16)==null
                && display.at(l,pos.east(),start)==null,"Wrong telemetry lifetime or coordinate");
        display.receive(l,24,card);
        l.setBlockAndUpdate(pos,Blocks.POLISHED_ANDESITE.defaultBlockState());
        h.assertTrue(display.at(l,pos,25)==null,"A demolished instrument still labels the stone");
        display.receive(l,26,card);
        h.assertTrue(display.current(26)==null,"A late packet re-identified a different block");
        l.setBlockAndUpdate(pos,analyzer.defaultBlockState());
        display.receive(l,27,card);
        h.assertTrue(display.at(l,pos,28)==card,"Fresh instrument reading lost");
        l.removeBlock(pos,false);
        l.setBlockAndUpdate(pos,analyzer.defaultBlockState());
        h.assertTrue(display.at(l,pos,29)==null,"Another owner's replacement inherited an old reading");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void lineOfSightIsAuthoritativeAndPrivateReadingsAreRedacted(GameTestHelper h){
        var level=h.getLevel();
        var core=PoolFixture.standard(h);
        var pos=core.getBlockPos();
        try(var owner=new LabTestPlayer(level);var guest=new LabTestPlayer(level)){
            point(owner,pos);point(guest,pos);
            guest.setPos(pos.north(3).getBottomCenter().add(0,.4,0));
            guest.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES,pos.getCenter());
            Access.placed(core,owner);
            cycle(h,owner,pos);
            var live=Telemetry.read(guest);
            h.assertTrue(live!=null && live.pos().equals(pos) && live.right()==READ
                    && live.first().getString().contains("MW"),"No visitor telemetry");
            var buf=new RegistryFriendlyByteBuf(Unpooled.buffer(),level.registryAccess());
            try{
                Telemetry.Card.CODEC.encode(buf,live);
                var received=Telemetry.Card.CODEC.decode(buf);
                h.assertTrue(received.equals(live) && !buf.isReadable(),"Card stream changed");
            }finally{buf.release();}
            cycle(h,owner,pos);
            var hidden=Telemetry.read(guest);
            h.assertTrue(hidden!=null && hidden.right()==HIDDEN && !hidden.first().getString().contains("MW")
                    && hidden.second().getString().isEmpty(),"Private telemetry disclosure");
            cycle(h,owner,pos);
            level.setBlockAndUpdate(pos.north().above(),Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.north(),Blocks.STONE.defaultBlockState());
            h.assertTrue(Telemetry.read(guest)==null,"Probe read through a wall");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void poolRemoteRightsAndMembershipRevocation(GameTestHelper h){
        var l=h.getLevel();
        var reactor=PoolFixture.standard(h);
        var p=reactor.getBlockPos();
        var floor=h.absolutePos(PoolFixture.WATER.below(2));
        try(var owner=new LabTestPlayer(l);var visitor=new LabTestPlayer(l)){
            point(owner,p);point(visitor,p);
            Access.placed(reactor,owner);
            h.assertTrue(Access.right(visitor,p)==WRITE,"Public defaults changed");
            cycle(h,visitor,p);
            h.assertTrue(Access.right(visitor,p)==WRITE,"A stranger claimed someone else's panel");
            cycle(h,owner,p);
            h.assertTrue(Access.right(visitor,p)==READ && Access.right(owner,p)==WRITE,"Visitor policy");
            h.assertTrue(use(visitor,p) && visitor.containerMenu instanceof PoolReactorMenu && visitor.containerMenu.stillValid(visitor),"Read-only reactor view");
            var action=new ReactorControlActionPayload(p,visitor.containerMenu.containerId,ReactorControlActionPayload.Action.SCRAM);
            for(var button:ReactorControlActionPayload.Action.values())
                h.assertTrue(!new ReactorControlActionPayload(p,visitor.containerMenu.containerId,button).apply(visitor),"Visitor wrote "+button);
            h.assertTrue(denied(visitor,p) && denied(visitor,floor),"Broke reactor or floor");
            var op=new FakePlayer(l,new GameProfile(UUID.randomUUID(),"LabAdmin")){
                @Override protected int getPermissionLevel(){return 2;}
            };
            h.assertTrue(Access.right(op,p)==WRITE && !denied(op,floor),"Operator override denied");
            var data=ResearchData.get(l);
            var team=data.roster;
            var a=owner.getUUID();var b=visitor.getUUID();var name="Ion"+Integer.toUnsignedString(p.hashCode());
            team.create(a,"Alpha",name);team.invite(a,b);team.accept(b,"Beta",name);
            var copy=ResearchData.load(data.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
            h.assertTrue(copy.roster.together(a,b),"Membership lost on reload");
            h.assertTrue(action.apply(visitor) && reactor.state().scramActive() && !denied(visitor,floor),"Team authority");
            team.manage(a,b,false);
            h.assertTrue(!action.apply(visitor),"Revoked member wrote through existing menu");
            cycle(h,owner,p);
            h.assertTrue(Access.right(visitor,p)==HIDDEN && !visitor.containerMenu.stillValid(visitor),"Private panel remained readable");
            cycle(h,owner,p);
            h.assertTrue(!denied(visitor,floor),"Cleared interlock stayed locked");
            team.leave(a);data.setDirty();
        }
        h.succeed();
    }
    @GameTest(template="lab")
    public static void signalCabinetsInheritReactorWriteDenial(GameTestHelper h){
        var l=h.getLevel();
        var reactor=PoolFixture.standard(h);
        var p=reactor.getBlockPos();
        var rpsPos=p.north(3);
        var roomPos=p.north(4);
        l.setBlockAndUpdate(rpsPos,com.nucleolab.ic.IcContent.RPS_VOTING_CABINET.get().defaultBlockState());
        l.setBlockAndUpdate(roomPos,com.nucleolab.ic.IcContent.CONTROL_ROOM_CONSOLE.get().defaultBlockState());
        var rps=(com.nucleolab.ic.RpsVotingCabinetBlockEntity)l.getBlockEntity(rpsPos);
        var room=(com.nucleolab.ic.ControlRoomConsoleBlockEntity)l.getBlockEntity(roomPos);
        try(var owner=new LabTestPlayer(l);var visitor=new LabTestPlayer(l)){
            Access.placed(reactor,owner);Access.placed(rps,owner);Access.placed(room,owner);
            point(owner,p);
            h.assertTrue(rps.bindIcSource(p,"reactor") && room.bindIcSource(p,"reactor"),"Signal links");
            var stale=visitor.inspect(room);
            cycle(h,owner,p);
            h.assertTrue(stale.stillValid(visitor) && !stale.clickMenuButton(visitor,0),"Stale SCADA issued SCRAM");
            var vote=visitor.inspect(rps);
            h.assertTrue(Access.right(visitor,rpsPos)==READ && !vote.clickMenuButton(visitor,0)
                    && !vote.clickMenuButton(visitor,1) && !reactor.state().scramActive(),"Injected RPS trips");
            h.assertTrue(owner.inspect(room).clickMenuButton(owner,0) && reactor.state().scramActive(),
                    "Owner emergency control blocked");
            point(owner,p);cycle(h,owner,p);
            h.assertTrue(!vote.stillValid(visitor),"Private telemetry leaked via RPS");
            cycle(h,owner,p);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void cabinetLockAlsoCoversItsDrawer(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(7,2,7));
        l.setBlockAndUpdate(p,Grid.HUB.get().defaultBlockState().setValue(GridBlock.FACE,Direction.NORTH));
        var slot=p.west();
        l.setBlockAndUpdate(slot,Grid.RACK.get().defaultBlockState().setValue(GridBlock.FACE,Direction.NORTH));
        var rack=(Frame)l.getBlockEntity(slot);
        var pack=Grid.PACK.toStack();Pack.set(pack,800);
        rack.insert(pack);
        try(var owner=new LabTestPlayer(l);var visitor=new LabTestPlayer(l)){
            point(owner,p);point(visitor,p);
            Access.placed(l.getBlockEntity(p),owner);
            cycle(h,owner,p);
            h.assertTrue(use(visitor,p) && visitor.containerMenu instanceof GridMenu menu && menu.stored()==800 && menu.readOnly(),"No grid telemetry or read-only indicator");
            rack.use(visitor,ItemStack.EMPTY,true);
            rack.use(visitor,Grid.PACK.toStack(),false);
            h.assertTrue(rack.count()==1 && rack.stored()==800 && denied(visitor,slot),"Drawer insert/extraction");
            for(int i=0;i<=9;i++)h.assertTrue(!visitor.containerMenu.clickMenuButton(visitor,i),"Visitor changed grid "+i);
            h.assertTrue(((GridMenu)visitor.containerMenu).v(6)==0,"Isolator moved");
            rack.use(owner,ItemStack.EMPTY,true);
            h.assertTrue(rack.count()==0,"Owner cannot recover drawer");
            cycle(h,owner,p);cycle(h,owner,p);
        }
        h.succeed();
    }
    @GameTest(template="lab")
    public static void roverMembershipCheckedWhenBoardingAndWhileSeated(GameTestHelper h){
        var l=h.getLevel();var pos=h.absolutePos(new BlockPos(7,2,7));
        for(var at:BlockPos.betweenClosed(pos.offset(-3,-1,-3),pos.offset(3,-1,3)))
            l.setBlock(at,Blocks.STONE.defaultBlockState(),18);
        var car=Rover.place(l,pos.getBottomCenter(),0);
        h.assertTrue(car!=null,"Could not place rover");
        try(var owner=new LabTestPlayer(l);var visitor=new LabTestPlayer(l)){
            point(owner,pos);point(visitor,pos);
            Access.placed(car,owner);
            owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(owner,car),"Keying rover");
            visitor.setShiftKeyDown(true);
            car.interact(visitor,InteractionHand.MAIN_HAND);
            h.assertTrue(!car.isRemoved() && !visitor.startRiding(car),"Unauthorized recovery or boarding");
            visitor.setShiftKeyDown(false);
            var team=ResearchData.get(l).roster;
            var a=owner.getUUID();var b=visitor.getUUID();
            team.create(a,"Alpha","Crew26");team.invite(a,b);team.accept(b,"Beta","Crew26");
            var drive=new DriveInput(car.getId(),1,0,false);
            h.assertTrue(visitor.startRiding(car) && drive.apply(visitor),"Team driving");
            team.manage(a,b,false);
            h.assertTrue(!drive.apply(visitor),"Revoked driver controls");
            car.tick();
            h.assertTrue(!visitor.isPassenger() && car.speed()==0,"Seat survived revocation");
            team.leave(a);
        } finally {car.discard();}
        h.succeed();
    }

    @GameTest(template="lab")
    public static void lockedClassroomRingProtectsItsVacuumAndWindings(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(new BlockPos(6,4,4));
        var front=Direction.NORTH;
        for(int y=0;y<3;y++) for(var part:com.nucleolab.fusion.TokamakStructure.layer(y)) {
            var at=com.nucleolab.fusion.TokamakStructure.at(p,front,part.x(),part.y(),part.z());
            l.setBlockAndUpdate(at,part.block().defaultBlockState());
        }
        var panel=(com.nucleolab.fusion.TokamakControllerBlockEntity)l.getBlockEntity(p);
        front=panel.front();
        try(var owner=new LabTestPlayer(l);var guest=new LabTestPlayer(l)){
            point(owner,p);point(guest,p);
            Access.placed(panel,owner);
            cycle(h,owner,p);
            var coil=com.nucleolab.fusion.TokamakStructure.at(p,front,2,1,2);
            var space=com.nucleolab.fusion.TokamakStructure.at(p,front,2,1,1);
            h.assertTrue(denied(guest,coil) && !denied(owner,coil),"Locked tokamak still allows visitors to break its central coil");
            h.assertTrue(!install(guest,space,Blocks.DIRT),"Visitor filled the protected plasma channel");
            h.assertTrue(!denied(guest,p.below()),"Independent power buffer was claimed");
            cycle(h,owner,p);cycle(h,owner,p);
            h.assertTrue(!denied(guest,coil),"Public coil still locked");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void reactorMenuCannotCommandAfterDeathOrRemoval(GameTestHelper h) {
        var l=h.getLevel();
        var panel=PoolFixture.standard(h);
        var p=panel.getBlockPos();
        try(var user=new LabTestPlayer(l)){
            point(user,p);
            user.containerMenu=new PoolReactorMenu(1,user.getInventory(),p);
            var command=new ReactorControlActionPayload(p,1,ReactorControlActionPayload.Action.SCRAM);
            for(int bad:new int[]{Integer.MIN_VALUE,-1,0,2,Integer.MAX_VALUE})
                h.assertTrue(!new ReactorControlActionPayload(p,bad,command.action()).apply(user),"Wrong menu "+bad);
            user.setPos(p.east(16).getCenter());
            h.assertTrue(!command.apply(user),"Out of reach command");
            point(user,p);
            user.setHealth(0);
            h.assertTrue(!command.apply(user) && !panel.state().scramActive(),"Dead operator could still change a reactor");
            user.setHealth(20);
            h.assertTrue(command.apply(user),"Live operator refused");
            l.removeBlock(p,false);
            h.assertTrue(!command.apply(user),"Stale panel commanded a removed reactor");
        }
        h.succeed();
    }
}
