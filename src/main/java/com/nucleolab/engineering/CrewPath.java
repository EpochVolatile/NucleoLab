package com.nucleolab.engineering;

import com.nucleolab.expedition.Rover;
import com.nucleolab.ocean.Icebreaker;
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

    static void walk(Villager v, BlockPos target, float speed, int near) {
        if (v.isNoAi() || v.isPassenger() || v.isTrading()) return;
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
