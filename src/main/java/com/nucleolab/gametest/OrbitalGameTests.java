package com.nucleolab.gametest;

import com.nucleolab.detector.*;
import com.nucleolab.physics.detector.*;
import com.nucleolab.sample.SampleContent;
import com.nucleolab.advanced.AdvancedContent;
import static com.nucleolab.detector.DetectorContent.*;
import com.nucleolab.engineering.Precision;
import com.nucleolab.guide.*;
import com.nucleolab.grid.*;
import com.nucleolab.museum.*;
import com.nucleolab.orbital.*;
import com.nucleolab.team.*;
import com.nucleolab.physics.orbital.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.*;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.gametest.*;
import static com.nucleolab.orbital.Orbit.*;
import static com.nucleolab.orbital.BridgeMenu.*;
import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
import static net.minecraft.world.InteractionHand.MAIN_HAND;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class OrbitalGameTests {
    private OrbitalGameTests(){}
    private static final String KEY="orbital_station";
    private static void run(Helm h,int n){for(int i=0;i<n;i++)h.tick((ServerLevel)h.getLevel());}
    private static void walk(GameTestHelper h,BlockPos p){
        var l=h.getLevel();
        h.assertTrue(l.noBlockCollision(null,AABB.ofSize(p.getBottomCenter().add(0,.9,0),.6,1.8,.6))
                && !l.isEmptyBlock(p.below()),"Body or deck at "+p);
    }
    @GameTest(template="lab",batch="flight")
    public static void movingOpticsHaveFixedReachableHardware(GameTestHelper h){
        var level=h.getLevel();
        var p=h.absolutePos(new BlockPos(4,2,4));
        for(var part:List.of(BRIDGE.get(),SPAR.get(),PANEL.get(),MANIFOLD.get(),BEARING.get(),REACTOR.get(),
                GROWER.get(),SENSOR.get(),DOCK.get(),DRIVE.get(),HUB.get(),HEAD.get())){
            for(var s:part.getStateDefinition().getPossibleStates()){
                var hull=part.mesh(s.getValue(HORIZONTAL_FACING)).shape();
                var selection=s.getShape(level,p);
                h.assertTrue(!selection.isEmpty() && !Shapes.joinIsNotEmpty(selection,hull,BooleanOp.NOT_SAME)
                        && !Shapes.joinIsNotEmpty(selection,s.getCollisionShape(level,p),BooleanOp.NOT_SAME)
                        && Shapes.joinIsNotEmpty(Shapes.block(),selection,BooleanOp.ONLY_FIRST),"Mismatch "+s);
                for(var axis:Direction.Axis.values())h.assertTrue(selection.min(axis)>=0 && selection.max(axis)<=1,"Out of cell "+s);
            }
        }
        h.assertTrue(Precision.tier(BRIDGE.get())==3,"Bridge installation needs a chief engineer");
        h.succeed();
    }
    @GameTest(template="lab",batch="stationDeck",timeoutTicks=600)
    public static void shipAndSurveyMatchAtAllFourHeadings(GameTestHelper h){
        var l=h.getLevel();
        try(var pilot=new LabTestPlayer(l)){
            for(var dir:Direction.Plane.HORIZONTAL){
                var f=FlightPlan.of(dir);
                h.assertTrue(f.portalRisk(BlockPos.ZERO) && f.portalRisk(BlockPos.ZERO.subtract(f.desk()))
                        && !f.portalRisk(BlockPos.ZERO.relative(dir,8))
                        && !f.portalRisk(new BlockPos(1280,150,0)),"End fountain warning "+dir);
                try(var plot=new ResearchPlot(h,pilot,KEY,f,202)){
                    plot.matches(h);
                    var desk=plot.base.offset(f.desk());
                    var station=(Helm)l.getBlockEntity(desk);
                    h.assertTrue(station!=null && station.plan()==f && f.inspect(l,desk)==null &&
                            Precision.tier(ConstructionBook.get(KEY),plot.paper)==3,"Bridge orientation "+dir+" "+f.inspect(l,desk));
                    for(int z=2;z<=FlightPlan.ENGINE_Z-2;z++)for(int s:new int[]{-1,1})walk(h,plot.base.offset(f.at(s,2,z)));
                    for(int x=-FlightPlan.RING-4;x<=FlightPlan.RING+4;x++)walk(h,plot.base.offset(f.at(x,2,FlightPlan.HUB_Z-1)));
                    for(int a=0;a<360;a++){
                        int x=(int)Math.round(FlightPlan.RING*Math.cos(Math.toRadians(a)));
                        int z=FlightPlan.HUB_Z+(int)Math.round(FlightPlan.RING*Math.sin(Math.toRadians(a)));
                        walk(h,plot.base.offset(f.at(x,2,z)));
                    }
                    h.assertTrue(f.exposed(l,desk)==896 && plot.cells.values().stream().filter(s->s.is(PANEL.get())).count()==448,
                            "Two banks of 224 double sided cold plates");
                    for(int i=0;i<448;i+=7){
                        var plate=desk.offset(f.leaf(i));
                        for(var aperture:List.of(plate.above(),plate.below())){
                            l.setBlock(aperture,Blocks.COBBLESTONE.defaultBlockState(),18);
                            var err=f.inspect(l,desk);
                            h.assertTrue(err!=null && err.pos().equals(aperture) && err.block()==Blocks.AIR &&
                                    f.exposed(l,desk)==895 && f.repairFace(desk,err)==0,"Missing view to space "+i);
                            l.setBlock(aperture,Blocks.AIR.defaultBlockState(),18);
                        }
                    }
                    pilot.setPos(desk.relative(dir.getOpposite(),2).getBottomCenter());
                    h.assertTrue(station.button(pilot,START),"Start survey");
                    run(station,61);
                    h.assertTrue(station.progress()==61 && station.arc()==61 && station.xenon()<StationKeeping.TANK_UG,
                            "Running burst watch "+station.state());
                    var skyHead=(com.nucleolab.orbital.Beacon)l.getBlockEntity(desk.offset(f.local(4,3,FlightPlan.HUB_Z)));
                    var motor=(com.nucleolab.orbital.Beacon)l.getBlockEntity(desk.offset(f.local(3,3,FlightPlan.ENGINE_Z+6)));
                    h.assertTrue(skyHead.active() && skyHead.signal()==1 && motor.active(),"Synchronous anonymous pulses");
                    var leaf=desk.offset(f.leaf(447));
                    var original=l.getBlockState(leaf);
                    l.setBlock(leaf,Blocks.AIR.defaultBlockState(),18);
                    run(station,8);
                    int frozen=station.progress(),gas=station.xenon(),fe=station.stored(),fuel=station.reserve();
                    h.assertTrue(station.state()==Helm.State.WING && station.fault().pos().equals(leaf)
                            && station.faces()==894 && !station.powered(),"Wing damage with location");
                    h.assertTrue(!skyHead.active() && !motor.active(),"Trip stops both optics and thrust");
                    run(station,10);
                    h.assertTrue(station.progress()==frozen && gas==station.xenon() && fe==station.stored() && fuel==station.reserve()
                            && !station.button(pilot,RESET),"A trip cannot burn propellant or finish science");
                    l.setBlock(leaf,original.setValue(HORIZONTAL_FACING,original.getValue(HORIZONTAL_FACING).getOpposite()),18);
                    run(station,1);
                    h.assertTrue(station.fault()!=null && station.fault().pos().equals(leaf) &&
                            station.meter(44)==original.getValue(HORIZONTAL_FACING).get2DDataValue()+1 &&
                            !station.button(pilot,RESET),"Reversed leaf must report its required facing "+dir);
                    l.setBlock(leaf,original,18);run(station,1);
                    h.assertTrue(station.state()==Helm.State.RESET && station.button(pilot,RESET),"Physical repair then reset");
                    run(station,180-frozen);
                    var sky=station.watch();
                    h.assertTrue(station.state()==Helm.State.CHOOSE && !station.button(pilot,TRACK+(sky.selected()+1)%4)
                            && station.button(pilot,TRACK+sky.selected()),"Reject background candidates");
                    run(station,1);
                    var card=station.itemPort().extractItem(2,1,false);
                    h.assertTrue(station.completed()==1 && card.is(CHART.get()) && sky.equals(card.get(SKY.get()))
                            && Stamp.read(card).piece()==Piece.BURST && station.itemPort().extractItem(3,64,false).getCount()==2,
                            "Unique, traceable observation");
                }
            }
        }
        h.succeed();
    }


    private static ItemStack batch(GameTestHelper h,LabTestPlayer p,Helm station,ItemStack a,ItemStack b){
        var cargo=station.itemPort();
        h.assertTrue(cargo.insertItem(0,a,false).isEmpty() && cargo.insertItem(1,b,false).isEmpty()
                && cargo.extractItem(0,64,false).isEmpty() && !cargo.insertItem(2,a,false).isEmpty(),"Supply only");
        int before=station.completed();
        h.assertTrue(station.button(p,START),"Start "+a+" and "+b);
        for(int i=0;i<900 && before==station.completed();i++)run(station,1);
        h.assertTrue(before+1==station.completed() && cargo.getStackInSlot(0).isEmpty()
                && cargo.getStackInSlot(1).isEmpty(),"Single paid operation "+a+" "+station.state());
        return cargo.extractItem(2,64,false);
    }
    private static ItemStack roundTrip(GameTestHelper h,ItemStack stack){
        var r=h.getLevel().registryAccess();
        var copy=ItemStack.parse(r,stack.save(r)).orElseThrow();
        h.assertTrue(ItemStack.matches(stack,copy),"Quality lost while saving");
        return copy;
    }
    private static void scintillator(GameTestHelper h,ItemStack sample,DetectorArchetype arch){
        var l=h.getLevel();
        var input=roundTrip(h,sample);
        var c=ScintillatorIngotItem.data(input);
        h.assertTrue(c.archetype()==arch && c.orbital() && !c.polished() && !c.hermeticSealed(),"Growth route");
        var prep=h.absolutePos(new BlockPos(4,3,4));
        var line=prep.east();
        l.setBlock(prep,OPTICAL_POLISHING_BENCH.get().defaultBlockState(),18);
        l.setBlock(line,GLOVEBOX_ASSEMBLY_BENCH.get().defaultBlockState(),18);
        var polish=(OpticalPolishingBenchBlockEntity)l.getBlockEntity(prep);
        polish.inventory().setStackInSlot(0,input);
        polish.inventory().setStackInSlot(1,BARIUM_SULFATE_COATING.toStack());
        h.assertTrue(polish.processNow(),"Polish");
        var assembly=(GloveboxAssemblyBenchBlockEntity)l.getBlockEntity(line);
        var inputs=List.of(polish.inventory().extractItem(2,1,false),PMT_TUBE.toStack(),OPTICAL_SILICONE_GREASE.toStack(),
                HERMETIC_WINDOW_SEAL.toStack(),LIGHT_TIGHT_HOUSING.toStack());
        for(int i=0;i<inputs.size();i++)assembly.inventory().setStackInSlot(i,inputs.get(i));
        var preview=assembly.preview();
        h.assertTrue(assembly.assembleNow(),"Assembly");
        var probe=roundTrip(h,assembly.inventory().extractItem(5,1,false));
        var spec=DetectorProbeItem.data(probe);
        var base=OpticalChainModel.evaluate(OpticalChainModel.AssemblyInput.ideal(arch,PhotodetectorType.PMT_BIALKALI));
        h.assertTrue(spec.crystal().orbital() && spec.crystal().reflectorCoated() && spec.crystal().hermeticSealed()
                && preview.effectiveLightYieldPhPerMeV()>base.effectiveLightYieldPhPerMeV()
                && preview.fwhmPercentAt662KeV()<base.fwhmPercentAt662KeV(),"Optical benefit");
        var pos=McaSpectrometerGameTests.buildLeadCastleMca(h,new BlockPos(10,2,11),Direction.NORTH);
        var mca=(McaSpectrometerBlockEntity)l.getBlockEntity(pos);
        mca.inspect();
        mca.inventory().setStackInSlot(0,probe);
        mca.inventory().setStackInSlot(1,SampleContent.sample("cs137"));
        h.assertTrue(mca.calibrateCs137(),"Cs point");
        mca.inventory().setStackInSlot(1,SampleContent.sample("co60"));
        h.assertTrue(mca.calibrateCo60(),"Co point");
        mca.inventory().setStackInSlot(1,SampleContent.sample("k40"));
        mca.inventory().setStackInSlot(2,SPECTRUM_DATA_CARD.toStack());
        h.assertTrue("k40".equals(mca.identifyAndExport(null)),"Unknown sample");
        var card=mca.inventory().extractItem(3,1,false).get(REPORT_DATA.get());
        h.assertTrue(card!=null && card.calibrated() && Math.abs(card.fwhm662()-preview.fwhmPercentAt662KeV())<1e-6,"Card linewidth");
        System.out.printf(Locale.ROOT,"FLIGHT %s yield=%.1f/%.1f FWHM662pct=%.4f/%.4f%n",arch.id,
                base.effectiveLightYieldPhPerMeV(),preview.effectiveLightYieldPhPerMeV(),base.fwhmPercentAt662KeV(),card.fwhm662());
    }
    @GameTest(template="megaplant",batch="stationOptics",timeoutTicks=600)
    public static void coastingCrystalSurvivesPolishingAssemblyAndMca(GameTestHelper h){
        var l=h.getLevel();
        var plan=FlightPlan.of(Direction.EAST);
        try(var p=new LabTestPlayer(l);var site=new ResearchPlot(h,p,KEY,plan,223)){
            var at=site.base.offset(plan.desk());
            var bridge=(Helm)l.getBlockEntity(at);
            p.setPos(at.west(2).getBottomCenter());
            bridge.take(p,true);
            var cargo=bridge.itemPort();
            h.assertTrue(cargo.insertItem(0,RARE_EARTH_OXIDE.toStack(),false).isEmpty()
                    && cargo.insertItem(1,CERIUM_DOPANT.toStack(),false).isEmpty() && bridge.button(p,START),"LYSO charge");
            run(bridge,104);
            h.assertTrue(bridge.progress()==0 && bridge.state()==Helm.State.DAMP,"Ion engines must not shake the melt");
            var puller=(com.nucleolab.orbital.Beacon)l.getBlockEntity(at.offset(plan.local(-4,3,FlightPlan.HUB_Z)));
            h.assertTrue(!puller.active(),"No crystal before first exposure");
            run(bridge,1);
            h.assertTrue(puller.active() && puller.signal()==Mission.LYSO.ordinal(),"First seed");
            run(bridge,239);
            h.assertTrue(!puller.active(),"Empty after transfer");
            scintillator(h,cargo.extractItem(2,1,false),DetectorArchetype.LYSO_CE);
            run(bridge,500-bridge.arc());
            h.assertTrue(cargo.insertItem(0,PURIFIED_HALIDE_SALT.toStack(),false).isEmpty()
                    && cargo.insertItem(1,THALLIUM_DOPANT.toStack(),false).isEmpty()
                    && cargo.extractItem(0,1,false).isEmpty() && !cargo.insertItem(2,RARE_EARTH_OXIDE.toStack(),false).isEmpty()
                    && bridge.button(p,START),"Start sodium iodide midway through coasting");
            run(bridge,101);
            h.assertTrue(bridge.progress()==100 && bridge.state()==Helm.State.RAMP && puller.active()
                    && puller.signal()==(256 | 8<<3 | Mission.NAI.ordinal()),"Half-length visible but stopped during burn");
            run(bridge,103);
            h.assertTrue(bridge.progress()==100 && bridge.state()==Helm.State.DAMP,"Vibration settling holds front");
            run(bridge,1);
            h.assertTrue(bridge.progress()==101 && puller.signal()==(8<<3 | Mission.NAI.ordinal()),"Spindle restarts in coast");
            run(bridge,99);
            h.assertTrue(bridge.completed()==2 && cargo.getStackInSlot(0).isEmpty() && cargo.getStackInSlot(1).isEmpty()
                    && !puller.active(),"Exactly one finished boule");
            scintillator(h,cargo.extractItem(2,64,false),DetectorArchetype.NAI_TL);
            var ge=batch(h,p,bridge,AdvancedContent.HPGE_12N_INGOT.toStack(),INERT_GAS_CYLINDER.toStack());
            h.assertTrue(ge.is(GE.get()),"Orbital germanium");
            var gem=batch(h,p,bridge,ge,DRAWING.toStack());
            h.assertTrue(gem.is(GEM.get()) && Stamp.read(roundTrip(h,gem)).piece()==Piece.BOULE,"Display crystal");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",batch="flight")
    public static void actualGermaniumHeadSetsNoiseAndKeepsBiasInterlocks(GameTestHelper h){
        var l=h.getLevel();
        var p=HpgeSpectrometerGameTests.buildHpgeCryostat(h,new BlockPos(7,2,7),Direction.NORTH);
        var box=(HpgeCryostatBlockEntity)l.getBlockEntity(p);
        box.primeCryo77K(3000,true);
        box.inventory().setStackInSlot(1,SampleContent.sample("u235"));
        var lab=box.acquireSpectrum();
        try (var user=new LabTestPlayer(l)) {
            var view=box.createMenu(1,user.getInventory(),user);
            h.assertTrue(view.value(9)==0,"Ground head telemetry");
            var head=p.south().above();
            l.setBlock(head,HEAD.get().defaultBlockState(),18);
            h.assertTrue(box.inspect().valid(),"Flight head must fit the original Dewar");
            var flight=box.acquireSpectrum();
            h.assertTrue(view.value(9)==1 && view.value(3)==1,"Menu sees the orbital head");
            h.assertTrue(flight.hvBiasEngaged() && flight.fwhmKeVAt662()<lab.fwhmKeVAt662()
                    && flight.fwhmKeVAt186()<lab.fwhmKeVAt186(),"Low noise mount");
            box.inventory().setStackInSlot(2,SPECTRUM_DATA_CARD.toStack());
            h.assertTrue("u235".equals(box.identifyAndExport(null)) && box.inventory().getStackInSlot(3)
                    .get(REPORT_DATA.get()).photodetectorId().equals("orbit_jfet_77k"),"Ge card");
            box.inventory().extractItem(3,1,false);
            box.inventory().setStackInSlot(2,SPECTRUM_DATA_CARD.toStack());
            l.setBlock(head,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(box.identifyAndExport(null).isEmpty() && !box.hvBiasEnabled() && view.value(9)==0
                    && !box.inventory().getStackInSlot(2).isEmpty() && box.inventory().getStackInSlot(3).isEmpty(),
                    "Same-tick removal blocks export, trips bias and preserves blank card");
            h.assertFalse(box.inspect().valid(),"Missing HPGe head");
            l.setBlock(head,HEAD.get().defaultBlockState(),18);
            h.assertTrue(box.inspect().valid() && !box.hvBiasEnabled(),"Replacement must not re-energise");
            box.primeCryo77K(3000,true);
            box.setVacuumIntact(false);
            h.assertFalse(box.acquireSpectrum().hvBiasEngaged(),"Warm or vented head");
            System.out.printf(Locale.ROOT,"FLIGHT HPGE FWHM662keV=%.4f/%.4f FWHM186keV=%.4f/%.4f%n",
                    lab.fwhmKeVAt662(),flight.fwhmKeVAt662(),lab.fwhmKeVAt186(),flight.fwhmKeVAt186());
        }
        h.succeed();
    }


    @GameTest(template="lab",batch="stationReserve",timeoutTicks=400)
    public static void flightStoresAreTransactionalAndDrawerIsPhysical(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.SOUTH);
        var reg=l.registryAccess();
        try(var p=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,KEY,f,237)){
            var desk=plot.base.offset(f.desk());
            p.setPos(desk.north(2).getBottomCenter());
            var original=(Helm)l.getBlockEntity(desk);
            var cached=l.getCapability(Capabilities.ItemHandler.BLOCK,desk,Direction.UP);
            var bank=l.getCapability(Capabilities.EnergyStorage.BLOCK,desk,Direction.EAST);
            h.assertTrue(cached!=null && cached.getSlots()==7 && bank!=null && !bank.canExtract(),"Ports");
            for(int i:new int[]{0,1,4,5,6})h.assertTrue(cached.extractItem(i,64,false).isEmpty(),"Supply theft "+i);
            for(int i:new int[]{2,3,4,5,6})h.assertFalse(cached.insertItem(i,new ItemStack(Items.DIRT),false).isEmpty(),"Injection "+i);
            var returned=cached.getStackInSlot(4);
            Pack.set(returned,0);
            h.assertTrue(original.stored()==12000 && bank.receiveEnergy(2048,true)==2048 && original.charge()==0,"Quote changed stock");
            h.assertTrue(original.button(p,AUTO),"Automated survey");
            run(original,37);
            int amount=original.stored(), gas=original.xenon(), remaining=original.reserve();
            h.assertTrue(original.progress()==37 && original.button(p,EJECT),"Eject energized drawer");
            var take=p.getInventory().items.stream().filter(q->q.is(Grid.PACK.get())).findFirst().orElseThrow();
            h.assertTrue(Pack.charge(take)==amount && original.stored()==0 && !original.button(p,EJECT),"Lost or duplicated drawer");
            run(original,20);
            h.assertTrue(original.state()==Helm.State.DRAWER && original.progress()==37 && original.arc()==37
                    && original.xenon()==gas && original.reserve()==remaining,"Unpowered work");
            var data=original.saveWithoutMetadata(reg);
            l.removeBlockEntity(desk);
            var station=new Helm(desk,l.getBlockState(desk));
            station.loadWithComponents(data.copy(),reg);
            l.setBlockEntity(station);
            h.assertTrue(data.equals(station.saveWithoutMetadata(reg)) && cached.getStackInSlot(0).isEmpty()
                    && !cached.insertItem(4,take,false).isEmpty() && bank.receiveEnergy(500,false)==0,"Stale bridge");
            var port=l.getCapability(Capabilities.ItemHandler.BLOCK,desk,Direction.UP);
            h.assertTrue(!station.button(p,RESET) && port.insertItem(4,take.copy(),true).isEmpty() && station.stored()==0,"Missing drawer");
            h.assertTrue(port.insertItem(4,take.copy(),false).isEmpty(),"Reinsert");
            take.shrink(1);
            run(station,1);
            h.assertTrue(station.state()==Helm.State.RESET && station.button(p,RESET),"Recommission");
            run(station,143);
            h.assertTrue(station.completed()==1 && station.arc()==180 && station.progress()==0,"Resume exactly");
            int used=240000-station.reserve()+12000-station.stored();
            h.assertTrue(used==180*HeatLoop.HOTEL_FE+80*HeatLoop.JET_FE+21600,"Unbalanced FE "+used);
            h.assertTrue(port.getStackInSlot(2).is(CHART.get()) && port.getStackInSlot(3).getCount()==2,"Dual outputs");
            h.assertTrue(port.insertItem(0,Museum.BLANK.toStack(),false).isEmpty()
                    && port.insertItem(1,new ItemStack(Items.AMETHYST_SHARD),false).isEmpty(),"Second pair");
            var chart=port.extractItem(2,1,false);run(station,18);
            h.assertTrue(station.state()==Helm.State.FULL && station.progress()==0 && station.completed()==1
                    && roundTrip(h,chart).has(SKY.get()),"A full drawing port must hold both inputs");
            p.getInventory().clearContent();
            l.destroyBlock(desk,true);
            var drops=l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,new AABB(desk).inflate(1));
            for(var item:List.of(Grid.PACK.get(),DRAWING.get(),Museum.BLANK.get(),Items.AMETHYST_SHARD,
                    com.nucleolab.frontier.FrontierContent.CARBIDE_NTR_FUEL_ROD.get(),
                    com.nucleolab.megascience.MegascienceContent.LIQUID_XENON_BOTTLE.get())){
                int expected=item==DRAWING.get()?2:item==com.nucleolab.frontier.FrontierContent.CARBIDE_NTR_FUEL_ROD.get()?3:1;
                int n=drops.stream().map(e->e.getItem()).filter(s->s.is(item)).mapToInt(ItemStack::getCount).sum();
                h.assertTrue(n==expected,"Removal inventory "+item+" "+n);
            }
            h.assertTrue(!port.insertItem(4,Grid.PACK.toStack(),false).isEmpty() && port.extractItem(3,1,false).isEmpty(),"Removed host");
            drops.forEach(net.minecraft.world.entity.Entity::discard);
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="stationPower",timeoutTicks=400)
    public static void blackoutAndGasLossOverrideAnExercise(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.WEST);
        try(var p=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,KEY,f,193)){
            var desk=plot.base.offset(f.desk());
            var station=(Helm)l.getBlockEntity(desk);
            p.setPos(desk.east(2).getBottomCenter());
            h.assertTrue(station.button(p,SERVICE) && station.button(p,START),"Empty service racks");
            run(station,1);
            h.assertTrue(station.state()==Helm.State.PROPELLANT && station.arc()==0 && station.stored()==12000
                    && station.reserve()==0 && station.progress()==0,"Gas absent");
            var cargo=l.getCapability(Capabilities.ItemHandler.BLOCK,desk,Direction.EAST);
            h.assertTrue(cargo.insertItem(6,com.nucleolab.megascience.MegascienceContent.LIQUID_XENON_BOTTLE.toStack(),false).isEmpty()
                    && station.button(p,RESET),"Refuel xenon");
            run(station,2);
            h.assertTrue(station.button(p,TRAIN) && station.recovery().practice() && station.button(p,RESERVE)
                    && station.recovery().mistakes()==1 && station.recovery().step()==0,"Wrong order");
            for(int n:new int[]{SHED,RESERVE,INSPECT,RESET})h.assertTrue(station.button(p,n),"Action "+n);
            h.assertTrue(!station.recovery().active() && station.meter(39)==2,"Grade A");
            run(station,1);
            h.assertTrue(station.button(p,TRAIN) && station.recovery().cause()==Recovery.Cause.POWER,"Second event");
            for(int n:new int[]{RESERVE,SHED,INSPECT,RESET})h.assertTrue(station.button(p,n),"Reserve "+n);
            h.assertTrue(station.meter(39)==1 && station.meter(43)==2,"Grade S");
            run(station,1);
            h.assertTrue(station.button(p,TRAIN),"Third event");
            var pos=desk.offset(f.leaf(1));
            var saved=l.getBlockState(pos);
            l.setBlock(pos,Blocks.AIR.defaultBlockState(),18);run(station,8);
            h.assertTrue(station.recovery().active() && !station.recovery().practice()
                    && !station.button(p,RESET) && station.meter(43)==2,"Exercise cannot restore a real leak");
            l.setBlock(pos,saved,18);
            h.assertTrue(station.button(p,RESET),"New physical check");
            run(station,90);
            h.assertTrue(station.state()==Helm.State.POWER && !station.powered() && station.completed()==0,"Blackout");
            int frozen=station.progress(),left=station.stored();
            run(station,20);
            h.assertTrue(frozen==station.progress() && frozen>0 && station.stored()==left,"Power failure did work");
            var source=l.getCapability(Capabilities.EnergyStorage.BLOCK,desk,Direction.EAST);
            h.assertTrue(left>=HeatLoop.HOTEL_FE && !station.button(p,RESET) && station.progress()==frozen,
                    "Hotel power alone cannot recommission a loaded laboratory "+left);
            h.assertTrue(source.receiveEnergy(1000,false)==1000,"Emergency input");
            run(station,1);
            h.assertTrue(station.stored()==left+1000 && station.progress()==frozen && station.charge()==0,
                    "Manual transfer does not reset the trip");
            h.assertTrue(station.button(p,RESET),"Restart");
            run(station,1);
            h.assertTrue(station.progress()==frozen+1,"Metered restart");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="stationThermal",timeoutTicks=400)
    public static void disconnectedHotStationCanCoolDownAndReset(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.NORTH);
        try(var p=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,KEY,f,205)){
            var desk=plot.base.offset(f.desk());
            var station=(Helm)l.getBlockEntity(desk);
            p.setPos(desk.south(2).getBottomCenter());
            h.assertTrue(station.button(p,START),"Science load");
            run(station,10);
            var hot=station.saveWithoutMetadata(l.registryAccess());
            hot.putDouble("radiatorK",HeatLoop.TRIP_K+16);
            station.loadWithComponents(hot,l.registryAccess());
            int energy=station.stored(),fuel=station.reserve(),xenon=station.xenon();
            run(station,1);
            h.assertTrue(station.state()==Helm.State.COOLING && station.button(p,POWER)
                    && !station.button(p,RESET),"Trip without instantaneous reset");
            run(station,48);
            h.assertTrue(station.kelvin()<=HeatLoop.RESET_K && station.state()==Helm.State.RESET
                    && station.stored()==energy && station.reserve()==fuel && station.xenon()==xenon
                    && station.progress()==10 && station.arc()==10,"Cooling needs no power or fuel");
            h.assertTrue(station.button(p,RESET) && station.button(p,START),"Repair and restart");
            run(station,1);
            h.assertTrue(station.powered() && station.progress()==11 && station.arc()==11,"Restart at saved phase");
        }
        h.succeed();
    }
    @GameTest(template="lab",batch="stationRights",timeoutTicks=500)
    public static void onlyAuthorisedOperatorsCanUseTheCradleAndHull(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.EAST);
        try(var p=new LabTestPlayer(l);var spectator=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,KEY,f,181)){
            var desk=plot.base.offset(f.desk());
            var station=(Helm)l.getBlockEntity(desk);
            var stale=l.getCapability(Capabilities.ItemHandler.BLOCK,desk,Direction.UP);
            var bank=l.getCapability(Capabilities.EnergyStorage.BLOCK,desk,Direction.NORTH);
            p.setPos(desk.west(2).getBottomCenter());
            spectator.setPos(desk.west(3).getBottomCenter());
            spectator.openMenu(station);var old=spectator.containerMenu;
            h.assertTrue(stale.getStackInSlot(4).is(Grid.PACK.get()) && old instanceof BridgeMenu,"Public equipment");
            p.setShiftKeyDown(true);
            h.assertTrue(Access.key(p,desk) && old.stillValid(spectator) && Access.view(spectator,station),"Read tour");
            h.assertTrue(!old.clickMenuButton(spectator,EJECT) && !station.button(spectator,START)
                    && stale.getStackInSlot(4).isEmpty() && !stale.insertItem(4,Grid.PACK.toStack(),false).isEmpty()
                    && station.stored()==12000,"Port ACL");
            // Supply-only cables remain usable on locked facilities. Depositing FE
            // gives no right to withdraw it or to switch on a locked console.
            h.assertTrue(bank.canReceive() && bank.receiveEnergy(1000,false)==1000 && station.charge()==1000
                    && !bank.canExtract() && bank.extractEnergy(1000,false)==0 && station.charge()==1000
                    && !station.powered(),"One-way shore feed");
            for(var cell:List.of(f.leaf(0),f.leaf(447).above(),f.coupler(true),f.coupler(false),f.local(-4,3,FlightPlan.HUB_Z),
                    f.local(0,2,FlightPlan.ENGINE_Z),f.local(0,13,FlightPlan.ENGINE_Z+4))){
                h.assertTrue(Access.right(spectator,desk.offset(cell))==AccessPolicy.Right.READ,"Unprotected "+cell);
            }
            h.assertTrue(Access.right(spectator,desk.below(10))==AccessPolicy.Right.WRITE,"Outside locked envelope");
            h.assertTrue(station.button(p,AUTO),"Operator starts with visitor present");
            run(station,180);
            h.assertTrue(station.completed()==1 && stale.extractItem(2,1,false).isEmpty(),"Output restricted");
            station.take(spectator,false);station.take(p,false);
            h.assertTrue(p.getInventory().countItem(CHART.get())==1 && spectator.getInventory().countItem(CHART.get())==0,"Visitor duplication");
            h.assertTrue(Access.key(p,desk) && !old.stillValid(spectator) && Access.key(p,desk),"Hidden then public");
        }
        h.succeed();
    }

    private static void plug(LabTestPlayer player,BlockPos pos){
        var hit=new net.minecraft.world.phys.BlockHitResult(pos.getCenter(),Direction.UP,pos,false);
        player.gameMode.useItemOn(player,player.serverLevel(),ItemStack.EMPTY,MAIN_HAND,hit);
    }
    @GameTest(template="lab",batch="stationRover",timeoutTicks=500)
    public static void bothSeatsChargeTheSamePhysicalDrawerOnce(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.NORTH);
        try(var service=new ExtremeOutpostGameTests.Garage(h,124,Direction.EAST);var visitor=new LabTestPlayer(l)){
            var owner=service.owner;
            service.service(com.nucleolab.expedition.Polar.Gear.DISH);
            var car=service.car;
            var id=car.getUUID();
            try(var plot=new ResearchPlot(h,owner,KEY,f,190)){
                var desk=plot.base.offset(f.desk());
                var station=(Helm)l.getBlockEntity(desk);
                owner.setPos(desk.south(2).getBottomCenter());
                h.assertTrue(station.button(owner,POWER),"Switch on shore supply");
                run(station,1);
                var pad=desk.offset(f.pad()).getBottomCenter();
                car.moveTo(pad,f.forward.toYRot(),0);
                car.setOnGround(true);
                owner.setPos(pad);visitor.setPos(pad);
                h.assertTrue(owner.startRiding(car) && visitor.startRiding(car) && car.attachmentCount()==1,"Refitted rover, both seats");
                var left=desk.offset(f.coupler(true));var right=desk.offset(f.coupler(false));
                int before=station.stored();
                plug(owner,right);
                h.assertTrue(car.charge()==24000 && station.stored()==before-4000,"Driver outlet");
                plug(visitor,left);
                h.assertTrue(car.charge()==24000 && station.stored()==before-4000 && car.getUUID().equals(id)
                        && car.getFirstPassenger()==owner && car.getPassengers().size()==2,"One debit for a full car");
                visitor.stopRiding();owner.stopRiding();
                h.assertTrue(!car.isVehicle() && l.noCollision(owner) && l.noCollision(visitor),"Safe exits");
                car.discard();
            }
        }
        h.succeed();
    }

    @GameTest(template="lab", batch="flightTransport", timeoutTicks=100)
    public static void onlyUncutFlightIodideTravelsDry(GameTestHelper h){
        var l=h.getLevel();
        h.onEachTick(()->{
            long tick=l.getGameTime();
            if(tick<2 || tick%40!=0)return;
            try(var courier=new LabTestPlayer(l)){
                var arch=DetectorArchetype.NAI_TL;
                var raw=ScintillatorIngotItem.of(ScintillatorCrystalComponent.flight(arch,1));
                var ground=ScintillatorIngotItem.of(new ScintillatorCrystalComponent(arch.id,1,1,
                        arch.optimalDopantPpm,false,false,true,false,false,false,0,1));
                for(var item:List.of(ground,raw))item.getItem().inventoryTick(item,l,courier,0,false);
                h.assertTrue(ScintillatorIngotItem.data(raw).moistureDamage()==0
                        && ScintillatorIngotItem.data(ground).moistureDamage()>0,"Same courier, only the ampoule stays dry");
                var prep=h.absolutePos(new BlockPos(2,2,2));
                l.setBlock(prep,OPTICAL_POLISHING_BENCH.get().defaultBlockState(),18);
                var bench=(OpticalPolishingBenchBlockEntity)l.getBlockEntity(prep);
                bench.inventory().setStackInSlot(0,roundTrip(h,raw));
                h.assertTrue(bench.processNow(),"Cut at destination");
                var opened=bench.inventory().extractItem(2,1,false);
                var c=ScintillatorIngotItem.data(opened);
                h.assertTrue(c.polished() && !c.hermeticSealed() && c.moistureDamage()==0 && c.lastMoistureTick()==tick,
                        "Opening starts exposure now, not at growth");
                var unsealed=DetectorProbeComponent.assemble(c,PhotodetectorType.PMT_BIALKALI,true,false,true);
                var sealed=DetectorProbeComponent.assemble(c,PhotodetectorType.PMT_BIALKALI,true,true,true);
                h.assertTrue(unsealed.advanceMoisture(tick+3600,true).crystal().deliquescedRuined()
                        && sealed.advanceMoisture(tick+3600,true).crystal().moistureDamage()==0,
                        "Only an actual window protects a probe");
                h.assertTrue(ScintillatorIngotItem.unpack(opened,tick+3600).lastMoistureTick()==tick,
                        "Repolishing may not rewind exposure");
            }
            h.succeed();
        });
    }

    @GameTest(template="lab",batch="flight")
    public static void tourCanReplayOnlyAnOriginalWithoutGrantingCredit(GameTestHelper h){
        var level=h.getLevel();
        var at=h.absolutePos(new BlockPos(5,2,5));
        try(var owner=new LabTestPlayer(level);var guest=new LabTestPlayer(level)){
            level.setBlockAndUpdate(at,Museum.WALL.get().defaultBlockState());
            owner.setPos(at.north(2).getBottomCenter());
            guest.setPos(at.north(3).getBottomCenter());
            var wall=(Cabinet)level.getBlockEntity(at);
            Access.placed(wall,owner);
            var source=new SkySurvey.Watch(48592,true);
            var original=CHART.toStack();
            original.set(SKY.get(),source);
            owner.setItemInHand(MAIN_HAND,original);
            h.assertTrue(wall.offer(owner,original),"Install original");
            owner.setShiftKeyDown(true);
            h.assertTrue(Access.key(owner,at),"Read-only tour");
            var tag=wall.getUpdateTag(level.registryAccess());
            h.assertTrue(tag.getAllKeys().equals(Set.of("Silhouette")),"Do not broadcast the observation");
            wall.visit(guest);
            var page=(ExhibitMenu)guest.containerMenu;
            h.assertTrue(page.readOnly() && source.equals(page.page.watch()) && !page.clickMenuButton(guest,ExhibitMenu.TAKE)
                    && !page.clickMenuButton(guest,ExhibitMenu.RELEASE) && Archive.entry(guest,Piece.BURST)==null
                    && guest.getInventory().countItem(CHART.get())==0,"Read the source without taking it or earning a discovery");
            h.assertTrue(Access.key(owner,at) && !page.stillValid(guest),"Expired visit");
            guest.closeContainer();
            wall.visit(guest);
            h.assertTrue(guest.containerMenu==guest.inventoryMenu,"No access to a private observation");
            wall.visit(owner);
            h.assertTrue(owner.containerMenu.clickMenuButton(owner,ExhibitMenu.TAKE)
                    && owner.getInventory().countItem(CHART.get())==1,"Owner keeps the original");
            wall.study(Piece.BURST);
            wall.visit(owner);
            h.assertTrue(owner.containerMenu instanceof ExhibitMenu study && study.page.watch()==null,"A study cannot replay a watch");
            h.assertTrue(Access.key(owner,at),"Release wall");
        }
        h.succeed();
    }

    @GameTest(template="lab",batch="stationThermal",timeoutTicks=420)
    public static void standbyLosesHeatNotInventoryAndOpensRodsOnlyOnDemand(GameTestHelper h){
        var l=h.getLevel();
        var f=FlightPlan.of(Direction.WEST);
        try(var p=new LabTestPlayer(l);var plot=new ResearchPlot(h,p,KEY,f,210)){
            var desk=plot.base.offset(f.desk());
            var ship=(Helm)l.getBlockEntity(desk);
            p.setPos(desk.east(2).getBottomCenter());
            h.assertTrue(ship.button(p,AUTO),"Run observation");
            run(ship,40);
            h.assertTrue(ship.stored()==24000 && ship.meter(37)==3 && ship.meter(12)>0,"Throttled startup");
            // Arrange a nearly spent active rod, sufficient for two more lab
            // ticks but below the full generator rating.
            var data=ship.saveWithoutMetadata(l.registryAccess());
            data.putInt("rodFE",400);
            ship.loadWithComponents(data,l.registryAccess());
            run(ship,2);
            int debit=HeatLoop.HOTEL_FE+HeatLoop.JET_FE+120;
            h.assertTrue(ship.meter(37)==3 && ship.reserve()==400-2*debit && ship.progress()==42,
                    "Unopened elements must remain removable until needed");
            int left=ship.reserve(),gas=ship.xenon();
            double expected=ship.kelvin();
            h.assertTrue(expected>HeatLoop.Site.ORBIT.sink && ship.button(p,POWER),"Open breakers");
            for(int n=0;n<100;n++){
                expected=HeatLoop.step(HeatLoop.Site.ORBIT,expected,896,24000,0,false,false,0).nextK();
                run(ship,1);
                h.assertTrue(Math.abs(ship.kelvin()-expected)<1e-8 && ship.meter(12)==0 && ship.meter(13)==0
                        && ship.meter(14)==0 && ship.meter(15)>0,"Passive heat balance on tick "+n);
            }
            h.assertTrue(ship.reserve()==left && ship.stored()==24000 && ship.xenon()==gas
                    && ship.arc()==42 && ship.progress()==42 && ship.meter(37)==3,"Off power does no work");
            h.assertTrue(ship.button(p,AUTO),"Restart");
            run(ship,1);
            h.assertTrue(ship.progress()==43 && ship.meter(37)==2 && ship.reserve()==240000+left-debit,
                    "Single rod on the first tick that needs it");
        }
        h.succeed();
    }
}
