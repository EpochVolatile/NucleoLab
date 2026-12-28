package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.detector.*;
import com.nucleolab.gametest.ResearchCampusGameTests.Plot;
import com.nucleolab.ic.*;
import com.nucleolab.machine.*;
import com.nucleolab.physics.ic.NimElectronicsSimulator.NimMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class DetectorFixtureGameTests {
    @GameTest(template="lab",timeoutTicks=900)
    public static void fixturesKeepInventoryAndTurnWithHall(GameTestHelper h) {
        try(var p=new LabTestPlayer(h.getLevel())){
            for(var dir:Direction.Plane.HORIZONTAL){
                try(var site=new Plot(h,p,dir,"detector_park")){
                    int i=0;
                    for(int x:new int[]{-27,-22,-17,17,22,27}){
                        var pos=site.at(x,1,Math.abs(x)==22?23:25);
                        var bench=(LabMachine)site.level.getBlockEntity(pos);
                        var s=site.level.getBlockState(pos);
                        int kind=i++%3+1;
                        h.assertTrue(s.getValue(LabFixtures.HEAD)==kind&&s.getValue(LabFixtures.FRONT)==dir.getOpposite(),"Fixture "+s);
                        var cable=site.level.getBlockState(pos.relative(dir.getClockWise()));
                        h.assertTrue(cable.getBlock() instanceof ArcSection.Field&&ArcSection.key(cable).startsWith("field_readout"+i+"_")
                                &&cable.getValue(ArcSection.FACE)==dir,"Readout "+i);
                        var probe=bench.inventory().extractItem(0,1,false);
                        h.assertTrue(!probe.isEmpty()&&site.level.getBlockState(pos).getValue(LabFixtures.HEAD)==0,"Empty tray "+i);
                        bench.inventory().setStackInSlot(0,probe);
                        h.assertTrue(site.level.getBlockEntity(pos)==bench&&site.level.getBlockState(pos)==s
                                &&!bench.inventory().getStackInSlot(1).isEmpty(),"Restore sample and sensor "+i);
                    }
                    int slot=0;
                    for(var pos:new BlockPos[]{site.at(0,1,30),site.at(-26,1,31),site.at(5,1,24),site.at(22,1,28)}){
                        var s=site.level.getBlockState(pos);
                        h.assertTrue(s.getValue(LabFixtures.ASSAY)==++slot&&s.getValue(BlockStateProperties.HORIZONTAL_FACING)==dir.getOpposite(),
                                "Lead castle "+s);
                    }
                }
                try(var site=new Plot(h,p,dir,"advanced_lab")){
                    for(String id:new String[]{"fz","germanium","gem","optics1","optics2","optics3"})
                        h.assertTrue(site.writes.values().stream().anyMatch(s->s.getBlock() instanceof ArcSection.Field
                                &&ArcSection.key(s).startsWith("field_"+id+"_")&&s.getValue(ArcSection.FACE)==dir),"Missing "+id);
                    var pos=site.at(-18,12,29);
                    h.assertTrue(site.level.getBlockState(pos).getBlock() instanceof ArcSection.Field,"FZ drive "+dir);
                }
            }
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void nimModeChangesPanelWithoutReplacingCrate(GameTestHelper h){
        var level=h.getLevel();
        var pos=h.absolutePos(new BlockPos(2,2,2));
        for(var dir:Direction.Plane.HORIZONTAL){
            var initial=IcContent.NIM_ELECTRONICS_CRATE.get().defaultBlockState().setValue(LabFixtures.FRONT,dir);
            level.setBlock(pos,initial,2);
            var bin=(NimCrateBlockEntity)level.getBlockEntity(pos);
            bin.inventory().setStackInSlot(0,IcContent.NIM_HV_MODULE.toStack());
            for(var mode:NimMode.values()){
                bin.configure(mode,900,2,4,false);
                var s=level.getBlockState(pos);
                h.assertTrue(s.getValue(LabFixtures.HEAD)==mode.ordinal()+1&&s.getValue(LabFixtures.FRONT)==dir
                        &&level.getBlockEntity(pos)==bin&&bin.inventory().getStackInSlot(0).is(IcContent.NIM_HV_MODULE.get()),"Mode "+mode);
            }
            level.removeBlockEntity(pos);
            level.setBlock(pos,Blocks.AIR.defaultBlockState(),2);
        }
        h.succeed();
    }
}
