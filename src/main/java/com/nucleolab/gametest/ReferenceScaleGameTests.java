package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.VesselGallery;
import com.nucleolab.frontier.HumanScaleLayout;
import com.nucleolab.frontier.MonumentalScanner;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.BitSet;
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
public final class ReferenceScaleGameTests {
    private ReferenceScaleGameTests() {}

    @GameTest(template = "lab")
    public static void referenceGeometryKeepsUnitsAndServiceClearance(GameTestHelper h) {
        var ring = HumanScaleLayout.of(MonumentalKind.CSNS_SPALLATION_1TO1);
        h.assertTrue(ring.width() == 240 && ring.blocks().containsKey(new BlockPos(-120,3,8))
                && ring.blocks().containsKey(new BlockPos(118,3,8)), "CSNS tunnel and both accelerator sections");
        var source = HumanScaleLayout.of(MonumentalKind.SSRF_UNDULATOR_1TO1);
        for (int radius : new int[]{29,69}) {
            h.assertTrue(source.hardware().containsKey(new BlockPos(0,2,90+radius)),
                    "Both the booster and storage ring must be present");
        }
        for (var type : VesselGallery.Exhibit.values()) {
            var map = VesselGallery.layout(type);
            for (var p : map.keySet()) {
                if (p.getX() < -type.radius() || p.getX() >= type.labX()-8 || p.getY() < 0 || p.getZ() < 1) {
                    h.fail("Exhibit outside its site " + type + " " + p);
                    return;
                }
            }
            h.assertTrue(!map.containsKey(new BlockPos(0,1,3)) && !map.containsKey(new BlockPos(0,2,3)),
                    "Standing reference position must remain clear");
        }
        var calandria = VesselGallery.layout(VesselGallery.Exhibit.PHWR);
        h.assertTrue(calandria.containsKey(new BlockPos(0,9,9)) && calandria.containsKey(new BlockPos(0,9,14))
                && !calandria.containsKey(new BlockPos(0,9,15)), "Six metre horizontal barrel");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 120)
    public static void earlierCyanInlayStillUsesEarlierRepairGeometry(GameTestHelper h) {
        var kind = MonumentalKind.NTR_ROCKET_STAND_1TO1;
        var plan = HumanScaleLayout.original(kind);
        var level = h.getLevel();
        var base = h.absolutePos(new BlockPos(20,1,4));
        BlockPos panel = null;
        for (var entry : plan.blocks().entrySet()) {
            var at = base.offset(entry.getKey());
            level.setBlockAndUpdate(at,entry.getValue());
            if (entry.getValue().getBlock() instanceof com.nucleolab.machine.InstrumentBlock) panel = at;
        }
        h.assertTrue(panel != null && MonumentalScanner.locate(level,panel,kind).physical(), "Recognize 23.4 test stand");
        var part = base.offset(4,21,8);
        level.removeBlock(part,false);
        var gap = MonumentalScanner.nextPart(level,panel,kind,Direction.NORTH);
        h.assertTrue(gap != null && gap.remaining()==1 && gap.pos().equals(part),
                "Repair the original upper frame, even when facing the opposite way");
        h.succeed();
    }
}
