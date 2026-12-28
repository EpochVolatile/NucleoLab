package com.nucleolab.plant;

import java.util.ArrayDeque;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Clean internal bridge letting WP-16 vessel scanner connect seamlessly to WP-17 turbine & cooling tower. */
public final class PlantPowerBridge {
    public interface Hook {
        boolean isTurbineController(BlockState state);
        boolean isCondenserBasin(BlockState state);
        void collectTurbineExhaust(ServerLevel level, BlockPos turbinePos, ArrayDeque<BlockPos> out, HashSet<BlockPos> seen);
        int turbineStages(ServerLevel level, BlockPos turbinePos);
        boolean coolingTowerValid(ServerLevel level, BlockPos basinPos);
        void syncPowerIsland(ServerLevel level, BlockPos turbinePos, BlockPos basinPos,
                             com.nucleolab.physics.plant.PowerIslandState island,
                             com.nucleolab.physics.plant.CoolantType coolant, boolean running, boolean step);
    }

    private static Hook active;

    private PlantPowerBridge() {}

    public static void install(Hook hook) { active = hook; }

    static boolean isTurbineController(BlockState state) { return active != null && active.isTurbineController(state); }
    static boolean isCondenserBasin(BlockState state) { return active != null && active.isCondenserBasin(state); }
    static void collectTurbineExhaust(ServerLevel level, BlockPos pos, ArrayDeque<BlockPos> out, HashSet<BlockPos> seen) {
        if (active != null) active.collectTurbineExhaust(level, pos, out, seen);
    }
    static int turbineStages(ServerLevel level, BlockPos pos) { return active == null ? 0 : active.turbineStages(level, pos); }
    static boolean coolingTowerValid(ServerLevel level, BlockPos pos) { return active != null && active.coolingTowerValid(level, pos); }
    static void syncPowerIsland(ServerLevel level, BlockPos turbinePos, BlockPos basinPos,
                                com.nucleolab.physics.plant.PowerIslandState island,
                                com.nucleolab.physics.plant.CoolantType coolant, boolean running, boolean step) {
        if (active != null) active.syncPowerIsland(level, turbinePos, basinPos, island, coolant, running, step);
    }
}
