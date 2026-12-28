package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.VesselGallery;
import com.nucleolab.plant.GiantTurbineControllerBlockEntity;
import com.nucleolab.plant.PlantContent;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import com.nucleolab.plant.WorkingVessel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class WorkingVesselGameTests {
    private WorkingVesselGameTests() {}

    @GameTest(template="lab")
    public static void allSectionsHaveModulesAndActuators(GameTestHelper h) {
        for (var type:VesselGallery.Exhibit.values()) {
            var unit=WorkingVessel.of(type);
            var map=unit.layout();
            h.assertTrue(map.get(WorkingVessel.CONSOLE).is(PlantContent.REACTOR_CONTROLLER.get()),"Panel "+type);
            h.assertTrue(!unit.modules().isEmpty(),"No modules "+type);
            h.assertTrue(map.values().stream().anyMatch(s->s.is(PlantContent.CRDM_DRIVE.get())),"Drive "+type);
            h.assertTrue(map.values().stream().anyMatch(s->s.is(PlantContent.VESSEL_WINDOW.get())),"Section "+type);
            h.assertTrue(map.values().stream().anyMatch(s->s.is(PlantContent.COOLANT_PIPE.get())),"Header "+type);
            h.assertTrue(!map.containsKey(new BlockPos(0,1,3))&&!map.containsKey(new BlockPos(0,2,3)),"Approach "+type);
            h.assertTrue(map.values().stream().anyMatch(s->s.is(PlantContent.CONDENSER_BASIN.get())),"Heat sink "+type);
            h.assertTrue(map.values().stream().anyMatch(s->s.is(PlantContent.TURBINE_CONTROLLER.get()))
                    ==(type!=VesselGallery.Exhibit.MSR && type!=VesselGallery.Exhibit.PRODUCTION),"Power route "+type);
            if(type==VesselGallery.Exhibit.VHTR)
                h.assertTrue(unit.modules().stream().anyMatch(p->p.getX()<0)
                        && unit.modules().stream().anyMatch(p->p.getX()>0),"Both vessels need modules");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",timeoutTicks=200)
    public static void neutronDeskRequiresLiveDetectorHead(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(22,1,3));
        var ic=com.nucleolab.ic.IcContent.NEUTRON_DETECTOR_BENCH.get();
        try(var player=new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(base));
            player.setYRot(0);
            h.assertTrue(run(player,"scale metrology_hall")==1,"Build low scatter hall");
            var plan=com.nucleolab.command.ScaleSites.halls("metrology_hall").getFirst().plan();
            var pos=plan.hardware().keySet().stream()
                    .map(k->base.offset(-k.getX(),k.getY(),k.getZ()))
                    .filter(q->level.getBlockEntity(q) instanceof com.nucleolab.metrology.NeutronCalibrationBlockEntity)
                    .findFirst().orElseThrow();
            var hall=(com.nucleolab.metrology.NeutronCalibrationBlockEntity)level.getBlockEntity(pos);
            var desk=base.offset(15,1,5);
            level.setBlockAndUpdate(desk,ic.defaultBlockState());
            var bench=(com.nucleolab.ic.NeutronDetectorBenchBlockEntity)level.getBlockEntity(desk);
            bench.inventory().setStackInSlot(0,com.nucleolab.ic.IcContent.HE3_NEUTRON_TUBE.toStack());
            hall.inventory().setStackInSlot(0,com.nucleolab.ic.IcContent.HE3_NEUTRON_TUBE.toStack());
            hall.inventory().setStackInSlot(1,com.nucleolab.metrology.MetrologyContent.SHADOW_CONE_ASSEMBLY.toStack());
            hall.configureShadowCone(com.nucleolab.physics.metrology.NeutronStandardsSimulator.NeutronStandardSource.CF252,150,true,false);
            h.assertTrue(bench.bindIcSource(pos,"neutron_hall") && bench.currentInput()==null,"Do not read idle hall");
            h.assertTrue(hall.runAndCertify(player) && bench.currentInput()!=null
                    && bench.currentInput().neutronFluxNcm2s()==hall.evaluateShadowCone().directFluenceCm2S(),"Hall fluence");
            var head=base.offset(0,4,18);
            var original=level.getBlockState(head);
            level.removeBlock(head,false);
            h.assertTrue(bench.currentInput()==null && hall.halted() && !bench.recordOrExtractAu198(player),"Head loss");
            level.setBlockAndUpdate(head,original);
            h.assertTrue(!hall.runAndCertify(player) && player.inspect(hall).clickMenuButton(player,
                    com.nucleolab.frontier.HallConsole.RESTART) && hall.runAndCertify(player)
                    && bench.currentInput()!=null,"Reset and measure again");
        }
        h.succeed();
    }

    @GameTest(template="megaplant",timeoutTicks=200)
    public static void remoteOnceThroughTripsAndRepairsAtColdEnd(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(9,1,3));
        var type=VesselGallery.Exhibit.SCWR;
        var unit=WorkingVessel.of(type);
        try(var player=new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(base));
            player.setYRot(0);
            h.assertTrue(run(player,"scale scwr_plant")==1,"SCWR site");
            var panel=base.offset(0,1,4);
            var plant=(PlantReactorControllerBlockEntity)level.getBlockEntity(panel);
            var scan=plant.inspect();
            h.assertTrue(plant.isRunning() && scan.pumps().size()==2 && scan.pressurizers().isEmpty()
                    && !scan.spec().hasSteamGenerator() && unit.cycle.connected(scan.spec()),"Once-through route");
            var pos=base.offset(-3,1,0);
            level.setBlockAndUpdate(pos,PlantContent.REACTOR_CONTROLLER.get().defaultBlockState());
            var desk=(PlantReactorControllerBlockEntity)level.getBlockEntity(pos);
            desk.linkPlant(panel,type);
            var menu=player.inspect(desk);
            h.assertTrue(menu.value(15)==1 && menu.clickMenuButton(player,3) && !plant.isRunning(),"Desk stop");
            h.assertTrue(menu.clickMenuButton(player,3) && plant.isRunning(),"Desk start");
            var fin=scan.coolingTowerBasin().above(7);
            var state=level.getBlockState(fin);
            level.removeBlock(fin,false);
            plant.advance(.25);
            h.assertTrue(!desk.isRunning() && desk.fault()!=null && desk.fault().pos().equals(fin)
                    && !menu.clickMenuButton(player,3),"Missing fin must trip both panels");
            level.setBlockAndUpdate(fin,state);
            plant.advance(.25);
            h.assertTrue(!plant.isRunning() && menu.clickMenuButton(player,3) && plant.isRunning(),"Repair and restart");
            desk.linkPlant(panel,VesselGallery.Exhibit.PWR);
            h.assertTrue(!menu.clickMenuButton(player,4) && plant.isRunning(),"Wrong target must not accept SCRAM");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void twinTrainSharesOneBusAndKeepsItsOriginalOutlet(GameTestHelper h) {
        var unit=WorkingVessel.of(VesselGallery.Exhibit.SFR);
        var blocks=unit.layout();
        h.assertTrue(unit.shaftLength==53,"Long train");
        for(int row:new int[]{0,WorkingVessel.SECOND_LINE}){
            for(int i=1;i<unit.shaftLength-1;i++){
                var pos=new BlockPos(unit.inletX-i,3,unit.supplyZ+row);
                var expected=i>=unit.shaftLength-4?PlantContent.GENERATOR_COIL:
                        i%2==0?PlantContent.TURBINE_BLADE:PlantContent.TURBINE_SHAFT;
                h.assertTrue(blocks.get(pos).is(expected.get()),"Broken rotor "+pos);
            }
        }
        var port=new BlockPos(unit.turbineX-17,2,unit.supplyZ);
        var buffer=com.nucleolab.power.PowerContent.BUFFER.get();
        h.assertTrue(blocks.get(port).is(buffer)&&blocks.values().stream().filter(s->s.is(buffer)).count()==1,
                "Both rows share one historic electrical outlet");
        h.assertTrue(blocks.values().stream().filter(s->s.is(PlantContent.TURBINE_CONTROLLER.get())).count()==1,
                "Second row must not double FE generation");
        h.succeed();
    }

    @GameTest(template="towerplant",timeoutTicks=200)
    public static void scalePanelControlsPowerAndRequiresRepair(GameTestHelper h) {
        var level=h.getLevel();
        var base=h.absolutePos(new BlockPos(9,1,3));
        var unit=WorkingVessel.of(VesselGallery.Exhibit.PWR);
        try(var player=new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(base));
            player.setYRot(0);
            var panel=base.offset(0,1,4);
            var obstruction=base.offset(30,0,11);
            level.setBlockAndUpdate(obstruction,Blocks.CHEST.defaultBlockState());
            var chest=level.getBlockEntity(obstruction);
            h.assertTrue(run(player,"scale pwr_plant")==0 && level.isEmptyBlock(panel)
                    && level.getBlockEntity(obstruction)==chest,"Partial plant or lost chest");
            level.removeBlock(obstruction,false);
            h.assertTrue(run(player,"scale pwr_plant")==1,"Place scale plant");
            var c=(PlantReactorControllerBlockEntity)level.getBlockEntity(panel);
            var scan=c.inspect();
            h.assertTrue(c.isRunning() && scan.spec().hasTurbine() && scan.spec().hasCoolingTower(),"Power island");
            var turbine=(GiantTurbineControllerBlockEntity)level.getBlockEntity(scan.turbineController());
            h.assertTrue(turbine.inspect().length()==37&&!turbine.paired(),"Single long shaft");
            var rotor=turbine.getBlockPos().relative(turbine.front().getOpposite(),18).above();
            var blade=level.getBlockState(rotor);
            h.assertTrue(blade.is(PlantContent.TURBINE_BLADE.get()),"Rotor beyond the old tail");
            var menu=player.inspect(c);
            level.removeBlock(rotor,false);
            c.advance(.25);
            h.assertTrue(!c.isRunning()&&!turbine.visualRunning()&&rotor.equals(c.fault().pos())
                    &&!menu.clickMenuButton(player,3),"Missing blade must lock the controller");
            level.setBlockAndUpdate(rotor,blade);
            c.advance(.25);
            h.assertTrue(!c.isRunning()&&menu.clickMenuButton(player,3)&&c.isRunning(),"Manual turbine restart");
            for(int i=0;i<20;i++) c.advance(.25);
            var buffer=level.getCapability(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                    base.offset(-unit.turbineX+15,2,unit.supplyZ),(Direction)null);
            h.assertTrue(buffer!=null && buffer.getEnergyStored()>0,"Missing buffer output");
            int before=buffer.getEnergyStored()+turbine.energy().getEnergyStored();
            h.assertTrue(menu.clickMenuButton(player,2)&&menu.clickMenuButton(player,1),"Live controls");
            h.assertTrue(before==buffer.getEnergyStored()+turbine.energy().getEnergyStored(),"Button duplicated FE");
            var target=unit.at(panel,c.front(),unit.modules().getFirst());
            var original=level.getBlockState(target);
            level.removeBlock(target,false);
            c.advance(.25);
            h.assertTrue(!c.enabled() && !turbine.visualRunning() && c.fault()!=null
                    && target.equals(c.fault().pos()) && !menu.clickMenuButton(player,3),"Missing module interlock");
            level.setBlockAndUpdate(target,original);
            c.advance(.25);
            h.assertTrue(!c.enabled() && menu.clickMenuButton(player,3) && c.isRunning(),"Manual restart");
            h.assertTrue(menu.clickMenuButton(player,4) && !c.isRunning() && c.isScramLatched(),"SCRAM");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=300)
    public static void stationCutawaysFitTheirPlots(GameTestHelper h) {
        for (var t:VesselGallery.Exhibit.values()) {
            var unit=WorkingVessel.of(t);
            var drawing=unit.construction();
            int front=t.axis()-7;
            for(int x=unit.turbineX;x<=-t.radius()-1;x++){
                var tile=new BlockPos(x,0,front);
                h.assertTrue(drawing.containsKey(tile)&&!drawing.containsKey(tile.above())
                        &&!drawing.containsKey(tile.above(2)),t+" service lane "+tile);
            }
            switch(t){
                case SCWR,GFR -> {
                    int y=t==VesselGallery.Exhibit.SCWR?8:6;
                    for(int a:new int[]{-6,0,6})for(int j=1;j<=y;j++)
                        h.assertTrue(drawing.containsKey(new BlockPos(unit.turbineX-11+a,j,t.axis())),t+" fan support");
                }
                case RBMK -> {
                    for(int a:new int[]{-9,9})for(int dz:new int[]{-6,6})for(int y=1;y<=19;y++)
                        h.assertTrue(drawing.containsKey(new BlockPos(a,y,t.axis()+dz)),"Crane hall post");
                }
                default -> {}
            }
            int fans=0;
            boolean rotor=false,section=false;
            for(var key:drawing.keySet()){
                var state=drawing.get(key);
                if(!(state.getBlock() instanceof com.nucleolab.machine.ArcSection.Field))continue;
                section=true;
                String profile=com.nucleolab.machine.ArcSection.key(state);
                if(profile.startsWith("field_rotor")||profile.startsWith("field_drive"))rotor=true;
                if(profile.startsWith("field_axialfan"))fans++;
                h.assertTrue(key.getX()>=unit.turbineX-19&&key.getX()<=t.radius()
                        &&key.getZ()>=1&&key.getZ()<=unit.supplyZ+2,t+" reserved plot "+key);
                for(var dir:Direction.Plane.HORIZONTAL){
                    var block=unit.oriented(key,dir);
                    h.assertTrue(block.getValue(com.nucleolab.machine.ArcSection.FACE)==dir
                            &&profile.equals(com.nucleolab.machine.ArcSection.key(block)),t+" section "+dir);
                }
            }
            int cells=switch(t){
                case VHTR,GFR,SCWR->3;
                case LFR->2;
                case MSR,SMR->1;
                default->0;
            };
            int[] blades={0};
            com.nucleolab.machine.FieldMeshes.draw("axialfan",Direction.SOUTH,(p,s)->blades[0]++);
            h.assertTrue(fans==blades[0]*cells,t+" overlapping fans");
            h.assertTrue(section&&rotor==unit.cycle.generates(),t+" island type");
        }
        h.succeed();
    }
}
