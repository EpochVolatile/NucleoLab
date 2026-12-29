package com.nucleolab.fuel;

import com.nucleolab.guide.GuideProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class VitrificationKilnBlockEntity extends FuelProcessor {
    public static final int TICKS = 100, COST = 32;

    VitrificationKilnBlockEntity(BlockPos pos, BlockState state) {
        super(FuelContent.KILN_ENTITY.get(), pos, state, FuelContent.KILN_MENU, 3);
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(3).is(FuelContent.WASTE.get().asItem())) GuideProgress.observeFuel(player, 2);
    }
}
