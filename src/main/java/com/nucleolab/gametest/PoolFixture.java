package com.nucleolab.gametest;

import com.nucleolab.physics.reactor.ReactorGrid;
import com.nucleolab.reactor.PoolReactorControllerBlock;
import com.nucleolab.reactor.PoolReactorControllerBlockEntity;
import com.nucleolab.reactor.PoolStructure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import static com.nucleolab.reactor.ReactorContent.*;

final class PoolFixture {
    static final BlockPos PANEL = new BlockPos(7, 5, 7);
    static final BlockPos WATER = PANEL.south();

    private PoolFixture() {}

    static PoolReactorControllerBlockEntity standard(GameTestHelper helper) {
        return build(helper, Direction.NORTH, PoolStructure.REFERENCE);
    }

    static PoolReactorControllerBlockEntity build(GameTestHelper helper, Direction front, ReactorGrid grid) {
        int n = grid.size();
        for (int y = 0; y < n; y++) for (int z = 0; z < n; z++) for (int x = 0; x < n; x++) {
            var pos = PoolStructure.at(PANEL, front, n, x, y, z);
            boolean edge = x == 0 || z == 0 || x == n - 1 || z == n - 1;
            Block block = y == 0 ? GRID.get() : edge ? WALL.get() : Blocks.WATER;
            if (y == 1) block = switch (grid.cell(x, z)) {
                case WATER_COOLANT -> Blocks.WATER;
                case CONTROL_ROD -> CONTROL.get();
                case LEU_FUEL_ROD -> FUEL.get();
                case GRAPHITE_MODERATOR -> GRAPHITE.get();
                case REFLECTOR -> WALL.get();
                case EMPTY -> Blocks.AIR;
            };
            helper.setBlock(pos, block);
        }
        helper.setBlock(PANEL, CONTROLLER.get().defaultBlockState().setValue(PoolReactorControllerBlock.FACING, front));
        return helper.getBlockEntity(PANEL);
    }
}
