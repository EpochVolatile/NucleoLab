package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
import com.nucleolab.command.VesselGallery.Exhibit;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.plant.WorkingVessel;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class VaultGameTests {
    @GameTest(template="megaplant")
    public static void classroomPreviewChecksTheNewRoofWithoutBuildingTheAnnexes(GameTestHelper h) {
        var level=h.getLevel();
        var origin=h.absolutePos(new BlockPos(23,2,3));
        try(var player=new LabTestPlayer(level)){
            player.setPos(origin.getBottomCenter());
            player.setYRot(0);
            var roof=origin.offset(0,12,19);
            var floor=origin.offset(0,0,19);
            level.setBlockAndUpdate(roof,net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
            var barrel=level.getBlockEntity(roof);
            h.assertTrue(barrel!=null&&EndToEndMvpGameTests.run(player,"classroom full size")==0
                    &&level.getBlockEntity(roof)==barrel,"Reserve the complete roof height");
            level.removeBlock(roof,false);
            h.assertTrue(EndToEndMvpGameTests.run(player,"classroom full size")==1
                    &&level.isEmptyBlock(floor),"The seven-station preview must be read-only");
            h.assertTrue(EndToEndMvpGameTests.run(player,"scale classroom size")==1
                    &&level.isEmptyBlock(floor),"Keep the original two-wing size command");
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void tangentSelectionFollowsThePhysicalCut(GameTestHelper h) {
        var p=h.absolutePos(BlockPos.ZERO);
        for(var state:NucleoLab.ARC_SECTION.get().getStateDefinition().getPossibleStates()){
            var key=state.getValue(ArcSection.PART);
            if(!key.startsWith("rail_")&&!key.startsWith("truss_"))continue;
            var picked=state.getShape(h.getLevel(),p);
            var solid=state.getCollisionShape(h.getLevel(),p);
            h.assertTrue(!picked.isEmpty()&&!Shapes.joinIsNotEmpty(picked,solid,BooleanOp.NOT_SAME),key);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void turbineAndReactorRoofNeverChangeTheMaintenanceDrawing(GameTestHelper h) {
        for(var type:Exhibit.values()){
            var unit=WorkingVessel.of(type);
            h.assertTrue(unit.construction().entrySet().containsAll(unit.layout().entrySet()),"Plant equipment "+type);
            h.assertTrue(unit.construction().entrySet().stream().anyMatch(e->!unit.layout().containsKey(e.getKey())
                    &&e.getValue().getBlock() instanceof ArcSection),"Independent shell "+type);
        }
        h.succeed();
    }

    @GameTest(template="lab")
    public static void hallRoofFitsTheReservedPlotAndLeavesEquipmentInPlace(GameTestHelper h) {
        for(var site:List.of("metrology_hall","juno_sphere","super_k_tank","containment_dome","ams_facility",
                "gamma_bunker","cp1_pile","oklo_reactor","bubble_chamber","muon_g2_ring","ssrf_ring","linac_ring")){
            var plan=ScaleSites.halls(site).getFirst().plan();
            for(var e:plan.hardware().entrySet()){
                var state=plan.blocks().get(e.getKey());
                h.assertTrue(state!=null&&state.is(e.getValue()),"Service access "+site+" "+e.getKey());
            }
            for(var e:plan.blocks().entrySet()){
                if(!(e.getValue().getBlock() instanceof ArcSection))continue;
                var p=e.getKey();
                h.assertTrue(p.getX()>=plan.left()&&p.getX()<=plan.right()&&p.getY()<plan.height()
                        &&p.getZ()>0&&p.getZ()<=plan.depth(),"Unreserved arch "+site+" "+p);
            }
        }
        h.succeed();
    }
}
