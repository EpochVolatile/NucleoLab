package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.HallConsole;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.metrology.*;
import com.nucleolab.machine.FieldMeshes;
import java.util.LinkedHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class SurveyHallGameTests {
    private SurveyHallGameTests(){}

    @GameTest(template="lab")
    public static void referenceApertureDoesNotReplaceThrusterPort(GameTestHelper h) {
        for (Direction f:Direction.Plane.HORIZONTAL) {
            var ring=new LinkedHashMap<BlockPos,BlockState>();
            var stand=new LinkedHashMap<BlockPos,BlockState>();
            FieldMeshes.draw("testport",f,ring::put);
            FieldMeshes.draw("surveyport",f,stand::put);
            h.assertTrue(!ring.containsKey(BlockPos.ZERO.above())
                    &&ring.containsKey(BlockPos.ZERO.above().east())
                    &&ring.containsKey(BlockPos.ZERO.above().west()),"Thruster has two flanks and a free bore "+f);
            h.assertTrue(stand.containsKey(BlockPos.ZERO)&&stand.containsKey(BlockPos.ZERO.above())
                    &&stand.keySet().stream().allMatch(p->p.getX()==0&&p.getZ()==0),"Reference stand footprint "+f);
            h.assertTrue(java.util.Collections.disjoint(ring.values(),stand.values()),"Independent section states "+f);
        }
        h.succeed();
    }


    @GameTest(template="lab", timeoutTicks=600)
    public static void neutronReadingsBelongToTheSameProbeAndMethod(GameTestHelper h) {
        try (var a = new LabTestPlayer(h.getLevel()); var b = new LabTestPlayer(h.getLevel());
             var plot = new ResearchCampusGameTests.Plot(h, a, Direction.NORTH, "metrology_hall")) {
            var desk = (NeutronCalibrationBlockEntity) plot.level.getBlockEntity(plot.at(0,3,8));
            var first = a.inspect(desk);
            var second = b.inspect(desk);
            h.assertTrue(first.clickMenuButton(a, 3) && desk.running() && (second.value(0) & 4) != 0,
                    "Observer sees the completed subtraction");
            var r = desk.evaluateShadowCone();
            h.assertTrue(Math.abs(r.rawUnshadowedCps() - r.coneShadowedCps() - r.netDirectCps()) < 1e-9
                    && r.iso8529Qualified(), "Display the difference only after subtraction");
            var paper = desk.inventory().getStackInSlot(2).getCount();
            h.assertTrue(second.clickMenuButton(b, 4) && (first.value(0) & 4) == 0
                    && !desk.evaluateShadowCone().iso8529Qualified() && !desk.running(),
                    "Travel clears the previous result for both viewers");
            h.assertTrue(second.clickMenuButton(b, 3) && desk.running()
                    && paper == desk.inventory().getStackInSlot(2).getCount(), "No overwrite of a certificate");
            var cone = desk.inventory().extractItem(1, 1, false);
            desk.inventory().setStackInSlot(1, cone);
            h.assertTrue(!cone.isEmpty() && (first.value(0) & 4) == 0, "Replacing a cone clears the measurement");
            h.assertTrue(first.clickMenuButton(a, 0) && desk.thermalMode(), "Change to thermal mode");
            desk.inventory().setStackInSlot(0, new net.minecraft.world.item.ItemStack(
                    com.nucleolab.ic.IcContent.GOLD_ACTIVATION_FOIL.get()));
            desk.inventory().setStackInSlot(1, new net.minecraft.world.item.ItemStack(
                    MetrologyContent.CADMIUM_FOIL_COVER.get()));
            h.assertTrue(!first.clickMenuButton(a, 1) && !second.clickMenuButton(b, 2)
                    && !desk.evaluateThermalPile().thermalQualified() && desk.detectorDistanceCm() == 175,
                    "Hardware indicators cannot create a comparison or move a parked probe");
            h.assertTrue(first.clickMenuButton(a, 3) && desk.evaluateThermalPile().thermalQualified()
                    && (second.value(0) & 8) != 0 && desk.running(), "Run compares the foil pair");
            var foil = desk.inventory().extractItem(0, 1, false);
            desk.inventory().setStackInSlot(0, foil);
            h.assertTrue(!foil.isEmpty() && (first.value(0) & 8) == 0
                    && !desk.evaluateThermalPile().thermalQualified(), "New foil requires remeasurement");
            h.assertTrue(second.clickMenuButton(b, 0) && !desk.thermalMode() && first.value(2) == 175,
                    "Return to the same distance");
        }
        h.succeed();
    }

    @GameTest(template="lab",timeoutTicks=600)
    public static void neutronRangeHasOneDeskTwoSatellitesAndASharedSlide(GameTestHelper h){
        try(var a=new LabTestPlayer(h.getLevel());var b=new LabTestPlayer(h.getLevel())){
            for(var direction:Direction.Plane.HORIZONTAL){
                try(var plot=new ResearchCampusGameTests.Plot(h,a,direction,"metrology_hall")){
                    var world=plot.level;
                    var p=plot.at(0,3,8);
                    var desk=(NeutronCalibrationBlockEntity)world.getBlockEntity(p);
                    var bath=(ManganeseBathBlockEntity)world.getBlockEntity(plot.at(-4,1,5));
                    var rail=(IsoDosimetryRailBlockEntity)world.getBlockEntity(plot.at(4,1,5));
                    h.assertTrue(!bath.inventory().getStackInSlot(0).isEmpty()
                            && !rail.inventory().getStackInSlot(1).isEmpty(),"Independent instrument stock");
                    var kind=MonumentalKind.METROLOGY_HALL_1TO1;
                    var match=MonumentalScanner.locate(world,p,kind);
                    h.assertTrue(match.physical() && match.forward()==direction && match.summary().fullOneToOneScale(),
                            "Mounted range "+direction);
                    h.assertTrue(world.getBlockState(p.below()).getValue(BlockStateProperties.HORIZONTAL_FACING)==direction,
                            "Distance axis follows the instrument");
                    var first=a.inspect(desk);
                    var second=b.inspect(desk);
                    for(int i=0;i<10;i++){
                        int expected=75+25*((i+4)%10);
                        h.assertTrue((i%2==0?first.clickMenuButton(a,4):second.clickMenuButton(b,4))
                                && first.value(2)==expected && second.value(2)==expected,"Both observers at "+expected);
                        h.assertTrue(desk.getUpdateTag(world.registryAccess()).getInt("Dist")==expected,
                                "Client packet at "+expected);
                    }
                    h.assertTrue(first.clickMenuButton(a,0)&&!second.clickMenuButton(b,4)
                            &&desk.thermalMode()&&desk.detectorDistanceCm()==150,"No travel in thermal mode");
                    h.assertTrue(second.clickMenuButton(b,0)&&first.clickMenuButton(a,4),"Resume travel");
                    var cover=plot.at(0,3,12);
                    var saved=world.getBlockState(cover);
                    h.assertTrue(saved.is(Blocks.GLASS),"Travel must stay enclosed");
                    world.setBlock(cover,Blocks.AIR.defaultBlockState(),18);
                    var gap=MonumentalScanner.nextPart(world,p,kind,direction.getOpposite());
                    h.assertTrue(gap!=null && gap.pos().equals(cover)&&gap.remaining()==1,"Locate missing cover");
                    second=b.inspect(desk);
                    h.assertTrue(desk.halted()&&!second.clickMenuButton(b,4)
                            &&!first.clickMenuButton(a,HallConsole.RESTART),"Both observers locked on fault");
                    world.setBlock(cover,saved,18);
                    h.assertTrue(second.clickMenuButton(b,HallConsole.RESTART)&&!desk.halted(),"Repair then restart");
                    var tag=desk.saveWithFullMetadata(world.registryAccess());
                    desk.loadWithComponents(tag,world.registryAccess());
                    h.assertTrue(desk.detectorDistanceCm()==175&&desk.visualCone(),"Persist probe and cone");
                    h.assertTrue(a.inspect(desk).clickMenuButton(a,4)&&desk.detectorDistanceCm()==200,"Reopen range");
                }
            }
        }
        h.succeed();
    }
}
