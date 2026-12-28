package com.nucleolab.frontier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HallAssemblyTest {
    @Test void lightChangeDoesNotWakeAChunkAcrossTheFaceOrBehindAConductor() {
        for (var direction : Direction.Plane.HORIZONTAL) {
            var center = new BlockPos(-8,64,-8);
            var edge = center.relative(direction,direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 7 : 8);
            for (int distance = 0; distance <= 2; distance++) {
                var lamp = edge.relative(direction.getOpposite(),distance);
                int flags = HallAssembly.indicatorFlags(lamp,
                        pos -> (pos.getX() >> 4) == -1 && (pos.getZ() >> 4) == -1);
                assertEquals(distance < 2 ? Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE : Block.UPDATE_ALL,flags);
                assertEquals(Block.UPDATE_ALL,HallAssembly.indicatorFlags(lamp,pos -> true));
            }
        }
    }
}
