package com.nucleolab.gametest;

import com.nucleolab.engineering.*;
import com.nucleolab.guide.*;
import com.nucleolab.ocean.SeaLab;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.engineering.SiteWork;
import com.nucleolab.physics.oncology.Exposure;
import com.nucleolab.team.Access;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.entity.living.LivingConversionEvent;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.items.IItemHandler;

import static com.nucleolab.engineering.Engineering.*;
import static net.minecraft.world.InteractionHand.MAIN_HAND;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class EngineeringGameTests {
    @GameTest(template="lab",batch="survey_terms")
    public static void curingRetainsCrewRecordWithoutReusingSite(GameTestHelper h){
        var original=EntityType.VILLAGER.create(h.getLevel());
        var zombie=EntityType.ZOMBIE_VILLAGER.create(h.getLevel());
        var cured=EntityType.VILLAGER.create(h.getLevel());
        original.setVillagerData(original.getVillagerData().setProfession(ENGINEER.get()));
        cured.setVillagerData(original.getVillagerData());
        var owner=UUID.randomUUID();
        var tag=original.getData(SERVICE);
        tag.putUUID("Supervisor",owner);
        tag.putInt("Projects",10);
        tag.putInt("Points",28);
        tag.putInt("Skilled",4);
        tag.putBoolean("Retrain",true);
        tag.putBoolean("Stationed",true);
        tag.putLong("Site",1);
        tag.putUUID("Escort",owner);
        zombie.setNoAi(true);
        NeoForge.EVENT_BUS.post(new LivingConversionEvent.Post(original,zombie));
        h.assertTrue(!zombie.isNoAi() && tag.contains("Site"),"Work lock or shared record");
        NeoForge.EVENT_BUS.post(new LivingConversionEvent.Post(zombie,cured));
        var after=cured.getData(SERVICE);
        h.assertTrue(Crew.service(original).equals(Crew.service(cured)) && Crew.assigned(cured)
                && owner.equals(after.getUUID("Supervisor")) && after.getBoolean("Retrain"),"Career lost");
        h.assertTrue(!after.contains("Site") && !after.contains("Escort") && !after.contains("Stationed"),
                "Stale assignment on new entity");
        h.succeed();
    }

    @GameTest(template="lab",batch="survey_terms",timeoutTicks=600)
    public static void everyDrawingHasOnePaidParentForEverySection(GameTestHelper h){
        var machines=Precision.hosts();
        h.assertTrue(!machines.contains(Blocks.AIR)&&new HashSet<>(machines).size()==machines.size(),"Unknown precision host");
        for(var d:Direction.Plane.HORIZONTAL){
            Set<Block> absent=new LinkedHashSet<>(machines);
            for(var sheet:ConstructionBook.ALL){
                var plan=sheet.layout(d);
                h.assertTrue(Project.accountable(plan)==plan.cells.size(),"Unassigned part "+d+" "+sheet.key());
                var totals=new java.util.HashMap<net.minecraft.world.item.Item,Integer>();
                for(var c:plan.cells)if(c.quantity()>0){
                    absent.remove(c.state().getBlock());
                    totals.merge(c.item(),c.quantity(),Integer::sum);
                }
                var progress=plan.new Progress();
                h.assertTrue(totals.equals(progress.pending()),"Bill "+d+" "+sheet.key());
                for(int i=0;i<plan.cells.size();i++)progress.update(i,com.nucleolab.guide.Survey.Mark.MATCH);
                h.assertTrue(progress.complete() && progress.pending().values().stream().allMatch(count->count==0),
                        "Outstanding stock "+d+" "+sheet.key());
                int tier=Precision.tier(sheet,plan);
                if(sheet.shelf()==ConstructionBook.Shelf.PLANT)h.assertTrue(tier==2,"Plant "+sheet.key());
                if(sheet.shelf()==ConstructionBook.Shelf.FUSION||sheet.key().equals("heps_ring"))
                    h.assertTrue(tier==3,"Master "+sheet.key());
                if(Set.of("builders_yard","pool","cycle","school").contains(sheet.key()))
                    h.assertTrue(tier==0,"Bootstrap "+sheet.key());
                if(sheet.key().equals("pylon"))h.assertTrue(tier==1,"Backbone");
                if(Set.of("flash","extreme","install_vehicle_assembly_dock").contains(sheet.key()))
                    h.assertTrue(tier==2,"Clinical or expedition "+sheet.key());
            }
            h.assertTrue(absent.isEmpty(),"No work order "+d+" "+absent);
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void noPromotionOrNewSiteFromRepairOrders(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.EAST)){
            y.feeder.receiveEnergy(64000,false);
            for(String key:List.of("install_pgna_sorter","install_separation_tower")){
                h.assertTrue(!y.gun.accept(y.p,y.order(key)),"Fresh site accepted "+key);
                y.begin(key);var plan=y.supply(key);y.work();
                h.assertTrue(Crew.service(y.v).equals(SiteWork.Service.FIRST),"Repair XP "+key);
                y.clear(plan);
            }
        }
        h.succeed();
    }
    private static UseOnContext click(LabTestPlayer p,BlockPos target){
        return new UseOnContext(p,MAIN_HAND,new BlockHitResult(target.getCenter(),Direction.UP,target,false));
    }

    @GameTest(template="campus",batch="permits")
    public static void sealedKitsRejectBothHandsAndSnapshotPlacementWithoutRefundDrops(GameTestHelper h){
        var l=h.getLevel();
        var q=h.absolutePos(new BlockPos(14,4,14));
        l.setBlockAndUpdate(q.below(),Blocks.STONE.defaultBlockState());
        try(var p=new LabTestPlayer(l);var on=new PlacementRules(true)){
            p.setPos(q.south(2).getBottomCenter());
            for(Direction d:Direction.Plane.HORIZONTAL){
                p.setYRot(d.toYRot());
                for(var b:Precision.hosts()){
                    for(var hand:net.minecraft.world.InteractionHand.values()){
                        var kit=new ItemStack(b);
                        p.setItemInHand(hand,kit);
                        var ctx=new UseOnContext(p,hand,new BlockHitResult(q.getCenter(),Direction.UP,q.below(),false));
                        h.assertTrue(!kit.useOn(ctx).consumesAction()&&kit.getCount()==1&&l.isEmptyBlock(q),
                                "Direct activation "+hand+" "+d+" "+b);
                    }
                }
                // Route through the lower-level snapshot hook, as some automation does.
                p.setItemInHand(MAIN_HAND,Clinic.FLASH.toStack());
                h.assertTrue(!net.neoforged.neoforge.common.CommonHooks.onPlaceItemIntoWorld(click(p,q.below())).consumesAction()
                        && p.getMainHandItem().getCount()==1,"Bypassed permit");
                for(var pos:BlockPos.betweenClosed(q.offset(-3,0,-3),q.offset(3,3,3)))
                    h.assertTrue(l.isEmptyBlock(pos),"Orphan "+pos);
                h.assertTrue(l.getEntitiesOfClass(ItemEntity.class,new AABB(q).inflate(6)).isEmpty(),"Rollback dropped a kit");
            }
            var b=ConstructionBook.get("install_pgna_sorter").layout(Direction.SOUTH).cells.getFirst().state().getBlock();
            p.setItemInHand(MAIN_HAND,new ItemStack(b));
            try(var off=new PlacementRules(false)){
                h.assertTrue(p.getMainHandItem().useOn(click(p,q.below())).consumesAction()&&l.getBlockState(q).is(b)
                        &&p.getMainHandItem().isEmpty(),"Disabled setting");
            }
            h.assertTrue(required()&&l.getBlockEntity(q)!=null,"Re-enable must not remove installed machines");
            l.removeBlock(q,false);
            p.setItemInHand(MAIN_HAND,new ItemStack(b));
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            h.assertTrue(p.getMainHandItem().useOn(click(p,q.below())).consumesAction()&&l.getBlockState(q).is(b),
                    "Creative install");
        }
        h.succeed();
    }

    private static final class Yard implements AutoCloseable {
        final GameTestHelper h;
        final LabTestPlayer p,peer;
        final ServerLevel l;
        final Villager v;
        final BlockPos base,aim,box,table;
        final Works gun;
        final IItemHandler stock;
        final IEnergyStorage feeder;
        final Direction dir;
        Yard(GameTestHelper h,Direction d){this(h,d,0);}
        Yard(GameTestHelper h,Direction d,int heightOffset){
            this.h=h;l=h.getLevel();dir=d;
            p=new LabTestPlayer(l);peer=new LabTestPlayer(l);
            base=h.absolutePos(new BlockPos(18,4,18));
            aim=base.relative(d,7).above(heightOffset);
            box=base.relative(d.getClockWise());
            table=base.relative(d.getCounterClockWise());
            for(var pos:BlockPos.betweenClosed(base.offset(-6,-1,-6),base.offset(6,-1,6)))
                l.setBlock(pos,Blocks.STONE.defaultBlockState(),18);
            l.setBlockAndUpdate(base,CANNON.get().defaultBlockState().setValue(HORIZONTAL_FACING,d));
            l.setBlockAndUpdate(box,STORES.get().defaultBlockState());
            l.setBlockAndUpdate(table,TABLE.get().defaultBlockState());
            for(var q:List.of(base,box,table))Access.placed(l.getBlockEntity(q),p);
            gun=(Works)l.getBlockEntity(base);
            feeder=l.getCapability(Capabilities.EnergyStorage.BLOCK,base,Direction.DOWN);
            stock=l.getCapability(Capabilities.ItemHandler.BLOCK,box,Direction.UP);
            v=EntityType.VILLAGER.create(l);
            v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.NONE));
            v.setAge(0);
            v.setPos(gun.seat().getBottomCenter());
            l.addFreshEntity(v);
            p.setItemInHand(MAIN_HAND,BOARD.toStack());
            p.setPos(table.relative(d.getCounterClockWise()).getBottomCenter());
            peer.setPos(p.position());peer.setItemInHand(MAIN_HAND,BOARD.toStack());
            Crew.hire(p,(Works)l.getBlockEntity(table));
            h.assertTrue(Crew.engineer(v)&&Crew.assigned(v)&&v.getUUID().equals(p.getMainHandItem().get(EMPLOYEE.get())),"Job site");
            h.assertTrue(!Crew.bind(peer,v),"Unrelated board");
        }
        WorkOrder order(String key){return new WorkOrder(base,aim,dir,key);}
        void begin(String key){
            // Existing fault tests exercise the replacement of a previously installed controller.
            if(key.startsWith("install_")){
                var controller=ConstructionBook.get(key).layout(dir).at(BlockPos.ZERO).state().getBlock();
                l.setBlock(aim,controller.defaultBlockState(),18);
                Precision.remember(l,aim,controller);
                l.removeBlock(aim,false);
            }
            var o=order(key);
            h.assertTrue(o.select(p)&&gun.project()==null&&WorkOrder.take(peer,base)==null,"Packet alone");
            h.assertTrue(p.getMainHandItem().useOn(click(p,base)).consumesAction()&&gun.project()!=null
                    && Crew.at(v,gun)&&WorkOrder.take(p,base)==null,"Single use "+key);
        }
        Survey supply(String key){
            var s=ConstructionBook.get(key).layout(dir);
            int slot=0;
            for(var cell:s.cells)if(cell.quantity()>0){
                var offered=new ItemStack(cell.item(),cell.quantity());
                h.assertTrue(stock.insertItem(slot,offered,true).isEmpty()&&stock.getStackInSlot(slot).isEmpty(),"Quote");
                h.assertTrue(stock.insertItem(slot,offered,false).isEmpty()&&!offered.isEmpty(),"Supply "+cell.item());
                h.assertTrue(stock.extractItem(slot,64,false).isEmpty(),"Hopper");
                slot++;
            }
            return s;
        }
        void work(){
            for(int i=0;i<8 && gun.project()!=null;i++)gun.work(p);
            h.assertTrue(gun.project()==null&&gun.status().equals("complete"),"Commission "+gun.status()+" "+gun.trouble());
        }
        void matches(Survey s){
            for(var c:s.cells)h.assertTrue(Survey.matches(c.state(),l.getBlockState(aim.offset(c.pos()))),"Gap "+c);
        }
        void clear(Survey s){
            for(var c:s.cells)if(c.quantity()>0)l.removeBlock(aim.offset(c.pos()),false);
            for(var c:s.cells)h.assertTrue(l.isEmptyBlock(aim.offset(c.pos())),"Leftovers "+c);
        }
        @Override public void close(){
            if(gun.project()!=null)gun.cancel(p);
            v.discard();
            for(var q:List.of(base,box,table))l.removeBlock(q,false);
            p.close();peer.close();
        }
    }

    @GameTest(template="campus",batch="dispatch")
    public static void meadowGroundCoverClearsOnlyOnCommission(GameTestHelper h){
        try(var rule=new PlacementRules(true);var yard=new Yard(h,Direction.NORTH)){
            for(var protectedState:List.of(Blocks.WHEAT.defaultBlockState(),Blocks.BARREL.defaultBlockState(),
                    Blocks.OAK_SAPLING.defaultBlockState(),Blocks.REDSTONE_WIRE.defaultBlockState(),
                    Blocks.WATER.defaultBlockState(),Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS,2)))
                h.assertTrue(Survey.assess(Blocks.STONE.defaultBlockState(),protectedState)==Survey.Mark.WRONG,
                        "Preserve "+protectedState);
            var name="commission_pgna_sorter";
            var plan=yard.supply(name);
            var plants=List.of(Blocks.SHORT_GRASS,Blocks.DANDELION,Blocks.SNOW,Blocks.VINE);
            int n=0;
            for(var cell:plan.cells)if(cell.quantity()>0 && n<plants.size()){
                var q=yard.aim.offset(cell.pos());
                yard.l.setBlock(q.below(),Blocks.GRASS_BLOCK.defaultBlockState(),18);
                var brush=plants.get(n++).defaultBlockState();
                yard.l.setBlock(q,brush,18);
                h.assertTrue(Survey.assess(cell.state(),brush)==Survey.Mark.MISSING,"Replaceable at "+q+" "+brush);
            }
            h.assertTrue(n==4,"Full meadow fixture");
            yard.begin(name);
            yard.gun.work(yard.p);
            h.assertTrue(yard.gun.status().equals("power")&&yard.gun.charge()==0,"No clearance without power "+yard.gun.status());
            yard.feeder.receiveEnergy(64000,false);
            yard.work();
            yard.matches(plan);
            h.assertTrue(Crew.service(yard.v).projects()==1,"First build once");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void fourBearingsDebitOneKitPerRootAndPromoteOnlyOnNewJobs(GameTestHelper h){
        try(var rule=new PlacementRules(true)){
            for(var dir:Direction.Plane.HORIZONTAL)try(var site=new Yard(h,dir)){
                var gun=site.gun;
                h.assertTrue(!gun.accept(site.p,site.order("flash")) && !gun.accept(site.p,site.order("iter_tokamak")),
                        "No grade shortcut");
                h.assertTrue(!new WorkOrder(site.base,site.aim,Direction.DOWN,"pool").select(site.p)
                        && !new WorkOrder(site.base,site.aim,dir,"fake").select(site.p)
                        && !new WorkOrder(site.base,site.base.east(50),dir,"flash").select(site.p),"Forged order");
                site.feeder.receiveEnergy(64000,false);
                int points=0;
                for(var key:List.of("commission_separation_tower","commission_separation_tower","commission_pgna_sorter",
                        "commission_vehicle_assembly_dock","commission_neutron_chamber","commission_breeding_chamber","commission_collider_controller")){
                    var prior=Crew.service(site.v);
                    site.begin(key);
                    var drawing=site.supply(key);
                    int cost=drawing.total*SiteWork.UNIT_FE+SiteWork.CALIBRATION_FE;
                    int energy=gun.charge();
                    int receipts=site.p.getInventory().countItem(PROOF.get());
                    gun.work(site.peer);
                    h.assertTrue(gun.status().equals("owner") && energy==gun.charge(),"Cannot take over another's job");
                    for(int ticks=0;ticks<100&&gun.project()!=null;ticks++)gun.work(site.p);
                    h.assertTrue(gun.project()==null&&gun.status().equals("complete"),"Interlocked completion "+key+gun.status());site.matches(drawing);
                    h.assertTrue(energy-gun.charge()==cost && site.stock.getStackInSlot(0).isEmpty()
                            &&site.p.getInventory().countItem(PROOF.get())==receipts+1,"Debit / proof "+key);
                    var service=Crew.service(site.v);
                    if(prior.projects()==1&&key.equals("commission_separation_tower"))h.assertTrue(service.equals(prior),"Repeat XP");
                    else h.assertTrue(service.points()>points,"No experience "+key);
                    points=service.points();
                    site.begin(key);
                    gun.work(site.p);
                    h.assertTrue(gun.project()==null && site.p.getInventory().countItem(PROOF.get())==receipts+1
                            && energy-gun.charge()==cost && Crew.service(site.v).equals(service),"Replay "+key);
                    site.clear(drawing);
                }
                h.assertTrue(Crew.service(site.v).grade()==3 && site.v.getVillagerData().getLevel()==3 && !site.v.isNoAi(),"Master");
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void cannonRiserReservesItsSweptCellAndDelegatesDispatchAndRemoval(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(16,3,16));
        var cap=base.above();
        l.setBlockAndUpdate(base.below(),Blocks.IRON_BLOCK.defaultBlockState());
        try(var p=new LabTestPlayer(l);var rule=new PlacementRules(false)){
            for(var direction:Direction.Plane.HORIZONTAL){
                p.setYRot(direction.getOpposite().toYRot());
                p.setPos(base.relative(direction,3).getBottomCenter());
                p.setItemInHand(MAIN_HAND,CANNON.toStack());
                l.setBlockAndUpdate(cap,Blocks.CHEST.defaultBlockState());
                h.assertTrue(!p.getMainHandItem().useOn(click(p,base.below())).consumesAction()
                        &&l.isEmptyBlock(base)&&p.getMainHandItem().getCount()==1&&l.getBlockState(cap).is(Blocks.CHEST),"Overhead chest");
                l.removeBlock(cap,false);
                for(boolean upper:new boolean[]{false,true}){
                    p.setItemInHand(MAIN_HAND,CANNON.toStack());
                    h.assertTrue(p.getMainHandItem().useOn(click(p,base.below())).consumesAction()
                            &&p.getMainHandItem().isEmpty()&&l.getBlockState(base).getValue(HORIZONTAL_FACING)==direction,"Stand "+direction);
                    var target=cap.getBottomCenter().add(0,.25,0).subtract(p.getEyePosition());
                    p.setYRot((float)Math.toDegrees(Math.atan2(-target.x,target.z)));
                    p.setYHeadRot(p.getYRot());
                    p.setXRot((float)-Math.toDegrees(Math.atan2(target.y,target.horizontalDistance())));
                    var hit=(BlockHitResult)p.pick(p.blockInteractionRange(),1,false);
                    h.assertTrue(hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(cap)
                            &&!l.getBlockState(cap).getCollisionShape(l,cap).isEmpty(),"Upper ray "+direction+" "+hit.getBlockPos());
                    p.setItemInHand(MAIN_HAND,new ItemStack(Blocks.DIRT));
                    h.assertTrue(!p.getMainHandItem().useOn(click(p,base)).consumesAction()
                            &&l.getBlockState(cap).is(com.nucleolab.NucleoLab.STATION_TOP.get()),"Cap overwrite");
                    p.setItemInHand(MAIN_HAND,BOARD.toStack());
                    var order=new WorkOrder(base,base.relative(direction,8),direction,"pool");
                    var gun=(Works)l.getBlockEntity(base);
                    h.assertTrue(order.select(p)&&p.gameMode.useItemOn(p,l,p.getMainHandItem(),MAIN_HAND,hit).consumesAction()
                            &&gun.project()!=null,"Upper dispatch "+direction);
                    gun.cancel(p);
                    var which=upper?cap:base;
                    p.setItemInHand(MAIN_HAND,new ItemStack(Items.DIAMOND_PICKAXE));
                    h.assertTrue(p.gameMode.destroyBlock(which),"Harvest step");
                    h.assertTrue(l.isEmptyBlock(base)&&l.isEmptyBlock(cap),"Orphan cap/base");
                    int dropped=0;
                    for(var e:l.getEntitiesOfClass(ItemEntity.class,new AABB(base).inflate(3))){
                        h.assertTrue(e.getItem().is(CANNON.asItem()),"Unexpected drop");
                        dropped+=e.getItem().getCount();e.discard();
                    }
                    h.assertTrue(dropped==1,"Drop count "+dropped);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void stoppedOrVetoedAssemblySpendsNothingAndResumesAfterReload(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.WEST)){
            String key="install_separation_tower";
            y.begin(key);
            var s=y.supply(key);
            var gun=y.gun;var l=y.l;
            int cost=SiteWork.UNIT_FE*s.total+SiteWork.CALIBRATION_FE;
            y.feeder.receiveEnergy(cost-1,false);
            gun.work(y.p);
            h.assertTrue(gun.status().equals("power")&&l.isEmptyBlock(y.aim),"Live before commissioning fee");
            y.feeder.receiveEnergy(1,false);
            l.setBlockAndUpdate(y.aim.above(),Blocks.CHEST.defaultBlockState());
            gun.work(y.p);
            h.assertTrue(gun.status().equals("occupied")&&gun.trouble().equals(y.aim.above())
                    &&l.getBlockState(y.aim.above()).is(Blocks.CHEST),"Player property");
            l.removeBlock(y.aim.above(),false);
            var tag=gun.saveWithoutMetadata(l.registryAccess());
            gun.loadWithComponents(tag,l.registryAccess());
            h.assertTrue(gun.project()!=null&&gun.charge()==cost&&gun.project().drawing.equals(key),"Project reload");
            Consumer<BlockEvent.EntityPlaceEvent> stop=e->{if(e.getEntity()==y.p)e.setCanceled(true);};
            NeoForge.EVENT_BUS.addListener(stop);
            try{gun.work(y.p);}finally{NeoForge.EVENT_BUS.unregister(stop);}
            h.assertTrue(gun.status().equals("veto") && gun.charge()==cost && gun.project().installed()==0 &&
                    y.stock.getStackInSlot(0).getCount()==1 && l.isEmptyBlock(y.aim) && l.isEmptyBlock(y.aim.above())
                    && y.p.getInventory().countItem(PROOF.get())==0,"Veto leaked resources");
            y.work();y.matches(s);
            var controller=l.getBlockEntity(y.aim);
            h.assertTrue(y.v.getUUID().equals(controller.getPersistentData().getUUID("nucleolab:calibrated_by"))
                    &&y.p.getUUID().equals(Access.holder(controller)) && gun.charge()==0,"Paid owner");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void removingStoresInsideAnEventCannotInstallAnUnpaidMachine(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.NORTH)){
            y.begin("install_separation_tower");
            var s=y.supply("install_separation_tower");
            var kit=y.stock.getStackInSlot(0).copy();
            y.feeder.receiveEnergy(8000,false);
            Consumer<BlockEvent.EntityPlaceEvent> unplug=e->{
                if(e.getEntity()==y.p)y.l.removeBlock(y.box,false);
            };
            NeoForge.EVENT_BUS.addListener(unplug);
            try{y.gun.work(y.p);}finally{NeoForge.EVENT_BUS.unregister(unplug);}
            h.assertTrue(y.gun.status().equals("veto")&&y.gun.charge()==8000&&y.gun.project().installed()==0
                    &&y.p.getInventory().countItem(PROOF.get())==0,"Removed stores paid for a machine");
            for(var c:s.cells)h.assertTrue(y.l.isEmptyBlock(y.aim.offset(c.pos())),"Unpaid assembly");
            int returned=0;
            for(var drop:y.l.getEntitiesOfClass(ItemEntity.class,new AABB(y.box).inflate(3))){
                if(ItemStack.isSameItemSameComponents(kit,drop.getItem()))returned+=drop.getItem().getCount();
            }
            h.assertTrue(returned==kit.getCount()&&y.stock.getStackInSlot(0).isEmpty(),"Inventory break/drop");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void healthBoardMedicalLeaveAndProtectionControlActualInstallation(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            var v=y.v;
            var gun=y.gun;
            y.begin("install_pgna_sorter");
            y.feeder.receiveEnergy(4000,false);
            v.setData(Clinic.HEALTH,v.getData(Clinic.HEALTH).onset(Exposure.Lesion.GLIOMA));
            Referrals.health(v);
            gun.work(y.p);
            h.assertTrue(v.getData(Clinic.HEALTH).screened()&&gun.status().equals("supply")
                    &&v.getData(SERVICE).getBoolean("Referred") && v.getData(BADGE)>=5,"Early referral");
            Screening.advance(v,new Exposure.Air(0,0,0),12000,1,0);
            var plan=y.supply("install_pgna_sorter");
            gun.work(y.p);
            h.assertTrue(gun.status().equals("leave")&&!v.isNoAi()&&v.getData(Clinic.HEALTH).stage()>=2
                    &&v.getData(SERVICE).hasUUID("Escort")&&v.getData(SERVICE).getUUID("Escort").equals(y.p.getUUID())
                    &&gun.charge()==4000&&y.l.isEmptyBlock(y.aim),"Clinical stop");
            // Full tracer, report and therapy routes are separately exercised by OncologyGameTests.
            v.setData(Clinic.HEALTH,v.getData(Clinic.HEALTH).recover());
            Referrals.health(v);
            h.assertTrue(!v.getData(SERVICE).getBoolean("Referred") && v.getData(BADGE)==1,"Resolved");
            y.work();y.matches(plan);
            h.assertTrue(v.getData(Clinic.HEALTH).protection()>0,"No protective follow-up");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void aDangerousPostIsVacatedAndARealInjuryCannotEarnASafeShift(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            y.feeder.receiveEnergy(64000,false);
            var mob=EntityType.ZOMBIE.create(y.l);
            mob.setNoAi(true);
            mob.setPos(y.gun.seat().west(3).getBottomCenter());
            y.l.addFreshEntity(mob);
            y.begin("install_pgna_sorter");
            var plan=y.supply("install_pgna_sorter");
            y.gun.work(y.p);
            h.assertTrue(y.gun.status().equals("danger")&&!y.v.isNoAi()&&y.gun.charge()==64000
                    &&y.l.isEmptyBlock(y.aim)&&Crew.service(y.v).equals(SiteWork.Service.FIRST),"Shelter stop");
            var seat=y.gun.seat();
            y.v.setPos(seat.north(4).getBottomCenter());
            for(var q:BlockPos.betweenClosed(seat.offset(-4,0,-2),seat.offset(2,2,-2)))
                y.l.setBlock(q,Blocks.STONE.defaultBlockState(),18);
            y.v.getData(SERVICE).remove("Surveyed");
            y.gun.work(y.p);
            h.assertTrue(!mob.hasLineOfSight(y.v)&&y.gun.status().equals("danger")
                    &&y.gun.charge()==64000&&y.l.isEmptyBlock(y.aim),"Worker hidden but post exposed");
            for(var q:BlockPos.betweenClosed(seat.offset(-4,0,-2),seat.offset(2,2,-2)))
                y.l.setBlock(q,Blocks.AIR.defaultBlockState(),18);
            mob.discard();y.gun.cancel(y.p);
            y.v.setPos(y.gun.seat().north(3).getBottomCenter());
            y.v.setOnGround(true);
            var away=y.base.west(4);
            y.v.getNavigation().moveTo(away.getX()+.5,away.getY(),away.getZ()+.5,1.05);
            h.assertTrue(y.v.getNavigation().isInProgress(),"No competing walk");
            y.begin("install_pgna_sorter");y.gun.work(y.p);
            var route=y.v.getBrain().getMemory(net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET).orElseThrow();
            h.assertTrue(route.getTarget().currentBlockPosition().equals(y.gun.seat())&&y.gun.charge()==64000,
                    "Old route kept the engineer away from the seat");
            y.v.setPos(y.gun.seat().getBottomCenter());
            y.work();y.clear(plan);
            h.assertTrue(Crew.service(y.v).equals(SiteWork.Service.FIRST),"Repair must not confer seniority");
            var first=y.supply("commission_pgna_sorter");y.begin("commission_pgna_sorter");
            for(int n=0;n<100&&y.gun.project()!=null;n++)y.gun.work(y.p);
            y.matches(first);y.clear(first);
            h.assertTrue(Crew.service(y.v).safeRun()==1,"Return after danger");
            y.begin("install_pgna_sorter");y.supply("install_pgna_sorter");
            float hp=y.v.getHealth();
            y.v.hurt(y.l.damageSources().playerAttack(y.peer),2);
            h.assertTrue(y.v.getHealth()==hp&&Crew.service(y.v).safeRun()==1,"Unrelated player inflicted damage");
            h.assertTrue(y.v.hurt(y.l.damageSources().cactus(),1)&&y.v.getHealth()<hp
                    &&Crew.service(y.v).safeRun()==0,"Missed a short injury");
            y.work();y.clear(plan);
            h.assertTrue(Crew.service(y.v).safeRun()==0,"Injury counted as safe");
            y.begin("install_pgna_sorter");y.supply("install_pgna_sorter");y.work();
            h.assertTrue(Crew.service(y.v).safeRun()==1&&Crew.service(y.v).projects()==1&&
                    Crew.service(y.v).points()==2,"Paid recovery is possible without fresh XP");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void suspendedStorageFrameLeavesNoFalseHeadroom(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            var q=y.base.north(3);
            y.l.setBlockAndUpdate(q.above(),com.nucleolab.grid.Grid.RACK.get().defaultBlockState());
            y.l.setBlockAndUpdate(q.above().east(),com.nucleolab.grid.Grid.BUS.get().defaultBlockState());
            y.v.setPos(y.base.north(6).getBottomCenter());
            y.v.setOnGround(true);
            y.begin("install_pgna_sorter");
            y.gun.work(y.p);
            var path=y.v.getNavigation().getPath();
            h.assertTrue(path!=null&&path.canReach(),"Available aisle");
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++)
                h.assertFalse(path.getNodePos(i).equals(q)||path.getNodePos(i).equals(q.east()),"Head intersects suspended equipment");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void crewRoutesAroundStackedSorterAndGenerator(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            var q=y.base.north(3);
            y.l.setBlockAndUpdate(q,com.nucleolab.field.Field.PGNA.get().defaultBlockState());
            y.l.setBlockAndUpdate(q.above(),com.nucleolab.climate.ClimateContent.Kind.GENERATOR.get().defaultBlockState());
            y.v.setPos(y.base.north(6).getBottomCenter());
            y.v.setOnGround(true);
            y.begin("install_pgna_sorter");
            y.gun.work(y.p);
            var path=y.v.getNavigation().getPath();
            h.assertTrue(path!=null&&path.canReach(),"Open bypass");
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++)
                h.assertFalse(path.getNodePos(i).equals(q)||path.getNodePos(i).equals(q.above()),"Walked into the sorter");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void engineerStepsOffCentrifugeFootBeforeReturningToCannon(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            var q=y.base.north(2).west(2);
            var block=com.nucleolab.fuel.FuelContent.CENTRIFUGE.get();
            var state=block.defaultBlockState().setValue(com.nucleolab.machine.FloorInstrumentBlock.MODE,
                    com.nucleolab.machine.FloorInstrumentBlock.Mode.WEST);
            y.l.setBlockAndUpdate(q,state);
            block.setPlacedBy(y.l,q,state,y.p,new ItemStack(block));
            h.assertTrue(y.l.getBlockState(q.above()).getBlock() instanceof com.nucleolab.machine.InstrumentSection,"Tall rotor");
            y.v.setPos(q.getX()+.075,q.getY()+.3125,q.getZ()+.1375);
            y.v.setOnGround(true);
            h.assertTrue(y.l.noCollision(y.v),"Occupied edge");
            y.begin("install_pgna_sorter");
            y.gun.work(y.p);
            var target=y.v.getNavigation().getTargetPos();
            h.assertTrue(q.west().equals(target)||q.north().equals(target),"Walk off the rim first, not through the rotor: "+target);
            h.assertTrue(y.v.blockPosition().equals(q),"No rescue teleport");
            y.v.setPos(target.getBottomCenter());
            y.gun.work(y.p);
            var path=y.v.getNavigation().getPath();
            h.assertTrue(path!=null&&path.canReach()&&path.getTarget().equals(y.gun.seat()),"Resume original job");
            for(int i=path.getNextNodeIndex();i<path.getNodeCount();i++)
                h.assertFalse(path.getNodePos(i).equals(q),"Re-entered the rotor");
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void returningCrewDetoursAroundAParkedRover(GameTestHelper h){
        try(var rule=new PlacementRules(true);var y=new Yard(h,Direction.SOUTH)){
            y.v.setPos(y.base.north(6).getBottomCenter());
            y.v.setOnGround(true);
            y.begin("install_pgna_sorter");
            y.gun.work(y.p);
            var nav=y.v.getNavigation();
            h.assertTrue(nav.isInProgress()&&nav.getPath().canReach(),"Straight route");
            var car=com.nucleolab.expedition.Rover.place(y.l,y.base.north(3).getBottomCenter(),90);
            h.assertTrue(car!=null,"Clear road");
            var straight=nav.getPath();
            y.gun.work(y.p);
            var path=nav.getPath();
            h.assertTrue(path!=null&&path!=straight&&path.canReach()&&path.getTarget().equals(y.gun.seat()),
                    "Rover did not trigger a walkable detour");
            for(int i=0;i<path.getNodeCount();i++){
                var box=y.v.getDimensions(Pose.STANDING).makeBoundingBox(path.getNodePos(i).getBottomCenter());
                h.assertTrue(!box.intersects(car.getBoundingBox()),"Waypoint intersects body");
                for(var part:car.getParts())h.assertTrue(!box.intersects(part.getBoundingBox()),"Waypoint intersects wheel");
            }
            car.discard();
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void longWalkKeepsTheBoundEngineerOnlyWhileSupervised(GameTestHelper h){
        try(var y=new Yard(h,Direction.SOUTH)){
            y.l.addNewPlayer(y.p);
            try{
                var tag=y.v.getData(SERVICE);
                var board=y.p.getMainHandItem();
                h.assertTrue(Crew.bind(y.p,y.v),"Select engineer");
                y.v.setPos(y.base.north(4).getBottomCenter());
                y.p.setPos(y.base.north(4).east(4).getBottomCenter());
                long now=y.l.getGameTime();
                y.v.tickCount=100+Math.floorMod(-y.v.getId(),10);
                var tick=new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(y.v);
                // Last steering sample before the original one-minute deadline.
                tag.putLong("EscortUntil",now+1);
                Crew.tick(tick);
                h.assertTrue(tag.getLong("EscortUntil")>now+10,"Active walk expires before next steering sample");
                for(boolean wrongBoard:new boolean[]{true,false}){
                    y.p.setItemInHand(MAIN_HAND,wrongBoard?BOARD.toStack():board);
                    if(!wrongBoard)y.p.setPos(y.base.east(36).getBottomCenter());
                    tag.putLong("EscortUntil",now+1);
                    Crew.tick(tick);
                    h.assertTrue(tag.getLong("EscortUntil")==now+1,"Unattended walk extended");
                }
                y.p.setPos(y.base.north(4).east(4).getBottomCenter());
                tag.putLong("EscortUntil",now-1);
                Crew.tick(tick);
                h.assertTrue(!tag.hasUUID("Escort")&&Crew.assigned(y.v),"Timeout should end walking, not employment");
            }finally{y.l.removePlayerImmediately(y.p,Entity.RemovalReason.DISCARDED);}
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void escortHoldsAtTheKerbBetweenPathSamplesAndReleasesWithTheBoard(GameTestHelper h){
        try(var y=new Yard(h,Direction.SOUTH)){
            var curb=y.base.north(4);
            y.v.setPos(curb.getBottomCenter());
            y.v.setOnGround(true);
            y.p.setPos(curb.east().getBottomCenter());
            y.l.addNewPlayer(y.p);
            try{
                var key=net.minecraft.world.entity.ai.memory.MemoryModuleType.WALK_TARGET;
                var brain=y.v.getBrain();
                var old=new net.minecraft.world.entity.ai.memory.WalkTarget(curb.west(4),1,0);
                var nav=y.v.getNavigation();
                var board=y.p.getMainHandItem();
                for(int phase=0;phase<10;phase++){
                    y.v.tickCount=phase+100;
                    brain.setMemory(key,old);
                    h.assertTrue(nav.moveTo(curb.getX()-3.5,curb.getY(),curb.getZ()+.5,1),"No starting route");
                    Crew.tick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(y.v));
                    h.assertTrue(nav.isDone()&&!brain.hasMemoryValue(key),"Unwanted departure "+phase);
                    y.p.setItemInHand(MAIN_HAND,ItemStack.EMPTY);
                    brain.setMemory(key,old);
                    Crew.tick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(y.v));
                    h.assertTrue(brain.hasMemoryValue(key)&&!y.v.isNoAi(),"Holding the villager without the board");
                    y.p.setItemInHand(MAIN_HAND,board);
                }
            }finally{y.l.removePlayerImmediately(y.p,Entity.RemovalReason.DISCARDED);}
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="crew_walk",timeoutTicks=240)
    public static void crewWalksFromTheClinicPastAWheeledVehicleAndAroundTheBarrel(GameTestHelper h){
        var y=new Yard(h,Direction.SOUTH);
        // The side buffer is one block high, but the path across the barrel
        // would put this adult through the arch over the operating position.
        y.l.setBlockAndUpdate(y.base.east(),com.nucleolab.power.PowerContent.BUFFER.get().defaultBlockState());
        y.l.setBlockAndUpdate(y.gun.seat().above(3),Blocks.SMOOTH_STONE.defaultBlockState());
        y.v.setPos(y.base.south(6).east(2).getBottomCenter());
        y.v.setOnGround(true);
        var car=com.nucleolab.expedition.Rover.place(y.l,y.base.south(3).getBottomCenter(),90);
        h.assertTrue(car!=null,"No car");
        var plan=y.supply("commission_pgna_sorter");
        y.feeder.receiveEnergy(plan.total*SiteWork.UNIT_FE+SiteWork.CALIBRATION_FE,false);
        y.begin("commission_pgna_sorter");
        h.onEachTick(()->{
            if(h.getTick()%5!=0)return;
            if(y.gun.project()!=null)y.gun.work(y.p);
            if(y.gun.project()==null){
                y.matches(plan);
                h.assertTrue(y.v.distanceToSqr(y.gun.seat().getBottomCenter())<1
                        && y.gun.charge()==0 && Crew.service(y.v).projects()==1,"Remote installation");
                car.discard();y.close();h.succeed();
            }else if(h.getTick()>215){
                var at=y.v.position();
                var route=y.v.getNavigation().getPath();
                var where=route==null||route.isDone()?"ended":route.getNextNodePos().toShortString();
                car.discard();y.close();
                h.fail("Stranded at "+at+" heading to "+where);
            }
        });
    }

    @GameTest(template="campus",batch="dispatch")
    public static void dismountSkipsPortalBlocksEvenOnSolidGround(GameTestHelper h){
        try(var y=new Yard(h,Direction.EAST)){
            var car=com.nucleolab.expedition.Rover.place(y.l,y.base.south(4).getBottomCenter(),0);
            h.assertTrue(car!=null,"Clear road");
            var pos=car.getDismountLocationForPassenger(y.v);
            var floor=BlockPos.containing(pos);
            h.assertTrue(Escort.clearOfPortals(y.l,new AABB(floor)),"Empty shoulder");
            for(var portal:List.of(Blocks.NETHER_PORTAL,Blocks.END_PORTAL)){
                y.l.setBlock(floor,portal.defaultBlockState(),18);
                var next=car.getDismountLocationForPassenger(y.v);
                h.assertTrue(!Escort.clearOfPortals(y.l,new AABB(floor))
                        &&!BlockPos.containing(next).equals(floor)
                        &&Escort.clearOfPortals(y.l,y.v.getDimensions(Pose.STANDING).makeBoundingBox(next)),"Unsafe exit "+portal);
                y.l.removeBlock(floor,false);
            }
            car.discard();
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void teamDriverAndNamedEngineerAreDistinctPassengersOnLandAndAtSea(GameTestHelper h){
        try(var y=new Yard(h,Direction.EAST)){
            var parking=y.base.south(4).getBottomCenter();
            for(boolean land:new boolean[]{true,false}){
                Entity car=land?com.nucleolab.expedition.Rover.place(y.l,parking,0):SeaLab.SHIP.get().create(y.l);
                h.assertTrue(car!=null,"Vehicle needs a clear field");
                if(!land){car.setPos(parking);y.l.addFreshEntity(car);}
                y.p.setPos(car.position().add(2,0,0));y.peer.setPos(y.p.position());
                y.v.setPos(car.position().add(-1,0,0));
                y.peer.setItemInHand(MAIN_HAND,y.p.getMainHandItem().copy());
                h.assertTrue(!Escort.board(y.peer,car)&&!y.v.isPassenger(),"Stolen clipboard");
                h.assertTrue(Escort.board(y.p,car)&&car.getFirstPassenger()==y.p && y.v.getVehicle()==car
                        && car.getPassengers().size()==2,"Two seats "+car);
                y.p.stopRiding();
                h.assertTrue(!y.peer.startRiding(car),"Passenger hijack");
                y.v.stopRiding();car.discard();
                for(int i=0;i<=60;i++){y.p.baseTick();y.v.baseTick();}
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void declinedSecondSeatLeavesDriverAtTheKerb(GameTestHelper h){
        try(var y=new Yard(h,Direction.EAST)){
            var parking=y.base.south(4).getBottomCenter();
            for(boolean land:new boolean[]{true,false}){
                Entity vehicle=land?com.nucleolab.expedition.Rover.place(y.l,parking,0):SeaLab.SHIP.get().create(y.l);
                h.assertTrue(vehicle!=null,"Vehicle placement");
                if(!land){vehicle.setPos(parking);y.l.addFreshEntity(vehicle);}
                var door=parking.add(-2.25,0,.125);
                var passenger=parking.add(-2,0,1);
                y.p.setPos(door);y.v.setPos(passenger);
                h.assertTrue(Escort.board(y.p,vehicle),"First trip");
                y.p.stopRiding();
                // The driver gets out first. A delayed crew exit leaves the
                // second seat in cooldown when the driver can board again.
                for(int i=0;i<=Entity.BOARDING_COOLDOWN;i++)y.p.baseTick();
                y.v.stopRiding();
                y.p.setPos(door);y.v.setPos(passenger);
                h.assertTrue(!Escort.board(y.p,vehicle),"Passenger cooldown was bypassed");
                h.assertTrue(!vehicle.isVehicle()&&!y.p.isPassenger()&&!y.v.isPassenger(),"Partial boarding");
                h.assertTrue(y.p.position().distanceToSqr(door)<1e-8,"Driver moved on failed boarding "+vehicle+" "+y.p.position());
                for(int i=0;i<=Entity.BOARDING_COOLDOWN;i++){y.p.baseTick();y.v.baseTick();}
                h.assertTrue(Escort.board(y.p,vehicle),"Retry after cooldown");
                y.p.stopRiding();y.v.stopRiding();vehicle.discard();
                for(int i=0;i<=Entity.BOARDING_COOLDOWN;i++){y.p.baseTick();y.v.baseTick();}
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void dockedEngineerWaitsForSpaceAndStepsBesideTheDriverOnEveryBearing(GameTestHelper h){
        try(var y=new Yard(h,Direction.SOUTH)){
            var centre=y.base.south(11).below();
            y.p.setPos(centre.above().getBottomCenter());
            y.l.addNewPlayer(y.p);
            try{
                for(var d:Direction.Plane.HORIZONTAL){
                    var at=centre.getBottomCenter().relative(d,.21);
                    var first=centre.relative(d.getCounterClockWise(),2);
                    var next=first.relative(d);
                    y.l.setBlock(first,Blocks.SPRUCE_PLANKS.defaultBlockState(),18);
                    var ship=SeaLab.SHIP.get().create(y.l);
                    ship.moveTo(at,d.toYRot(),0);
                    y.l.addFreshEntity(ship);
                    y.v.setPos(at.add(1,1,0));
                    y.p.setPos(at.add(-1,1,0));
                    h.assertTrue(Escort.board(y.p,ship),"Board "+d);
                    y.p.stopRiding();
                    // Leave the driver on the only dry tile. A villager must not
                    // be deposited on the driver, in water, or on an air block.
                    y.p.setPos(first.above().getBottomCenter().relative(d,.21));
                    y.v.tickCount=100+Math.floorMod(-y.v.getId(),10);
                    Crew.tick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(y.v));
                    h.assertTrue(y.v.getVehicle()==ship,"No free berth "+d);
                    y.l.setBlock(next,Blocks.SPRUCE_PLANKS.defaultBlockState(),18);
                    Crew.tick(new net.neoforged.neoforge.event.tick.EntityTickEvent.Post(y.v));
                    h.assertTrue(!y.v.isPassenger()&&y.v.blockPosition().equals(next.above())
                            &&!y.v.getBoundingBox().intersects(y.p.getBoundingBox()),"Missed free berth "+d);
                    y.l.removeBlock(first,false);y.l.removeBlock(next,false);ship.discard();
                    for(int i=0;i<=60;i++){y.p.baseTick();y.v.baseTick();}
                }
            }finally{y.l.removePlayerImmediately(y.p,Entity.RemovalReason.DISCARDED);}
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="permits")
    public static void realPackedCraftsNeedPowerAndDoNotConfiscateLegacyVehicles(GameTestHelper h){
        var l=h.getLevel();var q=h.absolutePos(new BlockPos(3,3,3));
        l.setBlockAndUpdate(q,SLIP.get().defaultBlockState());
        var dock=(Works)l.getBlockEntity(q);
        var io=l.getCapability(Capabilities.ItemHandler.BLOCK,q,Direction.WEST);
        var power=l.getCapability(Capabilities.EnergyStorage.BLOCK,q,Direction.UP);
        var tick=SLIP.get().getTicker(l,dock.getBlockState(),WORKS.get());
        try(var p=new LabTestPlayer(l);var rule=new PlacementRules(true)){
            p.setPos(q.south(2).getBottomCenter());
            for(boolean land:new boolean[]{true,false}){
                var id=com.nucleolab.NucleoLab.id(land?"rover_kit":"sounder_kit");
                var crafted=l.getRecipeManager().byKey(id).orElseThrow().value().getResultItem(l.registryAccess()).copy();
                var old=new ItemStack(crafted.getItem());
                h.assertTrue(Precision.hull(p,old)&&!Precision.hull(p,crafted) && !io.isItemValid(0,old),"Stored kit care");
                try(var optional=new PlacementRules(false)){h.assertTrue(Precision.hull(p,crafted),"Optional dock");}
                int fe=land?1600:3200, duration=land?80:140;
                h.assertTrue(!io.isItemValid(1,crafted)&&io.insertItem(0,crafted,false).isEmpty()
                        &&io.extractItem(0,1,false).isEmpty(),"Dock input/output");
                power.receiveEnergy(fe-1,false);
                for(int i=0;i<duration;i++)tick.tick(l,q,dock.getBlockState(),dock);
                h.assertTrue(io.getStackInSlot(1).isEmpty() && power.getEnergyStored()==fe-1,"Insufficient power");
                power.receiveEnergy(1,false);
                for(int i=1;i<duration;i++)tick.tick(l,q,dock.getBlockState(),dock);
                h.assertTrue(io.getStackInSlot(1).isEmpty(),"Premature dispatch");
                tick.tick(l,q,dock.getBlockState(),dock);
                var result=io.extractItem(1,64,false);
                h.assertTrue(ItemStack.matches(result,old)&&Precision.hull(p,result)&&power.getEnergyStored()==0
                        &&io.getStackInSlot(0).isEmpty()&&io.extractItem(1,64,false).isEmpty(),"One commissioned vehicle");
            }
        }
        h.succeed();
    }

    @GameTest(template="campus",batch="dispatch")
    public static void researchPoolReturnsEveryBucketWithoutBlockingTheNextDelivery(GameTestHelper h){
        // Rim at template y=10, grid at y=1, headroom at 11, all within the 12-high campus.
        try(var y=new Yard(h,Direction.SOUTH,-3)){
            var drawing=ConstructionBook.get("research").layout(y.dir);
            int water=0;
            // An adjoining source can flow into an unfilled cell while the operator
            // fetches more buckets. Only that same fluid may be topped up.
            var cell=drawing.cells.stream().filter(c->c.item()==Items.WATER_BUCKET).findFirst().orElseThrow();
            var wet=y.aim.offset(cell.pos());
            y.l.setBlock(wet,Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL,4),18);
            y.begin("research");y.feeder.receiveEnergy(64000,false);
            for(int i=0;i<drawing.total*2&&y.gun.project()!=null;i++){
                y.gun.work(y.p);
                if(y.gun.status().equals("supply")){
                    var c=drawing.at(y.gun.trouble().subtract(y.aim));
                    var stack=new ItemStack(c.item(),c.quantity());
                    if(stack.is(Items.WATER_BUCKET))water++;
                    var rest=net.neoforged.neoforge.items.ItemHandlerHelper.insertItemStacked(y.stock,stack,false);
                    h.assertTrue(rest.isEmpty(),"Storage blocked at bucket "+water);
                }
            }
            h.assertTrue(y.gun.status().equals("complete") && water==288,"Research pool "+y.gun.status()+" at "+y.gun.trouble()+", water="+water);
            y.matches(drawing);
            int returned=0;
            for(int i=0;i<y.stock.getSlots();i++){
                var quoted=y.stock.extractItem(i,64,true);
                var got=y.stock.extractItem(i,64,false);
                h.assertTrue(ItemStack.matches(quoted,got) && (got.isEmpty()||got.is(Items.BUCKET)
                        &&got.getCount()<=got.getMaxStackSize()),"Unexpected residue");
                returned+=got.getCount();
            }
            h.assertTrue(returned==water,"Buckets lost or duplicated");
        }
        h.succeed();
    }
}
