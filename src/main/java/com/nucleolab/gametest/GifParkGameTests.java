package com.nucleolab.gametest;

import com.nucleolab.guide.Experiment;
import com.nucleolab.guide.PlayerDiscoveryData;
import com.nucleolab.physics.plant.ReactorArchetype;
import com.nucleolab.plant.PlantReactorControllerBlockEntity;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;
import static com.nucleolab.gametest.GuideGameTests.earned;
import static com.nucleolab.guide.GuideContent.DISCOVERY;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class GifParkGameTests {
    // Player centered at (24, 1, 45) facing NORTH (yRot = 180): r in [-17..+17] -> x in [7..41], ahead in [2..43] -> z in [2..43]!
    private static final BlockPos ORIGIN = new BlockPos(24, 1, 45);

    private static BlockPos local(int r, int up, int ahead) {
        return new BlockPos(ORIGIN.getX() + r, ORIGIN.getY() + up, ORIGIN.getZ() - ahead);
    }

    @GameTest(template = "megaplant")
    public static void gifParkProtectsSpaceAndRunsAllSixGenIVSystemsLive(GameTestHelper h) {
        try (var player = new LabTestPlayer(h.getLevel())) {
            player.setYRot(180f);
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(ORIGIN)));

            // Obstruction on central promenade must abort without modifying world
            var blocker = local(0, 1, 20);
            h.setBlock(blocker, Blocks.OBSIDIAN);
            h.assertTrue(run(player, "gif_park") == 0, "Obstructed gif_park must refuse placement");
            h.assertBlockPresent(Blocks.AIR, local(2, 1, 3));
            h.setBlock(blocker, Blocks.AIR);

            h.assertTrue(run(player, "gif_park") == 1, "gif_park placement failed");
            h.assertTrue(player.getData(DISCOVERY).equals(PlayerDiscoveryData.empty()),
                    "gif_park must not grant free discovery");

            PlantReactorControllerBlockEntity vhtr = h.getBlockEntity(local(-6, 2, 10));
            PlantReactorControllerBlockEntity msr = h.getBlockEntity(local(-6, 6, 24));
            PlantReactorControllerBlockEntity sfr = h.getBlockEntity(local(-6, 2, 38));
            PlantReactorControllerBlockEntity lfr = h.getBlockEntity(local(6, 2, 10));
            PlantReactorControllerBlockEntity gfr = h.getBlockEntity(local(6, 2, 24));
            PlantReactorControllerBlockEntity scwr = h.getBlockEntity(local(6, 2, 38));

            h.assertTrue(vhtr != null && vhtr.classified().archetype() == ReactorArchetype.HTGR_VHTR, "Station 01 VHTR invalid");
            h.assertTrue(msr != null && msr.classified().archetype() == ReactorArchetype.MSR_THERMAL, "Station 02 MSR invalid");
            h.assertTrue(sfr != null && sfr.classified().archetype() == ReactorArchetype.SFR, "Station 03 SFR invalid");
            h.assertTrue(lfr != null && lfr.classified().archetype() == ReactorArchetype.LFR, "Station 04 LFR invalid");
            h.assertTrue(gfr != null && gfr.classified().archetype() == ReactorArchetype.GFR, "Station 05 GFR invalid");
            h.assertTrue(scwr != null && scwr.classified().archetype() == ReactorArchetype.SCWR, "Station 06 SCWR invalid");

            // Walk the promenade and inspect all 6 GIF Gen-IV reactors (plus trigger MSR Freeze Drain!)
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(0, 1, 10))));
            player.inspect(vhtr);
            player.inspect(lfr);

            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(-5, 5, 24))));
            h.assertTrue(player.inspect(msr).clickMenuButton(player, 7), "GIF park MSR freeze drain must succeed");
            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(0, 1, 24))));
            player.inspect(gfr);

            player.setPos(Vec3.atBottomCenterOf(h.absolutePos(local(0, 1, 38))));
            player.inspect(sfr);
            player.inspect(scwr);

            var data = player.getData(DISCOVERY);
            h.assertTrue(data.reactorArchetypes().containsAll(Set.of("vhtr", "msr_thermal", "sfr", "lfr", "gfr", "scwr")),
                    "Walking GIF park must record all 6 GIF Gen-IV archetypes, got " + data.reactorArchetypes());
            h.assertTrue(earned(player, Experiment.VHTR_HYDROGEN)
                    && earned(player, Experiment.MSR_DRAIN)
                    && earned(player, Experiment.SFR_BREED)
                    && earned(player, Experiment.GEN_IV_MASTERY),
                    "Walking GIF park must award exp_20, exp_21, exp_23, and exp_25 naturally");
            h.succeed();
        }
    }
}
