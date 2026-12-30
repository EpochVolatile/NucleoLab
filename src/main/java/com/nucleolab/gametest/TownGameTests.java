package com.nucleolab.gametest;

import com.nucleolab.climate.*;
import com.nucleolab.light.*;
import com.nucleolab.oncology.*;
import com.nucleolab.physics.climate.TownEvolution.*;
import com.nucleolab.power.PowerContent;
import com.nucleolab.team.Access;
import com.nucleolab.town.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.climate.ClimateContent.Kind.*;
import static com.nucleolab.light.Lighting.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.LIT;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class TownGameTests {
    private static ClimateUnit set(ServerLevel l,BlockPos p,ClimateContent.Kind kind){
        l.setBlockAndUpdate(p,kind.get().defaultBlockState());return (ClimateUnit)l.getBlockEntity(p);
    }
    private static Villager person(ServerLevel l,BlockPos p,boolean doctor){
        l.setBlock(p.below(),Blocks.STONE.defaultBlockState(),18);
        var v=new Villager(EntityType.VILLAGER,l);
        v.setNoAi(true);v.setPersistenceRequired();v.moveTo(p.getX()+.5,p.getY(),p.getZ()+.5,0,0);
        v.setVillagerData(v.getVillagerData().setProfession(doctor?Clinic.PHYSICIAN.get():ClimateContent.MENTOR.get()));
        l.addFreshEntity(v);return v;
    }
    private static void battery(ServerLevel l,BlockPos p){
        l.setBlockAndUpdate(p,PowerContent.TURBINE.get().defaultBlockState());
        var unit=l.getBlockEntity(p);
        var tag=unit.saveWithoutMetadata(l.registryAccess());tag.putInt("energy",84000);
        unit.loadWithComponents(tag,l.registryAccess());
    }
    @GameTest(template="lab")
    public static void survivalCanAssembleBothMemorialPartsWithoutSneaking(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(4,1,4));
        l.setBlockAndUpdate(base,Blocks.STONE.defaultBlockState());
        try(var user=new LabTestPlayer(l)){
            user.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            for(var part:List.of(Town.PLINTH,Town.ORBIT)){
                user.setPos(base.getCenter().add(0,.5,-1.6));
                var hit=new net.minecraft.world.phys.BlockHitResult(base.getCenter().add(0,.5,0),Direction.UP,base,false);
                user.setItemInHand(InteractionHand.MAIN_HAND,part.toStack());
                user.gameMode.useItemOn(user,l,user.getMainHandItem(),InteractionHand.MAIN_HAND,hit);
                base=base.above();
                h.assertTrue(l.getBlockState(base).is(part.get())&&user.getMainHandItem().isEmpty(),
                        "Ordinary right-click must place and pay for "+part.getId());
            }
            var hit=new net.minecraft.world.phys.BlockHitResult(base.getCenter(),Direction.NORTH,base,false);
            var result=user.gameMode.useItemOn(user,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,hit);
            h.assertTrue(result.consumesAction(),"Empty hand must still inspect the memorial");
            l.removeBlock(base,false);
            var below=base.below();
            var top=new net.minecraft.world.phys.BlockHitResult(below.getCenter().add(0,.5,0),Direction.UP,below,false);
            user.setItemInHand(InteractionHand.OFF_HAND,Town.ORBIT.toStack());
            h.assertTrue(!user.gameMode.useItemOn(user,l,ItemStack.EMPTY,InteractionHand.MAIN_HAND,top).consumesAction(),
                    "Plinth must also let the secondary hand place the upper part");
            user.gameMode.useItemOn(user,l,user.getOffhandItem(),InteractionHand.OFF_HAND,top);
            h.assertTrue(l.getBlockState(base).is(Town.ORBIT.get())&&user.getOffhandItem().isEmpty(),"Off hand places once");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void foldedLanternAndOrbitalModelsMatchSelectionInFourDirections(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(2,2,2));
        for(var d:Direction.Plane.HORIZONTAL)for(var b:List.of(Town.ORBIT.get(),Town.PLINTH.get(),LANTERN.get())){
            var s=b.defaultBlockState().setValue(LightBlock.FACE,d);
            var mesh=b instanceof Memorial m?m.mesh(d):Memorial.lantern(d);
            h.assertTrue(s.getCollisionShape(l,p)==mesh.shape()&&s.getShape(l,p)==mesh.shape(),"Geometry "+b+" "+d);
            var box=mesh.shape().bounds();
            h.assertTrue(box.minX>=0&&box.minY>=0&&box.minZ>=0&&box.maxX<=1&&box.maxY<=1&&box.maxZ<=1,"Out of cell");
            h.assertTrue(mesh.parts().size()>30&&mesh.shape().toAabbs().size()>5,"Missing geometry");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=175)
    public static void flushTrenchCoverCarriesOnlyVerticalConduit(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(4,3,4));
        var cover=COVER.get().defaultBlockState();
        var shape=cover.getCollisionShape(l,p);
        h.assertTrue(shape==Walkover.MESH.shape()&&shape==cover.getShape(l,p)
                &&shape.bounds().maxY==1&&shape.bounds().minY==0,"Inspect and walk on the same flush cover");
        for(var d:Direction.values())
            h.assertTrue(Wire.joins(cover,d)==d.getAxis().isVertical(),"Vertical gland "+d);
        for(double x:new double[]{0,.2,.4})for(double z:new double[]{0,.2,.4}){
            var foot=net.minecraft.world.phys.shapes.Shapes.box(x,.999,z,x+.6,1,z+.6);
            h.assertTrue(net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(shape,foot,
                    net.minecraft.world.phys.shapes.BooleanOp.AND),"Walk across the deck");
        }
        l.setBlockAndUpdate(p,cover);
        l.setBlockAndUpdate(p.below(),FEED.get().defaultBlockState());
        battery(l,p.below().east());
        l.setBlockAndUpdate(p.above(),FLOOD.get().defaultBlockState());
        l.setBlockAndUpdate(p.west(),WIRE.get().defaultBlockState());
        var side=p.west().above();
        l.setBlockAndUpdate(side,FLOOD.get().defaultBlockState());
        h.runAfterDelay(20,()->{
            var vertical=(LightPoint)l.getBlockEntity(p.above());
            var lateral=(LightPoint)l.getBlockEntity(side);
            h.assertTrue(vertical.certified(l.getGameTime())&&lateral.remaining(l.getGameTime())==0,
                    "The buried feeder must not energize a side branch");
            l.removeBlock(p,false);
        });
        h.runAfterDelay(104,()->{
            h.assertTrue(!l.getBlockState(p.above()).getValue(LIT),"Supply cut when cover removed");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=180)
    public static void anonymousAndMixedPowerCannotCertifyALamp(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(3,3,3));
        l.setBlockAndUpdate(p,FEED.get().defaultBlockState());
        l.setBlockAndUpdate(p.below(),STRIP.get().defaultBlockState());
        var f=(Feed)l.getBlockEntity(p);
        f.receiveFromGrid();
        var port=f.input(Direction.UP);
        var point=(LightPoint)l.getBlockEntity(p.below());
        h.assertTrue(f.metered(20)==20&&port.receiveEnergy(20,false)==20,"Mixed input");
        h.runAfterDelay(7,()->{
            h.assertTrue(point.remaining(l.getGameTime())>0&&!point.certified(l.getGameTime()),"Mixed pulse");
            h.assertTrue(f.metered(40)==40,"Pure next pulse");
        });
        h.runAfterDelay(47,()->{
            h.assertTrue(point.certified(l.getGameTime()),"Earn verified light only after mixed time expires");
            h.assertTrue(port.receiveEnergy(40,false)==40,"Ordinary next pulse");
        });
        h.runAfterDelay(77,()->{
            h.assertTrue(point.certified(l.getGameTime()),"The next dirty payment must not revoke the current paid interval early");
        });
        h.runAfterDelay(85,()->{
            h.assertTrue(!point.certified(l.getGameTime())&&point.remaining(l.getGameTime())>0,"Dirty regular service");
            h.succeed();
        });
    }

    @GameTest(template="lab",timeoutTicks=140)
    public static void firstUnverifiedFeCannotPoisonAllLaterCleanBills(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(4,4,4));
        l.setBlockAndUpdate(p,FEED.get().defaultBlockState());
        l.setBlockAndUpdate(p.below(),STRIP.get().defaultBlockState());
        var panel=(Feed)l.getBlockEntity(p);
        var light=(LightPoint)l.getBlockEntity(p.below());
        panel.receiveFromGrid();
        var supply=panel.input(Direction.UP);
        h.assertTrue(supply.receiveEnergy(1,false)==1&&panel.metered(79)==79,"Fill a two-period buffer");
        h.runAfterDelay(9,()->{
            h.assertTrue(panel.spent()==40&&!light.certified(l.getGameTime()),"Reject the first mixed period");
            h.assertTrue(panel.metered(40)==40,"Keep the buffer non-empty");
        });
        h.runAfterDelay(46,()->{
            h.assertTrue(panel.spent()==80&&light.certified(l.getGameTime()),"Second period is entirely metered");
            h.assertTrue(panel.metered(40)==40,"Replenish");
        });
        h.runAfterDelay(91,()->{
            h.assertTrue(panel.spent()==120&&supply.getEnergyStored()==40&&light.certified(l.getGameTime()),
                    "Verified service recovers with no loss, surplus or manual reset");
            h.succeed();
        });
    }

    @GameTest(template="megaplant",batch="school_outreach")
    public static void unloadedNeighbourIsNeverImportedForACensus(GameTestHelper h){
        var l=h.getLevel();var p=h.absolutePos(new BlockPos(22,2,22)).atY(171);
        int z=(p.getZ()>>4)*16+15;
        while(l.isLoaded(new BlockPos(p.getX(),171,z+1)))z+=16;
        var edge=new BlockPos(p.getX(),171,z);
        // Block.UPDATE_ALL invokes vanilla neighbour updates before we can measure the census.
        l.setBlock(edge,PODIUM.get().defaultBlockState(),18);
        var school=(ClimateUnit)l.getBlockEntity(edge);
        h.assertTrue(l.isLoaded(edge)&&!l.isLoaded(edge.south()),"Real unloaded border before the observation");
        var data=TownBook.get(l);var row=data.inspect(l,school);
        h.assertTrue(row.need()==Need.SLEEP&&!l.isLoaded(edge.south()),"Census must not open neighbours");
        h.assertTrue(data.progress(edge).points()==0&&!l.isLoaded(edge.south()),"Credit while asleep");
        l.setBlock(edge,Blocks.AIR.defaultBlockState(),18);h.succeed();
    }

    @GameTest(template="megaplant",batch="irrigation")
    public static void realDesalinationServesTwoIndependentSchoolsOnlyAfterPassingInterlocks(GameTestHelper h){
        var l=h.getLevel();
        var origin=h.absolutePos(new BlockPos(23,1,4));
        try(var user=new LabTestPlayer(l)){
            user.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(origin));
            user.setYRot(0);
            try{
                var c=user.createCommandSourceStack().withPermission(4);
                int built=l.getServer().getCommands().getDispatcher().execute("nucleolab civilization_pavilion instant",c);
                h.assertTrue(built==1,"Real municipal plant");
            }catch(com.mojang.brigadier.exceptions.CommandSyntaxException x){throw new AssertionError(x);}
            var here=origin.offset(-10,1,6);
            var plant=(com.nucleolab.civ22.NuclearCogenerationBlockEntity)l.getBlockEntity(here);
            var one=set(l,here.above(18),PODIUM);
            var two=set(l,here.above(53),PODIUM);
            var outside=set(l,here.above(65),PODIUM);
            var mode=com.nucleolab.physics.civ22.NuclearCogenerationSimulator.CogenMode.DISTRICT_HEAT_AND_DESAL;
            plant.configure(mode,true,false,true);
            h.assertTrue(!plant.dispatchMunicipalDelivery(user)&&one.irrigation()==0&&two.irrigation()==0,
                    "Pressure trip blocks both villages");
            plant.configure(mode,true,true,true);
            h.assertTrue(plant.dispatchMunicipalDelivery(user)&&plant.monumentalScale(),"Full-scale delivery");
            h.assertTrue(one.irrigation()==24000&&two.irrigation()==24000&&outside.irrigation()==0,"Municipal coverage");
            h.assertTrue(plant.dispatchMunicipalDelivery(user)&&one.irrigation()==24000,"No double credit");
            var n=one.saveWithoutMetadata(l.registryAccess());
            l.removeBlock(one.getBlockPos(),false);
            var replacement=set(l,here.above(18),PODIUM);
            h.assertTrue(replacement.irrigation()==0&&two.irrigation()==24000,"Replacing one school preserves the other only");
            replacement.loadWithComponents(n,l.registryAccess());
            h.assertTrue(replacement.irrigation()==24000,"Irrigation survives NBT");
            var book=TownBook.get(l);
            h.assertTrue(book.farmBonus(l,here.above(18))==0,"Water alone cannot replace the other services");
            l.removeBlock(replacement.getBlockPos(),false);
            l.removeBlock(two.getBlockPos(),false);
            l.removeBlock(outside.getBlockPos(),false);
        }
        h.succeed();
    }

    private static int cropEvents(ServerLevel l,BlockPos p){
        // Both plots lie beyond the six-block school teardown. They share the
        // high-altitude test layer with subsequent full-scale campus surveys.
        var soil=l.getBlockState(p.below());
        var plant=l.getBlockState(p);
        try{
            l.setBlockAndUpdate(p.below(),Blocks.FARMLAND.defaultBlockState());
            l.setBlockAndUpdate(p,Blocks.WHEAT.defaultBlockState());
            int grown=0;
            for(int i=0;i<512;i++){
                var event=new net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre(l,p,l.getBlockState(p));
                ClimateEvents.crops(event);
                if(event.getResult()==net.neoforged.neoforge.event.level.block.CropGrowEvent.Pre.Result.GROW)grown++;
            }
            return grown;
        }finally{
            l.setBlock(p,plant,18);
            l.setBlock(p.below(),soil,18);
        }
    }
    @GameTest(template="megaplant",batch="school_district",timeoutTicks=1660)
    public static void paidServicesPromoteAnExistingSchoolAndWithdrawWhenTheClinicCloses(GameTestHelper h){
        var l=h.getLevel();var pos=h.absolutePos(new BlockPos(23,2,23)).atY(185);
        for(int x=-1;x<=1;x++)for(int z=-1;z<=1;z++)l.getChunk((pos.getX()>>4)+x,(pos.getZ()>>4)+z);
        var book=TownBook.get(l);
        var before=ClimateData.get(l).ppm();ClimateData.get(l).teach(360);
        var podium=set(l,pos,PODIUM);
        var mentor=person(l,pos.west(2),false);
        var doctor=person(l,pos.east(2),true);
        var boiler=set(l,pos.south(3),BOILER);
        var grid=set(l,pos.south(5),GRID);
        var motor=pos.east(5);
        l.setBlockAndUpdate(motor,Clinic.FAN.get().defaultBlockState().setValue(Station.FACE,Direction.UP));
        l.setBlockAndUpdate(motor.below(),Blocks.REDSTONE_BLOCK.defaultBlockState());
        var source=pos.north(2);var feeder=source.west();
        l.setBlockAndUpdate(source,com.nucleolab.field.Field.DEMO.get().defaultBlockState());
        var fusion=l.getBlockEntity(source);
        var state=fusion.saveWithoutMetadata(l.registryAccess());
        state.putInt("pending",800000);
        fusion.loadWithComponents(state,l.registryAccess());
        ((com.nucleolab.field.ProcessUnit)fusion).tick();
        try(var user=new LabTestPlayer(l)){
            h.assertTrue(grid.connect(source),"Grid wire");
            grid.use(user,ItemStack.EMPTY);
        }
        l.setBlockAndUpdate(feeder,FEED.get().defaultBlockState());
        l.setBlockAndUpdate(feeder.below(),STRIP.get().defaultBlockState());
        l.setBlockAndUpdate(feeder.west(),WIRE.get().defaultBlockState());
        var lantern=feeder.west().above();
        l.setBlockAndUpdate(lantern,LANTERN.get().defaultBlockState());
        var monument=pos.east(4).south(4);
        l.setBlockAndUpdate(monument,Town.PLINTH.get().defaultBlockState());
        l.setBlockAndUpdate(monument.above(),Town.ORBIT.get().defaultBlockState());
        var chest=pos.west(5);
        l.setBlockAndUpdate(chest,Blocks.BARREL.defaultBlockState());
        var savedBarrel=l.getBlockEntity(chest);
        h.runAfterDelay(10,()->{
            h.assertTrue(boiler.heated()&&l.getBlockState(feeder.below()).getValue(LIT)
                    &&!l.getBlockState(lantern).getValue(LIT),"Prepaid light before the first promotion "+boiler.heated()+" "+l.getBlockState(feeder.below())+" "+l.getBlockState(lantern));
        });
        h.runAfterDelay(350,()->{
            var r=book.reading(l,pos);
            h.assertTrue(r.active()==Grade.DEMONSTRATION&&l.getBlockState(lantern).getValue(LIT),"Demonstration "+r);
            var other=TownBook.load(book.save(new CompoundTag(),l.registryAccess()),l.registryAccess());
            h.assertTrue(other.progress(pos).equals(r.state())&&other.gradeAt(l,pos)==Grade.VILLAGE,"No stale benefits");
            var old=other.progress(pos);
            l.setBlockAndUpdate(motor.below(),Blocks.STONE.defaultBlockState());
            h.assertTrue(l.getBlockEntity(motor) instanceof Station.Unit fan&&!fan.powered(),"Mounted fan has stopped");
            var cold=other.inspect(l,podium);
            h.assertTrue(cold.need()==Need.SLEEP&&other.progress(pos).equals(old),"A cold restart cannot consume progress before service revalidation");
            l.setBlockAndUpdate(motor.below(),Blocks.REDSTONE_BLOCK.defaultBlockState());
            var count=book.progress(pos);
            for(int i=0;i<20;i++)book.inspect(l,podium);
            h.assertTrue(book.progress(pos).points()<=count.points()+1,"One observation per interval");
        });
        h.runAfterDelay(1330,()->{
            var r=book.reading(l,pos);
            h.assertTrue(r.active()==Grade.SCIENCE&&r.state().points()==30&&l.getBlockState(monument.above()).getValue(Memorial.RANK)==2,
                    "Science Town "+r);
            h.assertTrue(book.gradeAt(l,pos.west(17))==Grade.VILLAGE&&l.getBlockEntity(chest)==savedBarrel,"Local non-destructive benefits");
            h.assertTrue(book.farmBonus(l,pos)==.25,"Dry inland town");
            var plots=List.of(pos.west(8),pos.west(17));
            var soil=plots.stream().map(point->l.getBlockState(point.below())).toList();
            var plants=plots.stream().map(l::getBlockState).toList();
            int local=cropEvents(l,pos.west(8));
            h.assertTrue(local>65&&local<195&&cropEvents(l,pos.west(17))==0,"Local crop response only "+local);
            for(int i=0;i<plots.size();i++){
                var pt=plots.get(i);
                h.assertTrue(l.getBlockState(pt)==plants.get(i)&&l.getBlockState(pt.below())==soil.get(i),
                        "Crop event fixture leaked into the next campus at "+pt);
            }
            podium.receiveWater();
            h.assertTrue(Math.abs(book.farmBonus(l,pos)-.30)<1e-12,"Irrigation applies once");
            trade(h,podium,mentor,doctor);
            l.setBlockAndUpdate(motor.below(),Blocks.STONE.defaultBlockState());
        });
        h.runAfterDelay(1450,()->{
            var r=book.reading(l,pos);
            h.assertTrue(r.need()==Need.CARE&&r.active()==Grade.VILLAGE&&!l.getBlockState(lantern).getValue(LIT)
                    &&l.getBlockState(feeder.below()).getValue(LIT),"Stop public lighting without destroying private service "+r);
            h.assertTrue(cropEvents(l,pos.west(8))==0,"Suspended village gets no crop bonus");
            l.setBlockAndUpdate(motor.south(),Clinic.DESK.get().defaultBlockState());
            Screening.rounds(l,motor.south());
        });
        h.runAfterDelay(1530,()->{
            h.assertTrue(book.reading(l,pos).need()==Need.READY,"Clinical alternative to ventilation");
            set(l,pos.south(7),BOILER);
        });
        h.runAfterDelay(1600,()->{
            h.assertTrue(book.reading(l,pos).need()==Need.HEAT,"An extra uncovered boiler must stop service");
            l.removeBlock(pos,false);
            h.assertTrue(book.progress(pos).points()==0&&book.center(l,pos)==null,"Removed centers cannot grant credit");
            mentor.discard();doctor.discard();ClimateData.get(l).teach(before);
            for(var pt:BlockPos.betweenClosed(pos.offset(-6,-1,-4),pos.offset(6,1,8)))if(!l.isEmptyBlock(pt))l.removeBlock(pt,false);
            h.succeed();
        });
    }

    private static void trade(GameTestHelper h,ClimateUnit school,Villager mentor,Villager doctor){
        var l=h.getLevel();
        try(var buyer=new LabTestPlayer(l);var rival=new LabTestPlayer(l)){
            var place=mentor.position().add(0,0,-1.4);
            buyer.setPos(place);rival.setPos(place);
            var plan=Town.PLAN.toStack();
            buyer.setItemInHand(InteractionHand.MAIN_HAND,plan);
            h.assertTrue(!Exchange.open(buyer,mentor),"Unsigned plan");
            school.use(buyer,plan);
            h.assertTrue(Town.stamp(plan)==2,"Endorsement");
            rival.setItemInHand(InteractionHand.MAIN_HAND,plan.copy());
            var offers=mentor.getOffers();int old=offers.size();
            h.assertTrue(Exchange.open(buyer,mentor)&&!Exchange.open(rival,mentor),"One customer at a time");
            var menu=(MerchantMenu)buyer.containerMenu;
            menu.getSlot(0).set(new ItemStack(Items.EMERALD,5));
            menu.getSlot(1).set(new ItemStack(Items.IRON_INGOT,2));
            h.assertTrue(!menu.getSlot(2).getItem().isEmpty(),"Quoted a recipe");
            menu.quickMoveStack(buyer,2);menu.quickMoveStack(buyer,2);
            h.assertTrue(buyer.getInventory().countItem(LANTERN.asItem())==3
                    &&menu.getSlot(0).getItem().isEmpty()&&menu.getSlot(1).getItem().isEmpty(),"One paid exchange");
            buyer.closeContainer();
            h.assertTrue(!mentor.isTrading()&&mentor.getOffers()==offers&&offers.size()==old,"Unchanged permanent offers");
            buyer.setPos(doctor.position().add(0,0,-1.4));
            h.assertTrue(Exchange.open(buyer,doctor)&&((MerchantMenu)buyer.containerMenu).getOffers().size()==3,"Clinical supplies");
            buyer.setPos(place.add(20,0,0));
            h.assertTrue(!buyer.containerMenu.stillValid(buyer),"Range recheck");
            buyer.closeContainer();
            Access.placed(school,buyer);buyer.setPos(school.getBlockPos().getCenter());buyer.setShiftKeyDown(true);
            h.assertTrue(Access.key(buyer,school.getBlockPos())&&!Exchange.open(rival,mentor),"Private school");
            Access.key(buyer,school.getBlockPos());
        }
    }
}
