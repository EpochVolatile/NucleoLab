package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.field.Field;
import com.nucleolab.field.FieldItem;
import com.nucleolab.field.ProcessUnit;
import com.nucleolab.isotope.Isotopes;
import com.nucleolab.isotope.SourceBench;
import com.nucleolab.isotope.SourceLot;
import com.nucleolab.isotope.SourceStation;
import com.nucleolab.physics.apps.SourceModel.Isotope;
import com.nucleolab.physics.apps.SourceModel.Family;
import com.nucleolab.sample.NuclideSampleComponent;
import com.nucleolab.sample.SampleContent;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.isotope.Isotopes.*;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class IsotopeGameTests {
    private static final BlockPos CENTER = new BlockPos(7, 4, 7);

    private static SourceBench place(GameTestHelper h, BlockPos p, SourceStation block) {
        h.setBlock(p,block);
        return h.getBlockEntity(p);
    }

    /** Additional deterministic steps use the real block ticker. Natural ticks
     * and FE delivery are exercised separately in the live workshop test. */
    private static void step(GameTestHelper h, SourceBench b, int ticks) {
        var level = h.getLevel();
        var state = b.getBlockState();
        var tick = state.getTicker(level, TYPE.get());
        h.assertTrue(tick != null, "missing server ticker");
        for (int i=0; i<ticks; i++) tick.tick(level, b.getBlockPos(), state, b);
    }

    private static void supply(SourceBench b, int amount) {
        while (amount > 0) {
            int n = b.energy().receiveEnergy(amount, false);
            if (n <= 0) throw new AssertionError("supply rejected by " + b.getBlockState());
            amount -= n;
        }
    }

    private static ItemStack sample(Isotope isotope) {
        if (isotope == Isotope.NICKEL) return Field.NI63.toStack();
        var input = SampleContent.sample(isotope.id);
        input.set(SampleContent.COMPONENT.get(), NuclideSampleComponent.fresh(isotope.id).identify());
        return input;
    }

    private static void put(GameTestHelper h, SourceBench b, int slot, ItemStack stack) {
        h.assertTrue(b.automation().insertItem(slot,stack,false).isEmpty(), "input " + stack + " into " + b.getBlockState());
    }

    private static void interact(LabTestPlayer player, BlockPos p) {
        player.setPos(Vec3.atBottomCenterOf(p.north(2)));
        var hit = new BlockHitResult(p.getCenter(),Direction.NORTH,p,false);
        player.gameMode.useItemOn(player,player.serverLevel(),player.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
    }

    @GameTest(template="lab")
    public static void eightSourcesSixPowerModulesAndTwoGauges(GameTestHelper h) {
        var assay = place(h, CENTER, ASSAY.get());
        var press = place(h, CENTER.east(2), PRESS.get());
        var gauge = place(h, CENTER.west(2), GAUGE.get());
        var dock = place(h, CENTER.south(2), DOCK.get());
        var ids = new java.util.HashSet<java.util.UUID>();
        int cells = 0;
        for (var isotope : Isotope.values()) {
            put(h,assay,0,sample(isotope));
            put(h,assay,1,JACKET.toStack());
            supply(assay,320);
            step(h,assay,80);
            var pack = assay.automation().extractItem(2,1,false);
            var lot = SourceLot.read(pack);
            h.assertTrue(lot!=null && lot.isotope()==isotope && ids.add(lot.id()), "lot " + isotope);
            h.assertTrue(assay.energy().getEnergyStored()==0 && assay.inventory().getStackInSlot(0).isEmpty()
                    && assay.inventory().getStackInSlot(1).isEmpty(), "unpaid seal");
            if (isotope.family == Family.TRANSMISSION) {
                h.assertTrue(!press.automation().isItemValid(0,pack) && gauge.automation().isItemValid(0,pack)
                        && !dock.automation().isItemValid(0,pack), "incorrect gauge route");
                continue;
            }
            h.assertTrue(!gauge.automation().isItemValid(0,pack), "power source in gauge");
            var converter = isotope.family == Family.DIRECT ? JUNCTION : COUPLE;
            put(h,press,0,pack);
            put(h,press,1,(converter==JUNCTION ? COUPLE : JUNCTION).toStack());
            supply(press,600);
            step(h,press,105);
            h.assertTrue(press.energy().getEnergyStored()==600 && press.inventory().getStackInSlot(2).isEmpty(),
                    "wrong converter used");
            press.inventory().extractItem(1,1,false);
            put(h,press,1,converter.toStack());
            step(h,press,100);
            var cell = press.automation().extractItem(2,1,false);
            h.assertTrue(module(cell) && lot.equals(SourceLot.read(cell)) && press.energy().getEnergyStored()==0,
                    "lost identity " + isotope);
            var saved = cell.save(h.getLevel().registryAccess());
            var restored = ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)saved);
            h.assertTrue(ItemStack.matches(restored, cell), "lot codec " + isotope);
            put(h,dock,0,restored);
            step(h,dock,16);
            int expected = (int) (16*isotope.fe(1));
            int sent=0;
            while (dock.energy().getEnergyStored()>0) sent+=dock.energy().extractEnergy(64,false);
            h.assertTrue(sent==expected && dock.signal()==15, "dock output " + sent + " vs " + expected);
            h.assertTrue(lot.equals(SourceLot.read(dock.inventory().extractItem(0,1,false))),"dock regenerated lot");
            cells++;
        }
        h.assertTrue(ids.size()==8 && cells==6, "missing industrial route");
        h.succeed();
    }

    @GameTest(template="lab")
    public static void unpaidWorkCannotCrossInputsOrPlayers(GameTestHelper h) {
        var b = place(h,CENTER,ASSAY.get());
        var world = h.getLevel();
        var port = world.getCapability(Capabilities.ItemHandler.BLOCK,b.getBlockPos(),Direction.UP);
        h.assertTrue(port!=null && !port.insertItem(2,JACKET.toStack(),false).isEmpty(), "writable outlet");
        var sample = SampleContent.sample("c14");
        put(h,b,0,sample);
        put(h,b,1,JACKET.toStack());
        supply(b,316);
        step(h,b,100);
        h.assertTrue(b.energy().getEnergyStored()==316 && port.extractItem(0,1,false).isEmpty()
                && port.extractItem(1,1,false).isEmpty(), "unidentified or drainable input");
        b.inventory().extractItem(0,1,false);
        put(h,b,0,sample(Isotope.CARBON));
        step(h,b,79);
        h.assertTrue(port.getStackInSlot(2).isEmpty() && b.energy().getEnergyStored()==0, "free final tick");
        b.inventory().extractItem(0,1,false);
        put(h,b,0,Field.NI63.toStack());
        supply(b,320);
        step(h,b,40);
        var registry = world.registryAccess();
        var mid = b.saveWithFullMetadata(registry);
        h.setBlock(CENTER,Blocks.AIR);
        h.assertTrue(port.getStackInSlot(0).isEmpty() && !port.insertItem(0,Field.NI63.toStack(),false).isEmpty(),
                "stale capability");
        var loaded = place(h,CENTER,ASSAY.get());
        loaded.loadWithComponents(mid,registry);
        try (var one=new LabTestPlayer(world);var two=new LabTestPlayer(world)) {
            var first=one.inspect(loaded);
            var second=two.inspect(loaded);
            h.assertTrue(first.value(1)==40 && first.clickMenuButton(one,0)
                    && !second.clickMenuButton(two,0) && !first.clickMenuButton(two,1), "pause replay");
            step(h,loaded,80);
            h.assertTrue(second.value(1)==40 && second.clickMenuButton(two,1), "paused progress");
            step(h,loaded,39);
            h.assertTrue(loaded.inventory().getStackInSlot(2).isEmpty(), "swapped input inherited progress");
            step(h,loaded,1);
            var lot=SourceLot.read(loaded.inventory().getStackInSlot(2));
            h.assertTrue(lot!=null && lot.isotope()==Isotope.NICKEL && loaded.signal()==15, "resume after save");
            supply(loaded,320);
            put(h,loaded,0,sample(Isotope.CARBON));
            put(h,loaded,1,JACKET.toStack());
            step(h,loaded,90);
            h.assertTrue(loaded.energy().getEnergyStored()==320 && lot.equals(SourceLot.read(loaded.inventory().getStackInSlot(2))),
                    "blocked outlet overwritten");
            h.assertTrue(!first.quickMoveStack(one,2).isEmpty() && second.quickMoveStack(two,2).isEmpty()
                    && loaded.signal()==0, "two players collected the same lot");
            two.setPos(loaded.getBlockPos().east(18).getCenter());
            h.assertTrue(!second.clickMenuButton(two,0), "remote pause");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void gaugeNeedsAClearReferenceAndMatchingReceiver(GameTestHelper h) {
        var l=h.getLevel();
        var p=h.absolutePos(CENTER);
        var air=Blocks.AIR.defaultBlockState();
        try(var owner=new LabTestPlayer(l);var guest=new LabTestPlayer(l)) {
            owner.setGameMode(GameType.SURVIVAL);
            for (var d:Direction.Plane.HORIZONTAL) {
                var end=p.relative(d,3);
                var gap=p.relative(d);
                var receiver=RECEIVER.get().defaultBlockState().setValue(SourceStation.FACE,d.getOpposite());
                l.setBlockAndUpdate(p,GAUGE.get().defaultBlockState().setValue(SourceStation.FACE,d));
                var gauge=(SourceBench)l.getBlockEntity(p);
                var first=owner.inspect(gauge);
                var second=guest.inspect(gauge);
                var lot=SourceLot.create(Isotope.COBALT,l.getGameTime(),1);
                put(h,gauge,0,lot.mark(SEALED.toStack()));
                l.setBlockAndUpdate(end,receiver.setValue(SourceStation.FACE,d));
                h.assertTrue(!first.clickMenuButton(owner,2) && gauge.signal()==0,"backwards receiver");
                l.setBlockAndUpdate(end,receiver);
                l.setBlockAndUpdate(gap,Blocks.IRON_BLOCK.defaultBlockState());
                h.assertTrue(!first.clickMenuButton(owner,2) && gauge.signal()==0,"plate used as empty");
                l.setBlockAndUpdate(gap,air);
                h.assertTrue(first.clickMenuButton(owner,2) && second.value(9)==1000 && gauge.signal()==1,"no clear beam");
                var reg=l.registryAccess();
                var tag=gauge.saveWithFullMetadata(reg);
                gauge.loadWithComponents(tag,reg);
                l.setBlockAndUpdate(gap,Blocks.OAK_PLANKS.defaultBlockState());
                var paper=new ItemStack(Items.PAPER,3);
                owner.getInventory().clearContent();
                owner.setItemInHand(InteractionHand.MAIN_HAND,paper);
                interact(owner,p);
                int wood=gauge.signal();
                h.assertTrue(wood>1 && paper.getCount()==2 && second.value(9)<1000,
                        "wood or saved reference invalid");
                l.setBlockAndUpdate(gap,Blocks.IRON_BLOCK.defaultBlockState());
                interact(owner,p);
                h.assertTrue(gauge.signal()>wood && paper.getCount()==1, "snapshot reused stale sample");
                int records=0;
                int blank=0;
                var materials=new java.util.HashSet<String>();
                // Vanilla paper has an empty LORE component by default.
                for (var item:owner.getInventory().items) if (!item.isEmpty()) {
                    h.assertTrue(item.is(Items.PAPER), "unexpected report item");
                    if (ItemStack.isSameItemSameComponents(item,new ItemStack(Items.PAPER))) {
                        blank+=item.getCount();
                        continue;
                    }
                    var lore=item.get(DataComponents.LORE);
                    h.assertTrue(item.has(DataComponents.CUSTOM_NAME) && item.getHoverName().getString().contains(lot.tag())
                            && lore!=null && lore.lines().size()==6 && lore.lines().getFirst().getString().contains(lot.tag()),
                            "lost report identity");
                    materials.add(lore.lines().get(1).getString());
                    records+=item.getCount();
                }
                h.assertTrue(records==2 && materials.size()==2 && blank==1,"paper cost or stale sample");
                l.setBlockAndUpdate(gap,Blocks.CHEST.defaultBlockState());
                interact(owner,p);
                h.assertTrue(paper.getCount()==1 && gauge.signal()==0,"unknown path guessed");
                l.setBlockAndUpdate(end,air);
                interact(owner,p);
                h.assertTrue(gauge.signal()==0 && !second.clickMenuButton(guest,2),"broken detector");
                l.setBlockAndUpdate(end,receiver);
                l.setBlockAndUpdate(gap,Blocks.GLASS.defaultBlockState());
                interact(owner,p);
                h.assertTrue(paper.getCount()==1 && gauge.signal()==0,"repaired without reference");
                l.setBlockAndUpdate(gap,air);
                h.assertTrue(second.clickMenuButton(guest,2),"could not recalibrate");
                gauge.inventory().extractItem(0,1,false);
                put(h,gauge,0,SourceLot.create(Isotope.CAESIUM,l.getGameTime(),.9).mark(SEALED.toStack()));
                l.setBlockAndUpdate(gap,Blocks.GLASS.defaultBlockState());
                interact(owner,p);
                h.assertTrue(gauge.signal()==0 && paper.getCount()==1,"batch swap retained zero");
                l.setBlockAndUpdate(gap,air);
                l.setBlockAndUpdate(end,air);
                l.setBlockAndUpdate(p,air);
            }
            var progress=l.getServer().getAdvancements().get(NucleoLab.id("isotope/measure"));
            h.assertTrue(progress!=null && owner.getAdvancements().getOrStartProgress(progress).isDone()
                    && !guest.getAdvancements().getOrStartProgress(progress).isDone(),"report ownership");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void monitorKeepsRealCellAcrossRestartAndDismantling(GameTestHelper h) {
        var l=h.getLevel();
        var reg=l.registryAccess();
        var pos=h.absolutePos(CENTER);
        h.setBlock(CENTER,Field.RELAY.get());
        ProcessUnit monitor=h.getBlockEntity(CENTER);
        var original=SourceLot.create(Isotope.NICKEL,l.getGameTime(),.75);
        try(var p=new LabTestPlayer(l)) {
            p.setGameMode(GameType.SURVIVAL);
            p.setItemInHand(InteractionHand.MAIN_HAND,cell(original));
            h.assertTrue(FieldItem.powered(p),"no field power");
            interact(p,pos);
            h.assertTrue(monitor.loaded() && !FieldItem.powered(p),"transfer duplicated cell");
            var data=monitor.saveWithFullMetadata(reg);
            monitor.loadWithComponents(data,reg);
            p.setShiftKeyDown(true);
            interact(p,pos);
            h.assertTrue(!monitor.loaded() && monitor.signal()==0,"crouch retrieval failed");
            var recovered=p.getInventory().items.stream().filter(Isotopes::module).findFirst().orElseThrow();
            h.assertTrue(original.equals(SourceLot.read(recovered)),"replaced by a new cell");
            p.setShiftKeyDown(false);
            monitor.use(p,recovered,ItemStack.EMPTY);
            l.destroyBlock(pos,false);
            var drops=l.getEntitiesOfClass(ItemEntity.class,new AABB(pos).inflate(1));
            h.assertTrue(drops.size()==1 && original.equals(SourceLot.read(drops.getFirst().getItem())),
                    "monitor dismantle lost lot");
            h.setBlock(CENTER,Field.RELAY.get());
            ProcessUnit legacy=h.getBlockEntity(CENTER);
            data.remove("source");
            legacy.loadWithComponents(data,reg);
            p.getInventory().clearContent();
            p.setShiftKeyDown(true);
            interact(p,pos);
            h.assertTrue(!legacy.loaded() && p.getInventory().countItem(Field.BATTERY.get())==1,
                    "legacy monitor failed to return exactly one old cell");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void weakOrDepletedInputNeverBecomesAFreshSource(GameTestHelper h) {
        var bench=place(h,CENTER,ASSAY.get());
        var l=h.getLevel();
        var sample=sample(Isotope.CARBON);
        var mix=Map.of("c14",2500.0,"n14",7500.0);
        sample.set(SampleContent.COMPONENT.get(),new NuclideSampleComponent("c14",mix,l.getGameTime(),true));
        put(h,bench,0,sample);
        put(h,bench,1,JACKET.toStack());
        supply(bench,640);
        step(h,bench,80);
        var pack=bench.automation().extractItem(2,1,false);
        h.assertTrue(SourceLot.read(pack).initial()==.25,"age reset on assay");
        sample.set(SampleContent.COMPONENT.get(),new NuclideSampleComponent("c14",
                Map.of("c14",.1,"n14",9999.9),l.getGameTime(),true));
        put(h,bench,0,sample);
        put(h,bench,1,JACKET.toStack());
        step(h,bench,90);
        h.assertTrue(bench.energy().getEnergyStored()==320 && bench.automation().getStackInSlot(2).isEmpty()
                && !bench.inventory().getStackInSlot(1).isEmpty(),"depleted sample consumed");
        var dock=place(h,CENTER.east(2),DOCK.get());
        var spent=SourceLot.create(Isotope.TRITIUM,l.getGameTime(),.001);
        put(h,dock,0,cell(spent));
        step(h,dock,100);
        h.assertTrue(dock.signal()==0 && dock.energy().getEnergyStored()==0 && !portable(cell(spent),l.getGameTime()),
                "depleted battery still supplied power");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void returnStationRequiresALiveRimAndRealPower(GameTestHelper h) {
        var core = PoolFixture.standard(h);
        var at = PoolFixture.PANEL.east().above();
        var rack = place(h,at,RABBIT.get());
        var wrong = place(h,at.above(2),RABBIT.get());
        supply(rack,360);
        supply(wrong,360);
        put(h,rack,0,com.nucleolab.particle.ParticleContent.CO59.toStack());
        put(h,wrong,0,Field.NI62.toStack());
        h.assertTrue(core.setInsertion(.05),"pool won't start");
        core.advance(260);
        core.advance(.25);
        step(h,wrong,121);
        h.assertTrue(wrong.energy().getEnergyStored()==360 && wrong.inventory().getStackInSlot(1).isEmpty(),
                "floating rabbit found a distant reactor");
        step(h,rack,40);
        h.assertTrue(rack.energy().getEnergyStored()==240,"did not charge 40 live ticks");
        core.scram();
        step(h,rack,125);
        h.assertTrue(rack.energy().getEnergyStored()==240 && rack.inventory().getStackInSlot(1).isEmpty()
                && rack.inventory().getStackInSlot(0).getCount()==1,"SCRAM consumed target or FE");
        core.advance(180);
        h.assertTrue(core.reset() && core.setInsertion(.05),"pool did not recover");
        core.advance(260);
        core.advance(.25);
        step(h,rack,79);
        h.assertTrue(rack.energy().getEnergyStored()==3 && rack.inventory().getStackInSlot(1).isEmpty(),
                "lost paused progress or early delivery");
        step(h,rack,1);
        h.assertTrue(rack.emission().isPresent(), "sealed output missing from radiation field");
        var result = rack.automation().extractItem(1,1,false);
        h.assertTrue(result.is(RETURN.get()) && SourceLot.read(result).isotope()==Isotope.COBALT
                && rack.emission().isEmpty() && rack.inventory().getStackInSlot(0).isEmpty()
                && rack.energy().getEnergyStored()==0, "recovery or batch identity");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void mismatchedCartridgesAndBrokenBench(GameTestHelper h) {
        var world = h.getLevel();
        var lot = SourceLot.create(Isotope.COBALT,world.getGameTime(),1);
        var press = place(h,CENTER,PRESS.get());
        var dock = place(h,CENTER.west(3),DOCK.get());
        var assay = place(h,CENTER.east(3),ASSAY.get());
        h.assertTrue(!press.automation().insertItem(0,lot.mark(SEALED.toStack()),false).isEmpty()
                && !dock.automation().insertItem(0,lot.mark(cell(SourceLot.create(Isotope.CARBON,0,1))),false).isEmpty()
                && !assay.automation().insertItem(0,lot.mark(Field.NI63.toStack()),false).isEmpty(),
                "accepted a mismatched item and batch");
        h.assertTrue(press.energy().receiveEnergy(-42,false)==0 && dock.energy().extractEnergy(-42,false)==0
                && dock.energy().getEnergyStored()==0 && !press.energy().canExtract() && !dock.energy().canReceive(),
                "invalid FE operation");
        var capsule = SourceLot.create(Isotope.AMERICIUM,world.getGameTime(),.8);
        put(h,press,0,capsule.mark(SEALED.toStack()));
        var returned = press.automation().insertItem(1,COUPLE.toStack(3),false);
        h.assertTrue(returned.getCount()==2 && press.inventory().getStackInSlot(1).getCount()==1,
                "single-part input did not return the surplus");
        supply(press,600);
        step(h,press,100);
        h.assertTrue(press.emission().isPresent(), "output lost its external field");
        put(h,press,1,returned.split(1));
        var cached = press.automation();
        world.destroyBlock(press.getBlockPos(),true);
        var drops = world.getEntitiesOfClass(ItemEntity.class,new AABB(press.getBlockPos()).inflate(.4))
                .stream().map(ItemEntity::getItem).toList();
        h.assertTrue(drops.stream().filter(s->capsule.equals(SourceLot.read(s))).mapToInt(ItemStack::getCount).sum()==1
                && returned.getCount()==1
                && returned.getCount()+drops.stream().filter(s->s.is(COUPLE.get())).mapToInt(ItemStack::getCount).sum()==2
                && cached.extractItem(2,1,false).isEmpty(), "broken press lost or duplicated material");
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "isotopeLine", timeoutTicks = 490)
    public static void workshopPoweredByPoolWithoutSeedEnergy(GameTestHelper h) {
        var world = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23,1,3));
        try (var p = new LabTestPlayer(world)) {
            p.setPos(Vec3.atBottomCenterOf(origin));
            p.setYRot(0);
            var obstruction=origin.offset(-3,3,8);
            world.setBlockAndUpdate(obstruction,Blocks.CHEST.defaultBlockState());
            h.assertTrue(EndToEndMvpGameTests.run(p,"demo isotope_workshop")==0
                    && world.getBlockState(obstruction).is(Blocks.CHEST) && world.isEmptyBlock(origin.offset(0,2,8)),
                    "occupied measurement gap not protected");
            world.removeBlock(obstruction,false);
            h.assertTrue(EndToEndMvpGameTests.run(p,"demo isotope_workshop")==1, "workshop placement");
        }
        var rack = (SourceBench)world.getBlockEntity(origin.offset(1,3,8));
        var assay = (SourceBench)world.getBlockEntity(origin.offset(2,3,7));
        var press = (SourceBench)world.getBlockEntity(origin.offset(1,3,6));
        var dock = (SourceBench)world.getBlockEntity(origin.offset(-3,3,5));
        var inventory = (net.minecraft.world.Container)world.getBlockEntity(origin.offset(4,3,5));
        var output = world.getCapability(Capabilities.EnergyStorage.BLOCK,origin.offset(-4,3,5),Direction.EAST);
        var bus = world.getCapability(Capabilities.EnergyStorage.BLOCK,origin.offset(1,3,7),Direction.WEST);
        h.assertTrue(output!=null && bus!=null && output.getEnergyStored()==0 && bus.getEnergyStored()==0
                && rack.energy().getEnergyStored()==0, "precharged workshop");
        put(h,rack,0,inventory.removeItem(2,1));
        SourceLot[] batch = new SourceLot[1];
        h.runAfterDelay(155,()->{
            var target = rack.automation().extractItem(1,1,false);
            batch[0]=SourceLot.read(target);
            h.assertTrue(batch[0]!=null && batch[0].isotope()==Isotope.NICKEL, "no nickel on pool power");
            put(h,assay,0,target);
            put(h,assay,1,inventory.removeItem(4,1));
        });
        h.runAfterDelay(255,()->{
            var verified = assay.automation().extractItem(2,1,false);
            h.assertTrue(batch[0].equals(SourceLot.read(verified)), "assay changed batch");
            put(h,press,0,verified);
            put(h,press,1,inventory.removeItem(5,1));
        });
        h.runAfterDelay(375,()->{
            var cell = press.automation().extractItem(2,1,false);
            h.assertTrue(batch[0].equals(SourceLot.read(cell)) && portable(cell,world.getGameTime())
                    && output.getEnergyStored()==0,"assembly changed batch or output connected to pool");
            put(h,dock,0,cell);
        });
        h.runAfterDelay(425,()->{
            h.assertTrue(output.getEnergyStored()>=5 && output.getEnergyStored()<=7 && dock.signal()==15,
                    "cell did not deliver its own fractional output: " + output.getEnergyStored());
            h.succeed();
        });
    }

    static void checkBenchRotation(GameTestHelper h, BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        var world=h.getLevel();
        var base=state.getBlock().defaultBlockState().setValue(SourceStation.FACE,Direction.NORTH);
        var shape=base.getShape(world,pos);
        var face=state.getValue(SourceStation.FACE);
        for (var d=Direction.NORTH; d!=face; d=d.getClockWise()) {
            var rotated=Shapes.empty();
            for (var box : shape.toAabbs()) {
                rotated=Shapes.or(rotated,Shapes.box(1-box.maxZ,box.minY,box.minX,1-box.minZ,box.maxY,box.maxX));
            }
            shape=rotated;
        }
        h.assertTrue(!shape.isEmpty() && !Shapes.joinIsNotEmpty(shape,state.getShape(world,pos),BooleanOp.NOT_SAME)
                && !Shapes.joinIsNotEmpty(shape,state.getCollisionShape(world,pos),BooleanOp.NOT_SAME),
                "rotated or lit footprint mismatch " + state);
    }

    @GameTest(template="lab")
    public static void centralFaceHitsTheReadoutNotTheNextMachine(GameTestHelper h) {
        var l=h.getLevel();
        var pos=h.absolutePos(CENTER);
        for(var dir:Direction.Plane.HORIZONTAL) {
            var behind=pos.relative(dir.getOpposite());
            l.setBlockAndUpdate(behind,Blocks.IRON_BLOCK.defaultBlockState());
            var state=ASSAY.get().defaultBlockState().setValue(SourceStation.FACE,dir);
            l.setBlockAndUpdate(pos,state);
            // Eye above a normal one-block worktop, centred between the
            // chamber and display, aimed at the signal conditioner.
            var eye=pos.getBottomCenter().add(0,.62,0).relative(dir,1);
            var aim=pos.getBottomCenter().add(0,.28,0).relative(dir,.04);
            for(var mode:List.of(ClipContext.Block.COLLIDER,ClipContext.Block.OUTLINE)){
                var ray=l.clip(new ClipContext(eye,eye.add(aim.subtract(eye).scale(2.5)),mode,
                        ClipContext.Fluid.NONE,net.minecraft.world.phys.shapes.CollisionContext.empty()));
                h.assertTrue(ray.getType()==HitResult.Type.BLOCK&&ray.getBlockPos().equals(pos),
                        "clicked through to storage " + dir);
            }
            var bench=(SourceBench)l.getBlockEntity(pos);
            put(h,bench,0,Field.NI63.toStack());
            put(h,bench,1,JACKET.toStack());
            supply(bench,320);
            step(h,bench,1);
            var lit=net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;
            h.assertTrue(l.getBlockState(pos).getValue(lit)&&l.getBlockEntity(pos)==bench,"bench dark or replaced");
            step(h,bench,79);
            h.assertTrue(bench.automation().extractItem(2,1,false).is(SEALED.get()),"no sealed output");
            step(h,bench,1);
            h.assertTrue(!l.getBlockState(pos).getValue(lit) && l.getBlockEntity(pos)==bench,"idle bench still lit");
            l.removeBlock(behind,false);
            var receiver=RECEIVER.get().defaultBlockState().setValue(SourceStation.FACE,dir);
            l.setBlockAndUpdate(pos,receiver);
            checkBenchRotation(h,pos,receiver);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void personalBatchInspectionAndLegacyBattery(GameTestHelper h) {
        var l=h.getLevel();
        var trace=l.getServer().getAdvancements().get(NucleoLab.id("isotope/trace"));
        var power=l.getServer().getAdvancements().get(NucleoLab.id("isotope/cell"));
        h.assertTrue(trace!=null && power!=null,"personal advancements missing");
        try(var p=new LabTestPlayer(l);var q=new LabTestPlayer(l)){
            p.setGameMode(GameType.SURVIVAL);
            q.setGameMode(GameType.SURVIVAL);
            var source=SourceLot.create(Isotope.NICKEL,l.getGameTime(),.65);
            p.setItemInHand(InteractionHand.MAIN_HAND,RETURN.toStack());
            p.getMainHandItem().use(l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(!p.getAdvancements().getOrStartProgress(trace).isDone(),"unfilled capsule credited");
            p.setItemInHand(InteractionHand.MAIN_HAND,source.mark(RETURN.toStack()));
            p.getMainHandItem().use(l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(p.getAdvancements().getOrStartProgress(trace).isDone()
                    && !q.getAdvancements().getOrStartProgress(trace).isDone(),"personal trace credited to another player");
            p.setItemInHand(InteractionHand.MAIN_HAND,cell(SourceLot.create(Isotope.NICKEL,0,.001)));
            p.getMainHandItem().use(l,p,InteractionHand.MAIN_HAND);
            h.assertTrue(!p.getAdvancements().getOrStartProgress(power).isDone() && !FieldItem.powered(p),
                    "spent cell credited or active");
            p.setItemInHand(InteractionHand.MAIN_HAND,cell(source));
            p.getMainHandItem().use(l,p,InteractionHand.MAIN_HAND);
            q.setItemInHand(InteractionHand.MAIN_HAND,Field.BATTERY.toStack());
            h.assertTrue(p.getAdvancements().getOrStartProgress(power).isDone()
                    && !q.getAdvancements().getOrStartProgress(power).isDone()
                    && FieldItem.powered(p) && FieldItem.powered(q)
                    && SourceLot.read(p.getMainHandItem()).equals(source), "source identity or legacy supply");
        }
        h.succeed();
    }
}
