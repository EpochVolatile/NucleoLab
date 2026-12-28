package com.nucleolab.command;

import java.util.Map;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Validate every actual write, including floors and overhangs outside a nominal clearance box. */
final class PlannedPlacement {
    private PlannedPlacement() {}

    /** Fusion layouts may span a natural ground plane. Keep solid terrain, never skip a container. */
    static boolean existingGround(ServerLevel level, BlockPos pos) {
        if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.isLoaded(pos))
            return false;
        var state = level.getBlockState(pos);
        return !state.hasBlockEntity() && state.getFluidState().isEmpty()
                && state.isCollisionShapeFullBlock(level, pos);
    }

    static boolean place(CommandSourceStack source, ServerLevel level, Map<BlockPos, BlockState> plan) {
        for (var pos : plan.keySet()) {
            if (!level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.isLoaded(pos) || !level.getBlockState(pos).isAir()) {
                source.sendFailure(Component.translatable("command.nucleolab.blocked",
                        pos.getX(), pos.getY(), pos.getZ()));
                return false;
            }
        }
        if (plan.values().stream().anyMatch(s -> s.getBlock() instanceof com.nucleolab.machine.EquipmentBlock.Line))
            com.nucleolab.machine.EquipmentBlock.orient(plan);
        plan.forEach((pos, state) -> level.setBlock(pos, state, Block.UPDATE_ALL));
        return true;
    }
}
