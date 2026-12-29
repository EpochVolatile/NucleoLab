package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.ClassroomLayout;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.machine.ArcSection;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class ClassroomCutawayGameTests {
    private ClassroomCutawayGameTests() {}

    @GameTest(template="megaplant", timeoutTicks=400, batch="classroomCuts")
    public static void rotatedCutawaysReportTheMisorientedSection(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23,2,23));
        for (var kind : MonumentalKind.values()) {
            if (!ClassroomLayout.revised(kind)) continue;
            var cells = ClassroomLayout.of(kind).blocks();
            for (var dir : Direction.Plane.HORIZONTAL) {
                java.util.function.Function<BlockPos, BlockPos> project = p ->
                        origin.relative(dir.getClockWise(),p.getX()).above(p.getY()).relative(dir,p.getZ());
                cells.forEach((p,s) -> level.setBlock(project.apply(p),
                        s.getBlock() instanceof ArcSection ? s.setValue(ArcSection.FACE,dir) : s,18));
                int z=switch(kind){
                    case CONTAINMENT_DOME_1TO1,CSNS_SPALLATION_1TO1 -> 5;
                    case LINAC_RING_1TO1 -> 6;
                    case SSRF_UNDULATOR_1TO1 -> 10;
                    case SUPER_K_TANK_1TO1,CP1_PILE_1TO1,FUEL_CASCADE_1TO1,POUND_REBKA_TOWER_1TO1,TRITIUM_TOWER_1TO1 -> 4;
                    case GAMMA_BUNKER_1TO1 -> 2;
                    case METROLOGY_HALL_1TO1 -> 8;
                    default -> 3;
                };
                var panel = project.apply(new BlockPos(0,kind==MonumentalKind.METROLOGY_HALL_1TO1?3:1,z));
                h.assertTrue(level.getBlockEntity(panel)!=null,"Missing classroom instrument "+kind);
                var match = MonumentalScanner.locate(level,panel,kind);
                h.assertTrue(match.variant() && match.forward()==dir && match.summary().fullOneToOneScale(),
                        "Unrecognized exhibit " + kind + dir);
                var section = project.apply(cells.entrySet().stream()
                        .filter(e -> e.getValue().getBlock() instanceof ArcSection).findFirst().orElseThrow().getKey());
                var original = level.getBlockState(section);
                level.setBlock(section,original.setValue(ArcSection.FACE,dir.getOpposite()),18);
                var gap = MonumentalScanner.nextPart(level,panel,kind,dir);
                h.assertTrue(gap!=null && gap.pos().equals(section)
                        && !MonumentalScanner.locate(level,panel,kind).summary().fullOneToOneScale(),
                        "Incorrect fault location " + kind + dir);
                level.setBlock(section,original,18);
                h.assertTrue(MonumentalScanner.locate(level,panel,kind).summary().fullOneToOneScale(),
                        "Repair failed " + kind + dir);
                cells.keySet().forEach(p -> {
                    level.removeBlockEntity(project.apply(p));
                    level.setBlock(project.apply(p),Blocks.AIR.defaultBlockState(),18);
                });
            }
        }
        h.succeed();
    }
}
