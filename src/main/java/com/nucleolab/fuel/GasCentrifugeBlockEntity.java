package com.nucleolab.fuel;

import com.nucleolab.guide.GuideProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class GasCentrifugeBlockEntity extends FuelProcessor {
    public static final int TICKS = 80, COST = 24;

    GasCentrifugeBlockEntity(BlockPos pos, BlockState state) {
        super(FuelContent.CENTRIFUGE_ENTITY.get(), pos, state, FuelContent.CENTRIFUGE_MENU, 1, TICKS, COST);
    }

    @Override protected void produce() {
        // The two material items carry the unequal stream masses of CentrifugeCascadeModel.BATCH.
        items.setStackInSlot(1, stack(0).is(com.nucleolab.field.Field.GAS.get())
                ? com.nucleolab.field.Field.HALEU.toStack() : FuelContent.PELLET.toStack());
        items.setStackInSlot(2, FuelContent.DEPLETED.toStack());
    }

    @Override protected void observe(ServerPlayer player) {
        if (stack(1).is(FuelContent.PELLET.get()) || stack(2).is(FuelContent.DEPLETED.get())) {
            GuideProgress.observeFuel(player, 0);
        }
    }
}
