package com.nucleolab.gametest;

import com.nucleolab.detector.CrystalFurnaceControllerBlockEntity;
import com.nucleolab.detector.CvdReactorBlockEntity;
import com.nucleolab.geometry.FittingIndex;
import com.nucleolab.power.EnergyBufferBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static com.nucleolab.gametest.EndToEndMvpGameTests.run;

@GameTestHolder("nucleolab")
@PrefixGameTestTemplate(false)
public final class SurvivalAccessGameTests {
    // Follow each flight from a level entrance with vanilla steps and no jump.
    // A final fall to the floor on the far side of a wall is not a valid route.
    private static void walk(GameTestHelper h, LabTestPlayer p, Direction dir, int blocks, int dy) {
        var target = p.position().relative(dir, blocks).add(0, dy, 0);
        var motion = Vec3.ZERO.relative(dir, .2);
        double vertical = 0;
        for (int i = 0; i < blocks * 5; i++) {
            var before = p.position();
            vertical = ((p.onGround() ? 0 : vertical) - .08) * .98;
            p.move(MoverType.SELF, motion.add(0, vertical, 0));
            h.assertTrue(p.position().y - before.y <= .601 && p.level().noBlockCollision(p,
                    p.getBoundingBox().deflate(.001)), "Clipped at " + p.position());
        }
        for (int i = 0; i < 10 && !p.onGround(); i++) {
            vertical = (vertical - .08) * .98;
            p.move(MoverType.SELF, new Vec3(0, vertical, 0));
        }
        h.assertTrue(p.position().distanceTo(target) < .01, "Blocked from " + target + " at " + p.position());
    }

    private static void site(GameTestHelper h, String cmd, Direction forward, int length,
                             java.util.function.BiConsumer<LabTestPlayer, BlockPos> route) {
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23, 2, 23)).relative(forward.getOpposite(), length / 2);
        for (int x = -9; x <= 9; x++) for (int z = 0; z <= length; z++)
            level.setBlock(origin.relative(forward, z).relative(forward.getClockWise(), x).below(),
                    Blocks.STONE.defaultBlockState(), 2);
        try (var builder = new LabTestPlayer(level)) {
            builder.setYRot(forward.toYRot());
            builder.setPos(Vec3.atBottomCenterOf(origin));
            h.assertTrue(run(builder, cmd) == 1, cmd);
        }
        h.runAfterDelay(4, () -> {
            try (var p = new LabTestPlayer(level)) {
                p.setPos(Vec3.atBottomCenterOf(origin));
                p.setOnGround(true);
                route.accept(p, origin);
            }
            h.succeed();
        });
    }

    private static void bridge(GameTestHelper h, String name, Direction dir, int front, int center) {
        site(h, "demo " + name, dir, 20, (p, start) -> {
            var console = start.relative(dir, center).above();
            h.assertTrue(FittingIndex.match(p.level().getBlockEntity(console)) != null, "Ring not active");
            walk(h, p, dir, front, 1);
            walk(h, p, dir.getCounterClockWise(), 8, 0);
            walk(h, p, dir, 8 - front, 4);
            walk(h, p, dir.getClockWise(), 8, -4);
            var ray = p.level().clip(new ClipContext(p.getEyePosition(), console.getCenter(),
                    ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, p));
            h.assertTrue(ray.getBlockPos().equals(console) && ray.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK,
                    "Console obstructed by bridge");
            walk(h, p, dir.getCounterClockWise(), 8, 4);
            walk(h, p, dir.getOpposite(), 8 - front, -4);
        });
    }

    @GameTest(template = "megaplant", batch = "walkRing")
    public static void acceleratorBridge(GameTestHelper h) {
        bridge(h, "linac_ring", Direction.NORTH, 3, 11);
    }

    @GameTest(template = "megaplant", batch = "walkLight")
    public static void lightSourceBridge(GameTestHelper h) {
        bridge(h, "ssrf_ring", Direction.EAST, 2, 10);
    }

    @GameTest(template = "megaplant", batch = "walkCalibration")
    public static void calibrationDeck(GameTestHelper h) {
        site(h, "demo metrology_hall", Direction.WEST, 16, (p, start) -> {
            walk(h, p, Direction.WEST, 7, 3);
            walk(h, p, Direction.EAST, 7, -3);
        });
    }

    @GameTest(template = "megaplant", batch = "walkSalt")
    public static void saltReactorDeck(GameTestHelper h) {
        site(h, "gif_park", Direction.SOUTH, 44, (p, start) -> {
            walk(h, p, Direction.SOUTH, 18, 1);
            walk(h, p, Direction.EAST, 5, 0);
            walk(h, p, Direction.SOUTH, 5, 4);
            walk(h, p, Direction.NORTH, 5, -4);
        });
    }

    private static void aim(GameTestHelper h, LabTestPlayer p, BlockPos feet, BlockPos console) {
        p.setPos(Vec3.atBottomCenterOf(feet));
        var v = console.getCenter().subtract(p.getEyePosition());
        p.setYRot((float) Math.toDegrees(Math.atan2(-v.x, v.z)));
        p.setYHeadRot(p.getYRot());
        p.setXRot((float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance())));
        var ray = p.pick(p.blockInteractionRange(), 1, false);
        h.assertTrue(ray instanceof net.minecraft.world.phys.BlockHitResult hit
                && hit.getBlockPos().equals(console) && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK,
                "Panel obscured at " + console);
    }

    @GameTest(template = "megaplant", batch = "walkDetector")
    public static void furnaceAccessAndPower(GameTestHelper h) {
        site(h, "detector_park", Direction.SOUTH, 22, (p, start) -> {
            for (int x : new int[]{-8, -4, 9}) {
                var pos = start.offset(-x, 1, 17);
                aim(h, p, pos.north(2), pos);
                var controller = p.level().getBlockEntity(pos);
                boolean ready = controller instanceof CrystalFurnaceControllerBlockEntity crystal
                        && crystal.inspect().valid() && crystal.energy().getEnergyStored() > 0
                        || controller instanceof CvdReactorBlockEntity cvd
                        && cvd.inspect().valid() && cvd.energy().getEnergyStored() > 0;
                h.assertTrue(ready && p.level().getBlockEntity(pos.below()) instanceof EnergyBufferBlock.Entity buffer
                        && buffer.storage().getEnergyStored() > 0, "Unpowered furnace at " + pos);
            }
        });
    }

    @GameTest(template = "megaplant", batch = "walkFusion")
    public static void fusionPlaquesClearTheSightLine(GameTestHelper h) {
        site(h, "fusion_park", Direction.SOUTH, 44, (p, start) -> {
            for (int x : new int[]{-5, 5}) {
                for (int z : x < 0 ? new int[]{8, 21, 36} : new int[]{9, 22, 36}) {
                    var console = start.offset(-x, 1, z);
                    var feet = start.offset(-Integer.signum(x) * 3, 0, z);
                    p.setPos(Vec3.atBottomCenterOf(start.south(z)));
                    p.setOnGround(true);
                    walk(h, p, x < 0 ? Direction.EAST : Direction.WEST, 3, 0);
                    aim(h, p, feet, console);
                    h.assertTrue(p.level().getBlockState(feet.south(2).above()).is(Blocks.OAK_SIGN),
                            "Missing station sign at " + console);
                }
            }
        });
    }

    @GameTest(template = "megaplant", batch = "walkEntrance")
    public static void occupiedApproachCancelsConstruction(GameTestHelper h) {
        var start = h.absolutePos(new BlockPos(23, 2, 4));
        var level = h.getLevel();
        var step = start.south();
        try (var p = new LabTestPlayer(level)) {
            p.setYRot(0);
            p.setPos(Vec3.atBottomCenterOf(start));
            level.setBlockAndUpdate(step, Blocks.CHEST.defaultBlockState());
            var chest = level.getBlockEntity(step);
            h.assertTrue(run(p, "demo onion_collider") == 0 && chest != null && level.getBlockEntity(step) == chest
                    && level.isEmptyBlock(start.south(3).above()), "Entrance overwrote a chest or built a partial hall");
            level.setBlockAndUpdate(step, Blocks.AIR.defaultBlockState());
            var guest = new net.minecraft.world.entity.decoration.ArmorStand(level,
                    step.getX() + .5, step.getY(), step.getZ() + .5);
            level.addFreshEntity(guest);
            h.assertTrue(run(p, "demo onion_collider") == 0 && level.isEmptyBlock(step),
                    "Stair placed inside an occupied approach");
            guest.discard();
            h.assertTrue(run(p, "demo onion_collider") == 1, "Clear entrance still blocked");
        }
        h.succeed();
    }
}
