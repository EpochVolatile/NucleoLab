package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.accelerator.*;
import com.nucleolab.advancedeng.*;
import com.nucleolab.command.ResearchCampus;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.engfrontier.MedicalCyclotronBlockEntity;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.medicine.PetCtScannerBlockEntity;
import com.nucleolab.metrology.ClinicalCalibratorBlockEntity;
import com.nucleolab.metrology.ReferenceStation;
import com.nucleolab.sample.SampleContent;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ResearchCampusGameTests {
    @GameTest(template="lab")
    public static void separateImagingSuites(GameTestHelper h) {
        var pet=ScaleSites.halls("pet_ct_suite").getFirst().plan().blocks();
        var mri=ScaleSites.halls("mri_3t_suite").getFirst().plan().blocks();
        long same=pet.entrySet().stream().filter(e->e.getKey().getY()>0&&e.getValue().equals(mri.get(e.getKey()))).count();
        long small=Math.min(pet.keySet().stream().filter(p->p.getY()>0&&!pet.get(p).isAir()).count(),mri.keySet().stream().filter(p->p.getY()>0).count());
        h.assertTrue(same*100<35*small,"Common above-ground blocks "+same+" / "+small);
        h.succeed();
    }

    // The 305-block gallery cannot fit a vanilla structure template. Use a temporary
    // air layer, acquire chunks only in the test, and restore just our own writes.
    static final class Plot implements AutoCloseable {
        final BlockPos base;
        final Direction f;
        final ServerLevel level;
        final Map<BlockPos,BlockState> writes;
        BlockPos at(int x,int y,int z) { return base.relative(f,z).relative(f.getClockWise(),x).above(y); }
        Plot(GameTestHelper h,LabTestPlayer user,Direction direction,String name) {
            f=direction;
            base=h.absolutePos(new BlockPos(2,1,2)).atY(180);
            level=h.getLevel();
            user.setPos(Vec3.atBottomCenterOf(base));
            user.setYRot(f.toYRot());
            writes=ResearchCampus.drawing(user,name);
            int x0=Integer.MAX_VALUE,x1=Integer.MIN_VALUE,z0=x0,z1=x1;
            for(var p:writes.keySet()) {
                x0=Math.min(x0,p.getX()>>4); x1=Math.max(x1,p.getX()>>4);
                z0=Math.min(z0,p.getZ()>>4); z1=Math.max(z1,p.getZ()>>4);
            }
            for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++)level.getChunk(x,z);
            var edge=writes.keySet().stream().max(Comparator.comparingDouble(p->p.distSqr(base))).orElseThrow();
            var command=name.endsWith("center")||name.endsWith("park")||name.equals("nuclear_city")||!ResearchCampus.wings(name).isEmpty()?
                    name+" full":"scale "+name;
            h.assertTrue(run(user,"scale "+name+" size")==1&&level.isEmptyBlock(edge),"Preview "+name);
            level.setBlock(edge,Blocks.BARREL.defaultBlockState(),18);
            var barrel=level.getBlockEntity(edge);
            try {
                h.assertTrue(run(user,command)==0&&level.getBlockEntity(edge)==barrel&&level.isEmptyBlock(at(0,0,1)),
                        "Preflight "+command+" "+direction);
            } finally { level.setBlock(edge,Blocks.AIR.defaultBlockState(),18); }
            h.assertTrue(run(user,command)==1,"Place "+command+" "+direction);
        }
        @Override public void close() {
            for(var p:writes.keySet()) {
                if(!level.isEmptyBlock(p)) {
                    level.removeBlockEntity(p);
                    level.setBlock(p,Blocks.AIR.defaultBlockState(),18);
                }
            }
        }
    }

    @GameTest(template="lab",timeoutTicks=600)
    public static void rotatedCampusPlacementAndRemoteDesks(GameTestHelper h) {
        try(var user=new LabTestPlayer(h.getLevel())) {
            for(var dir:Direction.Plane.HORIZONTAL)for(var name:List.of("nuclear_medicine_center",
                    "accelerator_isotope_center","megascience_park","nuclear_city")) {
                try(var site=new Plot(h,user,dir,name)) {
                    int linked=0;
                    for(var e:site.writes.entrySet()) {
                        if(!e.getValue().hasBlockEntity() || !(site.level.getBlockEntity(e.getKey()) instanceof HallConsole desk))
                            continue;
                        if(desk.remoteMachine(user)!=null) {
                            linked++;
                            var menu=user.inspect(desk);
                            h.assertTrue(menu.stillValid(user)&&menu.hall(0)==HallConsole.READY,"Desk "+name+" "+dir);
                        }
                    }
                    h.assertTrue(linked==(name.equals("nuclear_city")?2:4),"Remote count "+name+" "+dir+" "+linked);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void singleBatchTravelsThroughTheWell(GameTestHelper h) {
        var level=h.getLevel();
        ItemStack checked;
        try(var user=new LabTestPlayer(level);var peer=new LabTestPlayer(level)) {
            try(var site=new Plot(h,user,Direction.EAST,"accelerator_isotope_center")) {
                var vault=(MedicalCyclotronBlockEntity)level.getBlockEntity(site.at(-16,1,3));
                var hot=(HotCellBlockEntity)level.getBlockEntity(site.at(-3,1,10));
                var well=(ClinicalCalibratorBlockEntity)level.getBlockEntity(site.at(5,1,10));
                var desk=(HallConsole)level.getBlockEntity(site.at(-5,1,5));
                var menu=user.inspect(desk);
                h.assertTrue(vault.startProductionRun(user)&&hot.inventory().getStackInSlot(0).isEmpty(),"Dry tuning");
                vault.inventory().setStackInSlot(0,SampleContent.sample("zn68"));
                h.assertFalse(vault.startProductionRun(peer),"Wrong target");
                vault.inventory().setStackInSlot(0,SampleContent.sample("o18"));
                var tube=site.at(-7,5,10);
                var pipe=level.getBlockState(tube);
                level.setBlock(tube,Blocks.AIR.defaultBlockState(),18);
                h.assertTrue(!vault.startProductionRun(user)&&!vault.inventory().getStackInSlot(0).isEmpty(),"Pipe break");
                level.setBlock(tube,pipe,18);
                h.assertTrue(menu.clickMenuButton(user,5)&&vault.inventory().getStackInSlot(0).isEmpty(),"Transfer");
                var lot=ClinicalBatch.read(hot.inventory().getStackInSlot(0));
                h.assertTrue(lot!=null&&lot.stage()==ClinicalBatch.TARGET&&lot.isotope().equals("f18"),"Batch at target");
                vault.inventory().setStackInSlot(0,SampleContent.sample("o18"));
                h.assertFalse(vault.startProductionRun(peer),"Occupied receiver");
                var cellMenu=user.inspect(hot);
                int preview=cellMenu.value(3);
                h.assertTrue(preview>0 && (cellMenu.value(0)&96)==32,"Capsule prediction");
                h.assertTrue(hot.processAndRelease(user)&&!hot.processAndRelease(peer),"One release");
                var output=ClinicalBatch.read(hot.inventory().getStackInSlot(3));
                h.assertTrue((cellMenu.value(0)&96)==64 && cellMenu.value(3)==preview
                        && cellMenu.value(3)==Math.round(output.activity(level.getGameTime())*100)
                        && cellMenu.value(4)==Integer.parseInt(lot.id().toString().substring(0,7),16),
                        "Released vial activity and batch remain visible after capsule consumption");
                var vial=hot.inventory().extractItem(3,1,false);
                h.assertTrue(cellMenu.value(3)==-1 && cellMenu.value(4)==-1,"No stale vial on empty bench");
                var step=ClinicalBatch.read(vial);
                h.assertTrue(step.id().equals(lot.id())&&step.epoch()==lot.epoch()&&step.mbq()<lot.mbq()
                        &&step.activity(lot.epoch()+1200)<step.mbq(),"Lot continuity and decay");
                well.inventory().setStackInSlot(0,vial);
                var head=site.at(6,2,13);
                var sensor=level.getBlockState(head);
                level.setBlock(head,Blocks.AIR.defaultBlockState(),18);
                h.assertFalse(well.runAndCertify(user),"No head");
                level.setBlock(head,sensor,18);
                h.assertTrue(well.station()==ReferenceStation.WELL && well.runAndCertify(user)
                        &&!well.runAndCertify(peer),"Well verification once");
                checked=well.inventory().extractItem(0,1,false);
                var finalLot=ClinicalBatch.read(checked);
                h.assertTrue(finalLot.id().equals(lot.id())&&finalLot.stage()==ClinicalBatch.CHECKED
                        && finalLot.epoch()==lot.epoch()&&finalLot.mbq()==step.mbq(),"Checked vial");
            }
            try(var clinic=new Plot(h,user,Direction.SOUTH,"nuclear_medicine_center")) {
                var pet=(PetCtScannerBlockEntity)level.getBlockEntity(clinic.at(-22,1,3));
                pet.inventory().setStackInSlot(0,SampleContent.sample("f18"));
                h.assertFalse(pet.runScan(peer),"Unverified tracer");
                pet.inventory().setStackInSlot(0,checked);
                h.assertTrue(pet.runScan(user)&&pet.running(),"Verified PET");
                var spect=(PetCtScannerBlockEntity)level.getBlockEntity(clinic.at(-11,1,23));
                spect.inventory().setStackInSlot(0,pet.inventory().extractItem(0,1,false));
                h.assertFalse(spect.runScan(peer),"Wrong modality");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void realPathsPassiveEquipmentAndCask(GameTestHelper h) {
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l)) {
            try(var s=new Plot(h,p,Direction.WEST,"csns_hall")) {
                var source=(HallConsole)l.getBlockEntity(s.at(0,1,5));
                var m=p.inspect(source);
                int t=source.hallReading(10),r=source.hallReading(11);
                h.assertTrue(t>0&&m.clickMenuButton(p,118)&&source.hallReading(10)>t&&source.hallReading(11)<r,"Long arm");
                l.setBlock(s.at(0,5,75),Blocks.AMETHYST_BLOCK.defaultBlockState(),18);
                h.assertTrue(m.clickMenuButton(p,2)&&source.hallReading(9)==24&&source.running(),"Moved stop");
                trip(h,p,source,s.at(0,5,56));
            }
            try(var s=new Plot(h,p,Direction.NORTH,"nuclear_city")) {
                var dome=(ContainmentSafetyBlockEntity)l.getBlockEntity(s.at(0,1,-5));
                h.assertTrue(dome.runDrill(p),"Containment");
                trip(h,p,dome,s.at(-6,4,-7));
                var fuel=(FuelCascadePurexBlockEntity)l.getBlockEntity(s.at(0,1,24));
                h.assertTrue(!fuel.runProcess(p)&&p.inspect(fuel).clickMenuButton(p,118),"Crane");
                trip(h,p,fuel,s.at(3,6,27));
                if(fuel.hallReading(8)==0)p.inspect(fuel).clickMenuButton(p,118);
                h.assertTrue(fuel.runProcess(p)&&fuel.hallReading(11)>0&&!fuel.runProcess(p),"Single cask");
                var pie=(MaterialsPieBlockEntity)l.getBlockEntity(s.at(0,1,7));
                pie.examineCoupon(p);
                h.assertTrue(!pie.inventory().getStackInSlot(1).isEmpty()&&!pie.examineCoupon(p),"One PIE report");
                var dating=(DatingAstrophysicsBlockEntity)l.getBlockEntity(s.at(8,1,7));
                dating.inventory().extractItem(0,1,false);
                h.assertFalse(dating.runAnalysis(p),"Dating requires a specimen");
                dating.inventory().setStackInSlot(0,AdvancedEngContent.ANCIENT_FOSSIL_SPECIMEN.toStack());
                h.assertTrue(dating.runAnalysis(p),"Dating result");
                var evidence=(NuclearForensicsBlockEntity)l.getBlockEntity(s.at(0,1,14));
                h.assertTrue(evidence.submitReport(p),"Forensic report");
                var ndt=(AerospaceNdtBlockEntity)l.getBlockEntity(s.at(8,1,14));
                p.inspect(ndt).clickMenuButton(p,0);
                h.assertFalse(ndt.runScan(p),"No chip in a weld test");
                ndt.inventory().setStackInSlot(0,new ItemStack(net.minecraft.world.item.Items.IRON_INGOT));
                h.assertTrue(ndt.runScan(p),"NDT report");
                var results=new HashSet<String>();
                for(var lab:List.of(pie,dating,evidence,ndt))
                    results.add(lab.inventory().getStackInSlot(1).getHoverName().getString());
                h.assertTrue(results.size()==4,"Four separate outputs");
            }
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=400)
    public static void clinicalDoorPositionAndSpect(GameTestHelper h) {
        var l=h.getLevel();
        try(var p=new LabTestPlayer(l);var other=new LabTestPlayer(l);
                var s=new Plot(h,p,Direction.SOUTH,"nuclear_medicine_center")) {
            var mri=(HallConsole)l.getBlockEntity(s.at(21,1,3));
            var m=p.inspect(mri);
            h.assertTrue(m.clickMenuButton(p,5)&&mri.running(),"MRI ready");
            var door=s.at(16,1,6);
            var closed=l.getBlockState(door);
            l.setBlock(door,closed.cycle(net.minecraft.world.level.block.state.properties.BlockStateProperties.OPEN),18);
            other.inspect(mri);
            h.assertTrue(!mri.running()&&mri.hallReading(12)==2,"RF door opened");
            l.setBlock(door,closed,18);
            m.clickMenuButton(p,2);
            m.clickMenuButton(p,5);
            h.assertTrue(!mri.running()&&mri.hallReading(12)==1,"Quench");
            m.clickMenuButton(p,2);
            m.clickMenuButton(p,4);
            m.clickMenuButton(p,5);
            h.assertTrue(!mri.running()&&mri.hallReading(12)==3,"Metal");
            var therapy=(RadiotherapyBlockEntity)l.getBlockEntity(s.at(12,1,23));
            var controls=p.inspect(therapy);
            h.assertFalse(therapy.deliverPlan(p),"No alignment");
            controls.clickMenuButton(p,118);
            h.assertFalse(therapy.deliverPlan(p),"No plan");
            controls.clickMenuButton(p,118);
            h.assertTrue(therapy.deliverPlan(p),"Bragg branch");
            therapy.configureBnct(true);
            therapy.inventory().setStackInSlot(0,com.nucleolab.radiation.RadiationContent.BORAX.toStack());
            h.assertFalse(therapy.deliverPlan(p),"Changed plan must be confirmed again");
            controls.clickMenuButton(p,118);
            controls.clickMenuButton(p,118);
            h.assertTrue(therapy.deliverPlan(p),"BNCT");
            var spect=(PetCtScannerBlockEntity)l.getBlockEntity(s.at(-11,1,23));
            var lamp=s.at(-11,3,29);
            l.setBlock(lamp,Blocks.STONE.defaultBlockState(),18);
            h.assertFalse(p.inspect(spect).clickMenuButton(p,118),"Protect occupied rotation sweep");
            l.setBlock(lamp,Blocks.AIR.defaultBlockState(),18);
            h.assertTrue(p.inspect(spect).clickMenuButton(p,118)&&l.getBlockState(lamp).is(com.nucleolab.NucleoLab.ARC_SECTION.get()),"Rotate");
            var well=(ClinicalCalibratorBlockEntity)l.getBlockEntity(s.at(5,1,10));
            well.configureWell(com.nucleolab.physics.metrology.ActivityStandardsSimulator.ClinicalNuclide.TC99M,true,true);
            well.inventory().setStackInSlot(0,SampleContent.sample("tc99m"));
            h.assertTrue(well.runAndCertify(p),"Tc in well");
            spect.inventory().setStackInSlot(0,well.inventory().extractItem(0,1,false));
            h.assertTrue(spect.runScan(p),"Tc SPECT");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=600)
    public static void clinicalDetentsAndRepair(GameTestHelper h) {
        var level=h.getLevel();
        try(var player=new LabTestPlayer(level)) {
            for(var f:Direction.Plane.HORIZONTAL)for(var name:List.of("pet_ct_suite","spect_suite","mri_3t_suite","proton_gantry")) {
                try(var site=new Plot(h,player,f,name)) {
                    var desk=(HallConsole)level.getBlockEntity(site.at(0,1,3));
                    var menu=player.inspect(desk);
                    for(int x=-2;x<=2;x++)for(int z=7;z<=13;z++)
                        h.assertFalse(level.isEmptyBlock(site.at(x,0,z)),name+" floor "+x+"/"+z);
                    h.assertTrue(desk.hallReading(0)==HallConsole.READY,name+" initial state "+f);
                    boolean pet=name.equals("pet_ct_suite"),spect=name.equals("spect_suite");
                    if(pet||spect) {
                        var point=pet?site.at(1,1,9):site.at(0,3,9);
                        var start=level.getBlockState(point);
                        h.assertTrue(menu.clickMenuButton(player,HallConsole.SELECT)
                                &&desk.hallReading(8)==1&&start!=level.getBlockState(point),name+" travel "+f);
                        var tag=desk.saveWithFullMetadata(level.registryAccess());
                        desk.loadWithComponents(tag,level.registryAccess());
                        menu=player.inspect(desk);
                        h.assertTrue(desk.hallReading(8)==1&&menu.clickMenuButton(player,HallConsole.SELECT)
                                &&start==level.getBlockState(point),name+" return after reload "+f);
                    }
                    var cell=site.writes.entrySet().stream().filter(e->e.getValue().is(NucleoLab.ARC_SECTION.get())
                            &&e.getValue().getValue(com.nucleolab.machine.ArcSection.PART).startsWith("clinic_"))
                            .findFirst().orElseThrow();
                    var p=cell.getKey();
                    var state=level.getBlockState(p);
                    level.setBlock(p,state.setValue(com.nucleolab.machine.ArcSection.FACE,f.getOpposite()),18);
                    player.inspect(desk);
                    h.assertTrue(desk.hallReading(0)==HallConsole.MISSING&&desk.hallReading(1)==p.getX()
                            &&desk.hallReading(2)==p.getY()&&desk.hallReading(3)==p.getZ(),name+" reversed cell "+f);
                    level.setBlock(p,state,18);
                    h.assertTrue(player.inspect(desk).clickMenuButton(player,HallConsole.RESTART)
                            &&desk.hallReading(0)==HallConsole.READY,name+" reset "+f);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void clinicalBoresAndSelections(GameTestHelper h) {
        var p=h.absolutePos(BlockPos.ZERO);
        for(var state:NucleoLab.ARC_SECTION.get().getStateDefinition().getPossibleStates()) {
            var key=state.getValue(com.nucleolab.machine.ArcSection.PART);
            if(!key.startsWith("clinic_")&&!key.startsWith("mast_"))continue;
            var shape=state.getShape(h.getLevel(),p);
            h.assertTrue(!shape.isEmpty()&&!net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(shape,
                    state.getCollisionShape(h.getLevel(),p),net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME),key);
        }
        for(var name:List.of("pet_ct_suite","mri_3t_suite")) {
            boolean pet=name.startsWith("pet");
            var plan=ScaleSites.halls(name).getFirst().plan().blocks();
            for(int layer=0;layer<=1;layer++) {
                var s=plan.get(new BlockPos(pet?1:-2,2,(pet?11:13)+layer));
                var shape=s.getShape(h.getLevel(),p);
                h.assertTrue(shape.clip(new Vec3(.5,.16,-1),new Vec3(.5,.16,2),BlockPos.ZERO)==null,name+" tunnel");
                h.assertTrue(shape.clip(new Vec3(.5,.8,-1),new Vec3(.5,.8,2),BlockPos.ZERO)!=null,name+" casing");
            }
        }
        h.succeed();
    }

    private static void trip(GameTestHelper h,LabTestPlayer p,HallConsole c,BlockPos point) {
        var level=h.getLevel();
        var part=level.getBlockState(point);
        level.setBlock(point,Blocks.AIR.defaultBlockState(),18);
        p.inspect(c);
        h.assertTrue(c.hallReading(0)==HallConsole.MISSING && c.hallReading(1)==point.getX()
                && c.hallReading(2)==point.getY() && c.hallReading(3)==point.getZ(),"Hardware alarm "+point);
        level.setBlock(point,part,18);
        h.assertTrue(p.inspect(c).clickMenuButton(p,HallConsole.RESTART)&&c.hallReading(0)==HallConsole.READY,"Reset");
    }
}
