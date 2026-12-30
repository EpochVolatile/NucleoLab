package com.nucleolab.gametest;

import com.nucleolab.accelerator.ClinicalBatch;
import com.nucleolab.engineering.Precision;
import com.nucleolab.field.Field;
import com.nucleolab.guide.ConstructionBook;
import com.nucleolab.museum.*;
import com.nucleolab.oncology.Clinic;
import com.nucleolab.physics.xfel.FreeElectronLaser.Sample;
import com.nucleolab.radiation.RadiationContent;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.team.Access;
import com.nucleolab.xfel.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.xfel.Xfel.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class XfelGameTests {
    private XfelGameTests(){}
    private static final BlockPos LOCAL=new BlockPos(4,2,4);
    @GameTest(template="lab",batch="optics")
    public static void allBeamPartsAreRotatedCutaways(GameTestHelper h){
        var level=h.getLevel();
        var p=h.absolutePos(LOCAL);
        for(var part:List.of(CAVITY.get(),PIPE.get(),LENS.get(),PIXEL.get(),PUMP.get(),STAGE.get(),POLES.get(),CONSOLE.get())){
            for(var s:part.getStateDefinition().getPossibleStates()){
                var hull=part.mesh(s.getValue(HORIZONTAL_FACING)).shape();
                var selection=s.getShape(level,p);
                h.assertTrue(!selection.isEmpty() && !Shapes.joinIsNotEmpty(selection,hull,BooleanOp.NOT_SAME) &&
                        !Shapes.joinIsNotEmpty(selection,s.getCollisionShape(level,p),BooleanOp.NOT_SAME)
                        && Shapes.joinIsNotEmpty(Shapes.block(),selection,BooleanOp.ONLY_FIRST),"Mismatch "+s);
                for(var axis:Direction.Axis.values())h.assertTrue(selection.min(axis)>=0 && selection.max(axis)<=1,"Out of cell "+s);
            }
        }
        h.assertTrue(Precision.tier(CONSOLE.get())==3,"Chief engineer");
        h.succeed();
    }
    private static void ticks(BeamLine u,ServerLevel l,int n){for(int i=0;i<n;i++)u.tick(l);}
    @GameTest(template="lab",batch="longHardLine",timeoutTicks=540)
    public static void fourAislesAreOpenAndAllMagnetsAndRfSectionsAreRequired(GameTestHelper h){
        var l=h.getLevel();
        try(var player=new LabTestPlayer(l)){
            for(var d:Direction.Plane.HORIZONTAL){
                var design=PhotonHall.of(d);
                try(var plot=new ResearchPlot(h,player,"xfel_facility",design,202)){
                    plot.matches(h);
                    var desk=plot.base.offset(design.desk());
                    var unit=(BeamLine)l.getBlockEntity(desk);
                    h.assertTrue(unit!=null && unit.hall()==design && design.inspect(l,desk)==null
                            && Precision.tier(ConstructionBook.get("xfel_facility"),plot.paper)==3,"Orientation "+d);
                    int magnets=0,cavities=0;
                    for(int z=0;z<=120;z++){
                        for(int side:new int[]{-1,1}){
                            var lane=plot.base.offset(design.at(3*side,1,z));
                            h.assertTrue(l.noBlockCollision(null,AABB.ofSize(lane.getBottomCenter().add(0,.9,0),.6,1.8,.6)),
                                    "Closed aisle "+side+" "+z+" "+d);
                        }
                        var component=plot.base.offset(design.at(0,2,z));
                        var s=l.getBlockState(component);
                        if(!s.is(POLES.get()) && !s.is(CAVITY.get()) && !s.is(LENS.get()))continue;
                        if(s.is(POLES.get()))magnets++;
                        if(s.is(CAVITY.get()))cavities++;
                        l.setBlock(component,s.setValue(HORIZONTAL_FACING,d),18);
                        var gap=design.inspect(l,desk);
                        h.assertTrue(gap!=null && !gap.asleep() && gap.pos().equals(component) && gap.block()==s.getBlock(),"Invisible reversed part "+z);
                        l.setBlock(component,s,18);
                    }
                    h.assertTrue(cavities==24 && magnets==48 && design.inspect(l,desk)==null,"Three RF strings and twelve SCU segments");
                    player.setPos(desk.relative(d.getOpposite(),2).getBottomCenter());
                    h.assertTrue(unit.button(player,BeamMenu.START),"Start "+d);
                    ticks(unit,l,160);
                    int paid=unit.charge(),frames=unit.progress();
                    h.assertTrue(160000-paid==2400+18000 && frames==100,"Partial exposure");
                    var cut=plot.base.offset(design.at(0,2,PhotonHall.FIRST_POLE+20));
                    var saved=l.getBlockState(cut);
                    l.setBlock(cut,Blocks.AIR.defaultBlockState(),18);
                    for(int i=0;i<12 && unit.running();i++)unit.tick(l);
                    h.assertTrue(unit.state()==BeamLine.State.MISSING && unit.fault().pos().equals(cut)
                            && !unit.running() && unit.cycles()==0,"Latch a broken beam");
                    l.setBlock(cut,saved,18);
                    int remaining=unit.charge();
                    ticks(unit,l,220);
                    h.assertTrue(unit.cycles()==0 && unit.charge()==remaining,"Unrequested restart");
                    h.assertTrue(unit.button(player,BeamMenu.START),"Explicit restart");
                    ticks(unit,l,250);
                    h.assertTrue(unit.cycles()==1 && unit.charge()==160000-2400-36000,"Duplicate or unpaid shot");
                    var items=unit.itemPort();
                    h.assertTrue(items.extractItem(2,64,false).getCount()==3 && items.extractItem(2,1,false).isEmpty(),"Map count");
                    var film=items.extractItem(3,1,false);
                    h.assertTrue(Stamp.read(film).piece()==Piece.MOVIE && film.get(SHOT.get()).material()==Sample.TARGET,"Loss of provenance");
                }
            }
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="hardLineBatches",timeoutTicks=440)
    public static void materialWindowsReloadHalfwayAndNoItemDuplication(GameTestHelper h){
        var l=h.getLevel();
        var plan=PhotonHall.of(Direction.SOUTH);
        try(var p=new LabTestPlayer(l);var other=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,"xfel_facility",plan,210)){
            var at=plot.base.offset(plan.desk());
            p.setPos(at.north(2).getBottomCenter());other.setPos(p.position());
            var u=(BeamLine)l.getBlockEntity(at);
            u.take(p,true);
            var port=u.itemPort();
            h.assertTrue(!port.insertItem(2,SPECIMEN.toStack(),false).isEmpty()
                    && !port.insertItem(3,TAPE.toStack(),false).isEmpty() && !port.insertItem(0,new ItemStack(Items.PAPER),false).isEmpty(),"Output injection");
            h.assertTrue(port.insertItem(1,Field.SCANNED.toStack(),false).isEmpty() &&
                    !port.insertItem(0,TAPE.toStack(),false).isEmpty() && port.insertItem(0,Field.CLAD.toStack(),false).isEmpty()
                    && port.extractItem(0,1,false).isEmpty() && port.extractItem(1,1,false).isEmpty(),"Cladding feed");
            var old=port.getStackInSlot(0);old.shrink(1);
            h.assertTrue(!u.button(p,BeamMenu.START) && u.state()==BeamLine.State.OFF_BAND && u.charge()==160000,"Wrong line accepted");
            h.assertTrue(u.button(p,BeamMenu.PRESET) && u.sample()==Sample.CLADDING && u.button(p,BeamMenu.START),"Alloy");
            ticks(u,l,180);
            h.assertTrue(!u.button(p,BeamMenu.K_PLUS) && u.progress()==120,"Locked acquisition");
            var saved=u.saveWithoutMetadata(l.registryAccess());
            l.removeBlockEntity(at);
            var restored=new BeamLine(at,l.getBlockState(at));
            restored.loadWithComponents(saved,l.registryAccess());l.setBlockEntity(restored);
            h.assertTrue(restored.progress()==120 && restored.charge()==133600 && !restored.itemPort().getStackInSlot(0).isEmpty()
                    && port.getStackInSlot(0).isEmpty(),"Reload or stale reference");
            ticks(restored,l,120);
            var items=restored.itemPort();
            h.assertTrue(restored.cycles()==1 && restored.charge()==109600 && items.extractItem(2,1,false).is(ARMOUR.get()),"Alloy result");
            h.assertTrue(items.insertItem(0,TAPE.toStack(),false).isEmpty() && restored.button(p,BeamMenu.PRESET)
                    && !restored.button(p,BeamMenu.START) && restored.state()==BeamLine.State.FULL,"Film backpressure");
            var film=items.extractItem(3,1,false);
            var copy=ItemStack.parseOptional(l.registryAccess(),(CompoundTag)film.save(l.registryAccess()));
            h.assertTrue(ItemStack.matches(film,copy) && copy.get(SHOT.get()).material()==Sample.CLADDING,"Film NBT");
            h.assertTrue(restored.button(p,BeamMenu.LONGER) && restored.button(p,BeamMenu.LONGER)
                    && restored.button(p,BeamMenu.LONGER) && !restored.button(p,BeamMenu.START)
                    && restored.state()==BeamLine.State.PULSE,"Long pulse accepted");
            h.assertTrue(restored.button(p,BeamMenu.PRESET) && restored.button(p,BeamMenu.REPEAT),"Authorize automation");
            ticks(restored,l,450);
            h.assertTrue(restored.cycles()==2 && restored.charge()==67600 && items.getStackInSlot(2).is(COIL.get())
                    && items.getStackInSlot(3).get(SHOT.get()).material()==Sample.TAPE,"Taped film");
            other.openMenu(restored);
            var visitor=other.containerMenu;
            p.setShiftKeyDown(true);
            h.assertTrue(Access.key(p,at) && !visitor.clickMenuButton(other,BeamMenu.TAKE)
                    && items.extractItem(2,1,false).isEmpty() && items.getStackInSlot(3).isEmpty(),"Cached rights");
            for(var point:List.of(plan.at(0,2,6),plan.at(0,2,120),plan.at(0,2,121),plan.at(2,2,124)))
                h.assertTrue(Access.right(other,plot.base.offset(point))==com.nucleolab.team.AccessPolicy.Right.READ,
                        "Unprotected hardware "+point);
            h.assertTrue(Access.right(other,plot.base.offset(plan.at(-6,2,107)))==com.nucleolab.team.AccessPolicy.Right.WRITE,
                    "Claim must stop at the instruments");
            restored.take(p,false);restored.take(other,false);
            h.assertTrue(p.getInventory().countItem(COIL.get())==1 && other.getInventory().countItem(COIL.get())==0,"Double collection");
            h.assertTrue(Access.key(p,at) && Access.key(p,at),"Release aperture");
            p.setShiftKeyDown(false);
            var mount=at.north(3);
            var glass=Museum.WALL.get().defaultBlockState();
            l.setBlockAndUpdate(mount,glass);
            var display=(Cabinet)l.getBlockEntity(mount);
            var strip=p.getInventory().items.stream().filter(q->q.is(MOVIE.get())).findFirst().orElseThrow();
            var swap=p.getMainHandItem();
            int slot=p.getInventory().items.indexOf(strip);
            p.getInventory().setItem(slot,swap);
            p.setItemInHand(MAIN_HAND,strip);
            h.assertTrue(display.offer(p,strip),"Mount a real film");
            var update=display.getUpdateTag(l.registryAccess());
            var reader=new Cabinet(mount,glass);
            reader.handleUpdateTag(update,l.registryAccess());
            h.assertTrue(reader.filmShape()==Sample.TAPE.ordinal() && reader.label().piece()==Piece.MOVIE
                    && update.getAllKeys().equals(Set.of("Silhouette","Model")),"Show the correct specimen without attribution");
            l.removeBlockEntity(mount);
            l.setBlock(mount,Blocks.AIR.defaultBlockState(),18);
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="optics")
    public static void noFreePhotonsOnOrphanOrInvalidatedCachedPort(GameTestHelper h){
        var l=h.getLevel();
        var p=h.absolutePos(LOCAL);
        l.setBlockAndUpdate(p,CONSOLE.get().defaultBlockState());
        var be=(BeamLine)l.getBlockEntity(p);
        var io=be.itemPort();
        var power=be.energyPort();
        h.assertTrue(io.insertItem(0,SPECIMEN.toStack(2),false).isEmpty() && power.receiveEnergy(500,false)==500,"Orphan feed");
        try(var user=new LabTestPlayer(l)){
            user.setPos(p.north(2).getBottomCenter());
            h.assertFalse(be.button(user,BeamMenu.START),"No hardware");
            ticks(be,l,800);
            h.assertTrue((be.fault()!=null || be.asleep()) && be.cycles()==0 && be.charge()==500,"Offsite power");
            var vicinity=new AABB(p).inflate(1);
            l.destroyBlock(p,false);
            h.assertTrue(l.getEntitiesOfClass(ItemEntity.class,vicinity,e->e.getItem().is(SPECIMEN.get())).stream()
                    .mapToInt(e->e.getItem().getCount()).sum()==2 && io.getStackInSlot(0).isEmpty()
                    && !io.insertItem(0,SPECIMEN.toStack(),false).isEmpty() && power.receiveEnergy(1,false)==0,
                    "Dropped or duplicated sample");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="optics")
    public static void threeTargetedBatchesKeepQcAndLegacyGmpPorts(GameTestHelper h){
        var level=h.getLevel();
        var reg=level.registryAccess();
        for(int idx=0;idx<4;idx++){
            String isotope=List.of("lu177","ac225","boron","i131").get(idx);
            var at=h.absolutePos(LOCAL.east(idx*2));
            var state=Clinic.BENCH.get().defaultBlockState();
            level.setBlockAndUpdate(at,state);
            var unit=(com.nucleolab.oncology.Station.Unit)level.getBlockEntity(at);
            var ticker=state.getTicker(level,Clinic.UNIT.get());
            var io=level.getCapability(Capabilities.ItemHandler.BLOCK,at,null);
            var power=level.getCapability(Capabilities.EnergyStorage.BLOCK,at,null);
            h.assertTrue(io.getSlots()==4 && power.receiveEnergy(200,false)==200,"Legacy ports and charge");
            UUID id=UUID.randomUUID();
            if(idx==2){
                h.assertTrue(io.insertItem(0,RadiationContent.BORAX.toStack(),false).isEmpty() &&
                        io.insertItem(2,new ItemStack(Items.SUGAR),false).isEmpty(),"BPA route");
            }else{
                var feed=SampleContent.sample(isotope);
                var lot=new ClinicalBatch(id,isotope,level.getGameTime(),100,360,ClinicalBatch.VIAL);
                h.assertTrue(!io.isItemValid(0,feed) && io.insertItem(0,lot.check(feed),false).isEmpty(),"QC "+isotope);
            }
            for(int i=0;i<5;i++)ticker.tick(level,at,state,unit);
            var saved=unit.saveWithoutMetadata(reg);
            h.assertTrue(saved.getCompound("BatchLine").getInt("Size")==3,"Preserve legacy NBT");
            unit.loadWithComponents(saved.copy(),reg);
            h.assertTrue(saved.equals(unit.saveWithoutMetadata(reg)) && !io.getStackInSlot(0).isEmpty(),"Legacy reload");
            h.assertTrue(!io.insertItem(3,SPECIMEN.toStack(),false).isEmpty() && io.insertItem(3,MAP.toStack(),true).isEmpty()
                    && unit.charts()==0 && io.insertItem(3,MAP.toStack(),false).isEmpty()
                    && io.extractItem(3,1,false).isEmpty() && unit.charts()==1,"Locked single-use map");
            var mapped=unit.saveWithoutMetadata(reg);
            unit.loadWithComponents(mapped.copy(),reg);
            h.assertTrue(mapped.equals(unit.saveWithoutMetadata(reg)) && unit.charts()==1,"Map reload");
            boolean guided=idx!=3;
            int end=guided?10:20;
            for(int i=5;i<end-1;i++)ticker.tick(level,at,state,unit);
            h.assertTrue(io.getStackInSlot(1).isEmpty() && unit.charts()==1,"Early batch "+isotope);
            ticker.tick(level,at,state,unit);
            var product=io.extractItem(1,1,false);
            h.assertTrue(product.is(List.of(Clinic.LUTETIUM,Clinic.ACTINIUM,Clinic.BPA,Clinic.IODINE).get(idx).get())
                    && product.getOrDefault(GUIDED.get(),false)==guided && unit.charts()==(guided?0:1)
                    && power.getEnergyStored()==(guided?100:0) && io.getStackInSlot(0).isEmpty()
                    && io.getStackInSlot(2).isEmpty(),"Duration / FE / chart "+isotope);
            if(idx!=2)h.assertTrue(ClinicalBatch.read(product).id().equals(id)
                    && ClinicalBatch.read(product).stage()==ClinicalBatch.CHECKED,"QC identity "+isotope);
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="optics")
    public static void outpatientSlideIsAnonymousAndRequiresACurrentReport(GameTestHelper h){
        var l=h.getLevel();
        var at=h.absolutePos(LOCAL);
        var s=Clinic.BENCH.get().defaultBlockState();
        l.setBlockAndUpdate(at,s);
        var hit=new net.minecraft.world.phys.BlockHitResult(at.getCenter(),Direction.NORTH,at,false);
        try(var p=new LabTestPlayer(l)){
            p.setPos(at.north(2).getBottomCenter());
            var health=p.getData(Clinic.HEALTH).onset(com.nucleolab.physics.oncology.Exposure.Lesion.METASTATIC);
            p.setData(Clinic.HEALTH,health);
            var card=Clinic.REPORT.toStack();
            var off=net.minecraft.world.InteractionHand.OFF_HAND;
            var report=new com.nucleolab.oncology.Report(p.getUUID(),"private",health.episode(),health.lesion(),
                    health.stage(),health.lesion().imaging(),1,1,"");
            card.set(Clinic.RECORD.get(),report);
            p.setItemInHand(off,card);
            var slides=Museum.BLANK.toStack(2);
            p.setItemInHand(MAIN_HAND,slides);
            s.useItemOn(slides,l,p,MAIN_HAND,hit);
            h.assertTrue(slides.getCount()==1 && p.getInventory().countItem(SPECIMEN.get())==1
                    && card.get(Clinic.RECORD.get()).equals(report),"Aliquot");
            for(var x:p.getInventory().items)if(x.is(SPECIMEN.get()))
                h.assertTrue(ItemStack.matches(x,SPECIMEN.toStack()),"Identifying data");
            p.setData(Clinic.HEALTH,health.onset(com.nucleolab.physics.oncology.Exposure.Lesion.THYROID));
            s.useItemOn(slides,l,p,MAIN_HAND,hit);
            h.assertTrue(slides.getCount()==1 && p.getInventory().countItem(SPECIMEN.get())==1,"Stale finding");
            p.setItemInHand(MAIN_HAND,MAP.toStack());
            s.useItemOn(p.getMainHandItem(),l,p,MAIN_HAND,hit);
            var vial=new ClinicalBatch(UUID.randomUUID(),"ac225",l.getGameTime(),100,360,ClinicalBatch.VIAL);
            p.setItemInHand(MAIN_HAND,vial.check(SampleContent.sample("ac225")));
            p.setItemInHand(off,ItemStack.EMPTY);
            s.useItemOn(p.getMainHandItem(),l,p,MAIN_HAND,hit);
            h.assertTrue(p.getInventory().items.stream().anyMatch(q->q.is(Clinic.ACTINIUM.get())
                    && q.getOrDefault(GUIDED.get(),false) && ClinicalBatch.read(q).id().equals(vial.id())),"Hand-guided release");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="optics")
    public static void screenedSleeveNeedsShutdownAndSurvivesReload(GameTestHelper h){
        var core=PoolFixture.standard(h);
        var registry=h.getLevel().registryAccess();
        var spare=ARMOUR.toStack(2);
        h.assertTrue(!core.retrofit(spare) && spare.getCount()==2,"Live sleeve swap");
        core.scram();
        h.assertTrue(core.retrofit(spare) && core.screened() && spare.getCount()==1,"Shutdown refit");
        var disk=core.saveWithoutMetadata(registry);
        core.loadWithComponents(disk.copy(),registry);
        h.assertTrue(core.screened() && disk.equals(core.saveWithoutMetadata(registry))
                && !core.retrofit(spare) && !core.retrofit(Field.REPAIRED.toStack()) && spare.getCount()==1,"Downgrade");
        h.succeed();
    }

    @GameTest(template="megaplant",batch="shieldedCoil")
    public static void screenedTapeOnlyPaysDownPoweredHtsTicks(GameTestHelper h){
        var l=h.getLevel();
        var pos=GrandTokamakGameTests.buildTokamak(h,new BlockPos(24,3,6),Direction.NORTH,9,7,
                com.nucleolab.fusionlab.FusionLabContent.HTS_COIL.get(),true,true,true);
        GrandTokamakGameTests.placeChargedGridBuffer(h,pos.north().below());
        var unit=(com.nucleolab.fusionlab.FusionFacilityControllerBlockEntity)l.getBlockEntity(pos);
        var s=l.getBlockState(pos);
        var ticker=s.getTicker(l,com.nucleolab.fusionlab.FusionLabContent.ENTITY.get());
        try(var p=new LabTestPlayer(l)){
            p.setPos(pos.north().getBottomCenter());
            var rolls=COIL.toStack(2);
            p.setItemInHand(MAIN_HAND,rolls);
            h.assertTrue(unit.installTape(p) && rolls.getCount()==1 && !unit.installTape(p),"Single tape");
            ticker.tick(l,pos,s,unit);
            h.assertTrue(unit.screenedTicks()==24000,"Idle debit");
            unit.configureForOperation(com.nucleolab.physics.fusionlab.FusionPlasmaFuel.DT,11.8,25,1.8,1,35);
            int initial=unit.energy().getEnergyStored();
            ticker.tick(l,pos,s,unit);
            int nominal=com.nucleolab.physics.fusionlab.McfFacilitySimulator.wallPlugFePerTick(unit.state());
            int paid=initial-unit.energy().getEnergyStored();
            h.assertTrue(unit.isRunning() && unit.screenedTicks()==23999 && paid==nominal-nominal/8 && paid>0
                    && !unit.installTape(p),"HTS refrigerator "+paid+" of "+nominal);
            var disk=unit.saveWithoutMetadata(l.registryAccess());
            unit.loadWithComponents(disk,l.registryAccess());
            h.assertTrue(unit.screenedTicks()==23999,"Tape life reload");
        }
        h.succeed();
    }
}
