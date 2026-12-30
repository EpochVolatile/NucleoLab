package com.nucleolab.engineering;

import com.nucleolab.expedition.Rover;
import com.nucleolab.ocean.Icebreaker;
import com.nucleolab.machine.FloorInstrumentBlock;
import com.nucleolab.machine.InstrumentSection;
import net.minecraft.core.Direction;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.*;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.*;
import net.minecraft.world.phys.AABB;

/**
 * Vanilla walking nodes see terrain but ignore parked vehicles. A driver can
 * leave the rover squarely across the return route from the clinic. Preserve
 * the normal route when clear. Otherwise replan with the nearby vehicle parts
 * as temporary fences, without mutating the world or loading more chunks.
 */
final class CrewPath extends WalkNodeEvaluator {
    private final List<AABB> obstacles;

    private CrewPath(List<AABB> obstacles, Villager v) {
        this.obstacles = obstacles;
        setCanPassDoors(true);
        setCanOpenDoors(true);
        setCanFloat(v.getNavigation().canFloat());
    }

    @Override public PathType getPathTypeOfMob(PathfindingContext context, int x, int y, int z, Mob mob) {
        if (blocked(x, y, z)) return PathType.FENCE;
        return super.getPathTypeOfMob(context, x, y, z, mob);
    }

    private boolean blocked(int x, int y, int z) {
        for (AABB box : obstacles) {
            if (box.contains(x + .5, y, z + .5)) return true;
        }
        return false;
    }

    private boolean blocked(Path path) {
        if (path == null) return false;
        for (int i = path.getNextNodeIndex(); i < path.getNodeCount(); i++) {
            var n = path.getNode(i);
            if (blocked(n.x, n.y, n.z)) return true;
        }
        return false;
    }

    // An installed instrument can have a walkable lip and a tall spindle in
    // the same cell. Vanilla may start a route on the far side of the spindle.
    // Step back onto the nearest safe adjacent floor before asking for that route.
    private static BlockPos exitRim(Villager v) {
        var level = v.level();
        var p = v.blockPosition();
        var state = level.getBlockState(p);
        if (!(state.getBlock() instanceof InstrumentSection)
                && !(state.getBlock() instanceof FloorInstrumentBlock
                && state.getValue(FloorInstrumentBlock.MODE).front != null)) return null;
        BlockPos best = null;
        double shortest = 1;
        for (var side : Direction.Plane.HORIZONTAL) {
            var edge = p.relative(side);
            if (!level.isLoaded(edge)) continue;
            double dx = side.getStepX() == 0 ? 0 : edge.getX() + .5 - v.getX();
            double dz = side.getStepZ() == 0 ? 0 : edge.getZ() + .5 - v.getZ();
            double dist = dx*dx + dz*dz;
            if (dist >= shortest || !level.noCollision(v, v.getBoundingBox().expandTowards(dx, 0, dz))) continue;
            for (int drop = 0; drop <= 1; drop++) {
                var q = edge.below(drop);
                if (!level.getBlockState(q.below()).isFaceSturdy(level, q.below(), Direction.UP)
                        || v.getType().isBlockDangerous(level.getBlockState(q.below()))) continue;
                var body = v.getDimensions(v.getPose()).makeBoundingBox(q.getBottomCenter());
                if (level.noCollision(v, body) && !level.containsAnyLiquid(body)) {
                    best = q;
                    shortest = dist;
                    break;
                }
            }
        }
        return best;
    }

    static void walk(Villager v, BlockPos target, float speed, int near) {
        if (v.isNoAi() || v.isPassenger() || v.isTrading()) return;
        var exit = exitRim(v);
        if (exit != null) {
            target = exit;
            near = 0;
        }
        var nav = v.getNavigation();
        var original = nav.getPath();
        boolean same = original != null && !original.isDone() && target.equals(original.getTarget());
        var world = v.level();
        // Recheck on the regular duty/escort cadence. A vehicle can park
        // across an existing route or move out of the way at any time.
        var hits = world.getEntities(v, v.getBoundingBox().inflate(6, 2, 6),
                e -> e.canBeCollidedWith() && (Rover.fromHit(e) != null || Icebreaker.fromHit(e) != null));
        if (same && hits.isEmpty()) return;
        // A lingering clinic, home or escort route cannot outrank a new work order.
        if (!same) {
            nav.stop();
            original = nav.createPath(target, near);
        }
        Path path = original;
        if (!hits.isEmpty()) {
            var obstacles = new ArrayList<AABB>(hits.size());
            double margin = v.getBbWidth() * .5 + .16;
            for (var hit : hits) {
                obstacles.add(hit.getBoundingBox().expandTowards(0, -v.getBbHeight(), 0)
                        .inflate(margin, -.001, margin));
            }
            var evaluator = new CrewPath(obstacles, v);
            if (evaluator.blocked(path)) {
                var p = v.blockPosition();
                var region = new PathNavigationRegion(world, p.offset(-40,-40,-40), p.offset(40,40,40));
                path = new PathFinder(evaluator, 640).findPath(region, v, Set.of(target), 38, near, 1);
            }
        }
        if (same && original == path) return;
        v.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, speed, near));
        nav.moveTo(path, speed);
    }
}
