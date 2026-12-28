package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.command.ScaleSites;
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
public final class HumanScaleGameTests {
    private HumanScaleGameTests() {}

    @GameTest(template = "lab")
    public static void everyHallFitsItsReservedPlotAndRetainsSubsystems(GameTestHelper h) {
        for (var kind : MonumentalKind.values()) {
            var plan = HumanScaleLayout.of(kind);
            var systems = new BitSet();
            for (var p : plan.blocks().keySet()) {
                if (p.getZ() < 1 || p.getY() < 0 || p.getZ() > plan.depth() || p.getY() >= plan.height()
                        || p.getX() < plan.left() || p.getX() > plan.right()) {
                    h.fail(kind + " would write outside the checked volume at " + p);
                    return;
                }
            }
            for (var part : plan.hardware().entrySet()) {
                if (!plan.blocks().get(part.getKey()).is(part.getValue())) {
                    h.fail(kind + " has a mandatory part buried by another block at " + part.getKey());
                    return;
                }
                int bit = MonumentalScanner.matchBit(kind, part.getValue());
                if (bit >= 0) systems.set(bit);
            }
            h.assertTrue(systems.cardinality() == kind.requiredSubsystems, kind + " is missing a subsystem");
        }
        var campus = ScaleSites.halls("megascience_park");
        h.assertTrue(campus.getFirst().x() + campus.getFirst().plan().left() > 23
                && campus.getLast().x() + campus.getLast().plan().right() < -23, "Keep both halls outside the court");
        h.succeed();
    }

    @GameTest(template = "megaplant", timeoutTicks = 200)
    public static void independentLargeHallChecksFarObstructionAndFindsMissingBarrelMember(GameTestHelper h) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 1, 4));
        var console = origin.offset(0, 1, 3);
        var far = origin.offset(0, 10, 27);
        var kind = MonumentalKind.ONION_COLLIDER_1TO1;
        try (var player = new LabTestPlayer(level)) {
            player.setPos(Vec3.atBottomCenterOf(origin));
            player.setYRot(0);
            h.assertTrue(Math.abs(player.getBbHeight() - 1.8) < .001, "Standing player reference");
            h.assertTrue(run(player, "scale onion_collider size") == 1 && level.isEmptyBlock(console),
                    "The size preview must leave the plot untouched");
            level.setBlockAndUpdate(far, Blocks.CHEST.defaultBlockState());
            var chest = level.getBlockEntity(far);
            h.assertTrue(run(player, "scale onion_collider") == 0 && chest != null && level.getBlockEntity(far) == chest
                    && level.isEmptyBlock(console) && level.isEmptyBlock(origin.south()), "Protect the entire barrel");
            level.removeBlock(far, false);
            h.assertTrue(run(player, "scale onion_collider") == 1, "Build the unobstructed hall");
            var scan = MonumentalScanner.locate(level, console, kind);
            h.assertTrue(scan.physical() && scan.forward() == Direction.SOUTH && scan.summary().fullOneToOneScale(),
                    "Identify the full new hall at the original console");
            var member = level.getBlockState(far);
            h.assertTrue(member.is(Blocks.LIGHT_BLUE_STAINED_GLASS), "The longitudinal section spans 21 blocks");
            level.removeBlock(far, false);
            h.assertTrue(!MonumentalScanner.scan(level, console, kind).fullOneToOneScale(),
                    "A missing part cannot pass by raw count");
            var gap = MonumentalScanner.nextPart(level, console, kind, Direction.WEST);
            h.assertTrue(gap != null && gap.pos().equals(far) && gap.remaining() == 1 && member.is(gap.expected()),
                    "The plinth keeps layer guidance aligned when the builder turns");
            level.setBlockAndUpdate(far, member);
            h.assertTrue(MonumentalScanner.locate(level, console, kind).physical(), "Restoring the one part repairs it");
        }
        h.succeed();
    }
}
