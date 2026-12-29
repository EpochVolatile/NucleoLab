package com.nucleolab.command;

import java.util.*;
import net.minecraft.core.*;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Drawing operations are usable without a server, command source or world. */
class FusionDrawing {
    final Direction forward;
    final Direction right;
    final BlockPos origin;
    final Map<BlockPos, BlockState> blocks = new LinkedHashMap<>();

    FusionDrawing(BlockPos origin,Direction forward){
        this.origin=origin;
        this.forward=forward;
        this.right=forward.getClockWise();
    }

    BlockPos at(int x, int y, int z) { return origin.relative(right, x).relative(forward, z).above(y); }
    void put(int x, int y, int z, Block block) { blocks.put(at(x,y,z), block.defaultBlockState()); }

}
