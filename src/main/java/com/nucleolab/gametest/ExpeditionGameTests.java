package com.nucleolab.gametest;

import com.nucleolab.expedition.*;
import com.nucleolab.grid.Grid;
import com.nucleolab.grid.Pack;
import com.nucleolab.isotope.Isotopes;
import com.nucleolab.isotope.SourceLot;
import com.nucleolab.light.*;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.expedition.*;
import com.nucleolab.physics.radiation.Vec3d;
import com.nucleolab.radiation.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.expedition.Expedition.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class ExpeditionGameTests {
    private static ItemStack drawer(int n) {
        var stack=Grid.PACK.toStack();
        Pack.set(stack,n);
        return stack;
    }
    private static final class Field {
        final GameTestHelper h;
        final ServerLevel l;
        final BlockPos at;
        Field(GameTestHelper h) {
            this.h=h;
            l=h.getLevel();
            at=h.absolutePos(new BlockPos(6,4,6));
        }
        void pad() {
            for (var p:BlockPos.betweenClosed(at.offset(-3,-1,-3),at.offset(3,-1,5)))
                l.setBlock(p,Blocks.STONE.defaultBlockState(),18);
        }
        Rover car(int amount) {
            pad();
            var car=Rover.place(l,at.getBottomCenter(),0);
            h.assertTrue(car!=null,"Level surface rejected");
            if (amount>=0) h.assertTrue(car.install(drawer(amount)),"Drawer refused");
            return car;
        }
        SourceLot fresh(Isotope type) { return SourceLot.create(type,l.getGameTime(),1); }
        Outpost deploy(Direction front) {
            l.setBlockAndUpdate(at,HUB.get().defaultBlockState().setValue(HORIZONTAL_FACING,front));
            return (Outpost)l.getBlockEntity(at);
        }
        void use(LabTestPlayer user,BlockPos pos,ItemStack held) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(pos.north(2).getBottomCenter());
            user.setItemInHand(MAIN_HAND,held);
            user.gameMode.useItemOn(user,l,held,MAIN_HAND,
                    new BlockHitResult(pos.getCenter().add(0,0,-.49),Direction.NORTH,pos,false));
        }
        OutpostMenu open(LabTestPlayer user) {
            use(user,at,ItemStack.EMPTY);
            return (OutpostMenu)user.containerMenu;
        }
        void tick() { l.getBlockState(at).tick(l,at,l.random); }
        List<ItemStack> drops() {
            return l.getEntitiesOfClass(ItemEntity.class,new AABB(at).inflate(2)).stream()
                    .map(ItemEntity::getItem).toList();
        }
        ItemStack complete() {
            var log=new Transect(l.dimension().location(),List.of());
            for (int i=0;i<3;i++) log=log.add(new Transect.Point(new BlockPos(-28123190+13*i,-34,12345678),
                    l.getGameTime(),i*.125));
            var card=SLATE.toStack();
            card.set(LINE.get(),log);
            return card;
        }
        void fitRecord(Outpost unit,ItemStack slate) {
            // Load the same recorder ten in-world ticks after saving it.
            var data=unit.saveWithFullMetadata(l.registryAccess());
            data.putLong("lastPowerTick",l.getGameTime()-10);
            unit.loadWithComponents(data,l.registryAccess());
            tick();
            h.assertTrue(unit.active() && unit.insert(slate) && slate.isEmpty(),"Physical slate transfer");
        }
        ItemStack craft(ItemLike expected,ItemLike... parts) {
            var stacks=new ArrayList<ItemStack>();
            for (var item:parts) stacks.add(new ItemStack(item));
            while (stacks.size()%3!=0) stacks.add(ItemStack.EMPTY);
            var input=CraftingInput.of(3,stacks.size()/3,stacks);
            var recipe=l.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,l).orElseThrow();
            var result=recipe.value().assemble(input,l.registryAccess());
            h.assertTrue(result.is(expected.asItem()),"Wrong Survival product "+recipe.id());
            return result;
        }
    }

    @GameTest(template="lab")
    public static void nightShiftCountsAShortVisitBetweenRefreshes(GameTestHelper h) {
        var f=new Field(h);
        var site=f.deploy(Direction.NORTH);
        h.assertTrue(site.insert(drawer(700)),"Insert logging reserve");
        var goal=f.l.getServer().getAdvancements().get(com.nucleolab.NucleoLab.id("expedition/continuity"));
        try (var user=new LabTestPlayer(f.l)) {
            user.tickCount=71;
            for (int t : new int[]{FieldPower.RUN-1,FieldPower.RUN}) {
                var state=site.saveWithFullMetadata(f.l.registryAccess());
                state.putLong("served",t);
                state.putLong("continuous",t);
                state.putBoolean("logging",true);
                site.loadWithComponents(state,f.l.registryAccess());
                f.open(user);
                user.closeContainer();
                h.assertTrue(user.getAdvancements().getOrStartProgress(goal).isDone()==(t>=FieldPower.RUN),
                        "Continuity must follow the visit, not the five-tick telemetry phase at "+t);
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void fieldEquipmentCraftsAndOnlyPaperRenewsASlate(GameTestHelper h) {
        var f=new Field(h);
        f.craft(KIT,Items.MINECART,Items.IRON_BARS,Items.IRON_BARS,Items.LEATHER,Items.LEATHER,
                Items.COPPER_INGOT,Grid.BUS,Items.COMPASS,Items.REDSTONE);
        f.craft(HUB,Grid.BUS,Items.IRON_BARS,Items.IRON_INGOT,Items.COMPARATOR,
                Items.COPPER_INGOT,Items.CLOCK,Items.REDSTONE,Items.GLASS_PANE);
        var item=f.craft(SLATE,Items.BOOK,Items.COPPER_INGOT,Items.REDSTONE,Items.GLASS_PANE,RadiationContent.GEIGER);
        h.assertTrue(Transect.read(item)==null,"New slate contains observations");
        var record=f.complete();
        var input=CraftingInput.of(2,1,List.of(record,new ItemStack(Items.PAPER)));
        var recipe=f.l.getRecipeManager().getRecipeFor(RecipeType.CRAFTING,input,f.l).orElseThrow();
        var clean=recipe.value().assemble(input,f.l.registryAccess());
        h.assertTrue(clean.is(SLATE.get()) && clean.getCount()==1 && Transect.read(clean)==null
                && Transect.read(record).full(),"Craft preview lost the source record or copied it");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void fourHeadingsReserveDistinctPartsAndRequireWheelSupport(GameTestHelper h) {
        var f=new Field(h);
        f.pad();
        for (var d:Direction.Plane.HORIZONTAL) {
            var right=d.getClockWise();
            var wheel=f.at.relative(d).relative(right);
            f.l.removeBlock(wheel.below(),false);
            h.assertTrue(Rover.place(f.l,f.at.getBottomCenter(),d.toYRot())==null,"Floating wheel "+d);
            f.l.setBlockAndUpdate(wheel.below(),Blocks.STONE.defaultBlockState());
            var mast=f.at.relative(d.getOpposite()).relative(right).above();
            f.l.setBlockAndUpdate(mast,Blocks.GLASS.defaultBlockState());
            h.assertTrue(Rover.place(f.l,f.at.getBottomCenter(),d.toYRot())==null,"Mast hits block "+d);
            f.l.removeBlock(mast,false);
            var car=Rover.place(f.l,f.at.getBottomCenter(),d.toYRot());
            h.assertTrue(car!=null && car.getParts().length>=8,"Missing vehicle parts");
            var ids=new HashSet<Integer>();
            for (var part:car.getParts()) {
                h.assertTrue(ids.add(part.getId()) && part.getId()!=car.getId()
                        && f.l.getEntityOrPart(part.getId())==part,"Duplicate or untracked part");
                h.assertTrue(part.isPickable() && part.blocksBuilding && part.getPickResult().is(KIT.get()),"Ghost geometry");
            }
            h.assertTrue(car.getParts()[7].getBoundingBox().intersects(new AABB(mast)),"Dish failed to rotate");
            h.assertTrue(Rover.place(f.l,f.at.getBottomCenter(),d.toYRot())==null,"A second chassis overlapped");
            car.discard();
            for (var part:car.getParts()) h.assertTrue(!part.isPickable()
                    && f.l.getEntityOrPart(part.getId())==null,"Ghost vehicle after removal");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void overheadServiceClearanceTracksFinsAndMovingParts(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(-1);
        var top=f.at.north().above();
        f.l.setBlockAndUpdate(top,Blocks.IRON_BLOCK.defaultBlockState());
        var cell=Isotopes.cell(f.fresh(Isotope.PLUTONIUM));
        h.assertTrue(!car.install(cell) && cell.getCount()==1,"Fins inserted inside a roof");
        f.l.removeBlock(top,false);
        h.assertTrue(car.install(cell) && cell.isEmpty(),"Fins refused in free air");
        h.assertTrue(Arrays.stream(car.getParts()).anyMatch(p->p.getBoundingBox().intersects(new AABB(top))),
                "Raised fin has no hit target");
        car.setYRot(90);
        h.assertTrue(Arrays.stream(car.getParts()).anyMatch(p->p.getBoundingBox().intersects(new AABB(f.at.east().above()))),
                "Turn left parts behind");
        car.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void driverPassengerAndTakeoverCannotReplayThrottle(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(2000);
        try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l);var c=new LabTestPlayer(f.l)) {
            h.assertTrue(a.startRiding(car) && b.startRiding(car) && !c.startRiding(car),"Seat count");
            int id=car.getId();
            var throttle=new DriveInput(id,1,0,false);
            h.assertFalse(throttle.apply(b) || throttle.apply(c) || new DriveInput(id+1,1,0,false).apply(a)
                    || new DriveInput(id,2,0,false).apply(a) || new DriveInput(id,1,-2,false).apply(a),"Control bypass");
            h.assertTrue(throttle.apply(a),"Driver denied");
            car.tick();
            h.assertTrue(car.speed()>0 && car.charge()<2000,"Motor idle");
            a.stopRiding();
            int before=car.charge();
            car.tick();
            h.assertTrue(car.getFirstPassenger()==b && car.speed()==0 && before==car.charge()
                    && !throttle.apply(a),"Input carried across seat change");
            h.assertTrue(throttle.apply(b),"Next driver denied");
            b.stopRiding();
            h.assertTrue(!a.getBoundingBox().intersects(b.getBoundingBox()),"Dismounted onto another player");
        }
        car.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void wheelsSteerAroundTheirAxlesAndRecentreOnDismount(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(2000);
        try (var driver=new LabTestPlayer(f.l)) {
            var parts=car.getParts();
            var straight=parts[2].getBoundingBox();
            h.assertTrue(driver.startRiding(car) && new DriveInput(car.getId(),1,1,false).apply(driver),"Turn");
            car.tick();
            var front=parts[2].getBoundingBox();
            var rear=parts[4].getBoundingBox();
            h.assertTrue(car.steering()==1 && front.getXsize()>straight.getXsize()+.15
                    && rear.getXsize()>straight.getXsize()+.15 && front.getXsize()>rear.getXsize(),
                    "Picking did not follow counter-steered tyres");
            var centres=front.getCenter().subtract(rear.getCenter());
            h.assertTrue(Math.abs(centres.length()-Traverse.WHEELBASE)<.0001,"Wheel centres moved off axles");
            driver.stopRiding();
            h.assertTrue(car.steering()==0 && parts[2].getBoundingBox().getXsize()<straight.getXsize()+.01,
                    "Suspension still turned after exit");
        }
        car.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void steeringWhilePullingAwayFromFlushWallsRestoresBothAxles(GameTestHelper h) {
        var f=new Field(h);
        f.pad();
        for (var face:Direction.Plane.HORIZONTAL) for (int end:new int[]{1,-1}) for (int turn:new int[]{1,-1}) {
            var contact=end>0?face:face.getOpposite();
            var wall=f.at.relative(contact,3);
            var side=contact.getClockWise();
            for (int x=-2;x<=2;x++) for (int y=0;y<=2;y++)
                f.l.setBlock(wall.relative(side,x).above(y),Blocks.GLASS.defaultBlockState(),18);
            var car=Rover.place(f.l,f.at.getBottomCenter(),face.toYRot());
            String label=face+" end="+end+" turn="+turn;
            h.assertTrue(car!=null&&car.install(drawer(2000)),label);
            try (var driver=new LabTestPlayer(f.l);var observer=new LabTestPlayer(f.l)) {
                h.assertTrue(driver.startRiding(car)&&observer.startRiding(car),"Board "+label);
                for (int i=0;i<22;i++) {
                    h.assertTrue(new DriveInput(car.getId(),end,0,false).apply(driver),"Approach "+label);
                    car.tick();
                }
                var parked=car.position();
                int energy=car.charge();
                double expected=2.5-(end>0?1.568:Traverse.WHEELBASE/2+Traverse.WHEEL/2);
                h.assertTrue(car.stationary()&&car.status()==Rover.Status.OBSTACLE
                        && Math.abs(parked.distanceTo(f.at.getBottomCenter())-expected)<.001,"Bumper "+label);
                for (int i=0;i<10;i++) {
                    h.assertTrue(new DriveInput(car.getId(),-end,turn,false).apply(driver),"Escape "+label);
                    car.tick();
                    h.assertTrue(car.speed()*end<0,"Stuck at "+i+" "+label);
                    for (var part:car.getParts())
                        h.assertTrue(!f.l.getBlockCollisions(car,part.getBoundingBox().deflate(1e-5)).iterator().hasNext(),
                                "Tyre through wall "+label);
                    if (i==0) h.assertTrue(car.steering()==0&&car.charge()==energy-
                            Traverse.command(0,-end,0,false,2,energy).energy(),"False steering cost "+label);
                }
                float delta=net.minecraft.util.Mth.wrapDegrees(car.getYRot()-face.toYRot());
                h.assertTrue(car.steering()==turn&&delta*end*turn>5&&car.position().distanceTo(parked)>.60,
                        "Did not steer after clearing wall "+label);
                driver.stopRiding();observer.stopRiding();
            }
            car.discard();
            for (int x=-2;x<=2;x++) for (int y=0;y<=2;y++)
                f.l.setBlock(wall.relative(side,x).above(y),Blocks.AIR.defaultBlockState(),18);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void twoOncomingRoversStopAtTheBumpersAndCanBackOut(GameTestHelper h) {
        var f=new Field(h);
        f.pad();
        var first=Rover.place(f.l,f.at.north().getBottomCenter(),0);
        var second=Rover.place(f.l,f.at.south(3).getBottomCenter(),180);
        h.assertTrue(first!=null && second!=null && first.install(drawer(2000)) && second.install(drawer(2000)),
                "Both cars on road");
        try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l)) {
            h.assertTrue(a.startRiding(first) && b.startRiding(second),"Seats");
            int stop=0;
            for (int i=0;i<29;i++) {
                int direction=i<20?1:-1;
                h.assertTrue(new DriveInput(first.getId(),direction,0,false).apply(a)
                        && new DriveInput(second.getId(),direction,0,false).apply(b),"Opposing inputs");
                first.tick();
                second.tick();
                var nose=first.getParts()[0].getBoundingBox();
                var opposite=second.getParts()[0].getBoundingBox();
                h.assertTrue(!nose.deflate(1e-5).intersects(opposite),"Noses crossed");
                if (i==14) stop=first.charge()+second.charge();
                if (i==19) h.assertTrue(first.stationary() && second.stationary() && opposite.minZ-nose.maxZ<.001
                        && stop<4000 && stop==first.charge()+second.charge(),"Stalled car drew current or stopped early");
            }
            h.assertTrue(first.speed()<0 && second.speed()<0 && second.getZ()-first.getZ()>4,"Cannot reverse");
            a.stopRiding();
            b.stopRiding();
        }
        first.discard();
        second.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void survivalPlacementCannotBuryAnyOfTheFourWheels(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(0);
        try (var person=new LabTestPlayer(f.l)) {
            person.setGameMode(GameType.SURVIVAL);
            var item=new ItemStack(Items.COBBLESTONE,4);
            person.setItemInHand(MAIN_HAND,item);
            for (int x:new int[]{-1,1}) for (int z:new int[]{-1,1}) {
                var block=f.at.offset(x,-1,z);
                person.setPos(block.offset(x,1,0).getBottomCenter());
                var hit=new BlockHitResult(block.getCenter().add(0,.5,0),Direction.UP,block,false);
                h.assertTrue(person.canInteractWithBlock(block,0),"Nearby wheel");
                person.gameMode.useItemOn(person,f.l,item,MAIN_HAND,hit);
                h.assertTrue(f.l.isEmptyBlock(block.above()) && item.getCount()==4,"Built through wheel "+block);
            }
            car.discard();
            var control=f.at.below().east(2);
            person.setPos(f.at.getBottomCenter());
            person.gameMode.useItemOn(person,f.l,item,MAIN_HAND,
                    new BlockHitResult(control.getCenter().add(0,.5,0),Direction.UP,control,false));
            h.assertTrue(item.getCount()==3 && f.l.getBlockState(control.above()).is(Blocks.COBBLESTONE),
                    "Control placement on the same pad");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void sharedRidersLogOutClearOfTheCarWhileSoloMountsSaveNormally(GameTestHelper h) {
        var f=new Field(h);
        for (boolean pilot:List.of(true,false)) {
            var car=f.car(1500);
            try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l)) {
                h.assertTrue(a.startRiding(car)&&b.startRiding(car),"Boarding before logout");
                h.assertTrue(new DriveInput(car.getId(),1,0,false).apply(a),"Drive before logout");
                car.tick();car.positionRider(a);car.positionRider(b);
                var leaving=pilot?a:b;
                var staying=pilot?b:a;
                h.assertTrue(car.getBoundingBox().intersects(leaving.getBoundingBox()),"Test did not start on seat");
                var held=drawer(1536);leaving.setItemInHand(MAIN_HAND,held);
                net.neoforged.neoforge.event.EventHooks.firePlayerLoggedOut(leaving);
                h.assertTrue(!leaving.isPassenger()&&car.getFirstPassenger()==staying&&car.getPassengers().size()==1
                        && !car.getBoundingBox().intersects(leaving.getBoundingBox())
                        && !staying.getBoundingBox().intersects(leaving.getBoundingBox())
                        && f.l.noCollision(leaving,leaving.getBoundingBox())
                        && !f.l.noCollision(leaving,leaving.getBoundingBox().move(0,-.01,0)),"Unsafe logout");
                for (var part:car.getParts()) h.assertTrue(!part.getBoundingBox().intersects(leaving.getBoundingBox()),
                        "Logged out inside a wheel");
                var saved=leaving.saveWithoutId(new CompoundTag());
                var loc=saved.getList("Pos",net.minecraft.nbt.Tag.TAG_DOUBLE);
                h.assertTrue(!saved.contains("RootVehicle")&&loc.size()==3&&leaving.position().distanceToSqr(
                        new Vec3(loc.getDouble(0),loc.getDouble(1),loc.getDouble(2)))<1e-9
                        && Pack.charge(leaving.getMainHandItem())==1536,"Logout position or inventory");
                if (pilot) h.assertTrue(car.stationary(),"Driver's throttle survived a disconnect");
                net.neoforged.neoforge.event.EventHooks.firePlayerLoggedOut(staying);
                h.assertTrue(staying.getVehicle()==car&&staying.saveWithoutId(new CompoundTag()).contains("RootVehicle"),
                        "Lone rider lost the vanilla root vehicle");
                staying.stopRiding();
            }
            car.discard();
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void lowGarageExitsLeaveBothSeatsClearOfWallsAndChassis(GameTestHelper h) {
        var f=new Field(h);
        for (var facing:Direction.Plane.HORIZONTAL) {
            for (boolean closed:List.of(false,true)) {
                for (int x=-3;x<=3;x++) for (int z=-3;z<=3;z++) for (int y=-1;y<=2;y++) {
                    var pos=f.at.relative(facing.getClockWise(),x).relative(facing,z).above(y);
                    boolean wall=Math.abs(x)==2 || Math.abs(z)==3 || (y==1 && (z==2 || (closed && z==-2)));
                    f.l.setBlock(pos,(wall || y==-1 || y==2 ? Blocks.STONE : Blocks.AIR).defaultBlockState(),18);
                }
                var car=Rover.place(f.l,f.at.getBottomCenter(),facing.toYRot());
                h.assertTrue(car!=null,"Garage refused "+facing);
                try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l)) {
                    h.assertTrue(a.startRiding(car)&&b.startRiding(car),"Garage boarding");
                    car.positionRider(a);car.positionRider(b);
                    net.neoforged.neoforge.event.EventHooks.firePlayerLoggedOut(a);
                    b.stopRiding();
                    for (var p:List.of(a,b)) {
                        var box=p.getBoundingBox();
                        h.assertTrue(!p.isPassenger() && Math.abs(p.getY()-f.at.getY())<1e-6
                                && f.l.noCollision(p,box) && !f.l.noCollision(p,box.move(0,-.01,0))
                                && !box.intersects(car.getBoundingBox()),"Unsafe garage exit "+facing+" "+p.position());
                        for (var part:car.getParts()) h.assertTrue(!box.intersects(part.getBoundingBox()),
                                "Garage exit intersects part "+part.getId());
                    }
                    h.assertTrue(!a.getBoundingBox().intersects(b.getBoundingBox()),"Shared garage landing");
                }
                car.discard();
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void staleCommandBrakesEvenWithChargeRemaining(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(2000);
        var driver=new LabTestPlayer(f.l);
        h.assertTrue(driver.startRiding(car) && new DriveInput(car.getId(),1,0,false).apply(driver),"Start drive");
        h.runAfterDelay(21,()->{
            try (driver) {
                h.assertTrue(car.charge()>0 && car.charge()<2000 && car.distance()>.1 && car.distance()<2
                        && car.stationary() && car.status()==Rover.Status.BRAKE,"Missed control expiry");
                driver.stopRiding();
                car.discard();
            }
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void lowCeilingRejectsTheStepAndHoldingThrottleDoesNotDrain(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(4500);
        for (int x=-2;x<=2;x++) {
            f.l.setBlockAndUpdate(f.at.offset(x,0,3),Blocks.STONE.defaultBlockState());
            for (int z=-1;z<=4;z++)
                f.l.setBlockAndUpdate(f.at.offset(x,2,z),Blocks.GLASS.defaultBlockState());
        }
        try (var driver=new LabTestPlayer(f.l)) {
            h.assertTrue(driver.startRiding(car),"Driver cannot sit under a two-block ceiling");
            var throttle=new DriveInput(car.getId(),1,0,false);
            for (int i=0;i<30;i++) {
                h.assertTrue(throttle.apply(driver),"Control");
                car.tick();
            }
            var last=car.position();
            int stored=car.charge();
            for (int i=0;i<20;i++) car.tick();
            h.assertTrue(car.status()==Rover.Status.OBSTACLE && last.equals(car.position())
                    && stored==car.charge() && car.getY()==f.at.getY(),"Ceiling bypass, wall jitter or stalled drain");
            for (int x=-2;x<=2;x++) for (int z=-1;z<=4;z++) f.l.removeBlock(f.at.offset(x,2,z),false);
            car.tick();
            h.assertTrue(car.getY()==f.at.getY()+1 && car.charge()<=stored-Traverse.CLIMB,"Clear climb blocked");
            driver.stopRiding();
        }
        car.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void physicalDrawerAndSealedLotStayUniqueFromWheelToRecovery(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(-1);
        try (var user=new LabTestPlayer(f.l)) {
            user.setGameMode(GameType.SURVIVAL);
            user.setPos(f.at.east(2).getBottomCenter());
            var wheel=car.getParts()[2];
            var lot=f.fresh(Isotope.CARBON);
            user.setItemInHand(MAIN_HAND,Isotopes.cell(lot));
            user.interactOn(wheel,MAIN_HAND);
            h.assertTrue(user.getMainHandItem().isEmpty() && car.module()==2,"Part did not route cell insertion");
            user.setItemInHand(MAIN_HAND,drawer(14033));
            user.interactOn(wheel,MAIN_HAND);
            var other=drawer(205);
            user.setItemInHand(MAIN_HAND,other);
            user.interactOn(wheel,MAIN_HAND);
            h.assertTrue(Pack.charge(other)==205 && car.charge()==14033,"Second drawer overwrote first");
            user.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
            user.setShiftKeyDown(true);
            for (int i=0;i<3;i++) {
                user.interactOn(wheel,MAIN_HAND);
                if (!user.getMainHandItem().isEmpty())
                    user.getInventory().setItem(10+i,user.getInventory().removeItemNoUpdate(0));
            }
            var stacks=user.getInventory().items.stream().filter(s->!s.isEmpty()).toList();
            h.assertTrue(car.isRemoved() && stacks.size()==3 && stacks.stream().anyMatch(s->s.is(KIT.get()))
                    && stacks.stream().anyMatch(s->lot.equals(SourceLot.read(s)))
                    && stacks.stream().anyMatch(s->Pack.charge(s)==14033),"Recovery duplicated or reset contents");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void destructionThroughTwoPartsDropsOnlyOneKitAndOneOfEachCell(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(12345);
        var lot=f.fresh(Isotope.AMERICIUM);
        h.assertTrue(car.install(Isotopes.cell(lot)),"Cell missing");
        var parts=car.getParts();
        parts[2].hurt(f.l.damageSources().generic(),6);
        parts[3].hurt(f.l.damageSources().generic(),6);
        car.kill();
        var drops=f.drops();
        h.assertTrue(car.isRemoved() && drops.size()==3 && drops.stream().allMatch(s->s.getCount()==1)
                && drops.stream().anyMatch(s->Pack.charge(s)==12345)
                && drops.stream().anyMatch(s->lot.equals(SourceLot.read(s)))
                && drops.stream().anyMatch(s->s.is(KIT.get())),"Lost or copied vehicle contents");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void readingsCostOnceOnlyAtDistinctParkedSameWorldSites(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(96);
        try (var user=new LabTestPlayer(f.l)) {
            var card=SLATE.toStack();
            user.setItemInHand(MAIN_HAND,card);
            card.use(f.l,user,MAIN_HAND);
            h.assertTrue(Transect.read(card)==null && user.startRiding(car),"Reading taken on foot");
            card.use(f.l,user,MAIN_HAND);
            card.use(f.l,user,MAIN_HAND);
            var first=Transect.read(card);
            h.assertTrue(first!=null && first.points().size()==1 && car.charge()==72,"Repeat billed twice");
            var far=new Transect(Level.NETHER.location(),List.of());
            card.set(LINE.get(),far);
            card.use(f.l,user,MAIN_HAND);
            h.assertTrue(Transect.read(card).equals(far) && car.charge()==72,"Dimension mismatch");
            card.remove(LINE.get());
            h.assertTrue(new DriveInput(car.getId(),1,0,false).apply(user),"Throttle");
            car.tick();
            int moving=car.charge();
            card.use(f.l,user,MAIN_HAND);
            h.assertTrue(car.speed()>0 && car.charge()==moving && Transect.read(card)==null,"Read at speed");
            user.stopRiding();
        }
        car.discard();
        h.succeed();
    }

    @GameTest(template="lab")
    public static void surveyTracksMobileSourceAndLosesItOnRemoval(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(100);
        var lot=f.fresh(Isotope.STRONTIUM);
        h.assertTrue(car.install(Isotopes.cell(lot)),"Mobile source missing");
        var probe=RadiationField.center(f.at);
        var atTail=car.emission().orElseThrow().position();
        h.assertTrue(RadiationField.sources(f.l,atTail,1).contains(car.emission().orElseThrow()),"Tail not registered");
        car.setYRot(180);
        var after=car.emission().orElseThrow();
        h.assertTrue(!RadiationField.sources(f.l,atTail,1).contains(after)
                && RadiationField.sources(f.l,probe,2).contains(after),"Old emission persisted after turn");
        try (var user=new LabTestPlayer(f.l)) {
            h.assertTrue(user.startRiding(car),"Seat");
            var card=SLATE.toStack();
            user.setItemInHand(MAIN_HAND,card);
            card.use(f.l,user,MAIN_HAND);
            var actual=Transect.read(card).points().getFirst().rate();
            double expected=RadiationField.at(f.l,new Vec3d(car.getX(),car.getY()+1.5,car.getZ())).total();
            h.assertTrue(actual>0 && Math.abs(expected-actual)<1e-9,"Slate bypassed the field kernel");
            user.stopRiding();
        }
        car.discard();
        h.assertTrue(!RadiationField.sources(f.l,probe,2).contains(after),"Ghost radiation");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void unloadedVehicleCatchesUpOnceAndNeverRestoresThrottle(GameTestHelper h) {
        var f=new Field(h);
        var car=f.car(446);
        var lot=f.fresh(Isotope.PLUTONIUM);
        h.assertTrue(car.install(Isotopes.cell(lot)),"Cell");
        try (var driver=new LabTestPlayer(f.l)) {
            h.assertTrue(driver.startRiding(car) && new DriveInput(car.getId(),1,0,false).apply(driver),"Start");
            car.tick();
            driver.stopRiding();
        }
        var data=car.saveWithoutId(new CompoundTag());
        int charge=car.charge();
        double trip=car.distance();
        car.discard();
        h.runAfterDelay(36,()->{
            var restored=ROVER.get().create(f.l);
            restored.load(data);
            long elapsed=f.l.getGameTime()-lot.epoch();
            int expected=FieldPower.advance(lot.isotope(),1,charge,true,false,elapsed).whole();
            restored.tickCount=1;
            restored.tickCount=1;
            for (int i=0;i<12;i++) restored.tick();
            h.assertTrue(restored.charge()==expected && expected>charge && restored.speed()==0
                    && restored.distance()==trip && restored.getPassengers().isEmpty(),"Charge catch-up or replay");
            h.assertTrue(SourceLot.read(ItemStack.parseOptional(f.l.registryAccess(),
                    restored.saveWithoutId(new CompoundTag()).getCompound("module"))).equals(lot),"Lot age reset");
            restored.discard();
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void outpostPortsShareARateAndTheRecorderKeepsItsReserve(GameTestHelper h) {
        var f=new Field(h);
        for (var face:Direction.Plane.HORIZONTAL) {
            var unit=f.deploy(face);
            h.assertTrue(unit.insert(drawer(6070)),"Drawer install");
            for (var d:Direction.values()) {
                var port=f.l.getCapability(Capabilities.EnergyStorage.BLOCK,f.at,d);
                h.assertTrue((port!=null)==(d==Direction.DOWN || d==face.getOpposite()),"Orientation "+face+" on "+d);
                h.assertTrue(f.l.getCapability(Capabilities.ItemHandler.BLOCK,f.at,d)==null,"External item access");
            }
            var rear=unit.supply(face.getOpposite());
            var bottom=unit.supply(Direction.DOWN);
            h.assertTrue(!rear.canReceive() && rear.receiveEnergy(10,false)==0 && rear.extractEnergy(75,true)==64
                    && unit.exported()==0 && unit.charge()==6070,"Simulated power spent");
            h.assertTrue(bottom.extractEnergy(25,false)==25 && rear.extractEnergy(100,false)==39
                    && bottom.extractEnergy(1,false)==0 && unit.charge()==6006 && unit.exported()==64,"Per-port rate reset");
            var data=unit.saveWithFullMetadata(f.l.registryAccess());
            unit.loadWithComponents(data,f.l.registryAccess());
            h.assertTrue(rear.extractEnergy(1,false)==0,"Reload duplicated same-tick output");
            f.l.removeBlock(f.at,false);
            h.assertTrue(!bottom.canExtract() && bottom.extractEnergy(1,false)==0,"Removed output still live");
        }
        var unit=f.deploy(Direction.EAST);
        h.assertTrue(unit.insert(drawer(6045)) && unit.supply(Direction.DOWN).extractEnergy(70,false)==45
                && unit.charge()==6000,"Reserve floor");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void duplicateMenuActionsCannotCopyAChargedDrawerOrOverrideAnotherStation(GameTestHelper h) {
        var f=new Field(h);
        var unit=f.deploy(Direction.NORTH);
        h.assertTrue(unit.insert(drawer(14651)),"Drawer");
        try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l)) {
            var first=f.open(a);
            var second=f.open(b);
            h.assertTrue(!first.clickMenuButton(b,4) && !second.clickMenuButton(b,9),"Foreign request");
            h.assertTrue(first.clickMenuButton(a,1) && second.clickMenuButton(b,1)
                    && !unit.supply(Direction.DOWN).canExtract(),"Two pause actions toggled output on");
            h.assertTrue(second.clickMenuButton(b,0) && unit.supply(Direction.DOWN).canExtract(),"Resume");
            b.setPos(f.at.south(30).getCenter());
            h.assertFalse(second.clickMenuButton(b,4),"Remote drawer retrieval");
            b.setPos(f.at.north().getCenter());
            h.assertTrue(first.clickMenuButton(a,4) && !second.clickMenuButton(b,4)
                    && a.getInventory().items.stream().anyMatch(s->Pack.charge(s)==14651)
                    && b.getInventory().items.stream().noneMatch(s->s.is(Grid.PACK.get())),"Drawer duplicated");
            f.l.removeBlock(f.at,false);
            var next=f.deploy(Direction.NORTH);
            h.assertTrue(next.insert(drawer(7400)) && !first.clickMenuButton(a,4) && next.charge()==7400,
                    "Stale menu followed a replacement");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void onlyPoweredStationArchivesAFullSurveyAndRestoresSignedCoordinates(GameTestHelper h) {
        var f=new Field(h);
        var unit=f.deploy(Direction.NORTH);
        var card=f.complete();
        var line=Transect.read(card);
        h.assertTrue(!unit.insert(card) && card.getCount()==1 && unit.insert(drawer(400)),"Archive without power");
        h.runAfterDelay(14,()->{
            h.assertTrue(!unit.insert(SLATE.toStack()),"Accepted empty data");
            f.fitRecord(unit,card);
            var saved=unit.saveWithFullMetadata(f.l.registryAccess());
            unit.loadWithComponents(saved,f.l.registryAccess());
            h.assertTrue(unit.survey().equals(line) && !unit.insert(f.complete()),"Record overwrite");
            try (var a=new LabTestPlayer(f.l);var b=new LabTestPlayer(f.l)) {
                var first=f.open(a);
                var second=f.open(b);
                h.assertTrue(first.v(21)==3 && first.pair(22)==-28123190 && first.v(24)==-34
                        && second.pair(25)==12345678 && first.v(43)==1 && Float.intBitsToFloat(second.pair(41))==.25f,
                        "Coordinate or dose lost in menu split");
                h.assertTrue(second.clickMenuButton(b,6) && !first.clickMenuButton(a,6)
                        && b.getInventory().items.stream().anyMatch(s->line.equals(Transect.read(s))),"Double retrieval");
            }
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void archivedSurveyDrawerAndLotDropOnBreakButNotOnStateChanges(GameTestHelper h) {
        var f=new Field(h);
        var unit=f.deploy(Direction.NORTH);
        var lot=f.fresh(Isotope.AMERICIUM);
        h.assertTrue(unit.insert(Isotopes.cell(lot)) && unit.insert(drawer(512)),"Fit");
        h.runAfterDelay(15,()->{
            var card=f.complete();
            var line=Transect.read(card);
            f.fitRecord(unit,card);
            h.assertTrue(f.drops().isEmpty() && unit.getBlockState().getValue(OCCUPIED)
                    && unit.getBlockState().getValue(LIT),"State change ejected items");
            int before=unit.charge();
            f.l.removeBlock(f.at,false);
            var drops=f.drops();
            h.assertTrue(drops.size()==3 && drops.stream().anyMatch(s->lot.equals(SourceLot.read(s)))
                    && drops.stream().anyMatch(s->Pack.charge(s)==before)
                    && drops.stream().anyMatch(s->line.equals(Transect.read(s))),"Outpost drop identity");
            h.succeed();
        });
    }

    @GameTest(template="lab")
    public static void exactBrownoutStopsTheRunAndRepairDoesNotInventHistory(GameTestHelper h) {
        var f=new Field(h);
        var unit=f.deploy(Direction.SOUTH);
        h.assertTrue(unit.insert(drawer(1)),"Small reserve");
        h.runAfterDelay(66,()->{
            f.tick();
            h.assertTrue(!unit.active() && unit.served()==50 && unit.charge()==0 && unit.uninterrupted()==0,
                    "Partial tick counted or outage missed");
            h.assertTrue(unit.insert(Isotopes.cell(f.fresh(Isotope.NICKEL))),"Repair");
            var now=f.l.getGameTime();
            h.runAfterDelay(22,()->{
                f.tick();
                long duration=f.l.getGameTime()-now;
                h.assertTrue(unit.active() && unit.served()==50+duration && unit.uninterrupted()==duration
                        && unit.exported()==0 && unit.charge()>=2,"Recovered history or free exports");
                h.succeed();
            });
        });
    }

    @GameTest(template="lab")
    public static void everyPowerFamilyChangesTheTerminalOutlineAndSolidVolume(GameTestHelper h) {
        var f=new Field(h);
        for (var front:Direction.Plane.HORIZONTAL) {
            var unit=f.deploy(front);
            try (var user=new LabTestPlayer(f.l)) {
                h.assertTrue(unit.insert(drawer(500)),"Install drawer");
                for (var type:Isotope.values()) {
                    if (type.family==com.nucleolab.physics.apps.SourceModel.Family.TRANSMISSION) continue;
                    h.assertTrue(unit.insert(Isotopes.cell(f.fresh(type))),"Install "+type);
                    var state=f.l.getBlockState(f.at);
                    boolean direct=type.family==com.nucleolab.physics.apps.SourceModel.Family.DIRECT;
                    var axis=f.at.getBottomCenter().relative(front.getOpposite(),1.7/16);
                    for (var solid:List.of(state.getCollisionShape(f.l,f.at),state.getShape(f.l,f.at))) {
                        var hit=solid.clip(axis.add(0,1.1,0),axis,f.at);
                        h.assertTrue(hit!=null && Math.abs(hit.getLocation().y-f.at.getY()-
                                (direct?8.36:15.86)/16)<1e-5,"Generator envelope "+type+" "+front);
                    }
                    var menu=f.open(user);
                    h.assertTrue(menu.v(1)==1 && menu.v(2)==type.ordinal()+1 && menu.clickMenuButton(user,5),
                            "Drawer and generator must be independent");
                    user.closeContainer();
                    var empty=f.l.getBlockState(f.at);
                    h.assertTrue(empty.getShape(f.l,f.at).clip(axis.add(0,1.1,0),axis.add(0,.43,0),f.at)==null,
                            "Ghost module "+front);
                }
                h.assertTrue(f.open(user).clickMenuButton(user,4),"Take drawer");
                user.closeContainer();
            }
            f.l.removeBlock(f.at,false);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void everyGeneratorChargesAMatchedDrawerAndNeverAcceptsBareSources(GameTestHelper h) {
        var f=new Field(h);
        var units=new ArrayList<Outpost>();
        for (var type:Isotope.values()) {
            if (type.family==com.nucleolab.physics.apps.SourceModel.Family.TRANSMISSION) continue;
            var p=f.at.offset(-3+units.size(),0,0);
            f.l.setBlockAndUpdate(p,HUB.get().defaultBlockState());
            var unit=(Outpost)f.l.getBlockEntity(p);
            units.add(unit);
            var batch=f.fresh(type);
            var spare=Isotopes.cell(batch);
            h.assertTrue(!unit.insert(batch.mark(Isotopes.SEALED.toStack()))
                    && unit.insert(Isotopes.cell(batch)) && !unit.insert(spare)
                    && spare.getCount()==1 && unit.insert(drawer(0)),"Module path "+type);
        }
        h.runAfterDelay(42,()->{
            h.assertTrue(units.size()==6,"Six power routes");
            for (var unit:units) h.assertTrue(unit.active() && unit.charge()>0 && unit.exported()==0,"Direct power");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=410)
    public static void resumedFiveLampCircuitHasNoPeriodicBlackouts(GameTestHelper h) {
        var f=new Field(h);
        var site=f.deploy(Direction.NORTH);
        h.assertTrue(site.insert(drawer(18000)),"Station buffer");
        var inlet=f.at.south();
        f.l.setBlockAndUpdate(inlet,Lighting.FEED.get().defaultBlockState());
        var feed=(Feed)f.l.getBlockEntity(inlet);
        var lights=new ArrayList<BlockPos>();
        for (int dx=-2;dx<=2;dx++) {
            var wire=inlet.south().offset(dx,0,0);
            f.l.setBlockAndUpdate(wire,Lighting.WIRE.get().defaultBlockState());
            f.l.setBlockAndUpdate(wire.below(),(dx==1?Lighting.BAY:Lighting.STRIP).get().defaultBlockState());
            lights.add(wire.below());
        }
        for (int i=1;i<=360;i++) {
            int tick=i;
            h.runAfterDelay(i,()->{
                if (tick==108 || tick==205) try (var viewer=new LabTestPlayer(f.l)) {
                    h.assertTrue(f.open(viewer).clickMenuButton(viewer,tick==108?1:0),"Output switch");
                }
                long meter=feed.spent()+feed.input(Direction.NORTH).getEnergyStored();
                h.assertTrue(meter==site.exported(),"Unpaid lighting at "+tick);
                if (tick==202)
                    h.assertTrue(feed.signal()==0 && site.active() && feed.spent()>0,"Output switch leaked");
                if (tick>=42 && tick<108 || tick>=241) {
                    h.assertTrue(feed.demand()==6 && feed.signal()==15 && site.active(),
                            "Partial payment at "+tick+" / "+feed.signal());
                    for (var p:lights) h.assertTrue(f.l.getBlockState(p).getValue(LIT),"Flicker at "+p+" tick "+tick);
                }
                if (tick==360) h.succeed();
            });
        }
    }

    @GameTest(template="lab",timeoutTicks=270)
    public static void stationFeedsARealStripAndAnIsolatedRecorderSurvivesTheCut(GameTestHelper h) {
        var f=new Field(h);
        var unit=f.deploy(Direction.NORTH);
        var pos=f.at.south();
        var lamp=pos.east(2).below();
        f.l.setBlockAndUpdate(pos,Lighting.FEED.get().defaultBlockState());
        f.l.setBlockAndUpdate(pos.east(),Lighting.WIRE.get().defaultBlockState());
        f.l.setBlockAndUpdate(pos.east(2),Lighting.WIRE.get().defaultBlockState());
        f.l.setBlockAndUpdate(lamp,Lighting.STRIP.get().defaultBlockState());
        var feed=(Feed)f.l.getBlockEntity(pos);
        h.assertTrue(unit.insert(drawer(18000)),"Drawer");
        h.runAfterDelay(51,()->{
            h.assertTrue(unit.active() && unit.exported()>0 && feed.spent()>0 && f.l.getBlockState(lamp).getValue(LIT),
                    "Powered outpost, dark room");
            try (var a=new LabTestPlayer(f.l)) {
                h.assertTrue(f.open(a).clickMenuButton(a,1),"Isolate");
            }
            long sent=unit.exported();
            h.runAfterDelay(141,()->{
                h.assertTrue(!f.l.getBlockState(lamp).getValue(LIT) && unit.active() &&
                        unit.exported()==sent && unit.uninterrupted()>180,"Remote draw or local blackout");
                h.succeed();
            });
        });
    }
}
