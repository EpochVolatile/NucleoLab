package com.nucleolab.gametest;

import com.nucleolab.physics.radiation.DoseBreakdown;
import com.nucleolab.physics.radiation.DoseCalculator;
import com.nucleolab.radiation.RadiationEmitter;
import com.nucleolab.radiation.RadiationField;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.radiation.RadiationContent.*;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class RadiationShieldingGameTests {
    private static final BlockPos SOURCE_POS = new BlockPos(3, 2, 4);

    private static DoseBreakdown reading(GameTestHelper h, int distance) {
        var emitter = (RadiationEmitter) h.getBlockEntity(SOURCE_POS);
        var detector = RadiationField.center(h.absolutePos(SOURCE_POS.east(distance)));
        return DoseCalculator.from(emitter.emission().orElseThrow(), detector,
                (x, y, z) -> RadiationField.material(h.getLevel(), x, y, z));
    }

    @GameTest(template = "lab")
    public static void distanceAndSourceRemoval(GameTestHelper h) {
        h.setBlock(SOURCE_POS, GAMMA.get());
        var pos = RadiationField.center(h.absolutePos(SOURCE_POS));
        h.assertTrue(RadiationField.sources(h.getLevel(), pos).stream().anyMatch(s -> s.position().equals(pos)),
                "Loaded source missing from field");
        h.assertTrue(reading(h, 6).gamma() < reading(h, 2).gamma() / 7, "Expected distance attenuation");
        h.setBlock(SOURCE_POS, Blocks.AIR);
        h.assertTrue(RadiationField.sources(h.getLevel(), pos).stream().noneMatch(s -> s.position().equals(pos)),
                "Removed source still active");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void woodStopsAlpha(GameTestHelper h) {
        h.setBlock(SOURCE_POS, ALPHA.get());
        double open = reading(h, 4).alpha();
        h.setBlock(SOURCE_POS.east(2), Blocks.OAK_PLANKS);
        h.assertTrue(open > 0 && reading(h, 4).alpha() < open * 0.01, "One wood must stop over 99% of alpha");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void glassStopsBeta(GameTestHelper h) {
        h.setBlock(SOURCE_POS, BETA.get());
        double open = reading(h, 4).beta();
        h.setBlock(SOURCE_POS.east(2), Blocks.GLASS);
        h.assertTrue(open > 0 && reading(h, 4).beta() < open * 0.01, "One glass must stop over 99% of beta");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void denseShieldStopsGamma(GameTestHelper h) {
        h.setBlock(SOURCE_POS, GAMMA.get());
        for (int i = 1; i <= 2; i++) h.setBlock(SOURCE_POS.east(i), Blocks.OAK_PLANKS);
        double wood = reading(h, 5).gamma();
        for (int i = 1; i <= 2; i++) h.setBlock(SOURCE_POS.east(i), LEAD.get());
        double lead = reading(h, 5).gamma();
        h.assertTrue(lead > 0 && lead < wood / 100, "Two lead blocks must beat two wood by over 100×");
        h.succeed();
    }

    @GameTest(template = "lab")
    public static void doseFollowsTheInstrumentAndResetsOnlyOnSneak(GameTestHelper h) {
        var player = h.makeMockPlayer(GameType.SURVIVAL);
        var stack = DOSIMETER.toStack();
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.tickCount = RadiationField.INTERVAL;
        stack.getItem().inventoryTick(stack, h.getLevel(), player, 0, true);
        double recorded = stack.get(DOSE.get());
        h.assertTrue(recorded > 0, "Background should accumulate");
        stack.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(stack.get(DOSE.get()) == recorded, "Ordinary use reset dose");
        player.setShiftKeyDown(true);
        stack.use(h.getLevel(), player, InteractionHand.MAIN_HAND);
        h.assertTrue(stack.get(DOSE.get()) == 0, "Sneak-use did not reset dose");
        h.succeed();
    }
}
