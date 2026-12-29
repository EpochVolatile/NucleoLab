package com.nucleolab.gametest;

import com.nucleolab.NucleoLab;
import com.nucleolab.frontier.MonumentalLayout;
import com.nucleolab.geometry.FittingIndex;
import com.nucleolab.geometry.FittingVoxels;
import com.nucleolab.machine.InstrumentBlock;
import com.nucleolab.nobel.BlueprintScaleInspectorItem;
import com.nucleolab.physics.frontier.MonumentalStructureModel.MonumentalKind;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(NucleoLab.MODID)
@PrefixGameTestTemplate(false)
public final class InstrumentContactGameTests {
    private static boolean contact(Level level, BlockPos pos, VoxelShape shape) {
        var top = shape.toAabbs().stream().max(Comparator.comparingDouble(b -> b.maxY)).orElseThrow();
        var point = top.getCenter().add(0,(top.maxY-top.minY)/2,0).add(Vec3.atLowerCornerOf(pos));
        var start = point.add(0,.16,0);
        for (var mode : List.of(ClipContext.Block.OUTLINE, ClipContext.Block.COLLIDER)) {
            var ray = level.clip(new ClipContext(start, point.add(0,-.04,0), mode,
                    ClipContext.Fluid.NONE, CollisionContext.empty()));
            if (ray.getType() != HitResult.Type.BLOCK || !pos.equals(ray.getBlockPos())
                    || point.distanceTo(ray.getLocation()) > .001) return false;
        }
        var motion = Entity.collideBoundingBox(null,new Vec3(0,-.3,0),AABB.ofSize(start,.01,.02,.01),level,List.of());
        return Math.abs(motion.y + .15) < .001;
    }

    @GameTest(template = "megaplant", batch = "machineContact")
    public static void menuShapesAndControllerRotations(GameTestHelper h) {
        var level = h.getLevel();
        var p = h.absolutePos(new BlockPos(9,3,9));
        int checked = 0;
        for (var holder : NucleoLab.BLOCKS.getEntries()) {
            var block = holder.get();
            if (!(block instanceof EntityBlock eb)
                    || !(eb.newBlockEntity(p,block.defaultBlockState()) instanceof MenuProvider)) continue;
            h.assertTrue(block instanceof InstrumentBlock, "Missing chassis " + holder.getId());
            checked++;
            for (var state : block.getStateDefinition().getPossibleStates()) {
                level.setBlock(p, state, 2);
                var shape = state.getShape(level,p);
                var solid = state.getCollisionShape(level,p);
                h.assertTrue(!shape.isEmpty() && !Shapes.joinIsNotEmpty(shape,solid,BooleanOp.NOT_SAME)
                        && contact(level,p,shape), "Missed physical part " + state);
                var voids = Shapes.join(Shapes.block(),shape,BooleanOp.ONLY_FIRST);
                h.assertTrue(!voids.isEmpty(), "Full cube for " + state);
                var gap = voids.toAabbs().stream().max(Comparator.comparingDouble(AABB::getSize)).orElseThrow();
                h.assertTrue(level.noBlockCollision(null,AABB.ofSize(gap.move(p).getCenter(),.001,.001,.001)),
                        "Air wall in " + state);
                if (block instanceof com.nucleolab.isotope.SourceStation) {
                    // Open-frame benches have no tall rear cabinet. Compare the
                    // entire rotated solid with north, including the throat and well.
                    IsotopeGameTests.checkBenchRotation(h, p, state);
                } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                    var front = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
                    var rim = p.getCenter().relative(front,.48).add(0,.45,0);
                    h.assertTrue(level.noBlockCollision(null,AABB.ofSize(rim,.02,.02,.02))
                            && !level.noBlockCollision(null,AABB.ofSize(rim.relative(front,-.96),.02,.02,.02)),
                            "Controller front rotated incorrectly " + state);
                }
            }
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
        }
        h.assertTrue(checked >= 103, "Expected menu blocks, checked " + checked);
        System.out.println("NucleoLab physical instrument profiles: " + checked);
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "machineContact")
    public static void gantryWindowAndNeighbour(GameTestHelper h) {
        var level = h.getLevel();
        var p = h.absolutePos(new BlockPos(7,3,7));
        var scanner = com.nucleolab.medicine.MedicineContent.PET_CT_SCANNER_CONSOLE.get();
        level.setBlock(p,scanner.defaultBlockState(),2);
        level.setBlock(p.north(),Blocks.STONE.defaultBlockState(),2);
        var start = p.getCenter().add(0,.20,1.1);
        var hit = level.clip(new ClipContext(start,start.add(0,0,-2),ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, CollisionContext.empty()));
        h.assertTrue(hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(p.north()),
                "Empty bore intercepted a click on the next block");
        var side = start.add(.34,0,0);
        hit = level.clip(new ClipContext(side,side.add(0,0,-2),ClipContext.Block.OUTLINE,
                ClipContext.Fluid.NONE, CollisionContext.empty()));
        h.assertTrue(hit.getBlockPos().equals(p), "Gantry leg cannot be selected");
        h.succeed();
    }

    @GameTest(template = "megaplant", batch = "hardwareContact", timeoutTicks = 400)
    public static void hardwareAndDisassembly(GameTestHelper h) {
        checkNext(h,0);
    }

    private static void checkNext(GameTestHelper h, int i) {
        var all = MonumentalKind.values();
        var variants = List.of(MonumentalKind.NTR_ROCKET_STAND_1TO1, MonumentalKind.GAMMA_BUNKER_1TO1,
                MonumentalKind.SUPER_K_TANK_1TO1);
        if (i == all.length + variants.size()) {
            System.out.println("NucleoLab hardware contact and removal: " + i);
            h.succeed();
            return;
        }
        boolean campus = i >= all.length;
        var kind = campus ? variants.get(i-all.length) : all[i];
        var plan = campus ? MonumentalLayout.campus(kind) : MonumentalLayout.of(kind);
        var level = h.getLevel();
        var origin = h.absolutePos(new BlockPos(23,3,23));
        var dir = Direction.from2DDataValue(i%4);
        java.util.function.Function<BlockPos,BlockPos> at = pt -> origin.relative(dir,pt.getZ()-plan.centerZ())
                .relative(dir.getClockWise(),pt.getX()).above(pt.getY());
        plan.blocks().forEach((p,state) -> level.setBlock(at.apply(p),state,2));
        var owner = plan.blocks().keySet().stream().filter(p -> plan.blocks().get(p).hasBlockEntity())
                .map(at).map(level::getBlockEntity).filter(be -> BlueprintScaleInspectorItem.kindFor(be)==kind
                        && !(be instanceof com.nucleolab.accelerator.TandemLinacBlockEntity))
                .findFirst().orElseThrow();
        h.runAfterDelay(3, () -> {
            var match = FittingIndex.match(owner);
            h.assertTrue(match != null && match.variant()==campus && match.forward()==dir, "Unmatched " + kind);
            var axis = owner.getBlockPos().offset(match.offset());
            var cells = FittingVoxels.of(kind,campus,dir);
            for (var local : plan.blocks().keySet()) {
                var p = at.apply(local);
                if (!(level.getBlockState(p).getBlock() instanceof InstrumentBlock)) continue;
                var relative = p.subtract(axis);
                var shape = cells.getOrDefault(relative,Shapes.empty());
                h.assertTrue(!Shapes.joinIsNotEmpty(shape,level.getBlockState(p).getShape(level,p),BooleanOp.AND)
                                && !cells.containsKey(relative.above()), "Hardware obscures console " + kind + " at " + p);
            }
            BlockPos test = null;
            for (var part : cells.entrySet()) {
                var p = axis.offset(part.getKey());
                if (level.isEmptyBlock(p) && level.isEmptyBlock(p.above()) && contact(level,p,part.getValue())) {
                    h.assertTrue(!level.getBlockState(p).getCollisionShape(level,p).isEmpty(),
                            "Context-free collision lost at " + p + " for " + kind);
                    test = p;
                    break;
                }
            }
            h.assertTrue(test != null,"No physical contact on " + kind);
            var sample = test;
            var member = plan.blocks().entrySet().stream()
                    .filter(e -> !e.getValue().hasBlockEntity()
                            && com.nucleolab.frontier.MonumentalScanner.matchBit(kind,e.getValue().getBlock()) >= 0)
                    .findFirst().orElseThrow();
            level.setBlock(at.apply(member.getKey()),Blocks.AIR.defaultBlockState(),2);
            h.runAfterDelay(2, () -> {
                h.assertTrue(FittingIndex.match(owner)==null && FittingIndex.shape(level,sample).isEmpty(),
                        "Left a ghost collision after dismantling " + kind);
                level.setBlock(at.apply(member.getKey()),member.getValue(),2);
                h.runAfterDelay(2, () -> {
                    h.assertTrue(FittingIndex.match(owner)!=null && !FittingIndex.shape(level,sample).isEmpty(),
                            "Missing restored collision " + kind);
                    plan.blocks().keySet().forEach(p -> level.setBlock(at.apply(p),Blocks.AIR.defaultBlockState(),2));
                    h.assertTrue(FittingIndex.shape(level,sample).isEmpty(), "Owner removal left fittings " + kind);
                    checkNext(h,i+1);
                });
            });
        });
    }
}
