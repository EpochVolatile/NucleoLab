package com.nucleolab.gametest;

import com.nucleolab.accelerator.*;
import com.nucleolab.climate.*;
import com.nucleolab.climate.ClimateContent.Kind;
import com.nucleolab.field.*;
import com.nucleolab.fuel.*;
import com.nucleolab.fusion.FusionContent;
import com.nucleolab.medicine.*;
import com.nucleolab.metrology.*;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.accelerator.IsotopeProductionSimulator.TargetRecipe;
import com.nucleolab.physics.accelerator.RadiotherapySimulator.BeamModality;
import com.nucleolab.physics.climate.Atmosphere;
import com.nucleolab.physics.field.FieldPhysics.Layer;
import com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide;
import com.nucleolab.physics.oncology.Exposure;
import com.nucleolab.power.PowerContent;
import com.nucleolab.quantumbio.*;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.reactor.*;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.*;

import static com.nucleolab.field.Field.*;
import static com.nucleolab.reactor.ReactorControlActionPayload.Action.*;
import static net.minecraft.world.InteractionHand.*;

/** Equipment and terrain are fixtures. Advance production through real recipes, inventories,
 * energy transfers, air samples and clinical reports. No commands or saved-state injection. */
@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class SurvivalJourneyGameTests {
    @GameTest(template="megaplant", batch="journey244", timeoutTicks=4400, skyAccess=true)
    public static void schoolToClosedCycle(GameTestHelper helper) {
        new Journey(helper).start();
    }

    private static final class Journey {
        final GameTestHelper h;
        final ServerLevel level;
        final LabTestPlayer player;
        final ClimateData air;
        final BlockPos base;
        ClimateUnit boiler, grid, tower, kiln, furnace;
        PoolReactorControllerBlockEntity pool;
        IEnergyStorage electricity;
        SpentFuelRackBlockEntity rack;
        VitrificationKilnBlockEntity glass;

        Journey(GameTestHelper helper) {
            h = helper;
            level = h.getLevel();
            player = new LabTestPlayer(level);
            air = ClimateData.get(level);
            base = h.absolutePos(new BlockPos(17, 3, 14));
        }

        private <T> T put(BlockPos pos, Block block, Class<T> type) {
            level.setBlockAndUpdate(pos, block.defaultBlockState());
            return type.cast(level.getBlockEntity(pos));
        }

        private ClimateUnit machine(int x, Kind kind) {
            return put(base.east(x), kind.get(), ClimateUnit.class);
        }

        private ItemStack find(ItemLike item) {
            for (var s : player.getInventory().items) if (s.is(item.asItem())) return s;
            h.fail("Missing output " + item.asItem());
            return ItemStack.EMPTY;
        }

        private ItemStack craft(ItemLike output, ItemStack... materials) {
            var slots = new ArrayList<>(Arrays.asList(materials));
            while (slots.size() % 3 != 0) slots.add(ItemStack.EMPTY);
            var input = CraftingInput.of(3, slots.size()/3, slots);
            var recipe = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).orElseThrow();
            var result = recipe.value().assemble(input, level.registryAccess());
            h.assertTrue(result.is(output.asItem()), "Wrong product " + recipe.id());
            for (var stack : materials) stack.shrink(1);
            return result;
        }

        void start() {
            h.assertTrue(!player.isCreative() && !player.isSpectator(), "Survival player");
            for (var pos : BlockPos.betweenClosed(base.offset(-2,-1,-2),base.offset(11,-1,2)))
                level.setBlock(pos,Blocks.STONE.defaultBlockState(),18);
            machine(0,Kind.PODIUM).invite();
            h.runAfterDelay(45, this::school);
        }

        private void school() {
            player.setPos(base.south().getBottomCenter());
            h.assertTrue(!level.getEntitiesOfClass(net.minecraft.world.entity.npc.Villager.class,
                    new AABB(base).inflate(8),School::mentor).isEmpty(), "Teacher hired");
            School.consult(player);
            var mist = machine(2,Kind.TRACK);
            mist.use(player,ItemStack.EMPTY);
            mist.use(player,ItemStack.EMPTY);
            var meter = machine(3,Kind.METER);
            var board = machine(4,Kind.BOARD);
            meter.use(player,ItemStack.EMPTY);
            board.use(player,ItemStack.EMPTY);
            player.setShiftKeyDown(true);
            meter.use(player,ItemStack.EMPTY);
            board.use(player,ItemStack.EMPTY);
            player.setShiftKeyDown(false);
            boiler = machine(5,Kind.BOILER);
            var hand = find(ClimateContent.SCANNER).split(1);
            player.setPos(boiler.getBlockPos().south().getBottomCenter());
            player.setItemInHand(MAIN_HAND,hand);
            var bp = boiler.getBlockPos();
            hand.useOn(new UseOnContext(player,MAIN_HAND,new BlockHitResult(bp.getCenter(),Direction.UP,bp,false)));
            School.consult(player);
            find(ClimateContent.PLAN);
            find(ClimateContent.COMPASS);
            h.assertTrue(Integer.bitCount(air.study(player.getUUID()) & 15)==4,"Four credits");

            // Other test batches share the overworld and may already have captured
            // carbon. Start this coal-to-recovery experiment in a fresh atmosphere.
            air.teach(Atmosphere.START);
            // Each furnace lights a fresh coal block. Stop as soon as we enter haze.
            int ignitions = 0;
            double before = air.ppm();
            while (air.stage()==Atmosphere.Stage.CLEAR && ignitions<24) {
                var pos = base.offset(ignitions%8,0,5+ignitions/8);
                var f = put(pos,Blocks.FURNACE,AbstractFurnaceBlockEntity.class);
                f.setItem(0,new ItemStack(Items.RAW_IRON));
                f.setItem(1,new ItemStack(Items.COAL_BLOCK));
                AbstractFurnaceBlockEntity.serverTick(level,pos,level.getBlockState(pos),f);
                h.assertTrue(f.getItem(1).isEmpty(),"Coal actually burned");
                ignitions++;
            }
            h.assertTrue(air.ppm()>before && air.stage()==Atmosphere.Stage.HAZE,"Coal to haze " + before + " -> " + air.ppm());
            System.out.println("Journey credits=4 ignitions="+ignitions+" ppm="+before+" -> "+air.ppm());

            pool = PoolFixture.standard(h);
            var heat = pool.getBlockPos().north();
            var turbine = heat.north();
            level.setBlockAndUpdate(heat,PowerContent.EXCHANGER.get().defaultBlockState());
            level.setBlockAndUpdate(turbine,PowerContent.TURBINE.get().defaultBlockState());
            var water = level.getCapability(Capabilities.FluidHandler.BLOCK,heat,Direction.UP);
            h.assertTrue(water.fill(new FluidStack(Fluids.WATER,1000),FluidAction.EXECUTE)==1000,"Closed loop");
            electricity = level.getCapability(Capabilities.EnergyStorage.BLOCK,turbine,Direction.NORTH);
            grid = machine(6,Kind.GRID);
            furnace = put(base.east(7),Block.byItem(find(Kind.FURNACE.block).split(1).getItem()),ClimateUnit.class);
            kiln = machine(8,Kind.KILN);
            tower = machine(9,Kind.DAC);
            for (var load : List.of(grid,furnace,kiln,tower)) h.assertTrue(load.connect(turbine),"Load connected");
            furnace.automation().insertItem(0,new ItemStack(Items.RAW_IRON),false);
            kiln.automation().insertItem(0,new ItemStack(Items.COAL),false);
            pool.setInsertion(.1);
            pool.advance(100);
            for (int i=0;i<30 && electricity.getEnergyStored()<20000;i++) pool.advance(2);
            h.assertTrue(electricity.getEnergyStored()>=20000 && pool.fePerTick()>0,"Generated FE");
            grid.use(player,ItemStack.EMPTY);
            h.assertTrue(boiler.heated(),"District supplied");
            mining();
            clinic();
            // Check the original production deadline. From a clean start, seven
            // coal blocks can overshoot the haze boundary by nearly three ppm.
            // Keep running the real tower until the air has also recovered.
            h.runAfterDelay(560,()->{
                h.assertTrue(boiler.heated() && tower.automation().getStackInSlot(1).getCount()>=2
                        && tower.automation().getStackInSlot(1).is(ClimateContent.STONE.asItem())
                        && furnace.automation().getStackInSlot(1).is(Items.IRON_INGOT)
                        && kiln.automation().getStackInSlot(1).is(ClimateContent.GRAPHITE.get()),"Production at tick 560 "+boiler.heated()+" / "+tower.automation().getStackInSlot(1)+" / "+furnace.automation().getStackInSlot(1)+" / "+kiln.automation().getStackInSlot(1)+" FE="+tower.energy());
                awaitRecovery(0);
            });
        }

        // Simulate a cable, debiting only energy accepted by the destination.
        private void power(IEnergyStorage dest, int need) {
            while (need>0) {
                int n = dest.receiveEnergy(electricity.extractEnergy(need,true),true);
                h.assertTrue(n>0 && dest.receiveEnergy(electricity.extractEnergy(n,false),false)==n,"FE transfer");
                need -= n;
            }
        }

        private void mining() {
            var pos = base.offset(-4,4,10);
            var rig = put(pos,RIG.get(),ProcessUnit.class);
            Block[] strata = {MONAZITE.get(),ZIRCON.get(),RadiationContent.URANINITE.get(),FLUOR.get(),BRINE.get()};
            for (int i=0;i<strata.length;i++) level.setBlock(pos.below(i+1),strata[i].defaultBlockState(),18);
            player.setPos(pos.south().getBottomCenter());
            var spectrum = Survey.scan(level,pos);
            var log = new LogMenu(1,player.getInventory(),rig.getBlockPos());
            h.assertTrue(spectrum.bi()>2 && spectrum.tl()>1 && log.layer(pos.getY()-3)==Layer.URANIUM,"Locate and log");
            var well = put(pos,ISL.get(),ProcessUnit.class);
            level.setBlockAndUpdate(pos.east(),INJECT.get().defaultBlockState());
            power(well.port(),2400);
            well.use(player,new ItemStack(Items.WATER_BUCKET),ItemStack.EMPTY);
            h.assertTrue(level.getBlockState(pos.below(3)).is(Blocks.DEEPSLATE) && find(CAKE).getCount()==3,"Well extraction");
            var separator = put(pos.east(3),TOWER.get(),ProcessUnit.class);
            power(separator.port(),2000);
            for (int i : new int[]{1,2,4,5}) {
                var ore = pos.below(i);
                var drops = Block.getDrops(level.getBlockState(ore),level,ore,null,player,new ItemStack(Items.IRON_PICKAXE));
                level.removeBlock(ore,false);
                separator.use(player,drops.getFirst(),ItemStack.EMPTY);
            }
            separator.use(player,BRINE.toStack(),ItemStack.EMPTY);
            find(com.nucleolab.quantumbio.QuantumBioContent.TH229_CAF2_CRYSTAL);
            find(HAF);
            var sorter = put(pos.east(5),PGNA.get(),ProcessUnit.class);
            power(sorter.port(),600);
            var tail = find(TAIL);
            int count = tail.getCount();
            sorter.use(player,tail,ItemStack.EMPTY);
            h.assertTrue(sorter.port().getEnergyStored()==0 && tail.getCount()==count-1,"PGNA processed tailings");

            var neutron = put(pos.east(7),RADIO.get(),ProcessUnit.class);
            var diffraction = put(pos.east(9),CDI.get(),ProcessUnit.class);
            neutron.use(player,CASE.toStack(),ItemStack.EMPTY);
            diffraction.use(player,find(OPEN),ItemStack.EMPTY);
            var nano = put(pos.east(11),NANO.get(),ProcessUnit.class);
            nano.use(player,DAMAGED.toStack(),ItemStack.EMPTY);
            nano.use(player,find(SCANNED),find(CLAD));
            find(REPAIRED);
            var demoItem = craft(DEMO,MAGNET.toStack(),MAGNET.toStack(),find(LI6),find(CORE),
                    find(CLAD),com.nucleolab.fusionlab.FusionLabContent.HTS_COIL.toStack(),new ItemStack(Items.DIAMOND_BLOCK));
            var generator = put(pos.east(13),Block.byItem(demoItem.getItem()),ProcessUnit.class);
            var load = put(pos.east(14),Kind.DAC.get(),ClimateUnit.class);
            h.assertTrue(load.connect(generator.getBlockPos()),"DEMO cable");
            generator.use(player,FusionContent.DEUTERIUM.toStack(),find(LI6));
            generator.tick();
            h.assertTrue(load.energy()>0,"Fusion power");
            // Disconnect this extra DAC so the monitored capture below is solely fission-powered.
            level.removeBlock(load.getBlockPos(),false);

            var source = craft(NI62,new ItemStack(Items.IRON_NUGGET),new ItemStack(Items.QUARTZ),find(RARE));
            player.setPos(pool.getBlockPos().north().getCenter());
            player.setItemInHand(MAIN_HAND,source);
            h.assertTrue(pool.activateNickel(player),"Live core activation");
            var battery = craft(BATTERY,new ItemStack(Items.DIAMOND),find(NI63),new ItemStack(Items.COMPARATOR));
            var probe = PROBE.toStack();
            player.setItemInHand(MAIN_HAND,probe);
            h.assertTrue(player.getInventory().add(battery),"Cell stowed");
            player.tickCount=100;
            probe.inventoryTick(level,player,0,true);
            h.assertTrue(FieldItem.powered(player) && probe.getDamageValue()==0,"Battery in inventory");

            var breeder = put(pos.east(16),BREED.get(),ProcessUnit.class);
            breeder.use(player,craft(SampleContent.SAMPLE,com.nucleolab.particle.ParticleContent.CO59.toStack(),
                    find(RARE),new ItemStack(Items.GLASS_BOTTLE)),ItemStack.EMPTY);
            var seeds = new ItemStack(Items.WHEAT_SEEDS,48);
            for (int i=0;i<48 && !player.getInventory().contains(GRAIN.toStack());i++)
                breeder.use(player,seeds,ItemStack.EMPTY);
            var bed = pos.east(18);
            level.setBlockAndUpdate(bed.below(),Blocks.DIRT.defaultBlockState());
            level.setBlockAndUpdate(bed,Block.byItem(find(GRAIN).split(1).getItem()).defaultBlockState());
            for (int i=0;i<7;i++) GRAIN.get().growCrops(level,bed,level.getBlockState(bed));
            h.assertTrue(Block.getDrops(level.getBlockState(bed),level,bed,null).stream()
                    .anyMatch(s -> s.is(Items.WHEAT) && s.getCount()>=5),"Dry harvest");
            System.out.println("Journey survey -> ISL -> separation -> PGNA -> imaging -> DEMO, Ni-63 and dry harvest");
        }

        private void clinic() {
            var center = base.offset(17,2,14);
            for (var q : BlockPos.betweenClosed(center.offset(-3,-2,-3),center.offset(3,2,3))) {
                boolean wall = Math.abs(q.getX()-center.getX())==3 || Math.abs(q.getZ()-center.getZ())==3
                        || Math.abs(q.getY()-center.getY())==2;
                level.setBlock(q,(wall?Blocks.DEEPSLATE:Blocks.AIR).defaultBlockState(),18);
            }
            level.setBlockAndUpdate(center.west(3),RadiationContent.URANINITE.get().defaultBlockState());
            var room = new RoomAir();
            room.sample(level,center,0);
            var high = room.sample(level,center,3000);
            level.setBlockAndUpdate(center.east(2),Clinic.FAN.get().defaultBlockState().setValue(Station.FACE,Direction.WEST));
            level.setBlockAndUpdate(center.east(3),Blocks.REDSTONE_BLOCK.defaultBlockState());
            var low = room.sample(level,center,3300);
            h.assertTrue(high.concentration()>400 && low.mitigated() && low.concentration()<Exposure.REFERENCE,"Exhaust");

            var pos = base.offset(-2,1,16);
            for (var q : BlockPos.betweenClosed(pos.offset(-2,-1,-2),pos.offset(14,-1,3)))
                level.setBlock(q,Blocks.STONE.defaultBlockState(),18);
            level.setBlockAndUpdate(pos,Clinic.DESK.get().defaultBlockState());
            h.assertTrue(Screening.invite(level,pos),"School physician");
            var wellPos = pos.south(6);
            var dir = Direction.SOUTH;
            ReferenceStation.WELL.plan().forEach((offset,b) -> level.setBlock(StandardsRoom.at(wellPos,dir,offset),
                    b instanceof ReferenceHeadBlock head ? head.facing(dir) : b.defaultBlockState(),18));
            var desk = StandardsRoom.WELL.console();
            var well = put(wellPos,desk,ClinicalCalibratorBlockEntity.class);
            desk.setPlacedBy(level,wellPos,level.getBlockState(wellPos),player,new ItemStack(desk));
            h.assertTrue(well.station()==ReferenceStation.WELL,"Reconnected instrument");
            var pet = put(pos.east(2),MedicineContent.PET_CT_SCANNER_CONSOLE.get(),PetCtScannerBlockEntity.class);
            var spect = put(pos.east(4),MedicineContent.SPECT.get(),PetCtScannerBlockEntity.class);
            var mri = put(pos.east(6),QuantumBioContent.MRI_NMR_CONSOLE.get(),NuclearMriBlockEntity.class);
            var gantry = put(pos.east(8),AcceleratorContent.RADIOTHERAPY_GANTRY.get(),RadiotherapyBlockEntity.class);
            var root = pos.east(12);
            player.setPos(root.south(3).getBottomCenter());
            player.setYRot(180);
            player.setItemInHand(MAIN_HAND,Clinic.FLASH.toStack());
            var click = new BlockHitResult(root.below().getCenter(),Direction.UP,root.below(),false);
            try(var legacy = new PlacementRules(false)) {
                h.assertTrue(player.getMainHandItem().useOn(new UseOnContext(player,MAIN_HAND,click)).consumesAction(),"Install FLASH");
            }
            var villager = EntityType.VILLAGER.create(level);
            villager.setNoAi(true);
            villager.setPos(pos.south().getBottomCenter());
            level.addFreshEntity(villager);
            try {
                for (int i=0;i<4;i++) {
                    LivingEntity e = i%2==0 ? player : villager;
                    player.setPos(pos.south().getBottomCenter());
                    villager.setPos(player.position());
                    // Deterministic draws and accelerated exposure. Traverse recovery time between episodes.
                    Screening.advance(e,new Exposure.Air(low.concentration(),0,0),601,1,0);
                    int variant = switch(i) {case 0 -> 0; case 2 -> 3; default -> 1;};
                    Screening.advance(e,new Exposure.Air(high.concentration(),0,0),7200,.5,variant);
                    Screening.consult(player,pos);
                    h.assertTrue(e.getData(Clinic.HEALTH).screened() && e.getData(Clinic.HEALTH).stage()==1,"Referral "+i);
                    player.setItemInHand(MAIN_HAND,Clinic.MONITOR.toStack());
                    if (e==villager) Screening.interact(new PlayerInteractEvent.EntityInteract(player,MAIN_HAND,villager));
                    if (i==2) h.assertTrue(mri.acquireMriScan(player),"MRI");
                    else {
                        var scanner = i==0?spect:pet;
                        var sample = SampleContent.sample(i==0?"tc99m":"f18");
                        scanner.inventory().setStackInSlot(0,verify(well,sample,i==0?ClinicalNuclide.TC99M:ClinicalNuclide.F18));
                        h.assertTrue(scanner.runScan(player) && scanner.inventory().getStackInSlot(0).isEmpty(),"Tracer scan "+i);
                    }
                    var report = find(Clinic.REPORT).split(1);
                    var record = report.get(Clinic.RECORD.get());
                    h.assertTrue(record.current(e) && record.reading()>0,"Report bound to patient");
                    player.setItemInHand(OFF_HAND,report);
                    switch (i) {
                        case 0 -> iodine(pos,well);
                        case 1 -> {
                            gantry.configureBragg(BeamModality.PROTON_BRAGG,15,147,true);
                            h.assertTrue(gantry.deliverPlan(player),"Proton");
                        }
                        case 2 -> {
                            player.setItemInHand(OFF_HAND,new ItemStack(Items.SUGAR));
                            h.assertTrue(Treatment.synthesize(player,RadiationContent.BORAX.toStack()),"BPA");
                            player.setItemInHand(OFF_HAND,report);
                            h.assertTrue(Treatment.medicate(player,find(Clinic.BPA)),"Uptake");
                            gantry.configureBnct(true);
                            h.assertTrue(gantry.deliverPlan(player),"BNCT");
                        }
                        case 3 -> {
                            player.setPos(root.south(3).getBottomCenter());
                            villager.setPos(player.position());
                            var hit = new BlockHitResult(root.getCenter(),Direction.SOUTH,root,false);
                            player.setItemInHand(OFF_HAND,ItemStack.EMPTY);
                            player.setItemInHand(MAIN_HAND,report);
                            level.getBlockState(root).useItemOn(report,level,player,MAIN_HAND,hit);
                        }
                    }
                    h.assertTrue(e.getData(Clinic.HEALTH).stage()==0 && !record.current(e),"Recovery "+i);
                    h.assertTrue(player.getInventory().countItem(Clinic.FOLLOWUP.get())==i+1,"Follow-up "+i);
                }
                find(Clinic.PENNANT);
                System.out.println("Journey Bq/m3="+high.concentration()+" -> "+low.concentration()+" reports=4 recoveries=4");
            } finally { villager.discard(); }
        }

        private ItemStack verify(ClinicalCalibratorBlockEntity well,ItemStack sample,ClinicalNuclide dial) {
            well.inventory().setStackInSlot(0,sample);
            well.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
            well.inventory().extractItem(2,1,false);
            well.configureWell(dial,true,true);
            h.assertTrue(well.runAndCertify(player),"Well "+dial);
            return well.inventory().extractItem(0,1,false);
        }

        private void iodine(BlockPos pos,ClinicalCalibratorBlockEntity well) {
            var primary = put(pos.north(4),MetrologyContent.ABSOLUTE_ACTIVITY_BENCH.get(),AbsoluteActivityBlockEntity.class);
            primary.configure4Pi(55,10,true);
            primary.inventory().setStackInSlot(0,SampleContent.sample("co60"));
            primary.inventory().setStackInSlot(1,MetrologyContent.CALIBRATION_CERTIFICATE.toStack());
            h.assertTrue(primary.certifyAbsolute(player),"Primary activity");
            var target = put(pos.north(4).east(2),AcceleratorContent.ISOTOPE_TARGET_STATION.get(),IsotopeTargetBlockEntity.class);
            target.configure(TargetRecipe.I131_TE,0,0,true);
            target.inventory().setStackInSlot(0,new ItemStack(Items.IRON_INGOT));
            target.inventory().setStackInSlot(1,new ItemStack(Items.WATER_BUCKET));
            h.assertTrue(target.irradiateTarget(player),"Target");
            var hot = put(pos.north(4).east(4),AcceleratorContent.HOT_CELL_WORKSTATION.get(),HotCellBlockEntity.class);
            hot.inventory().setStackInSlot(0,target.inventory().extractItem(2,1,false));
            hot.inventory().setStackInSlot(1,AcceleratorContent.HEPA_FILTER_CARTRIDGE.toStack());
            hot.inventory().setStackInSlot(2,primary.inventory().extractItem(2,1,false));
            h.assertTrue(hot.processAndRelease(player),"Hot cell release");
            var vial = verify(well,hot.inventory().extractItem(3,1,false),ClinicalNuclide.I131);
            h.assertTrue(Treatment.synthesize(player,vial) && Treatment.medicate(player,find(Clinic.IODINE)),"Iodine");
        }

        private void awaitRecovery(int waited){
            // Continue through recharge, not just the tower's processing time.
            // Reserve the glass kiln's FE before the reactor is shut down.
            if((!air.harvest() || electricity.getEnergyStored()<3200) && waited<3000){
                h.runAfterDelay(20,()->awaitRecovery(waited+20));
                return;
            }
            System.out.println("Journey capture ticks="+(560+waited)+" ppm="+air.ppm()
                    +" turbineFE="+electricity.getEnergyStored()+" minerals="+tower.automation().getStackInSlot(1).getCount());
            discharge();
        }

        private void discharge() {
            h.assertTrue(air.harvest() && boiler.heated() && tower.automation().getStackInSlot(1).is(ClimateContent.STONE.asItem())
                    && furnace.automation().getStackInSlot(1).is(Items.IRON_INGOT)
                    && kiln.automation().getStackInSlot(1).is(ClimateContent.GRAPHITE.get()),"Clean harvest ppm="+air.ppm());
            var pos = pool.getBlockPos();
            player.setPos(pos.north().getCenter());
            player.getInventory().add(craft(ReactorContent.FUEL,RadiationContent.URANINITE.toStack(),
                    new ItemStack(Items.IRON_BARS),new ItemStack(Items.LIGHT_BLUE_DYE)));
            player.containerMenu = new PoolReactorMenu(5,player.getInventory(),pos);
            h.assertTrue(new ReactorControlActionPayload(pos,5,TOGGLE_XENON).apply(player),"Xe lesson");
            pool.advance(60);
            h.assertTrue(new ReactorControlActionPayload(pos,5,SCRAM).apply(player)
                    && new ReactorControlActionPayload(pos,5,EXCHANGE).apply(player),"Discharge "+pool.xenon());
            var wet = base.offset(-4,0,6);
            for (var d : Direction.Plane.HORIZONTAL)
                for (int i=0;i<2;i++) level.setBlock(wet.relative(d).above(i),Blocks.STONE.defaultBlockState(),18);
            level.setBlock(wet,FuelContent.RACK.get().defaultBlockState().setValue(BlockStateProperties.WATERLOGGED,true),18);
            level.setBlock(wet.above(),Blocks.WATER.defaultBlockState(),18);
            rack = (SpentFuelRackBlockEntity)level.getBlockEntity(wet);
            h.assertTrue(rack.inventory().insertItem(0,find(FuelContent.SPENT).split(1),false).isEmpty(),"Transfer");
            glass = put(wet.west(3),FuelContent.KILN.get(),VitrificationKilnBlockEntity.class);
            power(glass.input(),3200);
            h.runAfterDelay(420,this::vitrify);
        }

        private void vitrify() {
            var cooled = rack.inventory().extractItem(0,1,false);
            h.assertTrue(SpentFuelAssemblyItem.cooled(cooled),"Cooling");
            glass.inventory().insertItem(0,cooled,false);
            glass.inventory().insertItem(1,new ItemStack(Items.GLASS),false);
            glass.inventory().insertItem(2,RadiationContent.BORAX.toStack(),false);
            h.runAfterDelay(115,this::seal);
        }

        private void seal() {
            var deep = base.atY(-31);
            var saved = new LinkedHashMap<BlockPos,net.minecraft.world.level.block.state.BlockState>();
            for (var q : BlockPos.betweenClosed(deep.offset(-1,-2,-1),deep.offset(1,0,1)))
                saved.put(q.immutable(),level.getBlockState(q));
            try (player) {
                var can = craft(CAN,glass.inventory().extractItem(3,1,false),new ItemStack(Items.COPPER_BLOCK),
                        new ItemStack(Items.IRON_BLOCK),new ItemStack(Items.COPPER_INGOT));
                for (var q : saved.keySet()) if (q.getY()<deep.getY())
                    level.setBlock(q,(q.getY()==-32?CLAY.get():Blocks.GRANITE).defaultBlockState(),18);
                var repo = put(deep,REPO.get(),ProcessUnit.class);
                level.setBlock(deep.east(),WELL.get().defaultBlockState(),18);
                repo.use(player,can,ItemStack.EMPTY);
                h.assertTrue(can.isEmpty() && repo.signal()==15 && repo.emission().isEmpty(),"Sealed");
                System.out.println("Journey harvest=true reactor -> rack -> glass -> repository signal="+repo.signal());
            } finally { saved.forEach((q,state) -> level.setBlock(q,state,18)); }
            h.succeed();
        }
    }
}
