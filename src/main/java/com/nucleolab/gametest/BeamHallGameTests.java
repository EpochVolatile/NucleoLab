package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.climate.ClimateContent.Kind;
import com.nucleolab.climate.ScienceBlock;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.machine.BeamSections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class BeamHallGameTests {
    @GameTest(template="lab",timeoutTicks=400)
    public static void curvedHallOperationAndRepair(GameTestHelper h) {
        var level=h.getLevel();
        try(var player=new LabTestPlayer(level)) {
            for(var dir:Direction.Plane.HORIZONTAL)for(var id:List.of("muon_g2_ring","nep_thruster_bay")) {
                try(var site=new ResearchCampusGameTests.Plot(h,player,dir,id)) {
                    var center=site.at(0,1,3);
                    var kind=ScaleSites.halls(id).getFirst().kind();
                    var machine=(HallConsole)level.getBlockEntity(center);
                    int button=id.startsWith("muon")?3:4;
                    var menu=player.inspect(machine);
                    h.assertTrue(MonumentalScanner.scan(level,center,kind).fullOneToOneScale()
                            &&menu.clickMenuButton(player,button)&&machine.running(),"Commission "+id+dir);
                    var cell=id.startsWith("muon")?site.at(7,2,20):site.at(0,4,10);
                    var expected=level.getBlockState(cell);
                    h.assertTrue(expected.is(NucleoLab.ARC_SECTION.get())&&expected.getValue(ArcSection.FACE)==dir,"Local axis "+id);
                    level.setBlock(cell,expected.setValue(ArcSection.FACE,dir.getOpposite()),18);
                    var gap=MonumentalScanner.nextPart(level,center,kind,dir.getOpposite());
                    menu=player.inspect(machine);
                    h.assertTrue(!machine.running()&&machine.hallReading(0)==HallConsole.MISSING
                            &&gap!=null&&gap.remaining()==1&&gap.pos().equals(cell),"Wrong facing "+id+dir);
                    h.assertFalse(menu.clickMenuButton(player,HallConsole.RESTART),"No premature restart");
                    level.setBlock(cell,expected,18);
                    h.assertTrue(menu.clickMenuButton(player,HallConsole.RESTART)
                            &&!machine.running()&&machine.hallReading(0)==HallConsole.READY,"Manual reset "+id);
                    h.assertTrue(menu.clickMenuButton(player,button)&&machine.running(),"Restart "+id);
                    player.closeContainer();
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void orbitAndChamberClearance(GameTestHelper h) {
        var ring=ScaleSites.halls("muon_g2_ring").getFirst().plan().blocks();
        long pods=ring.values().stream().filter(s->s.is(NucleoLab.ARC_SECTION.get())
                &&s.getValue(ArcSection.PART).equals("g2_readout")).count();
        h.assertTrue(pods==24,"Inner calorimeters "+pods);
        for(int degree=0;degree<360;degree++){
            double a=Math.toRadians(degree);
            double x=BeamSections.ORBIT*Math.cos(a)+.5,z=BeamSections.ORBIT*Math.sin(a)+20.5;
            var p=BlockPos.containing(x,2,z);
            var state=ring.get(p);
            h.assertTrue(state!=null&&state.getValue(ArcSection.PART).startsWith("g2_"),"Sector "+degree);
            double right=x-p.getX()-.5,forward=z-p.getZ()-.5;
            for(var f:Direction.Plane.HORIZONTAL) {
                double u=.5+f.getStepX()*forward+f.getClockWise().getStepX()*right;
                double v=.5+f.getStepZ()*forward+f.getClockWise().getStepZ()*right;
                var shape=state.setValue(ArcSection.FACE,f).getCollisionShape(h.getLevel(),p);
                var path=new net.minecraft.world.phys.AABB(u-.005,.23,v-.005,u+.005,.27,v+.005);
                h.assertFalse(shape.toAabbs().stream().anyMatch(path::intersects),"Blocked orbit "+degree+" "+f);
            }
        }
        var bay=ScaleSites.halls("nep_thruster_bay").getFirst().plan().blocks();
        for(int z=11;z<25;z++){
            h.assertFalse(bay.containsKey(new BlockPos(0,4,z)),"Axial clearance "+z);
            h.assertTrue(bay.get(new BlockPos(0,6,z)).is(NucleoLab.ARC_SECTION.get()),"Crown "+z);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void solidAndSelectionForPowerAndBeamSections(GameTestHelper h) {
        var pos=h.absolutePos(BlockPos.ZERO);
        for(var kind:List.of(Kind.GENERATOR,Kind.BOILER))
            for(var state:kind.get().getStateDefinition().getPossibleStates())verify(h,state,pos);
        var boiler=Kind.BOILER.get().defaultBlockState();
        var clean=boiler.setValue(ScienceBlock.Boiler.CLEAN,true);
        var generator=Kind.GENERATOR.get().defaultBlockState();
        for(var other:List.of(clean,generator))
            h.assertTrue(Shapes.joinIsNotEmpty(boiler.getShape(h.getLevel(),pos),
                    other.getShape(h.getLevel(),pos),BooleanOp.NOT_SAME),"Independent mechanical outline");
        for(var state:NucleoLab.ARC_SECTION.get().getStateDefinition().getPossibleStates()) {
            var key=state.getValue(ArcSection.PART);
            if(key.startsWith("g2_")||key.startsWith("xe_")||key.startsWith("steam_"))verify(h,state,pos);
        }
        h.succeed();
    }
    private static void verify(GameTestHelper h,BlockState state,BlockPos pos) {
        var shape=state.getShape(h.getLevel(),pos);
        h.assertTrue(!shape.isEmpty()&&!Shapes.joinIsNotEmpty(shape,
                state.getCollisionShape(h.getLevel(),pos),BooleanOp.NOT_SAME),state.toString());
    }
}
